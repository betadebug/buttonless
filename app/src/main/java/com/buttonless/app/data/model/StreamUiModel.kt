package com.buttonless.app.data.model

/**
 * UI presentation model representing the state of an individual audio stream.
 */
data class StreamUiModel(
    val streamType: AudioStreamType,
    val currentVolume: Int,
    val minVolume: Int,
    val maxVolume: Int,
    val isMuted: Boolean = false
)
