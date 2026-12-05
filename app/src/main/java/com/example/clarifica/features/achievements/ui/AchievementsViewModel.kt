package com.example.clarifica.features.achievements.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.achievements.data.AchievementRepository
import com.example.clarifica.features.achievements.data.Badge
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AchievementsViewModel @Inject constructor(
    private val repository: AchievementRepository
) : ViewModel() {

    var totalXp by mutableIntStateOf(repository.getTotalXp())
        private set

    private val _badgesState = MutableStateFlow<Resource<List<Badge>>>(Resource.Loading)
    val badgesState: StateFlow<Resource<List<Badge>>> = _badgesState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _badgesState.value = Resource.Loading
            totalXp = repository.getTotalXp()
            val result = repository.getBadges()
            _badgesState.value = result
        }
    }
}
