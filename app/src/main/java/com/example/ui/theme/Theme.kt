package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudioColorScheme = darkColorScheme(
    primary = StudioGold,
    onPrimary = StudioGoldInk,
    primaryContainer = StudioPanelAlt,
    onPrimaryContainer = StudioText,
    secondary = FlexTeks,
    onSecondary = StudioGoldInk,
    secondaryContainer = StudioPanel,
    onSecondaryContainer = StudioText,
    tertiary = FlexMedia,
    onTertiary = StudioText,
    background = StudioBg,
    onBackground = StudioText,
    surface = StudioPanel,
    onSurface = StudioText,
    surfaceVariant = StudioField,
    onSurfaceVariant = StudioMuted,
    outline = StudioLine,
    error = StudioBad,
    onError = StudioText
)

private val StudioShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioColorScheme,
        typography = Typography,
        shapes = StudioShapes,
        content = content
    )
}
