package com.example.clarifica.features.medications.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

fun medicationIcon(iconKey: String): ImageVector = when (iconKey) {
    "local_pharmacy" -> Icons.Filled.LocalPharmacy
    "water_drop" -> Icons.Filled.WaterDrop
    "vaccines" -> Icons.Filled.Vaccines
    "healing" -> Icons.Filled.Healing
    "favorite" -> Icons.Filled.Favorite
    "science" -> Icons.Filled.Science
    "medical_services" -> Icons.Filled.MedicalServices
    else -> Icons.Filled.Medication
}

fun medicationColor(hex: String, fallback: Color): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: IllegalArgumentException) {
    fallback
}
