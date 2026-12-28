package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AlertContainer
import com.example.ui.theme.AlertTerracotta
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.EmberSecondary
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianVoid

@Composable
fun ScienceScreen(modifier: Modifier = Modifier) {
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
                        text = stringResource(R.string.science_title),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.science_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Photic Driving Mechanism
            item {
                ScienceCard(
                    icon = Icons.Rounded.WbSunny,
                    title = "Photic Driving & Closed-Eye Visuals",
                    body = "When warm rhythmic light pulses against closed eyelids, synchronized neural signals travel directly down the optic nerve to the visual cortex. Through the frequency-following response, large ensembles of neurons align with the pulse cadence, often producing calm geometric imagery (Klüver forms) and deep inward focus.",
                )
            }

            // Brainwave Spectrum + Excluded High-Risk Band
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianCard, RoundedCornerShape(22.dp))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Frequency Bands & Safety Boundary",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    // Visual spectrum bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(50)),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(4f)
                                .fillMaxSize()
                                .background(EmberSecondary.copy(alpha = 0.7f)),
                        )
                        Box(
                            modifier = Modifier
                                .weight(4f)
                                .fillMaxSize()
                                .background(AmberPrimary.copy(alpha = 0.85f)),
                        )
                        Box(
                            modifier = Modifier
                                .weight(4f)
                                .fillMaxSize()
                                .background(AmberHighlight),
                        )
                        Box(
                            modifier = Modifier
                                .weight(2.5f)
                                .fillMaxSize()
                                .background(Color(0xFFD9C3A3)),
                        )
                        Box(
                            modifier = Modifier
                                .weight(6f)
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(AlertTerracotta.copy(alpha = 0.7f), AlertContainer),
                                    ),
                                ),
                        )
                    }

                    BandLegendRow("Delta", "0.5–4 Hz", "Deep restorative sleep & physical calm")
                    BandLegendRow("Theta", "4–8 Hz", "Hypnagogic imagery & inward stillness")
                    BandLegendRow("Alpha", "8–12 Hz", "Peak closed-eye visuals & flow state")
                    BandLegendRow("Low SMR", "12–14.5 Hz", "Poised alertness without overstimulation")

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AlertContainer, RoundedCornerShape(12.dp))
                            .border(1.dp, AlertTerracotta.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = AlertTerracotta,
                            modifier = Modifier.size(18.dp),
                        )
                        Column {
                            Text(
                                text = "15–25 Hz Excluded",
                                style = MaterialTheme.typography.titleSmall,
                                color = AlertTerracotta,
                            )
                            Text(
                                text = "Clinical photic stimulation research clusters peak photosensitive risk between 15 and 25 Hz. Every Aureole program stays strictly below 14.5 Hz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Binaural acoustics explainer
            item {
                ScienceCard(
                    icon = Icons.Rounded.Headphones,
                    title = "Synchronized Binaural Acoustics",
                    body = "Aureole synthesizes stereo sine tones in real time: for a 10 Hz alpha session centered at 108 Hz, your left ear receives 103 Hz while your right receives 113 Hz. Your auditory brainstem perceives the smooth 10 Hz interference pulse, locked precisely to the flashlight rhythm on one unified clock and cushioned inside warm harmonic drones.",
                )
            }

            // Safe practice guide
            item {
                ScienceCard(
                    icon = Icons.Rounded.RemoveRedEye,
                    title = "Safe Closed-Eyelid Practice",
                    body = "Always practice seated or lying comfortably in a dim room with stereo headphones. Keep both eyes gently closed and hold the rear LED 15–25 cm away so the light diffuses evenly across your eyelids. Never stare directly into the LED. Tap once during blackout mode to wake controls, or double-tap / press Back to stop instantly.",
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ScienceCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianCard, RoundedCornerShape(22.dp))
            .border(1.dp, HairlineBorder, RoundedCornerShape(22.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AmberPrimary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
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
private fun BandLegendRow(name: String, hz: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MutedText,
            )
        }
        Text(
            text = hz,
            style = MaterialTheme.typography.labelMedium,
            color = AmberHighlight,
        )
    }
}
