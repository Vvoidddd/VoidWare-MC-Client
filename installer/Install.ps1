param([string]$MinecraftDirectory, [string]$ProfileName)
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

if (-not $MinecraftDirectory) {
    . (Join-Path $PSScriptRoot 'Detect.ps1')
    $detected = @(Get-MinecraftDirectories)
    if ($detected.Count -gt 1) { throw 'More than one Minecraft directory was found. Choose one in setup.' }
    $MinecraftDirectory = if ($detected.Count -eq 1) { $detected[0] } else { Join-Path $env:APPDATA '.minecraft' }
}
if ($ProfileName -and ($ProfileName.Length -gt 48 -or $ProfileName.Trim().Length -eq 0 -or $ProfileName -match '[\x00-\x1f"<>|\\]')) { throw 'Installation name must be 1-48 characters without control characters, quotes, <, >, | or backslashes.' }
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
if ($profiles.Count -eq 0) {
    # Initialize both official launcher variants; no account or authentication data is fabricated.
    foreach ($name in @('launcher_profiles.json','launcher_profiles_microsoft_store.json')) {
        $profiles += [pscustomobject]@{ Path=(Join-Path $minecraft $name); Data=[pscustomobject]@{ profiles=[pscustomobject]@{} } }
    }
}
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
        $key = "voidware-$($lock.minecraft)"
        $existing = $profile.Data.profiles.PSObject.Properties[$key]
        if ($existing -and $existing.Value -isnot [pscustomobject]) { throw 'Existing VoidWare profile is malformed.' }
        $value = if ($existing) { $existing.Value } else { [pscustomobject]@{ created=[DateTime]::UtcNow.ToString('o') } }
        $name = if ($ProfileName) { $ProfileName.Trim() } elseif ($value.PSObject.Properties['name']) { $value.name } else { "VoidWare $($lock.minecraft)" }
        $fields = @{ name=$name; type='custom'; lastVersionId=$version; gameDir=$instance; icon=('data:image/png;base64,' + [Convert]::ToBase64String([IO.File]::ReadAllBytes((Join-Path $PSScriptRoot 'voidware-icon.png')))) }
        foreach ($field in $fields.Keys) { $value | Add-Member -NotePropertyName $field -NotePropertyValue $fields[$field] -Force }
        $profile.Data.profiles | Add-Member -NotePropertyName $key -NotePropertyValue $value -Force
        Write-Atomic $profile.Path ($profile.Data | ConvertTo-Json -Depth 100)
    }
} catch {
    foreach ($target in $targets) {
        if ($existed[$target]) { Copy-Item -LiteralPath (Join-Path $backup ([IO.Path]::GetFileName($target))) -Destination $target -Force }
        elseif (Test-Path -LiteralPath $target) { Remove-Item -LiteralPath $target }
    }
    throw
}
Write-Output "Installed. Open Minecraft Launcher, select $($value.name), and press Play. Right Shift opens VoidWare."
Write-Output "Instance: $instance | Backups: $backup"
