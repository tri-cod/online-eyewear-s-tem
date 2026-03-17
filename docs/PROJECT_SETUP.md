# Online Eyewear System — Project Setup Guide

> Last updated: March 2026  
> Stack: Spring Boot 3.5 · React 18 + TypeScript · PostgreSQL 14+

---

## Table of Contents

1. [Prerequisites](#1-prerequisites)
2. [Repository Structure](#2-repository-structure)
3. [Database Setup](#3-database-setup)
4. [Backend Setup](#4-backend-setup)
5. [Frontend Setup](#5-frontend-setup)
6. [Running the Full Stack](#6-running-the-full-stack)
7. [Demo Accounts](#7-demo-accounts)
8. [API Documentation (Swagger)](#8-api-documentation-swagger)
9. [Environment Variables Reference](#9-environment-variables-reference)
10. [Production Build](#10-production-build)
11. [Troubleshooting](#11-troubleshooting)

---

## 1. Prerequisites

Make sure the following tools are installed before starting:

| Tool | Minimum Version | Purpose |
|------|----------------|---------|
| **Java JDK** | 21 | Backend runtime |
| **Maven** | 3.9+ | Backend build tool |
| **Node.js** | 20 LTS or 22 | Frontend runtime |
| **npm** | 9+ | Frontend package manager |
| **Podman Desktop** | Latest | Local container runtime on Windows |
| **PostgreSQL** | 14+ *(or use container image)* | Database |
| **Git** | 2.x | Version control |

> **Note:** If Maven is not installed on your OS, you can use the Maven bundled with IntelliJ IDEA:  
> `C:\Program Files\JetBrains\IntelliJ IDEA <version>\plugins\maven\lib\maven3\bin\mvn.cmd`

---

## 2. Repository Structure

```
online-eyewear-system/
├── backend/                  # Spring Boot REST API
│   ├── src/main/java/
│   │   └── com/eyewear/
│   │       ├── config/       # Security, CORS, Swagger config
│   │       ├── common/       # Shared utils, response wrappers, exceptions
│   │       ├── security/     # JWT filter, CustomUserDetails
│   │       ├── seed/         # (optional) seed data runners
│   │       └── module/       # Business modules
│   │           ├── auth/
│   │           ├── user/
│   │           ├── category/
│   │           ├── product/
│   │           ├── lens/
│   │           ├── prescription/
│   │           ├── cart/
│   │           ├── order/
│   │           ├── promotion/
│   │           ├── returnrequest/
│   │           └── dashboard/
│   ├── src/main/resources/
│   │   ├── application.yml         # Base config (active profile = dev)
│   │   ├── application-dev.yml     # Dev datasource & JPA settings
│   │   └── data.sql                # Minimal bootstrap seed (roles only)
│   └── pom.xml
│
├── frontend/                 # React + TypeScript + Vite
│   ├── src/
│   │   ├── api/              # Axios API clients
│   │   ├── components/       # Reusable UI components
│   │   ├── context/          # Auth context
│   │   ├── layouts/          # Page layouts
│   │   ├── pages/            # Route pages
│   │   └── types/            # TypeScript type definitions
│   ├── package.json
│   └── vite.config.ts
│
├── database/                 # SQL scripts
│   ├── data.sql              # Full PostgreSQL DDL schema
│   └── sample_data.sql       # Optional demo/sample data
├── docs/                     # Project documentation
├── online-eyewear-openapi.yaml   # Full OpenAPI 3.0 spec
└── README.md
```

---

## 3. Database Setup

### 3.1 Easiest way: PostgreSQL with Podman Compose (local)

This is the fastest local setup for demo/presentation when not using Docker.

Use `compose.podman.yml` at project root:

```powershell
podman machine init
podman machine start
podman compose -f .\compose.podman.yml up -d
podman compose -f .\compose.podman.yml ps
```

### 3.2 Import schema and sample data

Use scripts in `database/` (no local `psql` installation required):

```powershell
Get-Content .\database\data.sql | podman exec -i eyewear-postgres psql -U postgres -d eyewear_db
Get-Content .\database\sample_data.sql | podman exec -i eyewear-postgres psql -U postgres -d eyewear_db
```

Notes:
- `database/data.sql` = full schema (DDL)
- `database/sample_data.sql` = demo data for local testing/presentation
- `backend/src/main/resources/data.sql` = minimal bootstrap seed (roles only)

### 3.3 Frequently used Podman commands

```powershell
# Dừng database
podman stop eyewear-postgres

# Mở lại database
podman start eyewear-postgres

# Xem logs
podman logs eyewear-postgres

# Xóa hẳn container (khi cần làm lại từ đầu)
podman rm -f eyewear-postgres

# Hạ stack compose
podman compose -f .\compose.podman.yml down
```

### 3.4 Windows + Podman timezone note (important)

On some Windows environments, JVM/PostgreSQL negotiation may send legacy timezone alias `Asia/Saigon`.
PostgreSQL 14 in container can reject this value and backend startup fails with:

- `FATAL: invalid value for parameter "TimeZone": "Asia/Saigon"`

Current project hardening:
- `backend/src/main/java/com/eyewear/EyewearApplication.java` sets JVM default timezone to `UTC` at startup.

Quick verify commands:

```powershell
podman logs --tail 50 eyewear-postgres
```

If you still see the timezone error, restart backend after pulling latest code and ensure you are running the updated `EyewearApplication` class.

---

## 4. Backend Setup

### 4.1 Clone and navigate

```bash
cd backend
```

### 4.2 Configure environment

The backend reads database credentials from environment variables (with defaults for local dev):

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_USERNAME` | `postgres` | PostgreSQL username |
| `DB_PASSWORD` | `123456` | PostgreSQL password |

Set them in your terminal session or IDE run configuration:

**Windows (PowerShell):**
```powershell
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your_password"
```

**Linux / macOS:**
```bash
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
```

Or simply edit `src/main/resources/application-dev.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/eyewear_db
    username: postgres      # change this
    password: 123456        # change this
```

### 4.3 Build

```bash
mvn clean package -DskipTests
```

Or using IntelliJ's bundled Maven:

```powershell
$env:JAVA_HOME = "C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.4\jbr"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
& "C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.4\plugins\maven\lib\maven3\bin\mvn.cmd" `
  -f pom.xml clean package -DskipTests
```

### 4.4 Run

```bash
mvn spring-boot:run
```

Or run the packaged JAR:

```bash
java -jar target/eyewear-backend.jar
```

The backend starts on **http://localhost:8080**

### 4.5 Verify

```bash
curl http://localhost:8080/api/health
```

Expected response:
```json
{
  "success": true,
  "message": "Service is running",
  "data": { "status": "UP", "timestamp": "..." }
}
```

---

## 5. Frontend Setup

### 5.1 Navigate to frontend

```bash
cd frontend
```

### 5.2 Install dependencies

```bash
npm install
```

### 5.3 Configure API base URL

The frontend points to `http://localhost:8080` by default.  
If the backend runs on a different port, update `src/api/axiosClient.ts`:

```ts
const BASE_URL = 'http://localhost:8080/api';
```

### 5.4 Run development server

```bash
npm run dev
```

The frontend starts on **http://localhost:5173**

### 5.5 Production preview (local)

```bash
npm run preview
```

`npm run preview` is configured to auto-run `npm run build` first, so `dist/` is always generated before preview starts.

### 5.6 Open in browser

Navigate to http://localhost:5173

---

## 6. Running the Full Stack

Two helper scripts are provided under `scripts/`:

| Script | Purpose | When to use |
|--------|---------|-------------|
| `setup.ps1` | Prereq check, DB init, backend build, frontend install | **First time** after clone or zip extract |
| `dev-stack.ps1` | Start / stop / restart / status / logs | **Every day** once setup is done |

---

### 6.0 First-time setup (run once)

From project root:

```powershell
# Basic setup — schema only
powershell -ExecutionPolicy Bypass -File .\scripts\setup.ps1

# Setup + demo accounts & products
powershell -ExecutionPolicy Bypass -File .\scripts\setup.ps1 -SeedData
```

What `setup.ps1` does in order:

```
[1/5] Validates prerequisites     — podman, podman compose, java, mvn, node, npm
[2/5] Starts Podman machine       — podman machine init / start (if needed)
[3/5] Sets up PostgreSQL          — podman compose up, waits healthy, imports schema
[4/5] Builds backend              — mvn clean package -DskipTests
[5/5] Installs frontend           — npm install
```

Optional flags:

| Flag | Effect |
|------|--------|
| `-SeedData` | Also imports `database/sample_data.sql` (demo accounts & products) |
| `-SkipDB` | Skip DB container and schema import (already prepared) |
| `-SkipBuild` | Skip Maven build (jar already present in `target/`) |

---

### 6.1 Day-to-day start

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 start
```

Other commands:

```powershell
# Restart full stack (clean stop -> start)
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 restart

# Check stack status
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 status

# Show recent backend/frontend logs
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 logs

# Stop frontend + backend + postgres container
powershell -ExecutionPolicy Bypass -File .\scripts\dev-stack.ps1 stop
```

`dev-stack.ps1` start behavior:

```
[0/3] Ensures Podman machine is running
[1/3] Starts PostgreSQL via podman compose  (compose.podman.yml)
[2/3] Starts backend  — mvn spring-boot:run on port 8080
[3/3] Starts frontend — npm run dev on port 5173
```

- PIDs are stored in `.runtime/dev-stack.json`
- Logs are written to `logs/`
- Port `8080` conflict from a stale project backend is resolved automatically

**Startup checklist:**
- [ ] `setup.ps1` was run at least once (node_modules and jar present)
- [ ] PostgreSQL container `eyewear_db` schema has been imported
- [ ] `DB_USERNAME` / `DB_PASSWORD` env vars are set (or left as defaults in yml)
- [ ] Backend health check returns `UP`
- [ ] Frontend dev server starts without errors

### 6.1 Quick health checks (Backend + Frontend)

Run these commands from project root to quickly validate local stack health.

```powershell
# 1) PostgreSQL container should be Up/healthy
podman ps --filter "name=eyewear-postgres"

# 2) Backend should respond (200 expected)
Invoke-WebRequest -Uri "http://localhost:8080/api/health" -UseBasicParsing | Select-Object -ExpandProperty StatusCode

# 3) Frontend dev server should respond (200 expected)
Invoke-WebRequest -Uri "http://localhost:5173" -UseBasicParsing | Select-Object -ExpandProperty StatusCode

# 4) Frontend preview server should respond (200 expected, after running npm run preview)
Invoke-WebRequest -Uri "http://localhost:4173" -UseBasicParsing | Select-Object -ExpandProperty StatusCode
```

If any command fails:
- Check section `11. Troubleshooting` in this document.
- For timezone startup issues on Windows + Podman, review section `3.4 Windows + Podman timezone note (important)`.

### 6.2 Login quick test (seeded account)

Use this to quickly validate auth flow after DB seed and backend startup.

```powershell
$body = '{"email":"admin@eyewear.local","password":"123456"}'
$resp = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method Post -ContentType "application/json" -Body $body -UseBasicParsing
$resp.StatusCode
($resp.Content | ConvertFrom-Json).success
```

Expected result:
- HTTP status `200`
- `success = true`

If login fails with `401`:
- Ensure you are using seeded `@eyewear.local` accounts.
- Re-apply `database/sample_data.sql` or run the password reset SQL in `docs/USER_GUIDE.md`.

---

## 7. Demo Accounts

If you loaded `database/sample_data.sql`, these seeded accounts are available by default:

| Email | Password | Role |
|-------|----------|------|
| `admin@eyewear.local` | `123456` | ADMIN |
| `manager@eyewear.local` | `123456` | MANAGER |
| `staff@eyewear.local` | `123456` | SALES_STAFF |
| `customer1@eyewear.local` | `123456` | CUSTOMER |

If you register additional accounts via `POST /api/auth/register` or UI, update roles via admin panel or SQL. Example:

```sql
-- After registering accounts via API, update roles:
UPDATE user_roles ur
SET role_id = (SELECT id FROM roles WHERE name = 'ADMIN')
FROM users u
WHERE ur.user_id = u.id AND u.email = 'admin@eyewear.local';
```

---

## 8. API Documentation (Swagger)

Once the backend is running, access the interactive API docs at:

- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs
- **Full YAML spec:** `online-eyewear-openapi.yaml` (in project root)

To authenticate in Swagger UI:
1. Call `POST /api/auth/login`
2. Copy the `accessToken` from the response
3. Click **Authorize** button → enter `Bearer <token>`

---

## 9. Environment Variables Reference

### Backend (`application-dev.yml`)

| Property | Default | Description |
|----------|---------|-------------|
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/eyewear_db` | DB connection URL |
| `spring.datasource.username` | `${DB_USERNAME:postgres}` | DB username |
| `spring.datasource.password` | `${DB_PASSWORD:123456}` | DB password |
| `spring.jpa.hibernate.ddl-auto` | `update` | Schema management |
| `spring.sql.init.mode` | `always` *(recommended in dev)* | Auto-run `backend/src/main/resources/data.sql` |
| `app.jwt.secret` | *(base64 key)* | JWT signing secret |
| `app.jwt.expiration` | `86400000` | JWT expiry in ms (24h) |
| `server.port` | `8080` | Backend port |

### Frontend (`vite.config.ts` / `axiosClient.ts`)

| Variable | Default | Description |
|----------|---------|-------------|
| API Base URL | `http://localhost:8080/api` | Backend API endpoint |
| Dev server port | `5173` | Frontend port |

---

## 10. Production Build

### Backend

```bash
mvn clean package -DskipTests
java -jar target/eyewear-backend.jar \
  --spring.datasource.url=jdbc:postgresql://<host>:5432/eyewear_db \
  --spring.datasource.username=<user> \
  --spring.datasource.password=<pass> \
  --app.jwt.secret=<your-strong-secret>
```

### Frontend

```bash
npm run build
# Output in dist/ folder
# Serve with nginx, Apache, or any static file server
```

---

## 11. Troubleshooting

### Backend won't start — "could not connect to server"
- Verify PostgreSQL is running: `pg_ctl status` or check Services
- Verify database exists: `psql -U postgres -l | grep eyewear_db`
- Check username/password in `application-dev.yml`

### "Table does not exist" at startup
- This happens if `ddl-auto` is set to `validate` — change to `update`
- Or manually run the DDL from `database/data.sql`

### Podman PostgreSQL container does not start
- Check logs: `podman logs eyewear-postgres`
- Check port conflict on `5432` and change mapping if needed (e.g. `-p 5433:5432`)
- Start existing stopped container: `podman start eyewear-postgres`

### Backend fails at startup with `TimeZone: "Asia/Saigon"`
- Root cause: timezone alias mismatch in some Windows + Podman setups
- Ensure latest backend code is used (`EyewearApplication` sets JVM timezone to `UTC`)
- Rebuild/restart backend, then verify DB logs: `podman logs --tail 50 eyewear-postgres`

### CORS error from frontend
- Backend CORS is configured in `CorsConfig.java` allowing `http://localhost:5173`
- If frontend runs on a different port, update `CorsConfig.java`

### `npm run preview` fails with `The directory "dist" does not exist`
- Use `npm run preview` (it now auto-builds `dist/` before preview)
- If build still fails, run `npm run build` directly to inspect TypeScript/Vite errors first

### JWT authentication fails
- Ensure the `Authorization: Bearer <token>` header is sent
- Token expires after 24 hours — re-login to get a new token
- Check `app.jwt.secret` is set consistently

### Maven build fails — "JAVA_HOME not set"
- Set JAVA_HOME to a JDK 21 installation
- Use IntelliJ's bundled JBR (Java 21) if no system JDK is installed

### Port already in use
```powershell
# Find and kill process on port 8080 (Windows)
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

