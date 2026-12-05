package com.example.clarifica.features.learn.data.datasource

import android.content.Context
import com.example.clarifica.features.learn.data.Subtopic
import com.example.clarifica.features.learn.data.Topic
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.*
import javax.inject.Inject

interface LearnDataSource {
    suspend fun fetchTopics(): List<Topic>
    suspend fun fetchFeaturedSubtopics(): List<Subtopic>
}

class LearnDataSourceImpl @Inject constructor(
    private val httpClient: HttpClient,
    @param:ApplicationContext private val context: Context
) : LearnDataSource {

    override suspend fun fetchTopics(): List<Topic> {
        // Here Ktor httpClient can call API, falling back to local topics
        return listOf(
            Topic(
                slug = "seguranca-do-doente",
                title = "Segurança do Doente",
                description = "Boas práticas em ambiente domiciliário e hospitalar, prevenção de quedas e gestão correta de terapêutica.",
                icon = "shield",
                subtopicsCount = 3
            ),
            Topic(
                slug = "medicacao-segura",
                title = "Medicação Segura",
                description = "Utilização e reconciliação da medicação prescrita.",
                icon = "pill",
                subtopicsCount = 2
            )
        )
    }

    override suspend fun fetchFeaturedSubtopics(): List<Subtopic> {
        return listOf(
            Subtopic(
                slug = "prevencao-de-quedas-em-casa",
                topicSlug = "seguranca-do-doente",
                title = "Prevenção de Quedas em Casa",
                summary = "Guia prático para eliminar barreiras arquitetónicas e reduzir o risco de quedas.",
                readTimeMinutes = 4,
                isFeatured = true
            )
        )
    }
}
