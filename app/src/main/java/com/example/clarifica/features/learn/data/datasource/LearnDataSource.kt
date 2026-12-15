package com.example.clarifica.features.learn.data.datasource

import android.content.Context
import android.util.Log
import com.example.clarifica.features.learn.data.*
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.*
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

private fun Map<*, *>.readText(vararg keys: String): String =
    keys.firstNotNullOfOrNull { key -> (this[key] as? String)?.takeIf(String::isNotBlank) }.orEmpty()

private fun Map<*, *>.readItems(vararg keys: String): List<*> {
    val value = keys.firstNotNullOfOrNull { key ->
        this[key]?.takeUnless { candidate ->
            when (candidate) {
                is String -> candidate.isBlank()
                is List<*> -> candidate.isEmpty()
                is Map<*, *> -> candidate.isEmpty()
                else -> false
            }
        }
    } ?: return emptyList<Any>()

    return when (value) {
        is List<*> -> value
        is String -> listOf(value)
        is Map<*, *> -> {
            val nestedItems = listOf(
                "items", "checklist", "checklistItems", "checklistModule", "steps", "stepItems", "stepByStepModule",
                "questions", "faqModule", "faqs", "myths", "facts", "mythVsFactModule", "options", "entries", "contentItems", "list", "data"
            )
                .firstNotNullOfOrNull { key ->
                    when (val nested = value[key]) {
                        is List<*> -> nested.takeIf { it.isNotEmpty() }
                        is Map<*, *> -> nested.values.toList().takeIf { it.isNotEmpty() }
                        else -> null
                    }
                }
            if (nestedItems != null) return nestedItems

            val itemFields = setOf("id", "title", "question", "questionText", "text", "primaryText", "secondaryText", "description", "label", "name", "myth", "fact", "answer", "content", "body", "items")
            if (value.keys.any { it.toString() in itemFields }) {
                listOf(value)
            } else {
                value.entries
                    .sortedBy { entry ->
                        val explicitOrder = ((entry.value as? Map<*, *>)?.get("order") as? Number)?.toInt()
                        explicitOrder ?: entry.key.toString().toIntOrNull() ?: Int.MAX_VALUE
                    }
                    .map { it.value }
            }
        }
        else -> emptyList<Any>()
    }
}

interface LearnDataSource {
    suspend fun fetchTopics(): List<Topic>
    suspend fun fetchFeaturedSubtopics(): List<Subtopic>
}

class LearnDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val httpClient: HttpClient,
    @param:ApplicationContext private val context: Context
) : LearnDataSource {

    companion object {
        private const val TAG = "LearnDataSource"
    }

    override suspend fun fetchTopics(): List<Topic> = suspendCancellableCoroutine { continuation ->
        Log.d(TAG, "Starting fetchTopics from Firestore collection 'topics'...")
        firestore.collection("topics")
            .get()
            .addOnSuccessListener { topicSnapshot ->
                val topicDocs = topicSnapshot.documents
                Log.d(TAG, "Successfully fetched ${topicDocs.size} topics from Firestore.")
                for (doc in topicDocs) {
                    Log.d(TAG, "Topic doc id: ${doc.id}, data: ${doc.data}")
                }

                if (topicDocs.isEmpty()) {
                    Log.w(TAG, "No documents found in 'topics' collection.")
                    continuation.resume(emptyList())
                    return@addOnSuccessListener
                }

                // Fetch subtopics from Firestore
                Log.d(TAG, "Fetching subtopics collection...")
                firestore.collection("subtopics")
                    .get()
                    .addOnSuccessListener { subtopicSnapshot ->
                        val subtopicDocs = subtopicSnapshot.documents
                        Log.d(TAG, "Successfully fetched ${subtopicDocs.size} subtopics from Firestore.")
                        for (doc in subtopicDocs) {
                            Log.d(TAG, "Subtopic doc id: ${doc.id}, data: ${doc.data}")
                        }

                        // Fetch pageSections from Firestore
                        Log.d(TAG, "Fetching pageSections collection...")
                        firestore.collection("pageSections")
                            .get()
                            .addOnSuccessListener { sectionSnapshot ->
                                val sectionDocs = sectionSnapshot.documents
                                Log.d(TAG, "Successfully fetched ${sectionDocs.size} pageSections from Firestore.")

                                val allSections = sectionDocs.map { doc ->
                                    val data = doc.data ?: emptyMap()
                                    val payload = (data["data"] as? Map<*, *>) ?: data
                                    val textModuleMap = payload["textModule"] as? Map<*, *>
                                        ?: payload["textContent"] as? Map<*, *>
                                        ?: payload["richText"] as? Map<*, *>
                                        ?: data["textModule"] as? Map<*, *>
                                    val textModule = textModuleMap?.let {
                                        TextModule(
                                            id = it["id"] as? String ?: "",
                                            sectionId = it["sectionId"] as? String ?: "",
                                            markdown = it.readText("markdown", "text", "content", "body")
                                                .ifBlank { payload.readText("markdown", "content", "text", "body") }
                                                .ifBlank { data.readText("markdown", "content", "text", "body") }
                                        )
                                    } ?: payload.readText("textModule", "textContent", "richText", "markdown", "content", "text", "body")
                                        .ifBlank { data.readText("textModule", "markdown", "content", "text", "body") }
                                        .takeIf(String::isNotBlank)?.let { markdown -> TextModule(markdown = markdown) }

                                    val mediaModuleMap = payload["mediaModule"] as? Map<*, *>
                                        ?: payload["media"] as? Map<*, *>
                                        ?: data["mediaModule"] as? Map<*, *>
                                    val mediaModule = mediaModuleMap?.let {
                                        MediaModule(
                                            id = it["id"] as? String ?: "",
                                            sectionId = it["sectionId"] as? String ?: "",
                                            url = it.readText("url", "downloadUrl", "fileUrl", "src")
                                                .ifBlank { payload.readText("url", "downloadUrl", "fileUrl", "src") }
                                                .ifBlank { data.readText("url", "downloadUrl", "fileUrl", "src") },
                                            type = it["type"] as? String ?: "",
                                            caption = it.readText("caption", "description", "altText", "text")
                                                .ifBlank { payload.readText("caption", "description", "altText") }
                                                .ifBlank { data.readText("caption", "description", "altText") }
                                        )
                                    } ?: payload.readText("mediaModule", "media", "url", "downloadUrl", "fileUrl", "src")
                                        .ifBlank { data.readText("mediaModule", "url", "downloadUrl", "fileUrl", "src") }
                                        .takeIf(String::isNotBlank)?.let { url -> MediaModule(url = url, caption = payload.readText("caption", "description").ifBlank { data.readText("caption", "description") }) }

                                    val alertModuleMap = payload["alertModule"] as? Map<*, *>
                                        ?: payload["alert"] as? Map<*, *>
                                        ?: data["alertModule"] as? Map<*, *>
                                    val alertModule = alertModuleMap?.let {
                                        AlertModule(
                                            id = it["id"] as? String ?: "",
                                            sectionId = it["sectionId"] as? String ?: "",
                                            title = it.readText("title", "label").ifBlank { payload.readText("alertTitle", "title") },
                                            message = it.readText("message", "text", "description", "body", "content")
                                                .ifBlank { payload.readText("message", "alert", "alertText", "description", "body") }
                                                .ifBlank { data.readText("message", "alert", "alertText", "description", "body") },
                                            variant = it["variant"] as? String ?: ""
                                        )
                                    } ?: payload.readText("message", "alertModule", "alert", "alertText")
                                        .ifBlank { data.readText("message", "alertModule", "alert", "alertText") }
                                        .takeIf(String::isNotBlank)?.let { message -> AlertModule(title = payload.readText("alertTitle", "title"), message = message) }

                                    val itemKeys = arrayOf(
                                        "items", "checklist", "checklistItems", "steps", "stepItems",
                                        "checklistModule", "stepByStepModule", "questions", "faqModule", "faqs",
                                        "myths", "facts", "mythVsFactModule", "entries", "contentItems", "content", "list"
                                    )
                                    val rawItems = payload.readItems(*itemKeys).ifEmpty { data.readItems(*itemKeys) }
                                    val items = rawItems?.mapIndexedNotNull { itemIndex, itemObj ->
                                        when (itemObj) {
                                            is String -> SectionItem(id = itemIndex.toString(), text = itemObj)
                                            is Map<*, *> -> SectionItem(
                                                id = itemObj["id"] as? String ?: itemIndex.toString(),
                                                title = itemObj.readText("primaryText", "title", "question", "questionText", "myth", "label", "name"),
                                                text = itemObj.readText("primaryText", "text", "content", "body", "answer", "answerText", "fact", "value", "description", "detail", "instruction", "step", "item"),
                                                description = itemObj.readText("secondaryText", "description", "answer", "answerText", "fact"),
                                                isChecked = itemObj["isChecked"] as? Boolean ?: false
                                            )
                                            else -> null
                                        }
                                    } ?: emptyList()

                                    val quizMap = payload["quiz"] as? Map<*, *> ?: data["quiz"] as? Map<*, *>
                                    val quiz = quizMap?.let { qMap ->
                                        val rawQuestions = qMap.readItems("questions")
                                        val questions = rawQuestions?.mapNotNull { qObj ->
                                            val qItemMap = qObj as? Map<*, *>
                                            qItemMap?.let { qi ->
                                                val rawOpts = qi.readItems("options")
                                                val options = rawOpts?.mapIndexedNotNull { optionIndex, oObj ->
                                                    when (oObj) {
                                                        is String -> QuizOption(order = optionIndex, text = oObj)
                                                        is Map<*, *> -> QuizOption(
                                                            id = oObj["id"] as? String ?: "",
                                                            questionId = oObj["questionId"] as? String ?: "",
                                                            order = (oObj["order"] as? Number)?.toInt() ?: optionIndex,
                                                            text = oObj.readText("text", "title", "label", "answer", "answerText"),
                                                            isCorrect = oObj["isCorrect"] as? Boolean ?: false,
                                                            feedback = oObj["feedback"] as? String ?: ""
                                                        )
                                                        else -> null
                                                    }
                                                } ?: emptyList()

                                                QuizQuestion(
                                                    id = qi["id"] as? String ?: "",
                                                    quizId = qi["quizId"] as? String ?: "",
                                                    order = (qi["order"] as? Number)?.toInt() ?: 0,
                                                    question = qi.readText("question", "questionText", "text"),
                                                    options = options
                                                )
                                            }
                                        } ?: emptyList()
                                        val legacyOptions = qMap.readItems("options").mapNotNull { option ->
                                            val text = when (option) {
                                                is String -> option
                                                is Map<*, *> -> option.readText("text", "title", "label", "answer", "answerText")
                                                else -> null
                                            }
                                            text?.takeIf { it.isNotBlank() }
                                        }

                                        Quiz(
                                            id = qMap["id"] as? String ?: "",
                                            sectionId = qMap["sectionId"] as? String ?: "",
                                            description = qMap["description"] as? String ?: "",
                                            questions = questions,
                                            question = qMap["question"] as? String ?: "",
                                            options = legacyOptions,
                                            correctIndex = (qMap["correctIndex"] as? Number)?.toInt() ?: 0,
                                            explanation = qMap["explanation"] as? String ?: ""
                                        )
                                    }

                                    PageSection(
                                        id = doc.getString("id") ?: doc.id,
                                        subtopicId = doc.getString("subtopicId") ?: "",
                                        title = payload.readText("title", "heading", "name").ifBlank { data.readText("title", "heading", "name") },
                                        type = payload.readText("type", "sectionType").ifBlank {
                                            data.readText("type", "sectionType").ifBlank { "RICH_TEXT" }
                                        },
                                        order = (doc.get("order") as? Number)?.toInt() ?: 0,
                                        textModule = textModule,
                                        mediaModule = mediaModule,
                                        alertModule = alertModule,
                                        items = items,
                                        quiz = quiz
                                    )
                                }.sortedBy { it.order }

                                val allSubtopics = subtopicDocs.map { subDoc ->
                                    val subId = subDoc.getString("id") ?: subDoc.id
                                    val topicId = subDoc.getString("topicId") ?: ""
                                    val slug = subDoc.getString("slug") ?: subId
                                    val title = subDoc.getString("title") ?: ""
                                    val summary = subDoc.getString("summary") ?: ""
                                    val readingTimeMins = (subDoc.get("readingTimeMins") as? Number)?.toInt()
                                        ?: (subDoc.get("readTimeMinutes") as? Number)?.toInt() ?: 5
                                    val level = subDoc.getString("level") ?: "ESSENTIAL"
                                    val order = (subDoc.get("order") as? Number)?.toInt() ?: 0
                                    val isFeatured = subDoc.getBoolean("isFeatured") ?: false
                                    val isPublished = subDoc.getBoolean("isPublished") ?: false

                                    val sections = allSections.filter { it.subtopicId == subId || it.subtopicId == slug }

                                    val contentModules = sections.filter { it.type == "RICH_TEXT" && it.textModule != null }
                                        .map { ContentModule(heading = it.title, body = it.textModule?.markdown ?: "") }
                                    val clinicalAlerts = sections.filter { it.type == "ALERT_BOX" && it.alertModule != null }
                                        .map { it.alertModule?.message ?: "" }
                                    val checklist = sections.filter { it.type == "CHECKLIST" }
                                        .flatMap { sec -> sec.items.map { it.text.ifBlank { it.title } } }

                                    val firstQuizSec = sections.find { it.type == "QUIZ" && it.quiz != null }
                                    val legacyQuiz = firstQuizSec?.quiz?.let { q ->
                                        val firstQ = q.questions.firstOrNull()
                                        Quiz(
                                            question = firstQ?.question ?: q.description,
                                            options = firstQ?.options?.map { it.text } ?: emptyList(),
                                            correctIndex = firstQ?.options?.indexOfFirst { it.isCorrect }?.takeIf { it >= 0 } ?: 0,
                                            explanation = firstQ?.options?.firstOrNull { it.isCorrect }?.feedback ?: ""
                                        )
                                    }

                                    Subtopic(
                                        id = subId,
                                        topicId = topicId,
                                        slug = slug,
                                        topicSlug = topicId,
                                        title = title,
                                        summary = summary,
                                        readingTimeMins = readingTimeMins,
                                        readTimeMinutes = readingTimeMins,
                                        level = level,
                                        order = order,
                                        isFeatured = isFeatured,
                                        isPublished = isPublished,
                                        pageSections = sections,
                                        contentModules = contentModules.ifEmpty { listOf(ContentModule(heading = title, body = summary)) },
                                        clinicalAlerts = clinicalAlerts,
                                        checklist = checklist,
                                        quiz = legacyQuiz
                                    )
                                }.sortedBy { it.order }

                                val topics = topicDocs.map { tDoc ->
                                    val tId = tDoc.getString("id") ?: tDoc.id
                                    val tSlug = tDoc.getString("slug") ?: tId
                                    val tTitle = tDoc.getString("title") ?: ""
                                    val tDesc = tDoc.getString("description") ?: ""
                                    val icon = tDoc.getString("icon") ?: "BookOpenCheck"
                                    val color = tDoc.getString("color") ?: "#0284c7"
                                    val order = (tDoc.get("order") as? Number)?.toInt() ?: 0
                                    val isPublished = tDoc.getBoolean("isPublished") ?: false

                                    val tSubtopics = allSubtopics.filter { it.topicId == tId || it.topicId == tSlug || it.topicSlug == tSlug }

                                    Topic(
                                        id = tId,
                                        slug = tSlug,
                                        title = tTitle,
                                        description = tDesc,
                                        icon = icon,
                                        color = color,
                                        order = order,
                                        isPublished = isPublished,
                                        subtopicsCount = tSubtopics.size,
                                        subtopics = tSubtopics
                                    )
                                }.sortedBy { it.order }

                                Log.d(TAG, "Successfully mapped ${topics.size} topics with subtopics.")
                                continuation.resume(topics)
                            }
                            .addOnFailureListener { e ->
                                Log.e(TAG, "Error fetching pageSections from Firestore", e)
                                val allSubtopics = subtopicDocs.map { subDoc ->
                                    Subtopic(
                                        id = subDoc.getString("id") ?: subDoc.id,
                                        topicId = subDoc.getString("topicId") ?: "",
                                        slug = subDoc.getString("slug") ?: (subDoc.getString("id") ?: subDoc.id),
                                        title = subDoc.getString("title") ?: "",
                                        summary = subDoc.getString("summary") ?: "",
                                        readingTimeMins = (subDoc.get("readingTimeMins") as? Number)?.toInt() ?: 5,
                                        order = (subDoc.get("order") as? Number)?.toInt() ?: 0
                                    )
                                }
                                val topics = topicDocs.map { tDoc ->
                                    val tId = tDoc.getString("id") ?: tDoc.id
                                    val tSlug = tDoc.getString("slug") ?: tId
                                    Topic(
                                        id = tId,
                                        slug = tSlug,
                                        title = tDoc.getString("title") ?: "",
                                        description = tDoc.getString("description") ?: "",
                                        icon = tDoc.getString("icon") ?: "BookOpenCheck",
                                        color = tDoc.getString("color") ?: "#0284c7",
                                        order = (tDoc.get("order") as? Number)?.toInt() ?: 0,
                                        subtopics = allSubtopics.filter { it.topicId == tId || it.topicId == tSlug }
                                    )
                                }.sortedBy { it.order }
                                continuation.resume(topics)
                            }
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Error fetching subtopics from Firestore", e)
                        val topics = topicDocs.map { tDoc ->
                            Topic(
                                id = tDoc.getString("id") ?: tDoc.id,
                                slug = tDoc.getString("slug") ?: (tDoc.getString("id") ?: tDoc.id),
                                title = tDoc.getString("title") ?: "",
                                description = tDoc.getString("description") ?: "",
                                icon = tDoc.getString("icon") ?: "BookOpenCheck",
                                color = tDoc.getString("color") ?: "#0284c7",
                                order = (tDoc.get("order") as? Number)?.toInt() ?: 0
                            )
                        }.sortedBy { it.order }
                        continuation.resume(topics)
                    }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error fetching topics from Firestore", e)
                continuation.resume(emptyList())
            }
    }

    override suspend fun fetchFeaturedSubtopics(): List<Subtopic> {
        val topics = fetchTopics()
        val allSubtopics = topics.flatMap { it.subtopics }
        return allSubtopics.filter { it.isFeatured }.ifEmpty { allSubtopics }
    }
}
