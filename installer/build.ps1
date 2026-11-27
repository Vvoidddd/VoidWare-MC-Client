param([Parameter(Mandatory=$true)][string]$ModJar)
$ErrorActionPreference = 'Stop'
& (Join-Path $PSScriptRoot 'prepare.ps1') -ModJar $ModJar
$root = Split-Path -Parent $PSScriptRoot
$output = Join-Path $root 'build/installer'
$compilerHome = Join-Path $output 'inno-6.4.3'
$compiler = Join-Path $compilerHome 'ISCC.exe'
if (-not (Test-Path -LiteralPath $compiler)) {
    $setup = Join-Path $output 'innosetup.exe'
    Invoke-WebRequest 'https://github.com/jrsoftware/issrc/releases/download/is-6_4_3/innosetup-6.4.3.exe' -OutFile $setup -UseBasicParsing
    if ((Get-FileHash -LiteralPath $setup -Algorithm SHA256).Hash -ne 'f3c42116542c4cc57263c5ba6c4feabfc49fe771f2f98a79d2f7628b8762723b') { throw 'Inno Setup checksum mismatch.' }
    $process = Start-Process -FilePath $setup -ArgumentList @('/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART','/CURRENTUSER',('/DIR="' + $compilerHome + '"')) -WindowStyle Hidden -PassThru -Wait
    if ($process.ExitCode -ne 0) { throw 'Inno Setup compiler installation failed.' }
}
& $compiler /Q ('/DBundleDir=' + (Join-Path $output 'bundle')) (Join-Path $PSScriptRoot 'VoidWare.iss')
if ($LASTEXITCODE -ne 0) { throw 'Installer compilation failed.' }
$exe = Join-Path $output 'VoidWare-Setup-windows-x64.exe'
((Get-FileHash -LiteralPath $exe -Algorithm SHA256).Hash.ToLowerInvariant() + '  ' + [IO.Path]::GetFileName($exe)) |
    Set-Content -LiteralPath ($exe + '.sha256') -Encoding ASCII
