# `app/`: PICO Spatial SDK scene (STUB, not built yet)

**Status: not implemented. Nothing in this folder compiles or runs.**

This folder holds the plan for the scene layer only. No PICO API is called anywhere in
this repository yet, because none of the PICO tooling (PICO CLI, Spatial SDK, Android
Studio + PICO Spatial plugin, PICO Emulator, `pico-dev-knowledge` MCP) was installed when
the project was started (2026-12-17). The brief says to inspect the installed SDK and
official sample first and to verify APIs before calling them, so no SDK code has been
written from memory.

## How to create the module (after SETUP_CHECKLIST.md is complete)

1. Generate the project scaffold with the **official** PICO tooling (the PICO CLI / Android
   Studio PICO Spatial template that the official setup installs). Do not hand-write
   Gradle/AGP/manifest settings: keep the template's Gradle, AGP and Kotlin versions.
2. Build and run the official template once on the emulator **unchanged**. Record the
   emulator version and template/SDK versions in `../VERIFICATION.md`.
3. Move the generated app module into this folder (or point `settings.gradle.kts` at it),
   add `include(":app")`, and add `implementation(project(":transit-core"))`.
   If the template's Kotlin version differs from the root `build.gradle.kts`, align the
   root plugin version to the template's.
4. Before calling any SDK API, look it up in the installed SDK sources / official sample /
   `pico-dev-knowledge` (`query_graph`). Write the verified API name and its source in the
   table below.

## What the scene must do (all logic already exists in `:transit-core`)

The scene owns one `TransitSession`. Every frame it calls `session.tick(dtSeconds)` and
draws `session.snapshot()`. It must not compute any physics itself.

| Element | Reads from `SceneSnapshot` | Notes |
| --- | --- | --- |
| Star (sphere, emissive) | radius 1 (model units) at origin | Starting scale to try: 1 model unit = 0.10 m |
| Planet (sphere) | `planetPosition`, `planetRadius` | at k = 0.1 that is 1 cm radius; check visibility in emulator |
| Orbit guide (thin ring) | `params.inclinationDeg`, `params.orbitRadius` | tilt about system X axis |
| **Observer marker** | `observerDirection` | Fixed arrow + label "Observer (fixed)". Anchored to the system, **never** to the headset. |
| Floating brightness graph | `curve`, `cursor` | x = phase in [-0.5, 0.5] rad, y = relative brightness. Cursor dot moves with the planet. When `cursor.inWindow` is false show "planet far from transit". |
| Model label | `modelLabel` | Always visible beside the graph. |
| Readout | `relativeFlux`, `planetInFront` | e.g. "Brightness 99.00 %" and "Planet in front / behind". |
| Tilt control | `tiltUnlocked`, `pendingPrediction` | Locked until a prediction is chosen (`beginTiltChange`). Drag calls `previewTilt`; release calls `commitTilt`. |
| Prediction prompt | `DipChange.entries` + `learnerLabel` | "Before you tilt: what will happen to the dip?" |
| Result card | `lastTiltResult` | Show prediction vs. outcome + `explanation`. |
| Radius control | `setRadiusRatio` | No prediction needed. Range 0.01 to 0.5. |
| Pause / Play, Reset | `isPlaying`, `pause()`, `play()`, `reset()` | |
| Scrub | `scrubTo(phase)` | Dragging along the graph's x axis or a slider. Scrubbing pauses. |
| Challenge | `challenge.start()`, `challengeActive`, `challengeSolved`, `challenge.hint(params)` | "Make the dip disappear." |

Layout hints from the official setup document (verify in the emulator, they are only a
starting point): stage coordinates use a floor origin with +Y up, so put eye-level
content around y ≈ 1.3–1.7 m, about 2 m in front of the start position. Panels should use
SpatialUI inside `PicoTheme` (the setup document says no Material/Material3).

## Verified SDK APIs (fill in; leave empty until verified)

| Need | Verified API (class / function) | Where verified (file, sample, or query_graph result) | SDK version |
| --- | --- | --- | --- |
| Create the stage / scene | | | |
| Sphere entity + material | | | |
| Per-frame update callback | | | |
| Thin ring / line for orbit guide | | | |
| Arrow / marker for observer | | | |
| 2D panel (SpatialUI in PicoTheme) | | | |
| Line chart drawing in a panel | | | |
| Slider / button controls | | | |
| Pointer / hand selection | | | |
| Lifecycle: dispose entities & subscriptions | | | |
