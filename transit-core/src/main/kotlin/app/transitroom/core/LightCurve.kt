package app.transitroom.core

import kotlin.math.PI

/** One sample of the brightness graph. */
data class CurvePoint(val phase: Double, val flux: Double)

/** Where the "now" marker sits on the graph, kept in step with the planet's motion. */
data class GraphCursor(
    val phase: Double,
    val flux: Double,
    /** False when the current phase is outside the plotted window (planet far from transit). */
    val inWindow: Boolean,
)

/**
 * Brightness-versus-phase samples for the floating graph. The graph and the 3D planet
 * read the same phase, so they cannot drift apart.
 */
object LightCurve {

    /**
     * Fixed half-width of the plotted phase window, in radians, centred on conjunction.
     * Kept constant while the learner changes tilt or radius so before/after curves are
     * directly comparable (a moving window would hide the "shorter dip" effect).
     */
    const val DEFAULT_HALF_WINDOW: Double = 0.5

    fun sample(
        params: SystemParams,
        count: Int,
        fromPhase: Double = -DEFAULT_HALF_WINDOW,
        toPhase: Double = DEFAULT_HALF_WINDOW,
    ): List<CurvePoint> {
        require(count >= 2) { "count must be >= 2, was $count" }
        require(fromPhase < toPhase) { "fromPhase must be < toPhase" }
        require(toPhase - fromPhase <= 2.0 * PI + 1e-12) { "window cannot exceed one orbit" }
        val step = (toPhase - fromPhase) / (count - 1)
        return List(count) { n ->
            val phase = fromPhase + n * step
            CurvePoint(phase, TransitModel.relativeFlux(params, TransitModel.wrapPhase(phase)))
        }
    }

    fun cursor(params: SystemParams, phase: Double, halfWindow: Double = DEFAULT_HALF_WINDOW): GraphCursor {
        val wrapped = TransitModel.wrapPhase(phase)
        return GraphCursor(
            phase = wrapped,
            flux = TransitModel.relativeFlux(params, wrapped),
            inWindow = wrapped >= -halfWindow && wrapped <= halfWindow,
        )
    }
}
