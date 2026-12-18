package com.doomsday.trainer.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object Palette {
    val Background = Color(0xFF0D0F14)
    val Surface = Color(0xFF161A22)
    val SurfaceHigh = Color(0xFF1F2430)
    val Outline = Color(0xFF2A3040)
    val Text = Color(0xFFE9ECF2)
    val Muted = Color(0xFF8A93A6)
    val Accent = Color(0xFF8B7CFF)
    val AccentDim = Color(0xFF2A2550)
    val Good = Color(0xFF22C55E)
    val GoodDim = Color(0xFF123A26)
    val Bad = Color(0xFFEF4444)
    val BadDim = Color(0xFF3F1719)
}

private val scheme = darkColorScheme(
    primary = Palette.Accent,
    onPrimary = Color(0xFF14102E),
    primaryContainer = Palette.AccentDim,
    onPrimaryContainer = Palette.Text,
    background = Palette.Background,
    onBackground = Palette.Text,
    surface = Palette.Surface,
    onSurface = Palette.Text,
    surfaceVariant = Palette.SurfaceHigh,
    onSurfaceVariant = Palette.Muted,
    surfaceContainer = Palette.Surface,
    surfaceContainerHigh = Palette.SurfaceHigh,
    surfaceContainerLow = Palette.Surface,
    outline = Palette.Outline,
    outlineVariant = Palette.Outline,
    error = Palette.Bad,
)

@Composable
fun DoomsdayTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
