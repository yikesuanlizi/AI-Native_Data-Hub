# ============================================================
# stop.ps1 —— DataHub 中间件停止脚本（Windows PowerShell）
#
# 功能：
#   1. 检查 docker / docker compose
#   2. 进入 deploy/docker 目录
#   3. 停止中间件容器（保留数据卷）
# ============================================================

$ErrorActionPreference = "Stop"

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ProjectRoot = Split-Path -Parent $ScriptDir
$DockerDir = Join-Path $ProjectRoot "deploy\docker"

$Services = @("postgres", "redis", "kafka", "elasticsearch", "milvus", "minio", "clickhouse")

function Write-Step($msg) { Write-Host "[步骤] $msg" -ForegroundColor Yellow }
function Write-OK($msg)   { Write-Host "  [OK] $msg" -ForegroundColor Green }
function Write-Err($msg)  { Write-Host "  [错误] $msg" -ForegroundColor Red }

Write-Host "========================================" -ForegroundColor Green
Write-Host "  DataHub 中间件停止脚本" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green

# ------------------------------------------------------------
# 1. 检查 docker / docker compose
# ------------------------------------------------------------
Write-Step "[1/3] 检查依赖环境..."

$dockerCmd = Get-Command docker -ErrorAction SilentlyContinue
if (-not $dockerCmd) {
    Write-Err "未检测到 docker。"
    exit 1
}

$composeCmd = $null
docker compose version 2>$null | Out-Null
if ($LASTEXITCODE -eq 0) {
    $composeCmd = "docker compose"
} else {
    $testComposeV1 = Get-Command docker-compose -ErrorAction SilentlyContinue
    if ($testComposeV1) {
        $composeCmd = "docker-compose"
    } else {
        Write-Err "未检测到 docker compose。"
        exit 1
    }
}
Write-OK "compose 已就绪：$composeCmd"

# ------------------------------------------------------------
# 2. 进入 docker-compose 目录
# ------------------------------------------------------------
Write-Step "[2/3] 切换到 docker-compose 目录..."
if (-not (Test-Path $DockerDir)) {
    Write-Err "docker-compose 目录不存在：$DockerDir"
    exit 1
}
Set-Location $DockerDir
Write-OK "当前目录：$(Get-Location)"

# ------------------------------------------------------------
# 3. 停止中间件（保留数据卷，不执行 down -v）
# ------------------------------------------------------------
Write-Step "[3/3] 停止中间件：$($Services -join ' ')"
$servicesArg = $Services -join ' '
Invoke-Expression "$composeCmd stop $servicesArg"
if ($LASTEXITCODE -ne 0) {
    Write-Err "停止中间件失败。"
    exit 1
}
Write-OK "中间件已停止（数据卷保留）。"
Write-Host "  如需彻底清理数据：$composeCmd down -v" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Green
Write-Host "完成！" -ForegroundColor Green
