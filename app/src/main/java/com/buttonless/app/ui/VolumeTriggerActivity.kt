package com.buttonless.app.ui

import android.app.Activity
import android.database.ContentObserver
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.WindowManager
import com.buttonless.app.data.repository.SystemVolumeRepository
import com.buttonless.app.data.repository.VolumeRepository
import com.buttonless.app.haptics.HapticsManager
import com.buttonless.app.haptics.SystemHapticsManager
import com.buttonless.app.widget.VolumeObserverManager
import com.buttonless.app.widget.VolumeWidgetProvider

/**
 * Invisible, pass-through activity that displays the system floating volume panel,
 * emits tactile feedback, and continuously observes volume changes in real-time
 * while the system volume panel is active so the widget stays synchronized.
 */
class VolumeTriggerActivity : Activity() {

    private val volumeRepository: VolumeRepository by lazy {
        SystemVolumeRepository(applicationContext)
    }

    private val hapticsManager: HapticsManager by lazy {
        SystemHapticsManager(applicationContext)
    }

    private val handler = Handler(Looper.getMainLooper())
    private var volumeObserver: ContentObserver? = null
    private var lastVolume: Int = -1

    private val autoFinishRunnable = Runnable {
        finishWithNoTransition()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        disableWindowTransitions()

        // Pass-through touch events so user touches the floating volume slider directly
        window.addFlags(
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        )

        hapticsManager.performClick()
        volumeRepository.showVolumePanel()

        // Update widget immediately
        VolumeWidgetProvider.updateAllWidgets(applicationContext, volumeRepository)
        VolumeObserverManager.startObserving(applicationContext)

        startObservingVolume()

        // Auto finish when the volume panel naturally dismisses (~3.5 seconds)
        handler.postDelayed(autoFinishRunnable, 3500L)
    }

    private fun startObservingVolume() {
        lastVolume = volumeRepository.getStreamVolume(AudioManager.STREAM_MUSIC)

        volumeObserver = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean) {
                super.onChange(selfChange)
                val currentVol = volumeRepository.getStreamVolume(AudioManager.STREAM_MUSIC)
                if (currentVol != lastVolume) {
                    lastVolume = currentVol
                    VolumeWidgetProvider.updateAllWidgets(applicationContext, volumeRepository)
                    // Reset auto-dismiss timer on active user interaction
                    handler.removeCallbacks(autoFinishRunnable)
                    handler.postDelayed(autoFinishRunnable, 3000L)
                }
            }
        }

        try {
            contentResolver.registerContentObserver(
                Settings.System.CONTENT_URI,
                true,
                volumeObserver!!
            )
        } catch (_: Exception) {
            // Observer fallback
        }
    }

    override fun onStop() {
        super.onStop()
        finishWithNoTransition()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(autoFinishRunnable)
        volumeObserver?.let {
            try {
                contentResolver.unregisterContentObserver(it)
            } catch (_: Exception) {
                // Ignore unregistration failure
            }
        }
        volumeObserver = null
    }

    private fun finishWithNoTransition() {
        if (!isFinishing) {
            finish()
            disableWindowTransitions()
        }
    }

    private fun disableWindowTransitions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }
}
