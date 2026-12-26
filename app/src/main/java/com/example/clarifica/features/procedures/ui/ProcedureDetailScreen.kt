package com.example.clarifica.features.procedures.ui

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                fontSize = 17.sp
            )
            is Resource.Success -> {
                val procedure = state.data
                if (procedure == null) {
                    Text(
                        "Não foi possível encontrar este procedimento.",
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        color = TextPrimary,
                        fontSize = 17.sp
                    )
                } else {
                    ProcedureDetailContent(procedure, onCreateInstance)
                }
            }
        }
    }
}

@Composable
private fun ProcedureDetailContent(procedure: Procedure, onCreateInstance: (String) -> Unit) {
    val checklistCount = procedure.preparationTimeline.sumOf { it.checklistItems.size }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Column {
            ProcedureCategoryIcon(procedure.category, 56.dp)
            Spacer(Modifier.height(12.dp))
            Text(procedureCategoryLabel(procedure.category), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
            Spacer(Modifier.height(6.dp))
            Text(procedure.title, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = 34.sp)
            Spacer(Modifier.height(10.dp))
            Text(procedure.summary, fontSize = 17.sp, color = TextSecondary, lineHeight = 24.sp)
        }

        if (checklistCount > 0) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ProcedurePlanButton(onClick = { onCreateInstance(procedure.slug) })
                Text("Escolhe a data para criar a tua checklist.", fontSize = 15.sp, color = TextSecondary)
            }
        }

        if (procedure.description.isNotBlank()) {
            DetailSection(title = "Sobre o procedimento") {
                Text(procedure.description, fontSize = 16.sp, color = TextPrimary, lineHeight = 23.sp)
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
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    facts.forEachIndexed { index, (label, value) ->
                        Column {
                            Text(label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Spacer(Modifier.height(3.dp))
                            Text(value, fontSize = 16.sp, color = TextSecondary, lineHeight = 22.sp)
                        }
                        if (index != facts.lastIndex) HorizontalDivider(color = GreenPrimary.copy(alpha = 0.18f))
                    }
                }
            }
        }

        if (procedure.preparationTimeline.isNotEmpty()) {
            DetailSection(title = "Preparação") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    procedure.preparationTimeline.sortedBy { it.order }.forEach { step ->
                        Column {
                            Text(prepPhaseLabel(step.phase), fontSize = 14.sp, color = GreenPrimary, fontWeight = FontWeight.SemiBold)
                            Text(step.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            if (step.description.isNotBlank()) {
                                Text(step.description, fontSize = 16.sp, color = TextSecondary, lineHeight = 23.sp)
                            }
                        }
                    }
                }
            }
        }

        if (procedure.prosAndCons.isNotEmpty()) {
            DetailSection(title = "Benefícios e cuidados") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    procedure.prosAndCons.sortedBy { it.order }.forEach { BenefitOrCare(it) }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun DetailSection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(title, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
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
            Text(item.title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            if (item.description.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(item.description, fontSize = 15.sp, color = TextSecondary, lineHeight = 21.sp)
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
