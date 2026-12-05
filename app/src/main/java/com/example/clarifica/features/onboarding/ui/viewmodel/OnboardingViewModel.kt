package com.example.clarifica.features.onboarding.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.data.auth.AuthRepository
import com.example.clarifica.core.ui.data.preferences.UserPreferencesManager
import com.example.clarifica.core.ui.data.security.BiometricManager
import com.example.clarifica.core.ui.data.security.PinManager
import com.example.clarifica.core.ui.data.security.PinVerificationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val pinManager: PinManager,
    private val biometricManager: BiometricManager,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _onboardingCompletedSuccess = MutableStateFlow(false)
    val onboardingCompletedSuccess: StateFlow<Boolean> = _onboardingCompletedSuccess.asStateFlow()

    var isAuthenticating by mutableStateOf(false)
        private set

    var authErrorMessage by mutableStateOf<String?>(null)
        private set

    fun saveStepProfileData(gender: String, age: Int) {
        viewModelScope.launch {
            userPreferencesManager.saveUserProfile(age, gender)
        }
    }

    fun signUpWithGoogle(
        idToken: String,
        gender: String,
        age: Int,
        onSuccess: (uid: String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            isAuthenticating = true
            authErrorMessage = null

            userPreferencesManager.saveUserProfile(age, gender)

            val result = authRepository.signInAndCreateProfileIfMissing(idToken, gender, age)
            isAuthenticating = false

            result.onSuccess { uid ->
                onSuccess(uid)
            }.onFailure { error ->
                val msg = error.localizedMessage ?: "Erro ao criar conta com o Google."
                authErrorMessage = msg
                onError(msg)
            }
        }
    }

    fun signInExistingWithGoogle(
        idToken: String,
        onSuccess: (uid: String, hasPin: Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            isAuthenticating = true
            authErrorMessage = null

            val result = authRepository.signInAndVerifyExistingProfile(idToken)
            isAuthenticating = false

            result.onSuccess { uid ->
                val hasPin = pinManager.hasPin(uid)
                onSuccess(uid, hasPin)
            }.onFailure { error ->
                val msg = error.localizedMessage ?: "Erro ao iniciar sessão com o Google."
                authErrorMessage = msg
                onError(msg)
            }
        }
    }

    fun savePinForUser(uid: String, pin: String) {
        viewModelScope.launch {
            pinManager.savePin(uid, pin)
        }
    }

    suspend fun verifyPinForUser(uid: String, pin: String): PinVerificationResult {
        return pinManager.verifyPin(uid, pin)
    }

    fun setBiometricForUser(uid: String, enabled: Boolean) {
        biometricManager.setBiometricEnabled(uid, enabled)
    }

    fun finalizeOnboarding(uid: String, useBiometrics: Boolean) {
        viewModelScope.launch {
            biometricManager.setBiometricEnabled(uid, useBiometrics)
            userPreferencesManager.setUseBiometrics(useBiometrics)
            userPreferencesManager.setOnboardingCompleted(true)
            _onboardingCompletedSuccess.value = true
        }
    }
}
