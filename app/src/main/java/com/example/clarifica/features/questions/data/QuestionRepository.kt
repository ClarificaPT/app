package com.example.clarifica.features.questions.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class ConsultationQuestion(
    val id: String,
    val text: String,
    val context: String,
    val answered: Boolean,
    val createdAt: Long
)

class QuestionRepository @Inject constructor(private val firestore: FirebaseFirestore) {
    private fun collection(user: String) = firestore.collection("users").document(user).collection("consultationQuestions")

    fun observe(user: String) = callbackFlow<List<ConsultationQuestion>> {
        val listener = collection(user).addSnapshotListener { snapshot, error ->
            if (error != null) close(error)
            else trySend(snapshot?.documents.orEmpty().mapNotNull { doc ->
                val text = doc.getString("text") ?: return@mapNotNull null
                ConsultationQuestion(doc.id, text, doc.getString("context").orEmpty(),
                    doc.getBoolean("answered") ?: false, doc.getLong("createdAt") ?: 0L)
            }.sortedByDescending { it.createdAt })
        }
        awaitClose { listener.remove() }
    }

    suspend fun save(user: String, question: ConsultationQuestion) {
        collection(user).document(question.id).set(mapOf(
            "text" to question.text, "context" to question.context,
            "answered" to question.answered, "createdAt" to question.createdAt
        )).await()
    }

    suspend fun delete(user: String, id: String) {
        collection(user).document(id).delete().await()
    }
}
