package com.example.clarifica.core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary

@Composable
fun PageHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    headerIllustration: @Composable (() -> Unit)? = null,
    onNotificationClick: () -> Unit = {}
) {
    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        // Background organic waves
        TopBackgroundHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        )

        // Illustration on the top right if provided
        if (headerIllustration != null) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 10.dp, y = 30.dp),
                contentAlignment = Alignment.Center
            ) {
                headerIllustration()
            }
        }

        // Header Content Column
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

                IconButton(onClick = onNotificationClick) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notificações",
                        tint = TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Page Title
            Text(
                text = title,
                fontSize = 35.sp,
                fontWeight = FontWeight.Bold,
                color = GreenPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Page Subtitle
            Text(
                text = subtitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = TextPrimary,
                modifier = Modifier.fillMaxWidth(if (headerIllustration != null) 0.65f else 1f)
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
