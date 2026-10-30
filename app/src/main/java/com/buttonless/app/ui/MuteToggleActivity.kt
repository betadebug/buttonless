package com.buttonless.app.ui

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import com.buttonless.app.R
import com.buttonless.app.data.repository.SystemVolumeRepository
import com.buttonless.app.data.repository.VolumeRepository
import com.buttonless.app.haptics.HapticsManager
import com.buttonless.app.haptics.SystemHapticsManager
import com.buttonless.app.widget.VolumeWidgetProvider

/**
 * Transient, transparent activity for toggling media mute via App Launcher Shortcuts.
 * Performs the toggle, triggers tactile feedback, displays a toast, and finishes immediately.
 */
class MuteToggleActivity : Activity() {

    private val volumeRepository: VolumeRepository by lazy {
        SystemVolumeRepository(applicationContext)
    }

    private val hapticsManager: HapticsManager by lazy {
        SystemHapticsManager(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        disableWindowTransitions()

        hapticsManager.performClick()
        val isNowMuted = volumeRepository.toggleMuteMedia()
        VolumeWidgetProvider.updateAllWidgets(applicationContext)

        val toastMsg = if (isNowMuted) {
            getString(R.string.media_muted_toast)
        } else {
            getString(R.string.media_unmuted_toast)
        }
        Toast.makeText(this, toastMsg, Toast.LENGTH_SHORT).show()

        finish()
        disableWindowTransitions()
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
