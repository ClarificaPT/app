package com.example.clarifica.features.learn.data

import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.learn.data.datasource.LearnDataSource
import com.example.clarifica.features.learn.data.datasource.ArticleProgressDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface LearnRepository {
    suspend fun getTopics(): Resource<List<Topic>>
    suspend fun getFeaturedSubtopics(): Resource<List<Subtopic>>
    suspend fun getTopicBySlug(slug: String): Resource<Topic?>
    suspend fun getSubtopic(topicSlug: String, subtopicSlug: String): Resource<Subtopic?>
    suspend fun getArticleProgress(userId: String, subtopicSlug: String): ArticleProgress?
    fun observeArticleProgress(userId: String): Flow<List<ArticleProgress>>
    suspend fun saveArticleProgress(userId: String, subtopicSlug: String, progress: ArticleProgress)
}

class LearnRepositoryImpl @Inject constructor(
    private val dataSource: LearnDataSource,
    private val articleProgressDataSource: ArticleProgressDataSource
) : LearnRepository {

    override suspend fun getArticleProgress(userId: String, subtopicSlug: String): ArticleProgress? =
        articleProgressDataSource.getProgress(userId, subtopicSlug)

    override fun observeArticleProgress(userId: String): Flow<List<ArticleProgress>> =
        articleProgressDataSource.observeAllProgress(userId)

    override suspend fun saveArticleProgress(userId: String, subtopicSlug: String, progress: ArticleProgress) {
        articleProgressDataSource.saveProgress(userId, subtopicSlug, progress)
    }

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
