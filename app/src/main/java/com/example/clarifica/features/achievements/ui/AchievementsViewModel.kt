package com.example.clarifica.features.achievements.ui

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.clarifica.features.achievements.data.AchievementRepository
import com.example.clarifica.features.achievements.data.Badge
import kotlinx.coroutines.launch

class AchievementsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AchievementRepository(application)

    var totalXp by mutableStateOf(repository.getTotalXp())
        private set

    var badges by mutableStateOf<List<Badge>>(emptyList())
        private set

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            totalXp = repository.getTotalXp()
            badges = repository.getBadges()
        }
    }
}
