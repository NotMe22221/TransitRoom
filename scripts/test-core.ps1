# Runs the pure-Kotlin transit math tests. No Android or PICO tooling needed.
#
# Usage (from the repository root):
#   powershell -ExecutionPolicy Bypass -File .\scripts\test-core.ps1
#
# Uses JAVA_HOME if set; otherwise falls back to the JDK that Android tooling installed
# under %LOCALAPPDATA%\Android\jdk (found on the original development machine).
#
# -UseWindowsTrustStore makes Java trust the same certificates Windows does. Needed on the
# original machine, whose network presents a certificate the bundled JDK trust store does
# not contain (Gradle failed with "PKIX path building failed"). TLS verification stays on.

param([switch]$UseWindowsTrustStore)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot

if (-not $env:JAVA_HOME) {
    $jdk = Get-ChildItem "$env:LOCALAPPDATA\Android\jdk" -Directory -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1
    if (-not $jdk) { throw 'No JDK found. Install JDK 17+ or set JAVA_HOME.' }
    $env:JAVA_HOME = $jdk.FullName
}
Write-Host "JAVA_HOME = $env:JAVA_HOME"

if ($UseWindowsTrustStore) {
    $env:JAVA_TOOL_OPTIONS = '-Djavax.net.ssl.trustStoreType=Windows-ROOT'
}

Push-Location $root
try {
    # --no-daemon: a background daemon keeps this script's output pipe open when it is
    # piped or captured (seen on the original machine), so the script appeared to hang.
    & .\gradlew.bat :transit-core:test --console=plain --no-daemon
    if ($LASTEXITCODE -ne 0) { throw "Tests failed (exit $LASTEXITCODE)" }
} finally {
    Pop-Location
}
