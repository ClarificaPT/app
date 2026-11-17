package com.example.clarifica.features.more.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs: SharedPreferences = application.getSharedPreferences("clarifica_settings", Context.MODE_PRIVATE)

    var isDarkTheme by mutableStateOf(prefs.getBoolean("is_dark_theme", false))
        private set

    var isColorBlindMode by mutableStateOf(prefs.getBoolean("is_colorblind_mode", false))
        private set

    var fontScale by mutableStateOf(prefs.getFloat("font_scale", 1.0f))
        private set

    var emergencyContact by mutableStateOf(prefs.getString("emergency_contact", "112 / SNS 24 (808 24 24 24)") ?: "")
        private set

    var userPin by mutableStateOf(prefs.getString("user_pin", "123456") ?: "123456")
        private set

    fun toggleDarkTheme(enabled: Boolean) {
        isDarkTheme = enabled
        prefs.edit().putBoolean("is_dark_theme", enabled).apply()
    }

    fun toggleColorBlindMode(enabled: Boolean) {
        isColorBlindMode = enabled
        prefs.edit().putBoolean("is_colorblind_mode", enabled).apply()
    }

    fun updateFontScale(scale: Float) {
        fontScale = scale
        prefs.edit().putFloat("font_scale", scale).apply()
    }

    fun updateEmergencyContact(contact: String) {
        emergencyContact = contact
        prefs.edit().putString("emergency_contact", contact).apply()
    }

    fun updatePin(newPin: String): Boolean {
        if (newPin.length == 6) {
            userPin = newPin
            prefs.edit().putString("user_pin", newPin).apply()
            return true
        }
        return false
    }

    fun verifyPin(pin: String): Boolean {
        return pin == userPin
    }
}
