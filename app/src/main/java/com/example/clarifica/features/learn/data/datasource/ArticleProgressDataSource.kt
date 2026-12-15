package com.example.clarifica.features.learn.data.datasource

import com.example.clarifica.features.learn.data.ArticleProgress
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

interface ArticleProgressDataSource {
    suspend fun getProgress(userId: String, subtopicSlug: String): ArticleProgress?
    fun observeAllProgress(userId: String): Flow<List<ArticleProgress>>
    suspend fun saveProgress(userId: String, subtopicSlug: String, progress: ArticleProgress)
}

class ArticleProgressDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ArticleProgressDataSource {
    private fun progressDocument(userId: String, subtopicSlug: String) =
        firestore.collection("users")
            .document(userId)
            .collection("learningProgress")
            .document(subtopicSlug)

    override suspend fun getProgress(userId: String, subtopicSlug: String): ArticleProgress? {
        val snapshot = progressDocument(userId, subtopicSlug).get().await()
        if (!snapshot.exists()) return null

        return snapshot.toArticleProgress()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeAllProgress(userId: String): Flow<List<ArticleProgress>> = callbackFlow {
        val registration = firestore.collection("users")
            .document(userId)
            .collection("learningProgress")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                trySend(snapshot?.documents.orEmpty().map { it.toArticleProgress() })
            }
        awaitClose { registration.remove() }
    }

    override suspend fun saveProgress(userId: String, subtopicSlug: String, progress: ArticleProgress) {
        progressDocument(userId, subtopicSlug).set(
            mapOf(
                "subtopicSlug" to subtopicSlug,
                "updatedAtMillis" to System.currentTimeMillis(),
                "isStarted" to true,
                "currentSectionIndex" to progress.currentSectionIndex,
                "furthestSectionIndex" to progress.furthestSectionIndex,
                "completedSectionIds" to progress.completedSectionIds.toList(),
                "checklistAnswers" to progress.checklistAnswers,
                "quizAnswers" to progress.quizAnswers,
                "isCompleted" to progress.isCompleted,
                "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
        ).await()
    }

    private fun DocumentSnapshot.toArticleProgress(): ArticleProgress = ArticleProgress(
        subtopicSlug = getString("subtopicSlug") ?: id,
        updatedAtMillis = getLong("updatedAtMillis") ?: getTimestamp("updatedAt")?.toDate()?.time ?: 0L,
        isStarted = getBoolean("isStarted") ?: true,
        currentSectionIndex = getLong("currentSectionIndex")?.toInt() ?: 0,
        furthestSectionIndex = getLong("furthestSectionIndex")?.toInt() ?: 0,
        completedSectionIds = get("completedSectionIds").asStringSet(),
        checklistAnswers = get("checklistAnswers").asBooleanMap(),
        quizAnswers = get("quizAnswers").asStringMap(),
        isCompleted = getBoolean("isCompleted") ?: false
    )

    private fun Any?.asStringSet(): Set<String> =
        (this as? List<*>)?.mapNotNull { it as? String }?.toSet().orEmpty()

    private fun Any?.asBooleanMap(): Map<String, Boolean> =
        (this as? Map<*, *>)?.mapNotNull { (key, value) ->
            val name = key as? String
            val answer = value as? Boolean
            if (name != null && answer != null) name to answer else null
        }?.toMap().orEmpty()

    private fun Any?.asStringMap(): Map<String, String> =
        (this as? Map<*, *>)?.mapNotNull { (key, value) ->
            val name = key as? String
            val answer = value as? String
            if (name != null && answer != null) name to answer else null
        }?.toMap().orEmpty()
}
