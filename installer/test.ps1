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
$storeProfile = Join-Path $minecraft 'launcher_profiles_microsoft_store.json'
[IO.File]::WriteAllText($storeProfile, $original)
$unrelated = Join-Path $minecraft 'mods/keep-me.txt'
New-Item -ItemType Directory -Force (Split-Path $unrelated) | Out-Null
[IO.File]::WriteAllText($unrelated, 'Keep existing mods and worlds separate')
$setup = Join-Path $root 'build/installer/VoidWare-Setup-windows-x64.exe'
$process = Start-Process -FilePath $setup -ArgumentList @('/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART','/PROFILENAME="VoidWare - My World"',('/DIR="' + $minecraft + '"'),('/LOG="' + (Join-Path $minecraft 'setup.log') + '"')) -WindowStyle Hidden -Wait -PassThru
if ($process.ExitCode -ne 0) { throw "Setup executable failed with exit code $($process.ExitCode); see $minecraft/setup.log" }
$installed = Get-Content -LiteralPath $profile -Raw | ConvertFrom-Json
if ($installed.profiles.existing.name -ne 'Keep me' -or $installed.settings.enableSnapshots -ne $false) { throw 'Existing launcher settings changed.' }
if ($installed.profiles.'voidware-1.21.11'.gameDir -ne (Join-Path $minecraft 'voidware')) { throw 'Separate game directory was not configured.' }
foreach ($file in @($profile, $storeProfile)) {
    $value = (Get-Content -LiteralPath $file -Raw | ConvertFrom-Json).profiles.'voidware-1.21.11'
    if ($value.name -ne 'VoidWare - My World') { throw 'Custom launcher name was not applied.' }
    $icon = 'data:image/png;base64,' + [Convert]::ToBase64String([IO.File]::ReadAllBytes((Join-Path $bundle 'voidware-icon.png')))
    if ($value.icon -ne $icon) { throw 'Branded launcher icon was not applied.' }
}
if ([IO.File]::ReadAllText($unrelated) -ne 'Keep existing mods and worlds separate') { throw 'Unrelated Minecraft mods were changed.' }
foreach ($name in @('voidware.jar','fabric-api.jar','modmenu.jar','placeholder-api.jar')) {
    if ((Get-FileHash (Join-Path $bundle $name)).Hash -ne (Get-FileHash (Join-Path $minecraft "voidware/mods/$name")).Hash) { throw "Mod installation failed: $name" }
}
$backup = Get-ChildItem -LiteralPath (Join-Path $minecraft 'voidware/installer-backups') -Directory | Select-Object -First 1
if ([IO.File]::ReadAllText((Join-Path $backup.FullName 'launcher_profiles.json')) -ne $original) { throw 'Original profile backup differs.' }
# Exercise update/backups and idempotence with the same pinned payload.
$installed.profiles.'voidware-1.21.11' | Add-Member -NotePropertyName javaArgs -NotePropertyValue '-Xmx4G'
$installed | ConvertTo-Json -Depth 100 | Set-Content -LiteralPath $profile -Encoding UTF8
& (Join-Path $bundle 'Install.ps1') -MinecraftDirectory $minecraft
$again = Get-Content -LiteralPath $profile -Raw | ConvertFrom-Json
if (@($again.profiles.PSObject.Properties).Count -ne 2) { throw 'Reinstall duplicated or removed profiles.' }
if ($again.profiles.'voidware-1.21.11'.name -ne 'VoidWare - My World' -or $again.profiles.'voidware-1.21.11'.javaArgs -ne '-Xmx4G') { throw 'Reinstall lost custom profile options.' }
$process = Start-Process -FilePath $setup -ArgumentList @('/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART',('/DIR="' + $minecraft + '"')) -WindowStyle Hidden -Wait -PassThru
if ($process.ExitCode -ne 0) { throw 'Executable reinstall failed.' }
$again = Get-Content -LiteralPath $profile -Raw | ConvertFrom-Json
if ($again.profiles.'voidware-1.21.11'.name -ne 'VoidWare - My World' -or $again.profiles.'voidware-1.21.11'.javaArgs -ne '-Xmx4G' -or @($again.profiles.PSObject.Properties).Count -ne 2) { throw 'Executable reinstall reset custom settings or duplicated profiles.' }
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

# Detection is bounded to candidate roots and recognizes Store-only installations.
. (Join-Path $bundle 'Detect.ps1')
$storeOnly = Join-Path $root ('build/installer/test-store-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Force $storeOnly | Out-Null
[IO.File]::WriteAllText((Join-Path $storeOnly 'launcher_profiles_microsoft_store.json'), '{"profiles":{}}')
$found = @(Get-MinecraftDirectories -Roots @($minecraft, $storeOnly, $minecraft, (Join-Path $storeOnly 'missing')))
if ($found.Count -ne 2 -or $found[0] -ne $minecraft -or $found[1] -ne $storeOnly) { throw 'Launcher detection failed or duplicated a path.' }
$shortcutFolder = Join-Path $storeOnly 'shortcuts'
New-Item -ItemType Directory -Force $shortcutFolder | Out-Null
$shell = New-Object -ComObject WScript.Shell
$link = $shell.CreateShortcut((Join-Path $shortcutFolder 'Minecraft Launcher.lnk'))
$link.TargetPath = Join-Path $storeOnly 'MinecraftLauncher.exe'
$link.Arguments = '--workDir "' + $storeOnly + '"'
$link.Save()
[void][Runtime.InteropServices.Marshal]::ReleaseComObject($shell)
$shortcutFound = @(Get-MinecraftDirectories -Roots @((Join-Path $storeOnly 'missing')) -ShortcutFolders @($shortcutFolder))
if ($shortcutFound.Count -ne 1 -or $shortcutFound[0] -ne $storeOnly) { throw 'Custom shortcut workDir detection failed.' }

# Exercise the actual executable with auto-detection (no /DIR), isolated via APPDATA.
$autoAppData = Join-Path $root ('build/installer/test-auto-' + [char]0xE9 + '-' + [guid]::NewGuid().ToString('N'))
$autoMinecraft = Join-Path $autoAppData '.minecraft'
New-Item -ItemType Directory -Force $autoMinecraft | Out-Null
[IO.File]::WriteAllText((Join-Path $autoMinecraft 'launcher_profiles.json'), '{"profiles":{}}')
$oldAppData = $env:APPDATA
try {
    $env:APPDATA = $autoAppData
    $process = Start-Process -FilePath $setup -ArgumentList @('/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART',('/LOG="' + (Join-Path $autoMinecraft 'setup.log') + '"')) -WindowStyle Hidden -Wait -PassThru
    if ($process.ExitCode -ne 0 -or -not (Test-Path -LiteralPath (Join-Path $autoMinecraft 'voidware/mods/voidware.jar'))) { throw 'Automatic location setup failed.' }
} finally { $env:APPDATA = $oldAppData }

# A new data directory gets profiles for both official launcher variants.
$fresh = Join-Path $root ('build/installer/test-fresh-' + [guid]::NewGuid().ToString('N'))
& (Join-Path $bundle 'Install.ps1') -MinecraftDirectory $fresh
foreach ($name in @('launcher_profiles.json','launcher_profiles_microsoft_store.json')) {
    $data = Get-Content -LiteralPath (Join-Path $fresh $name) -Raw | ConvertFrom-Json
    if ($data.profiles.'voidware-1.21.11'.name -ne 'VoidWare 1.21.11') { throw 'Fresh launcher profile was not initialized.' }
}
Write-Output 'PASS: branded executable, detection, desktop/Store profiles, custom name/icon, fresh install, four mods, preserved settings/backups, idempotent upgrade and corrupt-payload rejection.'
