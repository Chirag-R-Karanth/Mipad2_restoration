param(
    [string]$Adb = "adb",
    [string]$Output = "local-reports/device-audit.json"
)
$ErrorActionPreference = "Stop"
# No ExecutionPolicy changes, installation, reboot or other device mutations.
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
try {
    python (Join-Path $PSScriptRoot "audit.py") --adb $Adb --output $Output
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
