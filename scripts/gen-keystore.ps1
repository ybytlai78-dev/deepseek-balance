$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot\..\android\app

Write-Host "=== Generating signing keystore ===" -ForegroundColor Cyan
keytool -genkey -v `
  -keystore upload-keystore.jks `
  -alias upload `
  -keyalg RSA `
  -keysize 2048 `
  -validity 10000 `
  -dname "CN=DeepSeek Balance, OU=Dev, O=Personal, L=Beijing, ST=Beijing, C=CN" `
  -storepass "DeepSeek2025!" `
  -keypass "DeepSeek2025!"

if ($LASTEXITCODE -eq 0) {
    Write-Host "=== Keystore created: app/upload-keystore.jks ===" -ForegroundColor Green
} else {
    Write-Host "=== Failed to create keystore ===" -ForegroundColor Red
    exit 1
}
