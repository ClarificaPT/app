package com.example.clarifica.features.medications.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.core.ui.components.MainPageLayout
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.navigation.Screen

@Composable
fun MedicationsScreen(
    innerPadding: PaddingValues = PaddingValues(),
    viewModel: MedicationsViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var isEditing by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.scanResultSuccessMessage) {
        viewModel.scanResultSuccessMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearScanMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { scaffoldPadding ->
        MainPageLayout(
            title = "Medicação",
            subtitle = "Acompanhe e registe as suas tomas.",
            innerPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + scaffoldPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + scaffoldPadding.calculateBottomPadding()
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "A minha medicação",
                    modifier = Modifier.weight(1f),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                if (viewModel.savedMedications.isNotEmpty()) {
                    TextButton(onClick = { isEditing = !isEditing }) {
                        Text(if (isEditing) "Concluído" else "Editar", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            if (viewModel.savedMedications.isEmpty()) {
                EmptyMedicationPlan(onAddMedication = { onNavigate(Screen.AddMedication.route) })
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    viewModel.savedMedications.forEach { medication ->
                        SavedMedicationRow(
                            medication = medication,
                            isEditing = isEditing,
                            onOpen = { onNavigate(Screen.MedicationDetail.createRoute(medication.slug)) },
                            onRemove = { viewModel.removeSavedMedication(medication.slug) }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onNavigate(Screen.AddMedication.route) },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White
                ) {
                    Text("+  Adicionar medicamento", modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
                }
            }
        }
    }
}

@Composable
private fun EmptyMedicationPlan(onAddMedication: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Ainda não adicionou medicação", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(
            "Crie a sua lista para acompanhar e registar as tomas.",
            fontSize = 16.sp,
            lineHeight = 23.sp,
            color = TextSecondary
        )
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = onAddMedication,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.White)
        ) {
            Text("Adicionar medicamento", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SavedMedicationRow(
    medication: Medication,
    isEditing: Boolean,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 142.dp).clickable(onClick = { if (isEditing) onRemove() else onOpen() }),
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.width(96.dp).height(150.dp).background(medicationColor(medication.iconBackgroundHex, GreenPrimary)),
                contentAlignment = Alignment.Center
            ) {
                Icon(medicationIcon(medication.iconKey), contentDescription = null, tint = medicationColor(medication.iconTintHex, Color.White), modifier = Modifier.size(48.dp))
            }
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(medication.displayName.ifBlank { medication.name }, fontSize = 19.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                val presentation = listOf(medication.pharmaceuticalForm, medication.strength).filter { it.isNotBlank() }.joinToString(" · ")
                if (presentation.isNotBlank()) Text(presentation, fontSize = 16.sp, color = TextPrimary)
                if (medication.activeSubstance.isNotBlank() && medication.activeSubstance != medication.name) {
                    Text(medication.activeSubstance, fontSize = 14.sp, color = TextSecondary, maxLines = 1)
                }
                Spacer(Modifier.height(4.dp))
                medicationScheduleLines(medication).forEach { line ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        Text(line, fontSize = 14.sp, lineHeight = 18.sp, color = TextSecondary, maxLines = 2)
                    }
                }
            }
            if (isEditing) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "Remover ${medication.name}", tint = TextSecondary, modifier = Modifier.padding(end = 14.dp).size(24.dp))
            } else {
                Icon(Icons.Filled.ChevronRight, contentDescription = "Abrir detalhes", tint = TextSecondary, modifier = Modifier.padding(end = 12.dp).size(24.dp))
            }
        }
    }
}

private fun medicationScheduleLines(medication: Medication): List<String> {
    val schedules = medication.scheduleDays
    if (schedules.isEmpty()) return listOf("Horário por definir")
    val grouped = schedules.groupBy { day -> day.doses.sortedBy { it.time }.joinToString(" · ") { "${it.time} (${it.amount} ${it.unit})" } }
    return grouped.entries.take(2).map { (doseSummary, days) ->
        val dayLabel = if (medication.scheduleEveryDay) "Todos os dias" else days.mapNotNull { schedule ->
            listOf("", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom").getOrNull(schedule.dayOfWeek)
        }.distinct().joinToString(", ").ifBlank { "Dias específicos" }
        if (doseSummary.isBlank()) dayLabel else "$dayLabel · $doseSummary"
    }
}
