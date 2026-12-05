package com.example.clarifica.features.achievements.data

import android.content.Context
import android.content.SharedPreferences
import com.example.clarifica.core.result.Resource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface AchievementRepository {
    fun getQuizzesCompleted(): Int
    fun incrementQuizCompleted()
    fun getArticlesRead(): Int
    fun incrementArticleRead()
    fun getTotalXp(): Int
    suspend fun getBadges(): Resource<List<Badge>>
}

class AchievementRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
) : AchievementRepository {

    private val prefs: SharedPreferences = context.getSharedPreferences("clarifica_achievements", Context.MODE_PRIVATE)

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

    override fun getQuizzesCompleted(): Int = prefs.getInt("quizzes_completed", 0)

    override fun incrementQuizCompleted() {
        val current = getQuizzesCompleted()
        prefs.edit().putInt("quizzes_completed", current + 1).apply()
        addXp(50)
    }

    override fun getArticlesRead(): Int = prefs.getInt("articles_read", 0)

    override fun incrementArticleRead() {
        val current = getArticlesRead()
        prefs.edit().putInt("articles_read", current + 1).apply()
        addXp(20)
    }

    override fun getTotalXp(): Int = prefs.getInt("total_xp", 120)

    private fun addXp(amount: Int) {
        val current = getTotalXp()
        prefs.edit().putInt("total_xp", current + amount).apply()
    }

    override suspend fun getBadges(): Resource<List<Badge>> = withContext(Dispatchers.IO) {
        try {
            val quizzes = getQuizzesCompleted()
            val articles = getArticlesRead()
            val totalXp = getTotalXp()

            val list = defaultBadges.map { badge ->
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
            Resource.Success(list)
        } catch (e: Exception) {
            Resource.Error("Erro ao carregar conquistas.", e)
        }
    }
}
