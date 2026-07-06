#!/bin/bash
# ============================================================
# stop.sh —— DataHub 中间件停止脚本（Linux / macOS）
#
# 功能：
#   1. 检查 docker / docker compose
#   2. 进入 deploy/docker 目录
#   3. 停止并清理中间件容器（保留数据卷）
# ============================================================
set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
DOCKER_DIR="$PROJECT_ROOT/deploy/docker"

SERVICES=(postgres redis kafka elasticsearch milvus minio clickhouse)

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  DataHub 中间件停止脚本${NC}"
echo -e "${GREEN}========================================${NC}"

# ------------------------------------------------------------
# 1. 检查 docker / docker compose
# ------------------------------------------------------------
echo -e "${YELLOW}[1/3] 检查依赖环境...${NC}"

if ! command -v docker &> /dev/null; then
    echo -e "${RED}错误：未检测到 docker。${NC}"
    exit 1
fi

if docker compose version &> /dev/null; then
    COMPOSE_CMD="docker compose"
elif command -v docker-compose &> /dev/null; then
    COMPOSE_CMD="docker-compose"
else
    echo -e "${RED}错误：未检测到 docker compose。${NC}"
    exit 1
fi
echo -e "  compose 已就绪：$COMPOSE_CMD"

# ------------------------------------------------------------
# 2. 进入 docker-compose 目录
# ------------------------------------------------------------
echo -e "${YELLOW}[2/3] 切换到 docker-compose 目录...${NC}"
if [ ! -d "$DOCKER_DIR" ]; then
    echo -e "${RED}错误：docker-compose 目录不存在：$DOCKER_DIR${NC}"
    exit 1
fi
cd "$DOCKER_DIR"
echo -e "  当前目录：$(pwd)"

# ------------------------------------------------------------
# 3. 停止中间件（保留数据卷，不执行 down -v）
# ------------------------------------------------------------
echo -e "${YELLOW}[3/3] 停止中间件：${SERVICES[*]}${NC}"
$COMPOSE_CMD stop "${SERVICES[@]}"
echo -e "${GREEN}  中间件已停止（数据卷保留）。${NC}"
echo -e "${YELLOW}  如需彻底清理数据：$COMPOSE_CMD down -v${NC}"
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}完成！${NC}"
