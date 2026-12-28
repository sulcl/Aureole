package com.example.engine

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import kotlinx.coroutines.delay

/**
 * Hardware abstraction over Android's rear LED flash via CameraManager.setTorchMode.
 * Requires NO runtime CAMERA permission on API 23+.
 * Supports API 33+ variable torch strength levels where hardware reports support.
 */
class TorchEntrainmentEngine(context: Context) {

    private val cameraManager: CameraManager? =
        context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private val torchCameraId: String?
    val maxStrengthLevel: Int
    val hasTorchHardware: Boolean
    val supportsVariableBrightness: Boolean

    @Volatile
    private var lastAppliedOn: Boolean = false

    @Volatile
    private var lastAppliedStrength: Int = 0

    init {
        var foundId: String? = null
        var maxLevel = 1
        try {
            val ids = cameraManager?.cameraIdList.orEmpty()
            // Prefer back-facing camera with flash
            for (id in ids) {
                val chars = cameraManager?.getCameraCharacteristics(id) ?: continue
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                if (hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK) {
                    foundId = id
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        maxLevel = chars.get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
                    }
                    break
                }
            }
            if (foundId == null) {
                for (id in ids) {
                    val chars = cameraManager?.getCameraCharacteristics(id) ?: continue
                    if (chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true) {
                        foundId = id
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            maxLevel =
                                chars.get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
                        }
                        break
                    }
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Unable to inspect camera flash characteristics", t)
        }
        torchCameraId = foundId
        maxStrengthLevel = maxLevel.coerceAtLeast(1)
        hasTorchHardware = foundId != null
        supportsVariableBrightness = hasTorchHardware && maxStrengthLevel > 1
    }

    /**
     * Drives the torch on or off with optional normalized intensity [0f..1f].
     * Redundant hardware calls are skipped so rapid loop polling stays low-overhead.
     */
    fun setTorchState(on: Boolean, normalizedIntensity: Float = 1f) {
        val id = torchCameraId ?: return
        val mgr = cameraManager ?: return
        val clamped = normalizedIntensity.coerceIn(0f, 1f)
        val shouldTurnOn = on && clamped > 0.05f

        if (!shouldTurnOn) {
            if (!lastAppliedOn) return
            try {
                mgr.setTorchMode(id, false)
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to turn torch off", t)
            } finally {
                lastAppliedOn = false
                lastAppliedStrength = 0
            }
            return
        }

        if (supportsVariableBrightness && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val level = (1 + (clamped * (maxStrengthLevel - 1)).toInt()).coerceIn(1, maxStrengthLevel)
            if (lastAppliedOn && lastAppliedStrength == level) return
            try {
                mgr.turnOnTorchWithStrengthLevel(id, level)
                lastAppliedOn = true
                lastAppliedStrength = level
            } catch (t: Throwable) {
                Log.w(TAG, "turnOnTorchWithStrengthLevel failed, falling back", t)
                setBinaryTorch(mgr, id, true)
            }
        } else {
            if (lastAppliedOn) return
            setBinaryTorch(mgr, id, true)
        }
    }

    private fun setBinaryTorch(mgr: CameraManager, id: String, enabled: Boolean) {
        try {
            mgr.setTorchMode(id, enabled)
            lastAppliedOn = enabled
            lastAppliedStrength = if (enabled) 1 else 0
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to set binary torch mode=$enabled", t)
        }
    }

    fun turnOffImmediately() {
        val id = torchCameraId ?: return
        val mgr = cameraManager ?: return
        try {
            mgr.setTorchMode(id, false)
        } catch (t: Throwable) {
            Log.w(TAG, "Safe kill-switch torch off failed", t)
        } finally {
            lastAppliedOn = false
            lastAppliedStrength = 0
        }
    }

    /**
     * Gentle 3-second preview pulse at 8 Hz so users can gauge hand distance comfortably.
     */
    suspend fun runPreviewPulse(
        durationMs: Long = 3_000L,
        hz: Float = 8f,
        maxIntensity: Float = 0.85f,
    ) {
        if (!hasTorchHardware) {
            delay(durationMs)
            return
        }
        val startNs = SystemClock.elapsedRealtimeNanos()
        val endNs = startNs + durationMs * 1_000_000L
        try {
            while (SystemClock.elapsedRealtimeNanos() < endNs) {
                val nowNs = SystemClock.elapsedRealtimeNanos()
                val elapsedSec = (nowNs - startNs) / 1_000_000_000.0
                val phase = (elapsedSec * hz) % 1.0
                val fadeEnv = when {
                    elapsedSec < 0.45 -> (elapsedSec / 0.45).toFloat()
                    elapsedSec > (durationMs / 1000.0) - 0.5 ->
                        (((durationMs / 1000.0) - elapsedSec) / 0.5).toFloat().coerceAtLeast(0f)
                    else -> 1f
                }
                setTorchState(on = phase < 0.42, normalizedIntensity = maxIntensity * fadeEnv)
                delay(6L)
            }
        } finally {
            turnOffImmediately()
        }
    }

    companion object {
        private const val TAG = "TorchEntrainmentEngine"
    }
}
