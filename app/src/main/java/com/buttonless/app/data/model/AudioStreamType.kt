package com.buttonless.app.data.model

import android.media.AudioManager
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.buttonless.app.R

/**
 * Domain representation of Android audio stream types.
 * Encapsulates the framework stream integer and UI resource representations.
 */
enum class AudioStreamType(
    val streamType: Int,
    @get:StringRes val titleRes: Int,
    @get:DrawableRes val iconRes: Int
) {
    MEDIA(
        streamType = AudioManager.STREAM_MUSIC,
        titleRes = R.string.stream_media,
        iconRes = R.drawable.round_volume_up_24
    ),
    RING(
        streamType = AudioManager.STREAM_RING,
        titleRes = R.string.stream_ring,
        iconRes = R.drawable.round_notifications_24
    ),
    NOTIFICATION(
        streamType = AudioManager.STREAM_NOTIFICATION,
        titleRes = R.string.stream_notification,
        iconRes = R.drawable.round_notifications_active_24
    ),
    ALARM(
        streamType = AudioManager.STREAM_ALARM,
        titleRes = R.string.stream_alarm,
        iconRes = R.drawable.round_alarm_24
    );

    companion object {
        fun fromStreamType(type: Int): AudioStreamType? {
            return entries.firstOrNull { it.streamType == type }
        }
    }
}
