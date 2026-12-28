package com.example.clarifica.core.ui.components

import com.example.clarifica.core.ui.theme.CornerRadius
import com.example.clarifica.core.ui.theme.AppLineHeight
import com.example.clarifica.core.ui.theme.AppTextSize
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.SurfaceColor
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.BorderCard
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary

@Composable
fun ShortcutCard(
    title: String,
    subtitle: String,
    iconContent: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .pressFeedback(onClick = onClick)
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(CornerRadius.largeCard),
                spotColor = Color(0x1F243040)
            ),
        shape = RoundedCornerShape(CornerRadius.largeCard),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(listOf(BorderCard, BorderCard))
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Circle icon container
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(GreenContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    iconContent()
                }

                // Chevron Right
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = "Abrir atalho",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                fontSize = AppTextSize.title,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                lineHeight = AppLineHeight.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                fontSize = AppTextSize.caption,
                fontWeight = FontWeight.Normal,
                color = TextSecondary,
                lineHeight = AppLineHeight.caption,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
