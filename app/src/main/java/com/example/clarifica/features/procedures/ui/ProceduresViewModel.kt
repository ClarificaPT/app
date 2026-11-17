package com.example.clarifica.features.procedures.ui

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.features.procedures.data.Procedure
import com.example.clarifica.features.procedures.data.ProcedureRepository
import kotlinx.coroutines.launch

class ProceduresViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProcedureRepository(application)

    var procedures by mutableStateOf<List<Procedure>>(emptyList())
        private set

    var selectedCategory by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadProcedures()
    }

    fun selectCategory(category: String?) {
        selectedCategory = if (selectedCategory == category) null else category
        loadProcedures()
    }

    fun loadProcedures() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                procedures = repository.getProcedures(category = selectedCategory)
            } catch (e: Exception) {
                errorMessage = "Erro ao carregar exames e procedimentos."
            } finally {
                isLoading = false
            }
        }
    }
}
