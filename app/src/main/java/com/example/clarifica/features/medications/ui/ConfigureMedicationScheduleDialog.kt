package com.example.clarifica.features.medications.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.medications.data.Medication

@Composable
fun ConfigureMedicationScheduleDialog(
    medication: Medication,
    onDismiss: () -> Unit,
    onConfirm: (intervalHours: Int, dosageNote: String) -> Unit
) {
    var selectedInterval by remember { mutableStateOf(medication.scheduleIntervalHours) }
    var dosageNote by remember { mutableStateOf(medication.dosageNote) }

    val intervalOptions = listOf(4, 6, 8, 12, 24)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column {
                Text(
                    text = "Configurar Plano de Toma",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = medication.name,
                    fontSize = 14.sp,
                    color = GreenPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Interval selection
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Frequência / Intervalo:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        intervalOptions.forEach { hours ->
                            val isSelected = selectedInterval == hours
                            Button(
                                onClick = { selectedInterval = hours },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) GreenPrimary else Color(0xFFF1F5F9),
                                    contentColor = if (isSelected) Color.White else TextPrimary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${hours}h",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Text(
                        text = "De ${selectedHoursDescription(selectedInterval)}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                // Dosage note input
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Dose por toma:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    OutlinedTextField(
                        value = dosageNote,
                        onValueChange = { dosageNote = it },
                        placeholder = { Text("Ex: 1 comprimido, 5ml...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedInterval, dosageNote) },
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Guardar Plano", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}

private fun selectedHoursDescription(hours: Int): String {
    return when (hours) {
        4 -> "4 em 4 horas (6 vezes por dia)"
        6 -> "6 em 6 horas (4 vezes por dia)"
        8 -> "8 em 8 horas (3 vezes por dia)"
        12 -> "12 em 12 horas (2 vezes por dia)"
        24 -> "24 em 24 horas (1 vez por dia)"
        else -> "$hours em $hours horas"
    }
}
