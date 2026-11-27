param([Parameter(Mandatory=$true)][string]$MinecraftDirectory)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

function Assert-SafePath([string]$Path) {
    $cursor = [IO.Path]::GetFullPath($Path)
    while ($cursor) {
        if ((Test-Path -LiteralPath $cursor) -and ((Get-Item -LiteralPath $cursor -Force).Attributes -band [IO.FileAttributes]::ReparsePoint)) {
            throw "Linked paths are not supported: $cursor"
        }
        $cursor = [IO.Path]::GetDirectoryName($cursor)
    }
}

function Write-Atomic([string]$Path, [string]$Text) {
    Assert-SafePath $Path
    $temporary = "$Path.$([guid]::NewGuid().ToString('N')).tmp"
    try {
        [IO.File]::WriteAllText($temporary, $Text, [Text.UTF8Encoding]::new($false))
        if (Test-Path -LiteralPath $Path) { [IO.File]::Replace($temporary, $Path, [NullString]::Value) }
        else { [IO.File]::Move($temporary, $Path) }
    } finally { if (Test-Path -LiteralPath $temporary) { Remove-Item -LiteralPath $temporary } }
}

$minecraft = [IO.Path]::GetFullPath($MinecraftDirectory)
Assert-SafePath $minecraft
if (Get-Process -Name MinecraftLauncher, Minecraft.Windows -ErrorAction SilentlyContinue) {
    throw 'Close Minecraft and Minecraft Launcher before installing.'
}
$lock = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'dependencies.json') -Raw | ConvertFrom-Json
$manifest = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'checksums.json') -Raw | ConvertFrom-Json
foreach ($entry in $manifest.PSObject.Properties) {
    $file = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot $entry.Name))
    if (-not $file.StartsWith($PSScriptRoot + [IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase)) { throw 'Invalid payload path.' }
    Assert-SafePath $file
    if ((Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash -ne $entry.Value) { throw "Damaged payload: $($entry.Name)" }
}
$profiles = @()
foreach ($name in @('launcher_profiles.json','launcher_profiles_microsoft_store.json')) {
    $path = Join-Path $minecraft $name
    Assert-SafePath $path
    if (Test-Path -LiteralPath $path) {
        if ((Get-Item -LiteralPath $path).Length -gt 16MB) { throw 'Launcher profile file is too large.' }
        $data = Get-Content -LiteralPath $path -Raw | ConvertFrom-Json
        if (-not $data.PSObject.Properties['profiles'] -or $data.profiles -isnot [pscustomobject]) { throw "Invalid launcher profiles: $name" }
        $profiles += [pscustomobject]@{ Path=$path; Data=$data }
    }
}
if ($profiles.Count -eq 0) { throw 'Open the official Minecraft Launcher once, close it, then select its .minecraft folder.' }
$instance = Join-Path $minecraft 'voidware'
$mods = Join-Path $instance 'mods'
Assert-SafePath $mods
Assert-SafePath (Join-Path $minecraft 'versions')
Assert-SafePath (Join-Path $minecraft 'libraries')
# Fabric installs libraries beneath these roots. Reject existing linked descendants too.
foreach ($folder in @('versions','libraries')) {
    $path = Join-Path $minecraft $folder
    if (Test-Path -LiteralPath $path) {
        if (Get-ChildItem -LiteralPath $path -Recurse -Force -ErrorAction Stop | Where-Object { $_.Attributes -band [IO.FileAttributes]::ReparsePoint } | Select-Object -First 1) {
            throw "Remove linked paths from $folder or choose a different launcher directory."
        }
    }
}
$backup = Join-Path $instance ('installer-backups/' + [guid]::NewGuid().ToString('N'))
Assert-SafePath $backup
New-Item -ItemType Directory -Force $backup, $mods | Out-Null
$targets = @()
foreach ($profile in $profiles) { $targets += $profile.Path }
foreach ($name in @('voidware.jar','fabric-api.jar','modmenu.jar','placeholder-api.jar')) { $targets += Join-Path $mods $name }
$existed = @{}
foreach ($target in $targets) {
    Assert-SafePath $target
    $existed[$target] = Test-Path -LiteralPath $target
    if ($existed[$target]) { Copy-Item -LiteralPath $target -Destination (Join-Path $backup ([IO.Path]::GetFileName($target))) }
}
$java = Join-Path $PSScriptRoot 'runtime/bin/java.exe'
$fabric = Join-Path $PSScriptRoot 'fabric-installer.jar'
$log = Join-Path $backup 'fabric-install.log'
try {
    $arguments = '-Djava.awt.headless=true -jar "' + $fabric + '" client -dir "' + $minecraft + '" -mcversion ' + $lock.minecraft + ' -loader ' + $lock.loader + ' -noprofile'
    $process = Start-Process -FilePath $java -ArgumentList $arguments -WindowStyle Hidden -PassThru -Wait -RedirectStandardOutput $log -RedirectStandardError ($log + '.stderr')
    if ($process.ExitCode -ne 0) { throw "Fabric installation failed. See $log and $log.stderr" }
    $version = "fabric-loader-$($lock.loader)-$($lock.minecraft)"
    if (-not (Test-Path -LiteralPath (Join-Path $minecraft "versions/$version/$version.json"))) { throw 'Fabric did not create the expected version.' }
    foreach ($name in @('voidware.jar','fabric-api.jar','modmenu.jar','placeholder-api.jar')) {
        Copy-Item -LiteralPath (Join-Path $PSScriptRoot $name) -Destination (Join-Path $mods $name) -Force
    }
    foreach ($profile in $profiles) {
        $value = [pscustomobject]@{ name='VoidWare 1.21.11'; type='custom'; lastVersionId=$version; gameDir=$instance; icon='Obsidian' }
        $profile.Data.profiles | Add-Member -NotePropertyName 'voidware-1.21.11' -NotePropertyValue $value -Force
        Write-Atomic $profile.Path ($profile.Data | ConvertTo-Json -Depth 100)
    }
} catch {
    foreach ($target in $targets) {
        if ($existed[$target]) { Copy-Item -LiteralPath (Join-Path $backup ([IO.Path]::GetFileName($target))) -Destination $target -Force }
        elseif (Test-Path -LiteralPath $target) { Remove-Item -LiteralPath $target }
    }
    throw
}
Write-Output 'Installed. Open Minecraft Launcher, select VoidWare 1.21.11, and press Play. Right Shift opens VoidWare.'
Write-Output "Instance: $instance | Backups: $backup"
