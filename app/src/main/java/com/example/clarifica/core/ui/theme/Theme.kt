package com.example.clarifica.core.ui.theme

import android.content.Context
import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> if (baseContext !== this) baseContext.findActivity() else null
    else -> null
}

@Composable
fun AppAppearanceTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val appearance = remember(context) { AppearanceSettings.get(context) }
    val dark = appearance.isDark
    val textScale = appearance.fontScale
    LaunchedEffect(appearance, systemDark) { appearance.updateSystemDark(systemDark) }

    val density = LocalDensity.current
    val view = LocalView.current
    SideEffect {
        if (!view.isInEditMode) {
            view.context.findActivity()?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
        }
    }
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale * maxOf(textScale.coerceIn(1f, 1.3f), if (appearance.simplified) 1.15f else 1f))
    ) {
        ClarificaTheme(darkTheme = dark, content = content)
    }
}

@Composable
fun ClarificaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.primary, onPrimary = palette.onPrimary,
            primaryContainer = palette.container, onPrimaryContainer = palette.text,
            secondary = palette.accent, onSecondary = palette.onPrimary,
            background = palette.background, onBackground = palette.text,
            surface = palette.surface, onSurface = palette.text,
            surfaceVariant = palette.container, onSurfaceVariant = palette.secondaryText,
            outline = palette.border, outlineVariant = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.primary, onPrimary = palette.onPrimary,
            primaryContainer = palette.container, onPrimaryContainer = palette.text,
            secondary = palette.accent,
            background = palette.background, onBackground = palette.text,
            surface = palette.surface, onSurface = palette.text,
            surfaceVariant = palette.container, onSurfaceVariant = palette.secondaryText,
            outline = palette.border, outlineVariant = palette.border
        )
    }
    CompositionLocalProvider(LocalContentColor provides palette.text) {
        MaterialTheme(colorScheme = scheme, typography = Typography, shapes = AppleShapes, content = content)
    }
}
