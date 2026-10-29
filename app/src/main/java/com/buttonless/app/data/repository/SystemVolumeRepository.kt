package com.buttonless.app.data.repository

import android.content.Context
import android.media.AudioManager

/**
 * Concrete implementation of [VolumeRepository] interacting with Android's [AudioManager].
 */
class SystemVolumeRepository(
    private val context: Context
) : VolumeRepository {

    private val audioManager: AudioManager? by lazy {
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    override fun showVolumePanel() {
        audioManager?.adjustSuggestedStreamVolume(
            AudioManager.ADJUST_SAME,
            AudioManager.USE_DEFAULT_STREAM_TYPE,
            AudioManager.FLAG_SHOW_UI
        )
    }

    override fun getStreamVolume(streamType: Int): Int {
        return audioManager?.getStreamVolume(streamType) ?: 0
    }

    override fun getStreamMaxVolume(streamType: Int): Int {
        return audioManager?.getStreamMaxVolume(streamType) ?: 0
    }
}
