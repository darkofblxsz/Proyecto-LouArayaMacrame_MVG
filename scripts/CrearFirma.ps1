$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
if ((Test-Path 'louaraya-release.jks') -or (Test-Path 'keystore.properties')) { throw 'Ya existe una firma o configuracion. No se sobrescribira; conserva tu llave original.' }
$keytool = $null
if ($env:JAVA_HOME) { $p = Join-Path $env:JAVA_HOME 'bin\keytool.exe'; if (Test-Path $p) { $keytool = $p } }
if (-not $keytool) { $p = Join-Path $env:ProgramFiles 'Android\Android Studio\jbr\bin\keytool.exe'; if (Test-Path $p) { $keytool = $p } }
if (-not $keytool) { $keytool = (Get-Command keytool.exe -ErrorAction Stop).Source }
function Read-Secret($prompt) {
    $s = Read-Host $prompt -AsSecureString
    $b = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($s)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($b) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($b); $s.Dispose() }
}
$password = Read-Secret 'Nueva clave de firma (12 o mas caracteres: letras, numeros, ! @ # _ - .)'
if ($password -cnotmatch '^[A-Za-z0-9!@#_.-]{12,}$') { throw 'Formato de clave no admitido.' }
if ($password -cne (Read-Secret 'Repite la clave')) { throw 'Las claves no coinciden.' }
$dn = 'CN=Lou Araya Macrame,OU=Matías Maldonado Alarcón,OU=Victoria González González,OU=Agustín Henríquez,O=Duoc UC,L=Santiago,ST=Region Metropolitana,C=CL'
try {
    $env:LOUARAYA_SIGN_PASSWORD = $password
    & $keytool -genkeypair -storetype JKS -keystore louaraya-release.jks -alias louaraya-release -keyalg RSA -keysize 2048 -validity 9125 -sigalg SHA256withRSA -dname $dn -storepass:env LOUARAYA_SIGN_PASSWORD -keypass:env LOUARAYA_SIGN_PASSWORD
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo crear la llave.' }
    & $keytool -list -v -keystore louaraya-release.jks -alias louaraya-release -storepass:env LOUARAYA_SIGN_PASSWORD
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo verificar la llave.' }
    @('storeFile=louaraya-release.jks', "storePassword=$password", 'keyAlias=louaraya-release', "keyPassword=$password") | Set-Content -Encoding ASCII keystore.properties
    Write-Host 'Firma creada. Guarda la llave y su clave en un lugar privado.'
} finally { Remove-Item Env:LOUARAYA_SIGN_PASSWORD -ErrorAction SilentlyContinue; $password = $null }
