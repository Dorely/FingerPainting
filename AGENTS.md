# Baby Proof Painting - Project Guidelines

## First Read
- Read `VISION.md` immediately before doing any substantive work in this repo.
- Read `FILEMAP.md` at the start of every session to understand the full codebase layout.
- Treat `VISION.md` as the high-level direction for the project.
- Do not assume everything in `VISION.md` is implemented or currently part of the implementation plan. Use the codebase to confirm current behavior.
- Keep this file (`.github/copilot-instructions.md` / `AGENTS.md`) stable and high level. Do not add notes here that are likely to become stale during normal development.

## File Map Maintenance
- After adding, deleting, or renaming any source file, update `FILEMAP.md` to reflect the change.
- When refactoring moves code between files or changes a file's responsibility, update the description in `FILEMAP.md`.
- Keep `FILEMAP.md` entries concise: one to two lines per file maximum.

## Git Workflow
- Work directly on `master` unless the user explicitly requests a different branch or worktree.
- Before substantive work, run `git status --short --branch` and start from a clean, committed working tree.
- If existing changes are present, inspect and preserve them. Commit them as a clearly named checkpoint when their intent is understood; otherwise ask the user before proceeding. Never discard or overwrite unrelated work.
- Keep commits focused on the completed task and do not rewrite existing history unless the user explicitly asks.
- After completing and verifying a task, commit all task-related changes, push the branch to `origin` without asking, and leave the working tree clean. Releases (version tags and Google Play publishing) still happen only when the user asks.

## Tech Stack
- Platform: Android-only native app (`com.dorely.babyproofpainting`), targeting Android 16 (API 36), minSdk 24.
- Language & build: Kotlin with Gradle Kotlin DSL (`build.gradle.kts`) and version catalog (`gradle/libs.versions.toml`), Java 17 toolchain.
- UI & graphics: Pure Android `View` / `Canvas` with AndroidX (`core-ktx`, `activity-ktx`) and zero third-party native `.so` libraries (keeping the bundle tiny and automatically compliant with Google Play's 16 KB memory page-size requirement).
- Tests: JUnit 4 unit tests in `app/src/test` covering pure drawing state and toddler-safety logic.
- Play Store automation: Gradle Play Publisher (`com.github.triplet.play`) for building, signing, uploading `.aab` bundles, updating store listings/graphics/release notes, and promoting tracks from the CLI.

## Architectural Overview
- Baby Proof Painting is a single-Activity, zero-menu, offline doodling app. There are no settings screens, network calls, ads, or dialogs.
- Keep pure drawing state (strokes, active multi-touch pointers, selected color, tap-to-dot points, clearing) in platform-independent Kotlin classes (`DrawingBoardState`, `PaletteColor`) decoupled from Android `View` / `Canvas` so behavior stays fast and unit-testable.
- Keep toddler-proofing mechanics explicit in `MainActivity` and `ImmersiveModeController`: sticky immersive system bars, display-cutout safe padding on controls, back-gesture suppression, and edge system-gesture exclusion.
- Keep store metadata, release notes, and store graphics version-controlled under `app/src/main/play/` so Google Play updates stay automated.
- Keep all signing keystores, keystore passwords, and Google Play service-account JSON credentials strictly inside gitignored `.local/` (or environment variables). Never commit, log, or print secrets.

## Project Structure
- `app/src/main/java/com/dorely/babyproofpainting/` contains the Android app entry point, drawing model, custom canvas view, color palette rail, and immersive/toddler-proofing helpers.
- `app/src/main/res/` contains Android resources, adaptive launcher icons, themes, and colors.
- `app/src/main/play/` contains Gradle Play Publisher store listings, graphics, contact metadata, and release notes.
- `app/src/test/java/com/dorely/babyproofpainting/` contains JVM unit tests.
- `publishing/` contains public policy documents (`PRIVACY_POLICY.md`, `TERMS_OF_SERVICE.md`).
- `scripts/` contains local release gating and Google Play publishing PowerShell helpers.
- `docs/` contains Play Console one-time setup and release documentation.

## Code Style
- Write concise, idiomatic Kotlin with explicit control flow over clever abstractions.
- Keep classes small and focused; avoid introducing frameworks, permissions, or UI chrome that do not directly serve `VISION.md`.
- Validate any UI or input change against `VISION.md`: never add menus, pop-up dialogs, modal parental gates, or controls that can pull focus away from the canvas.
- Remove superseded code and concepts when replacing them. Do not leave deprecated handlers, unused permissions, or compatibility shims in place unless explicitly requested.

## Build & Run
- Run unit tests: `.\gradlew.bat testDebugUnitTest`
- Build debug APK: `.\gradlew.bat assembleDebug`
- Build release AAB: `.\gradlew.bat bundleRelease`
- Run unit tests and debug build verification for all code changes.
- For visual or touch/immersive changes, verify on the local Android emulator (`Pixel_Tablet` AVD via `adb`) and stop any emulator process you started once verification finishes.
- Keep temporary screenshots, logs, keystores, and credentials in gitignored `.local/` or `artifacts/`.

## Play Store Publishing
- Publishing is automated through Gradle Play Publisher and `scripts/publish-play.ps1` (gated by clean, pushed `master` checks in `scripts/release.ps1`).
- Never run live Play Store uploads or track promotions unless the user explicitly asks to publish.
- See `docs/play-console-setup.md` for the minimal one-time Play Console setup and local credential file paths.

## Conventions
- When you need to understand the current wiring, start with `VISION.md`, then `FILEMAP.md`, then `MainActivity.kt` and `DrawingBoardState.kt`.
- Trace each requested change through its full impact area before considering the work complete, including touch edge cases, insets/orientation behavior, unit tests, Play metadata/assets if affected, and docs.
- Never log, print, or commit secrets, keystores, or service account keys.
