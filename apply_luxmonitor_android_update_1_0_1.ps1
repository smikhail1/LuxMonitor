param(
    [string]$ProjectRoot = "."
)

$ErrorActionPreference = "Stop"

Write-Host "=== LuxMonitor Android Update 1.0.1: grid voltage + UPS logic ===" -ForegroundColor Cyan

$root = Resolve-Path $ProjectRoot
Set-Location $root

if (!(Test-Path "app\src\main")) {
    Write-Host "ERROR: app\src\main not found. Run this script from Android project root." -ForegroundColor Red
    exit 1
}

$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
$backupDir = Join-Path $root "backups\android_update_1_0_1_$timestamp"
New-Item -ItemType Directory -Path $backupDir -Force | Out-Null

$files = @(
    "app\src\main\java\com\mikhail\luxmonitor\domain\model\EnergyFlowUiState.kt",
    "app\src\main\java\com\mikhail\luxmonitor\domain\mapper\DashboardMapper.kt",
    "app\src\main\java\com\mikhail\luxmonitor\feature_dashboard\ui\DashboardScreen.kt",
    "app\src\main\java\com\mikhail\luxmonitor\feature_dashboard\ui\EnergyFlowCard.kt"
)

Write-Host "[1/4] Backup files..." -ForegroundColor Yellow
foreach ($file in $files) {
    if (Test-Path $file) {
        $dest = Join-Path $backupDir $file
        New-Item -ItemType Directory -Path (Split-Path $dest) -Force | Out-Null
        Copy-Item $file $dest -Force
    }
}

Write-Host "[2/4] Applying patch files..." -ForegroundColor Yellow
foreach ($file in $files) {
    $src = Join-Path "patch" $file
    if (!(Test-Path $src)) {
        Write-Host "ERROR: missing patch file $src" -ForegroundColor Red
        exit 1
    }

    New-Item -ItemType Directory -Path (Split-Path $file) -Force | Out-Null
    Copy-Item $src $file -Force
}

Write-Host "[3/4] Gradle build check..." -ForegroundColor Yellow
if (Test-Path ".\gradlew.bat") {
    .\gradlew.bat assembleDebug
} else {
    Write-Host "gradlew.bat not found. Skipping command-line build. Use Android Studio: Sync + Rebuild Project." -ForegroundColor Yellow
}

Write-Host "[4/4] Done." -ForegroundColor Green
Write-Host "Backup created: $backupDir"
Write-Host ""
Write-Host "Next:"
Write-Host "1. Build -> Generate App Bundles or APKs -> Generate APKs"
Write-Host "2. Send app-debug.apk as update"
