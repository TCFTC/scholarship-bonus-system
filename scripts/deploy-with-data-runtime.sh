#!/usr/bin/env bash
# 云服务器 runtime 部署：使用本地已编译 JAR，不在服务器编译前端/Maven
#   sudo bash scripts/deploy-with-data-runtime.sh
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

for f in "$ROOT"/scripts/*.sh; do
  [ -f "$f" ] && sed -i 's/\r$//' "$f" 2>/dev/null || true
done
sed -i 's/\r$//' .env 2>/dev/null || true

JAR="target/springboot-bonus-0.0.1-SNAPSHOT.jar"
if [[ ! -f "$JAR" ]]; then
  echo "错误: 未找到 $JAR"
  echo "请在 Windows 本地执行:"
  echo "  scripts/prepare-runtime-deploy.ps1"
  echo "  scripts/pack-cloud-deploy.ps1 -RuntimeOnly -IncludeData -IncludeUpload"
  exit 1
fi

if [[ ! -f docker-compose.runtime.yml ]]; then
  echo "错误: 缺少 docker-compose.runtime.yml"
  exit 1
fi

export COMPOSE_FILE="docker-compose.yml:docker-compose.runtime.yml"

echo "==> runtime 模式：仅构建运行镜像（不编译前端）"

if [[ ! -f .env ]]; then
  cp env.server.example .env
fi

if ! docker network inspect init_couple-net >/dev/null 2>&1; then
  docker network create init_couple-net
fi

docker compose down -v --remove-orphans
docker compose up -d --build

echo "==> 等待 MySQL..."
for i in $(seq 1 60); do
  docker compose ps mysql 2>/dev/null | grep -q healthy && break
  sleep 2
done

if [[ -f db/cloud_data_import.sql ]]; then
  echo "==> 导入业务数据"
  bash scripts/import-cloud-db.sh db/cloud_data_import.sql
fi

if [[ -d upload ]] && [[ -n "$(ls -A upload 2>/dev/null || true)" ]]; then
  echo "==> 同步 upload"
  docker cp upload/. scholarship-app:/app/upload/
fi

docker compose restart app
sleep 8
docker compose logs app --tail 30

echo ""
echo "完成: http://你的公网IP:8080/springboot/"
