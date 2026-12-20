# Changelog

## Unreleased

### Rename
- The app is now called **SAI Next** (`app_name`), the full name "Split APKs Installer" is kept for the about screen and the installer toolbars
- Application ids changed: `com.aefyr.sai` → `com.ayonovdenizs.sainext`, `com.aefyr.sai.fdroid` → `com.ayonovdenizs.sainext.fdroid`
- Java package and source directories moved to `com.ayonovdenizs.sainext`, including fully qualified class names in layouts and the internal broadcast action strings
- Because the package changed, SAI Next is a separate app on the device and does not receive updates of the original SAI; existing backups/settings are not migrated automatically
- All in-app texts now call the app "SAI Next" across all 20 locales (historical version mentions like "SAI 3.10+" and the "SAI Gold" theme name are kept as is)
- About screen: added a fork note, the source link now points to this repository
- CONTRIBUTING: issue links and the fork instructions now point to this repository
- README, fastlane metadata and the CI artifact name updated accordingly

### About screen
- Redesigned from scratch: toolbar with a title, a header card with the app icon, name and version, a fork note, link rows (source code, issues, original SAI, translations, donate) and a build info card
- Build info card shows the package name, version, flavor/build type, minimum Android and the current device; pressing and holding it copies all of that to the clipboard for bug reports
- The "tap the logo three times" easter egg for the secret settings is still there

### CI
- GitHub Actions builds the debug APK of both flavors (`fdroid` and `normal`) on push/pull request/manual run and uploads them as artifacts
- `gradlew` is now marked as executable so `./gradlew` works on clean checkouts (including CI)
- Stale bot moved from `actions/stale@v1` to `actions/stale@v9`
- `PseudoApkSigner` (Apache-2.0) is vendored into the sources, its JitPack artifact no longer resolves
- The transitive jcenter-only `com.google.android:flexbox:1.1.1` of FlexFilter is excluded in favor of `com.google.android.flexbox:flexbox:3.0.0`
- `android.nonFinalResIds=false` keeps resource ids final, the app still has `switch` statements over `R.id`


## 4.6 (61)

### Android 15 / targetSdk 35
- Updated the build to Gradle 8.9, Android Gradle Plugin 8.7 and Java 17, the app now targets Android 15 (API 35)
- Removed dead jcenter/bintray repositories, all dependencies now come from Google Maven, Maven Central and JitPack
- Replaced unavailable dependencies: `com.google.android:flexbox:2.0.1` → `com.google.android.flexbox:flexbox:3.0.0`, Shizuku moved from the dead bintray repository to `dev.rikka.shizuku:api:12.2.0` / `provider:12.2.0`, updated AppCompat, Material Components, Room, Glide, Gson, Lifecycle, Preferences, RecyclerView and LeakCanary
- Added `android:exported` to all components with intent filters, as required by Android 12+
- Added `foregroundServiceType="dataSync"` to the backup service and migrated to `ServiceCompat.startForeground`, as required by Android 14+
- Added the `POST_NOTIFICATIONS` permission and a runtime request, as required by Android 13+
- Fixed `PendingIntent` mutability flags (`FLAG_IMMUTABLE` for the backup cancellation action, `FLAG_MUTABLE` for package installer callbacks) and app-scoped the installer broadcast, as required by Android 12+
- Added `RECEIVER_EXPORTED`/`RECEIVER_NOT_EXPORTED` flags to all runtime broadcast receivers, as required by Android 14+
- Added `QUERY_ALL_PACKAGES` so that the installed apps list keeps working on Android 11+
- Added "All files access" (`MANAGE_EXTERNAL_STORAGE`) support: storage access is checked before opening the built-in file picker, and a new "Storage access" item in the settings shows the current state and opens the system screen
- Opted out of the enforced edge-to-edge mode of Android 15 to keep the existing layouts intact

### Other
- Version bumped to 4.6 (61)
- Google Play flavor no longer fails the build when `app/google-services.json` is missing
- App details screen: added "Copy package name" and "Uninstall app" actions
- Added building instructions to the README
