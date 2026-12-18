package app.transitroom.core

import kotlin.math.abs

/**
 * What can happen to the dip when the orbit is tilted. Used both for the learner's
 * prediction and for the measured outcome.
 */
enum class DipChange(val learnerLabel: String) {
    DEEPER("The dip gets deeper"),
    SHALLOWER("The dip gets shallower"),
    SHORTER("Same depth, but the dip gets shorter"),
    LONGER("Same depth, but the dip gets longer"),
    DISAPPEARS("The dip disappears"),
    APPEARS("A dip appears"),
    NO_CHANGE("Nothing changes"),
}

/** Summary of the light curve's dip for one set of parameters. */
data class DipMetrics(val depth: Double, val durationFraction: Double, val hasTransit: Boolean) {
    companion object {
        fun of(params: SystemParams) = DipMetrics(
            depth = TransitModel.maxDepth(params),
            durationFraction = TransitModel.transitDurationFraction(params),
            hasTransit = TransitModel.hasTransit(params),
        )
    }
}

/** Result of one committed tilt change, compared against what the learner predicted. */
data class TiltResult(
    val prediction: DipChange,
    val before: DipMetrics,
    val after: DipMetrics,
    /** Every description that is true of this change (e.g. grazing can be both SHALLOWER and SHORTER). */
    val outcomes: Set<DipChange>,
    /** The single most important change, for the headline. */
    val primary: DipChange,
    val explanation: String,
) {
    val predictionWasRight: Boolean get() = prediction in outcomes
}

object DipComparison {
    const val DEPTH_EPSILON = 1e-6
    const val DURATION_EPSILON = 1e-4

    fun outcomes(before: DipMetrics, after: DipMetrics): Set<DipChange> {
        if (!before.hasTransit && !after.hasTransit) return setOf(DipChange.NO_CHANGE)
        if (!before.hasTransit) return setOf(DipChange.APPEARS)
        if (!after.hasTransit) return setOf(DipChange.DISAPPEARS)

        val result = linkedSetOf<DipChange>()
        val dDepth = after.depth - before.depth
        val dDuration = after.durationFraction - before.durationFraction
        if (abs(dDepth) > DEPTH_EPSILON) result += if (dDepth > 0) DipChange.DEEPER else DipChange.SHALLOWER
        if (abs(dDuration) > DURATION_EPSILON) result += if (dDuration > 0) DipChange.LONGER else DipChange.SHORTER
        if (result.isEmpty()) result += DipChange.NO_CHANGE
        return result
    }

    fun primary(outcomes: Set<DipChange>): DipChange = outcomes.first()

    fun explain(primary: DipChange): String = when (primary) {
        DipChange.SHORTER, DipChange.LONGER ->
            "The planet now crosses a different chord of the star, so the dip lasts a different time. " +
                "While the whole planet is on the disc of a uniform star it hides the same area, so the depth stays (Rp/R*)^2."
        DipChange.SHALLOWER ->
            "The planet now only grazes the edge of the star, so it hides less of the disc and the dip is shallower."
        DipChange.DEEPER ->
            "More of the planet now covers the star's disc, so more light is blocked and the dip is deeper."
        DipChange.DISAPPEARS ->
            "Seen from the fixed observer, the planet now passes completely above or below the star, so nothing is hidden."
        DipChange.APPEARS ->
            "The planet's path now crosses the star's disc as seen by the observer, so a dip appears."
        DipChange.NO_CHANGE ->
            "The planet's path across the star, as seen by the observer, did not change enough to alter the dip."
    }
}
