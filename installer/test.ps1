# Integration check: real Fabric CLI in a disposable launcher directory; never touches user worlds.
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
$root = Split-Path -Parent $PSScriptRoot
$bundle = Join-Path $root 'build/installer/bundle'
$minecraft = Join-Path $root ('build/installer/test-launcher-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Force $minecraft | Out-Null
$profile = Join-Path $minecraft 'launcher_profiles.json'
'{"profiles":{"existing":{"name":"Keep me","type":"custom","lastVersionId":"1.21.11"}},"settings":{"enableSnapshots":false}}' |
    Set-Content -LiteralPath $profile -Encoding UTF8
$original = [IO.File]::ReadAllText($profile)
$setup = Join-Path $root 'build/installer/VoidWare-Setup-windows-x64.exe'
$process = Start-Process -FilePath $setup -ArgumentList @('/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART',('/DIR="' + $minecraft + '"'),('/LOG="' + (Join-Path $minecraft 'setup.log') + '"')) -WindowStyle Hidden -Wait -PassThru
if ($process.ExitCode -ne 0) { throw "Setup executable failed with exit code $($process.ExitCode); see $minecraft/setup.log" }
$installed = Get-Content -LiteralPath $profile -Raw | ConvertFrom-Json
if ($installed.profiles.existing.name -ne 'Keep me' -or $installed.settings.enableSnapshots -ne $false) { throw 'Existing launcher settings changed.' }
if ($installed.profiles.'voidware-1.21.11'.gameDir -ne (Join-Path $minecraft 'voidware')) { throw 'Separate game directory was not configured.' }
foreach ($name in @('voidware.jar','fabric-api.jar','modmenu.jar','placeholder-api.jar')) {
    if ((Get-FileHash (Join-Path $bundle $name)).Hash -ne (Get-FileHash (Join-Path $minecraft "voidware/mods/$name")).Hash) { throw "Mod installation failed: $name" }
}
$backup = Get-ChildItem -LiteralPath (Join-Path $minecraft 'voidware/installer-backups') -Directory | Select-Object -First 1
if ([IO.File]::ReadAllText((Join-Path $backup.FullName 'launcher_profiles.json')) -ne $original) { throw 'Original profile backup differs.' }
# Exercise update/backups and idempotence with the same pinned payload.
& (Join-Path $bundle 'Install.ps1') -MinecraftDirectory $minecraft
$again = Get-Content -LiteralPath $profile -Raw | ConvertFrom-Json
if (@($again.profiles.PSObject.Properties).Count -ne 2) { throw 'Reinstall duplicated or removed profiles.' }
# Corrupt payload must fail before modifying the destination. Restore payload even on failure.
$jar = Join-Path $bundle 'voidware.jar'
$bytes = [IO.File]::ReadAllBytes($jar)
$before = [IO.File]::ReadAllText($profile)
try {
    [IO.File]::WriteAllText($jar, 'corrupt')
    $rejected = $false
    try { & (Join-Path $bundle 'Install.ps1') -MinecraftDirectory $minecraft } catch { $rejected = $true }
    if (-not $rejected -or [IO.File]::ReadAllText($profile) -ne $before) { throw 'Corrupt payload was not safely rejected.' }
} finally { [IO.File]::WriteAllBytes($jar, $bytes) }
Write-Output 'PASS: Fabric installation, four mods, isolated profile, preserved settings/backups, reinstall and corrupt-payload rejection.'
