package com.yeamin.jolpai

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val JolpaiDark = darkColorScheme(
    primary = Color(0xFF4F9CF9),
    onPrimary = Color(0xFF041C38),
    primaryContainer = Color(0xFF17365D),
    onPrimaryContainer = Color(0xFFD6E8FF),
    inversePrimary = Color(0xFF0A66D6),

    secondary = Color(0xFF9CB4D4),
    onSecondary = Color(0xFF132236),
    secondaryContainer = Color(0xFF24344B),
    onSecondaryContainer = Color(0xFFD6E4F7),

    tertiary = Color(0xFFA7B8FF),
    onTertiary = Color(0xFF141E4A),
    tertiaryContainer = Color(0xFF283466),
    onTertiaryContainer = Color(0xFFE0E6FF),

    background = Color(0xFF0E1016),
    onBackground = Color(0xFFF0F2F7),
    surface = Color(0xFF0E1016),
    onSurface = Color(0xFFF0F2F7),
    surfaceVariant = Color(0xFF272C38),
    onSurfaceVariant = Color(0xFFB4BAC8),
    surfaceTint = Color(0xFF4F9CF9),
    inverseSurface = Color(0xFFF0F2F7),
    inverseOnSurface = Color(0xFF1C2029),

    surfaceDim = Color(0xFF0E1016),
    surfaceBright = Color(0xFF2E3340),
    surfaceContainerLowest = Color(0xFF090B0F),
    surfaceContainerLow = Color(0xFF141720),
    surfaceContainer = Color(0xFF181C26),
    surfaceContainerHigh = Color(0xFF212633),
    surfaceContainerHighest = Color(0xFF2B3140),

    outline = Color(0xFF7D8596),
    outlineVariant = Color(0xFF343B4A),
    scrim = Color(0xFF000000),
)

val JolpaiBackground: Color get() = JolpaiDark.background

@Composable
fun JolpaiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = JolpaiDark, content = content)
}
