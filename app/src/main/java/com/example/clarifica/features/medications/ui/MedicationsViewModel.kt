package com.example.clarifica.features.medications.ui

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.features.medications.data.MedicationRepository
import kotlinx.coroutines.launch

class MedicationsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MedicationRepository(application)

    var selectedTab by mutableStateOf(0) // 0: Catálogo, 1: Minha Medicação
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedTag by mutableStateOf<String?>(null)
        private set

    var medications by mutableStateOf<List<Medication>>(emptyList())
        private set

    var savedMedications by mutableStateOf<List<Medication>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var selectedMedicationDetail by mutableStateOf<Medication?>(null)
        private set

    var configuringMedication by mutableStateOf<Medication?>(null)
        private set

    private var _isScannerOpen by mutableStateOf(false)
    val isScannerOpen: Boolean
        get() = _isScannerOpen

    var scanResultSuccessMessage by mutableStateOf<String?>(null)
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
            isLoading = true
            errorMessage = null
            try {
                medications = repository.getMedications(search = searchQuery, tag = selectedTag)
            } catch (e: Exception) {
                errorMessage = "Erro ao carregar medicamentos. A verificar ligação..."
            } finally {
                isLoading = false
            }
        }
    }

    fun refreshSavedMedications() {
        savedMedications = repository.getSavedMedications()
    }

    fun scanBarcode(barcode: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val med = repository.getMedicationByBarcode(barcode.trim())
                if (med != null) {
                    configuringMedication = med
                    scanResultSuccessMessage = "Medicamento '${med.name}' encontrado! Configure o plano de toma."
                } else {
                    errorMessage = "Nenhum medicamento encontrado para o código de barras: $barcode"
                }
            } catch (e: Exception) {
                errorMessage = "Erro ao procurar código de barras."
            } finally {
                isLoading = false
                setScannerOpen(false)
            }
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
        scanResultSuccessMessage = "Toma registada com sucesso! Bom trabalho."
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
