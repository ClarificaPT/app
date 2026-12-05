package com.example.clarifica.features.learn.data

import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.learn.data.datasource.LearnDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface LearnRepository {
    suspend fun getTopics(): Resource<List<Topic>>
    suspend fun getFeaturedSubtopics(): Resource<List<Subtopic>>
    suspend fun getTopicBySlug(slug: String): Resource<Topic?>
    suspend fun getSubtopic(topicSlug: String, subtopicSlug: String): Resource<Subtopic?>
}

class LearnRepositoryImpl @Inject constructor(
    private val dataSource: LearnDataSource
) : LearnRepository {

    override suspend fun getTopics(): Resource<List<Topic>> = withContext(Dispatchers.IO) {
        try {
            val topics = dataSource.fetchTopics()
            Resource.Success(topics)
        } catch (e: Exception) {
            Resource.Error("Erro ao carregar tópicos.", e)
        }
    }

    override suspend fun getFeaturedSubtopics(): Resource<List<Subtopic>> = withContext(Dispatchers.IO) {
        try {
            val subtopics = dataSource.fetchFeaturedSubtopics()
            Resource.Success(subtopics)
        } catch (e: Exception) {
            Resource.Error("Erro ao carregar subtópicos em destaque.", e)
        }
    }

    override suspend fun getTopicBySlug(slug: String): Resource<Topic?> = withContext(Dispatchers.IO) {
        try {
            val topics = dataSource.fetchTopics()
            Resource.Success(topics.find { it.slug == slug })
        } catch (e: Exception) {
            Resource.Error("Erro ao obter tópico.", e)
        }
    }

    override suspend fun getSubtopic(topicSlug: String, subtopicSlug: String): Resource<Subtopic?> = withContext(Dispatchers.IO) {
        try {
            val subtopics = dataSource.fetchFeaturedSubtopics()
            Resource.Success(subtopics.find { it.slug == subtopicSlug })
        } catch (e: Exception) {
            Resource.Error("Erro ao obter subtópico.", e)
        }
    }
}
