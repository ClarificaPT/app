package com.example.clarifica.features.home.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.rememberNavController
import com.example.clarifica.core.ui.components.*
import com.example.clarifica.core.ui.icons.*
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.ui.AppLayout

@Composable
fun HomeScreen(
    innerPadding: PaddingValues = PaddingValues(),
    onNavigate: (String) -> Unit = {}
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Background organic waves header area
        TopBackgroundHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
        )

        // Main Content Area with overlapping surface
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            // Header Content (Logo, Notifications, Greetings) with statusBarsPadding
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Top Bar: ULS Logo + Text + Notifications
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UlsLogoBadge(modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ULS",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Barcelos/Esposende",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = TextPrimary
                            )
                        }
                    }

                    IconButton(onClick = { /* Notificações */ }) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notificações",
                            tint = TextPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Greeting
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Bom dia!",
                        fontSize = 35.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "👋",
                        fontSize = 28.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Como podemos ajudar?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Content Surface Card (Rounded Top Corners 36dp)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
                color = BackgroundScreen
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    // Health Info Banner
                    HealthInfoBannerCard()

                    Spacer(modifier = Modifier.height(18.dp))

                    // 2x2 Shortcuts Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ShortcutCard(
                            title = "Aprender",
                            subtitle = "Descubra conteúdos\nsobre saúde",
                            iconContent = { BookIcon(modifier = Modifier.size(26.dp)) },
                            onClick = { onNavigate("learn") },
                            modifier = Modifier.weight(1f)
                        )
                        ShortcutCard(
                            title = "Medicamentos",
                            subtitle = "Gerir a sua\nmedicação",
                            iconContent = { PillCapsuleIcon(modifier = Modifier.size(26.dp)) },
                            onClick = { onNavigate("medications") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ShortcutCard(
                            title = "Conquistas",
                            subtitle = "Medalhas e progresso\npor quizzes",
                            iconContent = { ClipboardCheckIcon(modifier = Modifier.size(26.dp)) },
                            onClick = { onNavigate("achievements") },
                            modifier = Modifier.weight(1f)
                        )
                        ShortcutCard(
                            title = "Exames",
                            subtitle = "Guias e preparação\npara exames",
                            iconContent = { HeartPlusIcon(modifier = Modifier.size(26.dp)) },
                            onClick = { onNavigate("procedures") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Section Header: Continuar a aprender
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Continuar a aprender",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onNavigate("learn") }
                        ) {
                            Text(
                                text = "Ver todos",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GreenAccent
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = GreenAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Course Progress Card
                    CourseProgressCard(
                        title = "Prevenção de quedas",
                        subtitle = "Saiba como evitar quedas\nno seu dia a dia.",
                        progress = 0.60f,
                        progressText = "60%",
                        onClick = { onNavigate("course/falls_prevention") }
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    ClarificaTheme {
        val navController = rememberNavController()
        AppLayout(navController = navController) { innerPadding ->
            HomeScreen(innerPadding = innerPadding)
        }
    }
}
