param([Parameter(Mandatory=$true)][string]$OutputDirectory)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
New-Item -ItemType Directory -Force $OutputDirectory | Out-Null

function Draw-Mark($Graphics, [float]$X, [float]$Y, [float]$Size) {
    $points = @(@(8,16),@(31,16),@(50,57),@(69,16),@(92,16),@(50,88)) | ForEach-Object {
        [Drawing.PointF]::new($X + $_[0] * $Size / 100, $Y + $_[1] * $Size / 100)
    }
    $brush = [Drawing.Drawing2D.LinearGradientBrush]::new([Drawing.PointF]::new($X,$Y), [Drawing.PointF]::new($X+$Size,$Y+$Size), [Drawing.ColorTranslator]::FromHtml('#e5d8ff'), [Drawing.ColorTranslator]::FromHtml('#9270ef'))
    try { $Graphics.FillPolygon($brush, [Drawing.PointF[]]$points) } finally { $brush.Dispose() }
}

$iconImages = @()
foreach ($size in @(32,48,64,128,256)) {
    $bitmap = [Drawing.Bitmap]::new($size,$size)
    $g = [Drawing.Graphics]::FromImage($bitmap)
    $g.SmoothingMode = 'AntiAlias'
    $g.Clear([Drawing.ColorTranslator]::FromHtml('#15121e'))
    Draw-Mark $g ($size*.08) ($size*.08) ($size*.84)
    $stream = [IO.MemoryStream]::new()
    $bitmap.Save($stream, [Drawing.Imaging.ImageFormat]::Png)
    $iconImages += [pscustomobject]@{ Size=$size; Bytes=$stream.ToArray() }
    if ($size -eq 128) { $bitmap.Save((Join-Path $OutputDirectory 'voidware-icon.png'), [Drawing.Imaging.ImageFormat]::Png) }
    $stream.Dispose(); $g.Dispose(); $bitmap.Dispose()
}
$ico = [IO.File]::Create((Join-Path $OutputDirectory 'voidware.ico'))
$writer = [IO.BinaryWriter]::new($ico)
try {
    $writer.Write([uint16]0); $writer.Write([uint16]1); $writer.Write([uint16]$iconImages.Count)
    $offset = 6 + 16 * $iconImages.Count
    foreach ($item in $iconImages) {
        $dimension = if ($item.Size -eq 256) { 0 } else { $item.Size }
        $writer.Write([byte]$dimension); $writer.Write([byte]$dimension); $writer.Write([byte]0); $writer.Write([byte]0)
        $writer.Write([uint16]1); $writer.Write([uint16]32); $writer.Write([uint32]$item.Bytes.Length); $writer.Write([uint32]$offset)
        $offset += $item.Bytes.Length
    }
    foreach ($item in $iconImages) { $writer.Write([byte[]]$item.Bytes) }
} finally { $writer.Dispose(); $ico.Dispose() }

$banner = [Drawing.Bitmap]::new(328,628)
$g = [Drawing.Graphics]::FromImage($banner)
$g.SmoothingMode = 'AntiAlias'; $g.TextRenderingHint = 'AntiAliasGridFit'
$background = [Drawing.Drawing2D.LinearGradientBrush]::new([Drawing.Point]::new(0,0),[Drawing.Point]::new(328,628),[Drawing.ColorTranslator]::FromHtml('#242032'),[Drawing.ColorTranslator]::FromHtml('#0e0e16'))
$g.FillRectangle($background,0,0,328,628)
Draw-Mark $g 54 65 220
$white = [Drawing.SolidBrush]::new([Drawing.ColorTranslator]::FromHtml('#f3effb'))
$muted = [Drawing.SolidBrush]::new([Drawing.ColorTranslator]::FromHtml('#c1accf'))
$title = [Drawing.Font]::new('Segoe UI',25,[Drawing.FontStyle]::Bold)
$body = [Drawing.Font]::new('Segoe UI',15)
$small = [Drawing.Font]::new('Segoe UI',10)
$g.DrawString('VOIDWARE',$title,$white,34,318)
$g.DrawString("Your world.`nYour way.",$body,$muted,36,378)
$g.DrawString("FABRIC + MOD MENU`nONE SIMPLE SETUP",$small,$muted,36,544)
$banner.Save((Join-Path $OutputDirectory 'wizard.png'),[Drawing.Imaging.ImageFormat]::Png)
foreach ($resource in @($background,$white,$muted,$title,$body,$small,$g,$banner)) { $resource.Dispose() }
