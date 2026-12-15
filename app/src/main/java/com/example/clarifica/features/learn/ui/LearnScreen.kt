package com.example.clarifica.features.learn.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.clarifica.navigation.Screen
import com.example.clarifica.ui.AppLayout

@Composable
fun LearnScreen(
    innerPadding: PaddingValues = PaddingValues(),
    viewModel: LearnViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val uiStateResource by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    MainPageLayout(
        title = "Aprender",
        subtitle = "Explore conteúdos para cuidar\nmelhor da sua saúde.",
        innerPadding = innerPadding,
        onNotificationClick = { }
    ) {
        when (val resource = uiStateResource) {
            is Resource.Loading -> Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GreenPrimary)
            }
            is Resource.Error -> Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Não foi possível carregar os conteúdos", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                    Text(resource.message, fontSize = 16.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                    TextButton(onClick = viewModel::loadLearnData) { Text("Tentar novamente", fontSize = 16.sp) }
                }
            }
            is Resource.Success -> {
                val topics = resource.data.topics
                val query = searchQuery.trim()
                val filteredTopics = topics.filter {
                    it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
                }
                val featured = resource.data.featuredSubtopics

                Surface(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderCard)
                ) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Box(Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) Text("Pesquisar temas", fontSize = 17.sp, color = TextSecondary)
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, color = TextPrimary)
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Outlined.Close, contentDescription = "Limpar pesquisa", tint = TextPrimary)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                Text(
                    text = if (query.isBlank()) "Explorar por tema" else "Temas encontrados (${filteredTopics.size})",
                    fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary
                )
                Spacer(Modifier.height(14.dp))

                if (filteredTopics.isEmpty()) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Não encontrámos esse tema", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Spacer(Modifier.height(6.dp))
                            Text("Experimente outra palavra.", fontSize = 16.sp, color = TextSecondary)
                        }
                    }
                } else {
                    filteredTopics.chunked(2).forEach { rowTopics ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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

                if (query.isBlank() && featured.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text("Conteúdos em destaque", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(14.dp))
                    featured.forEach { item ->
                        ArticleCard(subtopic = item, onClick = {
                            onNavigate(Screen.ArticleDetail.createRoute(item.topicSlug, item.slug))
                        })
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
