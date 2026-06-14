#!/usr/bin/env bash
# 云服务器：部署并导入本地数据（在 ~/springboot 解压后执行）
#   chmod +x scripts/deploy-with-data.sh
#   sudo bash scripts/deploy-with-data.sh
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

echo "==> 第一步：Docker 部署（会清空本项目 MySQL upload-data 等卷）"
bash scripts/server-fresh-deploy.sh

if [[ -f db/cloud_data_import.sql ]]; then
  echo ""
  echo "==> 第二步：导入业务数据"
  bash scripts/import-cloud-db.sh db/cloud_data_import.sql
  docker compose restart app
else
  echo ""
  echo "未找到 db/cloud_data_import.sql，跳过数据导入（仅使用初始化 SQL）。"
fi

if [[ -d upload ]] && [[ -n "$(ls -A upload 2>/dev/null || true)" ]]; then
  echo ""
  echo "==> 第三步：同步 upload 上传目录到容器卷"
  docker cp upload/. scholarship-app:/app/upload/
  echo "upload 目录已复制到 scholarship-app:/app/upload"
fi

echo ""
echo "全部完成。访问: http://你的公网IP:8080/springboot/"
