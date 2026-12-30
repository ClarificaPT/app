package com.example.clarifica.features.learn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.example.clarifica.core.result.Resource
import com.example.clarifica.core.ui.components.*
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.learn.data.ArticleProgress
import com.example.clarifica.navigation.Screen
import com.example.clarifica.ui.AppLayout

@Composable
fun LearnScreen(
    innerPadding: PaddingValues = PaddingValues(),
    viewModel: LearnViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val uiStateResource by viewModel.uiState.collectAsState()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(viewModel) { viewModel.observeArticleProgress() }

    MainPageLayout(
        title = "Aprender",
        subtitle = "Explore conteúdos para cuidar\nmelhor da sua saúde.",
        innerPadding = innerPadding,
    ) {
        when (val resource = uiStateResource) {
            is Resource.Loading -> LearnLoadingSkeleton()
            is Resource.Error -> Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    Text("Não foi possível carregar os conteúdos", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                    Text(resource.message, fontSize = AppTextSize.body, color = MaterialTheme.colorScheme.onErrorContainer)
                    TextButton(onClick = viewModel::loadLearnData) { Text("Tentar novamente", fontSize = AppTextSize.body) }
                }
            }
            is Resource.Success -> {
                val topics = resource.data.topics
                val query = searchQuery.trim()
                val filteredTopics = topics.filter {
                    it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
                }
                val matchingSubtopics = if (query.isBlank()) emptyList() else {
                    topics.flatMap { topic ->
                        topic.subtopics
                            .filter { it.title.contains(query, ignoreCase = true) || it.summary.contains(query, ignoreCase = true) }
                            .map { topic to it }
                    }
                }
                val featured = resource.data.featuredSubtopics
                val orderedFeatured = remember(featured, viewModel.articleProgress) {
                    featured.sortedBy { viewModel.articleProgress[it.slug]?.isCompleted == true }
                }
                val subtopicsBySlug = remember(topics, featured) {
                    (topics.flatMap { it.subtopics } + featured).associateBy { it.slug }
                }
                val continueItems = viewModel.incompleteArticleProgress.mapNotNull { progress ->
                    subtopicsBySlug[progress.subtopicSlug]?.let { progress to it }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    shape = RoundedCornerShape(CornerRadius.largeCard),
                    color = SurfaceColor,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderCard)
                ) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Box(Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) Text("Pesquisar temas e subtópicos", fontSize = AppTextSize.title, color = TextSecondary)
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = AppTextSize.title, color = TextPrimary)
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Outlined.Close, contentDescription = "Limpar pesquisa", tint = TextPrimary)
                            }
                        }
                    }
                }

                if (query.isBlank() && continueItems.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Continuar",
                            modifier = Modifier.weight(1f),
                            fontSize = AppTextSize.section,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        TextButton(onClick = {
                            onNavigate(Screen.LearnCollection.createRoute("continue"))
                        }, colors = ButtonDefaults.textButtonColors(contentColor = GreenPrimary)) {
                            Text("Ver todos", fontSize = AppTextSize.body)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val (progress, item) = continueItems.first()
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

                if (query.isBlank() || filteredTopics.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (query.isBlank()) "Explorar por tema" else "Temas encontrados (${filteredTopics.size})",
                            modifier = Modifier.weight(1f),
                            fontSize = AppTextSize.section,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        if (filteredTopics.isNotEmpty()) {
                            TextButton(onClick = {
                                onNavigate(Screen.LearnCollection.createRoute("topics", query))
                            }, colors = ButtonDefaults.textButtonColors(contentColor = GreenPrimary)) {
                                Text("Ver todos", fontSize = AppTextSize.body)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))

                    if (filteredTopics.isEmpty()) {
                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceColor), shape = RoundedCornerShape(CornerRadius.largeCard)) {
                            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Ainda não existem temas neste espaço.", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                        }
                    } else {
                        filteredTopics.take(4).chunked(2).forEach { rowTopics ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                                rowTopics.forEach { topic ->
                                    ShortcutCard(
                                        title = topic.title,
                                        subtitle = topic.description,
                                        iconContent = { Icon(Icons.Outlined.HealthAndSafety, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(28.dp)) },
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

                if (query.isNotBlank()) {
                    if (matchingSubtopics.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Subtópicos encontrados (${matchingSubtopics.size})",
                            fontSize = AppTextSize.section,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        matchingSubtopics.forEach { (topic, subtopic) ->
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clickable { onNavigate(Screen.ArticleDetail.createRoute(topic.slug, subtopic.slug)) }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(topic.title, fontSize = AppTextSize.body, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
                                    Spacer(Modifier.height(3.dp))
                                    Text(subtopic.title, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = AppLineHeight.body)
                                    if (subtopic.summary.isNotBlank()) {
                                        Spacer(Modifier.height(3.dp))
                                        Text(subtopic.summary, fontSize = AppTextSize.body, color = TextSecondary, lineHeight = AppLineHeight.caption, maxLines = 2)
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = "Abrir ${subtopic.title}", tint = GreenPrimary, modifier = Modifier.size(18.dp))
                            }
                            HorizontalDivider(color = BorderCard)
                        }
                    }

                    if (filteredTopics.isEmpty() && matchingSubtopics.isEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceColor), shape = RoundedCornerShape(CornerRadius.largeCard)) {
                            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Não encontrámos esse conteúdo", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Spacer(Modifier.height(6.dp))
                                Text("Experimente outro tema ou subtópico.", fontSize = AppTextSize.body, color = TextSecondary)
                            }
                        }
                    }
                }

                if (query.isBlank() && orderedFeatured.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Conteúdos em destaque", modifier = Modifier.weight(1f), fontSize = AppTextSize.section, fontWeight = FontWeight.Bold, color = TextPrimary)
                        TextButton(onClick = {
                            onNavigate(Screen.LearnCollection.createRoute("featured"))
                        }, colors = ButtonDefaults.textButtonColors(contentColor = GreenPrimary)) {
                            Text("Ver todos", fontSize = AppTextSize.body)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    orderedFeatured.take(2).forEach { item ->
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
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LearnScreenPreview() {
    ClarificaTheme {
        val navController = rememberNavController()
        AppLayout(navController = navController) { innerPadding -> LearnScreen(innerPadding = innerPadding) }
    }
}
