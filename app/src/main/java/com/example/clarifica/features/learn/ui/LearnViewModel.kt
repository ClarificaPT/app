package com.example.clarifica.features.learn.ui

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.features.learn.data.LearnRepository
import com.example.clarifica.features.learn.data.Subtopic
import com.example.clarifica.features.learn.data.Topic
import kotlinx.coroutines.launch

class LearnViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LearnRepository(application)

    var topics by mutableStateOf<List<Topic>>(emptyList())
        private set

    var featuredSubtopics by mutableStateOf<List<Subtopic>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadLearnData()
    }

    fun loadLearnData() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                topics = repository.getTopics()
                featuredSubtopics = repository.getFeaturedSubtopics()
            } catch (e: Exception) {
                errorMessage = "Erro ao carregar conteúdos educativos."
            } finally {
                isLoading = false
            }
        }
    }
}
