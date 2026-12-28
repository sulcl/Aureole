package com.example.domain.model

import androidx.annotation.DrawableRes

enum class BrainwaveBand(
    val displayName: String,
    val hzLabel: String,
    val summary: String,
) {
    DELTA(
        displayName = "Delta",
        hzLabel = "0.5–4 Hz",
        summary = "Deep restorative stillness and pre-sleep physical decompression.",
    ),
    THETA(
        displayName = "Theta",
        hzLabel = "4–8 Hz",
        summary = "Hypnagogic imagery, inward intuition, and deep meditative absorption.",
    ),
    RESONANCE(
        displayName = "Resonance",
        hzLabel = "7.83 Hz",
        summary = "Balanced grounding anchored to Earth's Schumann cavity fundamental.",
    ),
    ALPHA(
        displayName = "Alpha",
        hzLabel = "8–12 Hz",
        summary = "Relaxed alertness and luminous geometric closed-eye visuals.",
    ),
    ALTERED(
        displayName = "Altered Arc",
        hzLabel = "4.5–12 Hz",
        summary = "Dynamic photic sweep across theta and alpha thresholds for introspection.",
    ),
    SMR(
        displayName = "Low SMR",
        hzLabel = "12–14.5 Hz",
        summary = "Calm, clear sensorimotor alertness capped safely below 15 Hz.",
    ),
}

enum class BandFilter(val label: String, val matchingBands: Set<BrainwaveBand>?) {
    ALL("All", null),
    ALPHA("Alpha", setOf(BrainwaveBand.ALPHA)),
    THETA("Theta", setOf(BrainwaveBand.THETA, BrainwaveBand.ALTERED)),
    DELTA("Delta", setOf(BrainwaveBand.DELTA)),
    RESONANCE("Resonance", setOf(BrainwaveBand.RESONANCE, BrainwaveBand.SMR)),
}

data class PhaseSegment(
    val label: String,
    val startHz: Float,
    val endHz: Float,
    val durationFraction: Float,
    val dutyCycle: Float = 0.45f,
    val intensityScale: Float = 1.0f,
    val cueNote: String = "",
)

data class EntrainmentProgram(
    val id: String,
    val title: String,
    val subtitle: String,
    val band: BrainwaveBand,
    val freqRangeLabel: String,
    val description: String,
    val scienceNote: String,
    val baseCarrierHz: Float,
    val harmonicRatio: Float,
    val droneFlavorLabel: String,
    val durationOptionsMinutes: List<Int>,
    val defaultDurationMinutes: Int,
    @param:DrawableRes val artworkRes: Int,
    val isFeatured: Boolean = false,
    val phases: List<PhaseSegment>,
) {
    /**
     * Evaluates instantaneous entrainment parameters at normalized progress [0f..1f].
     * Strictly enforces the 14.5 Hz non-clinical safety ceiling.
     */
    fun sampleAt(normalizedProgress: Float): PhaseSample {
        val clamped = normalizedProgress.coerceIn(0f, 1f)
        var acc = 0f
        for (segment in phases) {
            val segEnd = acc + segment.durationFraction
            if (clamped <= segEnd || segment === phases.last()) {
                val localT = if (segment.durationFraction > 0f) {
                    ((clamped - acc) / segment.durationFraction).coerceIn(0f, 1f)
                } else {
                    1f
                }
                // Smoothstep easing produces calmer transitions than hard linear corners
                val eased = localT * localT * (3f - 2f * localT)
                val hz = (segment.startHz + (segment.endHz - segment.startHz) * eased)
                    .coerceIn(0.5f, SAFETY_MAX_HZ)
                val intensity = (segment.intensityScale).coerceIn(0.15f, 1.0f)
                return PhaseSample(
                    hz = hz,
                    dutyCycle = segment.dutyCycle.coerceIn(0.2f, 0.6f),
                    intensityScale = intensity,
                    phaseLabel = segment.label,
                    cueNote = segment.cueNote,
                )
            }
            acc = segEnd
        }
        val last = phases.last()
        return PhaseSample(
            hz = last.endHz.coerceIn(0.5f, SAFETY_MAX_HZ),
            dutyCycle = last.dutyCycle,
            intensityScale = last.intensityScale,
            phaseLabel = last.label,
            cueNote = last.cueNote,
        )
    }

    companion object {
        const val SAFETY_MAX_HZ = 14.5f
    }
}

data class PhaseSample(
    val hz: Float,
    val dutyCycle: Float,
    val intensityScale: Float,
    val phaseLabel: String,
    val cueNote: String,
)

data class UserPreferences(
    val hasAcceptedSafety: Boolean = false,
    val droneVolume: Float = 0.65f,
    val binauralVolume: Float = 0.45f,
    val maxTorchIntensity: Float = 0.85f,
    val hapticsEnabled: Boolean = true,
    val completedSessionsCount: Int = 0,
    val totalMinutesCompleted: Int = 0,
    val lastCompletedProgramId: String? = null,
)

sealed interface SessionUiState {
    data object Idle : SessionUiState
    data class Preparing(
        val program: EntrainmentProgram,
        val durationMinutes: Int,
        val hasTorchHardware: Boolean,
        val supportsVariableBrightness: Boolean,
        val isTestingPulse: Boolean = false,
    ) : SessionUiState

    data class Countdown(
        val program: EntrainmentProgram,
        val durationMinutes: Int,
        val secondsLeft: Int,
        val hasTorchHardware: Boolean,
    ) : SessionUiState

    data class Active(
        val program: EntrainmentProgram,
        val elapsedSeconds: Int,
        val totalSeconds: Int,
        val currentHz: Float,
        val currentPhaseLabel: String,
        val isPaused: Boolean,
        val isHudVisible: Boolean,
        val hasTorchHardware: Boolean,
        val progress: Float,
    ) : SessionUiState

    data class Completed(
        val program: EntrainmentProgram,
        val minutesCompleted: Int,
        val peakBand: BrainwaveBand,
        val hadTorchHardware: Boolean,
    ) : SessionUiState
}
