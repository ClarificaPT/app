package com.example.clarifica.features.learn.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.data.auth.AuthRepository
import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.learn.data.ArticleProgress
import com.example.clarifica.features.learn.data.LearnRepository
import com.example.clarifica.features.learn.data.Subtopic
import com.example.clarifica.features.learn.data.Topic
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

data class LearnUiState(
    val topics: List<Topic> = emptyList(),
    val featuredSubtopics: List<Subtopic> = emptyList()
)

@HiltViewModel
class LearnViewModel @Inject constructor(
    private val repository: LearnRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    var topics by mutableStateOf<List<Topic>>(emptyList())
        private set

    var featuredSubtopics by mutableStateOf<List<Subtopic>>(emptyList())
        private set

    var articleProgress by mutableStateOf<Map<String, ArticleProgress>>(emptyMap())
        private set

    var loadedArticleProgress by mutableStateOf<Set<String>>(emptySet())
        private set

    var incompleteArticleProgress by mutableStateOf<List<ArticleProgress>>(emptyList())
        private set

    var articleProgressObservationLoaded by mutableStateOf(false)
        private set

    private val loadingProgressFor = mutableSetOf<String>()
    private val startProgressOnLoad = mutableSetOf<String>()
    private val progressSaveMutex = Mutex()
    private var progressObservationUserId: String? = null

    private val _uiState = MutableStateFlow<Resource<LearnUiState>>(Resource.Loading)
    val uiState: StateFlow<Resource<LearnUiState>> = _uiState.asStateFlow()

    init {
        loadLearnData()
    }

    fun loadLearnData() {
        viewModelScope.launch {
            _uiState.value = Resource.Loading

            val topicsRes = repository.getTopics()
            val featuredRes = repository.getFeaturedSubtopics()

            if (topicsRes is Resource.Success && featuredRes is Resource.Success) {
                topics = topicsRes.data
                featuredSubtopics = featuredRes.data
                _uiState.value = Resource.Success(
                    LearnUiState(
                        topics = topics,
                        featuredSubtopics = featuredSubtopics
                    )
                )
            } else {
                val errorMsg = (topicsRes as? Resource.Error)?.message
                    ?: (featuredRes as? Resource.Error)?.message
                    ?: "Erro ao carregar conteúdos educativos."
                _uiState.value = Resource.Error(errorMsg)
            }
        }
    }

    fun observeArticleProgress() {
        val userId = authRepository.currentUserId
        if (userId == null) {
            articleProgressObservationLoaded = true
            return
        }
        if (progressObservationUserId == userId) return
        progressObservationUserId = userId
        viewModelScope.launch {
            runCatching {
                repository.observeArticleProgress(userId).collect { progressList ->
                    articleProgress = articleProgress + progressList.associateBy { it.subtopicSlug }
                    loadedArticleProgress = loadedArticleProgress + progressList.map { it.subtopicSlug }
                    incompleteArticleProgress = progressList
                        .filter { it.isStarted && !it.isCompleted }
                        .sortedByDescending { it.updatedAtMillis }
                    articleProgressObservationLoaded = true
                }
            }
            articleProgressObservationLoaded = true
        }
    }

    fun loadArticleProgress(subtopicSlug: String, startIfMissing: Boolean = false) {
        if (startIfMissing) startProgressOnLoad.add(subtopicSlug)
        if (subtopicSlug in loadedArticleProgress) {
            if (startIfMissing) startArticleProgress(subtopicSlug)
            return
        }
        if (!loadingProgressFor.add(subtopicSlug)) return
        viewModelScope.launch {
            try {
                val userId = authRepository.currentUserId
                val progress = if (userId == null) null else {
                    repository.getArticleProgress(userId, subtopicSlug)
                }
                val shouldStart = startProgressOnLoad.remove(subtopicSlug)
                val resolvedProgress = (progress ?: ArticleProgress()).let { existing ->
                    if (shouldStart) existing.copy(isStarted = true) else existing
                }
                articleProgress = articleProgress + (subtopicSlug to resolvedProgress)
                if (shouldStart && userId != null && progress?.isStarted != true) {
                    viewModelScope.launch {
                        persistProgress(userId, subtopicSlug, resolvedProgress)
                    }
                }
            } catch (_: Exception) {
                // Progress is optional: keep the learning content usable if offline or unavailable.
                val shouldStart = startProgressOnLoad.remove(subtopicSlug)
                val fallback = ArticleProgress(isStarted = shouldStart)
                articleProgress = articleProgress + (subtopicSlug to fallback)
                val userId = authRepository.currentUserId
                if (shouldStart && userId != null) {
                    viewModelScope.launch { persistProgress(userId, subtopicSlug, fallback) }
                }
            } finally {
                loadingProgressFor.remove(subtopicSlug)
                loadedArticleProgress = loadedArticleProgress + subtopicSlug
            }
        }
    }

    private fun startArticleProgress(subtopicSlug: String) {
        val current = articleProgress[subtopicSlug] ?: ArticleProgress()
        if (current.isStarted) return
        val started = current.copy(isStarted = true)
        articleProgress = articleProgress + (subtopicSlug to started)
        val userId = authRepository.currentUserId ?: return
        viewModelScope.launch { persistProgress(userId, subtopicSlug, started) }
    }

    fun updateArticleProgress(subtopicSlug: String, update: (ArticleProgress) -> ArticleProgress) {
        if (subtopicSlug !in loadedArticleProgress) return
        val updated = update(articleProgress[subtopicSlug] ?: ArticleProgress()).copy(isStarted = true)
        articleProgress = articleProgress + (subtopicSlug to updated)
        val userId = authRepository.currentUserId ?: return
        viewModelScope.launch {
            persistProgress(userId, subtopicSlug, updated)
        }
    }

    fun resetArticleProgress(subtopicSlug: String) {
        if (subtopicSlug !in loadedArticleProgress) return
        val reset = ArticleProgress(isStarted = true)
        articleProgress = articleProgress + (subtopicSlug to reset)
        val userId = authRepository.currentUserId ?: return
        viewModelScope.launch { persistProgress(userId, subtopicSlug, reset) }
    }

    private suspend fun persistProgress(userId: String, subtopicSlug: String, progress: ArticleProgress) {
        progressSaveMutex.withLock {
            runCatching { repository.saveArticleProgress(userId, subtopicSlug, progress) }
        }
    }
}
