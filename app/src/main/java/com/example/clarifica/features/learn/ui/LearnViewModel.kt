package com.example.clarifica.features.learn.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.learn.data.LearnRepository
import com.example.clarifica.features.learn.data.Subtopic
import com.example.clarifica.features.learn.data.Topic
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LearnUiState(
    val topics: List<Topic> = emptyList(),
    val featuredSubtopics: List<Subtopic> = emptyList()
)

@HiltViewModel
class LearnViewModel @Inject constructor(
    private val repository: LearnRepository
) : ViewModel() {

    var topics by mutableStateOf<List<Topic>>(emptyList())
        private set

    var featuredSubtopics by mutableStateOf<List<Subtopic>>(emptyList())
        private set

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
}
