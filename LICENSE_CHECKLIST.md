# Licence checklist

The rules require "relevant licensing, visible at the top of the repository page (in the
About section)", and that any third-party SDK, API, data or open-source code is used in line
with its licence.

## 1. Project licence

- [x] Licence chosen: **MIT** (2026-12-17), in `LICENSE` at the repository root.
- [x] Copyright holder: Karthik Uppala, 2026. Add team members here and in `LICENSE` if
      others contribute code.
- [x] GitHub detects the licence: the API reports "MIT License" for
      https://github.com/NotMe22221/TransitRoom (2026-12-17).
- [ ] Note: the rules give the sponsor a licence to *build, run and demonstrate* the project
      for judging and Program events, and to use the video, description, screenshots,
      name and logo for promotion, whatever licence you choose.

## 2. Third-party components (fill in as they are added)

| Component | Version | Licence / terms | Where it is used | OK to redistribute in APK? | Checked |
| --- | --- | --- | --- | --- | --- |
| Kotlin stdlib | 2.2.21 | Apache-2.0 | `transit-core` | Yes | [ ] |
| kotlin-test + JUnit 4.13.2 | test only | Apache-2.0 / EPL-1.0 | tests only, not shipped | n/a | [ ] |
| Gradle wrapper | 8.14.3 | Apache-2.0 | build | n/a | [x] `gradle-wrapper.jar` SHA-256 matches Gradle's published checksum (checked 2026-12-17) |
| PICO Spatial SDK | _tbd_ | PICO developer terms | `app` | read the SDK licence | [ ] |
| PICO project template | _tbd_ | _tbd_ | `app` scaffold | _tbd_ | [ ] |
| Any 3D models / textures | _none yet_ | | | | [ ] |
| Any fonts | _none yet_ | | | | [ ] |
| Any sound / music | _none yet_ | | video and app | no copyrighted music | [ ] |

## 3. Content rules to keep in mind

- [ ] No third-party trademarks or branding in the app or video (rules, content standards).
- [ ] No identifiable people other than the entrants in the video.
- [ ] No commercial advertising.
- [ ] Don't upload the official setup document from `.local/` to the public repo; link to it.
- [ ] Prompt logs in `AI_USE_LOG.md`: remove anything private before publishing.
