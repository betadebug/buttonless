package com.buttonless.app.data.repository

/**
 * Repository interface defining volume actions and state retrieval.
 * Adheres to Dependency Inversion and Single Responsibility principles.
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
     * Returns the maximum volume for the specified stream type.
     */
    fun getStreamMaxVolume(streamType: Int): Int
}
