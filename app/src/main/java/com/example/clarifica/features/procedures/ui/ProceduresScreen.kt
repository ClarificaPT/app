package com.example.clarifica.features.procedures.ui

import androidx.compose.runtime.saveable.rememberSaveable

import com.example.clarifica.core.ui.theme.CornerRadius
import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.AppTextSize
import com.example.clarifica.core.ui.theme.SurfaceColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.core.result.Resource
import com.example.clarifica.core.ui.components.ListLoadingPlaceholder
import com.example.clarifica.core.ui.components.MainPageLayout
import com.example.clarifica.core.ui.theme.BorderCard
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.features.procedures.data.Procedure
import com.example.clarifica.navigation.Screen

private val procedureCategories = listOf(
    "Todos" to null,
    "Cirurgia" to "SURGERY",
    "Endoscopia" to "ENDOSCOPY",
    "Exames de imagem" to "IMAGING_EXAM",
    "Análises clínicas" to "LAB_TEST",
    "Cuidados de enfermagem" to "NURSING_CARE"
)

@Composable
fun ProceduresScreen(
    innerPadding: PaddingValues = PaddingValues(),
    viewModel: ProceduresViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val proceduresResource by viewModel.proceduresState.collectAsState()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val query = searchQuery.trim()

    MainPageLayout(
        title = "Procedimentos & Exames",
        subtitle = "Guias de preparação clínica e informações sobre exames.",
        innerPadding = innerPadding,
    ) {
        if (viewModel.activeChecklists.isNotEmpty() || viewModel.completedChecklists.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable {
                    onNavigate(Screen.ProcedureChecklists.route)
                },
                shape = RoundedCornerShape(CornerRadius.largeCard),
                color = GreenContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("As minhas checklists", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = GreenPrimary)
                        val activeCount = viewModel.activeChecklists.size
                        val completedCount = viewModel.completedChecklists.size
                        Text(
                            if (activeCount > 0) "$activeCount em andamento" else "$completedCount concluída(s)",
                            fontSize = AppTextSize.caption,
                            color = TextPrimary
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Ver checklists", tint = GreenPrimary)
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        ProcedureSearchField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            onClear = { searchQuery = "" }
        )

        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s), contentPadding = PaddingValues(vertical = 2.dp)) {
            items(procedureCategories) { (label, categoryCode) ->
                val selected = viewModel.selectedCategory == categoryCode
                Surface(
                    modifier = Modifier.height(48.dp).clickable { viewModel.selectCategory(categoryCode) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) GreenContainer else SurfaceColor,
                    border = BorderStroke(1.dp, if (selected) GreenContainer else BorderCard)
                ) {
                    Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        Text(
                            label,
                            fontSize = AppTextSize.body,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) GreenPrimary else TextPrimary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
            when (val resource = proceduresResource) {
                Resource.Loading -> ListLoadingPlaceholder(Modifier.fillMaxWidth())

                is Resource.Error -> Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                        Text(
                            "Não foi possível carregar os procedimentos",
                            fontSize = AppTextSize.title,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(resource.message, fontSize = AppTextSize.body, color = MaterialTheme.colorScheme.onErrorContainer)
                        TextButton(onClick = viewModel::loadProcedures) {
                            Text("Tentar novamente", fontSize = AppTextSize.body)
                        }
                    }
                }

                is Resource.Success -> {
                    val filteredProcedures = remember(resource.data, query) {
                        if (query.isBlank()) resource.data else resource.data.filter { procedure ->
                            procedure.title.contains(query, ignoreCase = true) ||
                                procedure.summary.contains(query, ignoreCase = true) ||
                                procedure.category.contains(query, ignoreCase = true) ||
                                procedure.tags.any { it.contains(query, ignoreCase = true) }
                        }
                    }
                    if (filteredProcedures.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(CornerRadius.largeCard),
                            colors = CardDefaults.cardColors(containerColor = SurfaceColor)
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Não encontrámos procedimentos",
                                    fontSize = AppTextSize.title,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text("Tente outra pesquisa ou categoria.", fontSize = AppTextSize.body, color = TextSecondary)
                            }
                        }
                    } else {
                        Text(
                            if (query.isBlank()) "Todos os procedimentos" else "Resultados (${filteredProcedures.size})",
                            fontSize = AppTextSize.section,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        filteredProcedures.forEach { procedure ->
                            ProcedureCard(procedure) {
                                onNavigate(Screen.ProcedureDetail.createRoute(procedure.slug))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun ProcedureCard(procedure: Procedure, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(CornerRadius.largeCard),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(BorderCard, BorderCard)))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProcedureCategoryIcon(procedure.category)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    procedureCategoryLabel(procedure.category),
                    fontSize = AppTextSize.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = GreenPrimary
                )
                Text(procedure.title, fontSize = AppTextSize.section, fontWeight = FontWeight.Bold, color = TextPrimary)
                if (procedure.summary.isNotBlank()) {
                    Text(procedure.summary, fontSize = AppTextSize.body, color = TextSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(16.dp))
        }
    }
}

internal fun procedureCategoryLabel(category: String): String = when (category.uppercase()) {
    "SURGERY" -> "Cirurgia"
    "IMAGING_EXAM" -> "Exames de imagem"
    "ENDOSCOPY" -> "Endoscopia"
    "LAB_TEST" -> "Análises clínicas"
    "NURSING_CARE" -> "Cuidados de enfermagem"
    else -> category.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
}
