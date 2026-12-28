package com.example.clarifica.features.medications.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.*

@Composable
internal fun MedicationSheetLayout(
    title: String,
    subtitle: String,
    step: Int,
    totalSteps: Int,
    onDismiss: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val sheetHeight = minOf(maxHeight * 0.92f, 760.dp)
        val horizontalPadding = if (maxWidth < 380.dp) 16.dp else 24.dp
        Column(
            Modifier
                .fillMaxWidth()
                .height(sheetHeight)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = horizontalPadding)
                .padding(top = 16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(title, fontSize = AppTextSize.heading, lineHeight = AppLineHeight.section, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(subtitle, fontSize = AppTextSize.body, color = TextSecondary)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar", color = GreenPrimary)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                repeat(totalSteps) { index ->
                    val progressColor by animateColorAsState(
                        if (index < step) GreenPrimary else BorderCard,
                        label = "sheet-progress"
                    )
                    Box(
                        Modifier.weight(1f).height(4.dp)
                            .background(progressColor, RoundedCornerShape(50))
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            val scrollState = key(step) { rememberScrollState() }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(Spacing.l),
                content = content
            )
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = BorderCard)
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.m),
                content = actions
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
