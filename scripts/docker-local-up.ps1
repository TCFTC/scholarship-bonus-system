# 本地全 Docker 启动（先 mvn 打包，再用轻量镜像运行）
$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $Root

if (-not (Test-Path ".env")) {
    Copy-Item "env.local.example" ".env"
    Write-Host "已从 env.local.example 创建 .env"
}

Write-Host "==> Maven 打包..."
mvn clean package -DskipTests -q
if (-not (Test-Path "target/springboot-bonus-0.0.1-SNAPSHOT.jar")) {
    throw "未找到 target/springboot-bonus-0.0.1-SNAPSHOT.jar"
}

Write-Host "==> 构建并启动 Docker 栈..."
docker compose -f docker-compose.yml -f docker-compose.local.yml up -d --build

Write-Host ""
Write-Host "等待 MySQL 与应用启动（约 2~3 分钟）..."
Start-Sleep -Seconds 120

docker compose -f docker-compose.yml -f docker-compose.local.yml ps
Write-Host ""
docker compose -f docker-compose.yml -f docker-compose.local.yml logs app --tail 15

try {
    $code = (Invoke-WebRequest -Uri "http://127.0.0.1:8080/springboot/" -UseBasicParsing -TimeoutSec 5).StatusCode
    Write-Host "`nHTTP $code  ->  http://localhost:8080/springboot/"
} catch {
    Write-Host "`n808 rules 启动中，请稍后: docker compose -f docker-compose.yml -f docker-compose.local.yml logs -f app"
}
