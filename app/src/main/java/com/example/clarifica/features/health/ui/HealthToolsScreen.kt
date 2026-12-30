package com.example.clarifica.features.health.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.zIndex
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.core.ui.components.EmptyStatePanel
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.health.data.DiaryEntry
import com.example.clarifica.features.health.data.StockEntry
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.features.medications.data.MedicationDoseLog
import com.example.clarifica.features.medications.data.MedicationDoseStatus
import com.example.clarifica.features.medications.ui.MedicationsViewModel
import com.example.clarifica.features.procedures.data.ProcedureChecklistInstance
import com.example.clarifica.features.procedures.ui.ProceduresViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val sections = listOf("Resumo", "Agenda", "Diário", "Histórico", "Stock")

@Composable
fun HealthToolsScreen(
    onBackClick: () -> Unit,
    initialSection: Int = 0,
    viewModel: HealthToolsViewModel = hiltViewModel(),
    medications: MedicationsViewModel = hiltViewModel(),
    procedures: ProceduresViewModel = hiltViewModel()
) {
    var section by rememberSaveable { mutableIntStateOf(initialSection.coerceIn(sections.indices)) }
    val scope = rememberCoroutineScope()
    val snackbars = remember { SnackbarHostState() }
    val resolver = androidx.compose.ui.platform.LocalContext.current.contentResolver
    var message by remember { mutableStateOf<String?>(null) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) {
            val logs = viewModel.logs.toList()
            val meds = medications.savedMedications.toList()
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        resolver.openOutputStream(uri)?.use { writeHealthReport(it, logs, meds, viewModel.startMillis, viewModel.endMillis) }
                            ?: error("Não foi possível abrir o ficheiro")
                    }
                }
                message = if (result.isSuccess) "Relatório guardado." else "Não foi possível guardar o relatório."
            }
        }
    }
    SubpageLayout(title = "A minha saúde", onBackClick = onBackClick) {
        SnackbarHost(snackbars, modifier = Modifier.align(Alignment.BottomCenter).zIndex(2f))
        Column(Modifier.fillMaxSize()) {
            ScrollableTabRow(selectedTabIndex = section, containerColor = Color.Transparent, contentColor = GreenPrimary,
                edgePadding = 0.dp) {
                sections.forEachIndexed { index, label ->
                    Tab(selected = section == index, onClick = { section = index }, text = { Text(label) })
                }
            }
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = Spacing.l),
                verticalArrangement = Arrangement.spacedBy(Spacing.l)
            ) {
                (viewModel.error ?: message)?.let { text ->
                    Text(text, color = if (viewModel.error != null) StatusError else GreenPrimary, fontSize = AppTextSize.body)
                    if (viewModel.logsFailed || viewModel.diaryFailed || viewModel.stockFailed) {
                        TextButton(onClick = viewModel::reload) { Text("Tentar novamente") }
                    } else TextButton(onClick = { viewModel.dismissError(); message = null }) { Text("Fechar aviso") }
                }
                when (section) {
                    0 -> {
                        Text("Tomas nos últimos 7 dias", fontSize = AppTextSize.heading, fontWeight = FontWeight.Bold, color = TextPrimary)
                        if (!viewModel.logsLoaded && !viewModel.logsFailed) CircularProgressIndicator(color = GreenPrimary)
                        else if (viewModel.logsLoaded) WeeklyChart(weeklyAdherence(medications.savedMedications, viewModel.logs, viewModel.endMillis))
                        Text("O resumo usa o plano atual. Uma toma sem registo pode ainda não ter sido tomada.",
                            color = TextSecondary, fontSize = AppTextSize.body)
                        val low = viewModel.stocks.count { stock ->
                            stock.quantity <= stock.threshold && medications.savedMedications.any { it.slug == stock.medicationSlug }
                        }
                        if (low > 0) Button(onClick = { section = 4 }) { Text("$low medicamentos com stock baixo") }
                        ReportButton(enabled = viewModel.logsLoaded) { export.launch("clarifica-tomas.pdf") }
                    }
                    1 -> AgendaSection(medications.savedMedications, procedures.checklistInstances)
                    2 -> DiarySection(viewModel) { entry ->
                        scope.launch {
                            if (snackbars.showSnackbar("Registo eliminado", actionLabel = "Desfazer") == SnackbarResult.ActionPerformed) {
                                viewModel.restoreDiary(entry) {}
                            }
                        }
                    }
                    3 -> {
                        ReportButton(enabled = viewModel.logsLoaded) { export.launch("clarifica-tomas.pdf") }
                        HistorySection(viewModel.logs, medications.savedMedications, viewModel.diary, procedures.checklistInstances)
                    }
                    4 -> StockSection(medications.savedMedications, viewModel)
                }
            }
        }
    }
}

@Composable
private fun ReportButton(enabled: Boolean, onExport: () -> Unit) {
    OutlinedButton(onClick = onExport, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
        Icon(Icons.Outlined.PictureAsPdf, null)
        Spacer(Modifier.width(8.dp))
        Text("Guardar histórico de 30 dias em PDF")
    }
}

@Composable
private fun WeeklyChart(days: List<DayAdherence>) {
    val max = days.maxOfOrNull { it.taken + it.skipped + it.unrecorded }?.coerceAtLeast(1) ?: 1
    val totals = Triple(days.sumOf { it.taken }, days.sumOf { it.skipped }, days.sumOf { it.unrecorded })
    HealthPanel {
        Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom) {
            days.forEach { day ->
                Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom) {
                    val total = day.taken + day.skipped + day.unrecorded
                    Box(Modifier.weight(1f).fillMaxWidth(.65f), contentAlignment = Alignment.BottomCenter) {
                        if (total > 0) {
                            Column(Modifier.fillMaxWidth().fillMaxHeight(total.toFloat() / max)) {
                                listOf(day.unrecorded to BorderCard, day.skipped to StatusError, day.taken to GreenPrimary).forEach { (count, color) ->
                                    if (count > 0) Box(Modifier.fillMaxWidth().weight(count.toFloat()).background(color))
                                }
                            }
                        }
                    }
                    Text(healthFormat(day.day, "EEE").take(3), fontSize = AppTextSize.caption, color = TextSecondary)
                }
            }
        }
        Text("● Tomadas  ${totals.first}", color = GreenPrimary, fontSize = AppTextSize.body)
        Text("● Não tomadas  ${totals.second}", color = StatusError, fontSize = AppTextSize.body)
        Text("● Sem registo  ${totals.third}", color = TextSecondary, fontSize = AppTextSize.body)
    }
}

@Composable
private fun AgendaSection(medications: List<Medication>, procedures: List<ProcedureChecklistInstance>) {
    val today = remember { System.currentTimeMillis() }
    var day by rememberSaveable { mutableLongStateOf(today) }
    var weekStart by rememberSaveable { mutableLongStateOf(today) }
    val days = (0..6).map { healthDayOffset(weekStart, it) }
    Text("Agenda de saúde", fontSize = AppTextSize.heading, fontWeight = FontWeight.Bold, color = TextPrimary)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        IconButton(onClick = { weekStart = healthDayOffset(weekStart, -7); day = weekStart }) { Icon(Icons.Outlined.ChevronLeft, "Semana anterior") }
        Text(healthFormat(day, "MMMM yyyy"), fontWeight = FontWeight.SemiBold, color = TextPrimary)
        IconButton(onClick = { weekStart = healthDayOffset(weekStart, 7); day = weekStart }) { Icon(Icons.Outlined.ChevronRight, "Semana seguinte") }
    }
    // A horizontally scrollable row keeps day controls usable with large text.
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        days.forEach { date ->
            FilterChip(selected = healthDateKey(date) == healthDateKey(day), onClick = { day = date },
                label = { Text(healthFormat(date, "EEE d")) })
        }
    }
    Text(healthFormat(day, "EEEE, d 'de' MMMM"), fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    val doses = plannedHealthDoses(medications, day)
    val exams = procedures.filter { it.procedureDateMillis > 0 && healthDateKey(it.procedureDateMillis) == healthDateKey(day) }
    if (doses.isEmpty() && exams.isEmpty()) EmptyStatePanel(Icons.Outlined.Event, "Sem eventos", "Não há tomas ou exames planeados para este dia.")
    doses.forEach { dose ->
        HealthPanel {
            Text("${dose.time} · ${dose.medication.displayName.ifBlank { dose.medication.name }}",
                fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text("Toma · ${dose.amount} ${dose.unit}", color = TextSecondary)
        }
    }
    exams.forEach { exam ->
        HealthPanel {
            Text(exam.procedureTitle.ifBlank { exam.title }, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text("Exame ou procedimento · ${healthFormat(exam.procedureDateMillis, "HH:mm")}", color = TextSecondary)
        }
    }
}

@Composable
private fun DiarySection(viewModel: HealthToolsViewModel, onDeleted: (DiaryEntry) -> Unit) {
    var editing by remember { mutableStateOf<DiaryEntry?>(null) }
    var dialog by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<DiaryEntry?>(null) }
    Text("Diário de saúde", fontSize = AppTextSize.heading, fontWeight = FontWeight.Bold, color = TextPrimary)
    Text("Registe como se sente e notas pessoais.", color = TextSecondary, fontSize = AppTextSize.body)
    Button(onClick = { editing = null; dialog = true }, modifier = Modifier.fillMaxWidth()) { Text("Novo registo") }
    if (!viewModel.diaryLoaded && !viewModel.diaryFailed) CircularProgressIndicator(color = GreenPrimary)
    else if (viewModel.diaryLoaded && viewModel.diary.isEmpty()) EmptyStatePanel(Icons.Outlined.EditNote, "Ainda sem registos", "Pode adicionar uma nota quando quiser.")
    viewModel.diary.forEach { entry ->
        HealthPanel {
            Text(healthFormat(entry.dateMillis, "dd/MM/yyyy · HH:mm"), color = TextSecondary)
            if (entry.mood.isNotBlank()) Text(entry.mood, color = GreenPrimary, fontWeight = FontWeight.SemiBold)
            if (entry.note.isNotBlank()) Text(entry.note, color = TextPrimary, fontSize = AppTextSize.body)
            Row {
                TextButton(onClick = { editing = entry; dialog = true }) { Text("Editar") }
                TextButton(onClick = { deleting = entry }) { Text("Eliminar", color = StatusError) }
            }
        }
    }
    if (dialog) DiaryDialog(editing, viewModel.saving, viewModel.error, onDismiss = { dialog = false; viewModel.dismissError() }) { mood, note ->
        viewModel.saveDiary(editing?.id, mood, note) { dialog = false }
    }
    deleting?.let { entry ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Eliminar registo?") },
            text = { Text("Esta ação remove a nota do diário.") },
            confirmButton = { TextButton(enabled = !viewModel.saving, onClick = { viewModel.deleteDiary(entry.id) { deleting = null; onDeleted(entry) } }) { Text("Eliminar", color = StatusError) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } })
    }
}

@Composable
private fun DiaryDialog(entry: DiaryEntry?, saving: Boolean, error: String?, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var mood by remember(entry) { mutableStateOf(entry?.mood.orEmpty()) }
    var note by remember(entry) { mutableStateOf(entry?.note.orEmpty()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (entry == null) "Novo registo" else "Editar registo") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Como se sente?")
                listOf("Bem", "Mais ou menos", "Mal").forEach { label ->
                    FilterChip(selected = mood == label, onClick = { mood = if (mood == label) "" else label }, label = { Text(label) })
                }
                OutlinedTextField(value = note, onValueChange = { if (it.length <= 4000) note = it },
                    label = { Text("Notas pessoais") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                if (error != null) Text(error, color = StatusError)
            }
        },
        confirmButton = { TextButton(enabled = !saving && (mood.isNotBlank() || note.isNotBlank()), onClick = { onSave(mood, note) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun StockSection(medications: List<Medication>, viewModel: HealthToolsViewModel) {
    var editing by remember { mutableStateOf<Medication?>(null) }
    Text("Stock de medicação", fontSize = AppTextSize.heading, fontWeight = FontWeight.Bold, color = TextPrimary)
    Text("Atualize a quantidade manualmente. O aviso aparece quando atinge o limite definido.", color = TextSecondary)
    if (!viewModel.stockLoaded && !viewModel.stockFailed) CircularProgressIndicator(color = GreenPrimary)
    if (medications.isEmpty()) EmptyStatePanel(Icons.Outlined.Medication, "Sem medicação", "Adicione medicamentos ao seu plano para controlar o stock.")
    medications.forEach { med ->
        val stock = viewModel.stocks.find { it.medicationSlug == med.slug }
        HealthPanel {
            Text(med.displayName.ifBlank { med.name }, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(stock?.let { "${it.quantity} ${it.unit}" } ?: "Quantidade por definir", color = TextSecondary)
            if (stock != null && stock.quantity <= stock.threshold) Text("Stock baixo", color = StatusError, fontWeight = FontWeight.Bold)
            TextButton(onClick = { editing = med }) { Text("Atualizar quantidade") }
        }
    }
    editing?.let { med ->
        val stock = viewModel.stocks.find { it.medicationSlug == med.slug }
        StockDialog(stock, viewModel.saving, viewModel.error, { editing = null; viewModel.dismissError() }) { quantity, threshold, unit ->
            viewModel.saveStock(med.slug, quantity, threshold, unit) { editing = null }
        }
    }
}

@Composable
private fun StockDialog(stock: StockEntry?, saving: Boolean, error: String?, onDismiss: () -> Unit, onSave: (Int, Int, String) -> Unit) {
    var quantity by remember(stock) { mutableStateOf(stock?.quantity?.toString().orEmpty()) }
    var threshold by remember(stock) { mutableStateOf(stock?.threshold?.toString() ?: "5") }
    var unit by remember(stock) { mutableStateOf(stock?.unit ?: "comprimidos") }
    val q = quantity.toIntOrNull()
    val t = threshold.toIntOrNull()
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Atualizar stock") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit).take(7) }, label = { Text("Quantidade disponível") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(threshold, { threshold = it.filter(Char::isDigit).take(7) }, label = { Text("Limite do aviso") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(unit, { unit = it.take(30) }, label = { Text("Unidade") })
            if (error != null) Text(error, color = StatusError)
        }
    }, confirmButton = {
        TextButton(enabled = !saving && q != null && t != null && unit.isNotBlank(), onClick = { if (q != null && t != null) onSave(q, t, unit) }) { Text("Guardar") }
    }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

private data class HistoryItem(val time: Long, val title: String, val detail: String)

@Composable
private fun HistorySection(logs: List<MedicationDoseLog>, medications: List<Medication>, diary: List<DiaryEntry>, procedures: List<ProcedureChecklistInstance>) {
    val names = medications.associate { it.slug to it.displayName.ifBlank { it.name } }
    val items = buildList {
        logs.forEach { log ->
            val day = runCatching { java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).parse("${log.dateKey} ${log.doseTime}")?.time }.getOrNull()
            if (day != null) add(HistoryItem(day, names[log.medicationSlug] ?: log.medicationSlug,
                if (log.status == MedicationDoseStatus.TAKEN) "Toma registada como tomada" else if (log.status == MedicationDoseStatus.SKIPPED) "Toma não tomada" else "Registo de toma"))
        }
        diary.forEach { add(HistoryItem(it.dateMillis, "Diário de saúde", it.mood.ifBlank { "Nota pessoal" })) }
        procedures.filter { it.procedureDateMillis > 0 }.forEach {
            add(HistoryItem(it.procedureDateMillis, it.procedureTitle.ifBlank { it.title }, "Procedimento planeado"))
        }
    }.sortedByDescending { it.time }
    Text("Linha temporal", fontSize = AppTextSize.heading, fontWeight = FontWeight.Bold, color = TextPrimary)
    Text("Inclui tomas dos últimos 30 dias, diário e procedimentos.", color = TextSecondary)
    if (items.isEmpty()) EmptyStatePanel(Icons.Outlined.History, "Sem registos", "Os registos aparecem aqui à medida que são adicionados.")
    items.forEach { item ->
        HealthPanel {
            Text(healthFormat(item.time, "dd/MM/yyyy · HH:mm"), color = TextSecondary, fontSize = AppTextSize.caption)
            Text(item.title, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(item.detail, color = TextSecondary)
        }
    }
}

@Composable
private fun HealthPanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(CornerRadius.largeCard), color = SurfaceColor,
        border = BorderStroke(1.dp, BorderCard)) {
        Column(Modifier.fillMaxWidth().padding(Spacing.l), verticalArrangement = Arrangement.spacedBy(Spacing.s), content = content)
    }
}
