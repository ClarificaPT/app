package com.example.clarifica.features.medications.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.features.medications.data.MedicationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MedicationsViewModel @Inject constructor(
    private val repository: MedicationRepository
) : ViewModel() {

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
        refreshSavedMedications()
    }

    fun selectTab(index: Int) {
        selectedTab = index
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
        loadCatalog()
    }

    fun selectTag(tag: String?) {
        selectedTag = if (selectedTag == tag) null else tag
        loadCatalog()
    }

    fun loadCatalog() {
        viewModelScope.launch {
            _medicationsState.value = Resource.Loading
            val result = repository.getMedications(search = searchQuery, tag = selectedTag)
            if (result is Resource.Success) {
                medications = result.data
            }
            _medicationsState.value = result
        }
    }

    fun refreshSavedMedications() {
        savedMedications = repository.getSavedMedications()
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

    fun saveMedicationWithSchedule(medication: Medication, intervalHours: Int, dosageNote: String) {
        val configured = medication.copy(
            scheduleIntervalHours = intervalHours,
            dosageNote = dosageNote,
            lastTakenTimestamp = System.currentTimeMillis()
        )
        repository.saveMedication(configured)
        refreshSavedMedications()
        scanResultSuccessMessage = "Medicamento '${medication.name}' guardado com plano (${intervalHours}h)!"
        configuringMedication = null
        selectedMedicationDetail = configured
    }

    fun recordDose(slug: String) {
        val now = System.currentTimeMillis()
        repository.updateLastTaken(slug, now)
        refreshSavedMedications()
        selectedMedicationDetail = savedMedications.find { it.slug == slug } ?: selectedMedicationDetail?.copy(lastTakenTimestamp = now)
        scanResultSuccessMessage = "Toma registada com sucesso!"
    }

    fun updateSchedule(slug: String, intervalHours: Int, dosageNote: String) {
        repository.updateSchedule(slug, intervalHours, dosageNote)
        refreshSavedMedications()
        selectedMedicationDetail = savedMedications.find { it.slug == slug } ?: selectedMedicationDetail?.copy(scheduleIntervalHours = intervalHours, dosageNote = dosageNote)
        scanResultSuccessMessage = "Plano de toma atualizado!"
    }

    fun removeSavedMedication(slug: String) {
        repository.removeSavedMedication(slug)
        refreshSavedMedications()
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
