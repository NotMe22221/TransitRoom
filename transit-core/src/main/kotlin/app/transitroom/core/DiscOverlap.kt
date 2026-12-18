package app.transitroom.core

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Area shared by two flat discs (circles) in the same plane.
 *
 * Pure geometry: knows nothing about stars, planets or rendering.
 */
object DiscOverlap {

    /**
     * Intersection area of a disc of radius [r1] and a disc of radius [r2] whose centres are
     * [d] apart. All three values must be finite and non-negative; units are arbitrary but
     * must match (the result is in those units squared).
     *
     * Cases:
     * - no overlap (`d >= r1 + r2`): 0
     * - one disc entirely inside the other (`d <= |r1 - r2|`): area of the smaller disc
     * - partial overlap: the standard lens formula (two circular segments).
     */
    fun area(r1: Double, r2: Double, d: Double): Double {
        require(r1.isFinite() && r1 >= 0.0) { "r1 must be finite and >= 0, was $r1" }
        require(r2.isFinite() && r2 >= 0.0) { "r2 must be finite and >= 0, was $r2" }
        require(d.isFinite() && d >= 0.0) { "d must be finite and >= 0, was $d" }

        if (r1 == 0.0 || r2 == 0.0) return 0.0
        if (d >= r1 + r2) return 0.0

        val rSmall = min(r1, r2)
        val rLarge = max(r1, r2)
        if (d <= rLarge - rSmall) return PI * rSmall * rSmall

        // Half-angles subtended at each centre by the chord joining the two intersection points.
        val alpha1 = acos(((d * d + r1 * r1 - r2 * r2) / (2.0 * d * r1)).coerceIn(-1.0, 1.0))
        val alpha2 = acos(((d * d + r2 * r2 - r1 * r1) / (2.0 * d * r2)).coerceIn(-1.0, 1.0))
        val kite = (-d + r1 + r2) * (d + r1 - r2) * (d - r1 + r2) * (d + r1 + r2)
        val area = r1 * r1 * alpha1 + r2 * r2 * alpha2 - 0.5 * sqrt(max(0.0, kite))
        // Guard against tiny negative values from rounding near tangency.
        return area.coerceIn(0.0, PI * rSmall * rSmall)
    }
}
