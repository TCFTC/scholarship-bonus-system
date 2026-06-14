#!/usr/bin/env bash
# 在云服务器 ~/springboot 目录执行，将 db/cloud_data_import.sql 导入 MySQL
#   bash scripts/import-cloud-db.sh
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

IMPORT_FILE="${1:-db/cloud_data_import.sql}"
CONTAINER="${MYSQL_CONTAINER:-scholarship-mysql}"
DB="${MYSQL_DATABASE:-springboot3w7p13w26}"

if [[ ! -f "$IMPORT_FILE" ]]; then
  echo "错误: 未找到 $IMPORT_FILE"
  echo "请先在本地执行 scripts/export-local-db-for-cloud.ps1 并随 zip 上传。"
  exit 1
fi

if ! docker ps --format '{{.Names}}' | grep -qx "$CONTAINER"; then
  echo "错误: 容器 $CONTAINER 未运行，请先 docker compose up -d mysql"
  exit 1
fi

PW="$(docker exec "$CONTAINER" printenv MYSQL_ROOT_PASSWORD)"
echo "==> 等待 MySQL 就绪..."
for i in $(seq 1 60); do
  if docker exec "$CONTAINER" mysqladmin ping -h127.0.0.1 -uroot -p"$PW" --silent 2>/dev/null; then
    break
  fi
  sleep 2
done

echo "==> 导入 $IMPORT_FILE 到 $DB ..."
docker cp "$IMPORT_FILE" "${CONTAINER}:/tmp/cloud_data_import.sql"
docker exec "$CONTAINER" sh -c "mysql -uroot -p\"$PW\" $DB < /tmp/cloud_data_import.sql"

echo "==> 校验行数:"
docker exec "$CONTAINER" mysql -uroot -p"$PW" -N -e "
SELECT 'student', COUNT(*) FROM $DB.student
UNION ALL SELECT 'application_info', COUNT(*) FROM $DB.application_info
UNION ALL SELECT 'users', COUNT(*) FROM $DB.users;
"

echo ""
echo "完成。重启应用: docker compose restart app"
