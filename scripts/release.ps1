param(
    [string]$Version = "1.1.0",
    [string]$Notes = ""
)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot\..\android

$keystoreFile = "app\upload-keystore.jks"
if (-not (Test-Path $keystoreFile)) {
    Write-Host "[ERROR] Keystore not found: $keystoreFile" -ForegroundColor Red
    Write-Host "Run first: keytool -genkey -v -keystore app/upload-keystore.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000"
    exit 1
}

$tag = "v$Version"
$apkPath = "app\build\outputs\apk\release\app-release.apk"
$title = if ($Notes) { "v$Version — $Notes" } else { "v$Version" }

Write-Host "=== Building release APK ===" -ForegroundColor Cyan
& ./gradlew.bat assembleRelease
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

if (-not (Test-Path $apkPath)) {
    Write-Host "[ERROR] APK not found: $apkPath" -ForegroundColor Red
    exit 1
}

Write-Host "=== Creating GitHub Release $tag ===" -ForegroundColor Cyan
$releaseNotes = if ($Notes) { $Notes } else { "Release $tag" }
& gh release create $tag $apkPath --title $title --notes $releaseNotes
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "=== Done: $tag published ===" -ForegroundColor Green
