package com.buttonless.app.data.repository

import com.buttonless.app.data.model.RingerMode
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface defining volume actions, state retrieval, and audio observers.
 * Adheres to Dependency Inversion (DIP) and Interface Segregation (ISP) principles.
 */
interface VolumeRepository {
    /**
     * Triggers the native system floating volume slider UI.
     */
    fun showVolumePanel()

    /**
     * Returns the current volume for the specified stream type.
     */
    fun getStreamVolume(streamType: Int): Int

    /**
     * Returns the minimum volume for the specified stream type.
     */
    fun getStreamMinVolume(streamType: Int): Int

    /**
     * Returns the maximum volume for the specified stream type.
     */
    fun getStreamMaxVolume(streamType: Int): Int

    /**
     * Sets the volume level for the specified stream type.
     */
    fun setStreamVolume(streamType: Int, volume: Int)

    /**
     * Checks if the specified stream is currently muted.
     */
    fun isStreamMuted(streamType: Int): Boolean

    /**
     * Toggles mute on the media stream. Returns true if media is now muted, false otherwise.
     */
    fun toggleMuteMedia(): Boolean

    /**
     * Returns current system ringer mode (Normal, Vibrate, Silent).
     */
    fun getRingerMode(): RingerMode

    /**
     * Updates the system ringer mode.
     */
    fun setRingerMode(mode: RingerMode)

    /**
     * Observes real-time volume changes for the specified stream type.
     */
    fun observeVolume(streamType: Int): Flow<Int>

    /**
     * Observes real-time ringer mode changes.
     */
    fun observeRingerMode(): Flow<RingerMode>
}
