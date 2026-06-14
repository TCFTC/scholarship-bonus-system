# 修复 XXL-JOB 任务中文描述（Windows 下勿用管道导入 SQL，会写成问号）
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$sql = Join-Path $root "db\11_xxl_job_tasks_refresh.sql"
$container = "scholarship-mysql"
$password = if ($env:MYSQL_ROOT_PASSWORD) { $env:MYSQL_ROOT_PASSWORD } else { "123456" }

docker cp $sql "${container}:/tmp/11_xxl_job_tasks_refresh.sql"
docker exec $container sh -c "mysql -uroot -p${password} --default-character-set=utf8mb4 < /tmp/11_xxl_job_tasks_refresh.sql"
Write-Host "XXL-JOB 任务已刷新，请打开 http://localhost:8088/xxl-job-admin 查看任务描述。"
