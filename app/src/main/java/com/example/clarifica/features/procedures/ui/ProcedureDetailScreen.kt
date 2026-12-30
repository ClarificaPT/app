package com.example.clarifica.features.procedures.ui

import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.AppLineHeight
import com.example.clarifica.core.ui.theme.AppTextSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.features.learn.ui.ReadAloudButton
import com.example.clarifica.core.result.Resource
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.features.procedures.data.Procedure
import com.example.clarifica.features.procedures.data.ProcedureProsAndCon
import com.example.clarifica.features.procedures.data.PrepStep

@Composable
fun ProcedureDetailScreen(
    procedureSlug: String,
    viewModel: ProceduresViewModel,
    onBackClick: () -> Unit,
    onAskQuestion: (String) -> Unit = {},
    onCreateInstance: (String) -> Unit = {}
) {
    val detailState by viewModel.procedureDetailState.collectAsState()
    LaunchedEffect(procedureSlug) { viewModel.loadProcedure(procedureSlug) }

    SubpageLayout(title = "Detalhe do procedimento", onBackClick = onBackClick) {
        when (val state = detailState) {
            Resource.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GreenPrimary)
            }
            is Resource.Error -> Text(
                state.message,
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                color = TextPrimary,
                fontSize = AppTextSize.title
            )
            is Resource.Success -> {
                val procedure = state.data
                if (procedure == null) {
                    Text(
                        "Não foi possível encontrar este procedimento.",
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        color = TextPrimary,
                        fontSize = AppTextSize.title
                    )
                } else {
                    ProcedureDetailContent(procedure, viewModel, onCreateInstance, onAskQuestion)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProcedureDetailContent(procedure: Procedure, viewModel: ProceduresViewModel, onCreateInstance: (String) -> Unit, onAskQuestion: (String) -> Unit) {
    var assistantOpen by androidx.compose.runtime.remember(procedure.slug) { mutableStateOf(false) }
    DisposableEffect(procedure.slug) { onDispose { viewModel.resetAssistant() } }
    val checklistCount = procedure.preparationTimeline.sumOf { it.checklistItems.size }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Column {
            ProcedureCategoryIcon(procedure.category, 56.dp)
            Spacer(Modifier.height(12.dp))
            Text(procedureCategoryLabel(procedure.category), fontSize = AppTextSize.body, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
            Spacer(Modifier.height(6.dp))
            Text(procedure.title, fontSize = AppTextSize.display, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = AppLineHeight.display)
            Spacer(Modifier.height(10.dp))
            Text(procedure.summary, fontSize = AppTextSize.title, color = TextSecondary, lineHeight = AppLineHeight.body)
        }

        val readingText = remember(procedure) {
            buildList {
                add(procedure.title)
                add(procedure.summary)
                add(procedure.description)
                procedure.preparationTimeline.forEach { step ->
                    add(step.title); add(step.description)
                    step.checklistItems.forEach { item -> add(item.text); add(item.details) }
                }
            }.filter(String::isNotBlank).joinToString(". ")
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            ReadAloudButton(readingText, "Ouvir", compact = true)
            TextButton(onClick = { onAskQuestion(procedure.title) }) {
                Icon(Icons.Outlined.QuestionAnswer, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(6.dp))
                Text("Pergunta")
            }
            TextButton(onClick = { viewModel.resetAssistant(); assistantOpen = true }) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ajuda IA")
            }
        }

        if (checklistCount > 0) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                ProcedurePlanButton(onClick = { onCreateInstance(procedure.slug) })
                Text("Escolhe a data para criar a tua checklist.", fontSize = AppTextSize.body, color = TextSecondary)
            }
        }

        if (procedure.description.isNotBlank()) {
            DetailSection(title = "Sobre o procedimento") {
                Text(procedure.description, fontSize = AppTextSize.body, color = TextPrimary, lineHeight = AppLineHeight.body)
            }
        }

        val facts = buildList {
            procedure.durationInfo.takeIf(String::isNotBlank)?.let { add("Duração" to it) }
            if (procedure.requiresFasting) {
                add("Jejum" to (procedure.fastingHours?.let { "Confirma com a equipa; referência indicada: $it horas." }
                    ?: "Confirma com a equipa se tens de fazer jejum e durante quanto tempo."))
            }
            if (procedure.requiresCompanion) add("Acompanhante" to "Confirma com a unidade se precisas de acompanhante e como organizar o regresso.")
            procedure.anesthesiaInfo.takeIf(String::isNotBlank)?.let { add("Anestesia" to it) }
        }
        if (facts.isNotEmpty()) {
            DetailSection(title = "O que deves saber") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.l)) {
                    facts.forEachIndexed { index, (label, value) ->
                        Column {
                            Text(label, fontSize = AppTextSize.body, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Spacer(Modifier.height(3.dp))
                            Text(value, fontSize = AppTextSize.body, color = TextSecondary, lineHeight = AppLineHeight.title)
                        }
                        if (index != facts.lastIndex) HorizontalDivider(color = GreenPrimary.copy(alpha = 0.18f))
                    }
                }
            }
        }

        if (procedure.preparationTimeline.isNotEmpty()) {
            DetailSection(title = "Preparação") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.l)) {
                    procedure.preparationTimeline.sortedBy { it.order }.forEach { step ->
                        Column {
                            Text(prepPhaseLabel(step.phase), fontSize = AppTextSize.caption, color = GreenPrimary, fontWeight = FontWeight.SemiBold)
                            Text(step.title, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                            if (step.description.isNotBlank()) {
                                Text(step.description, fontSize = AppTextSize.body, color = TextSecondary, lineHeight = AppLineHeight.body)
                            }
                        }
                    }
                }
            }
        }

        if (procedure.prosAndCons.isNotEmpty()) {
            DetailSection(title = "Benefícios e cuidados") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.l)) {
                    procedure.prosAndCons.sortedBy { it.order }.forEach { BenefitOrCare(it) }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
    if (assistantOpen) {
        ProcedureAssistantSheet(procedure = procedure, viewModel = viewModel, onDismiss = { assistantOpen = false })
    }
}

@Composable
private fun DetailSection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(title, fontSize = AppTextSize.section, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun BenefitOrCare(item: ProcedureProsAndCon) {
    val isBenefit = item.type.equals("PRO_BENEFIT", ignoreCase = true)
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = if (isBenefit) Icons.Filled.Check else Icons.Filled.Warning,
            contentDescription = if (isBenefit) "Benefício" else "Cuidado",
            tint = GreenPrimary,
            modifier = Modifier.padding(top = 2.dp).size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(item.title, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            if (item.description.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(item.description, fontSize = AppTextSize.body, color = TextSecondary, lineHeight = AppLineHeight.title)
            }
        }
    }
}

internal fun prepPhaseLabel(phase: String): String = when (phase.uppercase()) {
    "DAYS_BEFORE" -> "Dias antes"
    "NIGHT_BEFORE" -> "Véspera"
    "DAY_OF" -> "Dia do procedimento"
    "RECOVERY_AFTER" -> "Recuperação"
    else -> phase.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
}
