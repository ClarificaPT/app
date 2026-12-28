package com.example.clarifica.features.more.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.data.auth.SessionManager
import com.example.clarifica.core.ui.data.preferences.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val sessionManager: SessionManager,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {
    private val prefs: SharedPreferences = context.getSharedPreferences("clarifica_settings", Context.MODE_PRIVATE)

    var isDarkTheme by mutableStateOf(prefs.getBoolean("is_dark_theme", (context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES))
        private set

    var isColorBlindMode by mutableStateOf(prefs.getBoolean("is_colorblind_mode", false))
        private set

    var fontScale by mutableStateOf(prefs.getFloat("font_scale", 1.0f))
        private set

    var emergencyContact by mutableStateOf(prefs.getString("emergency_contact", "112 / SNS 24 (808 24 24 24)") ?: "")
        private set

    fun toggleDarkTheme(enabled: Boolean) {
        isDarkTheme = enabled
        prefs.edit { putBoolean("is_dark_theme", enabled) }
    }

    fun toggleColorBlindMode(enabled: Boolean) {
        isColorBlindMode = enabled
        prefs.edit { putBoolean("is_colorblind_mode", enabled) }
    }

    fun updateFontScale(scale: Float) {
        fontScale = scale
        prefs.edit { putFloat("font_scale", scale) }
    }

    fun updateEmergencyContact(contact: String) {
        emergencyContact = contact
        prefs.edit { putString("emergency_contact", contact) }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            sessionManager.signOut()
            userPreferencesManager.setOnboardingCompleted(false)
            onSignedOut()
        }
    }
}
