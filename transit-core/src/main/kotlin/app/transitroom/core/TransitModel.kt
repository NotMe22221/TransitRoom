package app.transitroom.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Plain 3D vector in the star-system frame. Units: stellar radii. */
data class Vec3(val x: Double, val y: Double, val z: Double)

/**
 * The fixed observer.
 *
 * The brightness the learner sees in the graph is what a distant observer along
 * [DIRECTION] would measure. This direction is part of the star-system frame and is
 * never derived from the headset or the user's view: walking around the scene must not
 * change the light curve. The scene layer should draw a clearly labelled marker
 * (for example an arrow and "Observer") along this axis.
 */
object Observer {
    /** Unit vector from the star toward the distant observer (+Z of the system frame). */
    val DIRECTION: Vec3 = Vec3(0.0, 0.0, 1.0)
}

/**
 * Learner-adjustable system parameters. Lengths are in units of the star's radius (R* = 1).
 *
 * @property inclinationDeg orbit inclination seen by the fixed observer, in degrees.
 *   90 = edge-on (planet passes in front of the star's centre line), 0 = face-on.
 * @property radiusRatio planet radius divided by star radius (Rp / R*).
 * @property orbitRadius circular orbit radius divided by star radius (a / R*).
 */
data class SystemParams(
    val inclinationDeg: Double = 90.0,
    val radiusRatio: Double = 0.1,
    val orbitRadius: Double = 8.0,
) {
    init {
        require(inclinationDeg.isFinite() && inclinationDeg in MIN_INCLINATION_DEG..MAX_INCLINATION_DEG) {
            "inclinationDeg must be in [$MIN_INCLINATION_DEG, $MAX_INCLINATION_DEG], was $inclinationDeg"
        }
        require(radiusRatio.isFinite() && radiusRatio in MIN_RADIUS_RATIO..MAX_RADIUS_RATIO) {
            "radiusRatio must be in [$MIN_RADIUS_RATIO, $MAX_RADIUS_RATIO], was $radiusRatio"
        }
        require(orbitRadius.isFinite() && orbitRadius > 1.0 + radiusRatio) {
            "orbitRadius must exceed 1 + radiusRatio so the planet never touches the star, was $orbitRadius"
        }
    }

    companion object {
        const val MIN_INCLINATION_DEG = 0.0
        const val MAX_INCLINATION_DEG = 90.0
        const val MIN_RADIUS_RATIO = 0.01
        const val MAX_RADIUS_RATIO = 0.5
    }
}

/**
 * Transit geometry and brightness for a simplified star-planet system.
 *
 * Phase convention: orbital phase in radians, wrapped to [-PI, PI). Phase 0 is
 * conjunction, where the planet is closest to the observer (mid-transit when the orbit
 * is edge-on). The planet moves toward +X as phase increases.
 */
object TransitModel {

    /** Text the scene must show next to the graph. Keep it visible: it states the model's limits. */
    const val MODEL_LABEL: String =
        "Simplified model: uniform-brightness star (no limb darkening), dark planet, " +
            "circular orbit, distant fixed observer. Not to scale."

    /** Star radius in model units. Everything else is expressed relative to it. */
    const val STAR_RADIUS: Double = 1.0

    /** Wraps any angle into [-PI, PI). */
    fun wrapPhase(phase: Double): Double {
        require(phase.isFinite()) { "phase must be finite, was $phase" }
        val twoPi = 2.0 * PI
        val shifted = ((phase + PI) % twoPi + twoPi) % twoPi
        return shifted - PI
    }

    /**
     * Planet centre in the system frame (star at the origin, observer along +Z).
     *
     * The orbit starts edge-on in the X-Z plane and is tilted about the X axis, so the
     * sky-plane offset at conjunction is the impact parameter `a cos i` along Y.
     */
    fun planetPosition(params: SystemParams, phase: Double): Vec3 {
        val i = Math.toRadians(params.inclinationDeg)
        val a = params.orbitRadius
        return Vec3(
            x = a * sin(phase),
            y = a * cos(phase) * cos(i),
            z = a * cos(phase) * sin(i),
        )
    }

    /** Distance between star and planet centres projected onto the observer's sky plane (X-Y). */
    fun projectedSeparation(params: SystemParams, phase: Double): Double {
        val p = planetPosition(params, phase)
        return sqrt(p.x * p.x + p.y * p.y)
    }

    /** True only when the planet is between the star and the fixed observer. */
    fun isPlanetInFront(params: SystemParams, phase: Double): Boolean {
        val p = planetPosition(params, phase)
        val towardObserver = p.x * Observer.DIRECTION.x + p.y * Observer.DIRECTION.y + p.z * Observer.DIRECTION.z
        return towardObserver > 0.0
    }

    /**
     * Area of the star's disc hidden by the planet, in stellar radii squared.
     * Computed only when the planet is in front; a planet behind the star hides nothing.
     */
    fun obscuredArea(params: SystemParams, phase: Double): Double {
        if (!isPlanetInFront(params, phase)) return 0.0
        return DiscOverlap.area(STAR_RADIUS, params.radiusRatio, projectedSeparation(params, phase))
    }

    /** Observed brightness relative to the unobscured star (1.0 = full brightness). */
    fun relativeFlux(params: SystemParams, phase: Double): Double =
        1.0 - obscuredArea(params, phase) / (PI * STAR_RADIUS * STAR_RADIUS)

    /** Sky-plane separation at conjunction, `b = a cos i`, in stellar radii. */
    fun impactParameter(params: SystemParams): Double =
        params.orbitRadius * abs(cos(Math.toRadians(params.inclinationDeg)))

    /** True when the planet's disc overlaps the star's disc at some point of the orbit. */
    fun hasTransit(params: SystemParams): Boolean =
        impactParameter(params) < STAR_RADIUS + params.radiusRatio

    /** Largest fractional drop in brightness over one orbit (0 when there is no transit). */
    fun maxDepth(params: SystemParams): Double {
        if (!hasTransit(params)) return 0.0
        val hidden = DiscOverlap.area(STAR_RADIUS, params.radiusRatio, impactParameter(params))
        return hidden / (PI * STAR_RADIUS * STAR_RADIUS)
    }

    /**
     * Half-width, in radians of phase, of the interval around conjunction during which the
     * discs overlap (first to last contact). 0 when there is no transit.
     */
    fun transitHalfWidth(params: SystemParams): Double {
        if (!hasTransit(params)) return 0.0
        val i = Math.toRadians(params.inclinationDeg)
        val reach = (STAR_RADIUS + params.radiusRatio) / params.orbitRadius
        val cosI = cos(i)
        val numerator = reach * reach - cosI * cosI
        if (numerator <= 0.0) return 0.0
        val s = (sqrt(numerator) / sin(i)).coerceAtMost(1.0)
        return asin(s)
    }

    /** Fraction of one orbital period during which the brightness is reduced. */
    fun transitDurationFraction(params: SystemParams): Double = transitHalfWidth(params) / PI

    /**
     * Inclination (degrees) below which the dip disappears for this planet size and orbit:
     * the planet then always passes above or below the star's disc as seen by the observer.
     */
    fun criticalInclinationDeg(radiusRatio: Double, orbitRadius: Double): Double {
        require(orbitRadius > STAR_RADIUS + radiusRatio) { "orbitRadius must exceed 1 + radiusRatio" }
        return Math.toDegrees(acos((STAR_RADIUS + radiusRatio) / orbitRadius))
    }
}
