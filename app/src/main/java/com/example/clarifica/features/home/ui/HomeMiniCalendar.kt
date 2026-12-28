package com.example.clarifica.features.home.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.features.procedures.data.ProcedureChecklistInstance
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
internal fun HomeMiniCalendar(
    medications: List<Medication>,
    procedures: List<ProcedureChecklistInstance>,
    now: Long
) {
    val today = calendarDay(now)
    var selectedDay by rememberSaveable { mutableLongStateOf(today) }
    val weekStart = calendarWeekStart(selectedDay)
    val days = (0..6).map { offset -> shiftCalendarDay(weekStart, offset) }
    fun doseCount(day: Long): Int {
        val weekday = ((Calendar.getInstance().apply { timeInMillis = day }.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
        return medications.sumOf { medication ->
            medication.scheduleDays.filter {
                it.dayOfWeek == if (medication.scheduleEveryDay) 0 else weekday
            }.sumOf { it.doses.size }
        }
    }
    fun procedureCount(day: Long) = procedures.count {
        it.procedureDateMillis > 0 && calendarDay(it.procedureDateMillis) == day
    }
    val locale = Locale.forLanguageTag("pt-PT")
    val month = SimpleDateFormat("MMMM yyyy", locale).format(Date(selectedDay)).replaceFirstChar { it.uppercase() }
    val selectedDoses = doseCount(selectedDay)
    val selectedProcedures = procedureCount(selectedDay)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CornerRadius.largeCard),
        color = SurfaceColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderCard)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("O meu calendário", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(month, fontSize = AppTextSize.body, color = TextSecondary)
                }
                IconButton(onClick = { selectedDay = shiftCalendarDay(selectedDay, -7) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Semana anterior", tint = GreenPrimary)
                }
                IconButton(onClick = { selectedDay = shiftCalendarDay(selectedDay, 7) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Semana seguinte", tint = GreenPrimary)
                }
            }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val minimumCellWidth = if (LocalDensity.current.fontScale > 1.4f) 48.dp else 32.dp
                val cellWidth = maxOf(minimumCellWidth, (maxWidth - 24.dp) / 7)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                days.forEach { day ->
                    val isSelected = day == selectedDay
                    val requester = remember { BringIntoViewRequester() }
                    LaunchedEffect(isSelected) { if (isSelected) requester.bringIntoView() }
                    val hasEvents = doseCount(day) > 0 || procedureCount(day) > 0
                    val dayBackground by animateColorAsState(
                        if (isSelected) GreenPrimary else Color.Transparent,
                        animationSpec = tween(180),
                        label = "calendar-selection"
                    )
                    val weekday = SimpleDateFormat("EEE", locale).format(Date(day)).first().uppercaseChar().toString()
                    val number = SimpleDateFormat("d", locale).format(Date(day))
                    val fullDate = SimpleDateFormat("EEEE, d 'de' MMMM", locale).format(Date(day))
                    Column(
                        Modifier.width(cellWidth)
                            .bringIntoViewRequester(requester)
                            .background(dayBackground, RoundedCornerShape(CornerRadius.card))
                            .semantics {
                                selected = isSelected
                                contentDescription = fullDate
                            }
                            .clickable { selectedDay = day }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(weekday, fontSize = AppTextSize.caption, color = if (isSelected) OnGreenPrimary else TextSecondary)
                        Text(number, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = if (isSelected) OnGreenPrimary else TextPrimary)
                        Box(
                            Modifier.size(5.dp).background(
                                if (hasEvents) (if (isSelected) OnGreenPrimary else GreenPrimary) else Color.Transparent,
                                CircleShape
                            )
                        )
                    }
                }
            }
                }
            HorizontalDivider(color = BorderCard)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    val dayLabel = if (selectedDay == today) "Hoje" else SimpleDateFormat("d 'de' MMMM", locale).format(Date(selectedDay))
                    Text(dayLabel, fontSize = AppTextSize.body, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(
                        "${countLabel(selectedDoses, "toma", "tomas")} · ${countLabel(selectedProcedures, "procedimento", "procedimentos")}",
                        fontSize = AppTextSize.body,
                        color = TextSecondary
                    )
                }
                if (selectedDay != today) {
                    TextButton(onClick = { selectedDay = today }) { Text("Hoje", color = GreenPrimary) }
                }
            }
        }
    }
}

private fun countLabel(count: Int, singular: String, plural: String) = "$count ${if (count == 1) singular else plural}"

private fun calendarDay(time: Long): Long = Calendar.getInstance().apply {
    timeInMillis = time
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun shiftCalendarDay(time: Long, days: Int): Long = Calendar.getInstance().apply {
    timeInMillis = time
    add(Calendar.DAY_OF_YEAR, days)
}.timeInMillis

private fun calendarWeekStart(time: Long): Long {
    val calendar = Calendar.getInstance().apply { timeInMillis = calendarDay(time) }
    val offset = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
    return shiftCalendarDay(calendar.timeInMillis, -offset)
}
