package com.example.clarifica.features.procedures.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.result.Resource
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.procedures.data.Procedure
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun CreateProcedureInstanceScreen(
    procedureSlug: String,
    viewModel: ProceduresViewModel,
    onBackClick: () -> Unit,
    onCreated: (String) -> Unit
) {
    val detailState by viewModel.procedureDetailState.collectAsState()
    LaunchedEffect(procedureSlug) { viewModel.loadProcedure(procedureSlug) }
    var procedureDateMillis by rememberSaveable(procedureSlug) {
        mutableLongStateOf(localDateStart(System.currentTimeMillis()))
    }
    var datePickerOpen by rememberSaveable(procedureSlug) { mutableStateOf(false) }

    SubpageLayout(title = "Adicionar ao plano", onBackClick = onBackClick) {
        when (val state = detailState) {
            Resource.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GreenPrimary)
            }
            is Resource.Error -> Text(state.message, Modifier.padding(24.dp), color = TextPrimary, fontSize = AppTextSize.title)
            is Resource.Success -> state.data?.let { procedure ->
                CreateProcedureInstanceContent(
                    procedure = procedure,
                    procedureDateMillis = procedureDateMillis,
                    onPickDate = { datePickerOpen = true },
                    viewModel = viewModel,
                    onCreated = onCreated
                )
            } ?: Text("Não foi possível encontrar este procedimento.", Modifier.padding(24.dp), color = TextPrimary)
        }
    }

    if (datePickerOpen) {
        ProcedureDatePicker(
            selectedDate = procedureDateMillis,
            onDismiss = { datePickerOpen = false },
            onConfirm = {
                procedureDateMillis = it
                datePickerOpen = false
            }
        )
    }
}

@Composable
private fun CreateProcedureInstanceContent(
    procedure: Procedure,
    procedureDateMillis: Long,
    onPickDate: () -> Unit,
    viewModel: ProceduresViewModel,
    onCreated: (String) -> Unit
) {
    val dateTitle = remember(procedureDateMillis) {
        SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("pt-PT"))
            .format(Date(procedureDateMillis)).replaceFirstChar { it.uppercase() }
    }
    val checklistCount = procedure.preparationTimeline.sumOf { it.checklistItems.size }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                ProcedureCategoryIcon(procedure.category, 56.dp)
                Text(procedureCategoryLabel(procedure.category), fontSize = AppTextSize.body, color = GreenPrimary, fontWeight = FontWeight.SemiBold)
                Text(procedure.title, fontSize = AppTextSize.display, lineHeight = AppLineHeight.heading, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("Escolhe a data para adicionar este procedimento ao teu plano.", fontSize = AppTextSize.title, lineHeight = AppLineHeight.body, color = TextSecondary)
            }

            Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                Text("Data do procedimento", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onPickDate),
                    shape = RoundedCornerShape(CornerRadius.largeCard),
                    color = GreenContainer.copy(alpha = 0.6f)
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.m)
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = GreenPrimary)
                        Column(Modifier.weight(1f)) {
                            Text(dateTitle, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text("Alterar data", fontSize = AppTextSize.body, color = GreenPrimary)
                        }
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(Spacing.m)
            ) {
                Icon(Icons.Outlined.Checklist, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text("Checklist de preparação", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(
                        "Serão adicionados $checklistCount itens para acompanhares a preparação deste procedimento.",
                        fontSize = AppTextSize.body,
                        lineHeight = AppLineHeight.title,
                        color = TextSecondary
                    )
                }
            }
            viewModel.createChecklistError?.let {
                Text(it, fontSize = AppTextSize.body, color = MaterialTheme.colorScheme.error)
            }
        }

        HorizontalDivider(color = BorderCard)
        ProcedurePlanButton(
            onClick = { viewModel.createChecklistInstance(procedure, procedureDateMillis, onCreated) },
            isLoading = viewModel.creatingChecklist,
            modifier = Modifier.padding(vertical = 12.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProcedureDatePicker(selectedDate: Long, onDismiss: () -> Unit, onConfirm: (Long) -> Unit) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = localToUtcDate(selectedDate))
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = pickerState.selectedDateMillis != null,
                onClick = { pickerState.selectedDateMillis?.let { onConfirm(utcToLocalDate(it)) } }
            ) { Text("Confirmar", color = GreenPrimary) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) } }
    ) {
        DatePicker(
            state = pickerState,
            title = { Text("Escolher data", Modifier.padding(start = 24.dp, top = 16.dp), color = TextPrimary) },
            headline = null,
            colors = DatePickerDefaults.colors(selectedDayContainerColor = GreenPrimary, todayDateBorderColor = GreenPrimary)
        )
    }
}

private fun localDateStart(time: Long): Long = Calendar.getInstance().apply {
    timeInMillis = time
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun localToUtcDate(time: Long): Long {
    val local = Calendar.getInstance().apply { timeInMillis = time }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

private fun utcToLocalDate(time: Long): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = time }
    return Calendar.getInstance().apply {
        clear()
        set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}
