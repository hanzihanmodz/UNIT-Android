# Build the APK (one APK, contains 64-bit and 32-bit; Android picks the right one)
1. Upload this whole folder to a new GitHub repo (branch `main`).
2. Open the Actions tab -> "Android APK" -> Run workflow (it also runs on push).
3. Download the `UNIT-Toolbox-apk` artifact, unzip, install `app-debug.apk`.
4. Open the app, grant "All files access", put your files in /sdcard/UNIT, run e.g. `unpack game.BIN`.
Note: MP3 input for `imp snd` is disabled in this build (WAV works).
