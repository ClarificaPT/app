package com.example.clarifica.features.learn.ui

import com.example.clarifica.features.learn.data.ArticleProgress
import com.example.clarifica.features.learn.data.ContentModule
import com.example.clarifica.features.learn.data.PageSection
import com.example.clarifica.features.learn.data.Quiz
import com.example.clarifica.features.learn.data.SectionItem
import com.example.clarifica.features.learn.data.Subtopic

internal data class ArticleStep(
    val id: String,
    val title: String,
    val section: PageSection? = null,
    val contentModule: ContentModule? = null,
    val alerts: List<String>? = null,
    val checklist: List<String>? = null,
    val quiz: Quiz? = null,
    val quizQuestionId: String? = null,
    val requiresAnswer: Boolean = false
)

internal fun ArticleStep.isComplete(progress: ArticleProgress): Boolean {
    val checklistSection = section
    if (checklistSection != null && checklistSection.type.trim().equals("CHECKLIST", true)) {
        val visibleItems = checklistSection.items.filter { it.visibleText().isNotBlank() }
        val itemIds = visibleItems.mapIndexed { index, item ->
            checklistItemProgressId(id, item, index)
        }
        return if (itemIds.isEmpty()) id in progress.completedSectionIds
        else visibleItems.indices.all { index ->
            progress.checklistAnswers[itemIds[index]] ?: visibleItems[index].isChecked
        }
    }
    checklist?.let { items ->
        val itemIds = items.indices.map { "legacy-checklist-$it" }
        if (itemIds.isNotEmpty()) return itemIds.all { progress.checklistAnswers[it] == true }
    }
    return id in progress.completedSectionIds || quizQuestionId?.let(progress.quizAnswers::containsKey) == true
}

internal data class SubtopicProgressSummary(
    val totalSteps: Int,
    val completedSteps: Int,
    val isCompleted: Boolean
) {
    val fraction: Float
        get() = if (totalSteps == 0) 0f else completedSteps.toFloat() / totalSteps

    val label: String
        get() = if (isCompleted) {
            "Concluído · $totalSteps/$totalSteps etapas"
        } else {
            "$completedSteps/$totalSteps etapas concluídas"
        }
}

internal fun Subtopic.progressSummary(progress: ArticleProgress): SubtopicProgressSummary {
    val steps = buildArticleSteps(this)
    val totalSteps = steps.size
    val completedSteps = if (progress.isCompleted) totalSteps else {
        steps.count { it.isComplete(progress) }
    }
    return SubtopicProgressSummary(totalSteps, completedSteps, progress.isCompleted)
}

internal fun checklistItemProgressId(sectionId: String, item: SectionItem, index: Int): String =
    item.id.ifBlank { "$sectionId:item-${index + 1}" }

internal fun buildArticleSteps(subtopic: Subtopic): List<ArticleStep> {
    if (subtopic.pageSections.isNotEmpty()) {
        return subtopic.pageSections.flatMapIndexed { index, section ->
            val quiz = section.quiz
            val questions = if (section.type.trim().equals("QUIZ", true)) {
                quiz?.questions.orEmpty().filter { question -> question.options.any { it.text.isNotBlank() } }
            } else emptyList()

            if (questions.isEmpty()) {
                listOf(
                    ArticleStep(
                        id = section.id.ifBlank { "section-${index + 1}" },
                        title = section.title.ifBlank { sectionTypeTitle(section.type, index) },
                        section = section,
                        quizQuestionId = quiz?.questionIds()?.singleOrNull(),
                        requiresAnswer = when (section.type.trim().uppercase()) {
                            "QUIZ" -> quiz.hasAnswerOptions()
                            "CHECKLIST" -> section.items.any { it.visibleText().isNotBlank() }
                            else -> false
                        }
                    )
                )
            } else {
                questions.mapIndexed { questionIndex, question ->
                    val questionId = question.id.takeIf(String::isNotBlank)
                        ?: quiz?.id?.takeIf(String::isNotBlank)?.let { "$it:question-${questionIndex + 1}" }
                        ?: "question-${questionIndex + 1}"
                    val questionQuiz = quiz!!.copy(
                        questions = listOf(question.copy(id = questionId)),
                        question = "",
                        options = emptyList()
                    )
                    val questionSection = section.copy(quiz = questionQuiz)
                    val sectionTitle = section.title.ifBlank { "Quiz ${index + 1}" }
                    ArticleStep(
                        id = "${section.id.ifBlank { "section-${index + 1}" }}:question:$questionId",
                        title = "$sectionTitle · Pergunta ${questionIndex + 1}/${questions.size}",
                        section = questionSection,
                        quizQuestionId = questionId,
                        requiresAnswer = true
                    )
                }
            }
        }
    }
    return buildList {
        subtopic.clinicalAlerts.filter(String::isNotBlank).takeIf { it.isNotEmpty() }?.let { add(ArticleStep("legacy-alerts", "Alertas importantes", alerts = it)) }
        subtopic.contentModules.forEach { module ->
            add(ArticleStep("legacy-content-${size + 1}", module.heading.ifBlank { "Informação" }, contentModule = module))
        }
        subtopic.checklist.filter(String::isNotBlank).takeIf { it.isNotEmpty() }?.let {
            add(ArticleStep("legacy-checklist", "Lista de verificação", checklist = it, requiresAnswer = true))
        }
        subtopic.quiz?.let { add(ArticleStep("legacy-quiz", "Quiz de conhecimento", quiz = it, requiresAnswer = it.hasAnswerOptions())) }
        if (isEmpty()) add(ArticleStep("legacy-intro", subtopic.title, contentModule = ContentModule(subtopic.title, subtopic.summary)))
    }
}

private fun sectionTypeTitle(type: String, index: Int): String = when (type.trim().uppercase()) {
    "RICH_TEXT" -> "Informação ${index + 1}"
    "ALERT_BOX", "EMERGENCY_CTA" -> "Alerta importante"
    "CHECKLIST" -> "Lista de verificação"
    "STEP_BY_STEP" -> "Passo a passo"
    "MYTH_VS_FACT" -> "Mito ou facto"
    "FAQ" -> "Perguntas frequentes"
    "QUIZ" -> "Quiz de conhecimento"
    "VIDEO" -> "Vídeo"
    "IMAGE" -> "Imagem"
    "FILE_DOWNLOAD" -> "Documento"
    else -> "Secção ${index + 1}"
}

internal fun Quiz?.hasAnswerOptions(): Boolean = this?.let { quiz ->
    quiz.options.any(String::isNotBlank) || quiz.questions.any { question -> question.options.any { it.text.isNotBlank() } }
} == true

internal fun Quiz.questionIds(): List<String> =
    questions.filter { it.options.any { option -> option.text.isNotBlank() } }
        .mapIndexed { index, question ->
            question.id.takeIf(String::isNotBlank)
                ?: id.takeIf(String::isNotBlank)?.let { "$it:question-${index + 1}" }
                ?: "question-${index + 1}"
        }
        .ifEmpty {
            if (options.any(String::isNotBlank)) listOf(id.takeIf(String::isNotBlank)?.let { "$it:question-1" } ?: "question-1") else emptyList()
        }

internal fun firstAvailableText(vararg values: String?): String =
    values.firstOrNull { !it.isNullOrBlank() }?.trim().orEmpty()

internal fun SectionItem.visibleText(): String = firstAvailableText(text, description, title)

internal fun PageSection.fallbackBody(): String = firstAvailableText(
    textModule?.markdown,
    alertModule?.message,
    mediaModule?.caption,
    items.mapNotNull { it.visibleText().takeIf(String::isNotBlank) }.joinToString("\n")
).ifBlank { "Este conteúdo não tem texto adicional." }
