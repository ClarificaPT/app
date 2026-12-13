package com.example.clarifica.features.home.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.ChevronRight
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
    MainPageLayout(
        title = "Bom dia!",
        titleEmoji = "👋",
        subtitle = "Como podemos ajudar?",
        innerPadding = innerPadding,
        onNotificationClick = { }
    ) {
        // Health Info Banner
        HealthInfoBannerCard()

        Spacer(modifier = Modifier.height(20.dp))

        // 2x2 Shortcuts Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShortcutCard(
                title = "Aprender",
                subtitle = "Descubra conteúdos\nsobre saúde",
                iconContent = {
                    Icon(
                        imageVector = Book_5,
                        contentDescription = "Aprender",
                        tint = GreenPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                },
                onClick = { onNavigate("learn") },
                modifier = Modifier.weight(1f)
            )
            ShortcutCard(
                title = "Medicamentos",
                subtitle = "Gerir a sua\nmedicação",
                iconContent = {
                    Icon(
                        imageVector = Pill,
                        contentDescription = "Medicação",
                        tint = GreenPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                },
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
                title = "Questionários",
                subtitle = "Teste os seus\nconhecimentos",
                iconContent = { ClipboardCheckIcon(modifier = Modifier.size(24.dp)) },
                onClick = { onNavigate("quizzes") },
                modifier = Modifier.weight(1f)
            )
            ShortcutCard(
                title = "Checklists",
                subtitle = "Não se esqueça\ndo essencial",
                iconContent = {
                    Icon(
                        imageVector = Icons.Outlined.Checklist,
                        contentDescription = "Checklists",
                        tint = GreenPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                },
                onClick = { onNavigate("checklists") },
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
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onNavigate("learn") }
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
