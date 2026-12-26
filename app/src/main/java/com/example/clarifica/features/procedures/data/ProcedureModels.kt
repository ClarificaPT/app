package com.example.clarifica.features.procedures.data

data class Procedure(
    val slug: String,
    val title: String,
    val category: String,
    val summary: String,
    val description: String,
    val durationInfo: String = "",
    val requiresFasting: Boolean = false,
    val fastingHours: Int? = null,
    val requiresCompanion: Boolean = false,
    val anesthesiaInfo: String = "",
    val imageUrl: String = "",
    val leafletPdfUrl: String = "",
    val verifiedBy: String = "",
    val reviewedAtMillis: Long? = null,
    val version: Int = 1,
    val isPublished: Boolean = false,
    val preparationTimeline: List<PrepStep> = emptyList(),
    val prosAndCons: List<ProcedureProsAndCon> = emptyList(),
    val tags: List<String> = emptyList()
)

data class PrepStep(
    val id: String,
    val phase: String,
    val title: String,
    val description: String,
    val isMandatory: Boolean,
    val order: Int,
    val checklistItems: List<PrepChecklistItem> = emptyList()
)

data class PrepChecklistItem(
    val id: String,
    val text: String,
    val details: String = "",
    val isMandatory: Boolean = false,
    val order: Int = 0
)

data class ProcedureProsAndCon(
    val id: String,
    val type: String,
    val title: String,
    val description: String,
    val order: Int
)

data class ProcedureChecklistInstance(
    val id: String,
    val procedureSlug: String,
    val procedureTitle: String = "",
    val title: String = "",
    val procedureDateMillis: Long = 0L,
    val completedItemIds: Set<String> = emptySet(),
    val isStarted: Boolean = true,
    val updatedAtMillis: Long = 0L
)
