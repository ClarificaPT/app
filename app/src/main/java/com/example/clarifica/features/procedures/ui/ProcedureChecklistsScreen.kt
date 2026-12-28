package com.example.clarifica.features.procedures.ui

import androidx.compose.foundation.BorderStroke
import com.example.clarifica.core.ui.theme.BorderCard
import com.example.clarifica.core.ui.theme.CornerRadius
import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.AppLineHeight
import com.example.clarifica.core.ui.theme.AppTextSize
import com.example.clarifica.core.ui.theme.OnGreenPrimary
import com.example.clarifica.core.ui.theme.SurfaceColor
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.features.procedures.data.ProcedureChecklistInstance
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ChecklistTab { ACTIVE, COMPLETED }

@Composable
fun ProcedureChecklistsScreen(
    viewModel: ProceduresViewModel,
    onBackClick: () -> Unit,
    onOpenChecklist: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(ChecklistTab.ACTIVE) }
    var searchQuery by remember { mutableStateOf("") }
    val active = viewModel.activeChecklists
    val completed = viewModel.completedChecklists
    val source = if (selectedTab == ChecklistTab.ACTIVE) active else completed
    val query = searchQuery.trim()
    val filtered = if (query.isBlank()) source else source.filter { procedure ->
            procedure.title.contains(query, ignoreCase = true) ||
                procedure.procedureTitle.contains(query, ignoreCase = true) ||
                viewModel.findProcedure(procedure.procedureSlug)?.title.orEmpty().contains(query, ignoreCase = true)
    }

    SubpageLayout(title = "As minhas checklists", onBackClick = onBackClick) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.l)
        ) {
            ProcedureSearchField(
                value = searchQuery,
                onValueChange = { newValue -> searchQuery = newValue },
                onClear = { searchQuery = "" }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                ChecklistTabButton(
                    title = "Ativas",
                    count = active.size,
                    selected = selectedTab == ChecklistTab.ACTIVE,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedTab = ChecklistTab.ACTIVE }
                )
                ChecklistTabButton(
                    title = "Concluídas",
                    count = completed.size,
                    selected = selectedTab == ChecklistTab.COMPLETED,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedTab = ChecklistTab.COMPLETED }
                )
            }

            if (filtered.isEmpty()) {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (query.isBlank()) {
                            if (selectedTab == ChecklistTab.ACTIVE) "Não tens checklists ativas" else "Ainda não concluíste checklists"
                        } else "Não encontrámos checklists",
                        fontSize = AppTextSize.title,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (query.isBlank()) "As tuas checklists vão aparecer aqui." else "Experimenta pesquisar por outro nome.",
                        fontSize = AppTextSize.body,
                        color = TextSecondary
                    )
                }
            } else {
                filtered.forEach { instance ->
                    ChecklistSummaryRow(
                        instance = instance,
                        displayTitle = instance.title.ifBlank {
                            instance.procedureTitle.ifBlank { viewModel.findProcedure(instance.procedureSlug)?.title.orEmpty() }
                        },
                        completed = selectedTab == ChecklistTab.COMPLETED,
                        completedCount = viewModel.checklistCompletedCount(instance),
                        totalCount = viewModel.checklistItemCount(instance),
                        onClick = { onOpenChecklist(instance.id) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ChecklistTabButton(
    title: String,
    count: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(50.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(CornerRadius.card),
        color = if (selected) GreenPrimary else GreenContainer
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "$title ($count)",
                fontSize = AppTextSize.body,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) OnGreenPrimary else TextPrimary
            )
        }
    }
}

@Composable
private fun ChecklistSummaryRow(
    instance: ProcedureChecklistInstance,
    displayTitle: String,
    completed: Boolean,
    completedCount: Int,
    totalCount: Int,
    onClick: () -> Unit
) {
    val dateLabel = remember(instance.procedureDateMillis) {
        if (instance.procedureDateMillis <= 0L) "Data não definida"
        else SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale("pt", "PT")).format(Date(instance.procedureDateMillis))
    }
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(CornerRadius.largeCard),
        color = SurfaceColor,
        border = BorderStroke(1.dp, BorderCard)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        displayTitle,
                        fontSize = AppTextSize.title,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        lineHeight = AppLineHeight.body
                    )
                    Text(
                        if (completed) "$dateLabel · Concluída" else "$dateLabel · $completedCount de $totalCount itens",
                        fontSize = AppTextSize.caption,
                        color = if (completed) GreenPrimary else TextSecondary
                    )
                }
                if (completed) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Checklist concluída", tint = GreenPrimary)
                } else {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Abrir checklist", tint = GreenPrimary)
                }
            }
            if (!completed) {
                LinearProgressIndicator(
                    progress = { if (totalCount == 0) 0f else completedCount.toFloat() / totalCount },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = GreenPrimary,
                    trackColor = GreenPrimary.copy(alpha = 0.14f)
                )
            }
        }
    }
}
