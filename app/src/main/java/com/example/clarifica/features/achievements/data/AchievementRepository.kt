package com.example.clarifica.features.achievements.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class AchievementRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("clarifica_achievements", Context.MODE_PRIVATE)
    private val baseUrl = "http://10.0.2.2:3000/api"

    private val defaultBadges = listOf(
        Badge(
            id = "first_quiz",
            title = "Iniciado da Saúde",
            description = "Responda ao seu primeiro quiz clínico.",
            icon = "quiz",
            requiredCount = 1,
            xpReward = 50
        ),
        Badge(
            id = "curious_reader",
            title = "Leitor Preventivo",
            description = "Leia 3 artigos de saúde comunitária.",
            icon = "book",
            requiredCount = 3,
            xpReward = 100
        ),
        Badge(
            id = "quiz_master",
            title = "Mestre do Saber",
            description = "Complete 5 quizzes com sucesso.",
            icon = "star",
            requiredCount = 5,
            xpReward = 250
        ),
        Badge(
            id = "uls_guardian",
            title = "Guardião ULS",
            description = "Atinja 500 XP em atividades de saúde.",
            icon = "shield",
            requiredCount = 500,
            xpReward = 500
        )
    )

    fun getQuizzesCompleted(): Int = prefs.getInt("quizzes_completed", 0)

    fun incrementQuizCompleted() {
        val current = getQuizzesCompleted()
        prefs.edit().putInt("quizzes_completed", current + 1).apply()
        addXp(50)
    }

    fun getArticlesRead(): Int = prefs.getInt("articles_read", 0)

    fun incrementArticleRead() {
        val current = getArticlesRead()
        prefs.edit().putInt("articles_read", current + 1).apply()
        addXp(20)
    }

    fun getTotalXp(): Int = prefs.getInt("total_xp", 120)

    private fun addXp(amount: Int) {
        val current = getTotalXp()
        prefs.edit().putInt("total_xp", current + amount).apply()
    }

    suspend fun getBadges(): List<Badge> = withContext(Dispatchers.IO) {
        val definitions = try {
            val connection = URL("$baseUrl/gamification/badges").openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 400
            connection.readTimeout = 400

            if (connection.responseCode == 200) {
                val jsonStr = BufferedReader(InputStreamReader(connection.inputStream)).readText()
                parseBadgesJson(jsonStr)
            } else {
                defaultBadges
            }
        } catch (e: Exception) {
            defaultBadges
        }

        val quizzes = getQuizzesCompleted()
        val articles = getArticlesRead()
        val totalXp = getTotalXp()

        definitions.map { badge ->
            val currentCount = when (badge.id) {
                "first_quiz", "quiz_master" -> quizzes
                "curious_reader" -> articles
                "uls_guardian" -> totalXp
                else -> quizzes
            }
            badge.copy(
                currentCount = currentCount,
                isUnlocked = currentCount >= badge.requiredCount
            )
        }
    }

    private fun parseBadgesJson(jsonStr: String): List<Badge> {
        val list = mutableListOf<Badge>()
        try {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    Badge(
                        id = obj.optString("id", "badge-${i}"),
                        title = obj.optString("title", "Medalha"),
                        description = obj.optString("description", "Descrição"),
                        icon = obj.optString("icon", "shield"),
                        requiredCount = obj.optInt("requiredCount", 1),
                        xpReward = obj.optInt("xpReward", 100)
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return if (list.isEmpty()) defaultBadges else list
    }
}
