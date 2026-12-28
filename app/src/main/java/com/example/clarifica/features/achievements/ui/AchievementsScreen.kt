package com.example.clarifica.features.achievements.ui

import com.example.clarifica.core.ui.components.BrandHeaderLogos
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.clarifica.R
import com.example.clarifica.core.result.Resource
import com.example.clarifica.core.ui.components.TopBackgroundHeader
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.achievements.data.Badge

@Composable
fun AchievementsScreen(
    innerPadding: PaddingValues = PaddingValues(),
    viewModel: AchievementsViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    val badgesResource by viewModel.badgesState.collectAsState()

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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BrandHeaderLogos(logoHeight = 34.dp)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Conquistas",
                    fontSize = AppTextSize.hero,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Acompanhe o seu progresso e conquistas na aplicação.",
                    fontSize = AppTextSize.body,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                    .background(BackgroundScreen),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing.l)
            ) {
                // XP Summary Card
                item {
                    val badgesList = (badgesResource as? Resource.Success)?.data ?: emptyList()
                    val unlockedCount = badgesList.count { it.isUnlocked }

                    Card(
                        shape = RoundedCornerShape(CornerRadius.largeCard),
                        colors = CardDefaults.cardColors(containerColor = GreenContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "O Seu Nível",
                                    fontSize = AppTextSize.caption,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GreenPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${viewModel.totalXp} XP",
                                    fontSize = AppTextSize.display,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$unlockedCount de ${badgesList.size} medalhas desbloqueadas",
                                    fontSize = AppTextSize.caption,
                                    color = TextSecondary
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = GreenPrimary,
                                modifier = Modifier.size(60.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkspacePremium,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Medalhas Disponíveis",
                        fontSize = AppTextSize.title,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                when (val resource = badgesResource) {
                    is Resource.Loading -> {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(150.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = GreenPrimary)
                            }
                        }
                    }
                    is Resource.Error -> {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                            ) {
                                Text(
                                    text = resource.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    is Resource.Success -> {
                        items(resource.data, key = { it.id }) { badge ->
                            BadgeItemCard(badge = badge)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}

@Composable
fun BadgeItemCard(badge: Badge) {
    Card(
        shape = RoundedCornerShape(CornerRadius.largeCard),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceColor
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(
                listOf(
                    BorderCard,
                    BorderCard
                )
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (badge.isUnlocked) GreenContainer else BorderCard,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val iconVector = when (badge.icon) {
                        "quiz" -> Icons.Filled.Quiz
                        "book" -> Icons.AutoMirrored.Filled.MenuBook
                        "star" -> Icons.Filled.Stars
                        "shield" -> Icons.Filled.Shield
                        "check_circle" -> Icons.Filled.CheckCircle
                        "menu_book" -> Icons.AutoMirrored.Filled.MenuBook
                        "stars" -> Icons.Filled.Stars
                        "local_fire_department" -> Icons.Filled.LocalFireDepartment
                        "verified" -> Icons.Filled.Verified
                        else -> Icons.Filled.WorkspacePremium
                    }
                    Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        tint = if (badge.isUnlocked) GreenPrimary else TextSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = badge.title,
                    fontSize = AppTextSize.title,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(text = badge.description, fontSize = AppTextSize.body, color = TextSecondary)
                if (badge.isUnlocked) {
                    Text("Desbloqueada · +${badge.xpReward} XP", fontSize = AppTextSize.caption, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
                } else {
                    val progress = (badge.currentCount.toFloat() / badge.requiredCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = GreenPrimary,
                        trackColor = GreenContainer
                    )
                    Text("${badge.currentCount} de ${badge.requiredCount}", fontSize = AppTextSize.caption, color = TextSecondary)
                }
            }
        }
    }
}
