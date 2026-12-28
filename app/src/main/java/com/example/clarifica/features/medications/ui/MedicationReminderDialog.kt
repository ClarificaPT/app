package com.example.clarifica.features.medications.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.clarifica.core.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MedicationReminderDialog(
    reminder: DueMedicationReminder,
    onTaken: () -> Unit,
    onNotTaken: () -> Unit,
    onDismiss: () -> Unit,
    isSaving: Boolean = false,
    errorMessage: String? = null
) {
    var now by remember(reminder) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(reminder) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = SurfaceColor, contentColor = TextPrimary) {
            Column(
                Modifier.fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 24.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Lembrete de medicação",
                        modifier = Modifier.weight(1f),
                        fontSize = AppTextSize.title,
                        fontWeight = FontWeight.SemiBold,
                        color = GreenPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Fechar lembrete", tint = TextSecondary)
                    }
                }
                HorizontalDivider(color = BorderCard)
                Column(
                    Modifier.weight(1f).fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Hora de tomar",
                        fontSize = AppTextSize.display,
                        lineHeight = AppLineHeight.hero,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    if (reminder.scheduledAtMillis > 0L) {
                        ScheduledTimeClock(reminder.scheduledAtMillis, now)
                    } else {
                        Text("Hora prevista indisponível", fontSize = AppTextSize.body, color = TextSecondary)
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(
                        reminder.name,
                        fontSize = AppTextSize.heading,
                        lineHeight = AppLineHeight.section,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    if (reminder.dose.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Dose: ${reminder.dose}",
                            fontSize = AppTextSize.title,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                HorizontalDivider(color = BorderCard)
                Column(
                    Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (errorMessage != null) {
                        Text(
                            errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = AppTextSize.body,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                    Row(
                        Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.m)
                    ) {
                        ReminderStatusButton(
                            label = "Tomei",
                            icon = Icons.Filled.ThumbUp,
                            background = StatusSuccessContainer,
                            foreground = OnStatusSuccessContainer,
                            enabled = !isSaving,
                            modifier = Modifier.weight(1f),
                            onClick = onTaken
                        )
                        ReminderStatusButton(
                            label = "Não tomei",
                            icon = Icons.Filled.ThumbDown,
                            background = StatusErrorContainer,
                            foreground = OnStatusErrorContainer,
                            enabled = !isSaving,
                            modifier = Modifier.weight(1f),
                            onClick = onNotTaken
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderStatusButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    background: Color,
    foreground: Color,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 60.dp),
        shape = RoundedCornerShape(CornerRadius.largeCard),
        colors = ButtonDefaults.buttonColors(containerColor = background, contentColor = foreground),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ScheduledTimeClock(scheduledAt: Long, now: Long) {
    val time = remember(scheduledAt) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(scheduledAt))
    }
    val remaining = scheduledAt - now
    val isUpcoming = remaining > 0L
    val seconds = if (isUpcoming) (remaining + 999L) / 1000L else (now - scheduledAt) / 1000L
    // The ring shows the seconds within the current minute.
    val secondInMinute = seconds % 60
    val progress = when {
        seconds == 0L -> 0f
        isUpcoming && secondInMinute == 0L -> 1f
        else -> secondInMinute / 60f
    }
    val duration = if (seconds >= 3600) {
        String.format(Locale.getDefault(), "%d:%02d:%02d", seconds / 3600, (seconds / 60) % 60, seconds % 60)
    } else {
        String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 8.dp.toPx()
                val diameter = size.minDimension - stroke
                val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
                drawCircle(GreenContainer, radius = diameter / 2, style = Stroke(stroke))
                if (progress > 0f) {
                    drawArc(
                        color = GreenPrimary,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (isUpcoming) "Faltam" else "Tempo decorrido",
                    fontSize = AppTextSize.caption,
                    color = TextSecondary
                )
                Text(duration, fontSize = AppTextSize.hero, fontWeight = FontWeight.Bold, color = GreenPrimary)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Hora prevista · $time",
            fontSize = AppTextSize.body,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MedicationReminderDialogPreview() {
    ClarificaTheme {
        MedicationReminderDialog(
            reminder = DueMedicationReminder("preview", "Medicamento", "1 comprimido", System.currentTimeMillis()),
            onTaken = {},
            onNotTaken = {},
            onDismiss = {}
        )
    }
}
