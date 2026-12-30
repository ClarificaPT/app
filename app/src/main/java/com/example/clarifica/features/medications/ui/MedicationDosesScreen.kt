package com.example.clarifica.features.medications.ui

import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarResult
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch

import com.example.clarifica.core.ui.theme.CornerRadius
import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.AppTextSize
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.BorderCard
import com.example.clarifica.core.ui.theme.OnGreenPrimary
import com.example.clarifica.core.ui.theme.SurfaceColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.launch
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.BackgroundScreen
import com.example.clarifica.core.ui.theme.GreenAccent
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.features.medications.data.MedicationDoseLog
import com.example.clarifica.features.medications.data.MedicationDoseSchedule
import com.example.clarifica.features.medications.data.MedicationDoseStatus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val DoseProgressGreen get() = GreenAccent
private val DoseCardColor get() = GreenContainer.copy(alpha = 0.55f)
private val DosePendingColor get() = BorderCard

private data class ScheduledDoseEntry(
    val medication: Medication,
    val dose: MedicationDoseSchedule,
    val doseIndex: Int,
    val dateKey: String,
    val log: MedicationDoseLog?
)

private data class DoseCalendarDay(
    val dayMillis: Long,
    val dateKey: String,
    val initial: String,
    val dayNumber: String,
    val progress: Float,
    val isToday: Boolean
)

@Composable
fun MedicationDosesScreen(
    viewModel: MedicationsViewModel,
    onBackClick: () -> Unit
) {
    val snackbars = remember { SnackbarHostState() }
    val feedbackScope = rememberCoroutineScope()
    val todayMillis = remember { startOfLocalDay(System.currentTimeMillis()) }
    val firstMedicationDay = viewModel.savedMedications
        .map { medication -> medication.savedAtMillis.takeIf { it > 0L }?.let(::startOfLocalDay) ?: todayMillis }
        .minOrNull() ?: todayMillis
    val visibleStartDay = minOf(firstMedicationDay, addDays(todayMillis, -30))
    val endDay = remember(todayMillis) { addDays(todayMillis, 7) }
    val dateKeys = remember(visibleStartDay, endDay) {
        generateSequence(visibleStartDay) { current ->
            if (current < endDay) addDays(current, 1) else null
        }.takeWhile { it <= endDay }.map(::dateKey).toList()
    }
    val rangeStartKey = dateKeys.firstOrNull() ?: dateKey(todayMillis)
    val rangeEndKey = dateKeys.lastOrNull() ?: dateKey(todayMillis)
    var selectedDayMillis by rememberSaveable { mutableLongStateOf(todayMillis) }
    var selectedDose by remember { mutableStateOf<ScheduledDoseEntry?>(null) }

    LaunchedEffect(rangeStartKey, rangeEndKey) {
        viewModel.observeMedicationDoseLogs(rangeStartKey, rangeEndKey)
    }

    val days = remember(visibleStartDay, endDay, viewModel.savedMedications, viewModel.medicationDoseLogs) {
        generateSequence(visibleStartDay) { current ->
            if (current < endDay) addDays(current, 1) else null
        }.takeWhile { it <= endDay }.map { dayMillis ->
            val key = dateKey(dayMillis)
            val dueEntries = scheduledEntriesForDay(viewModel.savedMedications, dayMillis)
            val logs = viewModel.medicationDoseLogs.filter { it.dateKey == key }.associateBy { it.id }
            val medicationGroups = dueEntries.groupBy { it.first.slug }
            val completedMedicationCount = medicationGroups.values.count { medicationDoses ->
                medicationDoses.all { due ->
                    logs[doseLogId(key, due.first.slug, due.second.time, due.third)]?.status == MedicationDoseStatus.TAKEN
                }
            }
            DoseCalendarDay(
                dayMillis = dayMillis,
                dateKey = key,
                initial = weekdayInitial(dayMillis),
                dayNumber = dayNumber(dayMillis),
                progress = if (medicationGroups.isEmpty()) 0f else completedMedicationCount.toFloat() / medicationGroups.size,
                isToday = key == dateKey(todayMillis)
            )
        }.toList()
    }
    val todayIndex = days.indexOfFirst { it.isToday }.coerceAtLeast(0)
    val dayListState = rememberLazyListState()
    val scrollScope = rememberCoroutineScope()

    val selectedDateKey = dateKey(selectedDayMillis)
    val selectedDayIsFuture = selectedDayMillis > todayMillis
    val selectedLogs = viewModel.medicationDoseLogs.filter { it.dateKey == selectedDateKey }.associateBy { it.id }
    val selectedEntries = viewModel.savedMedications.flatMap { medication ->
        scheduledEntriesForDay(listOf(medication), selectedDayMillis).map { (_, dose, doseIndex) ->
            ScheduledDoseEntry(
                medication = medication,
                dose = dose,
                doseIndex = doseIndex,
                dateKey = selectedDateKey,
                log = selectedLogs[doseLogId(selectedDateKey, medication.slug, dose.time, doseIndex)]
            )
        }
    }.sortedWith(compareBy<ScheduledDoseEntry> { it.dose.time }.thenBy { it.medication.savedOrder })

    SubpageLayout(title = "Tomas", onBackClick = onBackClick, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
        SnackbarHost(snackbars, modifier = Modifier.align(Alignment.BottomCenter).zIndex(2f))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dateHeading(selectedDayMillis, selectedDateKey == dateKey(todayMillis)),
                    fontSize = AppTextSize.heading,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text("▼", fontSize = AppTextSize.body, color = TextSecondary)
            }
            Spacer(Modifier.height(10.dp))
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val itemWidth = 54.dp
                val centerPadding = ((maxWidth - itemWidth) / 2).coerceAtLeast(0.dp)
                val centerPaddingPx = with(LocalDensity.current) { centerPadding.roundToPx() }
                val snapBehavior = rememberSnapFlingBehavior(
                    lazyListState = dayListState,
                    snapPosition = SnapPosition.Center
                )

                LaunchedEffect(todayIndex, days.size, centerPaddingPx) {
                    if (days.isNotEmpty()) {
                        // Symmetric content padding makes scrollOffset=0 center the target item.
                        dayListState.scrollToItem(todayIndex)
                        selectedDayMillis = days[todayIndex].dayMillis
                    }
                }
                LaunchedEffect(dayListState, days) {
                    snapshotFlow {
                        val layout = dayListState.layoutInfo
                        val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
                        layout.visibleItemsInfo.minByOrNull { item ->
                            abs(item.offset + item.size / 2 - viewportCenter)
                        }?.index
                    }.collect { centeredIndex ->
                        centeredIndex?.let { index ->
                            days.getOrNull(index)?.let { selectedDayMillis = it.dayMillis }
                        }
                    }
                }

                LazyRow(
                    state = dayListState,
                    flingBehavior = snapBehavior,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                    contentPadding = PaddingValues(horizontal = centerPadding)
                ) {
                    itemsIndexed(days, key = { _, day -> day.dateKey }) { index, day ->
                        DoseCalendarDayItem(
                            day = day,
                            selected = day.dateKey == selectedDateKey,
                            onClick = { scrollScope.launch { dayListState.animateScrollToItem(index) } }
                        )
                    }
                }
            }

            Spacer(Modifier.height(26.dp))
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing.m)
            ) {
                val takenCount = selectedEntries.count { it.log?.status == MedicationDoseStatus.TAKEN }
                val skippedCount = selectedEntries.count { it.log?.status == MedicationDoseStatus.SKIPPED }
                if (selectedEntries.isNotEmpty() && !selectedDayIsFuture) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(CornerRadius.largeCard),
                        color = com.example.clarifica.core.ui.theme.GreenContainer.copy(alpha = 0.6f)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                            Text("Resumo do dia", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("$takenCount de ${selectedEntries.size} tomas registadas como tomadas", fontSize = AppTextSize.body, color = TextSecondary)
                            LinearProgressIndicator(
                                progress = { takenCount.toFloat() / selectedEntries.size },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = GreenPrimary
                            )
                            if (skippedCount > 0) Text("$skippedCount não tomada(s)", fontSize = AppTextSize.body, color = TextSecondary)
                        }
                    }
                }
                Text("Tomas programadas", fontSize = AppTextSize.heading, fontWeight = FontWeight.Bold, color = TextPrimary)
                if (selectedEntries.isEmpty()) {
                    Text(
                        "Não há tomas planeadas para este dia.",
                        modifier = Modifier.padding(vertical = 12.dp),
                        fontSize = AppTextSize.title,
                        color = TextSecondary
                    )
                } else {
                    selectedEntries.groupBy { it.dose.time }.toSortedMap().forEach { (time, entries) ->
                        DoseTimeCard(
                            time = time,
                            entries = entries,
                            allowRegistration = !selectedDayIsFuture,
                            onClick = { selectedDose = it }
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    selectedDose?.let { entry ->
        MedicationDoseActionSheet(
            entry = entry,
            selectedDayMillis = selectedDayMillis,
            onDismiss = { selectedDose = null },
            onStatusSelected = { status ->
                viewModel.saveDoseStatus(
                    medicationSlug = entry.medication.slug,
                    dateKey = entry.dateKey,
                    doseTime = entry.dose.time,
                    doseIndex = entry.doseIndex,
                    status = status
                ) { saved ->
                    feedbackScope.launch {
                        if (saved) {
                            val id = doseLogId(entry.dateKey, entry.medication.slug, entry.dose.time, entry.doseIndex)
                            val updatedAt = viewModel.medicationDoseLogs.firstOrNull { it.id == id }?.updatedAtMillis
                            val result = snackbars.showSnackbar("Toma registada", actionLabel = "Desfazer")
                            if (result == SnackbarResult.ActionPerformed) {
                                if (updatedAt != null) viewModel.undoDoseStatus(id, entry.log, updatedAt) { undone ->
                                    if (!undone) feedbackScope.launch { snackbars.showSnackbar("Não foi possível desfazer.") }
                                }
                            }
                        } else snackbars.showSnackbar("Não foi possível guardar a toma.")
                    }
                }
                selectedDose = null
            }
        )
    }
}

@Composable
private fun DoseCalendarDayItem(day: DoseCalendarDay, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(54.dp)
            .semantics {
                this.selected = selected
                contentDescription = dateHeading(day.dayMillis, day.isToday)
            }
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            if (selected) Surface(shape = CircleShape, color = SurfaceColor, modifier = Modifier.fillMaxSize()) { }
            Text(
                text = day.initial,
                color = if (selected) TextPrimary else TextSecondary,
                fontSize = AppTextSize.body,
                fontWeight = FontWeight.Bold
            )
        }
        Text(day.dayNumber, fontSize = AppTextSize.caption, color = if (selected) TextPrimary else TextSecondary)
        Canvas(Modifier.size(48.dp)) {
            drawCircle(color = DosePendingColor)
            if (day.progress > 0f) {
                drawArc(
                    color = DoseProgressGreen,
                    startAngle = -90f,
                    sweepAngle = 360f * day.progress.coerceIn(0f, 1f),
                    useCenter = true
                )
            }
        }
    }
}

@Composable
private fun DoseTimeCard(
    time: String,
    entries: List<ScheduledDoseEntry>,
    allowRegistration: Boolean,
    onClick: (ScheduledDoseEntry) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CornerRadius.largeCard),
        color = DoseCardColor
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text(time, fontSize = AppTextSize.section, fontWeight = FontWeight.Bold, color = TextPrimary)
            entries.forEachIndexed { index, entry ->
                if (index > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = BorderCard.copy(alpha = 0.8f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (allowRegistration) Modifier.clickable { onClick(entry) } else Modifier)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = medicationColor(entry.medication.iconBackgroundHex, GreenPrimary),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = medicationIcon(entry.medication.iconKey),
                                contentDescription = null,
                                tint = medicationColor(entry.medication.iconTintHex, Color.White),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp, end = 8.dp)) {
                        Text(
                            entry.medication.displayName.ifBlank { entry.medication.name },
                            fontSize = AppTextSize.title,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            "${entry.dose.amount} ${entry.dose.unit}",
                            fontSize = AppTextSize.body,
                            color = TextSecondary
                        )
                        entry.log?.let { log ->
                            val statusLine = when (log.status) {
                                MedicationDoseStatus.TAKEN -> "Tomada às ${formatTime(log.takenAtMillis)}"
                                MedicationDoseStatus.SKIPPED -> "Ignorada"
                                else -> ""
                            }
                            if (statusLine.isNotBlank()) {
                                Text(statusLine, fontSize = AppTextSize.caption, fontWeight = FontWeight.SemiBold, color = DoseProgressGreen)
                            }
                        }
                    }
                    if (entry.log?.status == MedicationDoseStatus.TAKEN) {
                        Icon(Icons.Filled.Check, contentDescription = "Tomada", tint = DoseProgressGreen, modifier = Modifier.size(28.dp))
                    } else if (entry.log?.status == MedicationDoseStatus.SKIPPED) {
                        Icon(Icons.Filled.Close, contentDescription = "Ignorada", tint = TextSecondary, modifier = Modifier.size(28.dp))
                    } else if (allowRegistration) {
                        Icon(Icons.Filled.Add, contentDescription = "Registar toma", tint = DoseProgressGreen, modifier = Modifier.size(30.dp))
                    } else {
                        Text("Futura", fontSize = AppTextSize.caption, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MedicationDoseActionSheet(
    entry: ScheduledDoseEntry,
    selectedDayMillis: Long,
    onDismiss: () -> Unit,
    onStatusSelected: (String) -> Unit
) {
    ModalBottomSheet(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        onDismissRequest = onDismiss,
        sheetGesturesEnabled = false,
        dragHandle = null,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetMaxWidth = 640.dp,
        containerColor = SurfaceColor
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = Spacing.xl)
                .padding(top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(dateHeading(selectedDayMillis, selectedDayMillis == startOfLocalDay(System.currentTimeMillis())), fontSize = AppTextSize.title, color = TextSecondary)
            Text("${entry.dose.time} · ${entry.medication.displayName.ifBlank { entry.medication.name }}", fontSize = AppTextSize.heading, fontWeight = FontWeight.Bold, color = TextPrimary, textAlign = TextAlign.Center)
            Text("${entry.dose.amount} ${entry.dose.unit}", fontSize = AppTextSize.title, color = TextSecondary)
            entry.log?.let { log ->
                when (log.status) {
                    MedicationDoseStatus.TAKEN -> Text("Tomada às ${formatTime(log.takenAtMillis)}", fontSize = AppTextSize.body, fontWeight = FontWeight.SemiBold, color = DoseProgressGreen)
                    MedicationDoseStatus.SKIPPED -> Text("Esta toma foi marcada como ignorada.", fontSize = AppTextSize.body, color = TextSecondary)
                    else -> Unit
                }
            }
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { onStatusSelected(MedicationDoseStatus.TAKEN) },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(CornerRadius.card),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = OnGreenPrimary)
            ) {
                Text("Tomada", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { onStatusSelected(MedicationDoseStatus.SKIPPED) },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(CornerRadius.card)
            ) {
                Text("Ignorada", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        }
    }
}

private fun scheduledEntriesForDay(
    medications: List<Medication>,
    dayMillis: Long
): List<Triple<Medication, MedicationDoseSchedule, Int>> {
    val isoDay = ((calendarAt(dayMillis).get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
    val dateStart = startOfLocalDay(dayMillis)
    return medications.flatMap { medication ->
        val medicationStart = medication.savedAtMillis.takeIf { it > 0L }?.let(::startOfLocalDay)
        if (medicationStart != null && dateStart < medicationStart) return@flatMap emptyList()
        val daySchedule = if (medication.scheduleEveryDay) {
            medication.scheduleDays.firstOrNull { it.dayOfWeek == 0 }
        } else {
            medication.scheduleDays.firstOrNull { it.dayOfWeek == isoDay }
        }
        daySchedule?.doses.orEmpty().mapIndexed { index, dose -> Triple(medication, dose, index) }
    }
}

private fun doseLogId(dateKey: String, slug: String, time: String, index: Int): String =
    "${dateKey}_${slug}_${time.replace(":", "")}_$index"

private fun dateKey(timeMillis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timeMillis))

private fun startOfLocalDay(timeMillis: Long): Long = Calendar.getInstance().apply {
    timeInMillis = timeMillis
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun addDays(timeMillis: Long, days: Int): Long = Calendar.getInstance().apply {
    timeInMillis = timeMillis
    add(Calendar.DAY_OF_YEAR, days)
}.timeInMillis

private fun calendarAt(timeMillis: Long): Calendar = Calendar.getInstance().apply { this.timeInMillis = timeMillis }

private fun weekdayInitial(timeMillis: Long): String = when (calendarAt(timeMillis).get(Calendar.DAY_OF_WEEK)) {
    Calendar.SUNDAY -> "D"
    Calendar.MONDAY -> "S"
    Calendar.TUESDAY -> "T"
    Calendar.WEDNESDAY -> "Q"
    Calendar.THURSDAY -> "Q"
    Calendar.FRIDAY -> "S"
    else -> "S"
}

private fun dayNumber(timeMillis: Long): String = SimpleDateFormat("d", Locale("pt", "PT")).format(Date(timeMillis))

private fun dateHeading(timeMillis: Long, isToday: Boolean): String {
    val formatted = SimpleDateFormat("d 'de' MMMM", Locale("pt", "PT")).format(Date(timeMillis))
    return if (isToday) "Hoje, $formatted" else SimpleDateFormat("EEEE, d 'de' MMMM", Locale("pt", "PT")).format(Date(timeMillis))
        .replaceFirstChar { it.uppercase(Locale("pt", "PT")) }
}

private fun formatTime(timeMillis: Long): String =
    SimpleDateFormat("HH:mm", Locale("pt", "PT")).format(Date(timeMillis))
