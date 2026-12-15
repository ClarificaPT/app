package com.example.clarifica.features.learn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.components.TopBackgroundHeader
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.learn.data.Subtopic
import com.example.clarifica.navigation.Screen

@Composable
fun TopicDetailScreen(
    topicSlug: String,
    viewModel: LearnViewModel,
    onBackClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val topic = remember(topicSlug, viewModel.topics) {
        viewModel.topics.find { it.slug == topicSlug }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(BackgroundScreen)
    ) {
        TopBackgroundHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
        )

        Column(
            modifier = Modifier.fillMaxSize().navigationBarsPadding()
        ) {
            // Top Bar
            Surface(
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.9f), CircleShape)
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            if (topic == null) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp, bottom = 20.dp)
                ) {
                    Text(
                        text = topic.title,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary,
                        lineHeight = 38.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = topic.description,
                        fontSize = 18.sp,
                        color = TextPrimary,
                        lineHeight = 25.sp
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
                    color = Color.White
                ) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(start = 20.dp, top = 28.dp, end = 20.dp, bottom = 32.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text(
                                text = "Conteúdos  ·  ${topic.subtopics.size}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(Modifier.height(8.dp))
                        }

                        if (topic.subtopics.isEmpty()) {
                            item {
                                Text("Ainda não existem conteúdos neste tema.", fontSize = 17.sp, color = TextSecondary, modifier = Modifier.padding(vertical = 16.dp))
                            }
                        }

                        items(topic.subtopics) { subtopic ->
                            TopicLearningRow(
                                subtopic = subtopic,
                                onClick = {
                                    onNavigate(Screen.ArticleDetail.createRoute(topic.slug, subtopic.slug))
                                }
                            )
                            HorizontalDivider(color = BorderCard, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicLearningRow(
    subtopic: Subtopic,
    onClick: () -> Unit
) {
    val hasQuiz = subtopic.quiz != null || subtopic.pageSections.any { it.type.equals("QUIZ", ignoreCase = true) }
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp).clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (hasQuiz) Icons.Filled.Quiz else Icons.AutoMirrored.Filled.MenuBook,
            contentDescription = null,
            tint = GreenPrimary,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(subtopic.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = 24.sp)
            Spacer(Modifier.height(3.dp))
            Text(
                text = "${if (hasQuiz) "Quiz" else "Leitura"} · ${subtopic.readTimeMinutes} min",
                fontSize = 15.sp,
                color = TextSecondary
            )
        }
        Spacer(Modifier.width(12.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = "Abrir ${subtopic.title}", tint = GreenAccent, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun ArticleCard(
    subtopic: Subtopic,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Top row with featured badge and read time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (subtopic.isFeatured) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GreenContainer
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = GreenPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Destaque",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GreenPrimary
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = GreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${subtopic.readTimeMinutes} min",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = GreenPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = subtopic.title,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtopic.summary,
                    fontSize = 16.sp,
                    lineHeight = 23.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
