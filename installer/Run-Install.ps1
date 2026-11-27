param([string]$MinecraftDirectory, [string]$ProfileName, [string]$ErrorFile)
$ErrorActionPreference = 'Stop'
try {
    & (Join-Path $PSScriptRoot 'Install.ps1') -MinecraftDirectory $MinecraftDirectory -ProfileName $ProfileName
    exit 0
} catch {
    if ($ErrorFile) { [IO.File]::WriteAllText($ErrorFile, $_.Exception.Message, [Text.UTF8Encoding]::new($true)) }
    exit 1
}
