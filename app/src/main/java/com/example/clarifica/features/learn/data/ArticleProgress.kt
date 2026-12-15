package com.example.clarifica.features.learn.data

data class ArticleProgress(
    val subtopicSlug: String = "",
    val updatedAtMillis: Long = 0L,
    val isStarted: Boolean = false,
    val currentSectionIndex: Int = 0,
    val furthestSectionIndex: Int = 0,
    val completedSectionIds: Set<String> = emptySet(),
    val checklistAnswers: Map<String, Boolean> = emptyMap(),
    val quizAnswers: Map<String, String> = emptyMap(),
    val isCompleted: Boolean = false
)
