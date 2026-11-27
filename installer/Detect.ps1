param([string]$OutputFile, [string[]]$SearchRoots, [string]$NameForDirectory)
$ErrorActionPreference = 'Stop'

function Get-MinecraftDirectories {
    param([string[]]$Roots, [string[]]$ShortcutFolders)
    $scanShortcuts = -not $Roots -or $ShortcutFolders
    if (-not $Roots) {
        $Roots = @((Join-Path $env:APPDATA '.minecraft'), (Join-Path $env:USERPROFILE '.minecraft'))
    }
    if ($scanShortcuts) {
        # Official-launcher shortcuts can specify a relocated data root with --workDir.
        if (-not $ShortcutFolders) { $ShortcutFolders = @([Environment]::GetFolderPath('Desktop'), [Environment]::GetFolderPath('StartMenu'), [Environment]::GetFolderPath('CommonStartMenu')) }
        $shell = New-Object -ComObject WScript.Shell
        foreach ($folder in $ShortcutFolders) {
            if (-not $folder -or -not (Test-Path -LiteralPath $folder)) { continue }
            foreach ($link in Get-ChildItem -LiteralPath $folder -Filter '*.lnk' -Recurse -ErrorAction SilentlyContinue) {
                try {
                    $shortcut = $shell.CreateShortcut($link.FullName)
                    if ([IO.Path]::GetFileName($shortcut.TargetPath) -notin @('MinecraftLauncher.exe','Minecraft.exe')) { continue }
                    if ($shortcut.Arguments -match '(?i)--workDir(?:=|\s+)(?:"([^"]+)"|(\S+))') {
                        $candidate = if ($Matches[1]) { $Matches[1] } else { $Matches[2] }
                        $Roots += [Environment]::ExpandEnvironmentVariables($candidate)
                    }
                } catch { } # A stale/unreadable shortcut must not block setup.
            }
        }
        [void][Runtime.InteropServices.Marshal]::ReleaseComObject($shell)
    }
    $seen = @{}
    foreach ($candidate in $Roots) {
        try {
            $path = [IO.Path]::GetFullPath($candidate)
            if ($seen.ContainsKey($path)) { continue }
            $seen[$path] = $true
            foreach ($name in @('launcher_profiles.json','launcher_profiles_microsoft_store.json')) {
                $file = Join-Path $path $name
                if ((Test-Path -LiteralPath $file -PathType Leaf) -and (Get-Item -LiteralPath $file).Length -le 16MB) {
                    $data = Get-Content -LiteralPath $file -Raw | ConvertFrom-Json
                    if ($null -ne $data.profiles -and $data.profiles -is [pscustomobject]) { $path; break }
                }
            }
        } catch { } # Report only recognizable launcher roots; manual Browse remains available.
    }
}

if ($OutputFile) {
    $lines = @()
    if ($NameForDirectory) {
        $displayName = 'VoidWare 1.21.11'
        foreach ($file in @('launcher_profiles.json','launcher_profiles_microsoft_store.json')) {
            try {
                $path = Join-Path $NameForDirectory $file
                if (-not (Test-Path -LiteralPath $path) -or (Get-Item -LiteralPath $path).Length -gt 16MB) { continue }
                $data = Get-Content -LiteralPath $path -Raw | ConvertFrom-Json
                $entry = $data.profiles.PSObject.Properties['voidware-1.21.11']
                if ($entry -and $entry.Value.name -is [string] -and $entry.Value.name.Trim().Length -gt 0 -and $entry.Value.name.Length -le 48 -and $entry.Value.name -notmatch '[\x00-\x1f"<>|\\]') {
                    $displayName = $entry.Value.name; break
                }
            } catch { }
        }
        $lines = @($displayName)
    } else { $lines = @(Get-MinecraftDirectories -Roots $SearchRoots) }
    [IO.File]::WriteAllLines($OutputFile, [string[]]$lines, [Text.UTF8Encoding]::new($true))
}
