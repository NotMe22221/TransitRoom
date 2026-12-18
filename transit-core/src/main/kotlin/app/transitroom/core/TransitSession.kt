package app.transitroom.core

import kotlin.math.PI

/**
 * Everything the scene needs to draw one frame. Produced by [TransitSession.snapshot];
 * the rendering layer only reads it and never computes physics itself.
 */
data class SceneSnapshot(
    val params: SystemParams,
    val phase: Double,
    /** Planet centre in the system frame, stellar radii. The star is at the origin with radius 1. */
    val planetPosition: Vec3,
    val planetRadius: Double,
    val observerDirection: Vec3,
    val planetInFront: Boolean,
    val obscuredArea: Double,
    val relativeFlux: Double,
    val curve: List<CurvePoint>,
    val cursor: GraphCursor,
    val isPlaying: Boolean,
    val tiltUnlocked: Boolean,
    val pendingPrediction: DipChange?,
    val lastTiltResult: TiltResult?,
    val challengeActive: Boolean,
    val challengeSolved: Boolean,
    val modelLabel: String,
)

/** Response to a tilt request from the UI. */
sealed interface TiltResponse {
    /** The learner must choose a prediction first; the UI should show the prediction prompt. */
    data object NeedsPrediction : TiltResponse
    data class Previewed(val params: SystemParams) : TiltResponse
}

/**
 * The lesson's state machine, independent of any rendering or input framework.
 *
 * Flow for tilting: [beginTiltChange] with a prediction unlocks the tilt control;
 * [previewTilt] updates the orbit live while the learner drags; [commitTilt] locks the
 * control again and returns the measured result compared with the prediction.
 * The radius control needs no prediction.
 */
class TransitSession(
    private val initialParams: SystemParams = SystemParams(),
    /** Seconds of real time for one full orbit while playing. */
    val periodSeconds: Double = DEFAULT_PERIOD_SECONDS,
    private val curveSamples: Int = DEFAULT_CURVE_SAMPLES,
) {
    init {
        require(periodSeconds.isFinite() && periodSeconds > 0.0) { "periodSeconds must be > 0" }
        require(curveSamples >= 2) { "curveSamples must be >= 2" }
    }

    var params: SystemParams = initialParams
        private set
    var phase: Double = START_PHASE
        private set
    var isPlaying: Boolean = true
        private set
    var pendingPrediction: DipChange? = null
        private set
    var lastTiltResult: TiltResult? = null
        private set

    val challenge = DipChallenge()

    private var tiltBaseline: SystemParams? = null
    private var cachedCurveFor: SystemParams? = null
    private var cachedCurve: List<CurvePoint> = emptyList()

    val tiltUnlocked: Boolean get() = pendingPrediction != null

    // ---- time controls -------------------------------------------------------------

    /** Advances the orbit by [dtSeconds] of real time when playing. Negative or non-finite dt is ignored. */
    fun tick(dtSeconds: Double) {
        if (!isPlaying || !dtSeconds.isFinite() || dtSeconds <= 0.0) return
        phase = TransitModel.wrapPhase(phase + 2.0 * PI * dtSeconds / periodSeconds)
    }

    fun play() { isPlaying = true }
    fun pause() { isPlaying = false }
    fun togglePlay() { isPlaying = !isPlaying }

    /**
     * Moves the planet to [targetPhase] (radians, any value; wrapped). Scrubbing pauses playback.
     * Non-finite values are ignored.
     */
    fun scrubTo(targetPhase: Double) {
        if (!targetPhase.isFinite()) return
        isPlaying = false
        phase = TransitModel.wrapPhase(targetPhase)
    }

    /** Restores the starting orbit, time, controls and challenge. */
    fun reset() {
        params = initialParams
        phase = START_PHASE
        isPlaying = true
        pendingPrediction = null
        tiltBaseline = null
        lastTiltResult = null
        challenge.stop()
    }

    // ---- parameter controls --------------------------------------------------------

    /**
     * Sets the planet radius ratio, clamped to the allowed range (UI sliders can overshoot).
     * Non-finite values are ignored. If a tilt change is open, the radius change is applied to
     * its baseline too, so the tilt result compares only the effect of the tilt.
     */
    fun setRadiusRatio(radiusRatio: Double) {
        if (!radiusRatio.isFinite()) return
        // The planet must also stay clear of the star: k < a - 1.
        val upper = minOf(SystemParams.MAX_RADIUS_RATIO, params.orbitRadius - 1.0 - 1e-9)
        val clamped = radiusRatio.coerceIn(SystemParams.MIN_RADIUS_RATIO, upper)
        params = params.copy(radiusRatio = clamped)
        tiltBaseline = tiltBaseline?.copy(radiusRatio = clamped)
    }

    /** Step 1 of a tilt change: record the learner's prediction and unlock the tilt control. */
    fun beginTiltChange(prediction: DipChange) {
        pendingPrediction = prediction
        tiltBaseline = params
    }

    /**
     * Step 2: live update while dragging. Refused until a prediction has been made.
     * Values are clamped to [0, 90] degrees; non-finite values leave the orbit unchanged.
     */
    fun previewTilt(inclinationDeg: Double): TiltResponse {
        if (pendingPrediction == null) return TiltResponse.NeedsPrediction
        if (!inclinationDeg.isFinite()) return TiltResponse.Previewed(params)
        val clamped = inclinationDeg.coerceIn(SystemParams.MIN_INCLINATION_DEG, SystemParams.MAX_INCLINATION_DEG)
        params = params.copy(inclinationDeg = clamped)
        return TiltResponse.Previewed(params)
    }

    /** Step 3: lock the control and compare the result with the prediction. Null if no change was begun. */
    fun commitTilt(): TiltResult? {
        val prediction = pendingPrediction ?: return null
        val baseline = tiltBaseline ?: return null
        val before = DipMetrics.of(baseline)
        val after = DipMetrics.of(params)
        val outcomes = DipComparison.outcomes(before, after)
        val primary = DipComparison.primary(outcomes)
        val result = TiltResult(
            prediction = prediction,
            before = before,
            after = after,
            outcomes = outcomes,
            primary = primary,
            explanation = DipComparison.explain(primary),
        )
        pendingPrediction = null
        tiltBaseline = null
        lastTiltResult = result
        challenge.onTiltCommitted(params)
        return result
    }

    // ---- output ---------------------------------------------------------------------

    fun snapshot(): SceneSnapshot {
        if (cachedCurveFor != params) {
            cachedCurve = LightCurve.sample(params, curveSamples)
            cachedCurveFor = params
        }
        return SceneSnapshot(
            params = params,
            phase = phase,
            planetPosition = TransitModel.planetPosition(params, phase),
            planetRadius = params.radiusRatio,
            observerDirection = Observer.DIRECTION,
            planetInFront = TransitModel.isPlanetInFront(params, phase),
            obscuredArea = TransitModel.obscuredArea(params, phase),
            relativeFlux = TransitModel.relativeFlux(params, phase),
            curve = cachedCurve,
            cursor = LightCurve.cursor(params, phase),
            isPlaying = isPlaying,
            tiltUnlocked = tiltUnlocked,
            pendingPrediction = pendingPrediction,
            lastTiltResult = lastTiltResult,
            challengeActive = challenge.isActive,
            challengeSolved = challenge.isSolved,
            modelLabel = TransitModel.MODEL_LABEL,
        )
    }

    companion object {
        /** A quarter orbit before conjunction, so the learner sees the planet approach the transit. */
        const val START_PHASE: Double = -PI / 2.0
        const val DEFAULT_PERIOD_SECONDS: Double = 20.0
        const val DEFAULT_CURVE_SAMPLES: Int = 241
    }
}
