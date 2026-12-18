package app.transitroom.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Inputs a real UI can produce: sliders that overshoot their range, non-finite values,
 * and the radius being changed while a tilt prediction is still open.
 */
class TransitSessionRobustnessTest {

    @Test
    fun `radius change during an open tilt is not blamed on the tilt`() {
        val s = TransitSession()
        s.beginTiltChange(DipChange.SHORTER)
        s.setRadiusRatio(0.2) // learner also drags the radius slider before releasing tilt
        s.previewTilt(88.0)
        val result = s.commitTilt()!!
        // Only the tilt is being judged: depth stays (0.2)^2 before and after.
        assertEquals(setOf(DipChange.SHORTER), result.outcomes)
        assertEquals(0.04, result.before.depth, 1e-12)
        assertEquals(0.04, result.after.depth, 1e-12)
    }

    @Test
    fun `tilt slider values outside the range are clamped instead of crashing`() {
        val s = TransitSession()
        s.beginTiltChange(DipChange.NO_CHANGE)
        s.previewTilt(90.0000001)
        assertEquals(90.0, s.params.inclinationDeg)
        s.previewTilt(-3.0)
        assertEquals(0.0, s.params.inclinationDeg)
    }

    @Test
    fun `radius slider values outside the range are clamped instead of crashing`() {
        val s = TransitSession()
        s.setRadiusRatio(0.0)
        assertEquals(SystemParams.MIN_RADIUS_RATIO, s.params.radiusRatio)
        s.setRadiusRatio(9.0)
        assertEquals(SystemParams.MAX_RADIUS_RATIO, s.params.radiusRatio)
    }

    @Test
    fun `non finite control values are ignored`() {
        val s = TransitSession()
        val before = s.params
        s.setRadiusRatio(Double.NaN)
        s.beginTiltChange(DipChange.NO_CHANGE)
        s.previewTilt(Double.POSITIVE_INFINITY)
        assertEquals(before, s.params)
        s.scrubTo(Double.NaN)
        assertTrue(s.phase.isFinite())
        assertEquals(TransitSession.START_PHASE, s.phase)
    }
}
