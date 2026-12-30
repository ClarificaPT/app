package com.example.clarifica.features.medications.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import com.example.clarifica.core.data.auth.AuthRepository
import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.features.medications.data.MedicationDoseLog
import com.example.clarifica.features.medications.data.MedicationDoseStatus
import com.example.clarifica.features.medications.data.MedicationRepository
import com.example.clarifica.features.medications.data.MedicationAssistantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.catch
import android.util.Log
import javax.inject.Inject

@HiltViewModel
class MedicationsViewModel @Inject constructor(
    private val repository: MedicationRepository,
    private val medicationAssistantRepository: MedicationAssistantRepository,
    private val authRepository: AuthRepository,
    @ApplicationContext context: Context
) : ViewModel() {
    private val reminderScheduler = MedicationReminderScheduler(context)

    private var catalogJob: Job? = null
    private var searchJob: Job? = null
    private var savedMedicationsJob: Job? = null
    private var doseLogsJob: Job? = null
    private var medicationAssistantJob: Job? = null
    private var observedDoseLogsRange: Pair<String, String>? = null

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

    var medicationDoseLogs by mutableStateOf<List<MedicationDoseLog>>(emptyList())
        private set

    var selectedMedicationDetail by mutableStateOf<Medication?>(null)
        private set

    var configuringMedication by mutableStateOf<Medication?>(null)
        private set

    var scanResultSuccessMessage by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var medicationAssistantAnswer by mutableStateOf<String?>(null)
        private set

    var isMedicationAssistantLoading by mutableStateOf(false)
        private set

    var medicationAssistantError by mutableStateOf<String?>(null)
        private set

    init {
        loadCatalog()
        observeSavedMedications()
    }

    fun selectTab(index: Int) {
        selectedTab = index
    }

    fun resetMedicationAssistant() {
        medicationAssistantJob?.cancel()
        medicationAssistantAnswer = null
        medicationAssistantError = null
        isMedicationAssistantLoading = false
    }

    fun askMedicationAssistant(medication: Medication, question: String) {
        medicationAssistantJob?.cancel()
        medicationAssistantAnswer = null
        medicationAssistantError = null
        isMedicationAssistantLoading = true
        medicationAssistantJob = viewModelScope.launch {
            val requestJob = currentCoroutineContext()[Job]
            try {
                medicationAssistantAnswer = medicationAssistantRepository.ask(medication, question)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                Log.w("MedicationAssistant", "Could not get medication information from assistant", error)
                medicationAssistantError = "Não foi possível obter uma resposta agora. Tenta novamente mais tarde."
            } finally {
                if (medicationAssistantJob === requestJob && currentCoroutineContext().isActive) {
                    isMedicationAssistantLoading = false
                }
            }
        }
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
                .catch { error ->
                    Log.e("MedicationReminder", "Failed observing saved medications; reminders cannot be synchronized", error)
                    errorMessage = "Não foi possível carregar as suas medicações."
                }
                .collect {
                    savedMedications = it
                    Log.i("MedicationReminder", "Firestore emitted ${it.size} saved medication(s): ${it.joinToString { medication -> "${medication.slug}:${medication.scheduleDays}" }}")
                    reminderScheduler.synchronize(it)
                }
        }
    }

    fun observeMedicationDoseLogs(startDateKey: String, endDateKey: String) {
        val range = startDateKey to endDateKey
        if (observedDoseLogsRange == range) return
        observedDoseLogsRange = range
        val userId = authRepository.currentUserId
        if (userId == null) {
            medicationDoseLogs = emptyList()
            return
        }
        doseLogsJob?.cancel()
        doseLogsJob = viewModelScope.launch {
            repository.observeDoseLogs(userId, startDateKey, endDateKey)
                .catch { error ->
                    Log.e("MedicationDoses", "Failed observing dose logs for $startDateKey..$endDateKey", error)
                    errorMessage = "Não foi possível carregar o registo das tomas."
                }
                .collect { medicationDoseLogs = it }
        }
    }

    fun saveDoseStatus(
        medicationSlug: String,
        dateKey: String,
        doseTime: String,
        doseIndex: Int,
        status: String,
        onResult: (Boolean) -> Unit = {}
    ) {
        val userId = authRepository.currentUserId ?: run {
            errorMessage = "Inicie sessão para guardar o registo da toma."
            onResult(false)
            return
        }
        if (status != MedicationDoseStatus.TAKEN && status != MedicationDoseStatus.SKIPPED) {
            onResult(false)
            return
        }
        val id = "${dateKey}_${medicationSlug}_${doseTime.replace(":", "")}_$doseIndex"
        val log = MedicationDoseLog(
            id = id,
            dateKey = dateKey,
            medicationSlug = medicationSlug,
            doseTime = doseTime,
            doseIndex = doseIndex,
            status = status,
            takenAtMillis = if (status == MedicationDoseStatus.TAKEN) System.currentTimeMillis() else 0L,
            updatedAtMillis = System.currentTimeMillis()
        )
        val previous = medicationDoseLogs.firstOrNull { it.id == id }
        medicationDoseLogs = medicationDoseLogs.filterNot { it.id == id } + log
        viewModelScope.launch {
            try {
                repository.saveDoseLog(userId, log)
                onResult(true)
            } catch (error: Exception) {
                Log.e("MedicationDoses", "Failed saving dose status id=$id", error)
                medicationDoseLogs = medicationDoseLogs.filterNot { it.id == id } + listOfNotNull(previous)
                errorMessage = "Não foi possível guardar o registo da toma. Tente novamente."
                onResult(false)
            }
        }
    }


    fun undoDoseStatus(id: String, previous: MedicationDoseLog?, expectedUpdatedAt: Long, onResult: (Boolean) -> Unit) {
        if (medicationDoseLogs.firstOrNull { it.id == id }?.updatedAtMillis != expectedUpdatedAt) {
            onResult(false)
            return
        }
        val user = authRepository.currentUserId ?: run { onResult(false); return }
        viewModelScope.launch {
            try {
                if (previous == null) repository.deleteDoseLog(user, id)
                else repository.saveDoseLog(user, previous)
                medicationDoseLogs = medicationDoseLogs.filterNot { it.id == id } + listOfNotNull(previous)
                onResult(true)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                errorMessage = "Não foi possível desfazer o registo."
                onResult(false)
            }
        }
    }

    fun saveReminderDoseStatus(reminder: DueMedicationReminder, status: String, onResult: (Boolean) -> Unit) {
        val medication = savedMedications.find { it.slug == reminder.slug }
        if (medication == null || reminder.scheduledAtMillis <= 0L) {
            onResult(false)
            return
        }
        val calendar = java.util.Calendar.getInstance().apply { timeInMillis = reminder.scheduledAtMillis }
        val dayOfWeek = ((calendar.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7) + 1
        val schedule = medication.scheduleDays.firstOrNull {
            it.dayOfWeek == if (medication.scheduleEveryDay) 0 else dayOfWeek
        }
        val time = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(calendar.time)
        val index = schedule?.doses?.indexOfFirst {
            it.time == time && "${it.amount} ${it.unit}" == reminder.dose
        } ?: -1
        if (index < 0) {
            onResult(false)
            return
        }
        val dateKey = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(calendar.time)
        saveDoseStatus(reminder.slug, dateKey, time, index, status, onResult)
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
                reminderScheduler.remove(slug)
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

    fun clearScanMessage() {
        scanResultSuccessMessage = null
    }

    fun closeDetail() {
        selectedMedicationDetail = null
    }

}
