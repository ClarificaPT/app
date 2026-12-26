package com.example.clarifica.features.medications.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MedicationReminderDialog(
    reminder: DueMedicationReminder,
    onRegister: () -> Unit,
    onDismiss: () -> Unit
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
        Surface(modifier = Modifier.fillMaxSize(), color = Color.White, contentColor = TextPrimary) {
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
                        fontSize = 17.sp,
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
                        fontSize = 30.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    if (reminder.scheduledAtMillis > 0L) {
                        ScheduledTimeClock(reminder.scheduledAtMillis)
                        Spacer(Modifier.height(12.dp))
                        Surface(shape = CircleShape, color = GreenContainer.copy(alpha = 0.6f)) {
                            Text(
                                reminderTimingText(reminder.scheduledAtMillis - now),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GreenPrimary
                            )
                        }
                    } else {
                        Text("Hora prevista indisponível", fontSize = 16.sp, color = TextSecondary)
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(
                        reminder.name,
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    if (reminder.dose.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Dose: ${reminder.dose}",
                            fontSize = 18.sp,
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
                    Button(
                        onClick = onRegister,
                        modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().heightIn(min = 56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.White)
                    ) {
                        Text("Ver e registar toma", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Agora não", fontSize = 16.sp, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduledTimeClock(scheduledAt: Long) {
    val time = remember(scheduledAt) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(scheduledAt)) }
    val minute = remember(time) { time.substringAfter(':').toIntOrNull() ?: 0 }
    Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            val radius = size.minDimension / 2 - stroke / 2
            drawCircle(GreenContainer, radius = radius, style = Stroke(stroke))
            if (minute > 0) {
                drawArc(
                    color = GreenPrimary,
                    startAngle = -90f,
                    sweepAngle = minute * 6f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
            val angle = Math.toRadians(minute * 6.0 - 90.0)
            drawCircle(
                color = GreenPrimary,
                radius = 5.dp.toPx(),
                center = Offset(
                    center.x + radius * cos(angle).toFloat(),
                    center.y + radius * sin(angle).toFloat()
                )
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Hora prevista", fontSize = 14.sp, color = TextSecondary)
            Text(time, fontSize = 38.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
        }
    }
}

private fun reminderTimingText(remainingMillis: Long): String {
    val seconds = kotlin.math.abs(remainingMillis) / 1000
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val remainder = seconds % 60
    val duration = if (hours > 0) {
        String.format(Locale.getDefault(), "%dh %02dmin", hours, minutes)
    } else {
        String.format(Locale.getDefault(), "%02d:%02d", minutes, remainder)
    }
    return when {
        seconds == 0L -> "Na hora prevista"
        remainingMillis > 0 -> "Faltam $duration"
        else -> "Há $duration"
    }
}

@Preview(showBackground = true)
@Composable
private fun MedicationReminderDialogPreview() {
    ClarificaTheme {
        MedicationReminderDialog(
            reminder = DueMedicationReminder("preview", "Medicamento", "1 comprimido", System.currentTimeMillis()),
            onRegister = {},
            onDismiss = {}
        )
    }
}
