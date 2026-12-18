package app.transitroom.core

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class TransitSessionTest {

    @Test
    fun `tilt is refused until the learner predicts`() {
        val s = TransitSession()
        assertIs<TiltResponse.NeedsPrediction>(s.previewTilt(80.0))
        assertEquals(90.0, s.params.inclinationDeg)
        assertNull(s.commitTilt())
    }

    @Test
    fun `small tilt keeps depth but shortens the dip, and the prediction is scored`() {
        val s = TransitSession()
        s.beginTiltChange(DipChange.SHALLOWER) // a common misconception
        assertTrue(s.tiltUnlocked)
        assertIs<TiltResponse.Previewed>(s.previewTilt(88.0))
        val result = s.commitTilt()!!

        assertEquals(setOf(DipChange.SHORTER), result.outcomes)
        assertEquals(DipChange.SHORTER, result.primary)
        assertFalse(result.predictionWasRight)
        assertFalse(s.tiltUnlocked)
        assertSame(result, s.lastTiltResult)
    }

    @Test
    fun `grazing tilt is both shallower and shorter`() {
        val s = TransitSession()
        // b = 8 cos(83.5 deg) ~ 0.906 > 1 - 0.1, so the planet only partly covers the star.
        s.beginTiltChange(DipChange.SHORTER)
        s.previewTilt(83.5)
        val result = s.commitTilt()!!
        assertEquals(setOf(DipChange.SHALLOWER, DipChange.SHORTER), result.outcomes)
        assertEquals(DipChange.SHALLOWER, result.primary)
        assertTrue(result.predictionWasRight)
    }

    @Test
    fun `challenge is solved by tilting past the critical inclination`() {
        val s = TransitSession()
        s.challenge.start()
        val critical = TransitModel.criticalInclinationDeg(0.1, 8.0)

        s.beginTiltChange(DipChange.DISAPPEARS)
        s.previewTilt(critical + 1.0)
        s.commitTilt()
        assertFalse(s.challenge.isSolved)

        s.beginTiltChange(DipChange.DISAPPEARS)
        s.previewTilt(critical - 1.0)
        val result = s.commitTilt()!!
        assertTrue(result.predictionWasRight)
        assertEquals(DipChange.DISAPPEARS, result.primary)
        assertTrue(s.challenge.isSolved)
        assertEquals(2, s.challenge.attempts)
        assertEquals(critical - 1.0, s.challenge.solvedAtInclinationDeg!!, 1e-12)
    }

    @Test
    fun `changing radius alone cannot make the dip disappear`() {
        val s = TransitSession()
        s.challenge.start()
        s.setRadiusRatio(SystemParams.MIN_RADIUS_RATIO)
        assertTrue(TransitModel.hasTransit(s.params))
        assertFalse(s.challenge.isSolved)
    }

    @Test
    fun `pause stops time and play resumes it`() {
        val s = TransitSession(periodSeconds = 20.0)
        val start = s.phase
        s.tick(5.0)
        assertEquals(TransitModel.wrapPhase(start + PI / 2), s.phase, 1e-12)
        s.pause()
        s.tick(5.0)
        assertEquals(TransitModel.wrapPhase(start + PI / 2), s.phase, 1e-12)
        s.play()
        s.tick(5.0)
        assertEquals(TransitModel.wrapPhase(start + PI), s.phase, 1e-12)
    }

    @Test
    fun `scrub pauses and moves the planet and the graph cursor together`() {
        val s = TransitSession()
        s.scrubTo(0.0)
        assertFalse(s.isPlaying)
        val snap = s.snapshot()
        assertEquals(0.0, snap.phase)
        assertEquals(0.0, snap.cursor.phase)
        assertTrue(snap.cursor.inWindow)
        assertEquals(snap.relativeFlux, snap.cursor.flux)
        assertEquals(0.99, snap.relativeFlux, 1e-12)
        assertTrue(snap.planetInFront)
        assertEquals(0.0, snap.planetPosition.x, 1e-12)
    }

    @Test
    fun `reset restores the starting state`() {
        val s = TransitSession()
        s.challenge.start()
        s.setRadiusRatio(0.3)
        s.beginTiltChange(DipChange.SHORTER)
        s.previewTilt(70.0)
        s.scrubTo(1.0)

        s.reset()
        assertEquals(SystemParams(), s.params)
        assertEquals(TransitSession.START_PHASE, s.phase)
        assertTrue(s.isPlaying)
        assertFalse(s.tiltUnlocked)
        assertNull(s.lastTiltResult)
        assertFalse(s.challenge.isActive)
    }

    @Test
    fun `graph curve is cached until parameters change`() {
        val s = TransitSession()
        val first = s.snapshot().curve
        assertSame(first, s.snapshot().curve)
        s.setRadiusRatio(0.2)
        val second = s.snapshot().curve
        assertNotSame(first, second)
        assertEquals(0.96, second.minOf { it.flux }, 1e-6)
    }

    @Test
    fun `snapshot carries the fixed observer and the model label`() {
        val snap = TransitSession().snapshot()
        assertEquals(Observer.DIRECTION, snap.observerDirection)
        assertEquals(TransitModel.MODEL_LABEL, snap.modelLabel)
    }
}
