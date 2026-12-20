# SAI Next

[![Build](https://github.com/ayonovdenizs/SAI/actions/workflows/build.yml/badge.svg)](https://github.com/ayonovdenizs/SAI/actions/workflows/build.yml)

**SAI:** [![Crowdin](https://badges.crowdin.net/e/41f9a3ccbf8465a9e00d072a3d94c8ff/localized.svg)](https://polychromaticfox.crowdin.com/split-apks-installer) **Filepicker lib:** [![Crowdin](https://badges.crowdin.net/e/65d554d61414e716f8e846f8f5b9342b/localized.svg)](https://polychromaticfox.crowdin.com/sai-filepicker)

SAI Next (Split APKs Installer) is an Android app that lets you install split APKs (such as ones distributed as Android App Bundle). It has both rooted and rootless installation methods.

SAI Next is a renamed fork of [SAI](https://github.com/Aefyr/SAI). It uses its own application ids
(`com.ayonovdenizs.sainext` and `com.ayonovdenizs.sainext.fdroid`), so it installs alongside the original
app and won't receive its updates. It isn't published to Google Play or F-Droid under these ids yet,
which is why there are no store badges above.

## State of SAI
SAI is kinda dead cause I have no motivation for continuing its development. I will probably maybe still occasionally fix bugs and add small features/improvements, focusing on the installer functionality, but idk. If you're looking for an actual backup solution, you can try [OAndBackupX](https://f-droid.org/packages/com.machiav3lli.backup/) or [Swift Backup](https://play.google.com/store/apps/details?id=org.swiftapps.swiftbackup).

## Building

Requirements:
- JDK 17
- Android SDK with platform 35 installed (`ANDROID_HOME` or `local.properties` set up)

The F-Droid flavor has no Google dependencies and builds without any additional setup:

```
./gradlew assembleFdroidDebug
./gradlew assembleFdroidRelease
```

Every push and pull request is built by GitHub Actions: the debug APK of both flavors is uploaded as
the `sai-next-fdroid-debug` and `sai-next-normal-debug` artifacts (see the Actions tab).

The Google Play (`normal`) flavor additionally uses Firebase, so it needs `app/google-services.json`.
If that file is missing the Google Services and Crashlytics plugins are skipped (you'll get a warning
in the build log), so the flavor can still be compiled for testing.

## Android 11+ and storage access

Starting with Android 11 apps can't read or write files in the shared storage directly, while SAI's
built-in file picker and folder-based backups are built around regular file paths. To keep them working
SAI asks for the "All files access" permission (`MANAGE_EXTERNAL_STORAGE`) and provides a shortcut to the
system screen for granting it in Settings → Storage access. The system file picker (SAF) keeps working
without that permission.

On Android 10 the "All files access" permission doesn't exist, so use the system file picker for picking
APKs there.

## Contributing
Please read [Contributing guide](/CONTRIBUTING.md)

## Exported .apks files meta
SAI adds some meta information to .apks files it exports, you can find the description of the format it uses in the [Meta format description](/META-FORMAT.md)

## License
SAI is licensed under [GPLv3](/LICENSE)
