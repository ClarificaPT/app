package com.example.clarifica.features.learn.data

data class Topic(
    val slug: String,
    val title: String,
    val description: String,
    val icon: String = "heart",
    val subtopicsCount: Int = 0,
    val subtopics: List<Subtopic> = emptyList()
)

data class Subtopic(
    val slug: String,
    val topicSlug: String,
    val title: String,
    val summary: String,
    val readTimeMinutes: Int = 5,
    val isFeatured: Boolean = false,
    val contentModules: List<ContentModule> = emptyList(),
    val clinicalAlerts: List<String> = emptyList(),
    val checklist: List<String> = emptyList(),
    val quiz: Quiz? = null
)

data class ContentModule(
    val heading: String,
    val body: String
)

data class Quiz(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)
