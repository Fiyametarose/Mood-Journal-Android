# Mood Journal for Android

A native Android app for recording a daily mood and journal entry. This review copy is prepared for the `Fiyametarose/Mood-Journal-Android` project name; the original package name and source attribution/comments are retained.

## Features

- Create entries with a date, one of ten moods, a title, and journal text.
- Save incomplete entries as drafts; empty entries are not saved.
- Browse entries, view a day or mood filter, search title/body text, and sort entries chronologically.
- Edit and delete saved entries.
- Store entries locally in a Room database.

## Architecture

The Android activities present the journal and delegate entry operations to a
`JournalViewModel`. A `JournalRepository` coordinates the `JournalEntryDao` and
Room database; entries remain on-device.

```mermaid
flowchart LR
    UI[Journal activities] --> VM[JournalViewModel]
    VM --> Repository[JournalRepository]
    Repository --> DAO[JournalEntryDao]
    DAO --> DB[(Room database)]
    DB --> Entry[JournalEntry]
```

## Build and test

Requirements: Android Studio or Gradle, JDK 17+, Android SDK Platform 35, and Android Build Tools compatible with Android Gradle Plugin 8.8.1. The project uses the Gradle 8.10.2 wrapper and Java 11 source compatibility. Gradle may need internet access to obtain its distribution and Maven dependencies. Use normal HTTPS certificate verification; do not disable TLS checks.

On Windows, from the project directory:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

To run device tests on an available emulator or connected device:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

An SDK path can be configured through Android Studio or an ignored machine-local `local.properties`. No release signing configuration or release APK is included.

The `.github/workflows/android-ci.yml` workflow builds the debug app and runs unit tests on pushes and pull requests, then runs the focused instrumentation tests on an API 35 emulator. It requires no secrets and can also be started manually.

## Emulator screenshot

This genuine capture shows the empty journal screen from the successful API 35 Pixel 2 emulator run [46594639275](https://github.com/Fiyametarose/Mood-Journal-Android/actions/runs/46594639275). It contains no journal entries or personal data.

![Mood Journal Android empty screen](docs/screenshots/mood-journal-home.png)

## Privacy and data behavior

Journal entries are stored on-device in the app's Room database. The app has no account, sync feature, or declared network permission. It does not encrypt the database or provide an app lock.

Android automatic backup is disabled, and the legacy full-backup rules and Android 12+ cloud-backup/device-transfer rules explicitly exclude the database. Consequently, entries are not intended to move to a new device or be restored from Android backup. Uninstalling or clearing app storage can permanently remove entries. Changing the policy does not erase backups made by earlier app versions or copies already held elsewhere; a prior backup could still be restored depending on OS/device behavior. Keep separate records if needed and treat the journal as sensitive.

## Assets and attribution

The archive supplied for this review had no project-level license or verifiable attribution/license information for its scenic header and mood PNGs. Those unverified images have been replaced in this copy with simple project-authored vector illustrations; no third-party asset license is asserted for them. The original source attribution/comments in retained source files have not been removed. No project license is included, and this repository does not grant rights to reuse its source or content. Review attribution and rights before redistributing or licensing it.

## Limitations and validation

This is a local-only journal, not a medical or crisis-support tool. The app has no encryption, lock screen, cloud sync, or recovery mechanism. Its UI and data workflows have not been fully validated on physical devices.

Review validation (2026-12-01): `.\gradlew.bat --no-daemon assembleDebug testDebugUnitTest` passed with normal TLS certificate verification. GitHub Actions run [46594639275](https://github.com/Fiyametarose/Mood-Journal-Android/actions/runs/46594639275) passed the host build/unit tests and both focused emulator instrumentation tests, then uploaded the screenshot shown above. The APK at `app\build\outputs\apk\debug\app-debug.apk` is a development/debug build, not a production release.

## Development provenance

This repository was initialized from the reviewed source at original commit `d70e25d458338bc52dad72c9a3bc4d880cf6a8d2`. The original history records GitHub Copilot assistance. Existing attribution, license notices, and project evidence are preserved.
