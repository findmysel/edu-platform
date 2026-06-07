# ============================================================
# 在线教育直播互动平台 - 一键停止脚本 (PowerShell)
# ============================================================

$Root = $PSScriptRoot

function Write-Step { param($msg) Write-Host "`n[STEP] $msg" -ForegroundColor Cyan }
function Write-Ok   { param($msg) Write-Host "[  OK] $msg" -ForegroundColor Green }

# ============================================================
# 停止 Java 微服务进程
# ============================================================
Write-Step "停止微服务进程"

$pidFile = Join-Path $Root "logs\.pids"
if (Test-Path $pidFile) {
    $pids = Get-Content $pidFile
    foreach ($pid in $pids) {
        $pid = $pid.Trim()
        if ($pid -ne "") {
            try {
                Stop-Process -Id $pid -Force -ErrorAction SilentlyContinue
                Write-Ok "已停止进程 PID: $pid"
            } catch {}
        }
    }
    Remove-Item $pidFile -Force
}

# 通过端口杀进程（兜底）
$ports = @(8080, 8081, 8082, 8083, 8084, 8085, 8086)
foreach ($port in $ports) {
    $conn = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    if ($conn) {
        Stop-Process -Id $conn.OwningProcess -Force -ErrorAction SilentlyContinue
        Write-Ok "已释放端口 $port"
    }
}

# 停止前端 (3000)
$frontend = Get-NetTCPConnection -LocalPort 3000 -State Listen -ErrorAction SilentlyContinue
if ($frontend) {
    Stop-Process -Id $frontend.OwningProcess -Force -ErrorAction SilentlyContinue
    Write-Ok "已停止前端 (3000)"
}

# ============================================================
# 停止 Docker 中间件
# ============================================================
Write-Step "停止 Docker 中间件"
Set-Location $Root
docker-compose stop
Write-Ok "Docker 容器已停止（数据已保留）"

Write-Host ""
Write-Host "  平台已全部停止。" -ForegroundColor Green
Write-Host "  如需彻底删除数据卷，请执行: docker-compose down -v" -ForegroundColor Gray
Write-Host ""
