package com.example.clarifica.features.medications.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.medications.data.Medication
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Returns the next planned dose using the same schedule as the reminder. */
internal fun nextScheduledMedicationDose(medication: Medication, after: Long): Pair<Long, String>? =
    scheduledDoseTimes(medication, after, 0..7)
        .filter { it.first > after }
        .minByOrNull { it.first }

private fun scheduledDoseTimes(
    medication: Medication,
    reference: Long,
    offsets: IntRange
): Sequence<Pair<Long, String>> = sequence {
    for (dayOffset in offsets) {
        val date = Calendar.getInstance().apply {
            timeInMillis = reference
            add(Calendar.DAY_OF_YEAR, dayOffset)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val isoDay = ((date.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
        for (day in medication.scheduleDays) {
            if (day.dayOfWeek != 0 && day.dayOfWeek != isoDay) continue
            for (dose in day.doses) {
                val parts = dose.time.split(":")
                val hour = parts.getOrNull(0)?.toIntOrNull() ?: continue
                val minute = parts.getOrNull(1)?.toIntOrNull() ?: continue
                if (parts.size != 2 || hour !in 0..23 || minute !in 0..59) continue
                val time = (date.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                }.timeInMillis
                yield(time to "${dose.amount} ${dose.unit}")
            }
        }
    }
}

@Composable
internal fun NextMedicationDoseCard(medication: Medication, modifier: Modifier = Modifier) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val currentMinute = now / 60_000L
    val next = remember(medication, currentMinute) { nextScheduledMedicationDose(medication, now) }
    val previous = remember(medication, currentMinute) {
        scheduledDoseTimes(medication, now, -7..0)
            .filter { it.first <= now }
            .maxOfOrNull { it.first }
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CornerRadius.largeCard),
        color = SurfaceColor,
        border = BorderStroke(1.dp, BorderCard)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.m)
        ) {
            Text("Próxima toma", fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            if (next != null) {
                val remainingMillis = (next.first - now).coerceAtLeast(0L)
                val interval = previous?.let { next.first - it }
                val progress = if (interval != null && interval > 0) {
                    (remainingMillis.toDouble() / interval).toFloat().coerceIn(0f, 1f)
                } else 1f
                val remainingMinutes = (remainingMillis + 59_999L) / 60_000L
                val hours = remainingMinutes / 60
                val minutes = remainingMinutes % 60
                val remaining = if (hours > 0) "${hours} h ${minutes} min" else "${minutes} min"
                CircularDoseTimer(progress = progress, remaining = remaining)
                Text(
                    "${scheduledDoseDay(next.first, now)} às ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(next.first))}",
                    fontSize = AppTextSize.title,
                    fontWeight = FontWeight.SemiBold,
                    color = GreenPrimary,
                    textAlign = TextAlign.Center
                )
                Text(next.second, fontSize = AppTextSize.body, color = TextSecondary, textAlign = TextAlign.Center)
            } else {
                Text("Sem horário definido", fontSize = AppTextSize.body, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun CircularDoseTimer(progress: Float, remaining: String) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "dose_timer_progress"
    )
    Box(Modifier.size(184.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            val radius = size.minDimension / 2 - stroke / 2
            drawCircle(GreenContainer.copy(alpha = 0.6f), radius = radius, style = Stroke(stroke))
            if (animatedProgress > 0f) {
                drawArc(
                    color = GreenPrimary,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset((size.width - radius * 2) / 2, (size.height - radius * 2) / 2),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                remaining,
                fontSize = AppTextSize.heading,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text("restantes", fontSize = AppTextSize.body, color = TextSecondary)
        }
    }
}

private fun scheduledDoseDay(time: Long, now: Long): String {
    val today = Calendar.getInstance().apply { timeInMillis = now }
    val tomorrow = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
    val scheduled = Calendar.getInstance().apply { timeInMillis = time }
    fun sameDay(first: Calendar, second: Calendar) =
        first.get(Calendar.YEAR) == second.get(Calendar.YEAR) &&
            first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR)
    return when {
        sameDay(scheduled, today) -> "Hoje"
        sameDay(scheduled, tomorrow) -> "Amanhã"
        else -> SimpleDateFormat("EEEE", Locale.forLanguageTag("pt-PT")).format(Date(time)).replaceFirstChar { it.uppercase() }
    }
}
