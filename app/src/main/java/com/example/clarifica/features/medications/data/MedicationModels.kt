package com.example.clarifica.features.medications.data

data class MedicationDoseSchedule(
    val time: String = "08:00",
    val amount: String = "1",
    val unit: String = "comprimido"
)

data class MedicationDaySchedule(
    /** ISO weekday: Monday = 1 ... Sunday = 7. */
    val dayOfWeek: Int,
    val doses: List<MedicationDoseSchedule>
)

data class MedicationDoseLog(
    val id: String,
    val dateKey: String,
    val medicationSlug: String,
    val doseTime: String,
    val doseIndex: Int,
    val status: String,
    val takenAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

object MedicationDoseStatus {
    const val TAKEN = "taken"
    const val SKIPPED = "skipped"
}

data class Medication(
    val slug: String,
    val name: String,
    val activeSubstance: String,
    val description: String,
    val maxDailyDose: String,
    val barcode: String,
    val tags: List<String>,
    val presentations: List<String>,
    val dos: List<String>,
    val donts: List<String>,
    val strength: String = "",
    val pharmaceuticalForm: String = "",
    val route: String = "",
    val requiresRx: Boolean = false,
    val foodAndDrink: String = "",
    val missedDose: String = "",
    val interactions: List<String> = emptyList(),
    val therapeuticClass: String = "",
    val tagIds: List<String> = emptyList(),
    val barcodes: List<String> = emptyList(),
    val leafletUrl: String = "",
    val smpcUrl: String = "",
    val scheduleIntervalHours: Int = 8,
    val lastTakenTimestamp: Long = 0L,
    val dosageNote: String = "1 comprimido",
    val scheduleEveryDay: Boolean = true,
    val scheduleDays: List<MedicationDaySchedule> = emptyList(),
    val savedAtMillis: Long = 0L,
    val iconKey: String = "medication",
    val iconTintHex: String = "#FFFFFF",
    val iconBackgroundHex: String = "#005B3D",
    val displayName: String = "",
    val notes: String = "",
    val savedOrder: Int = -1
)
