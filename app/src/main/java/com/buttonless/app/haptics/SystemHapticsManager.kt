package com.buttonless.app.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Concrete implementation of [HapticsManager] utilizing platform vibrator services.
 * Dynamically handles Android 12+ [VibratorManager] and legacy [Vibrator] fallback.
 */
class SystemHapticsManager(
    private val context: Context
) : HapticsManager {

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    override fun performClick() {
        vibrate(
            predefinedEffect = VibrationEffect.EFFECT_CLICK,
            fallbackDurationMs = 20,
            fallbackAmplitude = VibrationEffect.DEFAULT_AMPLITUDE
        )
    }

    override fun performTick() {
        vibrate(
            predefinedEffect = VibrationEffect.EFFECT_TICK,
            fallbackDurationMs = 10,
            fallbackAmplitude = 60
        )
    }

    override fun performLimit() {
        vibrate(
            predefinedEffect = VibrationEffect.EFFECT_HEAVY_CLICK,
            fallbackDurationMs = 40,
            fallbackAmplitude = VibrationEffect.DEFAULT_AMPLITUDE
        )
    }

    private fun vibrate(
        predefinedEffect: Int,
        fallbackDurationMs: Long,
        fallbackAmplitude: Int
    ) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vib.vibrate(VibrationEffect.createPredefined(predefinedEffect))
            } else {
                vib.vibrate(VibrationEffect.createOneShot(fallbackDurationMs, fallbackAmplitude))
            }
        } catch (_: Exception) {
            // Silently ignore if vibration permission is missing or disabled in system settings
        }
    }
}
