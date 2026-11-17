package com.example.clarifica.features.learn.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class LearnRepository(context: Context) {
    private val baseUrl = "http://10.0.2.2:3000/api"

    private val mockTopics = listOf(
        Topic(
            slug = "seguranca-do-doente",
            title = "Segurança do Doente",
            description = "Boas práticas em ambiente domiciliário e hospitalar, prevenção de quedas e gestão correta de terapêutica.",
            icon = "shield",
            subtopicsCount = 3,
            subtopics = listOf(
                Subtopic(
                    slug = "prevencao-de-quedas-em-casa",
                    topicSlug = "seguranca-do-doente",
                    title = "Prevenção de Quedas em Casa",
                    summary = "Guia prático para eliminar barreiras arquitetónicas e reduzir o risco de quedas em idosos e utentes com mobilidade reduzida.",
                    readTimeMinutes = 4,
                    isFeatured = true,
                    contentModules = listOf(
                        ContentModule("Iluminação Adequada", "Garanta que corredores, escadas e casas de banho possuem iluminação eficiente, com interruptores acessíveis junto à cama."),
                        ContentModule("Remoção de Tapetes Soltos", "Tapetes não fixados são a principal causa de tropeçamento. Substitua-os por superfícies antiderrapantes ou remova-os."),
                        ContentModule("Barras de Apoio", "Instale barras de apoio na banheira, duche e junto à sanita para maior estabilidade.")
                    ),
                    clinicalAlerts = listOf("Em caso de queda com tonturas ou perda de consciência, contacte imediatamente o SNS 24 (808 24 24 24)."),
                    checklist = listOf("Iluminação de presença no corredor", "Calçado antiderrapante fechado", "Desobstrução de passagens livres de fios e móveis baixos"),
                    quiz = Quiz(
                        "Qual é o principal fator de risco para quedas no domicílio?",
                        listOf("Iluminação fraca", "Tapetes soltos e falta de apoios", "Uso de óculos de leitura", "Temperatura ambiente"),
                        1,
                        "Tapetes soltos e ausência de barras de apoio representam mais de 60% dos incidentes com quedas em casa."
                    )
                ),
                Subtopic(
                    slug = "gestao-correta-de-medicamentos",
                    topicSlug = "seguranca-do-doente",
                    title = "Gestão Correta de Medicamentos",
                    summary = "Como organizar, armazenar e tomar a medicação prescrita sem duplicar doses ou falhar horários.",
                    readTimeMinutes = 5,
                    isFeatured = false,
                    contentModules = listOf(
                        ContentModule("Uso de Tabuleiros Semanais (Piluleiros)", "O piluleiro semanal ajuda a visualizar claramente se a toma do dia foi efetuada."),
                        ContentModule("Armazenamento Ideal", "Evite a humidade da casa de banho. Guarde os medicamentos num local fresco, seco e fora do alcance de crianças.")
                    ),
                    clinicalAlerts = listOf("Nunca tome medicamentos fora do prazo de validade nem partilhe prescrições médicas."),
                    checklist = listOf("Verificar validade mensalmente", "Guardar folheto informativo na caixa original")
                )
            )
        ),
        Topic(
            slug = "prevencao-e-estilo-de-vida",
            title = "Prevenção & Estilo de Vida",
            description = "Alimentação equilibrada, hidratação no verão e práticas de exercício físico para todas as idades.",
            icon = "heart",
            subtopicsCount = 2,
            subtopics = listOf(
                Subtopic(
                    slug = "hidratacao-e-ondas-de-calor",
                    topicSlug = "prevencao-e-estilo-de-vida",
                    title = "Hidratação em Períodos de Calor Extremo",
                    summary = "Estratégias vitais para prevenir a desidratação em idosos e crianças durante o verão.",
                    readTimeMinutes = 3,
                    isFeatured = true,
                    contentModules = listOf(
                        ContentModule("Consumo de Água Frequente", "Beba pelo menos 1,5L a 2L de água por dia, mesmo sem sentir sede."),
                        ContentModule("Alimentos Frescos", "Incorpore sopa fria, fruta rica em água (melancia, melão) e saladas nas refeições principais.")
                    ),
                    clinicalAlerts = listOf("Sinais de alerta de insolação: boca seca, confusão mental, pele quente e seca, ausência de urina."),
                    checklist = listOf("Ter sempre garrafa de água por perto", "Evitar exposição solar entre as 11h e as 17h")
                )
            )
        )
    )

    suspend fun getTopics(): List<Topic> = withContext(Dispatchers.IO) {
        try {
            val connection = URL("$baseUrl/topics").openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 400
            connection.readTimeout = 400

            if (connection.responseCode == 200) {
                val jsonStr = BufferedReader(InputStreamReader(connection.inputStream)).readText()
                parseTopicsJson(jsonStr)
            } else {
                mockTopics
            }
        } catch (e: Exception) {
            mockTopics
        }
    }

    suspend fun getFeaturedSubtopics(): List<Subtopic> = withContext(Dispatchers.IO) {
        try {
            val connection = URL("$baseUrl/topics/subtopics/featured").openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 400
            connection.readTimeout = 400

            if (connection.responseCode == 200) {
                val jsonStr = BufferedReader(InputStreamReader(connection.inputStream)).readText()
                parseSubtopicsJson(jsonStr)
            } else {
                mockTopics.flatMap { it.subtopics }.filter { it.isFeatured }
            }
        } catch (e: Exception) {
            mockTopics.flatMap { it.subtopics }.filter { it.isFeatured }
        }
    }

    suspend fun getTopicBySlug(slug: String): Topic? = withContext(Dispatchers.IO) {
        try {
            val connection = URL("$baseUrl/topics/$slug").openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 400
            connection.readTimeout = 400

            if (connection.responseCode == 200) {
                val jsonStr = BufferedReader(InputStreamReader(connection.inputStream)).readText()
                parseSingleTopicJson(jsonStr)
            } else {
                mockTopics.find { it.slug == slug }
            }
        } catch (e: Exception) {
            mockTopics.find { it.slug == slug }
        }
    }

    suspend fun getSubtopic(topicSlug: String, subtopicSlug: String): Subtopic? = withContext(Dispatchers.IO) {
        try {
            val connection = URL("$baseUrl/topics/$topicSlug/subtopics/$subtopicSlug").openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 400
            connection.readTimeout = 400

            if (connection.responseCode == 200) {
                val jsonStr = BufferedReader(InputStreamReader(connection.inputStream)).readText()
                parseSingleSubtopicJson(jsonStr)
            } else {
                mockTopics.find { it.slug == topicSlug }?.subtopics?.find { it.slug == subtopicSlug }
            }
        } catch (e: Exception) {
            mockTopics.find { it.slug == topicSlug }?.subtopics?.find { it.slug == subtopicSlug }
        }
    }

    private fun parseTopicsJson(jsonStr: String): List<Topic> {
        val list = mutableListOf<Topic>()
        try {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(jsonObjToTopic(obj))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return if (list.isEmpty()) mockTopics else list
    }

    private fun parseSingleTopicJson(jsonStr: String): Topic {
        val obj = JSONObject(jsonStr)
        return jsonObjToTopic(obj)
    }

    private fun jsonObjToTopic(obj: JSONObject): Topic {
        val subsArr = obj.optJSONArray("subtopics") ?: obj.optJSONArray("articles")
        val subs = mutableListOf<Subtopic>()
        if (subsArr != null) {
            for (i in 0 until subsArr.length()) {
                subs.add(jsonObjToSubtopic(subsArr.getJSONObject(i)))
            }
        }
        return Topic(
            slug = obj.optString("slug", "topic-${System.currentTimeMillis()}"),
            title = obj.optString("title", "Tópico de Saúde"),
            description = obj.optString("description", "Descrição clínica e educativa."),
            icon = obj.optString("icon", "heart"),
            subtopicsCount = obj.optInt("subtopicsCount", subs.size),
            subtopics = subs.ifEmpty { mockTopics.firstOrNull { it.slug == obj.optString("slug") }?.subtopics ?: emptyList() }
        )
    }

    private fun parseSubtopicsJson(jsonStr: String): List<Subtopic> {
        val list = mutableListOf<Subtopic>()
        try {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                list.add(jsonObjToSubtopic(jsonArray.getJSONObject(i)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return if (list.isEmpty()) mockTopics.flatMap { it.subtopics }.filter { it.isFeatured } else list
    }

    private fun parseSingleSubtopicJson(jsonStr: String): Subtopic {
        val obj = JSONObject(jsonStr)
        return jsonObjToSubtopic(obj)
    }

    private fun jsonObjToSubtopic(obj: JSONObject): Subtopic {
        val modulesArr = obj.optJSONArray("contentModules") ?: obj.optJSONArray("modules")
        val modules = mutableListOf<ContentModule>()
        if (modulesArr != null) {
            for (i in 0 until modulesArr.length()) {
                val mObj = modulesArr.getJSONObject(i)
                modules.add(ContentModule(mObj.optString("heading", "Módulo"), mObj.optString("body", "")))
            }
        }

        val alertsArr = obj.optJSONArray("clinicalAlerts") ?: obj.optJSONArray("alerts")
        val alerts = mutableListOf<String>()
        if (alertsArr != null) {
            for (i in 0 until alertsArr.length()) alerts.add(alertsArr.optString(i))
        }

        val checklistArr = obj.optJSONArray("checklist")
        val checklist = mutableListOf<String>()
        if (checklistArr != null) {
            for (i in 0 until checklistArr.length()) checklist.add(checklistArr.optString(i))
        }

        val quizObj = obj.optJSONObject("quiz")
        val quiz = if (quizObj != null) {
            val optsArr = quizObj.optJSONArray("options")
            val opts = mutableListOf<String>()
            if (optsArr != null) {
                for (i in 0 until optsArr.length()) opts.add(optsArr.optString(i))
            }
            Quiz(
                question = quizObj.optString("question", "Questão clínica"),
                options = opts,
                correctIndex = quizObj.optInt("correctIndex", 0),
                explanation = quizObj.optString("explanation", "Explicação detalhada.")
            )
        } else null

        return Subtopic(
            slug = obj.optString("slug", "sub-${System.currentTimeMillis()}"),
            topicSlug = obj.optString("topicSlug", "seguranca-do-doente"),
            title = obj.optString("title", "Artigo Educativo"),
            summary = obj.optString("summary", "Resumo do artigo clínico."),
            readTimeMinutes = obj.optInt("readTimeMinutes", 4),
            isFeatured = obj.optBoolean("isFeatured", false),
            contentModules = modules.ifEmpty { listOf(ContentModule("Introdução", "Conteúdo educativo detalhado.")) },
            clinicalAlerts = alerts,
            checklist = checklist,
            quiz = quiz
        )
    }
}
