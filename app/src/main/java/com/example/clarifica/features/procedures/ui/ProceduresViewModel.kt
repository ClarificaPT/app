package com.example.clarifica.features.procedures.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.procedures.data.Procedure
import com.example.clarifica.features.procedures.data.ProcedureRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProceduresViewModel @Inject constructor(
    private val repository: ProcedureRepository
) : ViewModel() {

    var procedures by mutableStateOf<List<Procedure>>(emptyList())
        private set

    private val _proceduresState = MutableStateFlow<Resource<List<Procedure>>>(Resource.Loading)
    val proceduresState: StateFlow<Resource<List<Procedure>>> = _proceduresState.asStateFlow()

    var selectedCategory by mutableStateOf<String?>(null)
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
            _proceduresState.value = Resource.Loading
            val result = repository.getProcedures(category = selectedCategory)
            if (result is Resource.Success) {
                procedures = result.data
            }
            _proceduresState.value = result
        }
    }
}
