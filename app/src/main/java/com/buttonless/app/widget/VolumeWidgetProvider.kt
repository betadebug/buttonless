package com.buttonless.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.widget.RemoteViews
import com.buttonless.app.R
import com.buttonless.app.data.repository.SystemVolumeRepository
import com.buttonless.app.data.repository.VolumeRepository
import com.buttonless.app.ui.VolumeTriggerActivity

/**
 * 2x1 Home Screen Widget providing instant access to the native volume slider
 * and displaying real-time media volume percentage.
 * Follows SOLID principles and MVVM architecture.
 */
class VolumeWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        VolumeObserverManager.startObserving(context)
        VolumeWidgetJobService.schedule(context)
        updateAllWidgets(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        VolumeObserverManager.stopObserving(context)
        VolumeWidgetJobService.cancel(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        VolumeObserverManager.startObserving(context)
        VolumeWidgetJobService.schedule(context)
        val repository = repositoryProvider(context)
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, repository)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            "android.media.VOLUME_CHANGED_ACTION",
            "android.media.STREAM_MUTE_CHANGED_ACTION",
            AudioManager.RINGER_MODE_CHANGED_ACTION,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_USER_PRESENT -> {
                VolumeObserverManager.startObserving(context)
                VolumeWidgetJobService.schedule(context)
                updateAllWidgets(context)
            }
        }
    }

    fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        volumeRepository: VolumeRepository = repositoryProvider(context)
    ) {
        val currentVol = volumeRepository.getStreamVolume(AudioManager.STREAM_MUSIC)
        val minVol = volumeRepository.getStreamMinVolume(AudioManager.STREAM_MUSIC)
        val maxVol = volumeRepository.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(minVol + 1)
        val isMuted = volumeRepository.isStreamMuted(AudioManager.STREAM_MUSIC) || currentVol <= minVol

        val percentage = if (maxVol > minVol) {
            (((currentVol - minVol).toFloat() / (maxVol - minVol)) * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }

        val displayPercentage = if (isMuted) 0 else percentage
        val percentText = context.getString(R.string.volume_percent_format, displayPercentage)

        val iconRes = when {
            isMuted || percentage == 0 -> R.drawable.round_volume_off_24
            percentage < 50 -> R.drawable.round_volume_down_24
            else -> R.drawable.round_volume_up_24
        }

        val intent = Intent(context, VolumeTriggerActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val views = RemoteViews(context.packageName, R.layout.widget_volume_2x1).apply {
            setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            setOnClickPendingIntent(R.id.widget_container, pendingIntent)
            setOnClickPendingIntent(R.id.widget_icon, pendingIntent)
            setOnClickPendingIntent(R.id.widget_text, pendingIntent)
            setOnClickPendingIntent(R.id.widget_percent, pendingIntent)

            setImageViewResource(R.id.widget_icon, iconRes)
            setTextViewText(R.id.widget_percent, percentText)
            setContentDescription(
                R.id.widget_root,
                context.getString(R.string.widget_content_desc, percentText)
            )
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    companion object {
        var repositoryProvider: (Context) -> VolumeRepository = { SystemVolumeRepository(it) }

        fun updateAllWidgets(
            context: Context,
            volumeRepository: VolumeRepository? = null
        ) {
            val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
            val componentName = ComponentName(context, VolumeWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName) ?: return
            if (appWidgetIds.isEmpty()) return

            val repo = volumeRepository ?: repositoryProvider(context)
            val provider = VolumeWidgetProvider()
            for (appWidgetId in appWidgetIds) {
                provider.updateAppWidget(context, appWidgetManager, appWidgetId, repo)
            }
        }
    }
}
