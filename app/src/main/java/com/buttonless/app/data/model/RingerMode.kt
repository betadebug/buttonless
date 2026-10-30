package com.buttonless.app.data.model

import android.media.AudioManager
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.buttonless.app.R

/**
 * Domain representation of Android ringer modes.
 */
enum class RingerMode(
    val modeInt: Int,
    @get:StringRes val titleRes: Int,
    @get:DrawableRes val iconRes: Int
) {
    NORMAL(
        modeInt = AudioManager.RINGER_MODE_NORMAL,
        titleRes = R.string.ringer_mode_normal,
        iconRes = R.drawable.round_notifications_24
    ),
    VIBRATE(
        modeInt = AudioManager.RINGER_MODE_VIBRATE,
        titleRes = R.string.ringer_mode_vibrate,
        iconRes = R.drawable.round_vibration_24
    ),
    SILENT(
        modeInt = AudioManager.RINGER_MODE_SILENT,
        titleRes = R.string.ringer_mode_silent,
        iconRes = R.drawable.round_notifications_off_24
    );

    companion object {
        fun fromModeInt(mode: Int): RingerMode {
            return entries.firstOrNull { it.modeInt == mode } ?: NORMAL
        }
    }
}
