package com.example.clarifica.features.health.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.data.auth.AuthRepository
import com.example.clarifica.features.health.data.*
import com.example.clarifica.features.medications.data.MedicationDoseLog
import com.example.clarifica.features.medications.data.MedicationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

internal fun healthDateKey(time: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(time))
internal fun healthDayOffset(time: Long, offset: Int): Long = Calendar.getInstance().apply {
    timeInMillis = time
    add(Calendar.DAY_OF_YEAR, offset)
}.timeInMillis

@HiltViewModel
class HealthToolsViewModel @Inject constructor(
    private val tools: HealthToolsRepository,
    private val medications: MedicationRepository,
    private val auth: AuthRepository
) : ViewModel() {
    var logs by mutableStateOf<List<MedicationDoseLog>>(emptyList())
        private set
    var stocks by mutableStateOf<List<StockEntry>>(emptyList())
        private set
    var diary by mutableStateOf<List<DiaryEntry>>(emptyList())
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var logsLoaded by mutableStateOf(false)
        private set
    var diaryLoaded by mutableStateOf(false)
        private set
    var stockLoaded by mutableStateOf(false)
        private set
    var saving by mutableStateOf(false)
        private set
    var logsFailed by mutableStateOf(false)
        private set
    var diaryFailed by mutableStateOf(false)
        private set
    var stockFailed by mutableStateOf(false)
        private set
    private var jobs = mutableListOf<Job>()
    val endMillis = System.currentTimeMillis()
    val startMillis = healthDayOffset(endMillis, -29)

    init { reload() }

    fun reload() {
        jobs.forEach { it.cancel() }
        jobs.clear()
        logsLoaded = false; diaryLoaded = false; stockLoaded = false
        logsFailed = false; diaryFailed = false; stockFailed = false
        error = null
        val user = auth.currentUserId
        if (user == null) {
            logsFailed = true; diaryFailed = true; stockFailed = true
            error = "Inicie sessão para consultar os seus dados."
        } else {
            jobs += viewModelScope.launch {
                medications.observeDoseLogs(user, healthDateKey(startMillis), healthDateKey(endMillis))
                    .catch { logsFailed = true; error = "Não foi possível carregar as tomas." }
                    .collect { logs = it; logsLoaded = true }
            }
            jobs += viewModelScope.launch {
                tools.stock(user).catch { stockFailed = true; error = "Não foi possível carregar o stock." }
                    .collect { stocks = it; stockLoaded = true }
            }
            jobs += viewModelScope.launch {
                tools.diary(user).catch { diaryFailed = true; error = "Não foi possível carregar o diário." }
                    .collect { diary = it.sortedByDescending { entry -> entry.dateMillis }; diaryLoaded = true }
            }
        }
    }

    private fun write(action: suspend (String) -> Unit, done: () -> Unit) {
        val user = auth.currentUserId ?: run { error = "Inicie sessão para guardar."; return }
        if (saving) return
        saving = true
        viewModelScope.launch {
            try {
                action(user)
                error = null
                done()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                error = "Não foi possível guardar. Tente novamente."
            } finally { saving = false }
        }
    }

    fun saveStock(slug: String, quantity: Int, threshold: Int, unit: String, done: () -> Unit) {
        if (slug.isBlank() || quantity < 0 || threshold < 0 || unit.isBlank()) return
        write({ tools.saveStock(it, StockEntry(slug, quantity, threshold, unit.trim())) }, done)
    }

    fun saveDiary(id: String?, mood: String, note: String, done: () -> Unit) {
        if (mood.isBlank() && note.isBlank()) return
        val existing = diary.firstOrNull { it.id == id }
        val entry = DiaryEntry(id ?: UUID.randomUUID().toString(), existing?.dateMillis ?: System.currentTimeMillis(),
            mood, note.trim().take(4000))
        write({ tools.saveDiary(it, entry) }, done)
    }

    fun restoreDiary(entry: DiaryEntry, done: () -> Unit) = write({ tools.saveDiary(it, entry) }, done)

    fun deleteDiary(id: String, done: () -> Unit) = write({ tools.deleteDiary(it, id) }, done)
    fun dismissError() { error = null }
}
