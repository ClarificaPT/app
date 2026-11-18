package com.example.clarifica.features.onboarding.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.ui.data.preferences.UserPreferencesManager
import com.example.clarifica.core.ui.data.security.PinManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val pinManager: PinManager,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {
    private val _onboardingCompletedSuccess = MutableStateFlow(false)
    val onboardingCompletedSuccess: StateFlow<Boolean> = _onboardingCompletedSuccess.asStateFlow()

    fun completeOnboarding(gender: String, age: Int, pin: String, useBiometrics: Boolean) {
        if(pin.length == 6) {
            pinManager.savePin(pin)
            
            viewModelScope.launch {
                userPreferencesManager.saveUserProfile(age, gender)
                userPreferencesManager.setUseBiometrics(useBiometrics)
                userPreferencesManager.setOnboardingCompleted(true)
                
                // 3. Avisar a UI que tudo foi guardado com sucesso
                _onboardingCompletedSuccess.value = true
            }
        }
    }
}
