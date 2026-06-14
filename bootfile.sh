#!/bin/bash
# ============================================================
#  奖助学金管理系统 - 云服务器一键部署脚本
#  Spring Boot + MySQL + RabbitMQ + Redis + Vue3
# ============================================================
set -e

PROJECT_DIR=$(cd "$(dirname "$0")" && pwd)
APP_NAME="springboot-bonus"
JAR_FILE="$PROJECT_DIR/target/${APP_NAME}-0.0.1-SNAPSHOT.jar"

echo "=========================================="
echo "  奖助学金管理系统 部署脚本"
echo "=========================================="

# ---- 0. 检查依赖 ----
check_command() {
    if ! command -v "$1" &>/dev/null; then
        echo "[ERROR] 未找到命令: $1，请先安装"
        exit 1
    fi
}

check_command java
check_command mvn
# check_command node   # 如果服务器上需要重新构建前端才需要

JAVA_VER=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
echo "[INFO] Java version: $JAVA_VER"

# ---- 1. 数据库迁移 ----
echo ""
echo "[1/5] 执行数据库迁移..."
echo "请确保 MySQL 已运行，然后手动执行以下 SQL（或跳过）:"
echo "  source $PROJECT_DIR/db/migrate_systemnotice.sql"
echo ""
read -p "已执行数据库迁移？(y/n): " db_ok
if [ "$db_ok" != "y" ]; then
    echo "请先执行数据库迁移再继续"
    exit 1
fi

# ---- 2. 构建前端(可选，如果本地已构建则跳过) ----
echo ""
echo "[2/5] 构建前端资源..."
if [ -d "$PROJECT_DIR/src/main/resources/admin/node_modules" ]; then
    echo "  构建 admin 前端..."
    cd "$PROJECT_DIR/src/main/resources/admin"
    npx vite build
    # 复制 dist 到父目录供 Spring Boot 提供静态服务
    cp -rf dist/* ./
    echo "  admin 前端构建完成"
fi

if [ -d "$PROJECT_DIR/src/main/resources/front/node_modules" ]; then
    echo "  构建 front 前端..."
    cd "$PROJECT_DIR/src/main/resources/front"
    npx vite build
    cp -rf dist/* ./
    echo "  front 前端构建完成"
fi

cd "$PROJECT_DIR"

# ---- 3. 修改配置(提示) ----
echo ""
echo "[3/5] 检查 application.yml 配置..."
echo "请确认以下配置已修改为云服务器地址:"
echo "  - spring.datasource.url      (MySQL连接)"
echo "  - spring.rabbitmq.host       (RabbitMQ地址)"
echo "  - spring.redis.host          (Redis地址)"
echo "  - spring.mail.username       (邮箱账号)"
echo ""
read -p "配置已修改？(y/n): " config_ok
if [ "$config_ok" != "y" ]; then
    echo "请先修改 src/main/resources/application.yml 中的配置"
    exit 1
fi

# ---- 4. Maven 打包 ----
echo ""
echo "[4/5] Maven 打包..."
cd "$PROJECT_DIR"
mvn clean package -DskipTests

if [ ! -f "$JAR_FILE" ]; then
    echo "[ERROR] 打包失败，未找到 $JAR_FILE"
    exit 1
fi
echo "[INFO] 打包成功: $JAR_FILE"

# ---- 5. 启动服务 ----
echo ""
echo "[5/5] 启动 Spring Boot 服务..."
# 先停止旧进程
OLD_PID=$(ps aux | grep "${APP_NAME}" | grep -v grep | awk '{print $2}')
if [ -n "$OLD_PID" ]; then
    echo "停止旧进程: $OLD_PID"
    kill "$OLD_PID" 2>/dev/null
    sleep 2
fi

# 启动新进程
nohup java -jar "$JAR_FILE" > "$PROJECT_DIR/app.log" 2>&1 &
NEW_PID=$!
echo "服务已启动, PID: $NEW_PID"
echo "日志文件: $PROJECT_DIR/app.log"

sleep 5
if ps -p $NEW_PID > /dev/null 2>&1; then
    echo ""
    echo "=========================================="
    echo "  部署成功！"
    echo "=========================================="
    echo "  后台管理: http://服务器IP:8080/springboot/admin/index.html"
    echo "  前台门户: http://服务器IP:8080/springboot/front/index.html"
    echo "  后端API:  http://服务器IP:8080/springboot/"
    echo "  查看日志: tail -f $PROJECT_DIR/app.log"
    echo "=========================================="
else
    echo "[ERROR] 启动失败，请查看日志: $PROJECT_DIR/app.log"
    exit 1
fi
