package com.example.clarifica.core.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

internal data class ClarificaPalette(
    val primary: Color,
    val accent: Color,
    val container: Color,
    val text: Color,
    val secondaryText: Color,
    val background: Color,
    val border: Color,
    val surface: Color,
    val onPrimary: Color,
    val controlSurface: Color,
    val headerStart: Color,
    val headerEnd: Color,
    val headerAccent: Color
)

internal val LightPalette = ClarificaPalette(
    primary = Color(0xFF005B3D),
    accent = Color(0xFF006641),
    container = Color(0xFFD4EBE3),
    text = Color(0xFF102A34),
    secondaryText = Color(0xFF4B5861),
    background = Color(0xFFF6F8F9),
    border = Color(0xFFE0E6E8),
    surface = Color.White,
    onPrimary = Color.White,
    controlSurface = Color(0xFFF2F4F5),
    headerStart = Color(0xFFF5FAF8),
    headerEnd = Color(0xFFEEF8F4),
    headerAccent = Color(0xFF5DBE91)
)

internal val DarkPalette = ClarificaPalette(
    primary = Color(0xFF83DBB4),
    accent = Color(0xFF69CDA2),
    container = Color(0xFF21483A),
    text = Color(0xFFE5F0ED),
    secondaryText = Color(0xFFB4C7C2),
    background = Color(0xFF101A1C),
    border = Color(0xFF344448),
    surface = Color(0xFF1B282B),
    onPrimary = Color(0xFF063826),
    controlSurface = Color(0xFF29383B),
    headerStart = Color(0xFF101A1C),
    headerEnd = Color(0xFF1B3029),
    headerAccent = Color(0xFF28684F)
)

// Existing components use these shared colours, including in Canvas drawing callbacks.
private var palette by mutableStateOf(LightPalette)
internal fun applyClarificaPalette(dark: Boolean) {
    palette = if (dark) DarkPalette else LightPalette
}

val GreenPrimary get() = palette.primary
val GreenAccent get() = palette.accent
val GreenContainer get() = palette.container
val TextPrimary get() = palette.text
val TextSecondary get() = palette.secondaryText
val BackgroundScreen get() = palette.background
val BorderCard get() = palette.border
val SurfaceColor get() = palette.surface
val OnGreenPrimary get() = palette.onPrimary
val ControlSurface get() = palette.controlSurface
val HeaderStart get() = palette.headerStart
val HeaderEnd get() = palette.headerEnd
val HeaderAccent get() = palette.headerAccent
