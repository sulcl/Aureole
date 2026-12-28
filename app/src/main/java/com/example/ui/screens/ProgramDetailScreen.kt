package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.EntrainmentProgram
import com.example.domain.model.PhaseSegment
import com.example.ui.components.ArtworkImage
import com.example.ui.components.BandBadge
import com.example.ui.components.FrequencyCurveChart
import com.example.ui.components.formatClock
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import java.util.Locale

@Composable
fun ProgramDetailScreen(
    program: EntrainmentProgram,
    selectedDurationMinutes: Int,
    onSelectDuration: (Int) -> Unit,
    onBack: () -> Unit,
    onPrepareSession: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 120.dp),
        ) {
            // Hero artwork header with back button
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 11f),
                ) {
                    ArtworkImage(
                        resId = program.artworkRes,
                        contentDescription = program.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x99090807),
                                        Color(0x33090807),
                                        ObsidianVoid,
                                    ),
                                ),
                            ),
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(12.dp)
                            .background(Color(0xAA141210), CircleShape)
                            .border(1.dp, HairlineBorder, CircleShape)
                            .testTag("detail_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Sanctuary",
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 22.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            BandBadge(text = program.band.displayName)
                            Text(
                                text = program.band.hzLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberHighlight,
                            )
                        }
                        Text(
                            text = program.title,
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = program.subtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Text(
                        text = program.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.92f),
                    )

                    // Duration selector pills
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.detail_select_duration),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            program.durationOptionsMinutes.forEach { mins ->
                                val selected = mins == selectedDurationMinutes
                                Surface(
                                    onClick = { onSelectDuration(mins) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) AmberPrimary else ObsidianCard,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (selected) AmberPrimary else HairlineBorder,
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("duration_option_${mins}m"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 22.dp),
                                    ) {
                                        Text(
                                            text = "$mins min",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Frequency Arc Chart
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.detail_frequency_arc),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        FrequencyCurveChart(
                            program = program,
                            durationMinutes = selectedDurationMinutes,
                        )
                    }

                    // Neuroscience + Acoustic info cards
                    InfoCard(
                        icon = Icons.Rounded.Psychology,
                        heading = stringResource(R.string.detail_science_heading),
                        body = program.scienceNote,
                    )
                    InfoCard(
                        icon = Icons.Rounded.GraphicEq,
                        heading = stringResource(R.string.detail_soundscape_heading),
                        body = "${program.droneFlavorLabel} paired with live stereo binaural beats dynamically tracking ${program.freqRangeLabel}. Headphones are required for the binaural effect.",
                    )

                    Text(
                        text = stringResource(R.string.detail_phases_heading),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            // Phase timeline breakdown
            val totalSeconds = selectedDurationMinutes * 60
            itemsIndexed(program.phases) { index, segment ->
                val segSeconds = (segment.durationFraction * totalSeconds).toInt().coerceAtLeast(10)
                PhaseRow(
                    index = index + 1,
                    segment = segment,
                    durationLabel = formatClock(segSeconds),
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 5.dp),
                )
            }
        }

        // Bottom CTA dock with translucent obsidian fade
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, ObsidianVoid, ObsidianVoid),
                    ),
                )
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Button(
                onClick = onPrepareSession,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .height(56.dp)
                    .testTag("prepare_session_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.FlashOn,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "${stringResource(R.string.detail_begin_ritual)} · $selectedDurationMinutes min",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun InfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    heading: String,
    body: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianCard, RoundedCornerShape(18.dp))
            .border(1.dp, HairlineBorder, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AmberPrimary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = heading,
                style = MaterialTheme.typography.titleSmall,
                color = AmberHighlight,
            )
        }
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PhaseRow(
    index: Int,
    segment: PhaseSegment,
    durationLabel: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianSurface, RoundedCornerShape(16.dp))
            .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(AmberPrimary.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$index",
                style = MaterialTheme.typography.labelMedium,
                color = AmberHighlight,
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = segment.label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (segment.cueNote.isNotBlank()) {
                Text(
                    text = segment.cueNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText,
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            val rangeStr = if (segment.startHz == segment.endHz) {
                String.format(Locale.US, "%.2g Hz", segment.startHz)
            } else {
                String.format(Locale.US, "%.1f→%.1f Hz", segment.startHz, segment.endHz)
            }
            Text(
                text = rangeStr,
                style = MaterialTheme.typography.labelMedium,
                color = AmberHighlight,
            )
            Text(
                text = durationLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MutedText,
            )
        }
    }
}
