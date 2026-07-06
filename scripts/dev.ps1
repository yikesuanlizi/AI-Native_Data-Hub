# ============================================================
# dev.ps1 —— DataHub 开发模式启动脚本（Windows PowerShell）
#
# 功能：
#   1. 启动中间件（复用 start.ps1 逻辑）
#   2. 后台启动 backend  ：mvn spring-boot:run
#   3. 后台启动 ai-service：mvn spring-boot:run
#   4. 后台启动 frontend ：npm run dev
#   5. 注册退出事件，Ctrl+C 时 kill 所有子进程
#
# 使用：直接运行 .\dev.ps1，Ctrl+C 退出会自动清理子进程。
# ============================================================

$ErrorActionPreference = "Stop"

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ProjectRoot = Split-Path -Parent $ScriptDir

# 子进程列表
$childJobs = @()
$childProcesses = @()

function Write-Step($msg) { Write-Host "[步骤] $msg" -ForegroundColor Yellow }
function Write-OK($msg)   { Write-Host "  [OK] $msg" -ForegroundColor Green }
function Write-Err($msg)  { Write-Host "  [错误] $msg" -ForegroundColor Red }

# ------------------------------------------------------------
# 清理函数：退出时 kill 所有后台进程
# ------------------------------------------------------------
function Stop-AllChildren {
    Write-Host ""
    Write-Host "[清理] 正在停止所有应用进程..." -ForegroundColor Yellow
    foreach ($proc in $childProcesses) {
        if ($proc -and -not $proc.HasExited) {
            Write-Host "  停止进程 PID=$($proc.Id)"
            try {
                # 杀死进程树（子进程也会被清理）
                Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue
            } catch {
                # 忽略错误
            }
        }
    }
    Write-Host "[清理] 完成。中间件仍在运行，可用 stop.ps1 停止。" -ForegroundColor Green
}

# 注册退出事件：脚本结束（含 Ctrl+C）时执行清理
$null = Register-EngineEvent PowerShell.Exiting -Action { Stop-AllChildren }

Write-Host "========================================" -ForegroundColor Green
Write-Host "  DataHub 开发模式启动脚本" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green

# ------------------------------------------------------------
# 1. 启动中间件（调用 start.ps1）
# ------------------------------------------------------------
Write-Step "[1/4] 启动中间件..."
& "$ScriptDir\start.ps1"
if ($LASTEXITCODE -ne 0) {
    Write-Err "中间件启动失败，终止开发模式。"
    exit 1
}
Write-OK "中间件已就绪。"

# ------------------------------------------------------------
# 2. 后台启动 backend
# ------------------------------------------------------------
Write-Step "[2/4] 启动 backend（mvn spring-boot:run）..."
$backendDir = Join-Path $ProjectRoot "backend"
$backendProc = Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" `
    -WorkingDirectory $backendDir -PassThru -NoNewWindow
$childProcesses += $backendProc
Write-OK "backend PID: $($backendProc.Id)"

# ------------------------------------------------------------
# 3. 后台启动 ai-service
# ------------------------------------------------------------
Write-Step "[3/4] 启动 ai-service（mvn spring-boot:run）..."
$aiDir = Join-Path $ProjectRoot "ai-service"
$aiProc = Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" `
    -WorkingDirectory $aiDir -PassThru -NoNewWindow
$childProcesses += $aiProc
Write-OK "ai-service PID: $($aiProc.Id)"

# ------------------------------------------------------------
# 4. 后台启动 frontend
# ------------------------------------------------------------
Write-Step "[4/4] 启动 frontend（npm run dev）..."
$frontendDir = Join-Path $ProjectRoot "frontend"
$frontendProc = Start-Process -FilePath "npm" -ArgumentList "run", "dev" `
    -WorkingDirectory $frontendDir -PassThru -NoNewWindow
$childProcesses += $frontendProc
Write-OK "frontend PID: $($frontendProc.Id)"

# ------------------------------------------------------------
# 打印访问地址 & 等待
# ------------------------------------------------------------
Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  开发模式已启动！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host "  Frontend (Vite) : http://localhost:5173" -ForegroundColor Cyan
Write-Host "  Backend API     : http://localhost:8080/api" -ForegroundColor Cyan
Write-Host "  Backend Swagger : http://localhost:8080/api/swagger-ui.html" -ForegroundColor Cyan
Write-Host "  AI Service API  : http://localhost:8081/ai" -ForegroundColor Cyan
Write-Host "  AI Swagger      : http://localhost:8081/ai/swagger-ui.html" -ForegroundColor Cyan
Write-Host ""
Write-Host "按 Ctrl+C 停止所有应用进程（中间件保留）。" -ForegroundColor Yellow
Write-Host ""

# 捕获 Ctrl+C：注册当前进程的 ConsoleCancel 事件
try {
    [Console]::TreatControlCAsInput = $false
    # 等待任意子进程退出；若全部退出则结束
    while ($childProcesses | Where-Object { -not $_.HasExited }) {
        Start-Sleep -Seconds 1
    }
} finally {
    Stop-AllChildren
    [Console]::TreatControlCAsInput = $false
}
