package com.example.clarifica.features.learn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.components.TopBackgroundHeader
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.learn.data.PageSection
import com.example.clarifica.features.learn.data.ContentModule
import com.example.clarifica.features.learn.data.ArticleProgress
import com.example.clarifica.features.learn.data.Quiz
import com.example.clarifica.features.learn.data.SectionItem
import com.example.clarifica.features.learn.data.Subtopic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(
    topicSlug: String,
    subtopicSlug: String,
    viewModel: LearnViewModel,
    onBackClick: () -> Unit
) {
    val subtopic = remember(topicSlug, subtopicSlug, viewModel.topics) {
        val topic = viewModel.topics.find { it.slug == topicSlug }
        topic?.subtopics?.find { it.slug == subtopicSlug }
            ?: Subtopic(
                slug = subtopicSlug,
                topicSlug = topicSlug,
                title = "Artigo Clínico",
                summary = "Conteúdo educativo detalhado validado clinicamente.",
                readTimeMinutes = 4
            )
    }
    val steps = remember(subtopic) { buildArticleSteps(subtopic) }
    LaunchedEffect(subtopic.slug) { viewModel.loadArticleProgress(subtopic.slug, startIfMissing = true) }
    val progressLoaded = subtopic.slug in viewModel.loadedArticleProgress
    val progress = viewModel.articleProgress[subtopic.slug] ?: ArticleProgress()
    val currentStep = progress.currentSectionIndex.coerceIn(0, steps.lastIndex.coerceAtLeast(0))
    val furthestStep = progress.furthestSectionIndex.coerceIn(0, steps.lastIndex.coerceAtLeast(0))
    val completedSteps = steps.indices.filterTo(mutableSetOf()) { index -> steps[index].isComplete(progress) }
    var sectionMenuExpanded by remember(subtopic.slug) { mutableStateOf(false) }
    val isFinished = progress.isCompleted
    val activeStep = steps.getOrNull(currentStep)
    val canAdvance = activeStep?.requiresAnswer != true || activeStep.isComplete(progress)

    Box(Modifier.fillMaxSize().background(BackgroundScreen)) {
        TopBackgroundHeader(Modifier.fillMaxWidth().height(200.dp))
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            Surface(
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.background(Color.White.copy(alpha = 0.9f), CircleShape).size(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = TextPrimary)
                    }
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.size(48.dp))
                }
            }

            if (!progressLoaded) {
                Surface(
                    Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
                    color = Color.White
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GreenPrimary)
                    }
                }
            } else if (isFinished) {
                Surface(Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp), color = Color.White) {
                    Column(
                        Modifier.fillMaxSize().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(72.dp))
                        Spacer(Modifier.height(20.dp))
                        Text("Muito bem!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
                        Spacer(Modifier.height(8.dp))
                        Text("Terminou este conteúdo.", fontSize = 18.sp, color = TextPrimary)
                        Spacer(Modifier.height(20.dp))
                        OutlinedButton(
                            onClick = { viewModel.resetArticleProgress(subtopic.slug) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GreenPrimary)
                        ) {
                            Icon(Icons.Filled.Replay, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Refazer subtópico", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onBackClick,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.White)
                        ) {
                            Text("Voltar aos conteúdos", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Column(Modifier.fillMaxWidth().weight(1f)) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = subtopic.title,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            lineHeight = 32.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LinearProgressIndicator(
                                progress = { completedSteps.size.toFloat() / steps.size.coerceAtLeast(1) },
                                modifier = Modifier.weight(1f).height(8.dp),
                                color = GreenPrimary,
                                trackColor = GreenContainer
                            )
                            Spacer(Modifier.width(12.dp))
                            Text("${currentStep + 1}/${steps.size}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { sectionMenuExpanded = !sectionMenuExpanded },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GreenPrimary)
                        ) {
                            Icon(if (sectionMenuExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Ver secções", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        }
                        AnimatedVisibility(visible = sectionMenuExpanded) {
                            Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                                    steps.forEachIndexed { index, step ->
                                        val accessible = index <= furthestStep
                                        val current = index == currentStep
                                        Row(
                                            Modifier.fillMaxWidth().heightIn(min = 52.dp)
                                                .clickable(enabled = accessible) {
                                                    viewModel.updateArticleProgress(subtopic.slug) {
                                                        it.copy(currentSectionIndex = index)
                                                    }
                                                    sectionMenuExpanded = false
                                                }
                                                .padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                when {
                                                    index in completedSteps -> Icons.Filled.CheckCircle
                                                    current -> Icons.Filled.RadioButtonChecked
                                                    else -> Icons.Filled.Lock
                                                },
                                                contentDescription = null,
                                                tint = if (accessible) GreenPrimary else TextSecondary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Text(step.title, Modifier.weight(1f), fontSize = 16.sp,
                                                fontWeight = if (current) FontWeight.Bold else FontWeight.Medium,
                                                color = if (accessible) TextPrimary else TextSecondary)
                                            if (current) Text("Agora", fontSize = 14.sp, color = GreenPrimary, fontWeight = FontWeight.Bold)
                                        }
                                        if (index < steps.lastIndex) HorizontalDivider(color = BorderCard)
                                    }
                            }
                        }
                    }

                    Surface(
                        Modifier.fillMaxWidth().weight(1f),
                        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                        color = Color.White
                    ) {
                        Column(Modifier.fillMaxSize()) {
                            Column(
                                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                activeStep?.let { step ->
                                    key(currentStep) {
                                        ArticleStepContent(
                                            step = step,
                                            progress = progress,
                                            onChecklistAnswer = { itemId, checked ->
                                                viewModel.updateArticleProgress(subtopic.slug) { latest ->
                                                    latest.copy(checklistAnswers = latest.checklistAnswers + (itemId to checked))
                                                }
                                            },
                                            onQuizAnswer = { questionId, optionId ->
                                                viewModel.updateArticleProgress(subtopic.slug) { latest ->
                                                    val answers = latest.quizAnswers + (questionId to optionId)
                                                    val quiz = step.section?.quiz ?: step.quiz
                                                    val allQuestionsAnswered = quiz?.questionIds()?.all(answers::containsKey) ?: true
                                                    latest.copy(
                                                        quizAnswers = answers,
                                                        completedSectionIds = if (allQuestionsAnswered) {
                                                            latest.completedSectionIds + step.id
                                                        } else latest.completedSectionIds
                                                    )
                                                }
                                            }
                                        )
                                        if (step.requiresAnswer && !step.isComplete(progress)) {
                                            Text(
                                                text = if (step.section?.type.equals("CHECKLIST", ignoreCase = true) || step.checklist != null) {
                                                    "Assinale todos os itens para continuar."
                                                } else {
                                                    "Responda à pergunta para continuar."
                                                },
                                                fontSize = 16.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = BorderCard)
                            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (currentStep > 0) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.updateArticleProgress(subtopic.slug) { it.copy(currentSectionIndex = currentStep - 1) }
                                        },
                                        modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GreenPrimary)
                                    ) {
                                        Text("Anterior", fontSize = 17.sp)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                }
                                Button(
                                    onClick = {
                                        viewModel.updateArticleProgress(subtopic.slug) { latest ->
                                            val completed = latest.completedSectionIds + steps[currentStep].id
                                            if (currentStep == steps.lastIndex) {
                                                latest.copy(completedSectionIds = completed, isCompleted = true)
                                            } else {
                                                val nextStep = currentStep + 1
                                                latest.copy(
                                                    currentSectionIndex = nextStep,
                                                    furthestSectionIndex = maxOf(latest.furthestSectionIndex, nextStep),
                                                    completedSectionIds = completed
                                                )
                                            }
                                        }
                                    },
                                    enabled = canAdvance,
                                    modifier = Modifier.weight(1.4f).heightIn(min = 56.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GreenPrimary,
                                        contentColor = Color.White,
                                        disabledContainerColor = GreenContainer,
                                        disabledContentColor = GreenPrimary
                                    )
                                ) {
                                    Text(if (currentStep == steps.lastIndex) "Concluir" else "Próximo", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    if (currentStep < steps.lastIndex) {
                                        Spacer(Modifier.width(8.dp))
                                        Icon(Icons.Filled.ArrowForward, contentDescription = null)
                                    }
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
private fun ArticleStepContent(
    step: ArticleStep,
    progress: ArticleProgress,
    onChecklistAnswer: (String, Boolean) -> Unit,
    onQuizAnswer: (String, String) -> Unit
) {
    if (step.section != null) {
        PageSectionRenderer(
            section = step.section,
            sectionProgressId = step.id,
            checklistAnswers = progress.checklistAnswers,
            quizAnswers = progress.quizAnswers,
            onChecklistAnswer = onChecklistAnswer,
            onQuizAnswer = onQuizAnswer
        )
    }
    else {
        step.alerts?.let { ClinicalAlertsCard(it) }
        step.contentModule?.let { ContentModuleCard(it.heading, it.body) }
        step.checklist?.let { items ->
            ChecklistCard(
                items = items,
                checkedItems = progress.checklistAnswers,
                onCheckedChange = onChecklistAnswer
            )
        }
        step.quiz?.let { quiz ->
            QuizCard(quiz, progress.quizAnswers, onQuizAnswer)
        }
    }
}
