package com.example.clarifica.features.medications.data

import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.medications.data.datasource.MedicationDataSource
import com.example.clarifica.features.medications.data.datasource.SavedMedicationDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface MedicationRepository {
    suspend fun getMedications(search: String? = null, tag: String? = null): Resource<List<Medication>>
    suspend fun getMedicationByBarcode(barcode: String): Resource<Medication?>
    suspend fun getMedicationBySlug(slug: String): Resource<Medication?>
    fun observeSavedMedications(userId: String): Flow<List<Medication>>
    fun observeDoseLogs(userId: String, startDateKey: String, endDateKey: String): Flow<List<MedicationDoseLog>>
    suspend fun deleteDoseLog(userId: String, id: String)
    suspend fun saveDoseLog(userId: String, doseLog: MedicationDoseLog)
    suspend fun saveMedication(userId: String, medication: Medication)
    suspend fun removeSavedMedication(userId: String, slug: String)
    suspend fun updateSavedMedicationOrder(userId: String, slugs: List<String>)
    suspend fun updateLastTaken(userId: String, slug: String, timestamp: Long)
    suspend fun updateSchedule(userId: String, slug: String, everyDay: Boolean, days: List<MedicationDaySchedule>)
}

class MedicationRepositoryImpl @Inject constructor(
    private val dataSource: MedicationDataSource,
    private val savedMedicationDataSource: SavedMedicationDataSource
) : MedicationRepository {

    override suspend fun getMedications(search: String?, tag: String?): Resource<List<Medication>> = withContext(Dispatchers.IO) {
        try {
            Resource.Success(dataSource.getMedications(search, tag))
        } catch (e: Exception) {
            Resource.Error("Erro ao carregar medicamentos.", e)
        }
    }

    override suspend fun getMedicationByBarcode(barcode: String): Resource<Medication?> = withContext(Dispatchers.IO) {
        try {
            Resource.Success(dataSource.getMedicationByBarcode(barcode))
        } catch (e: Exception) {
            Resource.Error("Erro ao obter medicamento por código de barras.", e)
        }
    }

    override suspend fun getMedicationBySlug(slug: String): Resource<Medication?> = withContext(Dispatchers.IO) {
        try {
            Resource.Success(dataSource.getMedicationBySlug(slug))
        } catch (e: Exception) {
            Resource.Error("Erro ao obter medicamento.", e)
        }
    }

    override fun observeSavedMedications(userId: String): Flow<List<Medication>> =
        savedMedicationDataSource.observeSavedMedications(userId)

    override fun observeDoseLogs(userId: String, startDateKey: String, endDateKey: String): Flow<List<MedicationDoseLog>> =
        savedMedicationDataSource.observeDoseLogs(userId, startDateKey, endDateKey)

    override suspend fun deleteDoseLog(userId: String, id: String) =
        savedMedicationDataSource.deleteDoseLog(userId, id)

    override suspend fun saveDoseLog(userId: String, doseLog: MedicationDoseLog) =
        savedMedicationDataSource.saveDoseLog(userId, doseLog)

    override suspend fun saveMedication(userId: String, medication: Medication) =
        savedMedicationDataSource.saveMedication(userId, medication)

    override suspend fun removeSavedMedication(userId: String, slug: String) =
        savedMedicationDataSource.removeMedication(userId, slug)

    override suspend fun updateSavedMedicationOrder(userId: String, slugs: List<String>) =
        savedMedicationDataSource.updateMedicationOrder(userId, slugs)

    override suspend fun updateLastTaken(userId: String, slug: String, timestamp: Long) =
        savedMedicationDataSource.updateLastTaken(userId, slug, timestamp)

    override suspend fun updateSchedule(userId: String, slug: String, everyDay: Boolean, days: List<MedicationDaySchedule>) =
        savedMedicationDataSource.updateSchedule(userId, slug, everyDay, days)
}
