param(
    [string]$ProjectRoot = "."
)

$ErrorActionPreference = "Stop"

Write-Host "=== LuxMonitor Android Update: dashboard data thermal v2.1 ===" -ForegroundColor Cyan

$root = Resolve-Path $ProjectRoot
Set-Location $root

if (!(Test-Path "app\src\main")) {
    Write-Host "ERROR: app\src\main not found. Run this script from Android project root." -ForegroundColor Red
    exit 1
}

$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
$backupDir = Join-Path $root "backups\android_dashboard_data_thermal_$timestamp"
New-Item -ItemType Directory -Path $backupDir -Force | Out-Null

$files = @(
    "app\src\main\java\com\mikhail\luxmonitor\domain\model\EnergyFlowUiState.kt",
    "app\src\main\java\com\mikhail\luxmonitor\domain\mapper\DashboardMapper.kt",
    "app\src\main\java\com\mikhail\luxmonitor\feature_dashboard\ui\DashboardScreen.kt",
    "app\src\main\java\com\mikhail\luxmonitor\feature_dashboard\ui\EnergyFlowCard.kt"
)

Write-Host "[1/5] Backup files..." -ForegroundColor Yellow
foreach ($file in $files) {
    if (Test-Path $file) {
        $dest = Join-Path $backupDir $file
        New-Item -ItemType Directory -Path (Split-Path $dest) -Force | Out-Null
        Copy-Item $file $dest -Force
    }
}

Write-Host "[2/5] Applying patch files..." -ForegroundColor Yellow
foreach ($file in $files) {
    $src = Join-Path "patch" $file
    if (!(Test-Path $src)) {
        Write-Host "ERROR: missing patch file $src" -ForegroundColor Red
        exit 1
    }

    New-Item -ItemType Directory -Path (Split-Path $file) -Force | Out-Null
    Copy-Item $src $file -Force
}

Write-Host "[3/5] Static checks..." -ForegroundColor Yellow
$checks = @(
    @{ File = "app\src\main\java\com\mikhail\luxmonitor\domain\model\EnergyFlowUiState.kt"; Text = "batteryRemainingKwhText" },
    @{ File = "app\src\main\java\com\mikhail\luxmonitor\domain\model\EnergyFlowUiState.kt"; Text = "heatsink2TemperatureText" },
    @{ File = "app\src\main\java\com\mikhail\luxmonitor\domain\mapper\DashboardMapper.kt"; Text = "BATTERY_CAPACITY_KWH" },
    @{ File = "app\src\main\java\com\mikhail\luxmonitor\domain\mapper\DashboardMapper.kt"; Text = "pv1PowerText" },
    @{ File = "app\src\main\java\com\mikhail\luxmonitor\feature_dashboard\ui\DashboardScreen.kt"; Text = "line1 = flow.pvPowerText" },
    @{ File = "app\src\main\java\com\mikhail\luxmonitor\feature_dashboard\ui\DashboardScreen.kt"; Text = "line2 = flow.pv1PowerText" },
    @{ File = "app\src\main\java\com\mikhail\luxmonitor\feature_dashboard\ui\EnergyFlowCard.kt"; Text = "ThermalCard" },
    @{ File = "app\src\main\java\com\mikhail\luxmonitor\feature_dashboard\ui\EnergyFlowCard.kt"; Text = "heatsink2" }
)

foreach ($check in $checks) {
    $content = Get-Content $check.File -Raw -Encoding UTF8
    if (!$content.Contains($check.Text)) {
        Write-Host "ERROR: check failed for $($check.File): missing '$($check.Text)'" -ForegroundColor Red
        exit 1
    }
}

Write-Host "[4/5] Gradle build check..." -ForegroundColor Yellow
if (Test-Path ".\gradlew.bat") {
    .\gradlew.bat assembleDebug
} else {
    Write-Host "gradlew.bat not found. Skipping command-line build. Use Android Studio: Sync + Rebuild Project." -ForegroundColor Yellow
}

Write-Host "[5/5] Done." -ForegroundColor Green
Write-Host "Backup created: $backupDir"
Write-Host ""
Write-Host "Next steps:"
Write-Host "1. Android Studio -> File -> Sync Project with Gradle Files"
Write-Host "2. Build -> Rebuild Project"
Write-Host "3. Run app and check Dashboard on Poco M4"
