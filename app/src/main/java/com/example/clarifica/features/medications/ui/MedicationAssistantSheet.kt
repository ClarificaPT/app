package com.example.clarifica.features.medications.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.layout.widthIn
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.features.medications.data.Medication

private enum class MedicationQuestion(
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    PURPOSE("Para que serve?", "Finalidade e utilização habitual", Icons.Filled.HelpOutline),
    FOOD("Alimentos e bebidas", "O que ter em conta ao tomar", Icons.Filled.Restaurant),
    TIMING("Horário da toma", "Quando costuma ser tomado", Icons.Filled.AccessTime)
}

private data class MedicationChatMessage(val text: String, val fromUser: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationAssistantSheet(
    medication: Medication,
    answer: String?,
    isLoading: Boolean,
    error: String?,
    onAsk: (Medication, String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val messages = remember(medication.slug) { mutableStateListOf<MedicationChatMessage>() }
    val scrollState = rememberScrollState()
    var pendingReply by remember(medication.slug) { mutableStateOf(false) }

    LaunchedEffect(answer, error, isLoading, pendingReply, messages.size) {
        if (pendingReply && !isLoading) {
            val reply = answer ?: error
            if (!reply.isNullOrBlank() && messages.lastOrNull()?.fromUser == true) {
                messages.add(MedicationChatMessage(reply, fromUser = false))
                pendingReply = false
            }
        }
        withFrameNanos { }
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(shape = RoundedCornerShape(18.dp), color = GreenContainer, modifier = Modifier.size(52.dp)) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                        androidx.compose.material3.Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(27.dp))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Ajuda sobre o medicamento", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(medication.displayName.ifBlank { medication.name }, fontSize = 15.sp, color = TextSecondary)
                }
            }
            HorizontalDivider()

            messages.forEach { message ->
                MedicationChatBubble(message)
            }
            if (isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = GreenPrimary, strokeWidth = 2.dp)
                    Text("A preparar a resposta…", fontSize = 15.sp, color = TextSecondary)
                }
            }

            Text(
                if (messages.isEmpty()) "O que gostarias de saber?" else "Queres saber mais?",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            MedicationQuestion.values().forEach { question ->
                OutlinedButton(
                    onClick = {
                        messages.add(MedicationChatMessage(question.title, fromUser = true))
                        pendingReply = true
                        onAsk(medication, question.name)
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth().height(76.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, GreenPrimary.copy(alpha = 0.22f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = GreenContainer.copy(alpha = 0.32f),
                        contentColor = TextPrimary
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 15.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(13.dp), color = GreenContainer, modifier = Modifier.size(42.dp)) {
                            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                androidx.compose.material3.Icon(question.icon, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(23.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(question.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(question.subtitle, fontSize = 14.sp, color = TextSecondary)
                        }
                        androidx.compose.material3.Icon(
                            Icons.Filled.ArrowForwardIos,
                            contentDescription = null,
                            tint = GreenPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun MedicationChatBubble(message: MedicationChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 340.dp),
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (message.fromUser) 20.dp else 5.dp,
                bottomEnd = if (message.fromUser) 5.dp else 20.dp
            ),
            color = if (message.fromUser) GreenPrimary else GreenContainer
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    if (message.fromUser) "Tu" else "Assistente Clarifica",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (message.fromUser) Color.White.copy(alpha = 0.78f) else GreenPrimary
                )
                Text(
                    text = if (message.fromUser) AnnotatedString(message.text) else markdownToAnnotatedString(message.text),
                    fontSize = 16.sp,
                    lineHeight = 23.sp,
                    color = if (message.fromUser) Color.White else TextPrimary
                )
            }
        }
    }
}

private fun markdownToAnnotatedString(markdown: String): AnnotatedString = buildAnnotatedString {
    val lines = markdown.trim().lines()
    lines.forEachIndexed { index, rawLine ->
        if (index > 0) append("\n")
        val line = rawLine.trimEnd()
        val heading = Regex("^#{1,3}\\s+").find(line)
        when {
            line.isBlank() -> Unit
            line.trim() in setOf("---", "***", "___") -> append("────────")
            heading != null -> {
                val level = heading.value.count { it == '#' }
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = when (level) { 1 -> 21.sp; 2 -> 19.sp; else -> 17.sp }))
                appendInlineMarkdown(line.removeRange(heading.range))
                pop()
            }
            line.trimStart().startsWith("> ") -> {
                append("“ ")
                appendInlineMarkdown(line.trimStart().removePrefix("> "))
                append(" ”")
            }
            Regex("^\\s*[-*+]\\s+").containsMatchIn(line) -> {
                append("•  ")
                appendInlineMarkdown(Regex("^\\s*[-*+]\\s+").replaceFirst(line, ""))
            }
            Regex("^\\s*\\d+[.)]\\s+").containsMatchIn(line) -> {
                appendInlineMarkdown(Regex("^\\s*").replaceFirst(line, ""))
            }
            else -> appendInlineMarkdown(line)
        }
    }
}

private fun androidx.compose.ui.text.AnnotatedString.Builder.appendInlineMarkdown(text: String) {
    val tokenPattern = Regex("\\*\\*.+?\\*\\*|__.+?__|`[^`]+`|(?<!\\*)\\*[^*]+\\*|(?<!_)_[^_]+_|\\[[^]]+\\]\\([^)]+\\)")
    var cursor = 0
    tokenPattern.findAll(text).forEach { match ->
        append(text.substring(cursor, match.range.first))
        val token = match.value
        when {
            token.startsWith("**") || token.startsWith("__") -> {
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                append(token.substring(2, token.length - 2))
                pop()
            }
            token.startsWith("`") -> {
                pushStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = GreenContainer))
                append(token.substring(1, token.length - 1))
                pop()
            }
            token.startsWith("[") -> append(token.substringAfter('[').substringBefore(']'))
            else -> {
                pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                append(token.substring(1, token.length - 1))
                pop()
            }
        }
        cursor = match.range.last + 1
    }
    append(text.substring(cursor))
}
