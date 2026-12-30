package com.example.clarifica.features.learn.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.learn.data.Quiz
import com.example.clarifica.features.learn.data.SectionItem

val LocalComfortableReading = staticCompositionLocalOf { false }

@Composable
fun ContentModuleCard(heading: String, body: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (heading.isNotBlank()) {
            Text(
                text = heading,
                fontSize = AppTextSize.section,
                fontWeight = FontWeight.Bold,
                color = GreenPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        Text(
            text = body,
            fontSize = if (LocalComfortableReading.current) AppTextSize.section else AppTextSize.title,
            color = TextPrimary,
            lineHeight = if (LocalComfortableReading.current) AppTextSize.section * 1.65f else AppLineHeight.body
        )
    }
}

@Composable
fun ClinicalAlertsCard(alerts: List<String>) {
    Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = StatusError,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Alerta Clínico Importante",
                    fontSize = AppTextSize.body,
                    fontWeight = FontWeight.Bold,
                    color = StatusError
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            alerts.forEach { alert ->
                Text(
                    text = "• $alert",
                    fontSize = AppTextSize.caption,
                    color = TextPrimary,
                    lineHeight = AppLineHeight.caption
                )
            }
    }
}

@Composable
fun ChecklistCard(
    title: String = "Lista de Verificação Prática",
    items: List<String>,
    checkedItems: Map<String, Boolean> = emptyMap(),
    onCheckedChange: (String, Boolean) -> Unit = { _, _ -> }
) {
    Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Checklist,
                    contentDescription = null,
                    tint = GreenPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = AppTextSize.title,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            items.forEachIndexed { index, item ->
                val itemId = "legacy-checklist-$index"
                val checked = checkedItems[itemId] ?: false
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCheckedChange(itemId, !checked) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onCheckedChange(itemId, it) },
                        colors = CheckboxDefaults.colors(checkedColor = GreenPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item,
                        fontSize = AppTextSize.title,
                        color = if (checked) TextSecondary else TextPrimary
                    )
                }
            }
    }
}

@Composable
internal fun ChecklistSectionCard(
    title: String,
    sectionId: String,
    items: List<SectionItem>,
    checkedItems: Map<String, Boolean>,
    onCheckedChange: (String, Boolean) -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Checklist, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
                Text(title, fontSize = AppTextSize.section, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
            Spacer(Modifier.height(12.dp))
            items.forEachIndexed { index, item ->
                val itemId = checklistItemProgressId(sectionId, item, index)
                val checked = checkedItems[itemId] ?: item.isChecked
                val primaryText = firstAvailableText(item.title, item.text, item.description)
                val supportingText = item.description.takeIf { it.isNotBlank() && it != primaryText }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(itemId, !checked) }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onCheckedChange(itemId, it) },
                        colors = CheckboxDefaults.colors(checkedColor = GreenPrimary),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f).padding(top = 10.dp)) {
                        Text(primaryText, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary, lineHeight = AppLineHeight.body)
                        supportingText?.let {
                            Spacer(Modifier.height(3.dp))
                            Text(it, fontSize = AppTextSize.body, color = TextSecondary, lineHeight = AppLineHeight.title)
                        }
                    }
                }
            }
    }
}
