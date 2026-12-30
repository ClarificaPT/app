package com.example.clarifica.features.procedures.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.procedures.data.Procedure

private data class ProcedureMessage(val text: String, val fromUser: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProcedureAssistantSheet(
    procedure: Procedure,
    viewModel: ProceduresViewModel,
    onDismiss: () -> Unit
) {
    val messages = remember(procedure.slug) { mutableStateListOf<ProcedureMessage>() }
    var input by remember(procedure.slug) { mutableStateOf("") }
    var pending by remember(procedure.slug) { mutableStateOf(false) }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val suggestions = listOf("Explicar o procedimento", "Como é a preparação?", "O que devo confirmar com a equipa?")

    fun ask(question: String) {
        val clean = question.trim().take(1000)
        if (clean.isBlank() || viewModel.assistantLoading) return
        messages.add(ProcedureMessage(clean, true))
        input = ""
        pending = true
        viewModel.askAssistant(procedure, clean)
    }

    LaunchedEffect(viewModel.assistantAnswer, viewModel.assistantError, viewModel.assistantLoading, pending) {
        if (pending && !viewModel.assistantLoading) {
            val reply = viewModel.assistantAnswer ?: viewModel.assistantError
            if (reply != null) {
                messages.add(ProcedureMessage(reply, false))
                pending = false
            }
        }
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    ModalBottomSheet(onDismissRequest = { viewModel.resetAssistant(); onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.85f).imePadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = MaterialTheme.shapes.medium, color = GreenContainer, modifier = Modifier.size(44.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = GreenPrimary)
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text("Ajuda sobre o exame", style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(procedure.title, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
            Text("Informação educativa baseada no catálogo. Confirma a preparação com a unidade de saúde.",
                style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            LazyColumn(Modifier.fillMaxWidth().weight(1f), state = listState,
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (messages.isEmpty()) {
                    item { Text("O que queres saber?", style = MaterialTheme.typography.titleMedium, color = TextPrimary) }
                    items(suggestions) { suggestion ->
                        OutlinedButton(onClick = { ask(suggestion) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Text(suggestion)
                        }
                    }
                }
                items(messages) { message ->
                    Surface(color = if (message.fromUser) GreenContainer else SurfaceColor,
                        shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (message.fromUser) "A tua pergunta" else "Assistente Clarifica",
                                style = MaterialTheme.typography.labelMedium, color = GreenPrimary)
                            Text(message.text, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                        }
                    }
                }
                if (viewModel.assistantError != null) item {
                    TextButton(onClick = {
                        messages.lastOrNull { it.fromUser }?.let { ask(it.text) }
                    }) { Text("Tentar novamente") }
                }
                if (viewModel.assistantLoading) item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = GreenPrimary, strokeWidth = 2.dp)
                        Text("A preparar resposta…", color = TextSecondary)
                    }
                }
            }
            OutlinedTextField(value = input, onValueChange = { input = it.take(1000) },
                modifier = Modifier.fillMaxWidth(), placeholder = { Text("Escrever uma pergunta") }, maxLines = 3,
                trailingIcon = {
                    IconButton(onClick = { ask(input) }, enabled = input.isNotBlank() && !viewModel.assistantLoading) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar pergunta", tint = GreenPrimary)
                    }
                })
        }
    }
}
