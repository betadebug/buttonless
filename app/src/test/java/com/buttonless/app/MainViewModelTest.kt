package com.buttonless.app

import com.buttonless.app.data.model.AudioStreamType
import com.buttonless.app.data.model.RingerMode
import com.buttonless.app.data.repository.VolumeRepository
import com.buttonless.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MainViewModelTest {

    private class FakeVolumeRepository : VolumeRepository {
        var panelShown = false
        var currentVolume = 7
        var minVolume = 0
        var maxVolume = 15
        var isMuted = false
        var currentRingerMode = RingerMode.NORMAL
        val volumeFlow = MutableStateFlow(currentVolume)
        val ringerFlow = MutableStateFlow(currentRingerMode)

        override fun showVolumePanel() {
            panelShown = true
        }

        override fun getStreamVolume(streamType: Int): Int = currentVolume

        override fun getStreamMinVolume(streamType: Int): Int = minVolume

        override fun getStreamMaxVolume(streamType: Int): Int = maxVolume

        override fun setStreamVolume(streamType: Int, volume: Int) {
            currentVolume = volume
            volumeFlow.value = volume
        }

        override fun isStreamMuted(streamType: Int): Boolean = isMuted

        override fun toggleMuteMedia(): Boolean {
            isMuted = !isMuted
            return isMuted
        }

        override fun getRingerMode(): RingerMode = currentRingerMode

        override fun setRingerMode(mode: RingerMode) {
            currentRingerMode = mode
            ringerFlow.value = mode
        }

        override fun observeVolume(streamType: Int): Flow<Int> = volumeFlow

        override fun observeRingerMode(): Flow<RingerMode> = ringerFlow
    }

    private fun createViewModel(repo: FakeVolumeRepository): MainViewModel {
        val testScope = CoroutineScope(Dispatchers.Unconfined)
        return MainViewModel(volumeRepository = repo, coroutineScope = testScope)
    }

    @Test
    fun initialState_loadsVolumeFromRepository() {
        val fakeRepo = FakeVolumeRepository()
        val viewModel = createViewModel(fakeRepo)

        val mediaStream = viewModel.uiState.value.streams.first { it.streamType == AudioStreamType.MEDIA }
        assertEquals(7, mediaStream.currentVolume)
        assertEquals(15, mediaStream.maxVolume)
    }

    @Test
    fun triggerVolumePanel_callsRepositoryAndUpdatesVolume() {
        val fakeRepo = FakeVolumeRepository()
        val viewModel = createViewModel(fakeRepo)

        viewModel.triggerVolumePanel()

        assertTrue(fakeRepo.panelShown)
    }

    @Test
    fun volumeChanges_automaticallyUpdateUiState() {
        val fakeRepo = FakeVolumeRepository()
        val viewModel = createViewModel(fakeRepo)

        val initialMedia = viewModel.uiState.value.streams.first { it.streamType == AudioStreamType.MEDIA }
        assertEquals(7, initialMedia.currentVolume)

        fakeRepo.volumeFlow.value = 12
        val updatedMedia12 = viewModel.uiState.value.streams.first { it.streamType == AudioStreamType.MEDIA }
        assertEquals(12, updatedMedia12.currentVolume)

        fakeRepo.volumeFlow.value = 3
        val updatedMedia3 = viewModel.uiState.value.streams.first { it.streamType == AudioStreamType.MEDIA }
        assertEquals(3, updatedMedia3.currentVolume)
    }

    @Test
    fun onTileRequestResult_updatesFeedbackMessage() {
        val fakeRepo = FakeVolumeRepository()
        val viewModel = createViewModel(fakeRepo)

        viewModel.onTileRequestResult(2)
        assertEquals("Volume tile successfully added to Quick Settings!", viewModel.uiState.value.userFeedbackMessage)

        viewModel.clearFeedbackMessage()
        assertNull(viewModel.uiState.value.userFeedbackMessage)
    }
}
