package com.buttonless.app.ui

import android.app.Activity
import android.os.Build
import android.os.Bundle
import com.buttonless.app.data.repository.SystemVolumeRepository
import com.buttonless.app.data.repository.VolumeRepository

/**
 * Invisible, transient activity that collapses the notification shade,
 * triggers the system floating volume panel, and immediately finishes.
 */
class VolumeTriggerActivity : Activity() {

    private val volumeRepository: VolumeRepository by lazy {
        SystemVolumeRepository(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        disableWindowTransitions()

        volumeRepository.showVolumePanel()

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
