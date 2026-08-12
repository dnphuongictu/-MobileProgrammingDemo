param(
    [Parameter(Mandatory = $true)]
    [string]$Name,
    [string]$Device = "emulator-5554",
    [string]$Adb = "adb"
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$CaptureRoot = Join-Path $ProjectRoot "captures"
$RemoteFile = "/data/local/tmp/$Name.png"
$LocalFile = Join-Path $CaptureRoot "$Name.png"

New-Item -ItemType Directory -Force -Path $CaptureRoot | Out-Null
& $Adb -s $Device shell screencap -p $RemoteFile
if ($LASTEXITCODE -ne 0) { throw "Không chụp được màn hình từ $Device" }
& $Adb -s $Device pull $RemoteFile $LocalFile
if ($LASTEXITCODE -ne 0) { throw "Không tải được ảnh về $LocalFile" }

Get-Item -LiteralPath $LocalFile
