package com.example.clarifica.features.procedures.data.datasource

import com.example.clarifica.features.procedures.data.PrepChecklistItem
import com.example.clarifica.features.procedures.data.PrepStep
import com.example.clarifica.features.procedures.data.Procedure
import com.example.clarifica.features.procedures.data.ProcedureProsAndCon
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

interface ProcedureDataSource {
    suspend fun fetchProcedures(): List<Procedure>
    suspend fun fetchProcedureBySlug(slug: String): Procedure?
}

class ProcedureDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ProcedureDataSource {
    override suspend fun fetchProcedures(): List<Procedure> = firestore.collection(COLLECTION)
        .get()
        .await()
        .documents
        .mapNotNull { document -> document.data?.toProcedure(document.id) }
        .sortedBy { it.title.lowercase() }

    override suspend fun fetchProcedureBySlug(slug: String): Procedure? {
        val queryResult = firestore.collection(COLLECTION)
            .whereEqualTo("slug", slug)
            .limit(1)
            .get()
            .await()
        val document = queryResult.documents.firstOrNull() ?: firestore.collection(COLLECTION)
            .document(slug)
            .get()
            .await()
            .takeIf { it.exists() }
        return document?.data?.toProcedure(document.id)
    }

    private fun Map<String, Any?>.toProcedure(documentId: String): Procedure {
        val prosAndCons = (this["prosAndCons"] as? List<*>)
            .orEmpty()
            .mapNotNull { it.asStringMap()?.toProsAndCon() }
            .sortedBy { it.order }

        return Procedure(
            slug = string("slug").ifBlank { documentId },
            title = string("title").ifBlank { "Procedimento" },
            category = string("category"),
            summary = string("summary"),
            description = string("description"),
            durationInfo = string("durationInfo"),
            requiresFasting = this["requiresFasting"] as? Boolean ?: false,
            fastingHours = (this["fastingHours"] as? Number)?.toInt(),
            requiresCompanion = this["requiresCompanion"] as? Boolean ?: false,
            anesthesiaInfo = string("anesthesiaInfo"),
            imageUrl = string("imageUrl"),
            leafletPdfUrl = string("leafletPdfUrl"),
            verifiedBy = string("verifiedBy"),
            reviewedAtMillis = (this["reviewedAt"] as? Timestamp)?.toDate()?.time,
            version = (this["version"] as? Number)?.toInt() ?: 1,
            isPublished = this["isPublished"] as? Boolean ?: false,
            preparationTimeline = (this["steps"] as? List<*>)
                .orEmpty()
                .mapNotNull { it.asStringMap()?.toPrepStep() }
                .sortedBy { it.order },
            prosAndCons = prosAndCons,
            tags = (this["tags"] as? List<*>)
                .orEmpty()
                .mapNotNull { it as? String }
        )
    }

    private fun Map<String, Any?>.toPrepStep(): PrepStep {
        val checklistItems = (this["checklistItems"] as? List<*>)
            .orEmpty()
            .mapNotNull { it.asStringMap()?.toChecklistItem() }
            .sortedBy { it.order }
        return PrepStep(
            id = string("id"),
            phase = string("phase"),
            title = string("title"),
            description = string("description"),
            isMandatory = this["isMandatory"] as? Boolean ?: false,
            order = (this["order"] as? Number)?.toInt() ?: 0,
            checklistItems = checklistItems
        )
    }

    private fun Map<String, Any?>.toChecklistItem() = PrepChecklistItem(
        id = string("id"),
        text = string("text"),
        details = string("details"),
        isMandatory = this["isMandatory"] as? Boolean ?: false,
        order = (this["order"] as? Number)?.toInt() ?: 0
    )

    private fun Map<String, Any?>.toProsAndCon() = ProcedureProsAndCon(
        id = string("id"),
        type = string("type"),
        title = string("title"),
        description = string("description"),
        order = (this["order"] as? Number)?.toInt() ?: 0
    )

    private fun Map<String, Any?>.string(key: String): String = this[key] as? String ?: ""

    private fun Any?.asStringMap(): Map<String, Any?>? =
        (this as? Map<*, *>)?.entries?.associate { it.key.toString() to it.value }

    companion object {
        private const val COLLECTION = "procedures"
    }
}
