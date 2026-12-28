package com.example.clarifica.features.learn.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.learn.data.PageSection
import com.example.clarifica.features.learn.data.Quiz

@Composable
fun PageSectionRenderer(
    section: PageSection,
    sectionProgressId: String = section.id,
    checklistAnswers: Map<String, Boolean> = emptyMap(),
    quizAnswers: Map<String, String> = emptyMap(),
    onChecklistAnswer: (String, Boolean) -> Unit = { _, _ -> },
    onQuizAnswer: (String, String) -> Unit = { _, _ -> }
) {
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
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = StatusError, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(title, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = StatusError)
                }
                Spacer(Modifier.height(8.dp))
                Text(message, fontSize = AppTextSize.title, color = TextPrimary, lineHeight = AppLineHeight.body)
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
                    Icon(Icons.Filled.PhoneInTalk, contentDescription = null, tint = StatusError, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(section.title.ifBlank { "Emergência Médica" }, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = StatusError)
                }
                Spacer(Modifier.height(8.dp))
                Text(emergencyMessage, fontSize = AppTextSize.title, color = TextPrimary, lineHeight = AppLineHeight.body)
            }
        }
        "CHECKLIST" -> {
            val checklistItems = section.items.filter { it.visibleText().isNotBlank() }
            if (checklistItems.isNotEmpty()) {
                ChecklistSectionCard(title = section.title.ifBlank { "Lista de Verificação" }, sectionId = sectionProgressId, items = checklistItems, checkedItems = checklistAnswers, onCheckedChange = onChecklistAnswer)
            } else {
                ContentModuleCard(section.title.ifBlank { "Lista de Verificação" }, section.fallbackBody())
            }
        }
        "STEP_BY_STEP" -> {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = section.title.ifBlank { "Passo a Passo" },
                    fontSize = AppTextSize.section,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                val visibleItems = section.items.filter { it.visibleText().isNotBlank() }
                if (visibleItems.isEmpty()) {
                    Text(section.fallbackBody(), fontSize = AppTextSize.title, color = TextPrimary, lineHeight = AppLineHeight.body)
                }
                visibleItems.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("${index + 1}.", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = GreenPrimary, modifier = Modifier.width(32.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            val primaryText = firstAvailableText(item.title, item.text, item.description)
                            val supportingText = item.description.takeIf { it.isNotBlank() && it != primaryText }
                            Text(primaryText, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = AppLineHeight.body)
                            supportingText?.let {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(it, fontSize = AppTextSize.body, color = TextSecondary, lineHeight = AppLineHeight.body)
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
                    Text(section.title.ifBlank { "Mito vs Facto" }, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = GreenPrimary)
                }
                Spacer(modifier = Modifier.height(10.dp))
                val visibleItems = section.items.filter { it.title.isNotBlank() || it.text.isNotBlank() || it.description.isNotBlank() }
                if (visibleItems.isEmpty()) {
                    Text(section.fallbackBody(), fontSize = AppTextSize.title, color = TextPrimary, lineHeight = AppLineHeight.body)
                }
                visibleItems.forEach { item ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        val statement = firstAvailableText(item.title, item.text)
                        val explanation = firstAvailableText(item.description, item.text.takeIf { it != statement })
                        if (statement.isNotBlank()) {
                            Text("Afirmação: $statement", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = AppLineHeight.body)
                        }
                        if (explanation.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(explanation, fontSize = AppTextSize.title, color = TextPrimary, lineHeight = AppLineHeight.body)
                        }
                    }
                }
            }
        }
        "FAQ" -> {
            Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = section.title.ifBlank { "Perguntas Frequentes (FAQ)" },
                        fontSize = AppTextSize.title,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val visibleItems = section.items.filter { it.title.isNotBlank() || it.text.isNotBlank() || it.description.isNotBlank() }
                    if (visibleItems.isEmpty()) {
                        Text(section.fallbackBody(), fontSize = AppTextSize.title, color = TextPrimary, lineHeight = AppLineHeight.body)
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
                                    fontSize = AppTextSize.title,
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
                                    fontSize = AppTextSize.title,
                                    color = TextPrimary,
                                    lineHeight = AppLineHeight.body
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
                QuizCard(quiz = quiz, savedAnswers = quizAnswers, onAnswer = { questionId, answerId ->
                    onQuizAnswer(questionId, answerId)
                })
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
            Text(section.title.ifBlank { defaultTitle }, fontSize = AppTextSize.section, fontWeight = FontWeight.Bold, color = GreenPrimary)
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
            fontSize = AppTextSize.title,
            color = TextPrimary,
            lineHeight = AppLineHeight.body
        )
    }
}
