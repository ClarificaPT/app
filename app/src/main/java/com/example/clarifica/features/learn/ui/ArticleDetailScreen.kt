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
    var currentStep by remember(subtopic.slug) { mutableIntStateOf(0) }
    var furthestStep by remember(subtopic.slug) { mutableIntStateOf(0) }
    var completedSteps by remember(subtopic.slug) { mutableStateOf(setOf<Int>()) }
    var sectionMenuExpanded by remember(subtopic.slug) { mutableStateOf(false) }
    var isFinished by remember(subtopic.slug) { mutableStateOf(false) }
    val activeStep = steps.getOrNull(currentStep)
    val canAdvance = activeStep?.requiresAnswer != true || currentStep in completedSteps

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
                    if (activeStep?.title != subtopic.title) {
                        Text(
                            text = subtopic.title,
                            modifier = Modifier.weight(1f),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.size(48.dp))
                }
            }

            if (isFinished) {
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
                        Spacer(Modifier.height(28.dp))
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
                                                    currentStep = index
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
                                        ArticleStepContent(step) { completedSteps = completedSteps + currentStep }
                                    }
                                }
                            }
                            HorizontalDivider(color = BorderCard)
                            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (currentStep > 0) {
                                    OutlinedButton(
                                        onClick = { currentStep-- },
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
                                        if (currentStep == steps.lastIndex) isFinished = true
                                        else {
                                            completedSteps = completedSteps + currentStep
                                            currentStep++
                                            furthestStep = maxOf(furthestStep, currentStep)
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

private data class ArticleStep(
    val title: String,
    val section: PageSection? = null,
    val contentModule: ContentModule? = null,
    val alerts: List<String>? = null,
    val checklist: List<String>? = null,
    val quiz: Quiz? = null,
    val requiresAnswer: Boolean = false
)

private fun buildArticleSteps(subtopic: Subtopic): List<ArticleStep> {
    if (subtopic.pageSections.isNotEmpty()) {
        return subtopic.pageSections.mapIndexed { index, section ->
            ArticleStep(
                title = section.title.ifBlank { sectionTypeTitle(section.type, index) },
                section = section,
                requiresAnswer = section.type.trim().equals("QUIZ", true) && section.quiz.hasAnswerOptions()
            )
        }
    }
    return buildList {
        subtopic.clinicalAlerts.filter(String::isNotBlank).takeIf { it.isNotEmpty() }?.let { add(ArticleStep("Alertas importantes", alerts = it)) }
        subtopic.contentModules.forEach { module ->
            add(ArticleStep(module.heading.ifBlank { "Informação" }, contentModule = module))
        }
        subtopic.checklist.filter(String::isNotBlank).takeIf { it.isNotEmpty() }?.let { add(ArticleStep("Lista de verificação", checklist = it)) }
        subtopic.quiz?.let { add(ArticleStep("Quiz de conhecimento", quiz = it, requiresAnswer = it.hasAnswerOptions())) }
        if (isEmpty()) add(ArticleStep(subtopic.title, contentModule = ContentModule(subtopic.title, subtopic.summary)))
    }
}

private fun sectionTypeTitle(type: String, index: Int): String = when (type.trim().uppercase()) {
    "RICH_TEXT" -> "Informação ${index + 1}"
    "ALERT_BOX", "EMERGENCY_CTA" -> "Alerta importante"
    "CHECKLIST" -> "Lista de verificação"
    "STEP_BY_STEP" -> "Passo a passo"
    "MYTH_VS_FACT" -> "Mito ou facto"
    "FAQ" -> "Perguntas frequentes"
    "QUIZ" -> "Quiz de conhecimento"
    "VIDEO" -> "Vídeo"
    "IMAGE" -> "Imagem"
    "FILE_DOWNLOAD" -> "Documento"
    else -> "Secção ${index + 1}"
}

private fun Quiz?.hasAnswerOptions(): Boolean = this?.let { quiz ->
    quiz.options.any(String::isNotBlank) || quiz.questions.any { question -> question.options.any { it.text.isNotBlank() } }
} == true

private fun firstAvailableText(vararg values: String?): String =
    values.firstOrNull { !it.isNullOrBlank() }?.trim().orEmpty()

private fun SectionItem.visibleText(): String = firstAvailableText(text, description, title)

private fun PageSection.fallbackBody(): String = firstAvailableText(
    textModule?.markdown,
    alertModule?.message,
    mediaModule?.caption,
    items.mapNotNull { it.visibleText().takeIf(String::isNotBlank) }.joinToString("\n")
).ifBlank { "Este conteúdo não tem texto adicional." }

@Composable
private fun ArticleStepContent(step: ArticleStep, onQuizAnswered: () -> Unit) {
    if (step.section != null) PageSectionRenderer(step.section, onQuizAnswered)
    else {
        step.alerts?.let { ClinicalAlertsCard(it) }
        step.contentModule?.let { ContentModuleCard(it.heading, it.body) }
        step.checklist?.let { ChecklistCard(items = it) }
        step.quiz?.let { QuizCard(it, onQuizAnswered) }
    }
}

@Composable
fun PageSectionRenderer(section: PageSection, onQuizAnswered: () -> Unit = {}) {
    val sectionType = section.type.trim().uppercase()
    when (sectionType) {
        "RICH_TEXT" -> {
            ContentModuleCard(
                heading = section.title,
                body = section.fallbackBody()
            )
        }
        "ALERT_BOX" -> {
            val alert = section.alertModule
            val message = firstAvailableText(
                alert?.message,
                section.textModule?.markdown,
                section.items.joinToString("\n") { it.visibleText() },
                "Consulte as recomendações indicadas pela equipa de saúde."
            )
            val title = alert?.title.takeIf { !it.isNullOrBlank() } ?: "Alerta Clínico"
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                }
                Spacer(Modifier.height(8.dp))
                Text(message, fontSize = 17.sp, color = TextPrimary, lineHeight = 24.sp)
            }
        }
        "EMERGENCY_CTA" -> {
            val emergencyMessage = firstAvailableText(
                section.textModule?.markdown,
                section.alertModule?.message,
                section.items.joinToString("\n") { it.visibleText() },
                "Em caso de emergência, ligue imediatamente para o 112 ou SNS 24 (808 24 24 24)."
            )
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PhoneInTalk, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(section.title.ifBlank { "Emergência Médica" }, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                }
                Spacer(Modifier.height(8.dp))
                Text(emergencyMessage, fontSize = 17.sp, color = TextPrimary, lineHeight = 24.sp)
            }
        }
        "CHECKLIST" -> {
            val checklistItems = section.items.filter { it.visibleText().isNotBlank() }
            if (checklistItems.isNotEmpty()) {
                ChecklistSectionCard(title = section.title.ifBlank { "Lista de Verificação" }, items = checklistItems)
            } else {
                ContentModuleCard(section.title.ifBlank { "Lista de Verificação" }, section.fallbackBody())
            }
        }
        "STEP_BY_STEP" -> {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = section.title.ifBlank { "Passo a Passo" },
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                val visibleItems = section.items.filter { it.visibleText().isNotBlank() }
                if (visibleItems.isEmpty()) {
                    Text(section.fallbackBody(), fontSize = 17.sp, color = TextPrimary, lineHeight = 24.sp)
                }
                visibleItems.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("${index + 1}.", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GreenPrimary, modifier = Modifier.width(32.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            val primaryText = firstAvailableText(item.title, item.text, item.description)
                            val supportingText = item.description.takeIf { it.isNotBlank() && it != primaryText }
                            Text(primaryText, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = 24.sp)
                            supportingText?.let {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(it, fontSize = 16.sp, color = TextSecondary, lineHeight = 23.sp)
                            }
                        }
                    }
                }
            }
        }
        "MYTH_VS_FACT" -> {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(section.title.ifBlank { "Mito vs Facto" }, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
                }
                Spacer(modifier = Modifier.height(10.dp))
                val visibleItems = section.items.filter { it.title.isNotBlank() || it.text.isNotBlank() || it.description.isNotBlank() }
                if (visibleItems.isEmpty()) {
                    Text(section.fallbackBody(), fontSize = 17.sp, color = TextPrimary, lineHeight = 24.sp)
                }
                visibleItems.forEach { item ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        val statement = firstAvailableText(item.title, item.text)
                        val explanation = firstAvailableText(item.description, item.text.takeIf { it != statement })
                        if (statement.isNotBlank()) {
                            Text("Afirmação: $statement", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = 24.sp)
                        }
                        if (explanation.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(explanation, fontSize = 17.sp, color = TextPrimary, lineHeight = 24.sp)
                        }
                    }
                }
            }
        }
        "FAQ" -> {
            Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = section.title.ifBlank { "Perguntas Frequentes (FAQ)" },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val visibleItems = section.items.filter { it.title.isNotBlank() || it.text.isNotBlank() || it.description.isNotBlank() }
                    if (visibleItems.isEmpty()) {
                        Text(section.fallbackBody(), fontSize = 17.sp, color = TextPrimary, lineHeight = 24.sp)
                    }
                    visibleItems.forEach { item ->
                        var expanded by remember { mutableStateOf(false) }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded = !expanded }
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = firstAvailableText(item.title, item.text, "Pergunta sem título"),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                            if (expanded) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = firstAvailableText(item.description, item.text.takeIf { it != item.title }, "Resposta não disponível."),
                                    fontSize = 17.sp,
                                    color = TextPrimary,
                                    lineHeight = 24.sp
                                )
                            }
                        }
                        HorizontalDivider(color = BorderCard, thickness = 1.dp)
                    }
            }
        }
        "QUIZ" -> {
            if (section.quiz != null && section.quiz.hasAnswerOptions()) {
                val quiz = section.quiz
                QuizCard(quiz = quiz, onAnswered = onQuizAnswered)
            } else {
                val quizText = firstAvailableText(
                    section.quiz?.description,
                    section.quiz?.questions?.joinToString("\n") { it.question },
                    section.quiz?.question,
                    section.fallbackBody()
                )
                ContentModuleCard(section.title.ifBlank { "Quiz de conhecimento" }, quizText)
            }
        }
        "VIDEO" -> MediaSectionCard(section, Icons.Filled.PlayCircle, "Vídeo", "Vídeo disponível para consulta.")
        "IMAGE" -> MediaSectionCard(section, Icons.Filled.Image, "Imagem", "Imagem disponível para consulta.")
        "FILE_DOWNLOAD" -> MediaSectionCard(section, Icons.Filled.Download, "Documento", "Documento disponível para consulta.")
        else -> {
            ContentModuleCard(heading = section.title, body = section.fallbackBody())
        }
    }
}

@Composable
private fun MediaSectionCard(
    section: PageSection,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    defaultTitle: String,
    defaultMessage: String
) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Text(section.title.ifBlank { defaultTitle }, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = firstAvailableText(
                section.mediaModule?.caption,
                section.textModule?.markdown,
                section.fallbackBody().takeUnless { it == "Este conteúdo não tem texto adicional." },
                section.mediaModule?.url,
                defaultMessage
            ),
            fontSize = 17.sp,
            color = TextPrimary,
            lineHeight = 24.sp
        )
    }
}

@Composable
fun ContentModuleCard(heading: String, body: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (heading.isNotBlank()) {
            Text(
                text = heading,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = GreenPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        Text(
            text = body,
            fontSize = 17.sp,
            color = TextPrimary,
            lineHeight = 25.sp
        )
    }
}

@Composable
fun ClinicalAlertsCard(alerts: List<String>) {
    Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = Color(0xFFD32F2F),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Alerta Clínico Importante",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            alerts.forEach { alert ->
                Text(
                    text = "• $alert",
                    fontSize = 13.sp,
                    color = TextPrimary,
                    lineHeight = 18.sp
                )
            }
    }
}

@Composable
fun ChecklistCard(title: String = "Lista de Verificação Prática", items: List<String>) {
    Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Checklist,
                    contentDescription = null,
                    tint = GreenPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            items.forEach { item ->
                var checked by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { checked = !checked }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { checked = it },
                        colors = CheckboxDefaults.colors(checkedColor = GreenPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item,
                        fontSize = 17.sp,
                        color = if (checked) TextSecondary else TextPrimary
                    )
                }
            }
    }
}

@Composable
private fun ChecklistSectionCard(title: String, items: List<SectionItem>) {
    Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Checklist, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
            Spacer(Modifier.height(12.dp))
            items.forEach { item ->
                var checked by remember(item.id) { mutableStateOf(false) }
                val primaryText = firstAvailableText(item.title, item.text, item.description)
                val supportingText = item.description.takeIf { it.isNotBlank() && it != primaryText }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { checked = !checked }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { checked = it },
                        colors = CheckboxDefaults.colors(checkedColor = GreenPrimary),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f).padding(top = 10.dp)) {
                        Text(primaryText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, lineHeight = 24.sp)
                        supportingText?.let {
                            Spacer(Modifier.height(3.dp))
                            Text(it, fontSize = 16.sp, color = TextSecondary, lineHeight = 22.sp)
                        }
                    }
                }
            }
    }
}

@Composable
fun QuizCard(quiz: Quiz, onAnswered: () -> Unit = {}) {
    val questionItem = quiz.questions.firstOrNull { question -> question.options.any { it.text.isNotBlank() } }
        ?: quiz.questions.firstOrNull()
    val questionText = firstAvailableText(questionItem?.question, quiz.question, quiz.description, "Responde à pergunta.")
    val optionsList = questionItem?.options
        ?.mapNotNull { it.text.takeIf(String::isNotBlank) }
        ?.takeIf { it.isNotEmpty() }
        ?: quiz.options.filter(String::isNotBlank)
    val correctIndexVal = questionItem?.options?.indexOfFirst { it.isCorrect }?.takeIf { it >= 0 } ?: quiz.correctIndex
    val explanationText = questionItem?.options?.firstOrNull { it.isCorrect }?.feedback ?: quiz.explanation

    var selectedQuizOption by remember { mutableStateOf<Int?>(null) }
    var quizAnswered by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Quiz,
                    contentDescription = null,
                    tint = GreenPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Quiz de Conhecimento",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = questionText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            optionsList.forEachIndexed { index, option ->
                val isSelected = selectedQuizOption == index
                val isCorrect = index == correctIndexVal
                val selectionColor = when {
                    quizAnswered && isSelected && !isCorrect -> Color(0xFFB3261E)
                    isSelected || quizAnswered && isCorrect -> GreenPrimary
                    else -> TextSecondary
                }

                Column(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .clickable(enabled = !quizAnswered) {
                                selectedQuizOption = index
                                quizAnswered = true
                                onAnswered()
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${('A' + index)}.",
                            fontWeight = FontWeight.Bold,
                            color = selectionColor,
                            fontSize = 17.sp
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = option,
                            fontSize = 17.sp,
                            lineHeight = 23.sp,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                if (!quizAnswered) {
                                    selectedQuizOption = index
                                    quizAnswered = true
                                    onAnswered()
                                }
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = selectionColor)
                        )
                    }
                    HorizontalDivider(color = BorderCard)
                }
            }

            if (optionsList.isEmpty()) {
                Text("As opções deste quiz ainda não estão disponíveis.", fontSize = 17.sp, color = TextPrimary, lineHeight = 24.sp)
            }

            if (quizAnswered) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (selectedQuizOption == correctIndexVal) "✓ Resposta correta" else "✕ Resposta incorreta",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedQuizOption == correctIndexVal) GreenPrimary else Color(0xFFB3261E)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = explanationText.ifBlank { "Consulte as recomendações de saúde para mais detalhes." },
                    fontSize = 17.sp,
                    color = TextPrimary,
                    lineHeight = 24.sp
                )
                }
            }
}
