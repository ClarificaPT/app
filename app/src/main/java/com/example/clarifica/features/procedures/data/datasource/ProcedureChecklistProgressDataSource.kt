package com.example.clarifica.features.procedures.data.datasource

import com.example.clarifica.features.procedures.data.ProcedureChecklistInstance
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

interface ProcedureChecklistProgressDataSource {
    suspend fun getAll(userId: String): List<ProcedureChecklistInstance>
    suspend fun save(userId: String, instance: ProcedureChecklistInstance)
}

class ProcedureChecklistProgressDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ProcedureChecklistProgressDataSource {
    private fun collection(userId: String) = firestore.collection("users")
        .document(userId)
        .collection(COLLECTION)

    override suspend fun getAll(userId: String): List<ProcedureChecklistInstance> =
        collection(userId).get().await().documents.mapNotNull { document ->
            val slug = document.getString("procedureSlug") ?: document.id
            if (slug.isBlank()) return@mapNotNull null
            ProcedureChecklistInstance(
                id = document.getString("instanceId") ?: document.id,
                procedureSlug = slug,
                procedureTitle = document.getString("procedureTitle") ?: "",
                title = document.getString("title") ?: "",
                procedureDateMillis = document.getLong("procedureDateMillis") ?: 0L,
                completedItemIds = (document.get("completedItemIds") as? List<*>)
                    .orEmpty().mapNotNull { it as? String }.toSet(),
                isStarted = document.getBoolean("isStarted") ?: true,
                updatedAtMillis = document.getLong("updatedAtMillis") ?: 0L
            )
        }

    override suspend fun save(userId: String, instance: ProcedureChecklistInstance) {
        collection(userId).document(instance.id).set(
            mapOf(
                "instanceId" to instance.id,
                "procedureSlug" to instance.procedureSlug,
                "procedureTitle" to instance.procedureTitle,
                "title" to instance.title,
                "procedureDateMillis" to instance.procedureDateMillis,
                "completedItemIds" to instance.completedItemIds.toList(),
                "isStarted" to instance.isStarted,
                "updatedAtMillis" to instance.updatedAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private companion object {
        const val COLLECTION = "procedureChecklists"
    }
}
