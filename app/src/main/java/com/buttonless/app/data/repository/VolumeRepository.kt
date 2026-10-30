package com.buttonless.app.data.repository

import kotlinx.coroutines.flow.Flow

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

    /**
     * Observes real-time volume changes for the specified stream type.
     */
    fun observeVolume(streamType: Int): Flow<Int>
}
