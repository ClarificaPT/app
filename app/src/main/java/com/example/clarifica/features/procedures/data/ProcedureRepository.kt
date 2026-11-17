package com.example.clarifica.features.procedures.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class ProcedureRepository(context: Context) {
    private val baseUrl = "http://10.0.2.2:3000/api"

    private val mockProcedures = listOf(
        Procedure(
            slug = "colonoscopia-total",
            title = "Colonoscopia Total",
            category = "ENDOSCOPY",
            summary = "Exame endoscópico para visualização do intestino grosso e reto com preparação rigorosa.",
            description = "A colonoscopia permite diagnosticar lesões, pólipos e inflamações intestinais com alta precisão.",
            preparationTimeline = listOf(
                PrepStep("5 Dias Antes", "Dieta pobre em fibras", "Evite cereais integrais, legumes com pele, frutos com grainha e sementes."),
                PrepStep("Véspera do Exame", "Dieta líquida clara e Início da Laxante", "Beba caldos coados, chás e água. Tome a solução de limpeza intestinal conforme indicação médica."),
                PrepStep("Dia do Exame", "Jejum absoluto e Acompanhante", "Mantenha jejum total nas 4 horas anteriores. É obrigatório fazer-se acompanhar por um adulto responsável após a sedação."),
                PrepStep("Recuperação", "Regresso gradual à dieta", "Pode retomar a alimentação normal leve após 2 horas da alta, se tolerado.")
            ),
            pros = listOf("Diagnóstico precoce de pólipos e cancro colorretal", "Permite remoção indolor de lesões (polipectomia)", "Elevada segurança com sedação monitorizada"),
            risks = listOf("Desconforto abdominal ligeiro e gases após o exame", "Risco muito baixo de hemorragia ou perfuração intestinal (< 0.1%)"),
            tags = listOf("gastroenterologia", "endoscopia", "prevencao")
        ),
        Procedure(
            slug = "ressonancia-magnetica-cerebral",
            title = "Ressonância Magnética Cerebral",
            category = "IMAGING_EXAM",
            summary = "Exame imagiológico de alta resolução sem radiação ionizante para estudo detalhado do cérebro.",
            description = "Utiliza campo magnético forte e ondas de rádio para gerar imagens transversais do tecido cerebral.",
            preparationTimeline = listOf(
                PrepStep("3 Dias Antes", "Verificação de Metais", "Informe o técnico sobre pacemakers, próteses metálicas, clips cirúrgicos ou claustrofobia."),
                PrepStep("Véspera do Exame", "Retirar objetos metálicos", "Certifique-se de não trazer brincos, colares, relógios ou cartões com banda magnética."),
                PrepStep("Dia do Exame", "Colocação de auscultadores", "O exame emite ruídos intensos; serão fornecidos protetores auriculares. Mantenha-se imóvel durante a captura.")
            ),
            pros = listOf("Ausência total de radiação ionizante", "Excelente definição de estruturas cerebrais e vasos", "Não invasivo e indolor"),
            risks = listOf("Sensação de claustrofobia no interior do equipamento", "Reação alérgica rara ao contraste à base de gadolínio"),
            tags = listOf("neurologia", "imagiologia", "exames")
        ),
        Procedure(
            slug = "analises-sangue-perfil-lipidico",
            title = "Análises ao Sangue: Perfil Lipídico e Glicemia",
            category = "LAB_TEST",
            summary = "Colheita de sangue venoso para avaliação de colesterol total, triglicéridos e glicose em jejum.",
            description = "Exame analítico fundamental para rastreio cardiovascular e metabólico na medicina preventiva.",
            preparationTimeline = listOf(
                PrepStep("Na Véspera", "Jejum de 8 a 12 horas", "Evite refeições ricas em gorduras na noite anterior ao exame."),
                PrepStep("Dia da Colheita", "Manter jejum hídrico leve", "Pode beber pequenos goles de água simples se necessário. Evite esforço físico intenso antes da colheita.")
            ),
            pros = listOf("Rápido, seguro e minimamente invasivo", "Essencial para prevenção de risco cardiovascular", "Resultados disponíveis em 24 a 48 horas"),
            risks = listOf("Pequena dor momentânea na picada", "Ligeiro hematoma no local da punção que desaparece em poucos dias"),
            tags = listOf("patologia-clinica", "analises", "cardiologia")
        )
    )

    suspend fun getProcedures(category: String? = null, tag: String? = null): List<Procedure> = withContext(Dispatchers.IO) {
        try {
            var urlString = "$baseUrl/procedures"
            val params = mutableListOf<String>()
            if (!category.isNullOrBlank()) params.add("category=${URLEncoder.encode(category, "UTF-8")}")
            if (!tag.isNullOrBlank()) params.add("tag=${URLEncoder.encode(tag, "UTF-8")}")
            if (params.isNotEmpty()) {
                urlString += "?" + params.joinToString("&")
            }

            val connection = URL(urlString).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 400
            connection.readTimeout = 400

            if (connection.responseCode == 200) {
                val jsonStr = BufferedReader(InputStreamReader(connection.inputStream)).readText()
                parseProceduresJson(jsonStr)
            } else {
                filterMockProcedures(category, tag)
            }
        } catch (e: Exception) {
            filterMockProcedures(category, tag)
        }
    }

    suspend fun getProcedureBySlug(slug: String): Procedure? = withContext(Dispatchers.IO) {
        try {
            val connection = URL("$baseUrl/procedures/$slug").openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 400
            connection.readTimeout = 400

            if (connection.responseCode == 200) {
                val jsonStr = BufferedReader(InputStreamReader(connection.inputStream)).readText()
                parseSingleProcedureJson(jsonStr)
            } else {
                mockProcedures.find { it.slug == slug }
            }
        } catch (e: Exception) {
            mockProcedures.find { it.slug == slug }
        }
    }

    private fun filterMockProcedures(category: String?, tag: String?): List<Procedure> {
        return mockProcedures.filter { proc ->
            val matchesCategory = category.isNullOrBlank() || proc.category.equals(category, ignoreCase = true)
            val matchesTag = tag.isNullOrBlank() || proc.tags.contains(tag)
            matchesCategory && matchesTag
        }
    }

    private fun parseProceduresJson(jsonStr: String): List<Procedure> {
        val list = mutableListOf<Procedure>()
        try {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                list.add(jsonObjToProcedure(jsonArray.getJSONObject(i)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return if (list.isEmpty()) mockProcedures else list
    }

    private fun parseSingleProcedureJson(jsonStr: String): Procedure {
        val obj = JSONObject(jsonStr)
        return jsonObjToProcedure(obj)
    }

    private fun jsonObjToProcedure(obj: JSONObject): Procedure {
        val timelineArr = obj.optJSONArray("preparationTimeline") ?: obj.optJSONArray("timeline")
        val timeline = mutableListOf<PrepStep>()
        if (timelineArr != null) {
            for (i in 0 until timelineArr.length()) {
                val stepObj = timelineArr.getJSONObject(i)
                timeline.add(
                    PrepStep(
                        phase = stepObj.optString("phase", "Preparação"),
                        instruction = stepObj.optString("instruction", ""),
                        details = stepObj.optString("details", "")
                    )
                )
            }
        }

        val prosArr = obj.optJSONArray("pros")
        val pros = mutableListOf<String>()
        if (prosArr != null) {
            for (i in 0 until prosArr.length()) pros.add(prosArr.optString(i))
        }

        val risksArr = obj.optJSONArray("risks")
        val risks = mutableListOf<String>()
        if (risksArr != null) {
            for (i in 0 until risksArr.length()) risks.add(risksArr.optString(i))
        }

        val tagsArr = obj.optJSONArray("tags")
        val tags = mutableListOf<String>()
        if (tagsArr != null) {
            for (i in 0 until tagsArr.length()) tags.add(tagsArr.optString(i))
        }

        return Procedure(
            slug = obj.optString("slug", "proc-${System.currentTimeMillis()}"),
            title = obj.optString("title", "Procedimento Clínico"),
            category = obj.optString("category", "IMAGING_EXAM"),
            summary = obj.optString("summary", "Resumo do exame."),
            description = obj.optString("description", "Descrição detalhada."),
            preparationTimeline = timeline.ifEmpty { listOf(PrepStep("Dia do Exame", "Seguir indicações médicas", "")) },
            pros = pros.ifEmpty { listOf("Diagnóstico seguro") },
            risks = risks.ifEmpty { listOf("Riscos mínimos") },
            tags = tags.ifEmpty { listOf("exames") }
        )
    }
}
