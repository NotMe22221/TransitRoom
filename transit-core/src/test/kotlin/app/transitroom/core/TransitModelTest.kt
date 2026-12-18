package app.transitroom.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TransitModelTest {

    private val edgeOn = SystemParams(inclinationDeg = 90.0, radiusRatio = 0.1, orbitRadius = 8.0)

    // ---- the four scenarios required by the brief ----------------------------------

    @Test
    fun `no overlap - planet beside the star leaves full brightness`() {
        val phase = PI / 2 // planet at the side, a = 8 stellar radii from the star on the sky
        assertTrue(TransitModel.isPlanetInFront(edgeOn, phase - 0.2))
        assertEquals(8.0, TransitModel.projectedSeparation(edgeOn, phase), 1e-12)
        assertEquals(0.0, TransitModel.obscuredArea(edgeOn, phase))
        assertEquals(1.0, TransitModel.relativeFlux(edgeOn, phase))
    }

    @Test
    fun `partial overlap - planet on the star's limb gives a dip between 0 and the full depth`() {
        val phase = asin(1.0 / 8.0) // projected separation exactly 1 stellar radius
        assertTrue(TransitModel.isPlanetInFront(edgeOn, phase))
        assertEquals(1.0, TransitModel.projectedSeparation(edgeOn, phase), 1e-12)

        val depth = 1.0 - TransitModel.relativeFlux(edgeOn, phase)
        assertTrue(depth > 0.0 && depth < 0.01, "partial depth should be in (0, 1%): $depth")

        val reference = NumericReference.overlapArea(1.0, 0.1, 1.0) / PI
        assertTrue(abs(depth - reference) / reference < 5e-3, "depth=$depth reference=$reference")
    }

    @Test
    fun `planet behind the star hides nothing even when the discs line up`() {
        val phase = PI // superior conjunction: directly behind the star
        assertFalse(TransitModel.isPlanetInFront(edgeOn, phase))
        assertEquals(0.0, TransitModel.projectedSeparation(edgeOn, phase), 1e-12)
        assertEquals(0.0, TransitModel.obscuredArea(edgeOn, phase))
        assertEquals(1.0, TransitModel.relativeFlux(edgeOn, phase))
    }

    @Test
    fun `centred transit with radius ratio 0_1 gives a 1 percent drop`() {
        val phase = 0.0
        assertTrue(TransitModel.isPlanetInFront(edgeOn, phase))
        assertEquals(0.0, TransitModel.projectedSeparation(edgeOn, phase), 1e-12)
        assertEquals(0.99, TransitModel.relativeFlux(edgeOn, phase), 1e-12)
        assertEquals(0.01, TransitModel.maxDepth(edgeOn), 1e-12)
    }

    // ---- supporting behaviour ------------------------------------------------------

    @Test
    fun `depth stays radius ratio squared for any non grazing path across a uniform star`() {
        // b = a cos i = 0.5 stellar radii: still a full (non-grazing) transit.
        val tilted = edgeOn.copy(inclinationDeg = Math.toDegrees(kotlin.math.acos(0.5 / 8.0)))
        assertEquals(0.5, TransitModel.impactParameter(tilted), 1e-12)
        assertEquals(0.01, TransitModel.maxDepth(tilted), 1e-12)
        assertTrue(TransitModel.transitDurationFraction(tilted) < TransitModel.transitDurationFraction(edgeOn))
    }

    @Test
    fun `dip disappears exactly below the critical inclination`() {
        val critical = TransitModel.criticalInclinationDeg(0.1, 8.0)
        val justAbove = edgeOn.copy(inclinationDeg = critical + 0.05)
        val justBelow = edgeOn.copy(inclinationDeg = critical - 0.05)

        assertTrue(TransitModel.hasTransit(justAbove))
        assertTrue(TransitModel.maxDepth(justAbove) > 0.0)
        assertFalse(TransitModel.hasTransit(justBelow))
        assertEquals(0.0, TransitModel.maxDepth(justBelow))

        val minFluxBelow = (0 until 20_000).minOf { n ->
            TransitModel.relativeFlux(justBelow, -PI + 2 * PI * n / 20_000)
        }
        assertEquals(1.0, minFluxBelow)
    }

    @Test
    fun `analytic transit duration matches sampling the light curve`() {
        for (inc in listOf(90.0, 88.0, 86.0, 83.0)) {
            val p = edgeOn.copy(inclinationDeg = inc)
            val n = 400_000
            val dimmed = (0 until n).count { k -> TransitModel.relativeFlux(p, -PI + 2 * PI * k / n) < 1.0 }
            val sampled = dimmed.toDouble() / n
            assertEquals(TransitModel.transitDurationFraction(p), sampled, 2e-5, "inclination $inc")
        }
    }

    @Test
    fun `light curve minimum equals the analytic max depth`() {
        for (inc in listOf(90.0, 87.0, 83.0)) {
            val p = edgeOn.copy(inclinationDeg = inc)
            val curve = LightCurve.sample(p, 2001)
            val minFlux = curve.minOf { it.flux }
            assertEquals(1.0 - TransitModel.maxDepth(p), minFlux, 1e-6, "inclination $inc")
        }
    }

    @Test
    fun `face on orbit never transits`() {
        val faceOn = edgeOn.copy(inclinationDeg = 0.0)
        assertFalse(TransitModel.hasTransit(faceOn))
        assertEquals(0.0, TransitModel.transitDurationFraction(faceOn))
    }

    @Test
    fun `observer direction is a fixed unit vector`() {
        val d = Observer.DIRECTION
        assertEquals(1.0, d.x * d.x + d.y * d.y + d.z * d.z, 1e-15)
        assertEquals(Vec3(0.0, 0.0, 1.0), d)
    }

    @Test
    fun `phase wrapping stays in minus pi to pi`() {
        assertEquals(0.0, TransitModel.wrapPhase(2 * PI), 1e-12)
        assertEquals(-PI, TransitModel.wrapPhase(PI), 1e-12)
        assertEquals(PI / 2, TransitModel.wrapPhase(PI / 2 - 4 * PI), 1e-12)
    }

    @Test
    fun `invalid parameters are rejected`() {
        assertFailsWith<IllegalArgumentException> { SystemParams(inclinationDeg = 120.0) }
        assertFailsWith<IllegalArgumentException> { SystemParams(radiusRatio = 0.0) }
        assertFailsWith<IllegalArgumentException> { SystemParams(radiusRatio = 0.2, orbitRadius = 1.1) }
    }

    @Test
    fun `model label states the uniform star simplification`() {
        assertTrue(TransitModel.MODEL_LABEL.contains("uniform-brightness star"))
    }
}
