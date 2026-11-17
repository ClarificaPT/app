package com.example.clarifica.features.procedures.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.clarifica.core.ui.components.AppleCard
import com.example.clarifica.core.ui.components.TopBackgroundHeader
import com.example.clarifica.core.ui.components.UlsLogoBadge
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.procedures.data.Procedure
import com.example.clarifica.navigation.Screen

@Composable
fun ProceduresScreen(
    innerPadding: PaddingValues = PaddingValues(),
    viewModel: ProceduresViewModel = viewModel(),
    onNavigate: (String) -> Unit = {}
) {
    Box(
        modifier = Modifier.fillMaxSize().background(BackgroundScreen)
    ) {
        TopBackgroundHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UlsLogoBadge(modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Clínica & Cuidados",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            letterSpacing = (-0.3).sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "🩺 Exames & Procedimentos",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary,
                    letterSpacing = (-0.5).sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Guias cronológicos de preparação para exames, cirurgias e análises.",
                    fontSize = 14.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Category Filter Chips
                val categories = listOf(
                    null to "Todos",
                    "IMAGING_EXAM" to "Imagiologia",
                    "ENDOSCOPY" to "Endoscopia",
                    "SURGERY" to "Cirurgia",
                    "LAB_TEST" to "Análises"
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { (catKey, catLabel) ->
                        val isSelected = viewModel.selectedCategory == catKey
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.selectCategory(catKey) },
                            label = { Text(catLabel) },
                            shape = RoundedCornerShape(CornerRadius.badge),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GreenPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = BorderCard,
                                selectedBorderColor = GreenPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (viewModel.isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            } else if (viewModel.procedures.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nenhum exame ou procedimento encontrado.", color = TextSecondary, fontSize = 15.sp)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 20.dp)
                ) {
                    items(viewModel.procedures) { procedure ->
                        ProcedureCard(
                            procedure = procedure,
                            onClick = {
                                onNavigate(Screen.ProcedureDetail.createRoute(procedure.slug))
                            }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ProcedureCard(
    procedure: Procedure,
    onClick: () -> Unit
) {
    AppleCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(CornerRadius.badge),
                    color = GreenContainer
                ) {
                    Text(
                        text = when (procedure.category) {
                            "IMAGING_EXAM" -> "Imagiologia"
                            "ENDOSCOPY" -> "Endoscopia"
                            "SURGERY" -> "Cirurgia"
                            "LAB_TEST" -> "Análises Clínicas"
                            else -> "Procedimento"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = procedure.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    letterSpacing = (-0.3).sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = procedure.summary,
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
