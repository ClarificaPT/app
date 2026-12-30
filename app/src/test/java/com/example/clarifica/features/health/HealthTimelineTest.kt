package com.example.clarifica.features.health.ui

import com.example.clarifica.features.medications.data.*
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class HealthTimelineTest {
    private val monday = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.MARCH, 16, 12, 0, 0)
    }.timeInMillis

    private fun medication(everyDay: Boolean, days: List<MedicationDaySchedule>) = Medication(
        slug = "test", name = "Medicamento", activeSubstance = "", description = "",
        maxDailyDose = "", barcode = "", tags = emptyList(), presentations = emptyList(),
        dos = emptyList(), donts = emptyList(), scheduleEveryDay = everyDay, scheduleDays = days
    )

    @Test fun selectsOnlyTheConfiguredDayAndPreservesDoseIndices() {
        val med = medication(false, listOf(
            MedicationDaySchedule(1, listOf(MedicationDoseSchedule("08:00"), MedicationDoseSchedule("18:00"))),
            MedicationDaySchedule(2, listOf(MedicationDoseSchedule("09:00")))
        ))
        val doses = plannedHealthDoses(listOf(med), monday)
        assertEquals(listOf("08:00", "18:00"), doses.map { it.time })
        assertEquals(listOf(0, 1), doses.map { it.index })
        assertEquals("09:00", plannedHealthDoses(listOf(med), healthDayOffset(monday, 1)).single().time)
    }

    @Test fun countsOnlyDueDosesAndSeparatesUnrecordedFromSkipped() {
        val med = medication(true, listOf(MedicationDaySchedule(0, listOf(
            MedicationDoseSchedule("08:00"), MedicationDoseSchedule("10:00"),
            MedicationDoseSchedule("11:00"), MedicationDoseSchedule("18:00")
        ))))
        val date = healthDateKey(monday)
        val logs = listOf(
            MedicationDoseLog("a", date, "test", "08:00", 0, MedicationDoseStatus.TAKEN),
            MedicationDoseLog("b", date, "test", "10:00", 1, MedicationDoseStatus.SKIPPED)
        )
        val today = weeklyAdherence(listOf(med), logs, monday).last()
        assertEquals(1, today.taken)
        assertEquals(1, today.skipped)
        assertEquals(1, today.unrecorded)
    }

    @Test fun excludesInvalidTimesAndDosesBeforeMedicationWasAdded() {
        val med = medication(true, listOf(MedicationDaySchedule(0, listOf(
            MedicationDoseSchedule("25:00"), MedicationDoseSchedule("08:00")
        ))))
        assertEquals(1, plannedHealthDoses(listOf(med), monday).size)
        assertTrue(plannedHealthDoses(listOf(med.copy(savedAtMillis = healthDayOffset(monday, 1))), monday).isEmpty())
    }
}
