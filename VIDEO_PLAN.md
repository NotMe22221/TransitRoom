# 100-second demo video plan

> **PLAN ONLY. Nothing has been recorded, and the app doesn't run yet.** The shots describe
> what to capture once the scene exists. Numbers in the script (99.00 %, a 1 % drop) are what
> the unit-tested math predicts, not observed app output. Check every number on screen before
> using it. The prediction beat (50–66 s) is a script: narrate whatever is actually chosen
> and shown.

Rules: under 3 minutes, must show the project **running on the PICO Platform or the official
PICO emulator**, public on YouTube, no third-party trademarks or copyrighted music. Judges
ask for real captured footage, not AI-generated stand-ins.

Capture: screen-record the PICO Emulator window at its native resolution, with voice-over
recorded separately. Show the emulator's own window frame in at least one shot so it is
clear this is the emulator. Every shot below must be real footage of the built APK.
Nothing has been recorded yet.

| Time | Shot (emulator capture) | Voice-over (draft) |
| --- | --- | --- |
| 0–8 s | Title card over a live shot of the star and orbiting planet in the room. | "How do we find planets we can't see? We watch their stars get dimmer." |
| 8–20 s | Move the viewpoint around the system; the **observer arrow** stays fixed and the graph does not change. | "This arrow is a fixed, distant observer. The graph shows what they measure, wherever I stand." |
| 20–34 s | Planet crosses in front; cursor slides down the graph's dip in sync. Zoom on the readout reaching 99.00 %. | "When the planet passes in front, it hides part of the star. Radius ratio 0.1: a 1 % drop." |
| 34–42 s | Pause, scrub back and forth through the transit, play. | "Pause and scrub to see exactly where the dip comes from." |
| 42–50 s | Planet goes behind the star; graph stays flat; label "Planet behind". | "Behind the star it hides nothing." |
| 50–66 s | Tap tilt: prediction prompt appears; choose "The dip gets shallower"; tilt slightly; result card: "Same depth, but shorter". | "Before tilting, Transit Room asks me to predict. [Say what the result card actually shows; for this tilt the math predicts: same depth, shorter dip.]" |
| 66–74 s | Increase planet radius: dip gets deeper. | "A bigger planet blocks more light." |
| 74–88 s | Start challenge; tilt past the critical angle; dip vanishes; "Challenge solved". | "Challenge: make the dip disappear. Tilt far enough and the planet misses the star entirely." |
| 88–95 s | Model label close-up. | "It's a simplified model: a uniform star, labelled clearly." |
| 95–100 s | End card: Transit Room, Native Spatial SDK track, PICO emulator. | "Transit Room. Built with the PICO Spatial SDK." |

If entering **Best Use of Agentic Workflow / Frontier Models**, the rules require the video to
explain how the AI agent was used: add about 15–20 s (e.g. screen capture of the agent
session, model name shown) and keep the total under 3 minutes.

Checklist before upload:
- [ ] Every claim in the voice-over matches what is on screen.
- [ ] Numbers shown (99.00 %, critical angle) come from the running app.
- [ ] No copyrighted music; no third-party logos.
- [ ] Uploaded as **Public** on YouTube; link pasted into the Devpost form.
