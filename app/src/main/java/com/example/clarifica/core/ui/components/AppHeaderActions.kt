package com.example.clarifica.core.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import com.example.clarifica.core.ui.theme.TextPrimary

data class AppHeaderActions(
    val onNotifications: () -> Unit = {},
    val onSettings: () -> Unit = {},
    val unreadCount: Int = 0
)
val LocalAppHeaderActions = staticCompositionLocalOf { AppHeaderActions() }

@Composable
fun HeaderActionButtons() {
    val actions = LocalAppHeaderActions.current
    Row {
        IconButton(onClick = actions.onNotifications) {
            BadgedBox(badge = {
                if (actions.unreadCount > 0) Badge { androidx.compose.material3.Text(if (actions.unreadCount > 99) "99+" else actions.unreadCount.toString()) }
            }) {
                Icon(Icons.Outlined.Notifications, "Notificações", tint = TextPrimary, modifier = Modifier.size(25.dp))
            }
        }
        IconButton(onClick = actions.onSettings) {
            Icon(Icons.Outlined.AccountCircle, "Definições", tint = TextPrimary, modifier = Modifier.size(27.dp))
        }
    }
}
