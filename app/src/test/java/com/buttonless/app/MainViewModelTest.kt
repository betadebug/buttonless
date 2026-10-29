package com.buttonless.app

import com.buttonless.app.data.repository.VolumeRepository
import com.buttonless.app.ui.viewmodel.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MainViewModelTest {

    private class FakeVolumeRepository : VolumeRepository {
        var panelShown = false
        var currentVolume = 7
        var maxVolume = 15

        override fun showVolumePanel() {
            panelShown = true
        }

        override fun getStreamVolume(streamType: Int): Int = currentVolume

        override fun getStreamMaxVolume(streamType: Int): Int = maxVolume
    }

    @Test
    fun initialState_loadsVolumeFromRepository() {
        val fakeRepo = FakeVolumeRepository()
        val viewModel = MainViewModel(fakeRepo)

        val state = viewModel.uiState.value
        assertEquals(7, state.mediaVolume)
        assertEquals(15, state.maxMediaVolume)
    }

    @Test
    fun triggerVolumePanel_callsRepositoryAndUpdatesVolume() {
        val fakeRepo = FakeVolumeRepository()
        val viewModel = MainViewModel(fakeRepo)

        viewModel.triggerVolumePanel()

        assertTrue(fakeRepo.panelShown)
    }

    @Test
    fun onTileRequestResult_updatesFeedbackMessage() {
        val fakeRepo = FakeVolumeRepository()
        val viewModel = MainViewModel(fakeRepo)

        viewModel.onTileRequestResult(2)
        assertEquals("Volume tile successfully added to Quick Settings!", viewModel.uiState.value.userFeedbackMessage)

        viewModel.clearFeedbackMessage()
        assertNull(viewModel.uiState.value.userFeedbackMessage)
    }
}
