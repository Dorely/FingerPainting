# Baby Proof Painting - File Map

> **Auto-maintained reference.** Agents and contributors should update this file whenever files are added, removed, or significantly refactored.
> Read this file at the start of every session to understand the codebase layout.

---

## Root

| File | Description |
|------|-------------|
| `.editorconfig` | Shared indentation, UTF-8, and LF formatting defaults. |
| `.gitattributes` | Git line-ending normalization rules. |
| `.gitignore` | Ignore rules for Gradle builds, IDE files, `.local/` secrets/keystores, and temporary `artifacts/`. |
| `AGENTS.md` | Root project and agent workflow guidelines. |
| `FILEMAP.md` | This file: concise map of every versioned repository file. |
| `README.md` | Project overview, local build/emulator instructions, and Play Store publishing summary. |
| `VISION.md` | High-level product vision, toddler-safety principles, scope, and non-goals. |
| `build.gradle.kts` | Root Gradle plugin declarations (`android.application`, `play.publisher`). |
| `gradle.properties` | Gradle JVM/AndroidX settings plus single-source `appVersionCode` and `appVersionName`. |
| `gradlew` | Unix Gradle wrapper launcher script. |
| `gradlew.bat` | Windows Gradle wrapper launcher script. |
| `settings.gradle.kts` | Gradle repository setup and `:app` module inclusion. |

## GitHub & Gradle Configuration

| File | Description |
|------|-------------|
| `.github/copilot-instructions.md` | Copilot pointer instructing agents to follow `AGENTS.md`. |
| `gradle/libs.versions.toml` | Gradle version catalog for AGP, Gradle Play Publisher, AndroidX, and JUnit. |
| `gradle/wrapper/gradle-wrapper.jar` | Gradle wrapper bootstrap JAR. |
| `gradle/wrapper/gradle-wrapper.properties` | Pinned Gradle 9.1.0 distribution URL and wrapper settings. |

## Documentation & Policies

| File | Description |
|------|-------------|
| `docs/play-console-setup.md` | Minimal one-time Play Console setup guide and CLI publishing commands. |
| `publishing/PRIVACY_POLICY.md` | Public COPPA-compliant zero-data-collection privacy policy for Baby Proof Painting. |
| `publishing/TERMS_OF_SERVICE.md` | Public Dorely Terms of Service tailored for the free offline app. |

## Release & Publishing Scripts

| File | Description |
|------|-------------|
| `scripts/init-keystore.ps1` | Generates `.local/upload-keystore.jks` and `.local/keystore.properties` via `keytool`. |
| `scripts/release.ps1` | Clean/pushed Git gate, unit tests, release `.aab` build, zero-`.so` 16 KB check, and permission check. |
| `scripts/publish-play.ps1` | CLI wrapper over Gradle Play Publisher for uploading bundles, syncing store listings, and promoting tracks. |

## Android App (`app/`)

| File | Description |
|------|-------------|
| `app/build.gradle.kts` | Android API 36 app configuration, optional `.local/` release signing, and Gradle Play Publisher block. |
| `app/proguard-rules.pro` | R8 keep-rules file for release minification. |
| `app/src/main/AndroidManifest.xml` | Zero-permission app manifest declaring `MainActivity` with predictive back and config-change retention. |
| `app/src/main/java/com/dorely/babyproofpainting/MainActivity.kt` | Single-Activity entry point wiring portrait/landscape layout (colors left/bottom, brush dots bottom/right, Clear glyph corner), triple-tap hint pill, cutout insets, immersive mode, and Back suppression. |
| `app/src/main/java/com/dorely/babyproofpainting/BrushSize.kt` | Small, Medium, and Large brush sizes (`3dp`, `6dp`, `12dp`) and dot preview sizing. |
| `app/src/main/java/com/dorely/babyproofpainting/ClearTapGuard.kt` | Pure Kotlin triple-tap guard with timeout window to prevent accidental single-tap canvas wipes. |
| `app/src/main/java/com/dorely/babyproofpainting/DeviceOrientationMapper.kt` | Pure Kotlin sensor-orientation snapping with hysteresis and shortest-path Clear glyph rotation math. |
| `app/src/main/java/com/dorely/babyproofpainting/DrawingBoardState.kt` | Pure Kotlin multi-touch stroke state holder (independent pointer colors and widths, tap-to-dot, duplicate filtering, clear, and portrait/landscape coordinate rotation). |
| `app/src/main/java/com/dorely/babyproofpainting/PaletteColor.kt` | Fixed nine-color toddler painting palette and selection-border contrast metadata. |
| `app/src/main/java/com/dorely/babyproofpainting/DrawingCanvasView.kt` | Full-bleed multi-touch `View` rendering smooth quadratic-smoothed strokes, variable brush sizes, tap dots, and lossless rotation transforms. |
| `app/src/main/java/com/dorely/babyproofpainting/ColorPaletteView.kt` | Orientation-aware color bar (vertical left in portrait, horizontal bottom in landscape) with flush edge-hugging selection borders. |
| `app/src/main/java/com/dorely/babyproofpainting/BrushSizeView.kt` | Orientation-aware dot brush-size bar perpendicular to Clear (horizontal bottom in portrait, vertical right in landscape). |
| `app/src/main/java/com/dorely/babyproofpainting/ImmersiveModeController.kt` | Sticky fullscreen immersive bar hiding, transient-bar re-hide, and API 29+ edge gesture exclusion wiring. |
| `app/src/main/java/com/dorely/babyproofpainting/GestureExclusion.kt` | Pure Kotlin edge exclusion rect calculator respecting Android's 200dp vertical cap per side. |
| `app/src/main/java/com/dorely/babyproofpainting/PaletteInsets.kt` | Orientation-aware display-cutout padding calculator for the portrait and landscape control bars. |

## Android Resources (`app/src/main/res/`)

| File | Description |
|------|-------------|
| `app/src/main/res/drawable/ic_clear_canvas.xml` | Vector trash-can Clear glyph used in place of text so Clear looks consistent in portrait and landscape. |
| `app/src/main/res/values/colors.xml` | Launcher background, canvas white, palette rail, brush size bar, and Clear button colors. |
| `app/src/main/res/values/strings.xml` | App name and accessibility labels for all colors, canvas, and Clear button. |
| `app/src/main/res/values/themes.xml` | Fullscreen Material Light NoActionBar theme with transparent system bars. |
| `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` | Adaptive launcher icon combining `#FFFFFF` background with the family-drawing foreground. |
| `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml` | Round adaptive launcher icon definition. |
| `app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher*.png` | Density-scaled adaptive foregrounds and legacy square/round launcher icons derived from the original family drawing. |

## Google Play Store Metadata (`app/src/main/play/`)

| File | Description |
|------|-------------|
| `app/src/main/play/default-language.txt` | Default Play Store locale (`en-US`). |
| `app/src/main/play/contact-email.txt` | Developer contact email (`jon.terry.harmon@gmail.com`). |
| `app/src/main/play/contact-website.txt` | Project website URL. |
| `app/src/main/play/listings/en-US/title.txt` | Play Store app title (`Baby Proof Painting`). |
| `app/src/main/play/listings/en-US/short-description.txt` | Play Store 80-character short description. |
| `app/src/main/play/listings/en-US/full-description.txt` | Play Store full store listing description. |
| `app/src/main/play/listings/en-US/graphics/icon/icon.png` | `512×512` Play Store icon cleanly remastered from the original family drawing. |
| `app/src/main/play/listings/en-US/graphics/feature-graphic/feature-graphic.png` | `1024×500` Play Store feature graphic banner. |
| `app/src/main/play/listings/en-US/graphics/phone-screenshots/*.png` | Four `1080×1920` (9:16) 24-bit RGB phone screenshots ready for Gradle Play Publisher. |
| `app/src/main/play/listings/en-US/graphics/large-tablet-screenshots/*.png` | Two `2560×1600` (16:10) 24-bit RGB landscape tablet screenshots ready for Gradle Play Publisher. |
| `app/src/main/play/release-notes/en-US/default.txt` | Default Play Store release notes. |

## Unit Tests (`app/src/test/`)

| File | Description |
|------|-------------|
| `app/src/test/java/com/dorely/babyproofpainting/ClearTapGuardTest.kt` | JUnit tests for triple-tap Clear counting, timeout expiry, and explicit reset. |
| `app/src/test/java/com/dorely/babyproofpainting/DeviceOrientationMapperTest.kt` | JUnit tests for orientation hysteresis snapping, locked-phone vs. tablet upright glyph rotation, and shortest-path angle deltas. |
| `app/src/test/java/com/dorely/babyproofpainting/DrawingBoardStateTest.kt` | JUnit tests for multi-touch pointer isolation, brush sizes, tap dots, point deduplication, cancel, and clear behavior. |
| `app/src/test/java/com/dorely/babyproofpainting/GestureExclusionTest.kt` | JUnit tests for edge gesture exclusion band centering, clamping, and invalid dimensions. |
| `app/src/test/java/com/dorely/babyproofpainting/PaletteInsetsTest.kt` | JUnit tests verifying centered punch-holes are ignored while overlapping edge/corner cutouts pad the palette. |
