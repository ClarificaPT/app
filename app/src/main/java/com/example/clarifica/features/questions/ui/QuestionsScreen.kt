package com.example.clarifica.features.questions.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.features.questions.data.ConsultationQuestion

@Composable
fun QuestionsScreen(
    contextLabel: String,
    onBackClick: () -> Unit,
    viewModel: QuestionsViewModel = hiltViewModel()
) {
    var editorOpen by rememberSaveable { mutableStateOf(contextLabel.isNotBlank()) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<String?>(null) }
    val editing = viewModel.questions.firstOrNull { it.id == editingId }
    SubpageLayout(title = "Perguntas para a consulta", onBackClick = onBackClick) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Guarde perguntas para levar ao profissional de saúde.", style = MaterialTheme.typography.bodyLarge)
            Button(onClick = { editingId = null; editorOpen = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Icon(Icons.Outlined.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Nova pergunta")
            }
            viewModel.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = viewModel::reload) { Text("Recarregar perguntas") }
            }
            if (viewModel.loading) CircularProgressIndicator(color = GreenPrimary)
            else if (viewModel.questions.isEmpty() && viewModel.error == null) Text("Ainda não guardou perguntas.")
            viewModel.questions.forEach { question ->
                QuestionItem(question, viewModel.saving,
                    onToggle = { viewModel.toggle(question) },
                    onEdit = { editingId = question.id; editorOpen = true },
                    onDelete = { deletingId = question.id })
            }
        }
    }
    if (editorOpen) {
        QuestionEditor(editing, if (editing == null) contextLabel else editing.context,
            viewModel.saving, viewModel.error,
            onDismiss = { if (!viewModel.saving) editorOpen = false },
            onSave = { text ->
                viewModel.save(text, contextLabel, editing) { editorOpen = false; editingId = null }
            })
    }
    deletingId?.let { id ->
        AlertDialog(onDismissRequest = { deletingId = null }, title = { Text("Eliminar pergunta?") },
            text = { Text("Esta ação remove a pergunta da sua lista.") },
            confirmButton = { TextButton(enabled = !viewModel.saving, onClick = { viewModel.delete(id); deletingId = null }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { deletingId = null }) { Text("Cancelar") } })
    }
}

@Composable
private fun QuestionItem(question: ConsultationQuestion, saving: Boolean, onToggle: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Surface(shape = MaterialTheme.shapes.large, tonalElevation = 1.dp) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (question.context.isNotBlank()) Text(question.context, style = MaterialTheme.typography.labelLarge, color = GreenPrimary)
            Text(question.text, style = MaterialTheme.typography.bodyLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = question.answered, onCheckedChange = { onToggle() }, enabled = !saving)
                Text("Respondida")
            }
            Row {
                TextButton(onClick = onEdit, enabled = !saving) { Text("Editar") }
                TextButton(onClick = onDelete, enabled = !saving) { Text("Eliminar") }
            }
        }
    }
}

@Composable
private fun QuestionEditor(existing: ConsultationQuestion?, contextLabel: String, saving: Boolean, error: String?,
    onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by rememberSaveable(existing?.id) { mutableStateOf(existing?.text.orEmpty()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Nova pergunta" else "Editar pergunta") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (contextLabel.isNotBlank()) Text(contextLabel, color = GreenPrimary)
                OutlinedTextField(value = text, onValueChange = { text = it.take(1000) },
                    label = { Text("A sua pergunta") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(enabled = text.isNotBlank() && !saving, onClick = { onSave(text) }) { Text(if (saving) "A guardar…" else "Guardar") } },
        dismissButton = { TextButton(enabled = !saving, onClick = onDismiss) { Text("Cancelar") } })
}
