package com.buttonless.app.service

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.buttonless.app.R
import com.buttonless.app.ui.VolumeTriggerActivity

/**
 * Quick Settings Tile service for volume control.
 * Collapses the notification panel upon tap and opens the floating volume slider.
 */
class VolumeTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()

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
        tile.label = getString(R.string.volume_tile_label)
        tile.icon = Icon.createWithResource(this, R.drawable.round_volume_up_24)
        tile.state = Tile.STATE_INACTIVE

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = getString(R.string.volume_tile_subtitle)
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
