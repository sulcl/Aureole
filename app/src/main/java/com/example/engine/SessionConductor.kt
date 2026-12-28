package com.example.engine

import android.os.SystemClock
import com.example.domain.model.EntrainmentProgram
import com.example.domain.model.SessionUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Single monotonic-clock conductor synchronizing the rear LED flash cadence
 * with the live binaural beat frequency so light and sound never drift apart.
 */
class SessionConductor(
    private val torchEngine: TorchEntrainmentEngine,
    private val audioEngine: BinauralAudioEngine,
    private val hapticsHelper: HapticsHelper,
    private val scope: CoroutineScope,
    private val onSessionCompleted: suspend (program: EntrainmentProgram, minutes: Int) -> Unit,
) {
    private val _state = MutableStateFlow<SessionUiState>(SessionUiState.Idle)
    val state: StateFlow<SessionUiState> = _state.asStateFlow()

    private var conductorJob: Job? = null
    private var hudHideJob: Job? = null
    private var testPulseJob: Job? = null

    @Volatile
    private var isPaused: Boolean = false

    @Volatile
    private var maxTorchIntensity: Float = 0.85f

    @Volatile
    private var hapticsEnabled: Boolean = true

    @Volatile
    private var droneVolume: Float = 0.65f

    @Volatile
    private var binauralVolume: Float = 0.45f

    val hasTorchHardware: Boolean get() = torchEngine.hasTorchHardware
    val supportsVariableBrightness: Boolean get() = torchEngine.supportsVariableBrightness

    fun syncPreferences(
        droneVolume: Float,
        binauralVolume: Float,
        maxTorchIntensity: Float,
        hapticsEnabled: Boolean,
    ) {
        this.droneVolume = droneVolume
        this.binauralVolume = binauralVolume
        this.maxTorchIntensity = maxTorchIntensity
        this.hapticsEnabled = hapticsEnabled
        audioEngine.updateParameters(
            beatHz = currentHzOrDefault(),
            droneVolume = droneVolume,
            binauralVolume = binauralVolume,
        )
    }

    private fun currentHzOrDefault(): Float {
        return when (val s = _state.value) {
            is SessionUiState.Active -> s.currentHz
            else -> 10f
        }
    }

    fun openPreparation(program: EntrainmentProgram, durationMinutes: Int) {
        cancelRunningJobs()
        _state.value = SessionUiState.Preparing(
            program = program,
            durationMinutes = durationMinutes,
            hasTorchHardware = torchEngine.hasTorchHardware,
            supportsVariableBrightness = torchEngine.supportsVariableBrightness,
            isTestingPulse = false,
        )
    }

    fun runTestPulse() {
        val current = _state.value as? SessionUiState.Preparing ?: return
        if (current.isTestingPulse) return
        testPulseJob?.cancel()
        testPulseJob = scope.launch {
            _state.value = current.copy(isTestingPulse = true)
            try {
                torchEngine.runPreviewPulse(
                    durationMs = 3_000L,
                    hz = 8.0f,
                    maxIntensity = maxTorchIntensity,
                )
            } finally {
                val latest = _state.value
                if (latest is SessionUiState.Preparing) {
                    _state.value = latest.copy(isTestingPulse = false)
                }
            }
        }
    }

    fun startSession(program: EntrainmentProgram, durationMinutes: Int) {
        cancelRunningJobs()
        isPaused = false
        val totalSeconds = (durationMinutes * 60).coerceAtLeast(60)
        val totalDurationNs = totalSeconds * 1_000_000_000L

        conductorJob = scope.launch(Dispatchers.Default) {
            // Calm 5-second amber countdown so user can position phone and close eyes
            for (sec in 5 downTo 1) {
                _state.value = SessionUiState.Countdown(
                    program = program,
                    durationMinutes = durationMinutes,
                    secondsLeft = sec,
                    hasTorchHardware = torchEngine.hasTorchHardware,
                )
                delay(1_000L)
            }

            hapticsHelper.playGentlePulse(hapticsEnabled)

            val initialSample = program.sampleAt(0f)
            audioEngine.start(
                scope = scope,
                baseCarrierHz = program.baseCarrierHz,
                harmonicRatio = program.harmonicRatio,
                initialBeatHz = initialSample.hz,
                droneVolume = droneVolume,
                binauralVolume = binauralVolume,
            )

            var elapsedActiveNs = 0L
            var lastTickNs = SystemClock.elapsedRealtimeNanos()
            var cyclePhase = 0.0
            var lastUiEmitMs = -1_000L

            _state.value = SessionUiState.Active(
                program = program,
                elapsedSeconds = 0,
                totalSeconds = totalSeconds,
                currentHz = initialSample.hz,
                currentPhaseLabel = initialSample.phaseLabel,
                isPaused = false,
                isHudVisible = false,
                hasTorchHardware = torchEngine.hasTorchHardware,
                progress = 0f,
            )

            var completedNaturally = false
            try {
                while (isActive && elapsedActiveNs < totalDurationNs) {
                    val nowNs = SystemClock.elapsedRealtimeNanos()
                    val dtNs = (nowNs - lastTickNs).coerceIn(0L, 100_000_000L)
                    lastTickNs = nowNs

                    if (isPaused) {
                        torchEngine.setTorchState(false, 0f)
                        delay(25L)
                        continue
                    }

                    elapsedActiveNs += dtNs
                    val progress = (elapsedActiveNs.toDouble() / totalDurationNs.toDouble())
                        .toFloat()
                        .coerceIn(0f, 1f)
                    val sample = program.sampleAt(progress)

                    // Continuous phase accumulator keeps transitions seamless across ramps
                    val dtSec = dtNs / 1_000_000_000.0
                    cyclePhase = (cyclePhase + dtSec * sample.hz) % 1.0

                    val elapsedSecD = elapsedActiveNs / 1_000_000_000.0
                    val remainingSecD = (totalDurationNs - elapsedActiveNs) / 1_000_000_000.0

                    // Gentle 6s soft-start & 8s soft-return intensity envelopes
                    val sessionFadeEnv = when {
                        elapsedSecD < 6.0 -> (elapsedSecD / 6.0).toFloat()
                        remainingSecD < 8.0 -> (remainingSecD / 8.0).toFloat().coerceAtLeast(0f)
                        else -> 1f
                    }

                    val effectiveIntensity =
                        (maxTorchIntensity * sample.intensityScale * sessionFadeEnv).coerceIn(0f, 1f)
                    val lightOn = cyclePhase < sample.dutyCycle
                    torchEngine.setTorchState(lightOn, effectiveIntensity)

                    // Keep stereo binaural beat locked to instantaneous torch frequency
                    audioEngine.updateParameters(beatHz = sample.hz)

                    val elapsedMs = elapsedActiveNs / 1_000_000L
                    if (elapsedMs - lastUiEmitMs >= 250L) {
                        lastUiEmitMs = elapsedMs
                        val currentUi = _state.value
                        val hudVisible =
                            if (currentUi is SessionUiState.Active) currentUi.isHudVisible else false
                        _state.value = SessionUiState.Active(
                            program = program,
                            elapsedSeconds = (elapsedMs / 1_000L).toInt().coerceAtMost(totalSeconds),
                            totalSeconds = totalSeconds,
                            currentHz = sample.hz,
                            currentPhaseLabel = sample.phaseLabel,
                            isPaused = false,
                            isHudVisible = hudVisible,
                            hasTorchHardware = torchEngine.hasTorchHardware,
                            progress = progress,
                        )
                    }

                    delay(4L)
                }

                if (elapsedActiveNs >= totalDurationNs) {
                    completedNaturally = true
                }
            } finally {
                torchEngine.turnOffImmediately()
                audioEngine.stopImmediate()
            }

            if (completedNaturally) {
                hapticsHelper.playGentlePulse(hapticsEnabled)
                onSessionCompleted(program, durationMinutes)
                _state.value = SessionUiState.Completed(
                    program = program,
                    minutesCompleted = durationMinutes,
                    peakBand = program.band,
                    hadTorchHardware = torchEngine.hasTorchHardware,
                )
            }
        }
    }

    fun togglePause() {
        val current = _state.value as? SessionUiState.Active ?: return
        val nextPaused = !isPaused
        isPaused = nextPaused
        audioEngine.setPaused(nextPaused)
        if (nextPaused) {
            torchEngine.turnOffImmediately()
        }
        _state.value = current.copy(isPaused = nextPaused, isHudVisible = true)
        if (nextPaused) {
            hudHideJob?.cancel()
        } else {
            scheduleHudAutoHide()
        }
    }

    fun wakeHud() {
        val current = _state.value as? SessionUiState.Active ?: return
        _state.value = current.copy(isHudVisible = true)
        if (!current.isPaused) {
            scheduleHudAutoHide()
        }
    }

    private fun scheduleHudAutoHide() {
        hudHideJob?.cancel()
        hudHideJob = scope.launch {
            delay(4_000L)
            val current = _state.value
            if (current is SessionUiState.Active && !current.isPaused) {
                _state.value = current.copy(isHudVisible = false)
            }
        }
    }

    fun stopSession() {
        cancelRunningJobs()
        isPaused = false
        torchEngine.turnOffImmediately()
        audioEngine.stopImmediate()
        _state.value = SessionUiState.Idle
    }

    fun pauseForBackground() {
        val current = _state.value
        if (current is SessionUiState.Active) {
            // Immediately extinguish LED when app leaves foreground for safety
            isPaused = true
            audioEngine.setPaused(true)
            torchEngine.turnOffImmediately()
            _state.value = current.copy(isPaused = true, isHudVisible = true)
        } else if (current is SessionUiState.Countdown || current is SessionUiState.Preparing) {
            testPulseJob?.cancel()
            torchEngine.turnOffImmediately()
            if (current is SessionUiState.Countdown) {
                stopSession()
            }
        }
    }

    private fun cancelRunningJobs() {
        testPulseJob?.cancel()
        testPulseJob = null
        hudHideJob?.cancel()
        hudHideJob = null
        conductorJob?.cancel()
        conductorJob = null
        torchEngine.turnOffImmediately()
        audioEngine.stopImmediate()
    }

    fun release() {
        cancelRunningJobs()
    }
}
