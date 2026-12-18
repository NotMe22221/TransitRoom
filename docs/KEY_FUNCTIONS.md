# The three most important functions, in plain English

Transit Room's science lives in `transit-core`, a small Kotlin library that knows nothing
about headsets or 3D drawing. The scene just asks it "where is the planet and how bright is
the star right now?" and draws the answer. These three functions do most of the work.

Throughout, lengths are measured in **star radii**: the star's radius is 1, and a planet
with "radius ratio 0.1" is one tenth as wide as the star.

---

## 1. `DiscOverlap.area(r1, r2, d)`: how much of one circle covers another

File: `transit-core/src/main/kotlin/app/transitroom/core/DiscOverlap.kt`

From far away, a star and a planet look like two flat circles. This function answers:
**if one circle has radius `r1`, the other has radius `r2`, and their centres are `d`
apart, how much area do they share?**

It handles three situations:

1. **Too far apart** (`d` at least `r1 + r2`): they don't touch, so the shared area is 0.
2. **One fully inside the other** (`d` no more than the difference of the radii): the
   shared area is simply the whole smaller circle, π × (small radius)².
3. **Partly overlapping**: the shared region is a lens shape. Its area is two circular
   "slices" added together, minus a triangle-shaped part counted twice. The function uses
   the standard textbook formula for that.

It also refuses negative or nonsense inputs, and rounds tiny rounding errors to zero so the
answer is never slightly negative.

**Why it matters:** the amount of starlight blocked is exactly this shared area.

---

## 2. `TransitModel.relativeFlux(params, phase)`: how bright the star looks right now

File: `transit-core/src/main/kotlin/app/transitroom/core/TransitModel.kt`

Given the orbit settings (`params`: tilt, planet size, orbit size) and where the planet is
in its orbit (`phase`, an angle), it returns the star's brightness as a fraction:
`1.0` means full brightness, `0.99` means 1 % dimmer.

Step by step:

1. Work out where the planet is in 3D (`planetPosition`). The orbit is a circle, tilted by
   the learner's tilt angle.
2. Check whether the planet is **in front of** the star as seen by the fixed observer
   (`isPlanetInFront`). The observer always looks along one fixed direction, no matter
   where the person wearing the headset stands.
3. If the planet is **behind** the star, nothing is hidden: the brightness is exactly 1.0.
4. If it is in front, measure how far apart the two circles look on the sky and call
   `DiscOverlap.area` to get the hidden area.
5. Brightness = 1 − (hidden area ÷ the star's area, π).

This assumes a **simplified uniform star**: every part of the star's disc is equally bright.
Real stars are dimmer near their edges; the app says so on screen.

**Why it matters:** this single number drives both the brightness graph and the readout.

---

## 3. `TransitSession.commitTilt()`: checking the learner's prediction

File: `transit-core/src/main/kotlin/app/transitroom/core/TransitSession.kt`

Transit Room asks the learner to **predict before they tilt**. Three functions work
together:

1. `beginTiltChange(prediction)`: the learner picks what they think will happen (for
   example "the dip gets shallower"). The app remembers the orbit as it was at that moment.
   Until this happens, the tilt control stays locked.
2. `previewTilt(angle)`: the orbit follows the slider while the learner drags it.
3. `commitTilt()`: when the learner lets go, the app measures the dip **before** and
   **after**: its depth (how much dimmer at the lowest point) and how long it lasts. It then
   lists every true description (deeper, shallower, shorter, longer, disappears, appears or
   no change), picks the most important one as the headline, says whether the prediction
   was among them, and gives a short explanation. It also tells the challenge
   ("make the dip disappear") about the new orbit.

If the learner changes the planet size while a tilt is still open, the app updates its
"before" snapshot too, so the result judges only the effect of the tilt.

**Why it matters:** this is the teaching loop. It turns "move a slider" into "make a claim,
test it, find out why".

---

## Quiz

1. The planet's radius ratio is 0.1 and it is exactly **behind** the centre of the star.
   What brightness does `relativeFlux` return?
2. With a **uniform** star, what brightness does a perfectly centred transit give for a
   planet with radius ratio **0.2**?
3. The orbit radius is 8 star radii and the radius ratio is 0.1. The learner tilts from
   90° (edge-on) to 88°. What does `commitTilt` report, and why?

---

### Answers

1. **1.0 (full brightness).** A planet behind the star hides nothing, so the hidden area is
   only computed when the planet is in front.
2. **0.96, a 4 % drop.** The whole planet sits on the star, so the hidden fraction is
   (0.2)² = 0.04.
3. **"Same depth, but the dip gets shorter" (`SHORTER`).** At 88° the planet's path crosses
   the star 8 × cos 88° ≈ 0.28 star radii from the centre. That is still far enough inside
   that the whole planet fits on the star, so on a uniform star the depth stays (0.1)² = 1 %.
   But the planet now crosses a shorter chord of the star, so the dip lasts less time.
   (This exact case is checked by an automated test.)
