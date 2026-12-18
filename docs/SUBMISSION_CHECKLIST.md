# Pre-submission checklist

Source: official rules at https://pico-space-program.devpost.com/rules ("Last updated:
December 16, 2026"), and the "Get ready to submit" section of
https://pico-space-program.devpost.com/resources, both read on 2026-12-17. Re-read both
before submitting: they have changed since launch.

Status key: **Done** = done and checked in this repository · **Not done** = not started or not
possible yet · **User** = only you can do it · **Not verified** = can't be checked from here.

**Deadline: Feb 1, 2027, 12:00 pm Pacific = 2:00 pm Central.**

## Eligibility and registration

| # | Requirement (rules section) | Status | What proves it |
| --- | --- | --- | --- |
| 1 | 18+, age of majority, legal resident of an eligible country (§3) | User | Your own confirmation; not checkable here |
| 2 | Joined the hackathon on Devpost (§4) | User · Not verified | Devpost "My projects" page |
| 3 | Active PICO developer account (§4) | User · Not done | https://developer.picoxr.com/ account |
| 4 | Joined the official PICO Space Program Discord by submission time (§4) | User · Not done | Discord server membership (https://discord.gg/bCFgjmjKCr) |
| 5 | Optional: registered at app.picospaceprogram.com (needed for finale and program benefits) (§4) | User · Optional | Portal account |
| 6 | University Cup: every team member is a university student/researcher 18+, and each names their university/club/lab at registration; proof may be requested (§6) | User · Not verified | Registration entry; student ID if asked |

## The project

| # | Requirement | Status | What proves it |
| --- | --- | --- | --- |
| 7 | A working spatial app built with the PICO Spatial SDK (Android/Kotlin) for the Native Spatial SDK track (§4, Project Requirements) | **Not done.** Only the SDK-free math core exists; the scene is a stub (`app/README.md`) | Built APK + emulator run, recorded in `VERIFICATION.md` |
| 8 | Runs on the PICO Platform or the official PICO emulator, installs, and runs consistently as shown in the video (§4 Functionality) | **Not done** | Emulator checks in `VERIFICATION.md` |
| 9 | New project created during the submission period (needed for Best/Runner-Up prizes) | Done | Git history starts 2026-12-17 (`git log --reverse`); period opened Nov 18, 2026 |
| 10 | Built with publicly available tools; no unreleased PICO tools (§4 Development tools) | Not verified (toolchain not installed yet) | Versions recorded by the setup session |
| 11 | Third-party SDKs/APIs/data used per their terms (§4) | Partly: Kotlin, JUnit and the Gradle wrapper are listed; the PICO SDK isn't added yet | `LICENSE_CHECKLIST.md` |
| 12 | Content standards: PICO terms/guidelines, no ads, no third-party branding, no identifiable people other than entrants (§4) | Done for current content (no assets, no branding); recheck once the scene and video exist | Review of `app/` assets and video |
| 13 | Original work; open source allowed if licences are followed (§4 IP) | Done for current code (written in this repo; no copied assets) | `git log`; `AI_USE_LOG.md` |

## Repository

| # | Requirement | Status | What proves it |
| --- | --- | --- | --- |
| 14 | GitHub repo URL with source, assets, and build/run instructions (§4 Submission Requirements) | Partly: public repo https://github.com/NotMe22221/TransitRoom (pushed 2026-12-17); the app source and APK build instructions aren't complete until the scene exists | GitHub URL |
| 15 | Licence visible in the repo's About section | Done: GitHub API reports `licenseInfo: MIT License` (2026-12-17) | GitHub repo page |
| 16 | If private: `@picospaceprogram-judge` added as a read-only collaborator | Not needed: the repo is public. Needed only if you make it private | GitHub collaborators page |
| 17 | Repo and access unchanged until winner announcement (~Feb 25, 2027) | User | Don't push after the deadline |
| 18 | Build/run instructions in the repo | Partly: `BUILD_AND_INSTALL.md` exists, but its APK steps have **not been run** | A clean-machine run of those steps |

## APK and testing

| # | Requirement | Status | What proves it |
| --- | --- | --- | --- |
| 19 | Installable APK attached as a GitHub release or linked in the form; unchanged until winners are announced | **Not done** | Release asset + SHA-256 |
| 20 | Testing instructions good enough for judges to install and use it on the PICO emulator; free and unrestricted | Draft in `BUILD_AND_INSTALL.md` §4, **untested** | A run-through on a fresh emulator device |

## Submission form content

| # | Requirement | Status | What proves it |
| --- | --- | --- | --- |
| 21 | Text description: inspiration, how it was built, **which AI tools and models were used and how**, track and categories, future plans | Not done (inputs exist: `README.md`, `AI_USE_LOG.md`) | Devpost form |
| 22 | Demo video under 3 minutes showing the app running on the PICO Platform or official emulator; public on YouTube; no third-party trademarks or copyrighted music | **Not done**; plan only (`VIDEO_PLAN.md`) | YouTube link |
| 23 | If entering Best Use of Agentic Workflow / Frontier Models: AI workflow explained in the video; AI-assisted workflow required (PICO CLI + agent) | Not decided | Video section + `AI_USE_LOG.md` |
| 24 | Prompt logs / chat history available if the sponsor asks | Partly: `AI_USE_LOG.md` session 1 filled in; keep adding | `AI_USE_LOG.md` |
| 25 | English (or translations provided) | Done for current docs | — |
| 26 | At most 5 submissions per entrant; each substantially different | User | Your other Devpost entries |

## Judging (§6): what Stage One checks
Pass/fail: complete, runs as submitted, fits the theme, applies the required PICO tools.
Items 7, 8, 19 and 22 are needed to pass Stage One. **None of them is done yet.**
