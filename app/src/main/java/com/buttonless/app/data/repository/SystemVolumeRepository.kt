package com.buttonless.app.data.repository

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.media.AudioManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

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

    override fun observeVolume(streamType: Int): Flow<Int> = callbackFlow {
        // Emit initial volume level immediately
        trySend(getStreamVolume(streamType))

        val updateVolume = {
            trySend(getStreamVolume(streamType))
            Unit
        }

        val contentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                super.onChange(selfChange, uri)
                updateVolume()
            }
        }

        context.contentResolver.registerContentObserver(
            Settings.System.CONTENT_URI,
            true,
            contentObserver
        )

        val volumeReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                updateVolume()
            }
        }

        var isReceiverRegistered = false
        try {
            val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
            ContextCompat.registerReceiver(
                context,
                volumeReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
            isReceiverRegistered = true
        } catch (_: Exception) {
            // Receiver registration failed or unsupported, ContentObserver remains active
        }

        awaitClose {
            context.contentResolver.unregisterContentObserver(contentObserver)
            if (isReceiverRegistered) {
                try {
                    context.unregisterReceiver(volumeReceiver)
                } catch (_: IllegalArgumentException) {
                    // Receiver not registered or already unregistered
                }
            }
        }
    }.distinctUntilChanged()
}
