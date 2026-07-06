# ============================================================
# start.ps1 —— DataHub 中间件启动脚本（Windows PowerShell）
#
# 功能：
#   1. 检查 docker / docker compose 是否安装
#   2. 进入 deploy/docker 目录
#   3. 启动中间件（postgres redis kafka elasticsearch milvus minio clickhouse）
#   4. 等待 postgres 健康（pg_isready）
#   5. 执行 init-db.sql 初始化数据库（psql）
#   6. 打印各服务访问地址
# ============================================================

# 严格模式：遇到错误停止
$ErrorActionPreference = "Stop"

# 脚本所在目录（scripts/），项目根目录为上一级
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ProjectRoot = Split-Path -Parent $ScriptDir
$DockerDir = Join-Path $ProjectRoot "deploy\docker"
$InitSql = Join-Path $ScriptDir "init-db.sql"

# 中间件服务列表
$Services = @("postgres", "redis", "kafka", "elasticsearch", "milvus", "minio", "clickhouse")

function Write-Step($msg) { Write-Host "[步骤] $msg" -ForegroundColor Yellow }
function Write-OK($msg)   { Write-Host "  [OK] $msg" -ForegroundColor Green }
function Write-Err($msg)  { Write-Host "  [错误] $msg" -ForegroundColor Red }

Write-Host "========================================" -ForegroundColor Green
Write-Host "  DataHub 中间件启动脚本" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green

# ------------------------------------------------------------
# 1. 检查 docker 与 docker compose
# ------------------------------------------------------------
Write-Step "[1/6] 检查依赖环境..."

$dockerCmd = Get-Command docker -ErrorAction SilentlyContinue
if (-not $dockerCmd) {
    Write-Err "未检测到 docker，请先安装 Docker Desktop。"
    exit 1
}
Write-OK "docker 已安装：$(docker --version)"

# 兼容 docker compose（v2 插件）与 docker-compose（v1 独立命令）
$composeCmd = $null
$testCompose = docker compose version 2>$null
if ($LASTEXITCODE -eq 0) {
    $composeCmd = "docker compose"
} else {
    $testComposeV1 = Get-Command docker-compose -ErrorAction SilentlyContinue
    if ($testComposeV1) {
        $composeCmd = "docker-compose"
    } else {
        Write-Err "未检测到 docker compose，请安装 Docker Compose v2 或 docker-compose。"
        exit 1
    }
}
Write-OK "compose 已安装：$composeCmd"

# ------------------------------------------------------------
# 2. 进入 deploy/docker 目录
# ------------------------------------------------------------
Write-Step "[2/6] 切换到 docker-compose 目录..."
if (-not (Test-Path $DockerDir)) {
    Write-Err "docker-compose 目录不存在：$DockerDir"
    exit 1
}
Set-Location $DockerDir
Write-OK "当前目录：$(Get-Location)"

# ------------------------------------------------------------
# 3. 启动中间件
# ------------------------------------------------------------
Write-Step "[3/6] 启动中间件：$($Services -join ' ')"
$servicesArg = $Services -join ' '
Invoke-Expression "$composeCmd up -d $servicesArg"
if ($LASTEXITCODE -ne 0) {
    Write-Err "中间件启动失败。"
    exit 1
}
Write-OK "中间件启动命令已执行。"

# ------------------------------------------------------------
# 4. 等待 postgres 健康（pg_isready）
# ------------------------------------------------------------
Write-Step "[4/6] 等待 PostgreSQL 就绪..."
$maxRetry = 60
$retryInterval = 2
$ready = $false

for ($i = 1; $i -le $maxRetry; $i++) {
    # 通过 docker compose exec 调用 pg_isready 检查 postgres 是否可连
    $result = Invoke-Expression "$composeCmd exec -T postgres pg_isready -U datahub -d datahub" 2>$null
    if ($LASTEXITCODE -eq 0) {
        $ready = $true
        break
    }
    Write-Host "  等待中... ($i/$maxRetry)"
    Start-Sleep -Seconds $retryInterval
}

if (-not $ready) {
    Write-Err "PostgreSQL 在 $maxRetry 次重试后仍未就绪。"
    Write-Host "  可用以下命令排查：docker compose logs postgres" -ForegroundColor Yellow
    exit 1
}
Write-OK "PostgreSQL 已就绪。"

# ------------------------------------------------------------
# 5. 执行 init-db.sql 初始化数据库
# ------------------------------------------------------------
Write-Step "[5/6] 执行数据库初始化脚本..."
if (Test-Path $InitSql) {
    # 通过 docker exec 将 sql 文件内容传入 psql
    Get-Content $InitSql -Raw | Invoke-Expression "$composeCmd exec -T postgres psql -U datahub -d datahub"
    if ($LASTEXITCODE -ne 0) {
        Write-Err "数据库初始化脚本执行失败。"
        exit 1
    }
    Write-OK "数据库初始化脚本执行完成：$InitSql"
} else {
    Write-Host "  [警告] 未找到初始化脚本 $InitSql，跳过数据库初始化。" -ForegroundColor Yellow
}

# ------------------------------------------------------------
# 6. 打印各服务访问地址
# ------------------------------------------------------------
Write-Step "[6/6] 服务访问地址"
Write-Host "========================================" -ForegroundColor Green
Write-Host "  PostgreSQL      : localhost:5432   (db=datahub user=datahub)"
Write-Host "  Redis           : localhost:6379"
Write-Host "  Kafka           : localhost:9092"
Write-Host "  Elasticsearch   : http://localhost:9200"
Write-Host "  Milvus          : localhost:19530"
Write-Host "  MinIO API       : http://localhost:9000   (user=minioadmin)"
Write-Host "  MinIO Console   : http://localhost:9001"
Write-Host "  ClickHouse      : http://localhost:8123"
Write-Host "========================================" -ForegroundColor Green
Write-Host "所有中间件已启动！" -ForegroundColor Green
Write-Host "提示：应用请用 dev.ps1 启动开发模式，或手动启动 backend/ai-service/frontend。" -ForegroundColor Yellow
