# Build and install

## 1. Math core (works today)

```powershell
.\gradlew.bat :transit-core:test
```

Needs JDK 17+. On the original machine Java was found at
`%LOCALAPPDATA%\Android\jdk\jdk-21.0.13.0.2+1` (not on PATH), so set `JAVA_HOME` first or use
`scripts\test-core.ps1`. If Gradle fails with `PKIX path building failed`, run Java with the
Windows certificate store (`-UseWindowsTrustStore` in the script; it sets
`JAVA_TOOL_OPTIONS=-Djavax.net.ssl.trustStoreType=Windows-ROOT`).

## 2. APK (after SETUP_CHECKLIST.md sections B and C)

These steps are written from the official setup document and standard Android tooling.
**None of them has been run for Transit Room yet.** Replace the placeholders with the real
values the PICO template produces and fix any step that differs.

1. Open the repository root in Android Studio (launched with the environment launcher the
   official setup creates, so it sees the right SDK and JDK). Let Gradle sync. Do not accept
   AGP/Kotlin/Gradle upgrade suggestions that the PICO template does not support.
2. Build the debug APK with the Gradle wrapper:
   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```
   Expected output (standard Android layout, to confirm):
   `app\build\outputs\apk\debug\app-debug.apk`
3. Start the official **PICO Emulator** with the dedicated virtual device, using the
   command or Android Studio action that the PICO tooling documents. Wait until it has
   finished booting and `adb devices` lists it as `device`.
4. Install and launch (Android platform-tools; `<serial>` from `adb devices`,
   `<package>` and `<activity>` from the app's manifest):
   ```powershell
   adb -s <serial> install -r app\build\outputs\apk\debug\app-debug.apk
   adb -s <serial> shell am start -n <package>/<activity>
   ```
   `adb` lives in `%LOCALAPPDATA%\Android\Sdk\platform-tools` (not on PATH on the original
   machine).
5. Wait for the scene to load (boot completion is not scene readiness), then check the
   emulator checklist in `VERIFICATION.md`.

## 3. Release APK for the submission

- The rules require "an installable APK", attached as a GitHub release or linked in the form,
  unchanged until the winner announcement. A debug-signed APK installs on the emulator; a
  release build needs your own signing key.
- If you sign a release build: create the keystore yourself, keep it **outside** the
  repository, and never commit it (`*.jks`, `*.keystore`, `keystore.properties` are
  git-ignored).
- After building the APK you submit, install **that exact file** on a freshly wiped emulator
  device and repeat the emulator checklist before attaching it to the release.

## 4. Judge testing instructions (draft for the Devpost form, untested)

Not tried yet: there is no APK. Run these steps yourself on a fresh emulator device before
pasting them into the form.

1. Install the PICO Emulator by following the official PICO Space Program setup.
2. Download `TransitRoom-<version>.apk` from the GitHub release.
3. `adb install -r TransitRoom-<version>.apk`, then open **Transit Room** from the emulator's
   app library.
4. Try: pause, scrub, reset; choose a prediction, then tilt the orbit; try the challenge
   "Make the dip disappear".
