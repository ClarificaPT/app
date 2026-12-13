package com.example.clarifica.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = GreenAccent,
    secondary = GreenAccent,
    background = DarkBackgroundScreen,
    surface = DarkCardBackground,
    surfaceVariant = DarkCardSecondary,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    outline = DarkBorderCard,
    outlineVariant = DarkBorderCard,
    onSecondaryContainer = GreenContainer
)

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = GreenContainer,
    secondary = GreenAccent,
    background = BackgroundScreen,
    surface = CardBackground,
    surfaceVariant = BackgroundScreen,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = BorderCard,
    outlineVariant = DividerColor,
    onSecondaryContainer = GreenPrimary
)

@Composable
fun ClarificaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            LocalContext.current
            if (darkTheme) darkColorScheme() else lightColorScheme()
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ClarificaShapes,
        content = content
    )
}
