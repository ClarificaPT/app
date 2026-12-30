package com.example.clarifica.features.health.ui

import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.features.medications.data.MedicationDoseLog
import com.example.clarifica.features.medications.data.MedicationDoseStatus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

internal data class PlannedHealthDose(
    val medication: Medication,
    val time: String,
    val amount: String,
    val unit: String,
    val index: Int,
    val dateKey: String
)

internal fun plannedHealthDoses(medications: List<Medication>, day: Long): List<PlannedHealthDose> {
    val calendar = Calendar.getInstance().apply { timeInMillis = day }
    val isoDay = ((calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
    val dateKey = healthDateKey(day)
    return medications.filter { it.savedAtMillis == 0L || healthDateKey(it.savedAtMillis) <= dateKey }
        .flatMap { medication ->
            val scheduleDay = if (medication.scheduleEveryDay) 0 else isoDay
            medication.scheduleDays.firstOrNull { it.dayOfWeek == scheduleDay }
                ?.doses.orEmpty().mapIndexedNotNull { index, dose ->
                    val parts = dose.time.split(":")
                    val hour = parts.getOrNull(0)?.toIntOrNull()
                    val minute = parts.getOrNull(1)?.toIntOrNull()
                    if (parts.size != 2 || hour == null || minute == null || hour !in 0..23 || minute !in 0..59) null
                    else PlannedHealthDose(medication, dose.time, dose.amount, dose.unit, index, dateKey)
                }
        }.sortedBy { it.time }
}

internal fun MedicationDoseLog.matches(dose: PlannedHealthDose) =
    dateKey == dose.dateKey && medicationSlug == dose.medication.slug && doseTime == dose.time && doseIndex == dose.index

internal data class DayAdherence(val day: Long, val taken: Int, val skipped: Int, val unrecorded: Int)

internal fun weeklyAdherence(medications: List<Medication>, logs: List<MedicationDoseLog>, now: Long): List<DayAdherence> =
    (-6..0).map { offset ->
        val day = healthDayOffset(now, offset)
        val calendar = Calendar.getInstance().apply { timeInMillis = day }
        val due = plannedHealthDoses(medications, day).filter { dose ->
            val parts = dose.time.split(":")
            val time = (calendar.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                set(Calendar.MINUTE, parts[1].toInt())
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            time <= now
        }
        var taken = 0
        var skipped = 0
        var unrecorded = 0
        due.forEach { dose ->
            when (logs.firstOrNull { it.matches(dose) }?.status) {
                MedicationDoseStatus.TAKEN -> taken++
                MedicationDoseStatus.SKIPPED -> skipped++
                else -> unrecorded++
            }
        }
        DayAdherence(day, taken, skipped, unrecorded)
    }

internal fun healthFormat(time: Long, pattern: String): String =
    SimpleDateFormat(pattern, Locale.forLanguageTag("pt-PT")).format(Date(time))
