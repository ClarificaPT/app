package com.example.clarifica.core.ui.components

import com.example.clarifica.core.ui.theme.CornerRadius
import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.AppLineHeight
import com.example.clarifica.core.ui.theme.AppTextSize
import com.example.clarifica.core.ui.theme.SurfaceColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.icons.HeartPlusIcon
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary

@Composable
fun HealthInfoBannerCard(modifier: Modifier = Modifier, onExplore: (() -> Unit)? = null) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CornerRadius.largeCard),
        color = GreenContainer.copy(alpha = 0.75f),
        border = BorderStroke(1.dp, GreenContainer)
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.m)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.l)
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(CornerRadius.card),
                    color = SurfaceColor
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        HeartPlusIcon(modifier = Modifier.size(26.dp))
                    }
                }
                Text(
                    "A sua saúde, com mais informação.",
                    modifier = Modifier.weight(1f),
                    fontSize = AppTextSize.section,
                    lineHeight = AppLineHeight.title,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary
                )
            }
            Text(
                "Explore conteúdos de saúde e acompanhe a sua medicação e preparação para procedimentos.",
                fontSize = AppTextSize.body,
                lineHeight = AppLineHeight.body,
                color = TextPrimary
            )
            if (onExplore != null) {
                TextButton(onClick = onExplore, contentPadding = PaddingValues(horizontal = 0.dp)) {
                    Text("Explorar conteúdos", fontSize = AppTextSize.body, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
