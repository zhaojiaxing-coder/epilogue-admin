# ============================================
# Epilogue Admin 后端 Dockerfile
# 多阶段构建：编译阶段 + 运行阶段
# ============================================

# ---------- 阶段一：构建 ----------
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /build

# 先复制 pom.xml 下载依赖（利用 Docker 缓存层）
COPY pom.xml .
COPY src ./src

# 使用 Maven Wrapper 或系统 Maven 打包
RUN apk add --no-cache maven && \
    mvn clean package -DskipTests -q && \
    mv target/*.jar app.jar

# ---------- 阶段二：运行 ----------
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="epilogue"
LABEL description="Epilogue Admin Backend"

WORKDIR /app

# 创建非 root 用户运行应用
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# 从构建阶段复制 jar
COPY --from=builder /build/app.jar app.jar

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:18080/actuator/health || exit 1

# 暴露端口
EXPOSE 18080

USER appuser

# JVM 参数优化（容器环境）
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
