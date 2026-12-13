package com.example.clarifica.features.learn.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.MedicalInformation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.example.clarifica.core.result.Resource
import com.example.clarifica.core.ui.components.*
import com.example.clarifica.core.ui.icons.*
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.ui.AppLayout

@Composable
fun LearnScreen(
    innerPadding: PaddingValues = PaddingValues(),
    viewModel: LearnViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val uiStateResource by viewModel.uiState.collectAsState()

    MainPageLayout(
        title = "Aprender",
        subtitle = "Explore conteúdos para cuidar\nmelhor da sua saúde.",
        innerPadding = innerPadding,
        onNotificationClick = { }
    ) {
        when (val resource = uiStateResource) {
            is Resource.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            }
            is Resource.Error -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = resource.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            is Resource.Success -> {
                // Search Bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = SolidColor(MaterialTheme.colorScheme.outline)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Pesquisar",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "O que pretende aprender?",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Normal,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Section: Explorar por tema
                Text(
                    text = "Explorar por tema",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 2x2 Grid of Topic Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShortcutCard(
                        title = "Segurança\ndo doente",
                        subtitle = "Identificação, comunicação\ne prevenção de erros.",
                        iconContent = {
                            Icon(
                                imageVector = Icons.Outlined.HealthAndSafety,
                                contentDescription = "Segurança do doente",
                                tint = GreenPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        onClick = { onNavigate("topic/patient_safety") },
                        modifier = Modifier.weight(1f)
                    )
                    ShortcutCard(
                        title = "Medicação\nsegura",
                        subtitle = "Utilização e reconciliação\nda medicação.",
                        iconContent = {
                            Icon(
                                imageVector = Icons.Outlined.MedicalInformation,
                                contentDescription = "Medicação segura",
                                tint = GreenPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        onClick = { onNavigate("topic/safe_medication") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShortcutCard(
                        title = "Cuidados seguros",
                        subtitle = "Infeções, cirurgia e\nprevenção de quedas.",
                        iconContent = {
                            Icon(
                                imageVector = Cardiology,
                                contentDescription = "Cuidados seguros",
                                tint = GreenPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        onClick = { onNavigate("topic/safe_care") },
                        modifier = Modifier.weight(1f)
                    )
                    ShortcutCard(
                        title = "Cuidados específicos",
                        subtitle = "Crianças hospitalizadas\ne vacinação.",
                        iconContent = {
                            Icon(
                                imageVector = Icons.Outlined.Groups,
                                contentDescription = "Cuidados específicos",
                                tint = GreenPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        onClick = { onNavigate("topic/specific_care") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Section Header: Conteúdos em destaque
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Conteúdos em destaque",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { }
                    ) {
                        Text(
                            text = "Ver todos",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GreenPrimary
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = GreenPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Course Progress Card: Prevenção de quedas
                CourseProgressCard(
                    title = "Prevenção de quedas",
                    subtitle = "Aprenda a identificar e prevenir\nsituações de risco.",
                    progress = 0.60f,
                    progressText = "60%",
                    onClick = { onNavigate("course/falls_prevention") }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LearnScreenPreview() {
    ClarificaTheme {
        val navController = rememberNavController()
        AppLayout(navController = navController) { innerPadding ->
            LearnScreen(innerPadding = innerPadding)
        }
    }
}
