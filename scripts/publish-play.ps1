param(
  [ValidateSet("internal", "alpha", "beta", "production")]
  [string]$Track = "internal",
  [switch]$IncludeListing,
  [switch]$ListingOnly,
  [ValidateSet("", "alpha", "beta", "production")]
  [string]$PromoteTo = "",
  [ValidateSet("internal", "alpha", "beta")]
  [string]$FromTrack = "internal",
  [switch]$DryRun
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$localDir = Join-Path $repoRoot ".local"

function Resolve-PlayCredentials {
  if ($env:ANDROID_PUBLISHER_CREDENTIALS -and (Test-Path $env:ANDROID_PUBLISHER_CREDENTIALS)) {
    return $env:ANDROID_PUBLISHER_CREDENTIALS
  }
  $defaultCreds = Join-Path $localDir "play-service-account.json"
  if (Test-Path $defaultCreds) {
    return $defaultCreds
  }
  throw "Google Play service account JSON not found. Place it at .local\play-service-account.json or set ANDROID_PUBLISHER_CREDENTIALS. See docs/play-console-setup.md."
}

function Assert-SigningConfigured {
  $hasProps = Test-Path (Join-Path $localDir "keystore.properties")
  $hasEnv = $env:KEYSTORE_PATH -and $env:KEYSTORE_PASSWORD -and $env:KEY_ALIAS -and $env:KEY_PASSWORD
  if (-not ($hasProps -or $hasEnv)) {
    throw "Release signing is not configured. Run scripts\init-keystore.ps1 to create .local\upload-keystore.jks and .local\keystore.properties."
  }
}

Push-Location $repoRoot
try {
  $credsPath = Resolve-PlayCredentials
  Write-Output "Play credentials found: $credsPath"

  if ($PromoteTo) {
    if ($DryRun) {
      Write-Output "[DryRun] Would run: .\gradlew.bat promoteArtifact --from-track $FromTrack --promote-track $PromoteTo --no-daemon"
      return
    }
    & .\gradlew.bat promoteArtifact --from-track $FromTrack --promote-track $PromoteTo --no-daemon
    if ($LASTEXITCODE -ne 0) {
      throw "promoteArtifact failed with exit code $LASTEXITCODE."
    }
    Write-Output "Promoted release from $FromTrack to $PromoteTo."
    return
  }

  if ($ListingOnly) {
    if ($DryRun) {
      Write-Output "[DryRun] Would run: .\gradlew.bat publishReleaseListing --rerun-tasks --no-daemon"
      return
    }
    & .\gradlew.bat publishReleaseListing --rerun-tasks --no-daemon
    if ($LASTEXITCODE -ne 0) {
      throw "publishReleaseListing failed with exit code $LASTEXITCODE."
    }
    Write-Output "Store listing, graphics, and contact metadata published to Google Play."
    return
  }

  Assert-SigningConfigured
  & "$PSScriptRoot\release.ps1" -RequireSigned
  if ($LASTEXITCODE -ne 0) {
    throw "Release gate failed."
  }

  $gradleArgs = @("publishReleaseBundle", "-PplayTrack=$Track", "-PplayAutoVersion=true")
  if ($IncludeListing) {
    $gradleArgs += "publishReleaseListing"
  }
  $gradleArgs += "--no-daemon"

  if ($DryRun) {
    Write-Output "[DryRun] Would run: .\gradlew.bat $($gradleArgs -join ' ')"
    return
  }

  & .\gradlew.bat @gradleArgs
  if ($LASTEXITCODE -ne 0) {
    throw "Gradle Play Publisher failed with exit code $LASTEXITCODE."
  }

  Write-Output "Published release bundle to Google Play track '$Track'."
}
finally {
  Pop-Location
}
