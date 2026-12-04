package com.example.fitquest.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// One fixed dark scheme. Dynamic (wallpaper) color is off on purpose, so the
// app looks the same on every phone.
private val FitQuestColorScheme = darkColorScheme(
    primary = SecondaryColor,
    onPrimary = White,
    primaryContainer = AccentDim,
    onPrimaryContainer = White,
    secondary = AccentColor,
    onSecondary = PrimaryColor,
    tertiary = GoldColor,
    onTertiary = PrimaryColor,
    background = PrimaryColor,
    onBackground = TertiaryColor,
    surface = CardBackground,
    onSurface = TertiaryColor,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = CardBackground,
    surfaceContainerHigh = SurfaceRaised,
    surfaceContainerHighest = SurfaceHigh,
    surfaceContainerLow = DarkSurface,
    surfaceContainerLowest = PrimaryColor,
    outline = SurfaceHigh,
    outlineVariant = DividerColor,
    error = ErrorColor,
    onError = PrimaryColor,
    scrim = PrimaryColor
)

private val FitQuestShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FitQuestTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = true,
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FitQuestColorScheme,
        typography = FitQuestTypography,
        shapes = FitQuestShapes,
        content = content
    )
}
