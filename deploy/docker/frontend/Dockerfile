# ============================================================
# Frontend - Vue + Nginx 多阶段构建
# build context: 项目根目录 (AI-Native_Data-Hub/)
# ============================================================

# ---------- 阶段1: Node 编译 ----------
FROM node:20-alpine AS builder

WORKDIR /build

# 先复制 package.json，利用 Docker 缓存加速依赖安装
COPY frontend/package*.json ./
RUN npm install --registry=https://registry.npmmirror.com

# 复制源码并构建
COPY frontend/ .
RUN npm run build

# ---------- 阶段2: Nginx 运行 ----------
FROM nginx:alpine

# 复制构建产物到 nginx 静态目录
COPY --from=builder /build/dist /usr/share/nginx/html

# 复制自定义 nginx 配置（处理 SPA 路由 + API 代理）
COPY deploy/docker/frontend/nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
