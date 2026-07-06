# ============================================================
# Backend - Spring Boot 多阶段构建
# build context: 项目根目录 (AI-Native_Data-Hub/)
# ============================================================

# ---------- 阶段1: Maven 编译 ----------
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

# 先复制 pom.xml，利用 Docker 缓存加速依赖下载
COPY backend/pom.xml .
RUN mvn dependency:go-offline -B

# 复制源码并编译（跳过测试）
COPY backend/src ./src
RUN mvn clean package -DskipTests -B

# ---------- 阶段2: JRE 运行 ----------
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# 复制编译产物
COPY --from=builder /build/target/datahub-backend.jar app.jar

# 时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

EXPOSE 8080

ENTRYPOINT ["java", \
  "-XX:MaxRAMPercentage=75.0", \
  "-XX:+UseG1GC", \
  "-XX:+UseVirtualThreads", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
