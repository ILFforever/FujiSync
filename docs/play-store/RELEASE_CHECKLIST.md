# Google Play release checklist

Checked against Google Play's requirements as published in December 2026. Re-check the linked
pages before submitting, since Play changes these each year.

## Already in place in the code

- **Target API**: `targetSdk = 36`. Play has required API 36 for new apps and updates since
  31 August 2026. https://developer.android.com/google/play/requirements/target-sdk
- **Two store flavors**: `play` hides Developer tools (Monitor, tether shots, probes), the
  GitHub updater and the donation link. Build only the `play` flavor for Play.
- **No self-updating code in the Play build**: the GitHub download-and-install code now lives
  in `src/github`; the Play build gets a stub with no network or install code.
  `REQUEST_INSTALL_PACKAGES` is only in `src/github`.
- **Permissions**: no storage, media or location permissions. `RECORD_AUDIO` is removed from
  the Play build. Photos are picked with the system picker.
- **16 KB page size**: the only native code is UVCAndroid 1.0.13 (libuvc, libusb, libyuv,
  libjpeg-turbo). Its arm64 and x86_64 libraries have 16 KB LOAD and RELRO alignment, and
  AGP 8.13 aligns uncompressed libraries in the bundle. Play enforces this for updates from
  1 February 2027. https://developer.android.com/guide/practices/page-sizes
- **R8**: minify and resource shrinking on for release; stale keep rule for the old
  `com.paeki.fujirecipes` package removed; desktop-JDK warnings from hutool silenced.
- **Cleartext traffic** off, **allowBackup** off.
- **Camera** marked optional so tablets without a rear camera can install; the QR screen no
  longer crashes there.
- **Open-source notices** for bundled libraries on the About → License page.

## Build the bundle

Play takes an Android App Bundle (.aab), not an APK.

```
./gradlew :app:bundlePlayRelease
```

Output: `app/build/outputs/bundle/playRelease/app-play-release.aab`.

Signing reads `releaseStoreFile`, `releaseStorePassword`, `releaseKeyAlias` and
`releaseKeyPassword` from `local.properties` (git-ignored) or `RELEASE_*` environment
variables. Never commit the keystore or these values.

Before uploading:
1. Install the release build on a phone (`./gradlew :app:installPlayRelease` with a signing
   config, or bundletool) and run through read, write, library, QR and the Scan tile, since
   R8 can break things a debug build hides.
2. In Android Studio, Build → Analyze APK on the APK, and check the `lib/` Alignment column
   shows no warnings.
3. Raise `versionCode` for every upload. Play never accepts the same or a lower number again.

## Play Console steps (yours)

1. **Developer account**: one-time US$25 registration, identity verification. Personal
   accounts created after 13 Nov 2023 must run a **closed test with at least 12 testers opted
   in for 14 days in a row** before applying for production access; Google then reviews the
   application, usually within 7 days.
   https://support.google.com/googleplay/android-developer/answer/14151465
2. **App signing**: Play App Signing is mandatory. Choose whether Play generates the app
   signing key or you upload your existing release key. If you upload the key that signs your
   GitHub APKs, people who sideloaded can update from Play without uninstalling; if Play
   generates a new key, they must uninstall first (and lose their on-device library, since
   backup is off). You then sign uploads with a separate upload key.
3. **Create the app**: default language, name, free, app (not game).
4. **App content** pages: see `PLAY_CONSOLE_ANSWERS.md`.
5. **Store listing**: see `STORE_LISTING.md`.
6. **Closed testing track**: upload the .aab, add testers by email list or Google Group, share
   the opt-in link, keep 12+ opted in for 14 days.
7. **Apply for production**, then roll out (a staged rollout is a good idea for a first
   release).

## Developer verification and the GitHub APK

From 30 September 2026, Android in Thailand (with Brazil, Indonesia and Singapore) only
installs apps from verified developers through the listed app stores, with wider rollout in
2027. Play developers are registered automatically. Since you also ship APKs on GitHub, use
the same Play Console account to register the package name and signing key for off-Play
distribution, or those APKs may need the "advanced flow" to install.
https://developer.android.com/developer-verification/guides

## Risks worth checking (not verdicts)

- **"Fuji" in the app name**: Play's impersonation and intellectual property policies can
  catch names that use a brand. The listing and the app say clearly that FujiSync is not
  affiliated with FUJIFILM. Film simulation names (Velvia, Provia, Acros and others) are
  Fujifilm trademarks used descriptively. If Play flags the name, a rename is the usual fix.
- **Camera body images** (`res/drawable/camera_*.png`): if these are Fujifilm's own product
  photos, they are Fujifilm's copyright. Replacing them with your own photos or drawings
  removes that risk.
- **libusb is LGPL-2.1**: it ships as a separate shared library, which is the usual way to
  meet the LGPL, and the License page now names it. The Play build includes it even though
  Monitor is hidden there.
- **`fxw_posts.json`** at the repo root holds Fuji X Weekly post data. It is not in the app,
  but the repo is public, so consider whether it should stay.
- **ML Kit diagnostics**: see the Data safety section of `PLAY_CONSOLE_ANSWERS.md`.
