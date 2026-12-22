package com.example.clarifica.features.medications.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.data.auth.AuthRepository
import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.features.medications.data.MedicationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.catch
import javax.inject.Inject

@HiltViewModel
class MedicationsViewModel @Inject constructor(
    private val repository: MedicationRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private var catalogJob: Job? = null
    private var searchJob: Job? = null
    private var savedMedicationsJob: Job? = null

    var selectedTab by mutableStateOf(0)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedTag by mutableStateOf<String?>(null)
        private set

    var medications by mutableStateOf<List<Medication>>(emptyList())
        private set

    private val _medicationsState = MutableStateFlow<Resource<List<Medication>>>(Resource.Loading)
    val medicationsState: StateFlow<Resource<List<Medication>>> = _medicationsState.asStateFlow()

    var savedMedications by mutableStateOf<List<Medication>>(emptyList())
        private set

    var selectedMedicationDetail by mutableStateOf<Medication?>(null)
        private set

    var configuringMedication by mutableStateOf<Medication?>(null)
        private set

    private var _isScannerOpen by mutableStateOf(false)
    val isScannerOpen: Boolean get() = _isScannerOpen

    var scanResultSuccessMessage by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadCatalog()
        observeSavedMedications()
    }

    fun selectTab(index: Int) {
        selectedTab = index
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            searchJob = null
            loadCatalog()
        }
    }

    fun selectTag(tag: String?) {
        selectedTag = if (selectedTag == tag) null else tag
        loadCatalog()
    }

    fun loadCatalog() {
        catalogJob?.cancel()
        val query = searchQuery
        val tag = selectedTag
        catalogJob = viewModelScope.launch {
            _medicationsState.value = Resource.Loading
            val result = repository.getMedications(search = query, tag = tag)
            if (result is Resource.Success) {
                medications = result.data
            }
            _medicationsState.value = result
        }
    }

    private fun observeSavedMedications() {
        val userId = authRepository.currentUserId
        if (userId == null) {
            savedMedications = emptyList()
            return
        }
        savedMedicationsJob?.cancel()
        savedMedicationsJob = viewModelScope.launch {
            repository.observeSavedMedications(userId)
                .catch { error -> errorMessage = "Não foi possível carregar as suas medicações." }
                .collect { savedMedications = it }
        }
    }

    fun scanBarcode(barcode: String) {
        viewModelScope.launch {
            errorMessage = null
            val result = repository.getMedicationByBarcode(barcode.trim())
            if (result is Resource.Success && result.data != null) {
                configuringMedication = result.data
                scanResultSuccessMessage = "Medicamento '${result.data.name}' encontrado! Configure o plano de toma."
            } else {
                errorMessage = "Nenhum medicamento encontrado para o código de barras: $barcode"
            }
            setScannerOpen(false)
        }
    }

    fun promptConfigureMedication(medication: Medication) {
        configuringMedication = medication
    }

    fun closeConfigureMedication() {
        configuringMedication = null
    }

    fun saveMedicationWithSchedule(
        medication: Medication,
        everyDay: Boolean,
        days: List<com.example.clarifica.features.medications.data.MedicationDaySchedule>,
        iconKey: String,
        iconTintHex: String,
        iconBackgroundHex: String,
        displayName: String,
        notes: String
    ) {
        val userId = authRepository.currentUserId
        if (userId == null) {
            errorMessage = "Inicie sessão para guardar a medicação."
            return
        }
        val configured = medication.copy(
            scheduleEveryDay = everyDay,
            scheduleDays = days,
            dosageNote = days.firstOrNull()?.doses?.firstOrNull()?.let { "${it.amount} ${it.unit}" } ?: medication.dosageNote,
            lastTakenTimestamp = 0L,
            iconKey = iconKey,
            iconTintHex = iconTintHex,
            iconBackgroundHex = iconBackgroundHex,
            displayName = displayName,
            notes = notes,
            savedOrder = savedMedications.indexOfFirst { it.slug == medication.slug }
                .takeIf { it >= 0 } ?: savedMedications.size
        )
        viewModelScope.launch {
            try {
                repository.saveMedication(userId, configured)
                scanResultSuccessMessage = "Medicamento '${medication.name}' guardado com plano de toma!"
                configuringMedication = null
                selectedMedicationDetail = configured
            } catch (error: Exception) {
                errorMessage = "Não foi possível guardar a medicação. Verifique a ligação e tente novamente."
            }
        }
    }

    fun recordDose(slug: String) {
        val userId = authRepository.currentUserId ?: run {
            errorMessage = "Inicie sessão para registar uma toma."
            return
        }
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            try {
                repository.updateLastTaken(userId, slug, now)
                scanResultSuccessMessage = "Toma registada com sucesso!"
            } catch (error: Exception) {
                errorMessage = "Não foi possível registar a toma. Tente novamente."
            }
        }
    }

    fun updateSchedule(slug: String, everyDay: Boolean, days: List<com.example.clarifica.features.medications.data.MedicationDaySchedule>) {
        val userId = authRepository.currentUserId ?: run {
            errorMessage = "Inicie sessão para atualizar o plano de toma."
            return
        }
        viewModelScope.launch {
            try {
                repository.updateSchedule(userId, slug, everyDay, days)
                scanResultSuccessMessage = "Plano de toma atualizado!"
            } catch (error: Exception) {
                errorMessage = "Não foi possível atualizar o plano de toma. Tente novamente."
            }
        }
    }

    fun removeSavedMedication(slug: String) {
        val userId = authRepository.currentUserId ?: run {
            errorMessage = "Inicie sessão para remover a medicação."
            return
        }
        val remaining = savedMedications.filterNot { it.slug == slug }
            .mapIndexed { index, medication -> medication.copy(savedOrder = index) }
        savedMedications = remaining
        viewModelScope.launch {
            try {
                repository.removeSavedMedication(userId, slug)
                repository.updateSavedMedicationOrder(userId, remaining.map { it.slug })
            } catch (error: Exception) {
                errorMessage = "Não foi possível remover a medicação. Tente novamente."
            }
        }
    }

    fun moveSavedMedication(fromIndex: Int, toIndex: Int) {
        if (fromIndex !in savedMedications.indices || toIndex !in savedMedications.indices || fromIndex == toIndex) return
        val reordered = savedMedications.toMutableList().apply {
            add(toIndex, removeAt(fromIndex))
        }.mapIndexed { index, medication -> medication.copy(savedOrder = index) }
        savedMedications = reordered
    }

    fun persistSavedMedicationOrder() {
        val userId = authRepository.currentUserId ?: return
        val slugs = savedMedications.map { it.slug }
        viewModelScope.launch {
            try {
                repository.updateSavedMedicationOrder(userId, slugs)
            } catch (error: Exception) {
                errorMessage = "Não foi possível guardar a ordem das medicações. Tente novamente."
            }
        }
    }

    fun selectMedication(medication: Medication) {
        selectedMedicationDetail = medication
    }

    fun closeDetail() {
        selectedMedicationDetail = null
    }

    fun setScannerOpen(open: Boolean) {
        _isScannerOpen = open
    }

    fun clearScanMessage() {
        scanResultSuccessMessage = null
    }
}
