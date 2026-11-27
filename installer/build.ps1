param([Parameter(Mandatory=$true)][string]$ModJar)
$ErrorActionPreference = 'Stop'
& (Join-Path $PSScriptRoot 'prepare.ps1') -ModJar $ModJar
$root = Split-Path -Parent $PSScriptRoot
$output = Join-Path $root 'build/installer'
$compilerHome = Join-Path $output 'inno-7.1.1'
$compiler = Join-Path $compilerHome 'ISCC.exe'
if (-not (Test-Path -LiteralPath $compiler)) {
    $setup = Join-Path $output 'innosetup.exe'
    Invoke-WebRequest 'https://github.com/jrsoftware/issrc/releases/download/is-7_1_1/innosetup-7.1.1-x64.exe' -OutFile $setup -UseBasicParsing
    if ((Get-FileHash -LiteralPath $setup -Algorithm SHA256).Hash -ne '8a5a6711c3766a6e5fb74f280ba0e3551e719ce94538d901fdbd1f8f9920b3f0') { throw 'Inno Setup checksum mismatch.' }
    $process = Start-Process -FilePath $setup -ArgumentList @('/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART','/CURRENTUSER',('/DIR="' + $compilerHome + '"')) -WindowStyle Hidden -PassThru -Wait
    if ($process.ExitCode -ne 0) { throw 'Inno Setup compiler installation failed.' }
}
& $compiler /Q ('/DBundleDir=' + (Join-Path $output 'bundle')) (Join-Path $PSScriptRoot 'VoidWare.iss')
if ($LASTEXITCODE -ne 0) { throw 'Installer compilation failed.' }
$exe = Join-Path $output 'VoidWare-Setup-windows-x64.exe'
((Get-FileHash -LiteralPath $exe -Algorithm SHA256).Hash.ToLowerInvariant() + '  ' + [IO.Path]::GetFileName($exe)) |
    Set-Content -LiteralPath ($exe + '.sha256') -Encoding ASCII
