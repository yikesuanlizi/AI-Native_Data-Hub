#!/bin/bash
# ============================================================
# dev.sh —— DataHub 开发模式启动脚本（Linux / macOS）
#
# 功能：
#   1. 启动中间件（复用 start.sh 逻辑）
#   2. 后台启动 backend  ：mvn spring-boot:run
#   3. 后台启动 ai-service：mvn spring-boot:run
#   4. 后台启动 frontend ：npm run dev
#   5. 用 trap 在脚本退出时 kill 所有子进程，避免残留
#
# 使用：直接运行 ./dev.sh，Ctrl+C 退出会自动清理子进程。
# ============================================================
set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
CYAN='\033[0;36m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

# 子进程 PID 列表
CHILD_PIDS=()

# ------------------------------------------------------------
# 清理函数：退出时 kill 所有后台子进程
# ------------------------------------------------------------
cleanup() {
    echo ""
    echo -e "${YELLOW}[清理] 正在停止所有应用进程...${NC}"
    for pid in "${CHILD_PIDS[@]}"; do
        if kill -0 "$pid" 2>/dev/null; then
            echo -e "  停止进程 $pid"
            kill "$pid" 2>/dev/null || true
        fi
    done
    # 等待子进程退出
    sleep 2
    # 若仍存活，强制 kill
    for pid in "${CHILD_PIDS[@]}"; do
        if kill -0 "$pid" 2>/dev/null; then
            echo -e "  强制终止进程 $pid"
            kill -9 "$pid" 2>/dev/null || true
        fi
    done
    echo -e "${GREEN}[清理] 完成。中间件仍在运行，可用 stop.sh 停止。${NC}"
    exit 0
}

# 捕获退出信号（Ctrl+C / 正常退出 / 异常退出）
trap cleanup EXIT INT TERM

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  DataHub 开发模式启动脚本${NC}"
echo -e "${GREEN}========================================${NC}"

# ------------------------------------------------------------
# 1. 启动中间件（调用 start.sh）
# ------------------------------------------------------------
echo -e "${YELLOW}[1/4] 启动中间件...${NC}"
bash "$SCRIPT_DIR/start.sh"
echo -e "${GREEN}  中间件已就绪。${NC}"

# ------------------------------------------------------------
# 2. 后台启动 backend
# ------------------------------------------------------------
echo -e "${YELLOW}[2/4] 启动 backend（mvn spring-boot:run）...${NC}"
(
    cd "$PROJECT_ROOT/backend"
    mvn spring-boot:run
) &
BACKEND_PID=$!
CHILD_PIDS+=("$BACKEND_PID")
echo -e "  backend PID: $BACKEND_PID"

# ------------------------------------------------------------
# 3. 后台启动 ai-service
# ------------------------------------------------------------
echo -e "${YELLOW}[3/4] 启动 ai-service（mvn spring-boot:run）...${NC}"
(
    cd "$PROJECT_ROOT/ai-service"
    mvn spring-boot:run
) &
AI_PID=$!
CHILD_PIDS+=("$AI_PID")
echo -e "  ai-service PID: $AI_PID"

# ------------------------------------------------------------
# 4. 后台启动 frontend
# ------------------------------------------------------------
echo -e "${YELLOW}[4/4] 启动 frontend（npm run dev）...${NC}"
(
    cd "$PROJECT_ROOT/frontend"
    npm run dev
) &
FRONTEND_PID=$!
CHILD_PIDS+=("$FRONTEND_PID")
echo -e "  frontend PID: $FRONTEND_PID"

# ------------------------------------------------------------
# 打印访问地址 & 等待子进程
# ------------------------------------------------------------
echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  开发模式已启动！${NC}"
echo -e "${GREEN}========================================${NC}"
echo -e "  ${CYAN}Frontend (Vite) : http://localhost:5173${NC}"
echo -e "  ${CYAN}Backend API     : http://localhost:8080/api${NC}"
echo -e "  ${CYAN}Backend Swagger : http://localhost:8080/api/swagger-ui.html${NC}"
echo -e "  ${CYAN}AI Service API  : http://localhost:8081/ai${NC}"
echo -e "  ${CYAN}AI Swagger      : http://localhost:8081/ai/swagger-ui.html${NC}"
echo -e ""
echo -e "${YELLOW}按 Ctrl+C 停止所有应用进程（中间件保留）。${NC}"
echo ""

# 等待任意子进程退出（若某个应用崩溃，整个脚本退出并触发清理）
wait -n "$BACKEND_PID" "$AI_PID" "$FRONTEND_PID" 2>/dev/null || true
echo -e "${YELLOW}[警告] 检测到某个应用进程已退出，开始清理...${NC}"
