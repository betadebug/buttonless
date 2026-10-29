package com.buttonless.app.ui.viewmodel

/**
 * UI State for the Main Screen adhering to unidirectional data flow.
 */
data class MainUiState(
    val mediaVolume: Int = 0,
    val maxMediaVolume: Int = 100,
    val isAddTileSupported: Boolean = false,
    val userFeedbackMessage: String? = null
)
