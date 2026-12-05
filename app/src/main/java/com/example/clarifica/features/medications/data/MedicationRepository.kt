package com.example.clarifica.features.medications.data

import android.content.Context
import android.content.SharedPreferences
import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.medications.data.datasource.MedicationDataSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

interface MedicationRepository {
    suspend fun getMedications(search: String? = null, tag: String? = null): Resource<List<Medication>>
    suspend fun getMedicationByBarcode(barcode: String): Resource<Medication?>
    suspend fun getMedicationBySlug(slug: String): Resource<Medication?>
    fun getSavedMedications(): List<Medication>
    fun saveMedication(medication: Medication)
    fun removeSavedMedication(slug: String)
    fun updateLastTaken(slug: String, timestamp: Long)
    fun updateSchedule(slug: String, intervalHours: Int, dosageNote: String)
}

class MedicationRepositoryImpl @Inject constructor(
    private val dataSource: MedicationDataSource,
    @param:ApplicationContext private val context: Context
) : MedicationRepository {

    private val prefs: SharedPreferences = context.getSharedPreferences("clarifica_meds_prefs", Context.MODE_PRIVATE)

    override suspend fun getMedications(search: String?, tag: String?): Resource<List<Medication>> = withContext(Dispatchers.IO) {
        try {
            val list = dataSource.getMedications(search, tag)
            Resource.Success(list)
        } catch (e: Exception) {
            Resource.Error("Erro ao carregar medicamentos.", e)
        }
    }

    override suspend fun getMedicationByBarcode(barcode: String): Resource<Medication?> = withContext(Dispatchers.IO) {
        try {
            val med = dataSource.getMedicationByBarcode(barcode)
            Resource.Success(med)
        } catch (e: Exception) {
            Resource.Error("Erro ao obter medicamento por código de barras.", e)
        }
    }

    override suspend fun getMedicationBySlug(slug: String): Resource<Medication?> = withContext(Dispatchers.IO) {
        try {
            val med = dataSource.getMedicationBySlug(slug)
            Resource.Success(med)
        } catch (e: Exception) {
            Resource.Error("Erro ao obter medicamento.", e)
        }
    }

    override fun getSavedMedications(): List<Medication> {
        val jsonStr = prefs.getString("saved_meds_list", null) ?: return emptyList()
        return try {
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<Medication>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(jsonObjToMedication(obj))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun saveMedication(medication: Medication) {
        val currentList = getSavedMedications().toMutableList()
        if (currentList.none { it.slug == medication.slug || it.barcode == medication.barcode }) {
            currentList.add(0, medication)
            persistSavedMedications(currentList)
        }
    }

    override fun removeSavedMedication(slug: String) {
        val currentList = getSavedMedications().toMutableList()
        currentList.removeAll { it.slug == slug }
        persistSavedMedications(currentList)
    }

    override fun updateLastTaken(slug: String, timestamp: Long) {
        val currentList = getSavedMedications().toMutableList()
        val index = currentList.indexOfFirst { it.slug == slug }
        if (index != -1) {
            val med = currentList[index]
            currentList[index] = med.copy(lastTakenTimestamp = timestamp)
            persistSavedMedications(currentList)
        }
    }

    override fun updateSchedule(slug: String, intervalHours: Int, dosageNote: String) {
        val currentList = getSavedMedications().toMutableList()
        val index = currentList.indexOfFirst { it.slug == slug }
        if (index != -1) {
            val med = currentList[index]
            currentList[index] = med.copy(scheduleIntervalHours = intervalHours, dosageNote = dosageNote)
            persistSavedMedications(currentList)
        }
    }

    private fun persistSavedMedications(list: List<Medication>) {
        try {
            val jsonArray = JSONArray()
            for (med in list) {
                val obj = JSONObject().apply {
                    put("slug", med.slug)
                    put("name", med.name)
                    put("activeSubstance", med.activeSubstance)
                    put("description", med.description)
                    put("maxDailyDose", med.maxDailyDose)
                    put("barcode", med.barcode)
                    put("tags", JSONArray(med.tags))
                    put("presentations", JSONArray(med.presentations))
                    put("dos", JSONArray(med.dos))
                    put("donts", JSONArray(med.donts))
                    put("scheduleIntervalHours", med.scheduleIntervalHours)
                    put("lastTakenTimestamp", med.lastTakenTimestamp)
                    put("dosageNote", med.dosageNote)
                }
                jsonArray.put(obj)
            }
            prefs.edit().putString("saved_meds_list", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun jsonObjToMedication(obj: JSONObject): Medication {
        val tagsArr = obj.optJSONArray("tags")
        val tags = mutableListOf<String>()
        if (tagsArr != null) {
            for (i in 0 until tagsArr.length()) {
                val t = tagsArr.opt(i)
                if (t is String) tags.add(t)
                else if (t is JSONObject) tags.add(t.optString("slug", t.optString("name", "")))
            }
        }

        val presArr = obj.optJSONArray("presentations")
        val presentations = mutableListOf<String>()
        if (presArr != null) {
            for (i in 0 until presArr.length()) {
                presentations.add(presArr.optString(i))
            }
        }
        if (presentations.isEmpty()) presentations.add("Apresentação standard")

        val dosArr = obj.optJSONArray("dos")
        val dos = mutableListOf<String>()
        if (dosArr != null) {
            for (i in 0 until dosArr.length()) dos.add(dosArr.optString(i))
        }

        val dontsArr = obj.optJSONArray("donts")
        val donts = mutableListOf<String>()
        if (dontsArr != null) {
            for (i in 0 until dontsArr.length()) donts.add(dontsArr.optString(i))
        }

        return Medication(
            slug = obj.optString("slug", "med-${System.currentTimeMillis()}"),
            name = obj.optString("name", "Medicamento"),
            activeSubstance = obj.optString("activeSubstance", "Princípio Ativo"),
            description = obj.optString("description", "Informação terapêutica e farmacológica detalhada."),
            maxDailyDose = obj.optString("maxDailyDose", "Conforme indicação médica"),
            barcode = obj.optString("barcode", "5600000000000"),
            tags = if (tags.isNotEmpty()) tags else listOf("geral"),
            presentations = presentations,
            dos = dos,
            donts = donts,
            scheduleIntervalHours = obj.optInt("scheduleIntervalHours", 8),
            lastTakenTimestamp = obj.optLong("lastTakenTimestamp", 0L),
            dosageNote = obj.optString("dosageNote", "1 comprimido")
        )
    }
}
