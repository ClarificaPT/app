package com.example.clarifica.features.medications.data.datasource

import android.util.Log
import com.example.clarifica.features.medications.data.Medication
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

interface MedicationDataSource {
    suspend fun getMedications(search: String?, tag: String?): List<Medication>
    suspend fun getMedicationByBarcode(barcode: String): Medication?
    suspend fun getMedicationBySlug(slug: String): Medication?
}

class MedicationDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : MedicationDataSource {

    override suspend fun getMedications(search: String?, tag: String?): List<Medication> {
        val medicationSnapshot = firestore.collection(MEDICATIONS_COLLECTION)
            .get()
            .await()
        val tagNames = loadTagNames()

        val query = search.orEmpty().trim()
        val mappedMedications = medicationSnapshot.documents.mapNotNull { document ->
            document.toMedication(tagNames)
        }
        Log.d(TAG, "Loaded ${medicationSnapshot.size()} medication documents; mapped ${mappedMedications.size} published medications.")
        val filteredMedications = mappedMedications
            .filter { medication ->
                val matchesSearch = query.isBlank() || listOf(
                    medication.name,
                    medication.activeSubstance,
                    medication.description,
                    medication.therapeuticClass,
                    medication.strength,
                    medication.pharmaceuticalForm,
                    medication.tags.joinToString(" ")
                ).any { it.contains(query, ignoreCase = true) }
                val matchesTag = tag.isNullOrBlank() || tag in medication.tagIds || tag in medication.tags
                matchesSearch && matchesTag
            }
            .sortedBy { it.name.lowercase() }
        Log.d(TAG, "Medication search '$query' returned ${filteredMedications.size} results.")
        return filteredMedications
    }

    override suspend fun getMedicationByBarcode(barcode: String): Medication? {
        if (barcode.isBlank()) return null
        return getMedications(search = null, tag = null)
            .firstOrNull { medication -> barcode in medication.barcodes }
    }

    override suspend fun getMedicationBySlug(slug: String): Medication? {
        if (slug.isBlank()) return null
        val snapshot = firestore.collection(MEDICATIONS_COLLECTION)
            .whereEqualTo("slug", slug)
            .limit(1)
            .get()
            .await()
        if (snapshot.isEmpty) return null

        val tagNames = loadTagNames()
        return snapshot.documents.firstOrNull()?.toMedication(tagNames)
    }

    private suspend fun loadTagNames(): Map<String, String> = try {
        firestore.collection(TAGS_COLLECTION)
            .get()
            .await()
            .documents
            .associate { document ->
                document.id to (document.getString("name") ?: document.getString("slug") ?: document.id)
            }
    } catch (error: Exception) {
        Log.w(TAG, "Could not load medication tags; showing tag IDs instead.", error)
        emptyMap()
    }

    private companion object {
        const val TAG = "MedicationDataSource"
        const val MEDICATIONS_COLLECTION = "medications"
        const val TAGS_COLLECTION = "tags"
    }
}
