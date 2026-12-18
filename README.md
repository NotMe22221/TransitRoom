# Transit Room

A spatial lesson for PICO about how astronomers find planets around other stars by the
**transit method**: when a planet passes in front of its star, the star looks slightly
dimmer. In Transit Room the learner stands next to a small star system, tilts the
planet's orbit, changes the planet's size, and watches a floating brightness graph change
in step with the motion.

Being built for the **Build with AI – PICO Space Program** hackathon:
**Native Spatial SDK track** (Kotlin), intended for the **University Cup**. Not submitted
yet. University Cup eligibility (every team member a university student or researcher aged
18+) still has to be confirmed by the entrant.

> **Current status (2026-12-17): math core done and tested; the 3D scene is not built yet.**
> The PICO tooling was not installed on the development machine yet, so the scene layer
> is a documented stub (`app/README.md`). **No APK has been built and nothing has run in the
> PICO emulator.** The "What the learner does" list below describes the design; the logic
> behind it exists and is unit-tested in `transit-core`, but the 3D scene doesn't exist yet.
> See [VERIFICATION.md](VERIFICATION.md) for exactly what has and has not been run.

## What the learner does

1. Watches one star and one orbiting planet in the room.
2. Sees a clearly marked, **fixed observer direction**: the brightness graph is what a
   distant observer along that arrow would measure, no matter where the learner walks or looks.
3. Watches the floating brightness graph, whose cursor moves with the planet.
4. **Predicts first**: before the tilt control unlocks, the learner picks what will happen
   to the dip (deeper, shallower, shorter, disappears, …). After the change, the app
   compares the prediction with what actually happened and explains why.
5. Changes the planet's radius.
6. Uses pause, scrub (drag through time), and reset.
7. Challenge: **make the dip disappear**.

## The model (stated in the app)

*Simplified model: uniform-brightness star (no limb darkening), dark planet, circular orbit,
distant fixed observer. Not to scale.*

- Lengths are in units of the star's radius (R* = 1). Planet radius ratio k = Rp/R*,
  orbit radius a, inclination i (90° = edge-on to the observer).
- Planet position, observer along +Z: `x = a sin φ`, `y = a cos φ cos i`, `z = a cos φ sin i`.
- Projected separation on the sky: `d = sqrt(x² + y²)`.
- The obscured area is the overlap of two discs (radius 1 and k, centres d apart), and it is
  computed **only when the planet is in front** (`z > 0`). Behind the star it is 0.
- Relative brightness = `1 − overlap / π`. A centred transit with k = 0.1 gives exactly 0.99,
  a 1 % drop.
- The dip disappears when the impact parameter `b = a cos i` reaches `1 + k`.

## Repository layout

| Path | What it is | Builds today? |
| --- | --- | --- |
| `transit-core/` | Pure Kotlin/JVM: disc overlap, orbit geometry, light curve, lesson state machine (prediction gate, pause/scrub/reset, challenge). No Android or PICO dependency. | **Yes**, 37 unit tests |
| `docs/KEY_FUNCTIONS.md` | The three most important functions in plain English, with a quiz. | — |
| `docs/SUBMISSION_CHECKLIST.md` | Every rule requirement, its status, and what proves it. | — |
| `app/` | PICO Spatial SDK scene. **Stub**: plan and API-verification table only. | No |
| `scripts/test-core.ps1` | Runs the core tests on Windows. | — |
| `SETUP_CHECKLIST.md` | Accounts, Discord, SDK, emulator: steps the user must do. | — |
| `BUILD_AND_INSTALL.md` | APK build and emulator install steps. | — |
| `VIDEO_PLAN.md` | 100-second demo video plan. | — |
| `LICENSE` | MIT licence for this project's own code. | — |
| `LICENSE_CHECKLIST.md` | Third-party licences to check before submission. | — |
| `AI_USE_LOG.md` | AI tools, exact model and prompts used. | — |
| `VERIFICATION.md` | What is installed, what ran, what remains. | — |

## Run the math tests

Requires a JDK 17 or newer.

```powershell
.\gradlew.bat :transit-core:test
```

or `powershell -ExecutionPolicy Bypass -File .\scripts\test-core.ps1` (add
`-UseWindowsTrustStore` if Gradle reports `PKIX path building failed`).

## Build and install the app

Not possible yet: see [BUILD_AND_INSTALL.md](BUILD_AND_INSTALL.md) and
[SETUP_CHECKLIST.md](SETUP_CHECKLIST.md).

## AI use

Built with an AI coding agent. See [AI_USE_LOG.md](AI_USE_LOG.md) for the tool, exact model
and prompts.

## Licence

[MIT](LICENSE). Third-party components and their licences are tracked in
[LICENSE_CHECKLIST.md](LICENSE_CHECKLIST.md).
