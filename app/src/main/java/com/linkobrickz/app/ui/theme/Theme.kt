package com.linkobrickz.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Das Figma-Layout kennt bisher nur ein helles Design, deshalb gibt es noch kein Dark Theme
// und keine dynamischen Systemfarben (die würden das Rot überschreiben).
private val LightColorScheme = lightColorScheme(
    primary = BrickRed,
    onPrimary = Color.White,
    secondary = BrickBlue,
    background = ScreenBackground,
    surface = ScreenBackground,
    onBackground = InkDark,
    onSurface = InkDark,
    onSurfaceVariant = InkMuted,
    outlineVariant = CardBorder
)

@Composable
fun LinkoBrickzTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
