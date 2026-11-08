package com.example.clarifica.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.icons.HeartPlusIcon
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.GreenPrimary

@Composable
fun HealthInfoBannerCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(GreenContainer, Color(0xFFD1E8E0))
                )
            )
            .padding(16.dp)
    ) {
        // Decorative background leaf curve on the right
        Canvas(
            modifier = Modifier
                .size(80.dp)
                .align(Alignment.CenterEnd)
                .offset(x = 20.dp)
        ) {
            val leafPath = Path().apply {
                moveTo(size.width, 0f)
                cubicTo(
                    size.width * 0.1f, size.height * 0.3f,
                    size.width * 0.1f, size.height * 0.7f,
                    size.width, size.height
                )
                close()
            }
            drawPath(leafPath, color = Color(0xFFB8DCCF))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Heart icon with green border circle
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .border(2.dp, GreenPrimary, CircleShape)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                HeartPlusIcon(modifier = Modifier.size(28.dp))
            }

            // Vertical divider line
            Box(
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .width(1.dp)
                    .height(48.dp)
                    .background(Color(0xFF9CCFBF))
            )

            // Text Column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "A sua saúde,",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary,
                    lineHeight = 20.sp
                )
                Text(
                    text = "com mais informação.",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Aprenda, previna e cuide melhor de si.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF17353D)
                )
            }
        }
    }
}
