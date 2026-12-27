package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudioDarkColorScheme = darkColorScheme(
    primary = StudioAccent,
    onPrimary = StudioOnAccent,
    primaryContainer = StudioSurfaceHighest,
    onPrimaryContainer = StudioOnSurface,
    secondary = SwatchSage,
    onSecondary = StudioOnSurface,
    secondaryContainer = StudioSurfaceElevated,
    onSecondaryContainer = StudioOnSurface,
    tertiary = SwatchPlum,
    onTertiary = StudioOnSurface,
    background = StudioBackground,
    onBackground = StudioOnSurface,
    surface = StudioBackground,
    onSurface = StudioOnSurface,
    surfaceVariant = StudioSurface,
    onSurfaceVariant = StudioOnSurfaceMuted,
    surfaceContainerLowest = StudioBackground,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceElevated,
    surfaceContainerHigh = StudioSurfaceHighest,
    outline = StudioOutline,
    outlineVariant = StudioSurfaceHighest,
    error = StudioError,
    onError = StudioOnAccent,
)

private val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun ColorViewerTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = StudioDarkColorScheme,
        typography = Typography,
        shapes = StudioShapes,
        content = content,
    )
}
