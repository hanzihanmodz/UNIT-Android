# UNIT Android

Android-native Kotlin interface for the original UNIT C++17 engine.

- App: UNIT Android
- Application ID: `com.hanzihan.unit`
- ABI: `armeabi-v7a`
- Minimum Android: 8.0 (API 26)
- Build: GitHub Actions (`.github/workflows/android.yml`)

## Build

Run the **Build UNIT Android APK** workflow manually from GitHub Actions. The APK is uploaded as the artifact `UNIT-Android-armeabi-v7a-debug`.

## Current interface

The first Android port provides a native Kotlin GUI and calls the original UNIT command engine through JNI. Select a command (`detect`, `unpack`, `pack`, `exp`, `imp`, `locate`, `md5`) and enter the arguments expected by that UNIT subcommand. Paths must currently be accessible filesystem paths; Android Storage Access Framework integration is a follow-up task.

The project uses upstream UNIT's pinned FetchContent dependencies. Android compilation may expose platform-specific dependency issues that need to be fixed in a subsequent build iteration.
