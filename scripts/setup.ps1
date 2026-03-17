<#
.SYNOPSIS
    First-time setup and build for the Online Eyewear System.

.DESCRIPTION
    Validates prerequisites, starts the Podman machine, initialises the PostgreSQL
    database, builds the Spring Boot backend, and installs frontend dependencies.
    Run this script once after a fresh clone or zip extract — before using dev-stack.ps1.

.PARAMETER SeedData
    Also imports database/sample_data.sql (demo accounts & products).

.PARAMETER SkipDB
    Skip database container setup and schema import (database already prepared).

.PARAMETER SkipBuild
    Skip the Maven backend build (jar already present in target/).

.EXAMPLE
    # Basic setup (schema only, no sample data)
    powershell -ExecutionPolicy Bypass -File .\scripts\setup.ps1

    # Setup + seed demo data
    powershell -ExecutionPolicy Bypass -File .\scripts\setup.ps1 -SeedData

    # Setup but skip DB (already running) and skip build (jar present)
    powershell -ExecutionPolicy Bypass -File .\scripts\setup.ps1 -SkipDB -SkipBuild
#>
param(
    [switch]$SeedData,
    [switch]$SkipDB,
    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"

$root        = Split-Path -Parent $PSScriptRoot
$composeFile = Join-Path $root "compose.podman.yml"
$backendDir  = Join-Path $root "backend"
$frontendDir = Join-Path $root "frontend"
$databaseDir = Join-Path $root "database"

# ─────────────────────────────────────────────────────────────────────────────
# Shared helpers
# ─────────────────────────────────────────────────────────────────────────────

function Get-CommandPath([string]$name) {
    $cmd = Get-Command $name -ErrorAction SilentlyContinue
    if ($null -eq $cmd) { return $null }
    $source = $cmd.Source
    if ($source -like "*.ps1") {
        $c = [System.IO.Path]::ChangeExtension($source, ".cmd")
        $e = [System.IO.Path]::ChangeExtension($source, ".exe")
        if (Test-Path $c) { return $c }
        if (Test-Path $e) { return $e }
    }
    return $source
}

function Get-IntelliJMavenPath {
    $candidates = Get-ChildItem "C:\Program Files\JetBrains" -Directory -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -like "IntelliJ IDEA*" } |
        ForEach-Object { Join-Path $_.FullName "plugins\maven\lib\maven3\bin\mvn.cmd" } |
        Where-Object { Test-Path $_ }
    if ($candidates.Count -gt 0) { return ($candidates | Select-Object -Last 1) }
    return $null
}

# ─────────────────────────────────────────────────────────────────────────────
# Step 1 — Prerequisites check
# ─────────────────────────────────────────────────────────────────────────────

function Test-Prerequisites {
    Write-Host "[1/5] Checking prerequisites..."

    $missing  = @()
    $warnings = @()

    # ── Podman ───────────────────────────────────────────────────────────────
    $podmanCmd = Get-Command podman -ErrorAction SilentlyContinue
    if (-not $podmanCmd) {
        $missing += "podman  ->  https://podman.io/getting-started/installation"
    } else {
        $podmanVer = (podman --version 2>$null) -replace "podman version ", ""
        Write-Host "      [OK] podman $podmanVer"

        $composeOut      = & { $ErrorActionPreference = "Continue"; podman compose version 2>&1 }
        $composeExitCode = $LASTEXITCODE
        if ($composeExitCode -ne 0) {
            $missing += "podman-compose  ->  pip install podman-compose  or upgrade Podman Desktop"
        } else {
            $composeVer = ($composeOut | Where-Object { $_ -match "version" } | Select-Object -First 1)
            Write-Host "      [OK] podman compose  ($composeVer)"
        }
    }

    # ── Java ─────────────────────────────────────────────────────────────────
    $javaCmd = Get-Command java -ErrorAction SilentlyContinue
    if (-not $javaCmd) {
        $missing += "java (JDK 17+)  ->  https://adoptium.net  or 'winget install EclipseAdoptium.Temurin.17.JDK'"
    } else {
        $javaVer = & { $ErrorActionPreference = "Continue"; (java -version 2>&1 | Select-Object -First 1).ToString() }
        Write-Host "      [OK] $javaVer"
    }

    # ── Maven ────────────────────────────────────────────────────────────────
    $mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue
    $ijMvn  = Get-IntelliJMavenPath
    if (-not $mvnCmd -and -not $ijMvn) {
        if ($SkipBuild) {
            $warnings += "mvn not found - skipping backend build because -SkipBuild was passed."
        } else {
            $jarPath = Join-Path $backendDir "target\eyewear-backend.jar"
            if (Test-Path $jarPath) {
                $warnings += "mvn not found, but pre-built jar detected - pass -SkipBuild to use it."
            } else {
                $missing += "mvn (Maven 3.9+)  ->  https://maven.apache.org  or 'winget install Apache.Maven'"
            }
        }
    } elseif ($mvnCmd) {
        $mvnVer = & { $ErrorActionPreference = "Continue"; (mvn --version 2>&1 | Select-Object -First 1).ToString() }
        Write-Host "      [OK] $mvnVer"
    } else {
        Write-Host "      [OK] mvn (IntelliJ bundled: $ijMvn)"
    }

    # ── Node.js ──────────────────────────────────────────────────────────────
    $nodeCmd = Get-Command node -ErrorAction SilentlyContinue
    if (-not $nodeCmd) {
        $missing += "node.js (v18+)  ->  https://nodejs.org  or 'winget install OpenJS.NodeJS.LTS'"
    } else {
        $nodeVer = & { $ErrorActionPreference = "Continue"; (node --version 2>&1).ToString() }
        Write-Host "      [OK] node $nodeVer"
    }

    # ── npm ──────────────────────────────────────────────────────────────────
    $npmCmd = Get-Command npm -ErrorAction SilentlyContinue
    if (-not $npmCmd) {
        $missing += "npm  ->  Bundled with Node.js, reinstall Node.js: https://nodejs.org"
    } else {
        $npmVer = & { $ErrorActionPreference = "Continue"; (npm --version 2>&1).ToString() }
        Write-Host "      [OK] npm $npmVer"
    }

    # ── Report ────────────────────────────────────────────────────────────────
    if ($warnings.Count -gt 0) {
        Write-Host ""
        foreach ($w in $warnings) { Write-Warning $w }
    }
    if ($missing.Count -gt 0) {
        Write-Host ""
        Write-Host "      ERROR: Missing required tools:" -ForegroundColor Red
        foreach ($m in $missing) { Write-Host "        - $m" -ForegroundColor Yellow }
        Write-Host ""
        throw "Prerequisites check failed. Install the tools listed above and re-run setup."
    }

    Write-Host "      All prerequisites satisfied." -ForegroundColor Green
}

# ─────────────────────────────────────────────────────────────────────────────
# Step 2 — Podman machine
# ─────────────────────────────────────────────────────────────────────────────

function Ensure-PodmanMachine {
    Write-Host "[2/5] Checking Podman machine..."

    $machineList = & { $ErrorActionPreference = "Continue"; podman machine list --format "{{.Name}},{{.Running}}" 2>$null }
    if (-not $machineList) {
        Write-Host "      No Podman machine found. Initializing..."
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

# ─────────────────────────────────────────────────────────────────────────────
# Step 3 — Database setup
# ─────────────────────────────────────────────────────────────────────────────

function Setup-Database {
    Write-Host "[3/5] Setting up PostgreSQL database..."

    # Start container
    Write-Host "      Starting container (podman compose up -d)..."
    $composeOut = & { $ErrorActionPreference = "Continue"; podman compose -f $composeFile up -d 2>&1 }
    if ($LASTEXITCODE -ne 0) {
        Write-Host $composeOut
        throw "podman compose up -d failed. Check that compose.podman.yml exists and Podman is running."
    }

    # Wait for healthy
    Write-Host "      Waiting for PostgreSQL to become healthy (up to 60s)..."
    $deadline = (Get-Date).AddSeconds(60)
    $healthy  = $false
    while ((Get-Date) -lt $deadline) {
        $health = & { $ErrorActionPreference = "Continue"; podman inspect eyewear-postgres --format "{{.State.Health.Status}}" 2>$null }
        if ($health -eq "healthy") { $healthy = $true; break }
        Start-Sleep -Seconds 2
    }
    if (-not $healthy) {
        throw "PostgreSQL did not become healthy within 60s. Run: podman logs eyewear-postgres"
    }
    Write-Host "      PostgreSQL is healthy."

    # Import schema
    $schemaFile = Join-Path $databaseDir "data.sql"
    if (Test-Path $schemaFile) {
        Write-Host "      Importing schema (database/data.sql)..."
        Get-Content $schemaFile | podman exec -i eyewear-postgres psql -U postgres -d eyewear_db
        if ($LASTEXITCODE -ne 0) { throw "Schema import failed." }
        Write-Host "      Schema imported."
    } else {
        Write-Warning "database/data.sql not found - skipping schema import."
    }

    # Sample data (optional)
    if ($SeedData) {
        $sampleFile = Join-Path $databaseDir "sample_data.sql"
        if (Test-Path $sampleFile) {
            Write-Host "      Importing sample data (database/sample_data.sql)..."
            Get-Content $sampleFile | podman exec -i eyewear-postgres psql -U postgres -d eyewear_db
            if ($LASTEXITCODE -ne 0) { throw "Sample data import failed." }
            Write-Host "      Sample data imported."
        } else {
            Write-Warning "database/sample_data.sql not found - skipping sample data import."
        }
    } else {
        Write-Host "      Skipping sample data. Use -SeedData flag to include demo accounts and products."
    }
}

# ─────────────────────────────────────────────────────────────────────────────
# Step 4 — Backend build
# ─────────────────────────────────────────────────────────────────────────────

function Build-Backend {
    Write-Host "[4/5] Building backend (mvn clean package -DskipTests)..."

    $mvnPath = Get-CommandPath "mvn"
    if (-not $mvnPath) { $mvnPath = Get-IntelliJMavenPath }
    if (-not $mvnPath) {
        throw "Maven not found. Install Maven or IntelliJ IDEA, then re-run setup."
    }

    Push-Location $backendDir
    try {
        & $mvnPath clean package "-DskipTests"
        if ($LASTEXITCODE -ne 0) { throw "Maven build failed. Check the output above." }
        Write-Host "      Backend built successfully."
    } finally {
        Pop-Location
    }
}

# ─────────────────────────────────────────────────────────────────────────────
# Step 5 — Frontend install
# ─────────────────────────────────────────────────────────────────────────────

function Install-Frontend {
    Write-Host "[5/5] Installing frontend dependencies (npm install)..."

    $npmPath = Get-CommandPath "npm"
    if (-not $npmPath) {
        throw "npm not found. Install Node.js: https://nodejs.org"
    }

    Push-Location $frontendDir
    try {
        & $npmPath install
        if ($LASTEXITCODE -ne 0) { throw "npm install failed. Check the output above." }
        Write-Host "      Frontend dependencies installed."
    } finally {
        Pop-Location
    }
}

# ─────────────────────────────────────────────────────────────────────────────
# Main
# ─────────────────────────────────────────────────────────────────────────────

Write-Host ""
Write-Host "================================================"
Write-Host "  Online Eyewear System - First-Time Setup"
Write-Host "================================================"
Write-Host ""

Test-Prerequisites

Ensure-PodmanMachine

if ($SkipDB) {
    Write-Host "[3/5] Skipping database setup (-SkipDB flag set)."
} else {
    Setup-Database
}

if ($SkipBuild) {
    Write-Host "[4/5] Skipping backend build (-SkipBuild flag set)."
} else {
    Build-Backend
}

Install-Frontend

Write-Host ""
Write-Host "================================================"
Write-Host "  Setup completed successfully!" -ForegroundColor Green
Write-Host ""
Write-Host "  Next step - start the full dev stack:"
Write-Host "    powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 start"
Write-Host ""

if ($SeedData) {
    Write-Host "  Demo accounts loaded (all passwords: 123456):"
    Write-Host "    admin@eyewear.local"
    Write-Host "    manager@eyewear.local"
    Write-Host "    staff@eyewear.local"
    Write-Host "    customer1@eyewear.local"
    Write-Host ""
}

Write-Host "================================================"
Write-Host ""
