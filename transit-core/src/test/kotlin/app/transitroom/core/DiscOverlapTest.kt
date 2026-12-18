package app.transitroom.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DiscOverlapTest {

    @Test
    fun `no overlap when discs are far apart`() {
        assertEquals(0.0, DiscOverlap.area(1.0, 0.1, 5.0))
    }

    @Test
    fun `externally tangent discs share no area`() {
        assertEquals(0.0, DiscOverlap.area(1.0, 0.1, 1.1))
    }

    @Test
    fun `small disc fully inside large disc covers its own area`() {
        assertEquals(PI * 0.01, DiscOverlap.area(1.0, 0.1, 0.0), 1e-15)
        assertEquals(PI * 0.01, DiscOverlap.area(1.0, 0.1, 0.9), 1e-15) // internally tangent
    }

    @Test
    fun `large disc covering small disc returns the small disc area`() {
        assertEquals(PI, DiscOverlap.area(1.0, 2.0, 0.5), 1e-15)
    }

    @Test
    fun `equal unit discs one radius apart match the closed form lens`() {
        // Lens of two unit circles at distance 1: 2*pi/3 - sqrt(3)/2.
        val expected = 2.0 * PI / 3.0 - sqrt(3.0) / 2.0
        assertEquals(expected, DiscOverlap.area(1.0, 1.0, 1.0), 1e-12)
    }

    @Test
    fun `small disc centred on the large disc edge covers a bit under half its area`() {
        val area = DiscOverlap.area(1.0, 0.1, 1.0)
        val half = PI * 0.01 / 2.0
        assertTrue(area < half, "edge curvature should make it less than half: $area vs $half")
        assertTrue(area > 0.9 * half, "should still be close to half: $area vs $half")
    }

    @Test
    fun `partial overlap agrees with brute force grid integration`() {
        for (d in listOf(0.92, 0.97, 1.0, 1.04, 1.08)) {
            val analytic = DiscOverlap.area(1.0, 0.1, d)
            val numeric = NumericReference.overlapArea(1.0, 0.1, d)
            val rel = abs(analytic - numeric) / analytic
            assertTrue(rel < 5e-3, "d=$d analytic=$analytic numeric=$numeric rel=$rel")
        }
    }

    @Test
    fun `argument order of radii does not matter`() {
        assertEquals(DiscOverlap.area(1.0, 0.3, 0.9), DiscOverlap.area(0.3, 1.0, 0.9), 1e-15)
    }

    @Test
    fun `area changes continuously at the contact points`() {
        val eps = 1e-9
        assertTrue(DiscOverlap.area(1.0, 0.1, 1.1 - eps) < 1e-9)
        assertEquals(PI * 0.01, DiscOverlap.area(1.0, 0.1, 0.9 + eps), 1e-9)
    }

    @Test
    fun `invalid inputs are rejected`() {
        assertFailsWith<IllegalArgumentException> { DiscOverlap.area(-1.0, 0.1, 0.0) }
        assertFailsWith<IllegalArgumentException> { DiscOverlap.area(1.0, 0.1, -0.5) }
        assertFailsWith<IllegalArgumentException> { DiscOverlap.area(1.0, Double.NaN, 0.5) }
    }
}
