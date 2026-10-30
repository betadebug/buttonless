package com.buttonless.app.ui.viewmodel

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.buttonless.app.data.model.AudioStreamType
import com.buttonless.app.data.model.RingerMode
import com.buttonless.app.data.model.StreamUiModel
import com.buttonless.app.data.repository.VolumeRepository
import com.buttonless.app.haptics.HapticsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing UI state and presentation logic for the Main screen.
 * Handles audio streams, ringer modes, and haptic coordination without Context leaks.
 */
class MainViewModel(
    private val volumeRepository: VolumeRepository,
    private val hapticsManager: HapticsManager? = null,
    coroutineScope: CoroutineScope? = null
) : ViewModel() {

    private val scope: CoroutineScope = coroutineScope ?: viewModelScope

    private val _uiState = MutableStateFlow(
        MainUiState(
            isAddTileSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
            ringerMode = volumeRepository.getRingerMode(),
            streams = initialStreamStates()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        observeAllStreams()
        observeRingerMode()
    }

    private fun initialStreamStates(): List<StreamUiModel> {
        return AudioStreamType.entries.map { streamType ->
            val current = volumeRepository.getStreamVolume(streamType.streamType)
            val min = volumeRepository.getStreamMinVolume(streamType.streamType)
            val max = volumeRepository.getStreamMaxVolume(streamType.streamType).coerceAtLeast(min + 1)
            val isMuted = volumeRepository.isStreamMuted(streamType.streamType) || current <= min
            StreamUiModel(
                streamType = streamType,
                currentVolume = current,
                minVolume = min,
                maxVolume = max,
                isMuted = isMuted
            )
        }
    }

    private fun observeAllStreams() {
        AudioStreamType.entries.forEach { streamType ->
            scope.launch {
                volumeRepository.observeVolume(streamType.streamType).collect { volume ->
                    val min = volumeRepository.getStreamMinVolume(streamType.streamType)
                    val max = volumeRepository.getStreamMaxVolume(streamType.streamType).coerceAtLeast(min + 1)
                    val isMuted = volumeRepository.isStreamMuted(streamType.streamType) || volume <= min

                    _uiState.update { state ->
                        val updatedList = state.streams.map { item ->
                            if (item.streamType == streamType) {
                                item.copy(
                                    currentVolume = volume,
                                    minVolume = min,
                                    maxVolume = max,
                                    isMuted = isMuted
                                )
                            } else {
                                item
                            }
                        }
                        state.copy(streams = updatedList)
                    }
                }
            }
        }
    }

    private fun observeRingerMode() {
        scope.launch {
            volumeRepository.observeRingerMode().collect { mode ->
                _uiState.update { it.copy(ringerMode = mode) }
            }
        }
    }

    fun onVolumeChange(streamType: AudioStreamType, newVolume: Int) {
        val model = _uiState.value.streams.firstOrNull { it.streamType == streamType } ?: return
        val clamped = newVolume.coerceIn(model.minVolume, model.maxVolume)

        if (clamped != model.currentVolume) {
            volumeRepository.setStreamVolume(streamType.streamType, clamped)

            if (_uiState.value.isHapticsEnabled) {
                if (clamped == model.minVolume || clamped == model.maxVolume) {
                    hapticsManager?.performLimit()
                } else {
                    hapticsManager?.performTick()
                }
            }
        }
    }

    fun onToggleMute(streamType: AudioStreamType) {
        val model = _uiState.value.streams.firstOrNull { it.streamType == streamType } ?: return
        if (_uiState.value.isHapticsEnabled) {
            hapticsManager?.performClick()
        }

        if (streamType == AudioStreamType.MEDIA) {
            volumeRepository.toggleMuteMedia()
        } else {
            if (model.isMuted) {
                // Unmute: set to middle volume
                val defaultTarget = (model.maxVolume / 2).coerceAtLeast(model.minVolume + 1)
                volumeRepository.setStreamVolume(streamType.streamType, defaultTarget)
            } else {
                // Mute
                volumeRepository.setStreamVolume(streamType.streamType, model.minVolume)
            }
        }
    }

    fun onRingerModeSelected(mode: RingerMode) {
        if (_uiState.value.isHapticsEnabled) {
            hapticsManager?.performClick()
        }
        volumeRepository.setRingerMode(mode)
        _uiState.update { it.copy(ringerMode = mode) }
    }

    fun toggleHaptics() {
        val newSetting = !_uiState.value.isHapticsEnabled
        _uiState.update { it.copy(isHapticsEnabled = newSetting) }
        if (newSetting) {
            hapticsManager?.performClick()
        }
    }

    fun triggerVolumePanel() {
        if (_uiState.value.isHapticsEnabled) {
            hapticsManager?.performClick()
        }
        volumeRepository.showVolumePanel()
    }

    fun refreshState() {
        _uiState.update {
            it.copy(
                ringerMode = volumeRepository.getRingerMode(),
                streams = initialStreamStates()
            )
        }
    }

    fun onTileRequestResult(resultCode: Int) {
        val message = when (resultCode) {
            1 -> "The Volume tile is already present in your Quick Settings."
            2 -> "Volume tile successfully added to Quick Settings!"
            else -> "Tile request processed."
        }
        _uiState.update { it.copy(userFeedbackMessage = message) }
    }

    fun clearFeedbackMessage() {
        _uiState.update { it.copy(userFeedbackMessage = null) }
    }

    companion object {
        fun provideFactory(
            volumeRepository: VolumeRepository,
            hapticsManager: HapticsManager? = null
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                    return MainViewModel(volumeRepository, hapticsManager) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
