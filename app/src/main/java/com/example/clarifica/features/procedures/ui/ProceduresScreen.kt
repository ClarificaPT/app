package com.example.clarifica.features.procedures.ui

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.clarifica.R
import com.example.clarifica.core.result.Resource
import com.example.clarifica.core.ui.components.MainPageLayout
import com.example.clarifica.core.ui.theme.BorderCard
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.core.ui.components.TopBackgroundHeader
import com.example.clarifica.core.ui.theme.*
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
    var searchQuery by remember { mutableStateOf("") }
    val query = searchQuery.trim()

    MainPageLayout(
        title = "Procedimentos & Exames",
        subtitle = "Guias de preparação clínica e informações sobre exames.",
        innerPadding = innerPadding,
        onNotificationClick = {}
    ) {
        if (viewModel.activeChecklists.isNotEmpty() || viewModel.completedChecklists.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable {
                    onNavigate(Screen.ProcedureChecklists.route)
                },
                shape = RoundedCornerShape(18.dp),
                color = GreenContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("As minhas checklists", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
                        val activeCount = viewModel.activeChecklists.size
                        val completedCount = viewModel.completedChecklists.size
                        Text(
                            if (activeCount > 0) "$activeCount em andamento" else "$completedCount concluída(s)",
                            fontSize = 14.sp,
                            color = TextPrimary
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_sns_logo),
                            contentDescription = "SNS - Serviço Nacional de Saúde",
                            modifier = Modifier.height(34.dp)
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
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 2.dp)) {
            items(procedureCategories) { (label, categoryCode) ->
                val selected = viewModel.selectedCategory == categoryCode
                Surface(
                    modifier = Modifier.height(48.dp).clickable { viewModel.selectCategory(categoryCode) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) GreenPrimary else Color.White,
                    border = if (selected) null else BorderStroke(1.dp, BorderCard)
                ) {
                    Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        Text(
                            label,
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else TextPrimary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (val resource = proceduresResource) {
                Resource.Loading -> Box(
                    Modifier.fillMaxWidth().height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GreenPrimary)
                }

                is Resource.Error -> Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Não foi possível carregar os procedimentos",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(resource.message, fontSize = 16.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                        TextButton(onClick = viewModel::loadProcedures) {
                            Text("Tentar novamente", fontSize = 16.sp)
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
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Não encontrámos procedimentos",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text("Tente outra pesquisa ou categoria.", fontSize = 16.sp, color = TextSecondary)
                            }
                        }
                    } else {
                        Text(
                            if (query.isBlank()) "Todos os procedimentos" else "Resultados (${filteredProcedures.size})",
                            fontSize = 22.sp,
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
internal fun ProcedureSearchField(value: String, onValueChange: (String) -> Unit, onClear: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderCard)
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f)) {
                if (value.isEmpty()) Text("Pesquisar procedimentos", fontSize = 17.sp, color = TextSecondary)
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, color = TextPrimary)
                )
            }
            if (value.isNotEmpty()) {
                IconButton(onClick = onClear, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Limpar pesquisa", tint = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun ProcedureCard(procedure: Procedure, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(BorderCard, BorderCard)))
    ) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Surface(shape = RoundedCornerShape(8.dp), color = GreenContainer) {
                    Text(
                        procedureCategoryLabel(procedure.category),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(procedure.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(procedure.summary, fontSize = 15.sp, color = TextSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(10.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = "Abrir ${procedure.title}", tint = TextSecondary, modifier = Modifier.size(18.dp))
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
