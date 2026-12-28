package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AureoleDarkColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = OnAmberDark,
    primaryContainer = AmberContainer,
    onPrimaryContainer = OnAmberContainer,
    secondary = EmberSecondary,
    onSecondary = IvoryText,
    secondaryContainer = ObsidianCardHigh,
    onSecondaryContainer = WarmChampagne,
    tertiary = WarmChampagne,
    onTertiary = OnAmberDark,
    background = ObsidianVoid,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = SandText,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardHigh,
    surfaceContainerHighest = StrongBorder,
    outline = StrongBorder,
    outlineVariant = HairlineBorder,
    error = AlertTerracotta,
    onError = OnAmberDark,
    errorContainer = AlertContainer,
    onErrorContainer = AlertTerracotta,
)

private val AureoleShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun AureoleTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AureoleDarkColorScheme,
        typography = AureoleTypography,
        shapes = AureoleShapes,
        content = content,
    )
}
