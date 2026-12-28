package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.UserPreferences
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardHigh
import com.example.ui.theme.ObsidianVoid
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    hasTorchHardware: Boolean,
    supportsVariableBrightness: Boolean,
    onDroneVolumeChange: (Float) -> Unit,
    onBinauralVolumeChange: (Float) -> Unit,
    onTorchIntensityChange: (Float) -> Unit,
    onHapticsToggle: (Boolean) -> Unit,
    onReviewSafety: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Local session record stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatTile(
                        label = "SESSIONS",
                        value = "${preferences.completedSessionsCount}",
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        label = "TOTAL MIN",
                        value = "${preferences.totalMinutesCompleted}",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Audio Mix Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianCard, RoundedCornerShape(22.dp))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = AmberPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Audio Synthesis Mix",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    LabeledAmberSlider(
                        label = stringResource(R.string.settings_drone_level),
                        value = preferences.droneVolume,
                        valueRange = 0f..1f,
                        onValueChange = onDroneVolumeChange,
                        testTag = "settings_drone_slider",
                    )

                    LabeledAmberSlider(
                        label = stringResource(R.string.settings_binaural_level),
                        value = preferences.binauralVolume,
                        valueRange = 0f..1f,
                        onValueChange = onBinauralVolumeChange,
                        testTag = "settings_binaural_slider",
                    )
                }
            }

            // Torch Hardware & Intensity Ceiling Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianCard, RoundedCornerShape(22.dp))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlashOn,
                            contentDescription = null,
                            tint = AmberPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Flashlight Output",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    val statusText = when {
                        !hasTorchHardware -> "No rear LED flash detected on this device. Audio entrainment operates normally."
                        supportsVariableBrightness -> "Variable LED brightness control supported on this device."
                        else -> "Standard on/off LED detected. Softening is achieved by adjusting pulse duty cycle and distance."
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText,
                    )

                    if (hasTorchHardware && supportsVariableBrightness) {
                        LabeledAmberSlider(
                            label = stringResource(R.string.settings_torch_ceiling),
                            value = preferences.maxTorchIntensity,
                            valueRange = 0.25f..1f,
                            onValueChange = onTorchIntensityChange,
                            testTag = "settings_torch_slider",
                        )
                    }
                }
            }

            // Haptics toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianCard, RoundedCornerShape(20.dp))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        tint = AmberPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_haptics),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Single soft pulse when session starts and completes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText,
                        )
                    }
                    Switch(
                        checked = preferences.hapticsEnabled,
                        onCheckedChange = onHapticsToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = AmberPrimary,
                            uncheckedThumbColor = MutedText,
                            uncheckedTrackColor = ObsidianCardHigh,
                        ),
                        modifier = Modifier.testTag("settings_haptics_switch"),
                    )
                }
            }

            // Safety screening review row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianCard)
                        .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
                        .clickable(onClick = onReviewSafety)
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                        .testTag("settings_review_safety_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = AmberPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.settings_review_safety),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open safety screening",
                        tint = MutedText,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "All preferences stay strictly on this device. No account or cloud connection required.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(ObsidianCard, RoundedCornerShape(20.dp))
            .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedText,
        )
        Text(
            text = value,
            style = MonoMetricMedium,
            color = AmberHighlight,
        )
    }
}

@Composable
private fun LabeledAmberSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = AmberHighlight,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = AmberHighlight,
                activeTrackColor = AmberPrimary,
                inactiveTrackColor = ObsidianCardHigh,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}
