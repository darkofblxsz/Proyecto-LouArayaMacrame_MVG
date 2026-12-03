$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
$sdk = $env:ANDROID_HOME
if (-not $sdk) { $sdk = $env:ANDROID_SDK_ROOT }
if (-not $sdk) { $sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
$signer = Get-ChildItem (Join-Path $sdk 'build-tools') -Filter apksigner.bat -Recurse | Sort-Object FullName -Descending | Select-Object -First 1
if (-not $signer) { throw 'No se encontro apksigner. Revisa Android SDK Build Tools.' }
& $signer.FullName verify --verbose --print-certs 'app\build\outputs\apk\release\app-release.apk'
if ($LASTEXITCODE -ne 0) { throw 'La firma del APK no es valida.' }
