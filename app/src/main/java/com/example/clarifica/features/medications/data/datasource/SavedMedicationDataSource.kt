package com.example.clarifica.features.medications.data.datasource

import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.features.medications.data.MedicationDaySchedule
import com.example.clarifica.features.medications.data.MedicationDoseSchedule
import com.example.clarifica.features.medications.data.MedicationDoseLog
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

interface SavedMedicationDataSource {
    fun observeSavedMedications(userId: String): Flow<List<Medication>>
    fun observeDoseLogs(userId: String, startDateKey: String, endDateKey: String): Flow<List<MedicationDoseLog>>
    suspend fun deleteDoseLog(userId: String, id: String)
    suspend fun saveDoseLog(userId: String, doseLog: MedicationDoseLog)
    suspend fun saveMedication(userId: String, medication: Medication)
    suspend fun removeMedication(userId: String, slug: String)
    suspend fun updateMedicationOrder(userId: String, slugs: List<String>)
    suspend fun updateLastTaken(userId: String, slug: String, timestamp: Long)
    suspend fun updateSchedule(userId: String, slug: String, everyDay: Boolean, days: List<MedicationDaySchedule>)
}

class SavedMedicationDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : SavedMedicationDataSource {
    private fun medications(userId: String) = firestore.collection("users")
        .document(userId)
        .collection("savedMedications")

    private fun doseLogs(userId: String) = firestore.collection("users")
        .document(userId)
        .collection("medicationDoseLogs")

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeDoseLogs(userId: String, startDateKey: String, endDateKey: String): Flow<List<MedicationDoseLog>> = callbackFlow {
        val registration = doseLogs(userId)
            .whereGreaterThanOrEqualTo("dateKey", startDateKey)
            .whereLessThanOrEqualTo("dateKey", endDateKey)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val logs = snapshot?.documents.orEmpty().mapNotNull { document ->
                    MedicationDoseLog(
                        id = document.id,
                        dateKey = document.getString("dateKey") ?: return@mapNotNull null,
                        medicationSlug = document.getString("medicationSlug") ?: return@mapNotNull null,
                        doseTime = document.getString("doseTime") ?: return@mapNotNull null,
                        doseIndex = (document.getLong("doseIndex") ?: 0L).toInt(),
                        status = document.getString("status") ?: return@mapNotNull null,
                        takenAtMillis = document.getLong("takenAtMillis") ?: 0L,
                        updatedAtMillis = document.getLong("updatedAtMillis") ?: 0L
                    )
                }
                trySend(logs)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun deleteDoseLog(userId: String, id: String) {
        doseLogs(userId).document(id).delete().await()
    }

    override suspend fun saveDoseLog(userId: String, doseLog: MedicationDoseLog) {
        doseLogs(userId).document(doseLog.id).set(
            mapOf(
                "dateKey" to doseLog.dateKey,
                "medicationSlug" to doseLog.medicationSlug,
                "doseTime" to doseLog.doseTime,
                "doseIndex" to doseLog.doseIndex,
                "status" to doseLog.status,
                "takenAtMillis" to doseLog.takenAtMillis,
                "updatedAtMillis" to doseLog.updatedAtMillis
            )
        ).await()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeSavedMedications(userId: String): Flow<List<Medication>> = callbackFlow {
        val registration = medications(userId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val saved = snapshot?.documents.orEmpty()
                .mapNotNull { document -> document.toSavedMedication() }
                .sortedWith(
                    compareBy<Medication> { if (it.savedOrder >= 0) 0 else 1 }
                        .thenBy { if (it.savedOrder >= 0) it.savedOrder.toLong() else -it.savedAtMillis }
                )
            if (saved.any { it.savedOrder < 0 }) {
                val batch = firestore.batch()
                saved.forEachIndexed { index, medication ->
                    batch.update(medications(userId).document(medication.slug), "savedOrder", index)
                }
                batch.commit()
                trySend(saved.mapIndexed { index, medication -> medication.copy(savedOrder = index) })
            } else {
                trySend(saved)
            }
        }
        awaitClose { registration.remove() }
    }

    override suspend fun saveMedication(userId: String, medication: Medication) {
        val document = medications(userId).document(medication.slug)
        val savedAt = medication.savedAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis()
        document.set(medication.toFirestoreMap(savedAt)).await()
    }

    override suspend fun removeMedication(userId: String, slug: String) {
        medications(userId).document(slug).delete().await()
    }

    override suspend fun updateMedicationOrder(userId: String, slugs: List<String>) {
        val batch = firestore.batch()
        slugs.forEachIndexed { index, slug ->
            batch.update(medications(userId).document(slug), "savedOrder", index)
        }
        batch.commit().await()
    }

    override suspend fun updateLastTaken(userId: String, slug: String, timestamp: Long) {
        medications(userId).document(slug).update("lastTakenTimestamp", timestamp).await()
    }

    override suspend fun updateSchedule(userId: String, slug: String, everyDay: Boolean, days: List<MedicationDaySchedule>) {
        medications(userId).document(slug).set(
            mapOf(
                "scheduleEveryDay" to everyDay,
                "scheduleDays" to days.map { it.toFirestoreMap() },
                "updatedAtMillis" to System.currentTimeMillis()
            ),
            SetOptions.merge()
        ).await()
    }

    private fun Medication.toFirestoreMap(savedAtMillis: Long): Map<String, Any> = mapOf(
        "slug" to slug,
        "name" to name,
        "activeSubstance" to activeSubstance,
        "description" to description,
        "maxDailyDose" to maxDailyDose,
        "barcode" to barcode,
        "tags" to tags,
        "presentations" to presentations,
        "dos" to dos,
        "donts" to donts,
        "strength" to strength,
        "pharmaceuticalForm" to pharmaceuticalForm,
        "route" to route,
        "requiresRx" to requiresRx,
        "foodAndDrink" to foodAndDrink,
        "missedDose" to missedDose,
        "interactions" to interactions,
        "therapeuticClass" to therapeuticClass,
        "tagIds" to tagIds,
        "barcodes" to barcodes,
        "leafletUrl" to leafletUrl,
        "smpcUrl" to smpcUrl,
        "scheduleIntervalHours" to scheduleIntervalHours,
        "lastTakenTimestamp" to lastTakenTimestamp,
        "dosageNote" to dosageNote,
        "scheduleEveryDay" to scheduleEveryDay,
        "scheduleDays" to scheduleDays.map { it.toFirestoreMap() },
        "savedAtMillis" to savedAtMillis,
        "updatedAtMillis" to System.currentTimeMillis(),
        "iconKey" to iconKey,
        "iconTintHex" to iconTintHex,
        "iconBackgroundHex" to iconBackgroundHex,
        "displayName" to displayName,
        "notes" to notes,
        "savedOrder" to savedOrder
    )

    private fun MedicationDaySchedule.toFirestoreMap(): Map<String, Any> = mapOf(
        "dayOfWeek" to dayOfWeek,
        "doses" to doses.map { dose ->
            mapOf("time" to dose.time, "amount" to dose.amount, "unit" to dose.unit)
        }
    )

    private fun DocumentSnapshot.toSavedMedication(): Medication? {
        if (!exists()) return null
        val data = data ?: return null
        val scheduleDays = (data["scheduleDays"] as? List<*>)?.mapNotNull { dayValue ->
            val day = dayValue as? Map<*, *> ?: return@mapNotNull null
            val doses = (day["doses"] as? List<*>)?.mapNotNull { doseValue ->
                val dose = doseValue as? Map<*, *> ?: return@mapNotNull null
                MedicationDoseSchedule(
                    time = dose["time"] as? String ?: "08:00",
                    amount = dose["amount"]?.toString() ?: "1",
                    unit = dose["unit"] as? String ?: "unidade"
                )
            }.orEmpty()
            if (doses.isEmpty()) null else MedicationDaySchedule((day["dayOfWeek"] as? Number)?.toInt() ?: 0, doses)
        }.orEmpty()
        return Medication(
            slug = getString("slug") ?: id,
            name = getString("name") ?: "Medicamento",
            activeSubstance = getString("activeSubstance").orEmpty(),
            description = getString("description").orEmpty(),
            maxDailyDose = getString("maxDailyDose").orEmpty(),
            barcode = getString("barcode").orEmpty(),
            tags = getStringList("tags"),
            presentations = getStringList("presentations"),
            dos = getStringList("dos"),
            donts = getStringList("donts"),
            strength = getString("strength").orEmpty(),
            pharmaceuticalForm = getString("pharmaceuticalForm").orEmpty(),
            route = getString("route").orEmpty(),
            requiresRx = getBoolean("requiresRx") ?: false,
            foodAndDrink = getString("foodAndDrink").orEmpty(),
            missedDose = getString("missedDose").orEmpty(),
            interactions = getStringList("interactions"),
            therapeuticClass = getString("therapeuticClass").orEmpty(),
            tagIds = getStringList("tagIds"),
            barcodes = getStringList("barcodes"),
            leafletUrl = getString("leafletUrl").orEmpty(),
            smpcUrl = getString("smpcUrl").orEmpty(),
            scheduleIntervalHours = (getLong("scheduleIntervalHours") ?: 8L).toInt(),
            lastTakenTimestamp = getLong("lastTakenTimestamp") ?: 0L,
            dosageNote = getString("dosageNote") ?: "1 unidade",
            scheduleEveryDay = getBoolean("scheduleEveryDay") ?: true,
            scheduleDays = scheduleDays,
            savedAtMillis = getLong("savedAtMillis") ?: 0L,
            iconKey = getString("iconKey") ?: "medication",
            iconTintHex = getString("iconTintHex") ?: "#FFFFFF",
            iconBackgroundHex = getString("iconBackgroundHex") ?: "#005B3D",
            displayName = getString("displayName").orEmpty(),
            notes = getString("notes").orEmpty(),
            savedOrder = (getLong("savedOrder") ?: -1L).toInt()
        )
    }

    private fun DocumentSnapshot.getStringList(key: String): List<String> =
        (get(key) as? List<*>)?.mapNotNull { it as? String }.orEmpty()
}
