package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.SessionUiState
import com.example.ui.components.AureoleEmblem
import com.example.ui.components.BandBadge
import com.example.ui.components.formatClock
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.DimAmberIcon
import com.example.ui.theme.DimAmberText
import com.example.ui.theme.DimHudSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureBlack
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PrepSheetScreen(
    state: SessionUiState.Preparing,
    maxTorchIntensity: Float,
    onTorchIntensityChange: (Float) -> Unit,
    onTestPulse: () -> Unit,
    onStartSession: () -> Unit,
    onCancel: () -> Unit,
) {
    BackHandler(onBack = onCancel)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding(),
    ) {
        IconButton(
            onClick = onCancel,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .testTag("prep_back_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BandBadge(text = "${state.program.title} · ${state.durationMinutes} min")

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.prep_title),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (!state.hasTorchHardware) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AmberPrimary.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                        .border(1.dp, AmberPrimary.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = null,
                        tint = AmberPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.prep_no_flash_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberHighlight,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            PrepStepRow(
                icon = Icons.Rounded.Headphones,
                text = stringResource(R.string.prep_check_headphones),
            )
            Spacer(modifier = Modifier.height(12.dp))
            PrepStepRow(
                icon = Icons.Rounded.Bedtime,
                text = stringResource(R.string.prep_check_room),
            )
            Spacer(modifier = Modifier.height(12.dp))
            PrepStepRow(
                icon = Icons.Rounded.RemoveRedEye,
                text = stringResource(R.string.prep_check_distance),
            )

            if (state.hasTorchHardware && state.supportsVariableBrightness) {
                Spacer(modifier = Modifier.height(20.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianCard, RoundedCornerShape(18.dp))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.prep_brightness_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${(maxTorchIntensity * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberHighlight,
                        )
                    }
                    Slider(
                        value = maxTorchIntensity,
                        onValueChange = onTorchIntensityChange,
                        valueRange = 0.25f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = AmberHighlight,
                            activeTrackColor = AmberPrimary,
                            inactiveTrackColor = ObsidianCardHigh,
                        ),
                        modifier = Modifier.testTag("prep_brightness_slider"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (state.hasTorchHardware) {
                OutlinedButton(
                    onClick = onTestPulse,
                    enabled = !state.isTestingPulse,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        AmberPrimary.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("prep_test_pulse_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FlashOn,
                        contentDescription = null,
                        tint = AmberPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = if (state.isTestingPulse) {
                            stringResource(R.string.prep_testing_pulse)
                        } else {
                            stringResource(R.string.prep_test_pulse)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberHighlight,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = onStartSession,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("prep_start_button"),
            ) {
                Text(
                    text = stringResource(R.string.prep_start_session),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Screen fades completely to OLED black during the session. Tap once for dim controls or double-tap to stop.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PrepStepRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianCard, RoundedCornerShape(16.dp))
            .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AmberPrimary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun CountdownScreen(
    state: SessionUiState.Countdown,
    onCancel: () -> Unit,
) {
    BackHandler(onBack = onCancel)

    val infinite = rememberInfiniteTransition(label = "countdown_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.padding(24.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                AureoleEmblem(
                    modifier = Modifier.size(180.dp),
                    pulseScale = pulse,
                )
                Text(
                    text = "${state.secondsLeft}",
                    style = MonoMetricLarge,
                    color = DimAmberText,
                )
            }
            Text(
                text = stringResource(R.string.session_countdown_hint),
                style = MaterialTheme.typography.headlineSmall,
                color = DimAmberText,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(50),
                border = androidx.compose.foundation.BorderStroke(1.dp, DimAmberIcon.copy(alpha = 0.5f)),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("countdown_cancel_button"),
            ) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge,
                    color = DimAmberText,
                )
            }
        }
    }
}

@Composable
fun BlackoutSessionScreen(
    state: SessionUiState.Active,
    droneVolume: Float,
    binauralVolume: Float,
    onWakeHud: () -> Unit,
    onTogglePause: () -> Unit,
    onEndSession: () -> Unit,
    onDroneVolumeChange: (Float) -> Unit,
    onBinauralVolumeChange: (Float) -> Unit,
) {
    // Immediate safety kill-switch on hardware/gesture Back
    BackHandler(onBack = onEndSession)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onWakeHud() },
                    onDoubleTap = { onEndSession() },
                )
            }
            .testTag("blackout_surface"),
    ) {
        AnimatedVisibility(
            visible = state.isHudVisible || state.isPaused,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(500)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DimHudSurface)
                    .safeDrawingPadding()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top ultra-dim session header
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = state.program.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = DimAmberText,
                    )
                    Text(
                        text = if (state.isPaused) {
                            stringResource(R.string.session_paused)
                        } else {
                            state.currentPhaseLabel.uppercase(Locale.US)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = DimAmberIcon,
                    )
                    if (!state.hasTorchHardware) {
                        Text(
                            text = stringResource(R.string.session_audio_only),
                            style = MaterialTheme.typography.labelSmall,
                            color = DimAmberIcon.copy(alpha = 0.85f),
                        )
                    }
                }

                // Center low-luminance timer & live Hz
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.widthIn(max = 420.dp),
                ) {
                    val remaining = (state.totalSeconds - state.elapsedSeconds).coerceAtLeast(0)
                    Text(
                        text = formatClock(remaining),
                        style = MonoMetricLarge,
                        color = DimAmberText,
                    )
                    Text(
                        text = String.format(Locale.US, "%.2f Hz", state.currentHz),
                        style = MaterialTheme.typography.labelMedium,
                        color = DimAmberIcon,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { state.progress },
                        color = DimAmberIcon,
                        trackColor = Color(0xFF1E1811),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Subtle live mix tweak sliders
                    DimMixSlider(
                        label = "Drone",
                        value = droneVolume,
                        onValueChange = onDroneVolumeChange,
                    )
                    DimMixSlider(
                        label = "Binaural Beat",
                        value = binauralVolume,
                        onValueChange = onBinauralVolumeChange,
                    )
                }

                // Bottom ultra-dim controls
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.navigationBarsPadding(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = onTogglePause,
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                DimAmberIcon.copy(alpha = 0.55f),
                            ),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("session_pause_button"),
                        ) {
                            Icon(
                                imageVector = if (state.isPaused) {
                                    Icons.Rounded.PlayArrow
                                } else {
                                    Icons.Rounded.Pause
                                },
                                contentDescription = null,
                                tint = DimAmberText,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = if (state.isPaused) {
                                    stringResource(R.string.session_resume)
                                } else {
                                    stringResource(R.string.session_pause)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = DimAmberText,
                            )
                        }

                        OutlinedButton(
                            onClick = onEndSession,
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                DimAmberIcon.copy(alpha = 0.55f),
                            ),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("session_end_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = null,
                                tint = DimAmberText,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.session_end),
                                style = MaterialTheme.typography.labelLarge,
                                color = DimAmberText,
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.session_hint_tap),
                        style = MaterialTheme.typography.labelSmall,
                        color = DimAmberIcon.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun DimMixSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = DimAmberIcon,
            modifier = Modifier.widthIn(min = 84.dp),
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = DimAmberText,
                activeTrackColor = DimAmberIcon,
                inactiveTrackColor = Color(0xFF1E1811),
            ),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun SessionCompleteScreen(
    state: SessionUiState.Completed,
    onReturnToSanctuary: () -> Unit,
) {
    BackHandler(onBack = onReturnToSanctuary)

    val infinite = rememberInfiniteTransition(label = "complete_breathe")
    val pulse by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "complete_pulse",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A1208), ObsidianVoid, ObsidianVoid),
                ),
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AureoleEmblem(
                modifier = Modifier.size(144.dp),
                pulseScale = pulse,
            )

            Text(
                text = stringResource(R.string.session_complete_title),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(R.string.session_complete_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianCard, RoundedCornerShape(18.dp))
                    .border(1.dp, HairlineBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("JOURNEY", style = MaterialTheme.typography.labelSmall, color = MutedText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.program.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = AmberHighlight,
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("DURATION", style = MaterialTheme.typography.labelSmall, color = MutedText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${state.minutesCompleted} min",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberHighlight,
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("BAND", style = MaterialTheme.typography.labelSmall, color = MutedText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.peakBand.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberHighlight,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onReturnToSanctuary,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("complete_return_button"),
            ) {
                Text(
                    text = stringResource(R.string.session_complete_cta),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
