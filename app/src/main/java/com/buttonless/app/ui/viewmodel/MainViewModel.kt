package com.buttonless.app.ui.viewmodel

import android.media.AudioManager
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.buttonless.app.data.repository.VolumeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing UI state and presentation logic for the Main screen.
 * Does not hold any Context or View references.
 */
class MainViewModel(
    private val volumeRepository: VolumeRepository,
    coroutineScope: CoroutineScope? = null
) : ViewModel() {

    private val scope: CoroutineScope = coroutineScope ?: viewModelScope

    private val _uiState = MutableStateFlow(
        MainUiState(
            isAddTileSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        refreshVolumeState()
        observeVolumeChanges()
    }

    private fun observeVolumeChanges() {
        scope.launch {
            volumeRepository.observeVolume(AudioManager.STREAM_MUSIC)
                .collect { currentVolume ->
                    val max = volumeRepository.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                    _uiState.update {
                        it.copy(
                            mediaVolume = currentVolume,
                            maxMediaVolume = if (max > 0) max else it.maxMediaVolume
                        )
                    }
                }
        }
    }

    fun refreshVolumeState() {
        val current = volumeRepository.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = volumeRepository.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        _uiState.update {
            it.copy(
                mediaVolume = current,
                maxMediaVolume = if (max > 0) max else 15
            )
        }
    }

    fun triggerVolumePanel() {
        volumeRepository.showVolumePanel()
        refreshVolumeState()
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
            volumeRepository: VolumeRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                    return MainViewModel(volumeRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
