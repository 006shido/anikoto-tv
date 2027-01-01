param(
    [string]$Keystore = $env:ANIKOTO_KEYSTORE,
    [string]$Alias = 'anikoto-tv',
    [string]$Output = 'Anikoto-TV.apk'
)
$ErrorActionPreference = 'Stop'
if (-not $Keystore -or -not (Test-Path -LiteralPath $Keystore)) { throw 'Set ANIKOTO_KEYSTORE to your private release keystore.' }
if (-not $env:ANIKOTO_KEYSTORE_PASSWORD) { throw 'Set ANIKOTO_KEYSTORE_PASSWORD in the current process.' }
if (-not $env:ANDROID_HOME) { throw 'Set ANDROID_HOME to the Android SDK.' }
$projectRoot = Split-Path $PSScriptRoot -Parent
Push-Location $projectRoot
try {
    & .\gradlew.bat --no-daemon assembleRelease
    if ($LASTEXITCODE -ne 0) { throw 'Release build failed.' }
    $buildTools = Join-Path $env:ANDROID_HOME 'build-tools\35.0.0'
    $unsigned = Join-Path $projectRoot 'app\build\outputs\apk\release\app-release-unsigned.apk'
    $aligned = Join-Path $projectRoot 'app\build\outputs\apk\release\app-release-aligned.apk'
    & (Join-Path $buildTools 'zipalign.exe') -f -p 4 $unsigned $aligned
    if ($LASTEXITCODE -ne 0) { throw 'APK alignment failed.' }
    & (Join-Path $buildTools 'apksigner.bat') sign --ks $Keystore --ks-key-alias $Alias --ks-pass env:ANIKOTO_KEYSTORE_PASSWORD --key-pass env:ANIKOTO_KEYSTORE_PASSWORD --out $Output $aligned
    if ($LASTEXITCODE -ne 0) { throw 'APK signing failed.' }
    & (Join-Path $buildTools 'apksigner.bat') verify --verbose --print-certs $Output
    if ($LASTEXITCODE -ne 0) { throw 'APK signature verification failed.' }
    $hash = (Get-FileHash -LiteralPath $Output -Algorithm SHA256).Hash.ToLowerInvariant()
    "$hash  $(Split-Path $Output -Leaf)" | Set-Content -LiteralPath "$Output.sha256" -Encoding ascii
} finally { Pop-Location }
