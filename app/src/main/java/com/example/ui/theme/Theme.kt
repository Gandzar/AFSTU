package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KruzenDarkColorScheme = darkColorScheme(
    primary = KruzenLavender,
    onPrimary = KruzenOnLavender,
    primaryContainer = KruzenLavenderContainer,
    onPrimaryContainer = KruzenOnLavenderContainer,
    secondary = KruzenMint,
    onSecondary = KruzenOnMint,
    secondaryContainer = KruzenMintContainer,
    onSecondaryContainer = KruzenMint,
    tertiary = KruzenAmber,
    onTertiary = KruzenOnLavender,
    tertiaryContainer = KruzenAmberContainer,
    onTertiaryContainer = KruzenAmber,
    background = KruzenBg,
    onBackground = KruzenTextPrimary,
    surface = KruzenSurface,
    onSurface = KruzenTextPrimary,
    surfaceVariant = KruzenSurfaceElevated,
    onSurfaceVariant = KruzenTextSecondary,
    surfaceContainerLowest = KruzenBg,
    surfaceContainerLow = KruzenSurface,
    surfaceContainer = KruzenSurfaceElevated,
    surfaceContainerHigh = KruzenSurfaceHigh,
    surfaceContainerHighest = KruzenSurfaceHigh,
    outline = KruzenHairlineStrong,
    outlineVariant = KruzenHairline,
    error = KruzenError,
    onError = KruzenOnLavender,
    errorContainer = KruzenErrorContainer,
    onErrorContainer = KruzenOnErrorContainer
)

val KruzenShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun KruzenStudioTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KruzenDarkColorScheme,
        typography = KruzenTypography,
        shapes = KruzenShapes,
        content = content
    )
}
