package com.example.clarifica.features.learn.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.learn.data.Quiz

@Composable
fun QuizCard(
    quiz: Quiz,
    savedAnswers: Map<String, String> = emptyMap(),
    onAnswer: (String, String) -> Unit = { _, _ -> }
) {
    val questions = quiz.questions
        .filter { question -> question.options.any { it.text.isNotBlank() } }
        .mapIndexed { index, question ->
            val questionId = question.id.takeIf(String::isNotBlank)
                ?: quiz.id.takeIf(String::isNotBlank)?.let { "$it:question-${index + 1}" }
                ?: "question-${index + 1}"
            QuizQuestionDisplay(
                id = questionId,
                prompt = question.question,
                options = question.options.mapNotNull { option ->
                    option.text.takeIf(String::isNotBlank)?.let {
                        QuizAnswerOption(option.id, it, option.isCorrect, option.feedback)
                    }
                }
            )
        }.ifEmpty {
            if (quiz.question.isNotBlank() || quiz.options.any(String::isNotBlank)) {
                val questionId = quiz.id.takeIf(String::isNotBlank)?.let { "$it:question-1" } ?: "question-1"
                listOf(
                    QuizQuestionDisplay(
                        questionId,
                        quiz.question,
                        quiz.options.mapIndexedNotNull { index, option ->
                            option.takeIf(String::isNotBlank)?.let {
                                QuizAnswerOption("$questionId:option-${index + 1}", it, index == quiz.correctIndex, quiz.explanation)
                            }
                        }
                    )
                )
            } else emptyList()
        }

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
                    fontSize = AppTextSize.title,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (questions.isEmpty()) {
                Text("As opções deste quiz ainda não estão disponíveis.", fontSize = AppTextSize.title, color = TextPrimary, lineHeight = AppLineHeight.body)
            }
            questions.forEachIndexed { questionIndex, question ->
                if (questionIndex > 0) Spacer(Modifier.height(20.dp))
                val selectedAnswerId = savedAnswers[question.id]
                val selectedIndex = question.options.indices.firstOrNull { index ->
                    val option = question.options[index]
                    (option.id.takeIf(String::isNotBlank) ?: "${question.id}:option-${index + 1}") == selectedAnswerId
                }
                val answered = selectedAnswerId != null
                Text(
                    "Pergunta ${questionIndex + 1} de ${questions.size}",
                    fontSize = AppTextSize.body,
                    fontWeight = FontWeight.SemiBold,
                    color = GreenPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = question.prompt.ifBlank { "Pergunta ${questionIndex + 1}" },
                    fontSize = AppTextSize.title,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                question.options.forEachIndexed { index, option ->
                    val optionId = option.id.takeIf(String::isNotBlank) ?: "${question.id}:option-${index + 1}"
                    val selected = selectedIndex == index
                    val selectionColor = when {
                        answered && selected && !option.isCorrect -> StatusError
                        selected || answered && option.isCorrect -> GreenPrimary
                        else -> TextSecondary
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            .selectable(
                                selected = selected,
                                enabled = !answered,
                                role = Role.RadioButton,
                                onClick = { onAnswer(question.id, optionId) }
                            ),
                        shape = RoundedCornerShape(CornerRadius.input),
                        color = if (selected) selectionColor.copy(alpha = 0.10f) else SurfaceColor,
                        border = BorderStroke(1.dp, if (selected) selectionColor else BorderCard)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${('A' + index)}.", fontWeight = FontWeight.Bold, color = selectionColor, fontSize = AppTextSize.title)
                            Spacer(Modifier.width(10.dp))
                            Text(option.text, fontSize = AppTextSize.title, lineHeight = AppLineHeight.body, color = TextPrimary, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            RadioButton(
                                selected = selected,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = selectionColor)
                            )
                        }
                    }
                }
                if (answered) {
                    Spacer(Modifier.height(10.dp))
                    val selectedOption = question.options.getOrNull(selectedIndex ?: -1)
                    Text(
                        text = if (selectedOption?.isCorrect == true) "✓ Resposta correta" else "✕ Resposta incorreta",
                        fontSize = AppTextSize.title,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedOption?.isCorrect == true) GreenPrimary else StatusError
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = (selectedOption?.feedback?.takeIf(String::isNotBlank) ?: quiz.explanation)
                            .ifBlank { "Consulte as recomendações de saúde para mais detalhes." },
                        fontSize = AppTextSize.title,
                        color = TextPrimary,
                        lineHeight = AppLineHeight.body
                    )
                }
                }
    }
}

private data class QuizQuestionDisplay(
    val id: String,
    val prompt: String,
    val options: List<QuizAnswerOption>
)

private data class QuizAnswerOption(
    val id: String,
    val text: String,
    val isCorrect: Boolean,
    val feedback: String
)
