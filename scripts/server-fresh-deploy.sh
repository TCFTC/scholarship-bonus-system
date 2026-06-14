#!/usr/bin/env bash
# 在云服务器 ~/springboot 目录执行：bash scripts/server-fresh-deploy.sh
# 会删除本项目的 Docker 数据卷（MySQL/Redis 等数据清空），然后按 .env 重新部署。
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

echo "==> 工作目录: $ROOT"

if [[ ! -f docker-compose.yml ]]; then
  echo "错误: 未找到 docker-compose.yml，请在项目根目录解压后再运行。"
  exit 1
fi

if [[ ! -f .env ]]; then
  if [[ -f env.server.example ]]; then
    cp env.server.example .env
    echo "已从 env.server.example 生成 .env（默认密码 123456）"
  else
    cp .env.example .env
    echo "已从 .env.example 生成 .env，请先编辑 MYSQL_ROOT_PASSWORD 再重新运行本脚本。"
    exit 1
  fi
fi

# 去掉 Windows 换行，避免密码变量带 \r
sed -i 's/\r$//' .env 2>/dev/null || sed -i '' 's/\r$//' .env 2>/dev/null || true

if grep -q '请改为强密码' .env 2>/dev/null; then
  echo "错误: .env 里 MYSQL_ROOT_PASSWORD 仍是占位符，请改为实际密码（建议 123456）。"
  exit 1
fi

# 复用宿主机 MinIO 时需要外部网络
if ! docker network inspect init_couple-net >/dev/null 2>&1; then
  echo "==> 创建 Docker 网络 init_couple-net（连接已有 couple-minio）"
  docker network create init_couple-net
fi

echo "==> 停止并删除容器与数据卷（mysql-data 等会清空）"
docker compose down -v --remove-orphans

echo "==> 构建并启动（不启动 compose 内 minio，使用已有 couple-minio）"
docker compose up -d --build

echo "==> 等待 MySQL 健康检查..."
for i in $(seq 1 60); do
  if docker compose ps mysql 2>/dev/null | grep -q healthy; then
    break
  fi
  sleep 2
done

echo "==> 检查 app 环境变量中的数据库密码"
docker exec scholarship-app printenv SPRING_DATASOURCE_PASSWORD || true

echo "==> 最近 app 日志（应出现 Started SpringbootSchemaApplication）"
sleep 5
docker compose logs app --tail 40

echo ""
echo "完成。浏览器访问: http://你的公网IP:8080/springboot/"
echo "若仍见 Access denied，请确认 .env 中 MYSQL_ROOT_PASSWORD=123456 且无引号、无空格。"
