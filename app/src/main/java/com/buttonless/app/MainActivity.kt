package com.buttonless.app

import android.app.StatusBarManager
import android.content.ComponentName
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.buttonless.app.data.model.AudioStreamType
import com.buttonless.app.data.model.RingerMode
import com.buttonless.app.data.repository.SystemVolumeRepository
import com.buttonless.app.haptics.SystemHapticsManager
import com.buttonless.app.service.VolumeTileService
import com.buttonless.app.ui.components.RingerModeSelector
import com.buttonless.app.ui.components.StreamVolumeSlider
import com.buttonless.app.ui.theme.ButtonlessTheme
import com.buttonless.app.ui.viewmodel.MainUiState
import com.buttonless.app.ui.viewmodel.MainViewModel
import com.buttonless.app.widget.VolumeWidgetProvider

/**
 * Main Activity serving as the View layer in the MVVM architecture.
 * Manages UI rendering and delegates events to [MainViewModel].
 */
class MainActivity : ComponentActivity() {

    private val volumeRepository by lazy {
        SystemVolumeRepository(applicationContext)
    }

    private val hapticsManager by lazy {
        SystemHapticsManager(applicationContext)
    }

    private val viewModel: MainViewModel by viewModels {
        MainViewModel.provideFactory(volumeRepository, hapticsManager)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ButtonlessTheme {
                val uiState by viewModel.uiState.collectAsState()
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(uiState.userFeedbackMessage) {
                    uiState.userFeedbackMessage?.let { message ->
                        snackbarHostState.showSnackbar(message)
                        viewModel.clearFeedbackMessage()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    MainScreen(
                        uiState = uiState,
                        onVolumeChange = { stream, vol ->
                            viewModel.onVolumeChange(stream, vol)
                            VolumeWidgetProvider.updateAllWidgets(applicationContext)
                        },
                        onToggleMute = { stream ->
                            viewModel.onToggleMute(stream)
                            VolumeWidgetProvider.updateAllWidgets(applicationContext)
                        },
                        onRingerModeSelected = { mode -> viewModel.onRingerModeSelected(mode) },
                        onToggleHaptics = { viewModel.toggleHaptics() },
                        onOpenVolumePanel = { viewModel.triggerVolumePanel() },
                        onRequestAddTile = { requestAddQuickSettingTile() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshState()
    }

    private fun requestAddQuickSettingTile() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusBarManager = getSystemService(StatusBarManager::class.java)
            val componentName = ComponentName(this, VolumeTileService::class.java)
            statusBarManager?.requestAddTileService(
                componentName,
                getString(R.string.volume_tile_label),
                Icon.createWithResource(this, R.drawable.round_volume_up_24),
                mainExecutor
            ) { resultCode ->
                viewModel.onTileRequestResult(resultCode)
            }
        }
    }
}

@Composable
fun MainScreen(
    uiState: MainUiState,
    onVolumeChange: (AudioStreamType, Int) -> Unit,
    onToggleMute: (AudioStreamType) -> Unit,
    onRingerModeSelected: (RingerMode) -> Unit,
    onToggleHaptics: () -> Unit,
    onOpenVolumePanel: () -> Unit,
    onRequestAddTile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                painter = painterResource(id = R.drawable.round_volume_up_24),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(id = R.string.dashboard_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(id = R.string.dashboard_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Multi-Stream Volume Card
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(id = R.string.volume_card_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                uiState.streams.forEachIndexed { index, streamModel ->
                    StreamVolumeSlider(
                        streamModel = streamModel,
                        onVolumeChange = { newVol -> onVolumeChange(streamModel.streamType, newVol) },
                        onToggleMute = { onToggleMute(streamModel.streamType) }
                    )
                    if (index < uiState.streams.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        // Ringer Mode Card
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                RingerModeSelector(
                    currentMode = uiState.ringerMode,
                    onModeSelected = onRingerModeSelected
                )
            }
        }

        // Haptic Feedback Settings Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.haptics_setting_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(id = R.string.haptics_setting_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = uiState.isHapticsEnabled,
                    onCheckedChange = { onToggleHaptics() }
                )
            }
        }

        // Action Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (uiState.isAddTileSupported) {
                Button(
                    onClick = onRequestAddTile,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.round_volume_up_24),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(id = R.string.action_add_tile))
                }
            }

            FilledTonalButton(
                onClick = onOpenVolumePanel,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(id = R.string.action_test_panel))
            }
        }

        // Setup & Usage Instructions Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.how_to_use_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (uiState.isAddTileSupported) {
                    Text(
                        text = stringResource(id = R.string.android_13_instructions_title),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(id = R.string.android_13_instructions_desc),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Text(
                    text = stringResource(id = R.string.below_android_13_instructions_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(id = R.string.instruction_step_1),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = stringResource(id = R.string.instruction_step_2),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = stringResource(id = R.string.instruction_step_3),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = stringResource(id = R.string.instruction_step_4),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = stringResource(id = R.string.instruction_step_5),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
