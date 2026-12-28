package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Zero-allocation streaming PCM stereo synthesizer generating:
 * 1) Phase-coherent binaural beats split evenly left/right around the carrier frequency.
 * 2) Warm ambient drone harmonics (sub-octave + detuned fundamental + soft fifth) with slow breath LFO.
 */
class BinauralAudioEngine {

    private var audioTrack: AudioTrack? = null
    private var renderJob: Job? = null

    @Volatile
    private var isRunning: Boolean = false

    @Volatile
    private var isMutedPaused: Boolean = false

    @Volatile
    private var targetBaseCarrierHz: Double = 108.0

    @Volatile
    private var targetHarmonicRatio: Double = 1.5

    @Volatile
    private var targetBeatHz: Double = 10.0

    @Volatile
    private var targetDroneVolume: Double = 0.65

    @Volatile
    private var targetBinauralVolume: Double = 0.45

    @Volatile
    private var fadingOut: Boolean = false

    fun updateParameters(
        beatHz: Float,
        droneVolume: Float? = null,
        binauralVolume: Float? = null,
    ) {
        targetBeatHz = beatHz.toDouble().coerceIn(0.5, 14.5)
        droneVolume?.let { targetDroneVolume = it.toDouble().coerceIn(0.0, 1.0) }
        binauralVolume?.let { targetBinauralVolume = it.toDouble().coerceIn(0.0, 1.0) }
    }

    fun setPaused(paused: Boolean) {
        isMutedPaused = paused
    }

    fun start(
        scope: CoroutineScope,
        baseCarrierHz: Float,
        harmonicRatio: Float,
        initialBeatHz: Float,
        droneVolume: Float,
        binauralVolume: Float,
    ) {
        stopImmediate()

        targetBaseCarrierHz = baseCarrierHz.toDouble().coerceIn(55.0, 260.0)
        targetHarmonicRatio = harmonicRatio.toDouble().coerceIn(1.25, 2.0)
        targetBeatHz = initialBeatHz.toDouble().coerceIn(0.5, 14.5)
        targetDroneVolume = droneVolume.toDouble().coerceIn(0.0, 1.0)
        targetBinauralVolume = binauralVolume.toDouble().coerceIn(0.0, 1.0)
        isMutedPaused = false
        fadingOut = false
        isRunning = true

        val minBufBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBufBytes <= 0) {
            Log.w(TAG, "Invalid AudioTrack min buffer size: $minBufBytes")
            isRunning = false
            return
        }
        val bufferBytes = maxOf(minBufBytes * 2, CHUNK_FRAMES * 4)

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(bufferBytes)
                .build()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to create AudioTrack", t)
            isRunning = false
            return
        }

        audioTrack = track
        try {
            track.play()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to start AudioTrack", t)
            releaseTrack()
            return
        }

        renderJob = scope.launch(Dispatchers.Default) {
            val pcm = ShortArray(CHUNK_FRAMES * 2)
            val twoPi = 2.0 * PI
            val invSr = 1.0 / SAMPLE_RATE

            var phaseBinL = 0.0
            var phaseBinR = 0.0
            var phaseDroneSub = 0.0
            var phaseDroneA = 0.0
            var phaseDroneB = 0.0
            var phaseDroneFifthL = 0.0
            var phaseDroneFifthR = 0.0
            var phaseBreathLfo = 0.0

            var smoothedBeat = targetBeatHz
            var smoothedDroneVol = targetDroneVolume
            var smoothedBinVol = targetBinauralVolume
            var masterEnvelope = 0.0

            val baseFreq = targetBaseCarrierHz
            val fifthFreq = baseFreq * targetHarmonicRatio
            val subFreq = baseFreq * 0.5

            try {
                while (isActive && isRunning) {
                    val targetEnv = if (isMutedPaused || fadingOut) 0.0 else 1.0
                    val envRate = when {
                        fadingOut -> invSr / 1.8
                        isMutedPaused -> invSr / 0.25
                        else -> invSr / 1.6
                    }

                    for (i in 0 until CHUNK_FRAMES) {
                        // Smooth parameter tracking to eliminate zipper noise
                        smoothedBeat += (targetBeatHz - smoothedBeat) * 0.0005
                        smoothedDroneVol += (targetDroneVolume - smoothedDroneVol) * 0.0008
                        smoothedBinVol += (targetBinauralVolume - smoothedBinVol) * 0.0008

                        if (masterEnvelope < targetEnv) {
                            masterEnvelope = (masterEnvelope + envRate).coerceAtMost(targetEnv)
                        } else if (masterEnvelope > targetEnv) {
                            masterEnvelope = (masterEnvelope - envRate).coerceAtLeast(targetEnv)
                        }

                        // Binaural sine carriers centered around base frequency
                        val halfBeat = smoothedBeat * 0.5
                        val freqL = baseFreq - halfBeat
                        val freqR = baseFreq + halfBeat
                        phaseBinL = (phaseBinL + twoPi * freqL * invSr) % twoPi
                        phaseBinR = (phaseBinR + twoPi * freqR * invSr) % twoPi
                        val binL = sin(phaseBinL)
                        val binR = sin(phaseBinR)

                        // Warm analog-style detuned ambient drone + subtle fifth + sub
                        phaseDroneSub = (phaseDroneSub + twoPi * subFreq * invSr) % twoPi
                        phaseDroneA = (phaseDroneA + twoPi * (baseFreq - 0.16) * invSr) % twoPi
                        phaseDroneB = (phaseDroneB + twoPi * (baseFreq + 0.19) * invSr) % twoPi
                        phaseDroneFifthL =
                            (phaseDroneFifthL + twoPi * (fifthFreq - 0.14) * invSr) % twoPi
                        phaseDroneFifthR =
                            (phaseDroneFifthR + twoPi * (fifthFreq + 0.14) * invSr) % twoPi
                        phaseBreathLfo = (phaseBreathLfo + twoPi * 0.085 * invSr) % twoPi

                        val breathMod = 0.78 + 0.22 * sin(phaseBreathLfo)
                        val sub = sin(phaseDroneSub) * 0.42
                        val padL = (sub + sin(phaseDroneA) * 0.30 + sin(phaseDroneFifthL) * 0.18) *
                            breathMod
                        val padR = (sub + sin(phaseDroneB) * 0.30 + sin(phaseDroneFifthR) * 0.18) *
                            breathMod

                        // Soft mix with headroom to avoid clipping
                        val leftSample = (binL * smoothedBinVol * 0.42 + padL * smoothedDroneVol * 0.56) *
                            masterEnvelope
                        val rightSample = (binR * smoothedBinVol * 0.42 + padR * smoothedDroneVol * 0.56) *
                            masterEnvelope

                        pcm[i * 2] = (leftSample.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
                        pcm[i * 2 + 1] =
                            (rightSample.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
                    }

                    val currentTrack = audioTrack ?: break
                    val written = currentTrack.write(pcm, 0, pcm.size)
                    if (written < 0) {
                        Log.w(TAG, "AudioTrack write error: $written")
                        break
                    }
                    if (fadingOut && masterEnvelope <= 0.002) {
                        break
                    }
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Audio synthesis loop terminated", t)
            } finally {
                releaseTrack()
            }
        }
    }

    fun stopImmediate() {
        fadingOut = true
        isRunning = false
        renderJob?.cancel()
        renderJob = null
        releaseTrack()
    }

    private fun releaseTrack() {
        val track = audioTrack
        audioTrack = null
        if (track != null) {
            try {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                    track.flush()
                }
                track.stop()
            } catch (_: Throwable) {
                // Safe cleanup during teardown
            } finally {
                try {
                    track.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    companion object {
        private const val TAG = "BinauralAudioEngine"
        private const val SAMPLE_RATE = 44_100
        private const val CHUNK_FRAMES = 512
    }
}
