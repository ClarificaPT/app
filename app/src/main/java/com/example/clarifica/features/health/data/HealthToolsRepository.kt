package com.example.clarifica.features.health.data

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class StockEntry(val medicationSlug: String, val quantity: Int, val threshold: Int, val unit: String)
data class DiaryEntry(val id: String, val dateMillis: Long, val mood: String, val note: String)

class HealthToolsRepository @Inject constructor(private val firestore: FirebaseFirestore) {
    private fun collection(userId: String, name: String) =
        firestore.collection("users").document(userId).collection(name)

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T> CollectionReference.observe(decode: (com.google.firebase.firestore.DocumentSnapshot) -> T?): Flow<List<T>> = callbackFlow {
        val registration = addSnapshotListener { snapshot, error ->
            if (error != null) close(error)
            else trySend(snapshot?.documents.orEmpty().mapNotNull(decode))
        }
        awaitClose { registration.remove() }
    }

    fun stock(userId: String): Flow<List<StockEntry>> = collection(userId, "medicationStock").observe { doc ->
        StockEntry(doc.id, (doc.getLong("quantity") ?: 0).toInt().coerceAtLeast(0),
            (doc.getLong("threshold") ?: 5).toInt().coerceAtLeast(0), doc.getString("unit") ?: "unidades")
    }

    fun diary(userId: String): Flow<List<DiaryEntry>> = collection(userId, "healthDiary").observe { doc ->
        DiaryEntry(doc.id, doc.getLong("dateMillis") ?: return@observe null,
            doc.getString("mood").orEmpty(), doc.getString("note").orEmpty())
    }

    suspend fun saveStock(userId: String, entry: StockEntry) {
        collection(userId, "medicationStock").document(entry.medicationSlug).set(
            mapOf("quantity" to entry.quantity, "threshold" to entry.threshold, "unit" to entry.unit)
        ).await()
    }

    suspend fun saveDiary(userId: String, entry: DiaryEntry) {
        collection(userId, "healthDiary").document(entry.id).set(
            mapOf("dateMillis" to entry.dateMillis, "mood" to entry.mood, "note" to entry.note)
        ).await()
    }

    suspend fun deleteDiary(userId: String, id: String) {
        collection(userId, "healthDiary").document(id).delete().await()
    }
}
