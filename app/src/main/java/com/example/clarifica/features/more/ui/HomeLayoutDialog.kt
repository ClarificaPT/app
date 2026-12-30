package com.example.clarifica.features.more.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.clarifica.core.ui.theme.HomeLayoutSettings

@Composable
fun HomeLayoutDialog(onDismiss: () -> Unit) {
    val settings = HomeLayoutSettings.get(LocalContext.current)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Personalizar início") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Escolha as secções e a sua ordem.")
                settings.order.forEachIndexed { index, id ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = id.name !in settings.hidden, onCheckedChange = { settings.setVisible(id, it) })
                        Text(id.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        IconButton(onClick = { settings.move(id, -1) }, enabled = index > 0) {
                            Icon(Icons.Default.KeyboardArrowUp, "Subir ${id.label}")
                        }
                        IconButton(onClick = { settings.move(id, 1) }, enabled = index < settings.order.lastIndex) {
                            Icon(Icons.Default.KeyboardArrowDown, "Descer ${id.label}")
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Concluir") } },
        dismissButton = { TextButton(onClick = settings::reset) { Text("Repor") } }
    )
}
