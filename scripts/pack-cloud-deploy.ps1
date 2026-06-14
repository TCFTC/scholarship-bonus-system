# 生成本地/云服务器部署 zip（在项目根目录执行）
#   powershell -ExecutionPolicy Bypass -File scripts/pack-cloud-deploy.ps1
#   powershell -ExecutionPolicy Bypass -File scripts/pack-cloud-deploy.ps1 -IncludeData -IncludeUpload
param(
    [switch]$IncludeData,
    [switch]$IncludeUpload,
    [switch]$RuntimeOnly
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $Root

if ($IncludeData) {
    Write-Host "==> 导出数据库..."
    & (Join-Path $Root "scripts/export-local-db-for-cloud.ps1")
    if (-not (Test-Path "db/cloud_data_import.sql")) {
        throw "数据导出失败，未生成 db/cloud_data_import.sql"
    }
}

if ($RuntimeOnly) {
    Write-Host "==> 准备 runtime JAR（不在云服务器编译）..."
    & (Join-Path $Root "scripts/prepare-runtime-deploy.ps1")
}

$ZipName = "springboot-cloud-deploy.zip"
$ZipPath = Join-Path (Split-Path -Parent $Root) $ZipName
$Stage = Join-Path $env:TEMP "springboot-deploy-stage"

if (Test-Path $Stage) { Remove-Item -Recurse -Force $Stage }
New-Item -ItemType Directory -Path $Stage | Out-Null

$ExcludeDir = @(
    '.git', 'node_modules', '.idea', '.vscode', '.cursor',
    'logs', '.mvn/wrapper'
)
if (-not $RuntimeOnly) {
    $ExcludeDir += 'target'
}
if (-not $IncludeUpload) {
    $ExcludeDir += 'upload'
}

$ExcludeFile = @('*.zip', '*.log', '.DS_Store', 'Thumbs.db')

Get-ChildItem -Force | ForEach-Object {
    if ($ExcludeDir -contains $_.Name) { return }
    if ($_.Name -eq $ZipName) { return }
    Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $Stage $_.Name) -Recurse -Force
}

Get-ChildItem -Path $Stage -Recurse -Directory -Force | ForEach-Object {
    if ($_.Name -eq 'node_modules') {
        Remove-Item -LiteralPath $_.FullName -Recurse -Force -ErrorAction SilentlyContinue
        return
    }
  if ($_.Name -eq 'target' -and -not $RuntimeOnly) {
        Remove-Item -LiteralPath $_.FullName -Recurse -Force -ErrorAction SilentlyContinue
    }
}

# Linux 上 bash 无法执行 CRLF 脚本，打包前统一转为 LF
Get-ChildItem -Path $Stage -Recurse -Include *.sh -File | ForEach-Object {
    $text = [System.IO.File]::ReadAllText($_.FullName)
    $text = $text -replace "`r`n", "`n" -replace "`r", "`n"
    [System.IO.File]::WriteAllText($_.FullName, $text, (New-Object System.Text.UTF8Encoding $false))
}

if (Test-Path $ZipPath) { Remove-Item -Force $ZipPath }
Compress-Archive -Path (Join-Path $Stage '*') -DestinationPath $ZipPath -Force
Remove-Item -Recurse -Force $Stage

$size = [math]::Round((Get-Item $ZipPath).Length / 1MB, 2)
Write-Host ""
Write-Host "OK: $ZipPath ($size MB)"
Write-Host ""
Write-Host "上传到服务器后执行:"
Write-Host "  unzip -o springboot-cloud-deploy.zip -d ~/springboot"
Write-Host "  cd ~/springboot && cp env.server.example .env && sed -i 's/\r$//' .env scripts/*.sh"
if ($RuntimeOnly) {
    Write-Host "  sudo bash scripts/docker-pull-china.sh"
    Write-Host "  sudo bash scripts/deploy-with-data-runtime.sh"
} else {
    Write-Host "  sudo bash scripts/deploy-with-data.sh"
}
