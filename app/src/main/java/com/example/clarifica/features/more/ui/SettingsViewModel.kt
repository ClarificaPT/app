package com.example.clarifica.features.more.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*
import com.example.clarifica.core.ui.theme.AppearanceSettings
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.data.auth.SessionManager
import com.example.clarifica.core.ui.data.preferences.UserPreferencesManager
import com.example.clarifica.core.ui.data.security.PinManager
import com.example.clarifica.core.ui.data.security.PinVerificationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val sessionManager: SessionManager,
    private val userPreferencesManager: UserPreferencesManager,
    private val pinManager: PinManager
) : ViewModel() {
    private val prefs: SharedPreferences = context.getSharedPreferences("clarifica_settings", Context.MODE_PRIVATE)

    private val appearance = AppearanceSettings.get(context)
    val isDarkTheme: Boolean get() = appearance.isDark

    var isColorBlindMode by mutableStateOf(prefs.getBoolean("is_colorblind_mode", false))
        private set

    val fontScale: Float get() = appearance.fontScale
    val simplifiedMode: Boolean get() = appearance.simplified

    fun toggleSimplifiedMode(enabled: Boolean) = appearance.updateSimplifiedMode(enabled)

    var emergencyContact by mutableStateOf(prefs.getString("emergency_contact", "112 / SNS 24 (808 24 24 24)") ?: "")
        private set

    fun toggleDarkTheme(enabled: Boolean) {
        appearance.updateDarkAppearance(enabled)
        com.example.clarifica.features.medications.ui.MedicationScheduleWidgetProvider.refresh(context)
    }

    fun toggleColorBlindMode(enabled: Boolean) {
        isColorBlindMode = enabled
        prefs.edit { putBoolean("is_colorblind_mode", enabled) }
    }

    fun updateFontScale(scale: Float) {
        appearance.updateTextSize(scale)
    }

    fun updateEmergencyContact(contact: String) {
        emergencyContact = contact
        prefs.edit { putString("emergency_contact", contact) }
    }

    suspend fun changePin(currentPin: String, newPin: String): PinChangeResult {
        val uid = sessionManager.getCurrentUid() ?: return PinChangeResult.NoActiveUser
        return when (val verification = pinManager.verifyPin(uid, currentPin)) {
            PinVerificationResult.Success -> {
                pinManager.savePin(uid, newPin)
                PinChangeResult.Updated
            }
            is PinVerificationResult.InvalidPin -> PinChangeResult.InvalidCurrentPin(verification.remainingAttempts)
            is PinVerificationResult.LockedOut -> PinChangeResult.LockedOut(verification.remainingSeconds)
            PinVerificationResult.NoPinFound -> PinChangeResult.NoPinConfigured
        }
    }

    suspend fun verifyCurrentPin(pin: String): PinChangeResult {
        val uid = sessionManager.getCurrentUid() ?: return PinChangeResult.NoActiveUser
        return when (val verification = pinManager.verifyPin(uid, pin)) {
            PinVerificationResult.Success -> PinChangeResult.CurrentPinVerified
            is PinVerificationResult.InvalidPin -> PinChangeResult.InvalidCurrentPin(verification.remainingAttempts)
            is PinVerificationResult.LockedOut -> PinChangeResult.LockedOut(verification.remainingSeconds)
            PinVerificationResult.NoPinFound -> PinChangeResult.NoPinConfigured
        }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            sessionManager.signOut()
            userPreferencesManager.setOnboardingCompleted(false)
            onSignedOut()
        }
    }
}

sealed interface PinChangeResult {
    data object Updated : PinChangeResult
    data object CurrentPinVerified : PinChangeResult
    data object NoActiveUser : PinChangeResult
    data object NoPinConfigured : PinChangeResult
    data class InvalidCurrentPin(val remainingAttempts: Int) : PinChangeResult
    data class LockedOut(val remainingSeconds: Long) : PinChangeResult
}
