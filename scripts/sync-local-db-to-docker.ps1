# 将本机 MySQL(3306) 的 springboot3w7p13w26 导入 Docker 容器 scholarship-mysql
# 用法: powershell -ExecutionPolicy Bypass -File scripts/sync-local-db-to-docker.ps1
$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $Root

$Container = "scholarship-mysql"
$Db = "springboot3w7p13w26"
$User = "root"
$Pass = if ($env:MYSQL_ROOT_PASSWORD) { $env:MYSQL_ROOT_PASSWORD } else { "123456" }
$HostPort = if ($env:LOCAL_MYSQL_PORT) { $env:LOCAL_MYSQL_PORT } else { "3306" }
$Stamp = Get-Date -Format "yyyyMMdd_HHmmss"
$DumpFile = "db/local_to_docker_$Stamp.sql"

if (-not (docker ps --format "{{.Names}}" | Select-String -Pattern "^$Container$")) {
    throw "容器 $Container 未运行，请先 docker compose up -d mysql"
}

Write-Host "==> 从本机 MySQL ${HostPort} 导出 $Db ..."
docker exec $Container sh -c "mysqldump -h host.docker.internal -P $HostPort -u$User -p$Pass --single-transaction --routines --triggers --set-gtid-purged=OFF --default-character-set=utf8mb4 $Db > /tmp/local_export.sql"
docker cp "${Container}:/tmp/local_export.sql" $DumpFile
Write-Host "导出完成: $DumpFile"

Write-Host "==> 导入 Docker MySQL ..."
docker cp $DumpFile "${Container}:/tmp/import.sql"
docker exec $Container sh -c "mysql -u$User -p$Pass $Db < /tmp/import.sql"

Write-Host "==> 校验行数 (Docker):"
docker exec $Container mysql -u$User -p$Pass -N -e "SELECT 'student', COUNT(*) FROM $Db.student UNION ALL SELECT 'application_info', COUNT(*) FROM $Db.application_info UNION ALL SELECT 'users', COUNT(*) FROM $Db.users;"

Write-Host "`n完成。如需 app 重新读缓存可: docker compose restart app"
