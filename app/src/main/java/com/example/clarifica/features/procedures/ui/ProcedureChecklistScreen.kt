package com.example.clarifica.features.procedures.ui

import com.example.clarifica.core.ui.theme.CornerRadius
import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.AppLineHeight
import com.example.clarifica.core.ui.theme.AppTextSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.clarifica.core.ui.theme.GreenContainer
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.result.Resource
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.features.procedures.data.Procedure
import com.example.clarifica.features.procedures.data.PrepChecklistItem
import com.example.clarifica.features.procedures.data.PrepStep

@Composable
fun ProcedureChecklistScreen(
    instanceId: String,
    viewModel: ProceduresViewModel,
    onBackClick: () -> Unit
) {
    val detailState by viewModel.procedureDetailState.collectAsState()
    val progressLoaded = viewModel.checklistProgressLoaded
    LaunchedEffect(instanceId, progressLoaded) {
        viewModel.loadChecklistProgress()
        if (progressLoaded) {
            viewModel.findChecklistInstance(instanceId)?.let { instance ->
                viewModel.loadProcedure(instance.procedureSlug)
                viewModel.startChecklist(instanceId)
            }
        }
    }

    SubpageLayout(title = "Checklist de preparação", onBackClick = onBackClick) {
        if (!progressLoaded) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (viewModel.checklistProgressLoading) CircularProgressIndicator(color = GreenPrimary)
                else {
                    Text(
                        viewModel.checklistProgressError ?: "A carregar as checklists…",
                        fontSize = AppTextSize.body,
                        color = TextPrimary
                    )
                    TextButton(onClick = viewModel::loadChecklistProgress) { Text("Tentar novamente") }
                }
            }
        } else {
            val instance = viewModel.findChecklistInstance(instanceId)
            if (instance == null) {
                Text("Não foi possível encontrar esta checklist.", Modifier.padding(24.dp), color = TextPrimary, fontSize = AppTextSize.title)
            } else when (val state = detailState) {
                Resource.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
                is Resource.Error -> Text(state.message, Modifier.fillMaxWidth().padding(24.dp), color = TextPrimary, fontSize = AppTextSize.title)
                is Resource.Success -> {
                    val procedure = state.data
                    if (procedure == null || procedure.slug != instance.procedureSlug) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = GreenPrimary)
                        }
                    } else ProcedureChecklistContent(instanceId, instance.title, procedure, viewModel)
                }
            }
        }
    }
}

@Composable
private fun ProcedureChecklistContent(
    instanceId: String,
    instanceTitle: String,
    procedure: Procedure,
    viewModel: ProceduresViewModel
) {
    val orderedSteps = procedure.preparationTimeline.sortedBy { it.order }
    val items = orderedSteps.flatMap { it.checklistItems.sortedBy(PrepChecklistItem::order) }
    val completed = items.count { viewModel.isChecklistItemCompleted(instanceId, it.id) }
    val progress = if (items.isEmpty()) 0f else completed.toFloat() / items.size

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl)
    ) {
        viewModel.checklistProgressError?.let { error ->
            Column {
                Text(error, fontSize = AppTextSize.caption, color = TextSecondary, lineHeight = AppLineHeight.caption)
                TextButton(onClick = { viewModel.retryChecklistProgressSave(instanceId) }) {
                    Text("Tentar guardar novamente")
                }
            }
        }
        Column {
            Text(instanceTitle.ifBlank { procedure.title }, fontSize = AppTextSize.heading, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = AppLineHeight.section)
            Spacer(Modifier.height(6.dp))
            Text("Acompanha aqui a preparação do procedimento.", fontSize = AppTextSize.body, color = TextSecondary, lineHeight = AppLineHeight.title)
        }
        if (items.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(CornerRadius.largeCard),
                color = GreenContainer.copy(alpha = 0.6f)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    Text("Progresso da preparação", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("$completed de ${items.size} itens concluídos", fontSize = AppTextSize.body, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = GreenPrimary,
                        trackColor = GreenPrimary.copy(alpha = 0.15f)
                    )
                }
            }
        }
        orderedSteps.forEachIndexed { index, step ->
            ChecklistStep(instanceId, step, index == 0, index == orderedSteps.lastIndex, viewModel)
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun ChecklistStep(
    instanceId: String,
    step: PrepStep,
    isFirst: Boolean,
    isLast: Boolean,
    viewModel: ProceduresViewModel
) {
    Column {
        if (!isFirst) {
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = GreenPrimary.copy(alpha = 0.2f))
            Spacer(Modifier.height(16.dp))
        }
        Text(prepPhaseLabel(step.phase), fontSize = AppTextSize.caption, fontWeight = FontWeight.Bold, color = GreenPrimary)
        Spacer(Modifier.height(4.dp))
        Text(step.title, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = AppLineHeight.body)
        if (step.description.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(step.description, fontSize = AppTextSize.body, color = TextSecondary, lineHeight = AppLineHeight.title)
        }
        if (step.isMandatory) {
            Spacer(Modifier.height(6.dp))
            Text("Etapa obrigatória", fontSize = AppTextSize.caption, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
        }
        step.checklistItems.sortedBy(PrepChecklistItem::order).forEach { item ->
            ChecklistRow(
                item = item,
                checked = viewModel.isChecklistItemCompleted(instanceId, item.id),
                onToggle = { viewModel.toggleChecklistItem(instanceId, item.id) }
            )
        }
        if (step.checklistItems.isEmpty() && !isLast) Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun ChecklistRow(item: PrepChecklistItem, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(checkedColor = GreenPrimary, uncheckedColor = TextSecondary),
            modifier = Modifier.padding(top = 1.dp)
        )
        Spacer(Modifier.width(4.dp))
        Column(Modifier.weight(1f).padding(top = 10.dp)) {
            Text(item.text, fontSize = AppTextSize.body, fontWeight = FontWeight.SemiBold, color = TextPrimary, lineHeight = AppLineHeight.title)
            if (item.details.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(item.details, fontSize = AppTextSize.caption, color = TextSecondary, lineHeight = AppLineHeight.caption)
            }
            if (item.isMandatory) {
                Spacer(Modifier.height(3.dp))
                Text("Obrigatório", fontSize = AppTextSize.caption, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
            }
        }
    }
}
