<#
.SYNOPSIS
    Day-to-day runner for the Online Eyewear System dev stack.

.DESCRIPTION
    Starts / stops / restarts the full local stack (PostgreSQL, backend, frontend).
    Assumes setup.ps1 has already been run at least once (dependencies installed,
    backend built, database initialised).  If this is a fresh clone or zip extract,
    run setup.ps1 first:
        powershell -ExecutionPolicy Bypass -File .\scripts\setup.ps1 -SeedData

.PARAMETER Action
    start   – start all services          (default)
    stop    – stop all services
    restart – stop then start
    status  – show live process/port status
    logs    – tail recent backend & frontend logs

.EXAMPLE
    powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 start
    powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 status
    powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 logs
    powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 stop
#>
param(
    [ValidateSet("start", "stop", "restart", "status", "logs")]
    [string]$Action = "start"
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$runtimeDir = Join-Path $root ".runtime"
$logsDir = Join-Path $root "logs"
$stateFile = Join-Path $runtimeDir "dev-stack.json"
$composeFile = Join-Path $root "compose.podman.yml"
$backendDir = Join-Path $root "backend"
$frontendDir = Join-Path $root "frontend"

function Ensure-Dir([string]$path) {
    if (-not (Test-Path $path)) {
        New-Item -ItemType Directory -Path $path | Out-Null
    }
}

function Get-CommandPath([string]$name) {
    $cmd = Get-Command $name -ErrorAction SilentlyContinue
    if ($null -eq $cmd) { return $null }

    $source = $cmd.Source

    # Prefer .cmd/.exe wrappers over PowerShell shim scripts for Start-Process.
    if ($source -like "*.ps1") {
        $candidateCmd = [System.IO.Path]::ChangeExtension($source, ".cmd")
        $candidateExe = [System.IO.Path]::ChangeExtension($source, ".exe")
        if (Test-Path $candidateCmd) { return $candidateCmd }
        if (Test-Path $candidateExe) { return $candidateExe }
    }

    return $source
}

function Get-IntelliJMavenPath {
    $candidates = Get-ChildItem "C:\Program Files\JetBrains" -Directory -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -like "IntelliJ IDEA*" } |
        ForEach-Object {
            Join-Path $_.FullName "plugins\maven\lib\maven3\bin\mvn.cmd"
        } |
        Where-Object { Test-Path $_ }

    if ($candidates.Count -gt 0) {
        return ($candidates | Select-Object -Last 1)
    }

    return $null
}

function Save-State([hashtable]$state) {
    Ensure-Dir $runtimeDir
    $state | ConvertTo-Json -Depth 5 | Set-Content -Path $stateFile -Encoding ASCII
}

function ConvertTo-Hashtable($inputObject) {
    if ($null -eq $inputObject) {
        return $null
    }

    if ($inputObject -is [System.Collections.IDictionary]) {
        $hash = @{}
        foreach ($key in $inputObject.Keys) {
            $hash[$key] = ConvertTo-Hashtable $inputObject[$key]
        }
        return $hash
    }

    if ($inputObject -is [System.Collections.IEnumerable] -and -not ($inputObject -is [string])) {
        $items = @()
        foreach ($item in $inputObject) {
            $items += ,(ConvertTo-Hashtable $item)
        }
        return $items
    }

    if ($inputObject -is [psobject]) {
        $hash = @{}
        foreach ($prop in $inputObject.PSObject.Properties) {
            $hash[$prop.Name] = ConvertTo-Hashtable $prop.Value
        }
        return $hash
    }

    return $inputObject
}

function Load-State {
    if (-not (Test-Path $stateFile)) {
        return @{}
    }

    $stateObj = Get-Content -Raw -Path $stateFile | ConvertFrom-Json
    return (ConvertTo-Hashtable $stateObj)
}

function Wait-Http([string]$url, [int]$maxSeconds) {
    $deadline = (Get-Date).AddSeconds($maxSeconds)
    while ((Get-Date) -lt $deadline) {
        try {
            $res = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 3
            if ($res.StatusCode -ge 200 -and $res.StatusCode -lt 500) {
                return $true
            }
        } catch {
            Start-Sleep -Seconds 1
        }
    }

    return $false
}


function Ensure-PodmanMachine {
    Write-Host "[0/3] Checking Podman machine..."

    $machineList = podman machine list --format "{{.Name}},{{.Running}}" 2>$null
    if (-not $machineList) {
        Write-Host "      No Podman machine found. Initializing a new machine..."
        podman machine init
    }

    $isRunning = $machineList | Where-Object { $_ -match ",true$" }
    if ($isRunning) {
        Write-Host "      Podman machine is already running."
        return
    }

    Write-Host "      Starting Podman machine..."
    podman machine start
    if ($LASTEXITCODE -ne 0) {
        throw "Failed to start Podman machine. Run 'podman machine start' manually and check for errors."
    }
    Write-Host "      Podman machine started."
}

function Start-Database {
    Write-Host "[1/3] Starting PostgreSQL with Podman compose..."
    podman compose -f $composeFile up -d | Out-Null

    $deadline = (Get-Date).AddSeconds(40)
    while ((Get-Date) -lt $deadline) {
        $health = podman inspect eyewear-postgres --format "{{.State.Health.Status}}" 2>$null
        if ($health -eq "healthy") {
            Write-Host "      PostgreSQL is healthy."
            return
        }
        Start-Sleep -Seconds 2
    }

    Write-Warning "PostgreSQL health check did not reach 'healthy' yet. Check: podman logs eyewear-postgres"
}

function Resolve-BackendPortConflict {
    $listeners = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue |
        Select-Object -ExpandProperty OwningProcess -Unique

    if (-not $listeners) {
        return
    }

    foreach ($ownerId in $listeners) {
        $procInfo = Get-CimInstance Win32_Process -Filter "ProcessId = $ownerId" -ErrorAction SilentlyContinue
        if (-not $procInfo) {
            continue
        }

        $cmdLine = $procInfo.CommandLine
        $isProjectBackend = ($cmdLine -match "com\.eyewear\.EyewearApplication") -or
                            ($cmdLine -match "eyewear-backend\.jar") -or
                            ($cmdLine -match "spring-boot:run")

        if ($isProjectBackend) {
            Write-Host "Found old backend process on port 8080 (PID=$ownerId). Stopping it..."
            Stop-Process -Id ([int]$ownerId) -Force -ErrorAction SilentlyContinue
            Start-Sleep -Milliseconds 500
            continue
        }

        throw "Port 8080 is already in use by PID=$ownerId. Stop that process or change backend port before starting stack."
    }
}

function Start-Backend {
    Write-Host "[2/3] Starting backend..."
    Ensure-Dir $logsDir

    $outLog = Join-Path $logsDir "backend.out.log"
    $errLog = Join-Path $logsDir "backend.err.log"

    $mvnPath = Get-CommandPath "mvn"
    if (-not $mvnPath) {
        $mvnPath = Get-IntelliJMavenPath
    }

    if ($mvnPath) {
        $proc = Start-Process -FilePath $mvnPath `
            -ArgumentList "-f", "pom.xml", "spring-boot:run" `
            -WorkingDirectory $backendDir `
            -PassThru `
            -WindowStyle Hidden `
            -RedirectStandardOutput $outLog `
            -RedirectStandardError $errLog

        return @{ pid = $proc.Id; mode = "maven"; command = $mvnPath }
    }

    $jarPath = Join-Path $backendDir "target\eyewear-backend.jar"
    if (Test-Path $jarPath) {
        $javaPath = Get-CommandPath "java"
        if (-not $javaPath) {
            throw "Cannot start backend: java is not available and Maven was not found."
        }

        $proc = Start-Process -FilePath $javaPath `
            -ArgumentList "-jar", $jarPath `
            -WorkingDirectory $backendDir `
            -PassThru `
            -WindowStyle Hidden `
            -RedirectStandardOutput $outLog `
            -RedirectStandardError $errLog

        return @{ pid = $proc.Id; mode = "jar"; command = $javaPath }
    }

    throw "Cannot start backend: Maven not found and backend jar not found at $jarPath"
}

function Start-Frontend {
    Write-Host "[3/3] Starting frontend..."
    Ensure-Dir $logsDir

    $npmPath = Get-CommandPath "npm"
    if (-not $npmPath) {
        throw "Cannot start frontend: npm is not available in PATH."
    }


    $outLog = Join-Path $logsDir "frontend.out.log"
    $errLog = Join-Path $logsDir "frontend.err.log"

    $proc = Start-Process -FilePath $npmPath `
        -ArgumentList "run", "dev", "--", "--strictPort", "--port", "5173" `
        -WorkingDirectory $frontendDir `
        -PassThru `
        -WindowStyle Hidden `
        -RedirectStandardOutput $outLog `
        -RedirectStandardError $errLog

    return @{ pid = $proc.Id; command = $npmPath }
}

function Stop-FromState([hashtable]$state) {
    foreach ($name in @("frontend", "backend")) {
        if ($state.ContainsKey($name) -and $state[$name].ContainsKey("pid")) {
            $pidValue = [int]$state[$name].pid
            $proc = Get-Process -Id $pidValue -ErrorAction SilentlyContinue
            if ($proc) {
                Write-Host "Stopping $name process PID=$pidValue"
                Stop-Process -Id $pidValue -Force
            }
        }
    }
}

function Print-Status([hashtable]$state) {
    Write-Host "== Dev Stack Status =="

    $db = podman ps --filter "name=eyewear-postgres" --format "table {{.Names}}\t{{.Status}}" 2>$null
    if ($db) {
        Write-Host "Database:"
        $db | ForEach-Object { Write-Host "  $_" }
    } else {
        Write-Host "Database: eyewear-postgres is not running"
    }

    foreach ($name in @("backend", "frontend")) {
        if ($state.ContainsKey($name) -and $state[$name].ContainsKey("pid")) {
            $pidValue = [int]$state[$name].pid
            $proc = Get-Process -Id $pidValue -ErrorAction SilentlyContinue
            if ($proc) {
                Write-Host "${name}: running (PID=$pidValue)"
            } else {
                Write-Host "${name}: not running (last PID=$pidValue)"
            }
        } else {
            Write-Host "${name}: no PID state"
        }
    }

    $backendOk = Wait-Http "http://localhost:8080/api/health" 2
    $frontendOk = Wait-Http "http://localhost:5173" 2

    Write-Host ("HTTP backend /api/health: " + ($(if ($backendOk) { "OK" } else { "DOWN" })))
    Write-Host ("HTTP frontend :5173    : " + ($(if ($frontendOk) { "OK" } else { "DOWN" })))
}

function Show-Logs {
    $files = @(
        Join-Path $logsDir "backend.out.log",
        Join-Path $logsDir "backend.err.log",
        Join-Path $logsDir "frontend.out.log",
        Join-Path $logsDir "frontend.err.log"
    )

    foreach ($file in $files) {
        if (Test-Path $file) {
            Write-Host "`n===== $file ====="
            Get-Content -Path $file -Tail 40
        }
    }
}

function Invoke-StackStart {
    Ensure-Dir $runtimeDir
    Ensure-Dir $logsDir

    $state = Load-State
    Stop-FromState $state

    $backend = $null
    $frontend = $null

    try {
        Ensure-PodmanMachine
        Start-Database
        Resolve-BackendPortConflict

        $backend = Start-Backend
        $frontend = Start-Frontend

        $newState = @{
            startedAt = (Get-Date).ToString("s")
            backend = $backend
            frontend = $frontend
        }
        Save-State $newState

        $backendHealthy = Wait-Http "http://localhost:8080/api/health" 90
        $frontendHealthy = Wait-Http "http://localhost:5173" 90

        Write-Host ""
        Write-Host "Stack started."
        Write-Host "- Backend PID: $($backend.pid)"
        Write-Host "- Frontend PID: $($frontend.pid)"
        Write-Host "- Backend health: $backendHealthy"
        Write-Host "- Frontend health: $frontendHealthy"
        Write-Host "- Logs folder: $logsDir"
    } catch {
        if ($frontend -and $frontend.ContainsKey("pid")) {
            Stop-Process -Id ([int]$frontend.pid) -Force -ErrorAction SilentlyContinue
        }
        if ($backend -and $backend.ContainsKey("pid")) {
            Stop-Process -Id ([int]$backend.pid) -Force -ErrorAction SilentlyContinue
        }
        throw
    }
}

function Invoke-StackStop {
    $state = Load-State
    Stop-FromState $state

    Write-Host "Stopping PostgreSQL container..."
    podman compose -f $composeFile stop | Out-Null

    if (Test-Path $stateFile) {
        Remove-Item $stateFile -Force
    }

    Write-Host "Stack stopped."
}

switch ($Action) {
    "start" {
        Invoke-StackStart
    }
    "stop" {
        Invoke-StackStop
    }
    "restart" {
        Invoke-StackStop
        Start-Sleep -Seconds 1
        Invoke-StackStart
    }
    "status" {
        $state = Load-State
        Print-Status $state
    }
    "logs" {
        Show-Logs
    }
}