package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PunchCutDarkColorScheme = darkColorScheme(
    primary = TangerinePunch,
    onPrimary = OnTangerine,
    primaryContainer = TangerineContainer,
    onPrimaryContainer = TangerineGlow,
    secondary = AcidLime,
    onSecondary = OnAcidLime,
    secondaryContainer = AcidLimeContainer,
    onSecondaryContainer = AcidLime,
    tertiary = CyberCyan,
    onTertiary = ObsidianCanvas,
    tertiaryContainer = CyberCyanContainer,
    onTertiaryContainer = CyberCyan,
    background = ObsidianCanvas,
    onBackground = InkPrimary,
    surface = StudioSlate,
    onSurface = InkPrimary,
    surfaceVariant = StudioCard,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ObsidianCanvas,
    surfaceContainerLow = StudioSlate,
    surfaceContainer = StudioCard,
    surfaceContainerHigh = StudioElevated,
    surfaceContainerHighest = StudioElevated,
    outline = StudioOutline,
    outlineVariant = StudioOutlineSubtle,
    error = AlertRose,
    onError = ObsidianCanvas,
    errorContainer = AlertRoseContainer,
    onErrorContainer = AlertRose
)

val PunchCutShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PunchCutTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PunchCutDarkColorScheme,
        typography = Typography,
        shapes = PunchCutShapes,
        content = content
    )
}
