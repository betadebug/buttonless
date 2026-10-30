package com.buttonless.app.ui.viewmodel

import com.buttonless.app.data.model.RingerMode
import com.buttonless.app.data.model.StreamUiModel

/**
 * Immutable UI State for the Main Screen adhering to unidirectional data flow.
 */
data class MainUiState(
    val streams: List<StreamUiModel> = emptyList(),
    val ringerMode: RingerMode = RingerMode.NORMAL,
    val isAddTileSupported: Boolean = false,
    val isHapticsEnabled: Boolean = true,
    val userFeedbackMessage: String? = null
)
