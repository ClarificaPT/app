package com.example.clarifica.features.questions.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.data.auth.AuthRepository
import com.example.clarifica.features.questions.data.ConsultationQuestion
import com.example.clarifica.features.questions.data.QuestionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class QuestionsViewModel @Inject constructor(
    private val repository: QuestionRepository,
    private val auth: AuthRepository
) : ViewModel() {
    var questions by mutableStateOf<List<ConsultationQuestion>>(emptyList())
        private set
    var loading by mutableStateOf(true)
        private set
    var saving by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    private var observation: Job? = null

    init { reload() }

    fun reload() {
        observation?.cancel()
        loading = true
        error = null
        val user = auth.currentUserId
        if (user == null) {
            questions = emptyList()
            loading = false
            error = "Inicie sessão para consultar as perguntas."
            return
        }
        observation = viewModelScope.launch {
            try {
                repository.observe(user).collect { questions = it; loading = false }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                loading = false
                error = "Não foi possível carregar as perguntas."
            }
        }
    }

    private fun write(action: suspend (String) -> Unit, done: () -> Unit = {}) {
        if (saving) return
        val user = auth.currentUserId ?: run { error = "Inicie sessão para guardar."; return }
        saving = true
        error = null
        viewModelScope.launch {
            try {
                action(user)
                done()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                error = "Não foi possível guardar a alteração. Tente novamente."
            } finally { saving = false }
        }
    }

    fun save(text: String, context: String, existing: ConsultationQuestion?, done: () -> Unit) {
        val clean = text.trim().take(1000)
        if (clean.isBlank()) return
        val question = ConsultationQuestion(existing?.id ?: UUID.randomUUID().toString(), clean,
            existing?.context ?: context.take(200), existing?.answered ?: false,
            existing?.createdAt ?: System.currentTimeMillis())
        write({ repository.save(it, question) }, done)
    }

    fun toggle(question: ConsultationQuestion) =
        write({ repository.save(it, question.copy(answered = !question.answered)) })

    fun delete(id: String) = write({ repository.delete(it, id) })
}
