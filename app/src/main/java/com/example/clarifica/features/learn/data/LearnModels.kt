package com.example.clarifica.features.learn.data

data class Topic(
    val id: String = "",
    val slug: String,
    val title: String,
    val description: String,
    val icon: String = "BookOpenCheck",
    val color: String = "#0284c7",
    val order: Int = 0,
    val isPublished: Boolean = false,
    val subtopicsCount: Int = 0,
    val subtopics: List<Subtopic> = emptyList()
)

data class Subtopic(
    val id: String = "",
    val topicId: String = "",
    val slug: String,
    val topicSlug: String = "",
    val title: String,
    val summary: String,
    val readingTimeMins: Int = 5,
    val readTimeMinutes: Int = 5, // alias for compatibility
    val level: String = "ESSENTIAL",
    val order: Int = 0,
    val isFeatured: Boolean = false,
    val isPublished: Boolean = false,
    val pageSections: List<PageSection> = emptyList(),
    // Backward compatibility helpers for UI
    val contentModules: List<ContentModule> = emptyList(),
    val clinicalAlerts: List<String> = emptyList(),
    val checklist: List<String> = emptyList(),
    val quiz: Quiz? = null
)

data class PageSection(
    val id: String = "",
    val subtopicId: String = "",
    val title: String = "",
    val type: String = "RICH_TEXT", // RICH_TEXT, VIDEO, IMAGE, FILE_DOWNLOAD, ALERT_BOX, EMERGENCY_CTA, CHECKLIST, STEP_BY_STEP, MYTH_VS_FACT, FAQ, QUIZ
    val order: Int = 0,
    val textModule: TextModule? = null,
    val mediaModule: MediaModule? = null,
    val alertModule: AlertModule? = null,
    val items: List<SectionItem> = emptyList(),
    val quiz: Quiz? = null
)

data class TextModule(
    val id: String = "",
    val sectionId: String = "",
    val markdown: String = ""
)

data class MediaModule(
    val id: String = "",
    val sectionId: String = "",
    val url: String = "",
    val type: String = "",
    val caption: String = ""
)

data class AlertModule(
    val id: String = "",
    val sectionId: String = "",
    val title: String = "",
    val message: String = "",
    val variant: String = ""
)

data class SectionItem(
    val id: String = "",
    val title: String = "",
    val text: String = "",
    val description: String = "",
    val isChecked: Boolean = false
)

data class Quiz(
    val id: String = "",
    val sectionId: String = "",
    val description: String = "",
    val questions: List<QuizQuestion> = emptyList(),
    // Backward compatibility for old Quiz structure:
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanation: String = ""
)

data class QuizQuestion(
    val id: String = "",
    val quizId: String = "",
    val order: Int = 0,
    val question: String = "",
    val options: List<QuizOption> = emptyList()
)

data class QuizOption(
    val id: String = "",
    val questionId: String = "",
    val order: Int = 0,
    val text: String = "",
    val isCorrect: Boolean = false,
    val feedback: String = ""
)

// Legacy ContentModule for older UI references if needed
data class ContentModule(
    val heading: String,
    val body: String
)
