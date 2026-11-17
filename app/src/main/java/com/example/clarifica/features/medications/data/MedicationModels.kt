package com.example.clarifica.features.medications.data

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
    val scheduleIntervalHours: Int = 8,
    val lastTakenTimestamp: Long = 0L,
    val dosageNote: String = "1 comprimido"
)
