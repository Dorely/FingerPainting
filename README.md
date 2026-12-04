# Baby Proof Painting

A distraction-free Android finger painting app built specifically for babies and toddlers. Hand over a phone or tablet and let your child doodle freely without menus, pop-ups, ads, or accidental exits.

> The original 2019 Xamarin.Forms codebase is preserved at Git tag `archive/xamarin-2019`.

## Features

- **Uninterrupted canvas:** Launches straight into drawing with zero home screens, settings menus, save/share prompts, or dialogs.
- **Sticky fullscreen play:** Uses Android sticky immersive mode, display-cutout safe layout, Back-button/Back-gesture suppression, and edge gesture exclusion so mindless toddler swiping is far less likely to leave the canvas.
- **Built for tiny hands:** Smooth multi-touch painting, tap-to-dot drawing, three dot brush sizes (small, medium, large), nine bright colors with flush edge highlights, and a triple-tap `Clear` control with a non-blocking tap hint.
- **Safe and offline:** Free, zero ads, zero in-app purchases, zero analytics, zero network access, and zero Android permissions.

## Tech Stack

- Native Android (Kotlin, Gradle Kotlin DSL)
- Package ID: `com.dorely.babyproofpainting`
- SDK: `compileSdk = 36`, `targetSdk = 36` (Android 16), `minSdk = 24`
- Pure Android `View` / `Canvas` with zero native `.so` libraries (automatically compliant with Google Play's 16 KB memory page-size requirement)
- Automated Google Play publishing via [Gradle Play Publisher](https://github.com/Triple-T/gradle-play-publisher)

## Development

Prerequisites: JDK 17 and Android SDK (API 36).

```powershell
# Run JVM unit tests
.\gradlew.bat testDebugUnitTest

# Build debug APK
.\gradlew.bat assembleDebug

# Build verified release AAB (requires clean, pushed master unless -AllowDirty is passed)
.\scripts\release.ps1 -AllowDirty
```

### Local Emulator Validation

```powershell
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
Start-Process -FilePath "$sdk\emulator\emulator.exe" -ArgumentList '-avd Pixel_Tablet -no-window -no-boot-anim -no-snapshot -gpu host' -WindowStyle Hidden
adb wait-for-device
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.dorely.babyproofpainting/.MainActivity
```

## Google Play Publishing

Store listings, graphics, and release notes live in `app/src/main/play/` and are published from the command line via Gradle Play Publisher (`scripts/publish-play.ps1`).

See [docs/play-console-setup.md](docs/play-console-setup.md) for the minimal one-time Play Console setup and CLI release commands.

## Policies

- [Privacy Policy](publishing/PRIVACY_POLICY.md)
- [Terms of Service](publishing/TERMS_OF_SERVICE.md)
