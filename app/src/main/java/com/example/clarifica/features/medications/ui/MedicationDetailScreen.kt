package com.example.clarifica.features.medications.ui

import com.example.clarifica.core.ui.components.medicationSharedIcon
import com.example.clarifica.core.ui.components.medicationSharedTitle

import com.example.clarifica.core.ui.components.SubpageLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationDetailScreen(
    medicationSlug: String,
    viewModel: MedicationsViewModel,
    onBackClick: () -> Unit,
    onAskQuestion: (String) -> Unit = {}
) {
    val savedMeds = viewModel.savedMedications
    val catalogMeds = viewModel.medications
    val medication = remember(medicationSlug, savedMeds, catalogMeds) {
        savedMeds.find { it.slug == medicationSlug }
            ?: catalogMeds.find { it.slug == medicationSlug }
            ?: Medication(
                slug = medicationSlug,
                name = "Medicamento",
                activeSubstance = "Princípio Ativo",
                description = "Informação farmacológica detalhada.",
                maxDailyDose = "Conforme indicação médica",
                barcode = "5600000000000",
                tags = listOf("geral"),
                presentations = listOf("Comprimidos 500mg"),
                dos = listOf("Seguir posologia estrita."),
                donts = listOf("Não exceder a dose recomendada.")
            )
    }

    val isSaved = savedMeds.any { it.slug == medication.slug }
    var isAssistantOpen by remember(medication.slug) { mutableStateOf(false) }

    SubpageLayout(
        title = "Detalhes Clínicos",
        onBackClick = onBackClick,
        trailingAction = {
            IconButton(
                onClick = {
                    if (isSaved) viewModel.removeSavedMedication(medication.slug)
                    else viewModel.promptConfigureMedication(medication)
                },
                modifier = Modifier
                    .background(if (isSaved) GreenContainer else SurfaceColor.copy(alpha = 0.95f), CircleShape)
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = if (isSaved) "Remover da minha medicação" else "Guardar na minha medicação",
                    tint = GreenPrimary
                )
            }
        }
    ) {
        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 78.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing.xl)
            ) {
                // Header Info
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.l)) {
                    Surface(shape = CircleShape, color = medicationColor(medication.iconBackgroundHex, GreenPrimary), modifier = Modifier.size(64.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(medicationIcon(medication.iconKey), contentDescription = null, tint = medicationColor(medication.iconTintHex, Color.White), modifier = Modifier.size(34.dp).medicationSharedIcon(medication.slug))
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = medication.displayName.ifBlank { medication.name },
                            modifier = Modifier.medicationSharedTitle(medication.slug),
                            fontSize = AppTextSize.display,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = medication.activeSubstance,
                            fontSize = AppTextSize.body,
                            fontWeight = FontWeight.Medium,
                            color = GreenAccent
                        )
                        val productDetails = listOf(medication.strength, medication.pharmaceuticalForm, medication.route)
                            .filter(String::isNotBlank)
                            .joinToString(" · ")
                        if (productDetails.isNotBlank()) Text(productDetails, fontSize = AppTextSize.body, color = TextSecondary)
                        if (medication.requiresRx) Text("Sujeito a receita médica", fontSize = AppTextSize.caption, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
                    }
                }
                OutlinedButton(
                    onClick = { onAskQuestion(medication.displayName.ifBlank { medication.name }) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) { Text("Guardar pergunta para a consulta") }
                if (medication.notes.isNotBlank()) MedicationInfoSection(title = "As minhas notas", body = medication.notes)

                if (isSaved) {
                    MedicationTodaySchedule(
                        medication = medication,
                        onEditPlan = { viewModel.promptConfigureMedication(medication) }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {

                        Button(
                            onClick = { viewModel.promptConfigureMedication(medication) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                            shape = RoundedCornerShape(CornerRadius.input),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = OnGreenPrimary)
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Adicionar à minha medicação", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (medication.description.isNotBlank()) {
                    MedicationInfoSection(title = "Para que serve", body = medication.description)
                }
                if (medication.maxDailyDose.isNotBlank()) {
                    MedicationInfoSection(
                        title = "Dose máxima diária",
                        body = medication.maxDailyDose,
                        note = "A dose adequada depende da prescrição e da situação de cada pessoa. Siga sempre as indicações do profissional de saúde."
                    )
                }
                if (medication.dos.isNotEmpty()) {
                    MedicationBulletSection(title = "Cuidados a ter", items = medication.dos)
                }
                if (medication.donts.isNotEmpty()) {
                    MedicationBulletSection(title = "Evite", items = medication.donts)
                }
                if (medication.foodAndDrink.isNotBlank()) {
                    MedicationInfoSection(title = "Alimentos e bebidas", body = medication.foodAndDrink)
                }
                if (medication.missedDose.isNotBlank()) {
                    MedicationInfoSection(title = "Se se esquecer de uma toma", body = medication.missedDose)
                }
                if (medication.interactions.isNotEmpty()) {
                    MedicationBulletSection(title = "Interações", items = medication.interactions)
                }
                if (medication.barcode.isNotBlank()) {
                    HorizontalDivider(color = BorderCard)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.QrCode, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Código EAN-13: ${medication.barcode}", fontSize = AppTextSize.caption, color = TextSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
            ExtendedFloatingActionButton(
                onClick = {
                    viewModel.resetMedicationAssistant()
                    isAssistantOpen = true
                },
                modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 12.dp),
                containerColor = GreenPrimary,
                contentColor = Color.White,
                icon = { Icon(Icons.Filled.Chat, contentDescription = null) },
                text = { Text("Ajuda sobre o medicamento", fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            )
        }
    }

    if (isAssistantOpen) {
        MedicationAssistantSheet(
            medication = medication,
            answer = viewModel.medicationAssistantAnswer,
            isLoading = viewModel.isMedicationAssistantLoading,
            error = viewModel.medicationAssistantError,
            onAsk = viewModel::askMedicationAssistant,
            onDismiss = {
                isAssistantOpen = false
                viewModel.resetMedicationAssistant()
            }
        )
    }

    viewModel.configuringMedication?.takeIf { it.slug == medication.slug }?.let { configuringMedication ->
        AddMedicationSheet(
            medication = configuringMedication,
            startAt = MedicationSheetStart.SCHEDULE,
            onDismiss = viewModel::closeConfigureMedication,
            onConfirm = { configured, everyDay, days, iconKey, iconTint, iconBackground, displayName, notes ->
                viewModel.saveMedicationWithSchedule(configured, everyDay, days, iconKey, iconTint, iconBackground, displayName, notes)
            }
        )
    }
}

@Composable
private fun MedicationTodaySchedule(medication: Medication, onEditPlan: () -> Unit) {
    val calendar = java.util.Calendar.getInstance()
    val dayOfWeek = ((calendar.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7) + 1
    val todaySchedule = if (medication.scheduleEveryDay) medication.scheduleDays.firstOrNull { it.dayOfWeek == 0 }
        else medication.scheduleDays.firstOrNull { it.dayOfWeek == dayOfWeek }
    val doses = todaySchedule?.doses.orEmpty()

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        NextMedicationDoseCard(medication)
        HorizontalDivider(color = BorderCard)
        Text("Plano de toma", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(if (medication.scheduleEveryDay) "Todos os dias" else weekdaysLabel(dayOfWeek), fontSize = AppTextSize.body, color = GreenPrimary, fontWeight = FontWeight.SemiBold)
        if (doses.isEmpty()) {
            Text("Não há tomas configuradas para hoje.", fontSize = AppTextSize.body, color = TextSecondary)
        } else {
            doses.forEach { dose ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(dose.time, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.width(72.dp))
                    Text("${dose.amount} ${dose.unit}", fontSize = AppTextSize.body, color = TextSecondary)
                }
            }
        }
        Button(
            onClick = onEditPlan,
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = OnGreenPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            shape = RoundedCornerShape(CornerRadius.input)
        ) {
            Icon(Icons.Filled.Edit, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Editar plano", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold)
        }
    }
}

private fun weekdaysLabel(day: Int): String = when (day) {
    1 -> "Segunda-feira"
    2 -> "Terça-feira"
    3 -> "Quarta-feira"
    4 -> "Quinta-feira"
    5 -> "Sexta-feira"
    6 -> "Sábado"
    else -> "Domingo"
}
@Composable
private fun MedicationInfoLine(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text("•", color = GreenPrimary, fontWeight = FontWeight.Bold, fontSize = AppTextSize.body)
        Spacer(Modifier.width(10.dp))
        Text(text, modifier = Modifier.weight(1f), fontSize = AppTextSize.body, color = TextSecondary, lineHeight = AppLineHeight.title)
    }
}

@Composable
private fun MedicationInfoSection(title: String, body: String, note: String? = null) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        HorizontalDivider(color = BorderCard)
        Text(title, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(body, fontSize = AppTextSize.body, color = TextSecondary, lineHeight = AppLineHeight.body)
        note?.let { Text(it, fontSize = AppTextSize.caption, color = TextSecondary, lineHeight = AppLineHeight.caption) }
    }
}

@Composable
private fun MedicationBulletSection(title: String, items: List<String>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        HorizontalDivider(color = BorderCard)
        Text(title, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
        items.forEach { MedicationInfoLine(it) }
    }
}
