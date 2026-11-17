package com.example.clarifica.features.achievements.data

data class Badge(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val requiredCount: Int,
    val currentCount: Int = 0,
    val isUnlocked: Boolean = false,
    val xpReward: Int = 100
)

data class UserProgress(
    val totalXp: Int = 0,
    val quizzesCompleted: Int = 0,
    val articlesRead: Int = 0,
    val streakDays: Int = 1
)
