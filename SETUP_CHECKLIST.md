# Setup checklist (things only you can do)

Read from the official pages on 2026-12-17:
- Rules: https://pico-space-program.devpost.com/rules (last updated Dec 16, 2026)
- Resources: https://pico-space-program.devpost.com/resources
- Official Kotlin setup document: https://picospaceprogram.com/setup/native-kotlin.md
  (revision 2026-10-08; retrieved 2026-12-17T19:24-06:00; SHA-256
  `E41CDD7A8886D58407E0201A0909C985D557EAD430C69F5579869DE279FBE518`; a local copy is in
  `.local/setup-source/`, git-ignored)

The rules allow work now: the Registration & Submission Period runs **Nov 18, 2026 6:00 am PT
→ Feb 1, 2027 12:00 pm PT** (= 2:00 pm Central). The Best/Runner-Up Native Spatial SDK
prizes require a project **newly created during the submission period**, which this is
(started Dec 17, 2026).

## A. Accounts and registration (you, in your browser)

- [ ] Confirm eligibility: 18+, legal resident of an eligible country (US included).
- [ ] Join the hackathon on Devpost (“Join hackathon” on the hackathon page).
- [ ] Create a **PICO developer account**: https://developer.picoxr.com/ (required).
- [ ] Join the **official PICO Space Program Discord** by the time you submit:
      https://discord.gg/bCFgjmjKCr (required by the rules).
- [ ] Optional but useful: register at https://app.picospaceprogram.com (needed for program
      benefits and finale eligibility; register by Feb 1, 2027). Use the same GitHub account
      on Devpost and the portal.
- [ ] University Cup: be ready to name your university/club/lab at registration and to show
      proof of student or researcher status if asked. Every team member must qualify.

## B. Install the PICO toolchain (official route)

The resources page tells you to paste a setup prompt into your coding agent. The prompt
fetches and follows https://picospaceprogram.com/setup/native-kotlin.md, which installs the
PICO CLI, PICO Emulator, Spatial Editor and Android Studio. It will ask you:

- [ ] **Where to install** (it suggests a `SpaceProgram` folder; C: has ~599 GB free).
- [ ] To **accept the Google and PICO licence terms** explicitly. Read them yourself.
- [ ] Possibly to restart Android Studio or the coding-agent app after plugin/MCP setup.

Run it in a **separate** agent session dedicated to setup (it is long and installs
software system-wide). What it should leave behind, and what to check afterwards:

- [ ] Android Studio version compatible with the current PICO Spatial plugin
      (historical: Narwhal 4, 2025.1.4.8: not a pin).
- [ ] PICO Spatial IDE plugin installed in Android Studio.
- [ ] `@picoxr/pico-cli` (npm, newest stable) installed; `pico-env-doctor` healthy.
      Node v24.18.1 / npm 11.16.0 are already installed on this machine.
- [ ] Latest stable **PICO Emulator** and a dedicated virtual device.
- [ ] Android SDK Platform + Sources 35 (or whatever the current template requires).
      Today only Platform 36 and Build-Tools 35.0.0 are present.
- [ ] `pico-dev-knowledge` and `pico-spatial-editor` MCP servers registered; an in-chat
      `query_graph` call works.
- [ ] The official solar-system smoke test runs in the emulator.

Hardware notes from this machine: Intel Core Ultra 7 255U, Intel integrated graphics,
31.5 GB RAM, a hypervisor is present (Hyper-V). The official document says Windows was
untested by the authors; check PICO's stated CPU/GPU/virtualization requirements before
the large downloads.

## C. After setup: bring Transit Room onto the SDK

- [ ] Generate the scene module from the official template (see `app/README.md`).
- [ ] Verify each SDK API used and record it in the table in `app/README.md`.
- [ ] Build the APK and run it in the emulator (see `BUILD_AND_INSTALL.md`).
- [ ] Fill in the remaining rows of `VERIFICATION.md` with real results only.

## D. Before submitting (deadline Feb 1, 2027, 2:00 pm Central)

- [ ] Create a GitHub repository and push (public, or private with
      `@picospaceprogram-judge` added as read-only collaborator).
- [ ] Pick a licence and make it show in the About section (`LICENSE_CHECKLIST.md`).
- [ ] Attach the APK as a GitHub release (or a download link in the form). It must stay
      unchanged until winners are announced (~Feb 25, 2027).
- [ ] Record the demo video in the official PICO emulator (`VIDEO_PLAN.md`), under 3 minutes,
      public on YouTube, no copyrighted music.
- [ ] Write the Devpost description: inspiration, how it was built, **which AI tools and
      models were used and how** (from `AI_USE_LOG.md`), track (Native Spatial SDK),
      categories (University Cup; optionally Best Use of Agentic Workflow / Frontier Models,
      which also require explaining the AI workflow **in the video**), future plans.
- [ ] Testing instructions: how to install the APK on the PICO emulator.
- [ ] Keep prompt logs: the sponsor may request them as evidence.
