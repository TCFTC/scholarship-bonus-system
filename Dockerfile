# ============================================================
# 奖助学金管理系统 - 多阶段 Docker 构建
# ============================================================

# ---------- Stage 1: 构建前端 ----------
# 必须用 Debian 基础镜像！rolldown-vite 是 Rust 二进制，Alpine(musl)不兼容
# 国内服务器可用 DaoCloud 镜像；海外可改回 node:20
FROM docker.m.daocloud.io/library/node:20 AS frontend-builder

WORKDIR /build

# 构建 admin 后台前端
COPY src/main/resources/admin/package.json src/main/resources/admin/package-lock.json* /build/admin/
RUN cd /build/admin && npm install --legacy-peer-deps

COPY src/main/resources/admin/ /build/admin/
RUN cd /build/admin && rm -rf node_modules/.vite && npm run build

# 构建 front 前台前端
COPY src/main/resources/front/package.json src/main/resources/front/package-lock.json* /build/front/
RUN cd /build/front && npm install --legacy-peer-deps

COPY src/main/resources/front/ /build/front/
RUN cd /build/front && rm -rf node_modules/.vite && npm run build

# ---------- Stage 2: Maven 构建 ----------
FROM docker.m.daocloud.io/library/maven:3.9-eclipse-temurin-17-alpine AS backend-builder

WORKDIR /build

COPY pom.xml .
RUN mvn dependency:go-offline -DskipTests -q || true

COPY src/ ./src/
COPY --from=frontend-builder /build/admin/ ./src/main/resources/admin/
COPY --from=frontend-builder /build/front/ ./src/main/resources/front/

RUN mvn clean package -DskipTests -q

# ---------- Stage 3: 运行镜像 ----------
FROM docker.m.daocloud.io/eclipse-temurin:17-jre-alpine

WORKDIR /app

ENV TZ=Asia/Shanghai
RUN apk add --no-cache tzdata curl font-wqy-zenhei \
    && cp /usr/share/zoneinfo/${TZ} /etc/localtime \
    && echo "${TZ}" > /etc/timezone \
    && mkdir -p /app/upload /app/logs/xxl-job

COPY --from=backend-builder /build/target/springboot-bonus-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080 9999

HEALTHCHECK --interval=30s --timeout=10s --start-period=120s --retries=5 \
  CMD curl -f http://127.0.0.1:8080/springboot/ || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
