# Minimal Google Play Console Setup

Google's Play Developer API does not allow creating a brand-new app or completing initial store policy questionnaires from the command line. Once you complete the one-time checklist below, **everything else** — uploading signed `.aab` bundles, pushing release notes, updating store descriptions, icon, feature graphic, and screenshots, and promoting from internal testing to production — runs from the terminal with `scripts/publish-play.ps1`.

---

## Step 1: Generate Your Local Upload Keystore (Once)

Run from the repo root:

```powershell
.\scripts\init-keystore.ps1
```

This creates `.local/upload-keystore.jks` and `.local/keystore.properties` (both gitignored). Back both files up in your password manager.

Then build your first signed `.aab`:

```powershell
.\scripts\release.ps1
```

Output path: `app/build/outputs/bundle/release/app-release.aab`

---

## Step 2: One-Time Play Console Shell Setup

In [Google Play Console](https://play.google.com/console) under your **Dorely** developer account:

1. **Create app**
   - App name: `Baby Proof Painting`
   - Default language: `English (United States) – en-US`
   - App or game: `App` (or `Game`, free)
   - Free or paid: `Free`
2. **Upload the first `.aab` to Internal testing** (required once by Google so the package name `com.dorely.babyproofpainting` is bound to Play App Signing)
   - Go to **Test and release → Testing → Internal testing → Create new release**.
   - Accept **Google Play App Signing** if prompted.
   - Upload `app/build/outputs/bundle/release/app-release.aab` and save/roll out to internal testing.
3. **Complete the one-time App Content declarations** (**Policy and programmes → App content**):
   - **Privacy Policy URL:** `https://github.com/Dorely/FingerPainting/blob/master/publishing/PRIVACY_POLICY.md`
   - **Ads:** No, my app does not contain ads.
   - **App access:** All functionality is available without special access.
   - **Content rating:** Complete the quick IARC questionnaire (no violence, no user interaction, no data sharing).
   - **Target audience and content:** Includes young children (under 5 / 6–8); note it has zero ads, zero data collection, zero IAP, and zero external links (Families policy compliant).
   - **Data safety:** Select **No** to collecting or sharing any user data.
   - **Government apps / Financial features / Health:** None apply.
4. **Grant API access to your service account** (**Users and permissions**):
   - If you already have a Google Cloud service account linked to your Dorely Play Console (for example the service account used for `Princess Doll Dressup`), simply open it in **Users and permissions → App permissions** and add **Baby Proof Painting** with permissions to **View app information**, **Manage testing track releases**, **Manage production releases** (if you want CLI promotion), and **Manage store presence** (so CLI can push descriptions, icon, feature graphic, and screenshots).
   - Place that service account's JSON key at `.local/play-service-account.json` (gitignored), or set the `ANDROID_PUBLISHER_CREDENTIALS` environment variable.

---

## Step 3: Automated CLI Publishing Forever After

Once Step 2 is done, you can stay out of Play Console:

```powershell
# Sync store title, short/full descriptions, contact info, icon, feature graphic, and screenshots:
.\scripts\publish-play.ps1 -ListingOnly

# Build, test, verify, and upload a new signed AAB to Internal testing (plus sync listing):
.\scripts\publish-play.ps1 -Track internal -IncludeListing

# Promote the verified Internal testing release to Production from the CLI:
.\scripts\publish-play.ps1 -PromoteTo production -FromTrack internal
```

### Bumping Versions

Update `appVersionCode` and `appVersionName` in `gradle.properties`, update `app/src/main/play/release-notes/en-US/default.txt`, commit and push to `master`, then run `.\scripts\publish-play.ps1`. (Gradle Play Publisher also has `ResolutionStrategy.AUTO` enabled so it won't fail if you forget to bump `appVersionCode`.)
