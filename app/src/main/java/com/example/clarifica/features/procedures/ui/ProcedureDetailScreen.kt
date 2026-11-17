package com.example.clarifica.features.procedures.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.components.AppleCard
import com.example.clarifica.core.ui.components.TopBackgroundHeader
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.procedures.data.PrepStep
import com.example.clarifica.features.procedures.data.Procedure

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcedureDetailScreen(
    procedureSlug: String,
    viewModel: ProceduresViewModel,
    onBackClick: () -> Unit
) {
    val procedure = remember(procedureSlug, viewModel.procedures) {
        viewModel.procedures.find { it.slug == procedureSlug }
            ?: Procedure(
                slug = procedureSlug,
                title = "Procedimento Clínico",
                category = "IMAGING_EXAM",
                summary = "Guia de preparação detalhado.",
                description = "Informação validada para o utente.",
                preparationTimeline = listOf(
                    PrepStep("Dia do Exame", "Seguir indicação clínica", "Comparecer no local com antecedência.")
                ),
                pros = listOf("Diagnóstico seguro"),
                risks = listOf("Riscos mínimos"),
                tags = listOf("exames")
            )
    }

    Box(
        modifier = Modifier.fillMaxSize().background(BackgroundScreen)
    ) {
        TopBackgroundHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Bar
            Surface(
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.9f), CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = TextPrimary
                        )
                    }

                    Text(
                        text = "Guia de Preparação",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.size(40.dp))
                }
            }

            // Scrollable Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header Info
                Column {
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
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = procedure.title,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = procedure.summary,
                        fontSize = 15.sp,
                        color = TextSecondary,
                        lineHeight = 22.sp
                    )
                }

                // Description Card
                AppleCard {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Sobre o Procedimento",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = procedure.description,
                            fontSize = 14.sp,
                            color = TextSecondary,
                            lineHeight = 22.sp
                        )
                    }
                }

                // Chronological Timeline Preparation
                Text(
                    text = "Linha Temporal de Preparação",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    letterSpacing = (-0.3).sp
                )

                procedure.preparationTimeline.forEachIndexed { index, step ->
                    AppleCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = GreenContainer,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GreenPrimary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.phase,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GreenPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = step.instruction,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                if (step.details.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = step.details,
                                        fontSize = 13.sp,
                                        color = TextSecondary,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Transparent Pros & Risks Card
                AppleCard {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Benefícios e Riscos Transparentes",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Pros
                        Text(
                            text = "✓ Benefícios (Prós)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        procedure.pros.forEach { pro ->
                            Row(modifier = Modifier.padding(vertical = 3.dp)) {
                                Text("• ", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                Text(pro, fontSize = 13.sp, color = TextSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Risks
                        Text(
                            text = "✕ Contrapartidas e Riscos",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        procedure.risks.forEach { risk ->
                            Row(modifier = Modifier.padding(vertical = 3.dp)) {
                                Text("• ", color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                                Text(risk, fontSize = 13.sp, color = TextSecondary)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
