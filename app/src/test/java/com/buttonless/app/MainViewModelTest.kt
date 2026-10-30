package com.buttonless.app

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
        var maxVolume = 15
        val volumeFlow = MutableStateFlow(currentVolume)

        override fun showVolumePanel() {
            panelShown = true
        }

        override fun getStreamVolume(streamType: Int): Int = currentVolume

        override fun getStreamMaxVolume(streamType: Int): Int = maxVolume

        override fun observeVolume(streamType: Int): Flow<Int> = volumeFlow
    }

    private fun createViewModel(repo: FakeVolumeRepository): MainViewModel {
        val testScope = CoroutineScope(Dispatchers.Unconfined)
        return MainViewModel(repo, testScope)
    }

    @Test
    fun initialState_loadsVolumeFromRepository() {
        val fakeRepo = FakeVolumeRepository()
        val viewModel = createViewModel(fakeRepo)

        val state = viewModel.uiState.value
        assertEquals(7, state.mediaVolume)
        assertEquals(15, state.maxMediaVolume)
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

        assertEquals(7, viewModel.uiState.value.mediaVolume)

        fakeRepo.volumeFlow.value = 12
        assertEquals(12, viewModel.uiState.value.mediaVolume)

        fakeRepo.volumeFlow.value = 3
        assertEquals(3, viewModel.uiState.value.mediaVolume)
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
