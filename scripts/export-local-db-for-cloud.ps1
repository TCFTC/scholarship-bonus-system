# Export local DB for cloud import. Run from project root:
#   powershell -ExecutionPolicy Bypass -File scripts/export-local-db-for-cloud.ps1
param(
    [string]$OutputFile = "db/cloud_data_import.sql"
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $Root

$Db = "springboot3w7p13w26"
$User = "root"
$Pass = if ($env:MYSQL_ROOT_PASSWORD) { $env:MYSQL_ROOT_PASSWORD } else { "123456" }
$Container = if ($null -ne $env:MYSQL_CONTAINER) { $env:MYSQL_CONTAINER } else { "scholarship-mysql" }
$OutPath = Join-Path $Root $OutputFile
$OutDir = Split-Path -Parent $OutPath
if (-not (Test-Path $OutDir)) { New-Item -ItemType Directory -Path $OutDir | Out-Null }

$running = docker ps --format "{{.Names}}" 2>$null
$useDocker = $Container -and ($running -contains $Container)

if ($useDocker) {
    Write-Host "==> Export from Docker container $Container ..."
    docker exec $Container sh -c "mysqldump -u$User -p$Pass --single-transaction --routines --triggers --set-gtid-purged=OFF --default-character-set=utf8mb4 $Db > /tmp/cloud_export.sql"
    docker cp "${Container}:/tmp/cloud_export.sql" $OutPath
} else {
    $HostPort = if ($env:LOCAL_MYSQL_PORT) { $env:LOCAL_MYSQL_PORT } else { "3306" }
    Write-Host "==> Export from local MySQL port $HostPort ..."
    $client = Get-Command mysqldump -ErrorAction SilentlyContinue
    if (-not $client) {
        throw "mysqldump not found and container $Container is not running."
    }
    $env:MYSQL_PWD = $Pass
    & mysqldump -h127.0.0.1 -P$HostPort -u$User --password=$Pass --single-transaction --routines --triggers --set-gtid-purged=OFF --default-character-set=utf8mb4 $Db | Out-File -FilePath $OutPath -Encoding utf8
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
}

$sizeKb = [math]::Round((Get-Item $OutPath).Length / 1KB, 1)
Write-Host "Done: $OutPath ($sizeKb KB)"

Write-Host ""
Write-Host "Row counts:"
if ($useDocker) {
    docker exec $Container mysql -uroot -p$Pass -N -e "SELECT 'student', COUNT(*) FROM $Db.student UNION ALL SELECT 'application_info', COUNT(*) FROM $Db.application_info UNION ALL SELECT 'users', COUNT(*) FROM $Db.users;"
} else {
    $env:MYSQL_PWD = $Pass
    mysql -h127.0.0.1 -P$(if ($env:LOCAL_MYSQL_PORT) { $env:LOCAL_MYSQL_PORT } else { "3306" }) -u$User -N -e "SELECT 'student', COUNT(*) FROM $Db.student UNION ALL SELECT 'application_info', COUNT(*) FROM $Db.application_info UNION ALL SELECT 'users', COUNT(*) FROM $Db.users;"
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
}

Write-Host ""
Write-Host "Next: powershell -ExecutionPolicy Bypass -File scripts/pack-cloud-deploy.ps1 -IncludeData -IncludeUpload"
