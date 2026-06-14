#!/usr/bin/env bash
# 云服务器：预拉国内镜像（DNS 修复后执行）
set -euo pipefail

pull() {
  echo "==> pull $1"
  docker pull "$1"
}

pull docker.m.daocloud.io/library/mysql:8.0
pull docker.m.daocloud.io/library/redis:7-alpine
pull docker.m.daocloud.io/library/rabbitmq:3-management-alpine
pull docker.m.daocloud.io/eclipse-temurin:17-jre-alpine
pull docker.m.daocloud.io/library/node:20
pull docker.m.daocloud.io/library/maven:3.9-eclipse-temurin-17-alpine

# 非 library 镜像
pull xuxueli/xxl-job-admin:2.4.1 || pull docker.m.daocloud.io/xuxueli/xxl-job-admin:2.4.1 || true
pull chromadb/chroma:latest || true

echo ""
echo "镜像预拉完成。可执行: sudo bash scripts/deploy-with-data.sh"
