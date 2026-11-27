param([Parameter(Mandatory=$true)][string]$ModJar)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
$root = Split-Path -Parent $PSScriptRoot
$bundle = Join-Path $root 'build/installer/bundle'
New-Item -ItemType Directory -Force $bundle | Out-Null
$lock = Get-Content (Join-Path $PSScriptRoot 'dependencies.json') -Raw | ConvertFrom-Json
$properties = ConvertFrom-StringData (Get-Content (Join-Path $root 'gradle.properties') -Raw)
if ($lock.minecraft -ne $properties.minecraft_version -or $lock.loader -ne $properties.loader_version) {
    throw 'Installer dependency lock does not match gradle.properties.'
}
foreach ($file in $lock.files) {
    $uri = [uri]$file.url
    if ($uri.Scheme -ne 'https' -or $uri.Host -notin @('maven.fabricmc.net','cdn.modrinth.com')) { throw 'Untrusted download host.' }
    $destination = Join-Path $bundle $file.name
    Invoke-WebRequest -Uri $uri -OutFile $destination -UseBasicParsing
    if ((Get-FileHash -LiteralPath $destination -Algorithm $file.algorithm).Hash -ne $file.hash) { throw "Checksum mismatch: $($file.name)" }
}
Copy-Item -LiteralPath $ModJar -Destination (Join-Path $bundle 'voidware.jar')
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'Install.ps1') -Destination $bundle
foreach ($script in @('Detect.ps1','Run-Install.ps1')) { Copy-Item -LiteralPath (Join-Path $PSScriptRoot $script) -Destination $bundle }
& (Join-Path $PSScriptRoot 'branding.ps1') -OutputDirectory $bundle
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'dependencies.json') -Destination $bundle
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'README.txt') -Destination $bundle
$runtime = Join-Path $bundle 'runtime'
if (Test-Path -LiteralPath $runtime) {
    if ([IO.Path]::GetFullPath($runtime) -ne [IO.Path]::GetFullPath((Join-Path $root 'build/installer/bundle/runtime'))) { throw 'Unexpected runtime directory.' }
    Remove-Item -LiteralPath $runtime -Recurse -Force
}
& (Join-Path $env:JAVA_HOME 'bin/jlink.exe') --add-modules java.se --bind-services --strip-debug --no-header-files --no-man-pages --output $runtime
if ($LASTEXITCODE -ne 0) { throw 'Bundled Java runtime creation failed.' }
$manifest = @{}
Get-ChildItem -LiteralPath $bundle -Recurse -File | Where-Object Name -ne 'checksums.json' | ForEach-Object {
    $relative = $_.FullName.Substring($bundle.Length + 1).Replace('\','/')
    $manifest[$relative] = (Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash
}
$manifest | ConvertTo-Json | Set-Content (Join-Path $bundle 'checksums.json') -Encoding UTF8
Write-Output "Prepared installer payload: $bundle"
