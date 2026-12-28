package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.model.EntrainmentProgram
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.EmberSecondary
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianCardHigh
import java.util.Locale

@Composable
fun ArtworkImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else {
        null
    }
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun AureoleEmblem(
    modifier: Modifier = Modifier,
    pulseScale: Float = 1f,
) {
    val amber = MaterialTheme.colorScheme.primary
    val highlight = AmberHighlight
    val ember = EmberSecondary

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = size.minDimension * 0.36f * pulseScale.coerceIn(0.85f, 1.15f)

        // Soft ambient radial glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    amber.copy(alpha = 0.24f),
                    ember.copy(alpha = 0.08f),
                    Color.Transparent,
                ),
                center = center,
                radius = size.minDimension * 0.5f,
            ),
            radius = size.minDimension * 0.5f,
            center = center,
        )

        // Outer fine ring
        drawCircle(
            color = amber.copy(alpha = 0.30f),
            radius = baseRadius * 1.18f,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )

        // Primary luminous ring
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(ember, amber, highlight, amber, ember),
                center = center,
            ),
            radius = baseRadius,
            center = center,
            style = Stroke(width = 4.dp.toPx()),
        )

        // Inner crescent solar arc
        val innerR = baseRadius * 0.56f
        drawArc(
            color = highlight.copy(alpha = 0.92f),
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(center.x - innerR, center.y - innerR),
            size = androidx.compose.ui.geometry.Size(innerR * 2f, innerR * 2f),
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
fun BandBadge(
    text: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    Box(
        modifier = modifier
            .background(
                color = accentColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50),
            )
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.32f),
                shape = RoundedCornerShape(50),
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text.uppercase(Locale.US),
            style = MaterialTheme.typography.labelSmall,
            color = AmberHighlight,
        )
    }
}

@Composable
fun MiniFrequencyCurve(
    program: EntrainmentProgram,
    modifier: Modifier = Modifier,
    strokeColor: Color = AmberPrimary,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val maxHz = 16f
        val samples = 48
        val path = Path()
        val fillPath = Path()

        for (i in 0..samples) {
            val t = i / samples.toFloat()
            val hz = program.sampleAt(t).hz
            val x = t * w
            val y = h - (hz / maxHz).coerceIn(0.05f, 0.95f) * (h * 0.85f) - h * 0.08f
            if (i == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(w, h)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(strokeColor.copy(alpha = 0.25f), Color.Transparent),
            ),
        )
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
fun FrequencyCurveChart(
    program: EntrainmentProgram,
    durationMinutes: Int,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 180.dp,
) {
    val amber = MaterialTheme.colorScheme.primary
    val highlight = AmberHighlight
    val gridColor = HairlineBorder
    val safetyLineColor = MaterialTheme.colorScheme.error.copy(alpha = 0.55f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianCardHigh.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "15 Hz Safety Cap",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
            )
            Text(
                text = program.freqRangeLabel,
                style = MaterialTheme.typography.labelMedium,
                color = highlight,
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .padding(top = 10.dp, bottom = 6.dp),
        ) {
            val w = size.width
            val h = size.height
            val maxHz = 16.5f
            val padTop = 8.dp.toPx()
            val padBottom = 10.dp.toPx()
            val plotH = h - padTop - padBottom

            fun yForHz(hz: Float): Float = padTop + (1f - (hz / maxHz).coerceIn(0f, 1f)) * plotH

            // Horizontal band guides (4 Hz, 8 Hz, 12 Hz)
            listOf(4f, 8f, 12f).forEach { hz ->
                val y = yForHz(hz)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            // 15 Hz safety ceiling dashed line
            val safetyY = yForHz(15f)
            drawLine(
                color = safetyLineColor,
                start = Offset(0f, safetyY),
                end = Offset(w, safetyY),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
            )

            // Phase segment dividers
            var acc = 0f
            program.phases.dropLast(1).forEach { seg ->
                acc += seg.durationFraction
                val x = acc * w
                drawLine(
                    color = gridColor.copy(alpha = 0.7f),
                    start = Offset(x, padTop),
                    end = Offset(x, h - padBottom),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            // Main frequency trajectory curve
            val steps = 120
            val linePath = Path()
            val fillPath = Path()
            for (i in 0..steps) {
                val t = i / steps.toFloat()
                val sample = program.sampleAt(t)
                val x = t * w
                val y = yForHz(sample.hz)
                if (i == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, h - padBottom)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(w, h - padBottom)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        amber.copy(alpha = 0.30f),
                        amber.copy(alpha = 0.04f),
                    ),
                ),
            )
            // Soft outer glow stroke
            drawPath(
                path = linePath,
                color = amber.copy(alpha = 0.25f),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
            )
            // Crisp amber curve stroke
            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(
                    colors = listOf(EmberSecondary, amber, highlight, amber),
                ),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
            )

            // Start and end glowing nodes
            val startY = yForHz(program.sampleAt(0f).hz)
            val endY = yForHz(program.sampleAt(1f).hz)
            drawCircle(color = highlight, radius = 4.dp.toPx(), center = Offset(4.dp.toPx(), startY))
            drawCircle(color = amber, radius = 4.dp.toPx(), center = Offset(w - 4.dp.toPx(), endY))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = "0:00", style = MaterialTheme.typography.labelSmall, color = MutedText)
            Text(
                text = "${durationMinutes / 2}:00",
                style = MaterialTheme.typography.labelSmall,
                color = MutedText,
            )
            Text(
                text = "$durationMinutes:00",
                style = MaterialTheme.typography.labelSmall,
                color = MutedText,
            )
        }
    }
}

fun formatClock(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%d:%02d", mins, secs)
}
