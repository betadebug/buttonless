package com.buttonless.app.service

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.media.AudioManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.buttonless.app.R
import com.buttonless.app.data.repository.SystemVolumeRepository
import com.buttonless.app.data.repository.VolumeRepository
import com.buttonless.app.haptics.HapticsManager
import com.buttonless.app.haptics.SystemHapticsManager
import com.buttonless.app.ui.VolumeTriggerActivity
import com.buttonless.app.widget.VolumeWidgetProvider

/**
 * Quick Settings Tile service for volume control.
 * Displays dynamic volume status, icon, and tactile haptic feedback upon interaction.
 * Collapses the notification panel upon tap and opens the floating volume slider.
 */
class VolumeTileService : TileService() {

    private val volumeRepository: VolumeRepository by lazy {
        SystemVolumeRepository(applicationContext)
    }

    private val hapticsManager: HapticsManager by lazy {
        SystemHapticsManager(applicationContext)
    }

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
        VolumeWidgetProvider.updateAllWidgets(applicationContext)
    }

    override fun onClick() {
        super.onClick()
        hapticsManager.performClick()

        if (isLocked) {
            unlockAndRun {
                launchVolumeTrigger()
            }
        } else {
            launchVolumeTrigger()
        }
    }

    private fun updateTileState() {
        val tile = qsTile ?: return

        val currentVol = volumeRepository.getStreamVolume(AudioManager.STREAM_MUSIC)
        val maxVol = volumeRepository.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val isMuted = volumeRepository.isStreamMuted(AudioManager.STREAM_MUSIC) || currentVol == 0

        val percentage = ((currentVol.toFloat() / maxVol) * 100).toInt()

        tile.label = getString(R.string.volume_tile_label)

        if (isMuted) {
            tile.state = Tile.STATE_INACTIVE
            tile.icon = Icon.createWithResource(this, R.drawable.round_volume_off_24)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = getString(R.string.volume_tile_subtitle_muted)
            }
        } else {
            tile.state = Tile.STATE_ACTIVE
            val iconRes = if (percentage < 50) {
                R.drawable.round_volume_down_24
            } else {
                R.drawable.round_volume_up_24
            }
            tile.icon = Icon.createWithResource(this, iconRes)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = getString(R.string.volume_tile_subtitle_format, percentage)
            }
        }

        tile.updateTile()
    }

    private fun launchVolumeTrigger() {
        val intent = Intent(this, VolumeTriggerActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            setPackage(packageName)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
