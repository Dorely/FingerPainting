param(
  [switch]$AllowDirty,
  [switch]$SkipPushCheck,
  [switch]$RequireSigned
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot

Push-Location $repoRoot
try {
  if (-not $AllowDirty) {
    $changes = @(git status --porcelain)
    if ($LASTEXITCODE -ne 0) {
      throw "Unable to inspect the Git working tree."
    }
    if ($changes.Count -gt 0) {
      throw "Release build must start from a clean Git working tree. Commit or stash changes first."
    }

    $branch = (git branch --show-current).Trim()
    if ($LASTEXITCODE -ne 0 -or $branch -ne "master") {
      throw "Release builds must run from master. Current branch: $branch"
    }

    if (-not $SkipPushCheck) {
      $upstream = (git rev-parse --abbrev-ref --symbolic-full-name "@{u}" 2>$null)
      if ($LASTEXITCODE -ne 0 -or -not $upstream) {
        throw "Current branch has no upstream. Push it with 'git push -u origin master'."
      }
      git fetch --quiet
      if ($LASTEXITCODE -ne 0) {
        throw "git fetch failed."
      }
      $ahead = [int](git rev-list --count "@{u}..HEAD")
      if ($ahead -gt 0) {
        throw "$ahead commit(s) are not pushed to $upstream. Run 'git push' before building a release."
      }
    }
  }

  $gradleProps = @{}
  Get-Content (Join-Path $repoRoot "gradle.properties") | ForEach-Object {
    if ($_ -match "^\s*([^#=\s]+)\s*=\s*(.+?)\s*$") {
      $gradleProps[$matches[1]] = $matches[2]
    }
  }
  $versionName = $gradleProps["appVersionName"]
  $versionCode = $gradleProps["appVersionCode"]
  Write-Output "Building Baby Proof Painting v$versionName (versionCode $versionCode)..."

  & .\gradlew.bat testDebugUnitTest --no-daemon
  if ($LASTEXITCODE -ne 0) {
    throw "Unit tests failed."
  }

  & .\gradlew.bat bundleRelease --no-daemon
  if ($LASTEXITCODE -ne 0) {
    throw "Release bundle build failed."
  }

  $aabPath = Join-Path $repoRoot "app\build\outputs\bundle\release\app-release.aab"
  if (-not (Test-Path $aabPath)) {
    throw "Expected release bundle not found at $aabPath."
  }

  # Verify zero native .so libraries (16 KB compliance) and check AAB signing status
  Add-Type -AssemblyName System.IO.Compression.FileSystem
  $zip = [System.IO.Compression.ZipFile]::OpenRead($aabPath)
  $isSigned = $false
  try {
    $nativeLibs = @($zip.Entries | Where-Object { $_.FullName -like "*.so" })
    if ($nativeLibs.Count -gt 0) {
      $names = ($nativeLibs | Select-Object -ExpandProperty FullName) -join ", "
      throw "Unexpected native .so libraries found in AAB: $names"
    }
    $sigEntries = @($zip.Entries | Where-Object { $_.FullName -match "^META-INF/.*\.(RSA|EC|DSA)$" })
    $isSigned = $sigEntries.Count -gt 0
  }
  finally {
    $zip.Dispose()
  }

  if ($RequireSigned -and -not $isSigned) {
    throw "Release bundle is unsigned. Run scripts\init-keystore.ps1 to configure .local\keystore.properties."
  }

  # Verify merged release manifest declares zero Android system/third-party permissions
  $mergedManifest = Join-Path $repoRoot "app\build\intermediates\merged_manifest\release\processReleaseMainManifest\AndroidManifest.xml"
  if (Test-Path $mergedManifest) {
    [xml]$manifestXml = Get-Content $mergedManifest -Raw
    $ns = New-Object System.Xml.XmlNamespaceManager($manifestXml.NameTable)
    $ns.AddNamespace("android", "http://schemas.android.com/apk/res/android")
    $allowedSelfPerm = "com.dorely.babyproofpainting.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
    $badPerms = @(
      $manifestXml.SelectNodes("//uses-permission/@android:name", $ns) |
        ForEach-Object { $_.Value } |
        Where-Object { $_ -ne $allowedSelfPerm }
    )
    if ($badPerms.Count -gt 0) {
      throw "Unexpected <uses-permission> entries in merged release manifest: $($badPerms -join ', ')"
    }
  }

  $sha = (Get-FileHash -Algorithm SHA256 -Path $aabPath).Hash.ToLower()
  $sizeKb = [Math]::Round((Get-Item $aabPath).Length / 1KB, 1)

  $signedLabel = if ($isSigned) { "signed" } else { "UNSIGNED" }
  Write-Output "Release verified ($signedLabel): $aabPath ($sizeKb KB)"
  Write-Output "SHA-256: $sha"
  Write-Output "Checks passed: unit tests, 0 native .so libs (16 KB safe), 0 Android permissions."
}
finally {
  Pop-Location
}
