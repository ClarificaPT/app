package com.example.clarifica.features.notifications.ui

import androidx.compose.foundation.BorderStroke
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
import com.example.clarifica.core.ui.components.EmptyStatePanel
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.*
import java.text.DateFormat
import java.util.Date
import java.util.Calendar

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
            verticalArrangement = Arrangement.spacedBy(Spacing.l)
        ) {
            Text("Os seus avisos", fontSize = AppTextSize.heading, fontWeight = FontWeight.Bold, color = TextPrimary)
            if (entries.isEmpty()) {
                EmptyStatePanel(
                    Icons.Outlined.Notifications,
                    "Sem notificações",
                    "Os lembretes de medicação aparecem aqui."
                )
            } else {
                val grouped = entries.sortedByDescending { it.timestamp }.groupBy { notificationDay(it.timestamp) }
                grouped.forEach { (day, notifications) ->
                    Text(day, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    notifications.forEach { entry ->
                        Surface(
                            shape = RoundedCornerShape(CornerRadius.largeCard),
                            color = SurfaceColor,
                            border = BorderStroke(1.dp, BorderCard)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                                Surface(shape = RoundedCornerShape(CornerRadius.input), color = GreenContainer) {
                                    Icon(Icons.Outlined.Notifications, null, tint = GreenPrimary, modifier = Modifier.padding(10.dp).size(22.dp))
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                    Text(entry.title, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                    Text(entry.body, fontSize = AppTextSize.body, color = TextSecondary)
                                    Text(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(entry.timestamp)), fontSize = AppTextSize.caption, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


private fun notificationDay(timestamp: Long): String {
    fun dayStart(time: Long) = Calendar.getInstance().apply {
        timeInMillis = time
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val today = dayStart(System.currentTimeMillis())
    val yesterday = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when (dayStart(timestamp).timeInMillis) {
        today.timeInMillis -> "Hoje"
        yesterday.timeInMillis -> "Ontem"
        else -> DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(timestamp))
    }
}
