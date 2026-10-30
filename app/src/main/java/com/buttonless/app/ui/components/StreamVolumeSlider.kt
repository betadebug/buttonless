package com.buttonless.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buttonless.app.R
import com.buttonless.app.data.model.StreamUiModel

/**
 * Reusable Compose component rendering an audio stream slider with icon, mute toggle, and level indicators.
 */
@Composable
fun StreamVolumeSlider(
    streamModel: StreamUiModel,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.size(36.dp)
                ) {
                    val iconRes = if (streamModel.isMuted) {
                        R.drawable.round_volume_off_24
                    } else {
                        streamModel.streamType.iconRes
                    }
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = stringResource(id = streamModel.streamType.titleRes),
                        tint = if (streamModel.isMuted) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = stringResource(id = streamModel.streamType.titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "${streamModel.currentVolume} / ${streamModel.maxVolume}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Slider(
            value = streamModel.currentVolume.toFloat(),
            onValueChange = { onVolumeChange(it.toInt()) },
            valueRange = streamModel.minVolume.toFloat()..streamModel.maxVolume.toFloat(),
            steps = (streamModel.maxVolume - streamModel.minVolume - 1).coerceAtLeast(0),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        )
    }
}
