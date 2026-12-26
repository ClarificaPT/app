package com.example.clarifica.features.notifications.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.*
import java.text.DateFormat
import java.util.Date

@Composable
fun NotificationsScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val entries by NotificationInbox.entries.collectAsState()
    LaunchedEffect(Unit) {
        NotificationInbox.load(context)
        NotificationInbox.markAllRead(context)
    }
    SubpageLayout(title = "Notificações", onBackClick = onBackClick) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Os seus avisos", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            if (entries.isEmpty()) {
                Text("Ainda não tem notificações. Os lembretes de medicação aparecem aqui.", fontSize = 17.sp, color = TextSecondary)
            }
            entries.forEach { entry ->
                Surface(shape = RoundedCornerShape(18.dp), color = ColorWhite) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Outlined.Notifications, null, tint = GreenPrimary)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(entry.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(entry.body, fontSize = 16.sp, color = TextSecondary)
                            Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(entry.timestamp)), fontSize = 14.sp, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

private val ColorWhite = androidx.compose.ui.graphics.Color.White
