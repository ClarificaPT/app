package com.example.clarifica.features.procedures.data

data class Procedure(
    val slug: String,
    val title: String,
    val category: String, // SURGERY, IMAGING_EXAM, ENDOSCOPY, LAB_TEST, NURSING_CARE
    val summary: String,
    val description: String,
    val preparationTimeline: List<PrepStep>,
    val pros: List<String>,
    val risks: List<String>,
    val tags: List<String>
)

data class PrepStep(
    val phase: String, // "Dias Antes", "Véspera", "Dia do Exame", "Recuperação"
    val instruction: String,
    val details: String
)
