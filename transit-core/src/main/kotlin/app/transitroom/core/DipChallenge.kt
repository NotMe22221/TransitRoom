package app.transitroom.core

import java.util.Locale

/**
 * Challenge: "Make the dip disappear."
 *
 * Solved when a committed tilt leaves the planet's disc never overlapping the star's disc
 * as seen by the fixed observer. Changing the planet radius alone cannot solve it (any
 * planet whose path crosses the star still blocks some light), which is part of the lesson.
 */
class DipChallenge {
    var isActive: Boolean = false
        private set
    var isSolved: Boolean = false
        private set
    var attempts: Int = 0
        private set
    var solvedAtInclinationDeg: Double? = null
        private set

    val prompt: String = "Challenge: tilt the orbit until the dip in the brightness graph disappears."

    fun start() {
        isActive = true
        isSolved = false
        attempts = 0
        solvedAtInclinationDeg = null
    }

    fun stop() {
        isActive = false
    }

    /** Called by the session after every committed tilt change. */
    internal fun onTiltCommitted(params: SystemParams) {
        if (!isActive || isSolved) return
        attempts += 1
        if (!TransitModel.hasTransit(params)) {
            isSolved = true
            solvedAtInclinationDeg = params.inclinationDeg
        }
    }

    /** Hint text with the exact threshold for the current planet size. */
    fun hint(params: SystemParams): String {
        val critical = TransitModel.criticalInclinationDeg(params.radiusRatio, params.orbitRadius)
        return String.format(
            Locale.ROOT,
            "The dip vanishes once the inclination is below about %.1f degrees for this planet size.",
            critical,
        )
    }
}
