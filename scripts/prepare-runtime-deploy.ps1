# Extract JAR from local scholarship-app for cloud runtime deploy
#   powershell -ExecutionPolicy Bypass -File scripts/prepare-runtime-deploy.ps1
$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $Root

$Container = "scholarship-app"
$JarName = "springboot-bonus-0.0.1-SNAPSHOT.jar"
$TargetDir = Join-Path $Root "target"
$JarPath = Join-Path $TargetDir $JarName

New-Item -ItemType Directory -Path $TargetDir -Force | Out-Null

$running = docker ps --format "{{.Names}}" 2>$null
if ($running -contains $Container) {
    Write-Host "==> Copy app.jar from $Container ..."
    docker cp "${Container}:/app/app.jar" $JarPath
} elseif (Test-Path (Join-Path $Root "pom.xml")) {
    Write-Host "==> Container not running, try mvn package ..."
    mvn clean package -DskipTests -q
    if (-not (Test-Path $JarPath)) {
        throw "Build failed: $JarPath not found. Start local docker compose first."
    }
} else {
    throw "Container $Container not running and pom.xml missing."
}

$sizeMb = [math]::Round((Get-Item $JarPath).Length / 1MB, 2)
Write-Host "OK: $JarPath ($sizeMb MB)"
