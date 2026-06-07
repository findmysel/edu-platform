# ==============================================================
# Online Education Platform - One-Click Startup
# ==============================================================
$Root = $PSScriptRoot
$Frontend = Join-Path $Root "edu-frontend"

function Write-Step { param($m) Write-Host ""; Write-Host "[STEP] $m" -ForegroundColor Cyan }
function Write-Ok   { param($m) Write-Host "[  OK] $m" -ForegroundColor Green }
function Write-Warn { param($m) Write-Host "[WARN] $m" -ForegroundColor Yellow }
function Write-Fail { param($m) Write-Host "[FAIL] $m" -ForegroundColor Red }

function Wait-For-Port {
    param([string]$Addr = "localhost", [int]$Port, [string]$Svc, [int]$Timeout = 120)
    Write-Host "  Waiting $Svc (${Addr}:$Port) ..." -NoNewline
    $deadline = (Get-Date).AddSeconds($Timeout)
    while ((Get-Date) -lt $deadline) {
        try {
            $tcp = New-Object System.Net.Sockets.TcpClient
            $tcp.Connect($Addr, $Port)
            $tcp.Close()
            Write-Host " [OK]" -ForegroundColor Green
            return $true
        } catch {
            Write-Host "." -NoNewline
            Start-Sleep -Seconds 2
        }
    }
    Write-Host " [TIMEOUT]" -ForegroundColor Red
    return $false
}

# ---- Check tools ----
Write-Step "Checking required tools"
if (-not (Get-Command "docker" -ErrorAction SilentlyContinue)) {
    Write-Fail "Docker not found. Please install Docker Desktop."
    exit 1
}
Write-Ok "Docker found"

if (-not (Get-Command "mvn" -ErrorAction SilentlyContinue)) {
    Write-Fail "Maven not found. Please install Maven and add it to PATH."
    exit 1
}
Write-Ok "Maven found"

$HasNode = $false
if (Get-Command "node" -ErrorAction SilentlyContinue) {
    Write-Ok "Node.js found"
    $HasNode = $true
} else {
    Write-Warn "Node.js not found - frontend will be skipped."
}

# ---- Start middleware ----
Write-Step "Starting middleware (Docker Compose)"
Set-Location $Root
$running = (docker-compose ps --services --filter "status=running" 2>&1) -join ""
if ($running -notmatch "mysql") {
    Write-Host "  Starting Docker containers ..."
    docker-compose up -d
    if ($LASTEXITCODE -ne 0) {
        Write-Fail "docker-compose up failed."
        exit 1
    }
} else {
    Write-Ok "Docker containers already running"
}

# ---- Wait for ports ----
Write-Step "Waiting for middleware"
Wait-For-Port -Port 3306 -Svc "MySQL"    | Out-Null
Wait-For-Port -Port 6379 -Svc "Redis"    | Out-Null
Wait-For-Port -Port 8848 -Svc "Nacos"    | Out-Null
Wait-For-Port -Port 9876 -Svc "RocketMQ" | Out-Null
Wait-For-Port -Port 9000 -Svc "MinIO"    | Out-Null

Write-Host "  Waiting for Nacos HTTP API ..." -NoNewline
$nacosOk = $false
$dl = (Get-Date).AddSeconds(90)
while (-not $nacosOk -and (Get-Date) -lt $dl) {
    try {
        $r = Invoke-WebRequest -Uri "http://localhost:8848/nacos/v1/console/health/liveness" -TimeoutSec 3 -UseBasicParsing -ErrorAction Stop
        if ($r.StatusCode -eq 200) { $nacosOk = $true }
    } catch {
        Write-Host "." -NoNewline
        Start-Sleep -Seconds 3
    }
}
if ($nacosOk) { Write-Host " [OK]" -ForegroundColor Green } else { Write-Host " [TIMEOUT]" -ForegroundColor Red }

# ---- Build ----
Write-Step "Building project (skip tests)"
& mvn clean install -DskipTests -q
if ($LASTEXITCODE -ne 0) {
    Write-Fail "Maven build failed."
    exit 1
}
Write-Ok "Build successful"

# ---- Start services ----
Write-Step "Starting microservices"
$services = @(
    @{ Name = "User Service      (8081)"; Module = "edu-user" },
    @{ Name = "Live Service      (8082)"; Module = "edu-live" },
    @{ Name = "Interactive Svc   (8083)"; Module = "edu-interactive" },
    @{ Name = "Resource Service  (8084)"; Module = "edu-resource" },
    @{ Name = "Analytics Service (8085)"; Module = "edu-analytics" },
    @{ Name = "Notification Svc  (8086)"; Module = "edu-notification" },
    @{ Name = "API Gateway       (8080)"; Module = "edu-gateway" }
)

New-Item -ItemType Directory -Path (Join-Path $Root "logs") -Force | Out-Null
$procIds = @()
foreach ($svc in $services) {
    $args = "/k title $($svc.Name) & mvn -pl $($svc.Module) spring-boot:run"
    $proc = Start-Process -FilePath "cmd.exe" -ArgumentList $args -WorkingDirectory $Root -PassThru
    $procIds += $proc.Id
    Write-Host "  [+] $($svc.Name)  PID=$($proc.Id)" -ForegroundColor Green
    Start-Sleep -Seconds 2
}
$procIds -join "`n" | Out-File -FilePath (Join-Path $Root "logs\.pids") -Encoding UTF8

# ---- Wait for gateway ----
Write-Step "Waiting for API Gateway (8080)"
Wait-For-Port -Port 8080 -Svc "edu-gateway" -Timeout 300 | Out-Null

# ---- Start frontend ----
if ($HasNode) {
    Write-Step "Starting frontend (port 3000)"
    if (-not (Test-Path (Join-Path $Frontend "node_modules"))) {
        $fa = "/k title Frontend (3000) & npm install & npm run dev"
    } else {
        $fa = "/k title Frontend (3000) & npm run dev"
    }
    Start-Process -FilePath "cmd.exe" -ArgumentList $fa -WorkingDirectory $Frontend | Out-Null
    Write-Ok "Frontend starting ..."
}

# ---- Done ----
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Platform is UP!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Frontend   : http://localhost:3000"
Write-Host "  API Gateway: http://localhost:8080"
Write-Host "  Nacos UI   : http://localhost:8848/nacos  (nacos/nacos)"
Write-Host "  MinIO UI   : http://localhost:9001        (minioadmin/minioadmin123)"
Write-Host "  API Docs   : http://localhost:8081/doc.html"
Write-Host "  Admin      : admin / admin123456" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Logs  : $Root\logs\"
Write-Host "  Stop  : .\stop.ps1"
Write-Host ""