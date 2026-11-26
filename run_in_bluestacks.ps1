# Builds DeskPulse (optional -SkipBuild), launches BlueStacks Pie64, connects ADB, installs APK, and opens the app.
param(
    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"
$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$apkPath = Join-Path $projectDir "app\build\outputs\apk\debug\app-debug.apk"
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$bluestacksPlayer = "C:\Program Files\BlueStacks_nxt\HD-Player.exe"

if (-not $SkipBuild) {
    $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
    Push-Location $projectDir
    & .\gradlew.bat assembleDebug --no-daemon
    Pop-Location
}

if (-not (Get-Process -Name "HD-Player" -ErrorAction SilentlyContinue)) {
    Write-Host "Starting BlueStacks (Pie64)..."
    Start-Process -FilePath $bluestacksPlayer -ArgumentList "--instance Pie64"
    Start-Sleep -Seconds 15
}

$devicesOut = (& $adb devices) -join "`n"
$targetDevice = if ($devicesOut -match "emulator-5554\s+device") {
    "emulator-5554"
} else {
    & $adb connect 127.0.0.1:5555 | Out-Null
    "127.0.0.1:5555"
}

Write-Host "Using BlueStacks ADB device: $targetDevice"
& $adb -s $targetDevice wait-for-device

Write-Host "Installing DeskPulse APK..."
& $adb -s $targetDevice install -r $apkPath

Write-Host "Launching DeskPulse..."
& $adb -s $targetDevice shell am start -W -n "com.deskpulse.wellness/.MainActivity"
