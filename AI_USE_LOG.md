# AI use log

The rules say: if AI tools were used, the Devpost description must list the AI tools and
models used, and the sponsor may ask for prompt logs or chat history as evidence. Keep this
file up to date after every AI session. Paste prompts **exactly**; do not paraphrase.
Remove private details (emails, keys, personal info) before publishing.

## Tools and models

| Tool | Exact model name | Model ID | Used for | First used |
| --- | --- | --- | --- | --- |
| Claude Code (Claude desktop app, Code tab) | Claude Opus 5.5 | `claude-opus-5-5` | Project scaffold, transit math, tests, docs | 2026-12-17 |
| _PICO CLI + coding agent (official setup)_ | _fill in_ | _fill in_ | _toolchain setup_ | _fill in_ |
| _add rows_ | | | | |

## Session log

### Session 1: 2026-12-17, Claude Code, Claude Opus 5.5 (`claude-opus-5-5`)

**Context:** one of several parallel agent sessions; this session was told to work only in
`TransitRoom/`, not to publish, deploy, push, create accounts or spend money.

**User prompt (verbatim):**

```text
Use the brief at https://pico-space-program.devpost.com/
and the rules at https://pico-space-program.devpost.com/rules

Create Transit Room, a new Kotlin app for the PICO Native Spatial
SDK track and University Cup. Use Android Studio, PICO CLI and
the official emulator. Inspect the installed SDK and official sample
first. Verify APIs before calling them. Start by building an installable
scene with one star and an orbiting planet. Avoid a flat web mockup.

Let the learner tilt the orbit and adjust planet radius. Use a fixed,
clearly marked observer direction independent of the user's view.
Show a floating brightness graph synchronized with the motion.
Compute the obscured area of two projected discs only when the
planet is in front. Label the model as a simplified uniform star.
Ask the learner to predict what happens before changing the tilt.
Add pause, scrub, reset and a challenge to make the dip disappear.

Test no overlap, partial overlap, a planet behind the star and a
centered transit with radius ratio 0.1 giving a 1% drop. Keep the
math independent of the rendering layer. Run available checks now.
Report exactly which emulator and APK checks remain.

Prepare a GitHub README, license checklist, APK build and install
steps, a 100-second emulator video plan and an AI-use log with
space for the exact model and prompts. Never invent testing results.
```

**Additional instructions given to the agent by the coordinating session (summary):**
read the rules and resources page first and confirm nothing forbids building now; check
what is installed; if PICO tooling is missing, don't guess APIs: build the pure-Kotlin
math module and tests, write a setup checklist, and stub the scene layer.

**What the agent did:**
- Read the rules and resources pages (via the in-app browser; plain fetch got HTTP 403) and
  the official setup document `https://picospaceprogram.com/setup/native-kotlin.md`.
- Inventoried the machine's tooling (see `VERIFICATION.md`).
- Wrote `transit-core` (disc overlap, orbit geometry, light curve, lesson state machine)
  and 33 unit tests; generated the Gradle wrapper; ran the tests (all passed). There are 37
  tests after the follow-up review below.
- Wrote the scene stub plan (`app/README.md`) without calling any PICO API.
- Wrote README, setup/licence checklists, build/install steps, video plan, this log.

**Follow-up prompts in the same session (verbatim user messages):**

```text
Yes, set up PICO
```
→ The agent started a separate session to run the official PICO Kotlin setup (results to
be recorded in `VERIFICATION.md` once that session reports).

```text
init a git repo for TransitRoom
```
```text
yes pls
```
→ `git init`, then the first commit (now `b58dc4f`, see the email change below).

```text
add an MIT license
```
```text
yes pls
```
→ `LICENSE` (MIT) added and committed (now `17c8f3f`).

**Request relayed from the coordinating session (summary, not verbatim):** make sure no
sample or fictional data ships and no invented results appear in the docs; run a
pre-submission review (rules checklist, run tests, fix reproducible issues, check for
secrets/copied assets/unsupported claims); write `docs/KEY_FUNCTIONS.md` with a quiz;
commit locally.
→ The agent added 4 robustness tests that failed and then fixed the code to pass (slider
clamping, ignoring NaN values, radius change during an open tilt). It also wrote
`docs/SUBMISSION_CHECKLIST.md` and `docs/KEY_FUNCTIONS.md`, reworded the README, video plan
and build steps so nothing unrun reads as done, and checked the Gradle wrapper jar's checksum.
Committed as `23e9960`.

**Request relayed from the coordinating session (summary):** change the commit email to the
user's GitHub noreply address. → Set the repo-local `user.email` to the noreply address and
rewrote the author/committer email on all three local commits with `git filter-branch`,
keeping the original dates. Nothing had been pushed. New hashes: `b58dc4f`, `17c8f3f`,
`23e9960`.

**Human review:** _fill in what you checked or changed yourself_

---

### Session 2: _date_, _tool_, _exact model name_ (`_model id_`)

**Prompt (verbatim):**

```text

```

**What the agent did:**

**Human review:**

---

### Session 3: _date_, _tool_, _exact model name_ (`_model id_`)

**Prompt (verbatim):**

```text

```

**What the agent did:**

**Human review:**
