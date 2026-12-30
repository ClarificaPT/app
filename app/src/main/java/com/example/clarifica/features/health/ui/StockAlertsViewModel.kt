package com.example.clarifica.features.health.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.data.auth.AuthRepository
import com.example.clarifica.features.health.data.HealthToolsRepository
import com.example.clarifica.features.health.data.StockEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockAlertsViewModel @Inject constructor(
    tools: HealthToolsRepository,
    auth: AuthRepository
) : ViewModel() {
    var lowStock by mutableStateOf<List<StockEntry>>(emptyList())
        private set

    init {
        auth.currentUserId?.let { user ->
            viewModelScope.launch {
                tools.stock(user).catch { emit(emptyList()) }.collect { entries ->
                    lowStock = entries.filter { it.quantity <= it.threshold }
                }
            }
        }
    }
}
