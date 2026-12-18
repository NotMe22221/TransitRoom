# Verification status

Only results that were actually observed are recorded here. "Not run" means not run.

## Machine inventory (checked 2026-12-17, Windows 11 Pro, AMD64)

| Tool | Status | Details |
| --- | --- | --- |
| JDK | Installed, **not on PATH**, `JAVA_HOME` unset | `%LOCALAPPDATA%\Android\jdk\jdk-21.0.13.0.2+1` (Microsoft OpenJDK 21.0.13 LTS) |
| Android SDK | Partly installed; `ANDROID_HOME` unset | `%LOCALAPPDATA%\Android\Sdk`: platforms `android-36`; build-tools `35.0.0`; cmdline-tools `latest` (23.0); platform-tools (adb); **no system images, no emulator package, no NDK** |
| Android Studio | **Not found** | not in `Program Files` or `%LOCALAPPDATA%\Programs` |
| PICO CLI (`@picoxr/pico-cli`) | **Not installed** | not in global npm packages; no `pico` command |
| PICO Spatial SDK / template / IDE plugin | **Not installed** | no `~/.pico`, nothing in the Gradle cache |
| PICO Emulator | **Not installed** | |
| `pico-dev-knowledge` / `pico-spatial-editor` MCP | **Not available** in this agent session | |
| Node / npm | Installed | Node v24.18.1, npm 11.16.0 |
| Gradle | Cached distributions only | 8.14.3 (all) and 9.4.1 (bin) in `~/.gradle/wrapper/dists`; project uses wrapper 8.14.3 |
| Git | Installed | |
| Existing AVD | `busglance` (belongs to another project; untouched) | |

Because the PICO SDK and official sample are not installed, **no PICO API has been
inspected or called**. The scene is a stub.

A separate setup session ("pico-setup") was started on 2026-12-17 to install the official
toolchain. Its results are **not recorded here yet**: this table still shows the state
before it ran.

## What ran

| Check | Result | Evidence |
| --- | --- | --- |
| `gradlew.bat :transit-core:test` (Gradle 8.14.3, Kotlin 2.2.21, JDK 21, JVM target 17) | **33 tests, 0 failures, 0 skipped**, 2026-12-18T01:23Z (2026-12-17 19:23 Central) | `transit-core/build/test-results/test/*.xml`, report in `transit-core/build/reports/tests/test/index.html` |
| Required scenario: no overlap | Pass | `TransitModelTest` "no overlap - planet beside the star leaves full brightness" |
| Required scenario: partial overlap | Pass (also cross-checked against brute-force grid integration) | "partial overlap - planet on the star's limb …" and `DiscOverlapTest` |
| Required scenario: planet behind the star | Pass (flux exactly 1.0 with discs aligned) | "planet behind the star hides nothing …" |
| Required scenario: centred transit, k = 0.1 → 1 % drop | Pass (flux 0.99 ± 1e-12) | "centred transit with radius ratio 0_1 gives a 1 percent drop" |

| `gradlew.bat clean :transit-core:test --rerun-tasks` after the robustness fixes | **37 tests, 0 failures, 0 skipped**, 2026-12-18T02:02Z (2026-12-17 20:02 Central) | `transit-core/build/test-results/test/*.xml` |
| New `TransitSessionRobustnessTest` (4 tests) before the fix | All 4 **failed**, confirming the bugs: out-of-range/NaN slider values threw exceptions; a radius change during an open tilt was blamed on the tilt | Gradle console, 2026-12-17 ~19:58 Central |
| `gradle-wrapper.jar` integrity | SHA-256 matches `https://services.gradle.org/distributions/gradle-8.14.3-wrapper.jar.sha256` | 7d3a4ac4…296172 |
| Secret scan (`grep` for keys/tokens/passwords/private keys over all tracked and new files) | No matches | 2026-12-17 |
| `scripts\test-core.ps1 -UseWindowsTrustStore` | BUILD SUCCESSFUL, 2026-12-17 19:26 Central; tests were UP-TO-DATE (not re-executed) | console output |

Notes from the run:
- The first test run failed before compiling: Java could not verify the TLS certificate
  for Maven Central (`PKIX path building failed`), while Windows tools could. Running Java
  with `-Djavax.net.ssl.trustStoreType=Windows-ROOT` (Windows certificate store, verification
  still on) fixed it.
- Generating the wrapper needed `--no-validate-url --offline` because Gradle's online URL
  check failed for the same reason.

## Remaining checks (none of these has been run)

### APK checks
- [ ] PICO template generated with the official tooling; template builds unchanged.
- [ ] `:app` module added and depends on `:transit-core`; Gradle sync succeeds in Android Studio.
- [ ] Every SDK API used is recorded as verified in `app/README.md`.
- [ ] `:app:assembleDebug` succeeds; APK path recorded.
- [ ] Release/submission APK built; SHA-256 recorded; same file attached to the GitHub release.

### Emulator checks (official PICO Emulator, latest stable; record its version)
- [ ] Emulator boots; `adb devices` shows it.
- [ ] APK installs (`adb install -r`) and the declared activity launches.
- [ ] Process stays alive ≥ 60 s after the scene is ready, no fatal crash in logcat.
- [ ] Screenshot: star, planet, orbit guide, **observer marker with label**, graph, model label, controls all visible and readable.
- [ ] Two time-separated screenshots show the planet moving and the graph cursor moving with it.
- [ ] Moving the viewpoint does not change the graph (observer independent of view).
- [ ] Centred transit at k = 0.1 shows ≈ 99.00 % brightness in the app.
- [ ] Planet behind the star: graph stays at 100 %.
- [ ] Tilt control is locked until a prediction is chosen; result card appears after release.
- [ ] Radius control changes dip depth.
- [ ] Pause stops motion; Play resumes; scrub moves planet and cursor together and pauses; Reset restores the start.
- [ ] Challenge: tilting past the critical angle makes the dip disappear and shows "solved".
- [ ] Input route used for each check recorded (spatial pointer automation vs. manual human confirmation).
- [ ] Freshly wiped device: install the exact submission APK and repeat the launch check.
- [ ] 100-second video recorded from the emulator (see `VIDEO_PLAN.md`).
