#requires -Version 5.1
<#
  Builds the three FoXus deliverables and copies them into FoXus\builds.

    FoXus-Latest-Debug.apk
    FoXus-Latest-Release.apk
    FoXus-Latest-Release.aab

  Usage:
    .\scripts\build-all.ps1
    .\scripts\build-all.ps1 -Clean

  NOTE: If my-upload-key.jks is absent, the release APK/AAB are signed with the
  debug keystore (see PROJECT_CONTEXT.md). Sideloading works; Play uploads do not.
#>
[CmdletBinding()]
param(
    [switch]$Clean
)

$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $PSScriptRoot
$outputDir   = Join-Path $projectRoot 'FoXus\builds'

# --- Toolchain ---------------------------------------------------------------
$jdkCandidates = @(
    $env:JAVA_HOME,
    'C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot'
) | Where-Object { $_ -and (Test-Path (Join-Path $_ 'bin\java.exe')) }

if (-not $jdkCandidates) {
    throw 'JDK 17 not found. Set JAVA_HOME or install JDK 17.'
}
$env:JAVA_HOME = $jdkCandidates[0]

if (-not $env:ANDROID_HOME) {
    $env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
}
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME

if (-not (Test-Path (Join-Path $env:ANDROID_HOME 'platforms'))) {
    throw "Android SDK not found at $env:ANDROID_HOME"
}

Write-Host "JDK      : $env:JAVA_HOME"        -ForegroundColor Cyan
Write-Host "Android  : $env:ANDROID_HOME"    -ForegroundColor Cyan
Write-Host "Project  : $projectRoot"          -ForegroundColor Cyan
Write-Host "Output   : $outputDir"            -ForegroundColor Cyan
Write-Host ''

# --- Build -------------------------------------------------------------------
Push-Location $projectRoot
try {
    $tasks = @('assembleDebug', 'assembleRelease', 'bundleRelease')
    if ($Clean) { $tasks = @('clean') + $tasks }

    & .\gradlew.bat @tasks
    if ($LASTEXITCODE -ne 0) {
        throw "Gradle build failed with exit code $LASTEXITCODE"
    }
}
finally {
    Pop-Location
}

# --- Collect artifacts -------------------------------------------------------
$artifacts = @(
    @{ Source = 'app\build\outputs\apk\debug\app-debug.apk';          Name = 'FoXus-Latest-Debug.apk' },
    @{ Source = 'app\build\outputs\apk\release\app-release.apk';      Name = 'FoXus-Latest-Release.apk' },
    @{ Source = 'app\build\outputs\bundle\release\app-release.aab';   Name = 'FoXus-Latest-Release.aab' }
)

New-Item -ItemType Directory -Path $outputDir -Force | Out-Null

$missing = @()
foreach ($artifact in $artifacts) {
    $source = Join-Path $projectRoot $artifact.Source
    if (Test-Path $source) {
        Copy-Item $source (Join-Path $outputDir $artifact.Name) -Force
    }
    else {
        $missing += $artifact.Source
    }
}

Write-Host ''
Write-Host '=== Build artifacts ===' -ForegroundColor Green
Get-ChildItem $outputDir -File | Sort-Object Name | ForEach-Object {
    $sizeMb = [math]::Round($_.Length / 1MB, 1)
    Write-Host ("  {0,-32} {1,8} MB  {2}" -f $_.Name, $sizeMb, $_.LastWriteTime.ToString('yyyy-MM-dd HH:mm'))
}

if ($missing.Count -gt 0) {
    Write-Host ''
    Write-Warning ("Missing expected outputs:`n  " + ($missing -join "`n  "))
}

# --- Signing info ------------------------------------------------------------
$apksigner = Join-Path $env:ANDROID_HOME 'build-tools\36.1.0\apksigner.bat'
$releaseApk = Join-Path $outputDir 'FoXus-Latest-Release.apk'
if ((Test-Path $apksigner) -and (Test-Path $releaseApk)) {
    Write-Host ''
    Write-Host '=== Release APK signer ===' -ForegroundColor Yellow
    & $apksigner verify --print-certs $releaseApk |
        Select-String 'certificate DN|SHA-256 digest' |
        ForEach-Object { Write-Host "  $($_.Line.Trim())" }

    if (-not (Test-Path (Join-Path $projectRoot 'my-upload-key.jks'))) {
        Write-Warning 'my-upload-key.jks not found: release is signed with the DEBUG key.'
    }
}

Write-Host ''
Write-Host 'Done.' -ForegroundColor Green
