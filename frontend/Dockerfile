# ============================================
# Epilogue Admin 前端 Dockerfile
# 多阶段构建：node 构建 + nginx 托管
# ============================================

# ---------- 阶段一：构建 ----------
FROM node:20-alpine AS builder

WORKDIR /build

# 先复制依赖文件（利用 Docker 缓存层）
COPY package*.json ./
RUN npm ci --quiet

# 复制源码并构建
COPY . .
RUN npm run build

# ---------- 阶段二：运行 ----------
FROM nginx:alpine

LABEL maintainer="epilogue"
LABEL description="Epilogue Admin Frontend"

# 复制自定义 nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 复制构建产物到 nginx 托管目录
COPY --from=builder /build/dist /usr/share/nginx/html

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=10s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:80/ || exit 1

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
