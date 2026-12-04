param(
  [string]$KeyAlias = "upload",
  [switch]$Force
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$localDir = Join-Path $repoRoot ".local"
$keystorePath = Join-Path $localDir "upload-keystore.jks"
$propsPath = Join-Path $localDir "keystore.properties"

if ((Test-Path $keystorePath) -and -not $Force) {
  throw "Keystore already exists at $keystorePath. Pass -Force to overwrite."
}

New-Item -ItemType Directory -Force -Path $localDir | Out-Null

$javaCmd = Get-Command java -ErrorAction Stop
$keytoolPath = Join-Path (Split-Path -Parent $javaCmd.Source) "keytool.exe"
if (-not (Test-Path $keytoolPath)) {
  throw "Could not find keytool.exe next to $($javaCmd.Source)."
}

function New-RandomPassword([int]$Length = 28) {
  $chars = "abcdefghijkmnopqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789"
  $bytes = New-Object byte[] $Length
  $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
  try {
    $rng.GetBytes($bytes)
  }
  finally {
    $rng.Dispose()
  }
  return -join ($bytes | ForEach-Object { $chars[$_ % $chars.Length] })
}

$password = New-RandomPassword

if (Test-Path $keystorePath) {
  Remove-Item -Force $keystorePath
}

& $keytoolPath `
  -genkeypair `
  -v `
  -storetype PKCS12 `
  -keystore $keystorePath `
  -alias $KeyAlias `
  -keyalg RSA `
  -keysize 2048 `
  -validity 10000 `
  -storepass $password `
  -keypass $password `
  -dname "CN=Dorely, OU=Mobile, O=Dorely, L=California, ST=CA, C=US"

if ($LASTEXITCODE -ne 0) {
  throw "keytool failed with exit code $LASTEXITCODE."
}

@"
storeFile=upload-keystore.jks
storePassword=$password
keyAlias=$KeyAlias
keyPassword=$password
"@ | Out-File -FilePath $propsPath -Encoding ascii -NoNewline

Write-Output "Created upload keystore: $keystorePath"
Write-Output "Created signing config:  $propsPath"
Write-Output "IMPORTANT: Back up both files in your password manager. They are gitignored and required for future Play Store updates."
