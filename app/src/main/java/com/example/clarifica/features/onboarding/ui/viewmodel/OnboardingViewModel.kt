package com.example.clarifica.features.onboarding.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.clarifica.core.ui.data.security.PinManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OnboardingViewModel(private val pinManager: PinManager) : ViewModel() {
    private val _pinSavedSuccess = MutableStateFlow(false)
    val pinSavedSuccess: StateFlow<Boolean> = _pinSavedSuccess.asStateFlow()

    fun savePin(pin: String) {
        if(pin.length == 6) {
            pinManager.savePin(pin)
            _pinSavedSuccess.value = true
        }
    }
}