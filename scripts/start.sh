#!/bin/bash
# ============================================================
# start.sh —— DataHub 中间件启动脚本（Linux / macOS）
#
# 功能：
#   1. 检查 docker / docker compose 是否安装
#   2. 进入 deploy/docker 目录
#   3. 启动中间件（postgres redis kafka elasticsearch milvus minio clickhouse）
#   4. 等待 postgres 健康（pg_isready）
#   5. 执行 init-db.sql 初始化数据库（psql）
#   6. 打印各服务访问地址
# ============================================================
set -e

# ---- 颜色输出 ----
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# 脚本所在目录（scripts/），项目根目录为上一级
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
DOCKER_DIR="$PROJECT_ROOT/deploy/docker"
INIT_SQL="$SCRIPT_DIR/init-db.sql"

# 中间件服务列表
SERVICES=(postgres redis kafka elasticsearch milvus minio clickhouse)

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  DataHub 中间件启动脚本${NC}"
echo -e "${GREEN}========================================${NC}"

# ------------------------------------------------------------
# 1. 检查 docker 与 docker compose 是否安装
# ------------------------------------------------------------
echo -e "${YELLOW}[1/6] 检查依赖环境...${NC}"

if ! command -v docker &> /dev/null; then
    echo -e "${RED}错误：未检测到 docker，请先安装 Docker。${NC}"
    exit 1
fi
echo -e "  docker 已安装：$(docker --version)"

# 兼容 docker compose（v2 插件）与 docker-compose（v1 独立命令）
if docker compose version &> /dev/null; then
    COMPOSE_CMD="docker compose"
elif command -v docker-compose &> /dev/null; then
    COMPOSE_CMD="docker-compose"
else
    echo -e "${RED}错误：未检测到 docker compose，请安装 Docker Compose v2 或 docker-compose。${NC}"
    exit 1
fi
echo -e "  compose 已安装：$($COMPOSE_CMD version)"

# ------------------------------------------------------------
# 2. 进入 deploy/docker 目录
# ------------------------------------------------------------
echo -e "${YELLOW}[2/6] 切换到 docker-compose 目录...${NC}"
if [ ! -d "$DOCKER_DIR" ]; then
    echo -e "${RED}错误：docker-compose 目录不存在：$DOCKER_DIR${NC}"
    exit 1
fi
cd "$DOCKER_DIR"
echo -e "  当前目录：$(pwd)"

# ------------------------------------------------------------
# 3. 启动中间件
# ------------------------------------------------------------
echo -e "${YELLOW}[3/6] 启动中间件：${SERVICES[*]}${NC}"
$COMPOSE_CMD up -d "${SERVICES[@]}"
echo -e "${GREEN}  中间件启动命令已执行。${NC}"

# ------------------------------------------------------------
# 4. 等待 postgres 健康（pg_isready）
# ------------------------------------------------------------
echo -e "${YELLOW}[4/6] 等待 PostgreSQL 就绪...${NC}"
MAX_RETRY=60      # 最大重试次数
RETRY_INTERVAL=2  # 每次间隔秒数
READY=0

for i in $(seq 1 $MAX_RETRY); do
    # 通过 docker compose exec 调用 pg_isready 检查 postgres 是否可连
    if $COMPOSE_CMD exec -T postgres pg_isready -U datahub -d datahub &> /dev/null; then
        READY=1
        break
    fi
    echo -e "  等待中... ($i/$MAX_RETRY)"
    sleep $RETRY_INTERVAL
done

if [ $READY -eq 0 ]; then
    echo -e "${RED}错误：PostgreSQL 在 ${MAX_RETRY} 次重试后仍未就绪。${NC}"
    echo -e "${YELLOW}可用以下命令排查：docker compose logs postgres${NC}"
    exit 1
fi
echo -e "${GREEN}  PostgreSQL 已就绪。${NC}"

# ------------------------------------------------------------
# 5. 执行 init-db.sql 初始化数据库
# ------------------------------------------------------------
echo -e "${YELLOW}[5/6] 执行数据库初始化脚本...${NC}"
if [ -f "$INIT_SQL" ]; then
    # 通过 docker exec 将 sql 文件管道传入 psql
    $COMPOSE_CMD exec -T postgres psql -U datahub -d datahub < "$INIT_SQL"
    echo -e "${GREEN}  数据库初始化脚本执行完成：$INIT_SQL${NC}"
else
    echo -e "${YELLOW}  警告：未找到初始化脚本 $INIT_SQL，跳过数据库初始化。${NC}"
fi

# ------------------------------------------------------------
# 6. 打印各服务访问地址
# ------------------------------------------------------------
echo -e "${YELLOW}[6/6] 服务访问地址${NC}"
echo -e "${GREEN}========================================${NC}"
echo -e "  PostgreSQL      : localhost:5432   (db=datahub user=datahub)"
echo -e "  Redis           : localhost:6379"
echo -e "  Kafka           : localhost:9092"
echo -e "  Elasticsearch   : http://localhost:9200"
echo -e "  Milvus          : localhost:19530"
echo -e "  MinIO API       : http://localhost:9000   (user=minioadmin)"
echo -e "  MinIO Console   : http://localhost:9001"
echo -e "  ClickHouse      : http://localhost:8123"
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}所有中间件已启动！${NC}"
echo -e "${YELLOW}提示：应用请用 dev.sh 启动开发模式，或手动启动 backend/ai-service/frontend。${NC}"
