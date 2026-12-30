package com.example.clarifica.core.ui.theme

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

/** Shared appearance state for the application theme and its settings screen. */
internal class AppearanceSettings private constructor(private val preferences: SharedPreferences, systemDark: Boolean) {
    var isDark by mutableStateOf(preferences.getBoolean(DARK_KEY, systemDark))
        private set
    var fontScale by mutableFloatStateOf(preferences.getFloat(FONT_KEY, 1f))
        private set

    var simplified by mutableStateOf(preferences.getBoolean("simplified_mode", false))
        private set

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            DARK_KEY -> isDark = preferences.getBoolean(DARK_KEY, currentSystemDark)
            FONT_KEY -> fontScale = preferences.getFloat(FONT_KEY, 1f)
            "simplified_mode" -> simplified = preferences.getBoolean("simplified_mode", false)
        }
    }
    private var currentSystemDark = systemDark

    init {
        preferences.registerOnSharedPreferenceChangeListener(listener)
    }

    fun updateSystemDark(dark: Boolean) {
        currentSystemDark = dark
        if (!preferences.contains(DARK_KEY)) isDark = dark
    }

    fun updateDarkAppearance(dark: Boolean) {
        isDark = dark
        preferences.edit { putBoolean(DARK_KEY, dark) }
    }

    fun updateSimplifiedMode(enabled: Boolean) {
        simplified = enabled
        preferences.edit { putBoolean("simplified_mode", enabled) }
    }

    fun updateTextSize(scale: Float) {
        fontScale = scale.coerceIn(1f, 1.3f)
        preferences.edit { putFloat(FONT_KEY, fontScale) }
    }

    companion object {
        private const val DARK_KEY = "is_dark_theme"
        private const val FONT_KEY = "font_scale"
        private var instance: AppearanceSettings? = null

        fun getContextFreeDark(): Boolean = instance?.isDark ?: false

        @Synchronized
        fun get(context: Context): AppearanceSettings = instance ?: run {
            val app = context.applicationContext
            val systemDark = (app.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            AppearanceSettings(app.getSharedPreferences("clarifica_settings", Context.MODE_PRIVATE), systemDark)
                .also { instance = it }
        }
    }
}
