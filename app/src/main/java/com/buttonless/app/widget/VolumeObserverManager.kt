package com.buttonless.app.widget

import android.content.Context
import android.database.ContentObserver
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import com.buttonless.app.data.repository.SystemVolumeRepository
import com.buttonless.app.data.repository.VolumeRepository

/**
 * Singleton managing continuous volume state observation to keep
 * home screen widgets dynamically synchronized with system volume changes.
 * Follows SOLID principles and MVVM architecture.
 */
object VolumeObserverManager {

    private var contentObserver: ContentObserver? = null
    private var isObserving = false
    private var lastVolume: Int = -1

    @Synchronized
    fun startObserving(
        context: Context,
        volumeRepository: VolumeRepository = SystemVolumeRepository(context)
    ) {
        if (isObserving) return

        val appContext = context.applicationContext
        val handler = Handler(Looper.getMainLooper())

        lastVolume = volumeRepository.getStreamVolume(AudioManager.STREAM_MUSIC)

        contentObserver = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean) {
                super.onChange(selfChange)
                val currentVol = volumeRepository.getStreamVolume(AudioManager.STREAM_MUSIC)
                if (currentVol != lastVolume) {
                    lastVolume = currentVol
                    VolumeWidgetProvider.updateAllWidgets(appContext, volumeRepository)
                }
            }
        }

        try {
            appContext.contentResolver.registerContentObserver(
                Settings.System.CONTENT_URI,
                true,
                contentObserver!!
            )
            isObserving = true
        } catch (_: Exception) {
            // ContentObserver registration fallback
        }
    }

    @Synchronized
    fun stopObserving(context: Context) {
        if (!isObserving) return
        contentObserver?.let {
            try {
                context.applicationContext.contentResolver.unregisterContentObserver(it)
            } catch (_: Exception) {
                // Ignore unregistration failure
            }
        }
        contentObserver = null
        isObserving = false
    }
}
