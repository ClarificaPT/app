package com.example.clarifica.features.learn.ui

import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.AppTextSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.result.Resource
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.components.ShortcutCard
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.features.learn.data.ArticleProgress
import com.example.clarifica.features.learn.data.Subtopic
import com.example.clarifica.navigation.Screen

@Composable
fun LearnCollectionScreen(
    collectionType: String,
    query: String,
    viewModel: LearnViewModel,
    innerPadding: PaddingValues,
    onBackClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val resource by viewModel.uiState.collectAsState()
    LaunchedEffect(viewModel, collectionType) {
        if (collectionType.equals(CONTINUE, ignoreCase = true) || collectionType.equals(FEATURED, ignoreCase = true)) {
            viewModel.observeArticleProgress()
        }
    }

    val isContinue = collectionType.equals(CONTINUE, ignoreCase = true)
    val isFeatured = collectionType.equals(FEATURED, ignoreCase = true)
    val pageTitle = when {
        isContinue -> "Continuar a aprender"
        isFeatured -> "Conteúdos em destaque"
        query.isNotBlank() -> "Resultados da pesquisa"
        else -> "Todos os temas"
    }
    val pageSubtitle = when {
        isContinue -> "Retome os conteúdos que já começou."
        isFeatured -> "Explore os conteúdos selecionados para si."
        query.isNotBlank() -> "Temas que correspondem a ‘$query’."
        else -> "Explore todos os temas de saúde."
    }

    SubpageLayout(title = pageTitle, onBackClick = onBackClick) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text(pageSubtitle, fontSize = AppTextSize.body, color = TextSecondary, modifier = Modifier.padding(bottom = 16.dp))
        when (val state = resource) {
            Resource.Loading -> LearnLoadingSkeleton()
            is Resource.Error -> Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                Text("Não foi possível carregar os conteúdos", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(state.message, fontSize = AppTextSize.body, color = TextSecondary)
                TextButton(onClick = viewModel::loadLearnData) { Text("Tentar novamente", fontSize = AppTextSize.body) }
            }
            is Resource.Success -> {
                val topics = state.data.topics
                val featured = state.data.featuredSubtopics
                val subtopicsBySlug = remember(topics, featured) {
                    buildMap<String, Subtopic> {
                        topics.forEach { topic ->
                            topic.subtopics.forEach { item ->
                                put(item.slug, item.copy(topicSlug = item.topicSlug.ifBlank { topic.slug }))
                            }
                        }
                        featured.forEach { put(it.slug, it) }
                    }
                }

                when {
                    isContinue -> {
                        if (!viewModel.articleProgressObservationLoaded) {
                            LearnLoadingSkeleton()
                        } else {
                            val continueItems = viewModel.incompleteArticleProgress.mapNotNull { progress ->
                                subtopicsBySlug[progress.subtopicSlug]?.let { progress to it }
                            }
                            if (continueItems.isEmpty()) {
                                EmptyCollectionMessage("Ainda não começaste nenhum conteúdo.")
                            } else {
                                continueItems.forEach { (progress, item) ->
                                    val steps = remember(item) { buildArticleSteps(item) }
                                    val completed = steps.count { it.isComplete(progress) }
                                    ArticleCard(
                                        subtopic = item,
                                        progressLabel = "$completed/${steps.size} etapas concluídas",
                                        progressFraction = if (steps.isEmpty()) 0f else completed.toFloat() / steps.size,
                                        onClick = {
                                            onNavigate(Screen.ArticleDetail.createRoute(item.topicSlug, item.slug))
                                        }
                                    )
                                    Spacer(Modifier.height(12.dp))
                                }
                            }
                        }
                    }
                    isFeatured -> {
                        if (featured.isEmpty()) EmptyCollectionMessage("Ainda não existem conteúdos em destaque.")
                        else featured.sortedBy { viewModel.articleProgress[it.slug]?.isCompleted == true }.forEach { item ->
                            val progress = viewModel.articleProgress[item.slug] ?: ArticleProgress()
                            val summary = remember(item, progress) { item.progressSummary(progress) }
                            ArticleCard(
                                subtopic = item,
                                progressLabel = summary.label,
                                progressFraction = summary.fraction,
                                onClick = { onNavigate(Screen.ArticleDetail.createRoute(item.topicSlug, item.slug)) }
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                    else -> {
                        val normalizedQuery = query.trim()
                        val filteredTopics = topics.filter {
                            it.title.contains(normalizedQuery, ignoreCase = true) ||
                                it.description.contains(normalizedQuery, ignoreCase = true)
                        }
                        if (filteredTopics.isEmpty()) {
                            EmptyCollectionMessage("Não encontrámos temas com esse nome.")
                        } else {
                            filteredTopics.chunked(2).forEach { rowTopics ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                                    rowTopics.forEach { topic ->
                                        ShortcutCard(
                                            title = topic.title,
                                            subtitle = topic.description,
                                            iconContent = {
                                                Icon(Icons.Outlined.HealthAndSafety, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(28.dp))
                                            },
                                            onClick = { onNavigate(Screen.TopicDetail.createRoute(topic.slug)) },
                                            modifier = Modifier.weight(1f).heightIn(min = 178.dp)
                                        )
                                    }
                                    if (rowTopics.size == 1) Spacer(Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun EmptyCollectionMessage(message: String) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        Text(message, fontSize = AppTextSize.title, color = TextSecondary)
    }
}

private const val CONTINUE = "continue"
private const val FEATURED = "featured"
