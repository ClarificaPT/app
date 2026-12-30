package com.example.clarifica.features.procedures.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.data.auth.AuthRepository
import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.procedures.data.Procedure
import com.example.clarifica.features.procedures.data.ProcedureChecklistInstance
import com.example.clarifica.features.procedures.data.ProcedureRepository
import com.example.clarifica.features.procedures.data.ProcedureAssistantRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeout
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ProceduresViewModel @Inject constructor(
    private val repository: ProcedureRepository,
    private val authRepository: AuthRepository,
    private val assistantRepository: ProcedureAssistantRepository
) : ViewModel() {

    var assistantAnswer by mutableStateOf<String?>(null)
        private set
    var assistantError by mutableStateOf<String?>(null)
        private set
    var assistantLoading by mutableStateOf(false)
        private set
    private var assistantJob: Job? = null

    fun resetAssistant() {
        assistantJob?.cancel()
        assistantJob = null
        assistantAnswer = null
        assistantError = null
        assistantLoading = false
    }

    fun askAssistant(procedure: Procedure, question: String) {
        if (question.isBlank()) return
        resetAssistant()
        assistantLoading = true
        assistantJob = viewModelScope.launch {
            try {
                assistantAnswer = withTimeout(30_000L) { assistantRepository.ask(procedure, question) }
            } catch (e: TimeoutCancellationException) {
                assistantError = "A resposta demorou demasiado. Tenta novamente."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                assistantError = "Não foi possível obter uma resposta. Tenta novamente."
            } finally {
                if (kotlin.coroutines.coroutineContext[Job] == assistantJob) assistantLoading = false
            }
        }
    }

    var procedures by mutableStateOf<List<Procedure>>(emptyList())
        private set

    private val _proceduresState = MutableStateFlow<Resource<List<Procedure>>>(Resource.Loading)
    val proceduresState: StateFlow<Resource<List<Procedure>>> = _proceduresState.asStateFlow()

    private val _procedureDetailState = MutableStateFlow<Resource<Procedure?>>(Resource.Loading)
    val procedureDetailState: StateFlow<Resource<Procedure?>> = _procedureDetailState.asStateFlow()

    var selectedCategory by mutableStateOf<String?>(null)
        private set

    var checklistInstances by mutableStateOf<List<ProcedureChecklistInstance>>(emptyList())
        private set
    private var checklistProcedures by mutableStateOf<List<Procedure>>(emptyList())
    var checklistProgressLoaded by mutableStateOf(false)
        private set
    var checklistProgressLoading by mutableStateOf(false)
        private set
    var checklistProgressError by mutableStateOf<String?>(null)
        private set
    var creatingChecklist by mutableStateOf(false)
        private set
    var createChecklistError by mutableStateOf<String?>(null)
        private set

    private val checklistProgressSaveMutex = Mutex()

    val activeChecklists: List<ProcedureChecklistInstance>
        get() = checklistInstances.filter { instance ->
            val total = checklistItemCount(instance)
            instance.isStarted && total > 0 && checklistCompletedCount(instance) < total
        }.sortedBy { it.procedureDateMillis }

    val completedChecklists: List<ProcedureChecklistInstance>
        get() = checklistInstances.filter { instance ->
            val total = checklistItemCount(instance)
            total > 0 && checklistCompletedCount(instance) == total
        }.sortedByDescending { it.procedureDateMillis }

    init {
        loadProcedures()
        loadChecklistProcedures()
        loadChecklistProgress()
    }

    fun selectCategory(category: String?) {
        selectedCategory = if (selectedCategory == category) null else category
        loadProcedures()
    }

    fun loadProcedures() {
        viewModelScope.launch {
            _proceduresState.value = Resource.Loading
            val result = repository.getProcedures(category = selectedCategory)
            if (result is Resource.Success) procedures = result.data
            _proceduresState.value = result
        }
    }

    private fun loadChecklistProcedures() {
        viewModelScope.launch {
            val result = repository.getProcedures()
            if (result is Resource.Success) checklistProcedures = result.data
        }
    }

    fun loadProcedure(slug: String) {
        viewModelScope.launch {
            _procedureDetailState.value = Resource.Loading
            _procedureDetailState.value = repository.getProcedureBySlug(slug)
        }
    }

    fun loadChecklistProgress() {
        if (checklistProgressLoaded || checklistProgressLoading) return
        viewModelScope.launch {
            checklistProgressLoading = true
            checklistProgressError = null
            val userId = authRepository.currentUserId
            if (userId == null) {
                checklistProgressLoaded = true
                checklistProgressLoading = false
                return@launch
            }
            try {
                checklistInstances = repository.getChecklistInstances(userId)
                checklistProgressLoaded = true
            } catch (error: Exception) {
                checklistProgressError = "Não foi possível carregar as checklists."
            } finally {
                checklistProgressLoading = false
            }
        }
    }

    fun findChecklistInstance(instanceId: String): ProcedureChecklistInstance? =
        checklistInstances.firstOrNull { it.id == instanceId }

    fun findProcedure(slug: String): Procedure? =
        checklistProcedures.firstOrNull { it.slug == slug }

    fun checklistItemCount(instance: ProcedureChecklistInstance): Int =
        findProcedure(instance.procedureSlug)?.preparationTimeline?.sumOf { it.checklistItems.size } ?: 0

    fun checklistCompletedCount(instance: ProcedureChecklistInstance): Int {
        val validItemIds = findProcedure(instance.procedureSlug)
            ?.preparationTimeline.orEmpty()
            .flatMap { it.checklistItems }
            .map { it.id }
            .toSet()
        return instance.completedItemIds.intersect(validItemIds).size
    }

    fun isChecklistItemCompleted(instanceId: String, itemId: String): Boolean =
        findChecklistInstance(instanceId)?.completedItemIds?.contains(itemId) == true

    fun createChecklistInstance(procedure: Procedure, procedureDateMillis: Long, onCreated: (String) -> Unit) {
        val userId = authRepository.currentUserId
        if (userId == null) {
            createChecklistError = "Inicia sessão para guardar este procedimento."
            return
        }
        if (creatingChecklist) return

        viewModelScope.launch {
            creatingChecklist = true
            createChecklistError = null
            val instanceId = UUID.randomUUID().toString()
            val dateTitle = SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale("pt", "PT"))
                .format(Date(procedureDateMillis))
            val instance = ProcedureChecklistInstance(
                id = instanceId,
                procedureSlug = procedure.slug,
                procedureTitle = procedure.title,
                title = "${procedure.title} · $dateTitle",
                procedureDateMillis = procedureDateMillis,
                isStarted = true,
                updatedAtMillis = System.currentTimeMillis()
            )
            try {
                repository.saveChecklistInstance(userId, instance)
                checklistInstances = checklistInstances + instance
                onCreated(instanceId)
            } catch (error: Exception) {
                createChecklistError = "Não foi possível guardar o procedimento. Tenta novamente."
            } finally {
                creatingChecklist = false
            }
        }
    }

    fun startChecklist(instanceId: String) {
        updateInstance(instanceId) { it.copy(isStarted = true) }
    }

    fun toggleChecklistItem(instanceId: String, itemId: String) {
        if (!checklistProgressLoaded) return
        updateInstance(instanceId) { instance ->
            val completed = instance.completedItemIds.toMutableSet()
            if (!completed.add(itemId)) completed.remove(itemId)
            instance.copy(completedItemIds = completed)
        }
    }

    fun retryChecklistProgressSave(instanceId: String) {
        viewModelScope.launch { persistChecklistInstance(instanceId) }
    }

    private fun updateInstance(instanceId: String, update: (ProcedureChecklistInstance) -> ProcedureChecklistInstance) {
        if (!checklistProgressLoaded) return
        checklistInstances = checklistInstances.map { instance ->
            if (instance.id == instanceId) update(instance).copy(updatedAtMillis = System.currentTimeMillis()) else instance
        }
        viewModelScope.launch { persistChecklistInstance(instanceId) }
    }

    private suspend fun persistChecklistInstance(instanceId: String) {
        val userId = authRepository.currentUserId ?: return
        checklistProgressSaveMutex.withLock {
            val instance = findChecklistInstance(instanceId) ?: return
            try {
                repository.saveChecklistInstance(userId, instance.copy(updatedAtMillis = System.currentTimeMillis()))
                checklistProgressError = null
            } catch (error: Exception) {
                checklistProgressError = "Não foi possível guardar o progresso. Verifica a ligação e tenta novamente."
            }
        }
    }
}
