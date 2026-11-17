package com.example.clarifica.features.medications.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MedicationRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("clarifica_meds_prefs", Context.MODE_PRIVATE)
    private val baseUrl = "http://10.0.2.2:3000/api"

    private val mockCatalog = listOf(
        Medication(
            slug = "ben-u-ron-paracetamol",
            name = "Ben-u-ron",
            activeSubstance = "Paracetamol",
            description = "Antipirético e analgésico de uso comum para alívio de dores ligeiras a moderadas e febre.",
            maxDailyDose = "4000mg para adultos (máx. 8 comprimidos de 500mg)",
            barcode = "5601145001234",
            tags = listOf("dor-e-febre", "analgesicos"),
            presentations = listOf("Comprimidos 500mg (20 un)", "Xarope Infantil 24mg/ml", "Supositórios 250mg"),
            dos = listOf("Tomar com um copo de água", "Respeitar o intervalo mínimo de 4 a 6 horas entre tomas", "Manter fora do alcance das crianças"),
            donts = listOf("Não exceder a dose máxima diária", "Não tomar em simultâneo com outros medicamentos contendo paracetamol", "Evitar o consumo excessivo de álcool durante o tratamento")
        ),
        Medication(
            slug = "brufen-ibuprofeno",
            name = "Brufen",
            activeSubstance = "Ibuprofeno",
            description = "Anti-inflamatório não esteroide (AINE) indicado para dores musculares, articulares, dentes e febre.",
            maxDailyDose = "1200mg a 2400mg para adultos, repartido por tomas",
            barcode = "5601145005678",
            tags = listOf("dor-e-febre", "anti-inflamatorios"),
            presentations = listOf("Comprimidos revestidos 400mg (20 un)", "Suspensão oral 20mg/ml"),
            dos = listOf("Tomar preferencialmente às refeições para proteger o estômago", "Usar a menor dose eficaz pelo menor tempo necessário"),
            donts = listOf("Não tomar se tiver úlcera gástrica ativa", "Evitar o uso prolongado sem supervisão médica", "Não recomendado em caso de insuficiência renal grave")
        ),
        Medication(
            slug = "clamoxyl-amoxicilina",
            name = "Clamoxyl",
            activeSubstance = "Amoxicilina",
            description = "Antibiótico do grupo das penicilinas indicado para infeções bacterianas respiratórias, ouvido e garganta.",
            maxDailyDose = "Conforme prescrição médica estrita (geralmente 750mg a 3g/dia)",
            barcode = "5601145009012",
            tags = listOf("antibioticos", "infeccoes"),
            presentations = listOf("Cápsulas 500mg (16 un)", "Suspensão oral 250mg/5ml"),
            dos = listOf("Completar todo o ciclo de antibiótico prescrito mesmo que os sintomas desapareçam", "Tomar a horas certas"),
            donts = listOf("Não interromper o tratamento por iniciativa própria", "Nunca reutilizar sobras de antibiótico de tratamentos anteriores")
        )
    )

    suspend fun getMedications(search: String? = null, tag: String? = null): List<Medication> = withContext(Dispatchers.IO) {
        try {
            var urlString = "$baseUrl/medications"
            val params = mutableListOf<String>()
            if (!search.isNullOrBlank()) params.add("search=${URLEncoder.encode(search, "UTF-8")}")
            if (!tag.isNullOrBlank()) params.add("tag=${URLEncoder.encode(tag, "UTF-8")}")
            if (params.isNotEmpty()) {
                urlString += "?" + params.joinToString("&")
            }

            val connection = URL(urlString).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 400
            connection.readTimeout = 400

            if (connection.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val responseStr = reader.readText()
                reader.close()
                parseMedicationsJson(responseStr)
            } else {
                filterMockCatalog(search, tag)
            }
        } catch (e: Exception) {
            filterMockCatalog(search, tag)
        }
    }

    suspend fun getMedicationByBarcode(barcode: String): Medication? = withContext(Dispatchers.IO) {
        try {
            val urlString = "$baseUrl/medications/barcode/$barcode"
            val connection = URL(urlString).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 400
            connection.readTimeout = 400

            if (connection.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val responseStr = reader.readText()
                reader.close()
                parseSingleMedicationJson(responseStr)
            } else {
                mockCatalog.find { it.barcode == barcode }
            }
        } catch (e: Exception) {
            mockCatalog.find { it.barcode == barcode }
        }
    }

    suspend fun getMedicationBySlug(slug: String): Medication? = withContext(Dispatchers.IO) {
        try {
            val urlString = "$baseUrl/medications/$slug"
            val connection = URL(urlString).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 400
            connection.readTimeout = 400

            if (connection.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val responseStr = reader.readText()
                reader.close()
                parseSingleMedicationJson(responseStr)
            } else {
                mockCatalog.find { it.slug == slug }
            }
        } catch (e: Exception) {
            mockCatalog.find { it.slug == slug }
        }
    }

    fun getSavedMedications(): List<Medication> {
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

    fun saveMedication(medication: Medication) {
        val currentList = getSavedMedications().toMutableList()
        if (currentList.none { it.slug == medication.slug || it.barcode == medication.barcode }) {
            currentList.add(0, medication)
            persistSavedMedications(currentList)
        }
    }

    fun removeSavedMedication(slug: String) {
        val currentList = getSavedMedications().toMutableList()
        currentList.removeAll { it.slug == slug }
        persistSavedMedications(currentList)
    }

    fun updateLastTaken(slug: String, timestamp: Long) {
        val currentList = getSavedMedications().toMutableList()
        val index = currentList.indexOfFirst { it.slug == slug }
        if (index != -1) {
            val med = currentList[index]
            currentList[index] = med.copy(lastTakenTimestamp = timestamp)
            persistSavedMedications(currentList)
        }
    }

    fun updateSchedule(slug: String, intervalHours: Int, dosageNote: String) {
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

    private fun filterMockCatalog(search: String?, tag: String?): List<Medication> {
        return mockCatalog.filter { med ->
            val matchesSearch = search.isNullOrBlank() ||
                med.name.contains(search, ignoreCase = true) ||
                med.activeSubstance.contains(search, ignoreCase = true) ||
                med.description.contains(search, ignoreCase = true)
            val matchesTag = tag.isNullOrBlank() || med.tags.contains(tag)
            matchesSearch && matchesTag
        }
    }

    private fun parseMedicationsJson(jsonStr: String): List<Medication> {
        val list = mutableListOf<Medication>()
        try {
            val jsonArray = if (jsonStr.trim().startsWith("[")) {
                JSONArray(jsonStr)
            } else {
                val root = JSONObject(jsonStr)
                root.optJSONArray("data") ?: root.optJSONArray("items") ?: JSONArray()
            }
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(jsonObjToMedication(obj))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return if (list.isEmpty()) mockCatalog else list
    }

    private fun parseSingleMedicationJson(jsonStr: String): Medication {
        val obj = JSONObject(jsonStr)
        return jsonObjToMedication(obj)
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
        if (dos.isEmpty()) dos.add("Seguir rigorosamente a indicação médica ou posologia do folheto.")

        val dontsArr = obj.optJSONArray("donts")
        val donts = mutableListOf<String>()
        if (dontsArr != null) {
            for (i in 0 until dontsArr.length()) donts.add(dontsArr.optString(i))
        }
        if (donts.isEmpty()) donts.add("Não exceder a dose recomendada sem aconselhamento clínico.")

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
