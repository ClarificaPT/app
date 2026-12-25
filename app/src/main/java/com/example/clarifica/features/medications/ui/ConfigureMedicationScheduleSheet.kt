package com.example.clarifica.features.medications.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.NumberPicker
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.features.medications.data.MedicationDaySchedule
import com.example.clarifica.features.medications.data.MedicationDoseSchedule

private val weekdays = listOf(1 to "Segunda", 2 to "Terça", 3 to "Quarta", 4 to "Quinta", 5 to "Sexta", 6 to "Sábado", 7 to "Domingo")
private data class ScheduleGroup(val id: Int, val days: Set<Int>, val doses: List<MedicationDoseSchedule>)
private val iconOptions = listOf("medication", "local_pharmacy", "water_drop", "vaccines", "healing", "favorite", "science", "medical_services")
private val shapeColors = listOf("#FFFFFF", "#D1D5DB", "#F8E7B8", "#F3AFA5", "#D8EC70", "#80D8A5", "#90D9F3", "#7986FF", "#B88AF0", "#F2A5D2", "#FF5A50", "#FF9800")
private val backgroundColors = listOf("#1976A5", "#606268", "#FFD400", "#FF7658", "#A3B843", "#00C79E", "#00B5D9", "#9555DA", "#9F79A6", "#F54B94", "#D62828", "#C68A4E")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigureMedicationScheduleSheet(
    medication: Medication,
    onDismiss: () -> Unit,
    onConfirm: (everyDay: Boolean, days: List<MedicationDaySchedule>, iconKey: String, iconTintHex: String, iconBackgroundHex: String, displayName: String, notes: String) -> Unit
) {
    val defaultDose = MedicationDoseSchedule(unit = medicationUnit(medication.pharmaceuticalForm))
    var currentStep by remember(medication.slug) { mutableIntStateOf(0) }
    var iconKey by remember(medication.slug) { mutableStateOf(medication.iconKey) }
    var iconTintHex by remember(medication.slug) { mutableStateOf(medication.iconTintHex) }
    var iconBackgroundHex by remember(medication.slug) { mutableStateOf(medication.iconBackgroundHex) }
    var displayName by remember(medication.slug) { mutableStateOf(medication.displayName) }
    var notes by remember(medication.slug) { mutableStateOf(medication.notes) }
    var everyDay by remember(medication.slug) { mutableStateOf(medication.scheduleEveryDay) }
    val initialGroups = remember(medication.slug, medication.scheduleDays) {
        val savedDays: List<MedicationDaySchedule> = medication.scheduleDays.filter { daySchedule ->
            daySchedule.dayOfWeek in 1..7
        }
        val savedGroups: List<ScheduleGroup> = savedDays
            .groupBy { daySchedule -> daySchedule.doses }
            .entries
            .mapIndexed { index, entry ->
                val doses: List<MedicationDoseSchedule> = entry.key
                val days: Set<Int> = entry.value.map { daySchedule -> daySchedule.dayOfWeek }.toSet()
                ScheduleGroup(id = index, days = days, doses = doses)
            }
        if (savedGroups.isNotEmpty()) savedGroups else {
            val savedDailyDose = medication.scheduleDays.firstOrNull { it.dayOfWeek == 0 }?.doses ?: listOf(defaultDose)
            listOf(ScheduleGroup(0, weekdays.map { it.first }.toSet(), savedDailyDose))
        }
    }
    var groups by remember(medication.slug) { mutableStateOf(initialGroups) }
    val activeSchedules = if (everyDay) {
        listOf(groups.firstOrNull()?.doses ?: listOf(defaultDose))
    } else {
        groups.filter { it.days.isNotEmpty() }.map { it.doses }
    }
    val activeDoses = activeSchedules.flatten()
    val scheduleValid = activeDoses.isNotEmpty() && (everyDay || groups.all { it.days.isNotEmpty() }) && activeDoses.all { dose ->
        dose.time.matches(Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$")) && (dose.amount.replace(',', '.').toDoubleOrNull() ?: 0.0) > 0.0
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        contentColor = TextPrimary
    ) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight(0.92f).heightIn(max = 760.dp).padding(horizontal = 24.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(listOf("Plano de toma", "Escolha um ícone", "Escolha as cores", "Rever detalhes")[currentStep], fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("${currentStep + 1} de 4 · ${medication.name}", fontSize = 15.sp, color = TextSecondary)
                }
                TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
            }
            HorizontalDivider(color = BorderCard)
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (currentStep) {
                0 -> {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Todos os dias", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text(if (everyDay) "A mesma toma em todos os dias" else "Escolha os dias da semana", fontSize = 14.sp, color = TextSecondary)
                        }
                        Switch(checked = everyDay, onCheckedChange = { everyDay = it })
                    }
                    if (everyDay) {
                        DoseScheduleEditor(groups.firstOrNull()?.doses ?: listOf(defaultDose)) { doses ->
                            groups = if (groups.isEmpty()) listOf(ScheduleGroup(0, emptySet(), doses))
                            else groups.mapIndexed { index, group -> if (index == 0) group.copy(doses = doses) else group }
                        }
                    } else {
                        groups.forEach { group ->
                            ScheduleGroupEditor(
                                group = group,
                                occupiedDays = groups.filter { it.id != group.id }.flatMap { it.days }.toSet(),
                                defaultDose = defaultDose,
                                onChange = { updated -> groups = groups.map { if (it.id == group.id) updated else it } },
                                onRemove = { groups = groups.filterNot { it.id == group.id } },
                                canRemove = groups.size > 1
                            )
                        }
                        TextButton(
                            onClick = {
                                val nextId = (groups.maxOfOrNull { it.id } ?: -1) + 1
                                groups = groups + ScheduleGroup(nextId, emptySet(), listOf(defaultDose))
                            },
                            modifier = Modifier.align(Alignment.Start)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Agendar outros dias", fontSize = 16.sp)
                        }
                    }
                    if (!scheduleValid) Text("Indique uma hora válida (HH:mm) e uma quantidade superior a zero para cada toma.", fontSize = 14.sp, color = MaterialTheme.colorScheme.error)
                    Text("Confirme a dose com a receita ou com um profissional de saúde. Este plano serve para organizar os seus registos.", fontSize = 14.sp, lineHeight = 20.sp, color = TextSecondary)
                }
                1 -> {
                    MedicationIconPreview(iconKey, iconTintHex, iconBackgroundHex, Modifier.size(104.dp))
                    Text("Toque num ícone para o escolher", fontSize = 15.sp, color = TextSecondary)
                    iconOptions.chunked(4).forEach { rowIcons ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            rowIcons.forEach { option ->
                                IconChoice(option, iconKey == option, iconTintHex, iconBackgroundHex, Modifier.weight(1f)) { iconKey = option }
                            }
                            repeat(4 - rowIcons.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
                2 -> {
                    MedicationIconPreview(iconKey, iconTintHex, iconBackgroundHex, Modifier.size(96.dp))
                    Text("Cor do ícone", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    ColorPalette(shapeColors, iconTintHex) { iconTintHex = it }
                    Text("Cor de fundo", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    ColorPalette(backgroundColors, iconBackgroundHex) { iconBackgroundHex = it }
                }
                else -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        MedicationIconPreview(iconKey, iconTintHex, iconBackgroundHex, Modifier.size(112.dp))
                        Text(displayName.ifBlank { medication.name }, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(listOf(medication.pharmaceuticalForm, medication.strength).filter(String::isNotBlank).joinToString(", "), fontSize = 16.sp, color = TextSecondary)
                    }
                    Text("Plano de toma", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Surface(shape = RoundedCornerShape(16.dp), color = BackgroundScreen, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            //Text(if (everyDay) "Todos os dias" else "Dias específicos", fontWeight = FontWeight.Bold, color = TextPrimary)
                            val reviewGroups = if (everyDay) listOf("Todos os dias" to (groups.firstOrNull()?.doses.orEmpty())) else groups.map { group ->
                                weekdays.filter { it.first in group.days }.joinToString(", ") { it.second } to group.doses
                            }
                            reviewGroups.forEach { (daysLabel, doses) ->
                                if (daysLabel.isNotBlank()) Text(daysLabel, fontSize = 14.sp, color = TextSecondary)
                                doses.forEach { dose -> Text("${dose.time}  ·  ${dose.amount} ${doseUnitLabel(dose)}", fontSize = 16.sp, color = TextPrimary) }
                            }
                        }
                    }
                    Text("Detalhes opcionais", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    OutlinedTextField(value = displayName, onValueChange = { displayName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Nome a apresentar") }, singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Notas") }, minLines = 2)
                }
            }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (currentStep > 0) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GreenPrimary)
                    ) { Text("Anterior", maxLines = 1, softWrap = false, fontSize = 16.sp) }
                }
                Button(
                    onClick = {
                        if (currentStep < 3) currentStep++ else {
                            val schedule = if (everyDay) {
                                listOf(MedicationDaySchedule(0, groups.firstOrNull()?.doses ?: listOf(defaultDose)))
                            } else groups.flatMap { group -> group.days.map { day -> MedicationDaySchedule(day, group.doses) } }
                            onConfirm(everyDay, schedule, iconKey, iconTintHex, iconBackgroundHex, displayName.trim(), notes.trim())
                        }
                    },
                    enabled = currentStep != 0 || scheduleValid,
                    modifier = Modifier.weight(if (currentStep > 0) 1.35f else 1f).heightIn(min = 56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.White)
                ) { Text(if (currentStep == 3) "Guardar" else "Seguinte", maxLines = 1, softWrap = false, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun IconChoice(key: String, selected: Boolean, tintHex: String, backgroundHex: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .semantics { contentDescription = iconAccessibilityName(key) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        MedicationIconPreview(key, tintHex, backgroundHex, Modifier.size(66.dp), selected)
    }
}

private fun iconAccessibilityName(key: String): String = when (key) {
    "local_pharmacy" -> "Farmácia"
    "water_drop" -> "Gota"
    "vaccines" -> "Vacina"
    "healing" -> "Cuidados de saúde"
    "favorite" -> "Coração"
    "science" -> "Ciência"
    "medical_services" -> "Serviços médicos"
    else -> "Medicamento"
}

@Composable
private fun MedicationIconPreview(iconKey: String, tintHex: String, backgroundHex: String, modifier: Modifier, selected: Boolean = false) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = medicationColor(backgroundHex, GreenPrimary),
        border = if (selected) androidx.compose.foundation.BorderStroke(3.dp, GreenPrimary) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(medicationIcon(iconKey), contentDescription = null, tint = medicationColor(tintHex, Color.White), modifier = Modifier.fillMaxSize(0.55f))
        }
    }
}

@Composable
private fun ColorPalette(colors: List<String>, selectedHex: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        colors.chunked(6).forEach { rowColors ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                rowColors.forEach { hex ->
                    val selected = hex.equals(selectedHex, ignoreCase = true)
                    Surface(
                        modifier = Modifier.size(42.dp).clickable { onSelect(hex) },
                        shape = CircleShape,
                        color = medicationColor(hex, Color.White),
                        border = if (selected) androidx.compose.foundation.BorderStroke(3.dp, GreenPrimary) else androidx.compose.foundation.BorderStroke(1.dp, BorderCard)
                    ) { }
                }
                repeat(6 - rowColors.size) { Spacer(Modifier.size(42.dp)) }
            }
        }
    }
}

@Composable
private fun ScheduleGroupEditor(
    group: ScheduleGroup,
    occupiedDays: Set<Int>,
    defaultDose: MedicationDoseSchedule,
    onChange: (ScheduleGroup) -> Unit,
    onRemove: () -> Unit,
    canRemove: Boolean
) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = BackgroundScreen) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Nestes dias", modifier = Modifier.weight(1f), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                if (canRemove) IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Remover grupo de dias", tint = TextSecondary)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                listOf(7 to "D", 1 to "S", 2 to "T", 3 to "Q", 4 to "Q", 5 to "S", 6 to "S").forEach { (day, initial) ->
                    val selected = day in group.days
                    val enabled = selected || day !in occupiedDays
                    Box(
                        modifier = Modifier.size(38.dp)
                            .semantics { contentDescription = weekdays.first { it.first == day }.second }
                            .clickable(enabled = enabled) {
                                onChange(group.copy(days = if (selected) group.days - day else group.days + day))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(34.dp),
                            shape = CircleShape,
                            color = if (selected) GreenPrimary else Color.Transparent
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(initial, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                    color = when { selected -> Color.White; enabled -> TextPrimary; else -> TextSecondary.copy(alpha = 0.45f) })
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = BorderCard)
            DoseScheduleEditor(group.doses.ifEmpty { listOf(defaultDose) }) { onChange(group.copy(doses = it)) }
        }
    }
}

@Composable
private fun DoseScheduleEditor(doses: List<MedicationDoseSchedule>, onChange: (List<MedicationDoseSchedule>) -> Unit) {
    var editingTimeIndex by remember { mutableStateOf<Int?>(null) }
    val editingDose = editingTimeIndex?.let(doses::getOrNull)
    var pickerHour by remember(editingTimeIndex) {
        mutableIntStateOf(editingDose?.time?.substringBefore(':')?.toIntOrNull() ?: 8)
    }
    var pickerMinute by remember(editingTimeIndex) {
        mutableIntStateOf(editingDose?.time?.substringAfter(':')?.toIntOrNull() ?: 0)
    }

    Column(Modifier.fillMaxWidth()) {
        doses.forEachIndexed { index, dose ->
            val focusRequester = remember(index) { FocusRequester() }
            var quantityCursor by remember(index, dose.amount) { mutableStateOf(TextRange(dose.amount.length)) }
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(32.dp).background(Color(0xFFFF453A), CircleShape)
                        .clickable { onChange(doses.filterIndexed { i, _ -> i != index }) }
                        .semantics { contentDescription = "Remover hora ${dose.time}" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Surface(
                    modifier = Modifier.clickable { editingTimeIndex = index }
                        .semantics { contentDescription = "Alterar hora da toma, ${dose.time}" },
                    shape = RoundedCornerShape(11.dp),
                    color = Color.White
                ) {
                    Text(dose.time, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), fontSize = 19.sp, fontWeight = FontWeight.Medium, color = GreenPrimary)
                }
                Spacer(Modifier.weight(1f))
                BasicTextField(
                    value = TextFieldValue(dose.amount, selection = quantityCursor),
                    onValueChange = { value ->
                        val amount = value.text.filter { it.isDigit() || it == '.' || it == ',' }
                        quantityCursor = TextRange(amount.length)
                        onChange(doses.updated(index, dose.copy(amount = amount)))
                    },
                    modifier = Modifier.width(38.dp).focusRequester(focusRequester)
                        .onFocusChanged { state -> if (state.isFocused) quantityCursor = TextRange(dose.amount.length) }
                        .semantics { contentDescription = "Quantidade da toma" },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = GreenPrimary, textAlign = androidx.compose.ui.text.style.TextAlign.End),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                Text(
                    doseUnitLabel(dose),
                    modifier = Modifier.clickable {
                        quantityCursor = TextRange(dose.amount.length)
                        focusRequester.requestFocus()
                    }.semantics { contentDescription = "Quantidade, ${dose.amount} ${doseUnitLabel(dose)}. Tocar para editar." },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GreenPrimary
                )
            }
            if (index < doses.lastIndex) HorizontalDivider(color = BorderCard)
        }
        Row(
            Modifier.fillMaxWidth().heightIn(min = 46.dp).clickable {
                onChange(doses + MedicationDoseSchedule(unit = doses.firstOrNull()?.unit ?: "unidade"))
            }.semantics { contentDescription = "Adicionar outra hora de toma" },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(30.dp).background(Color(0xFF30C85A), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text("Adicionar hora", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
        }
    }

    if (editingTimeIndex != null && editingDose != null) {
        AlertDialog(
            onDismissRequest = { editingTimeIndex = null },
            title = { Text("Escolher hora", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    AndroidView(
                        factory = { context ->
                            NumberPicker(context).apply {
                                minValue = 0
                                maxValue = 23
                                wrapSelectorWheel = true
                                setFormatter { value -> value.toString().padStart(2, '0') }
                                value = pickerHour
                                applyReadableTextColor()
                                setOnValueChangedListener { _, _, newValue -> pickerHour = newValue }
                                contentDescription = "Hora"
                            }
                        },
                        modifier = Modifier.weight(1f).height(190.dp)
                    )
                    Text(":", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    AndroidView(
                        factory = { context ->
                            NumberPicker(context).apply {
                                minValue = 0
                                maxValue = 59
                                wrapSelectorWheel = true
                                setFormatter { value -> value.toString().padStart(2, '0') }
                                value = pickerMinute
                                applyReadableTextColor()
                                setOnValueChangedListener { _, _, newValue -> pickerMinute = newValue }
                                contentDescription = "Minutos"
                            }
                        },
                        modifier = Modifier.weight(1f).height(190.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    editingTimeIndex?.let { index ->
                        val time = "${pickerHour.toString().padStart(2, '0')}:${pickerMinute.toString().padStart(2, '0')}"
                        onChange(doses.updated(index, editingDose.copy(time = time)))
                    }
                    editingTimeIndex = null
                }) { Text("Concluído", color = GreenPrimary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { editingTimeIndex = null }) { Text("Cancelar", color = TextSecondary) } },
            containerColor = Color.White
        )
    }
}

private fun NumberPicker.applyReadableTextColor() {
    val readableColor = android.graphics.Color.rgb(16, 42, 52)
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
        setTextColor(readableColor)
    } else {
        runCatching {
            NumberPicker::class.java.getDeclaredField("mSelectorWheelPaint").apply { isAccessible = true }
                .get(this).let { (it as? android.graphics.Paint)?.color = readableColor }
            NumberPicker::class.java.getDeclaredField("mInputText").apply { isAccessible = true }
                .get(this).let { (it as? android.widget.EditText)?.setTextColor(readableColor) }
        }
    }
}

private fun doseUnitLabel(dose: MedicationDoseSchedule): String {
    val unit = dose.unit
    val numericAmount = dose.amount.replace(',', '.').toDoubleOrNull()
    if (numericAmount == 1.0 || unit == "ml" || unit == "unidade") return unit
    return when (unit) {
        "comprimido" -> "comprimidos"
        "cápsula" -> "cápsulas"
        "gota" -> "gotas"
        "saqueta" -> "saquetas"
        else -> unit
    }
}
private fun List<MedicationDoseSchedule>.updated(index: Int, value: MedicationDoseSchedule) = mapIndexed { i, dose -> if (i == index) value else dose }

private fun medicationUnit(form: String): String = when {
    "cáps" in form.lowercase() || "caps" in form.lowercase() -> "cápsula"
    "ml" in form.lowercase() || "solução" in form.lowercase() || "solution" in form.lowercase() || "xarope" in form.lowercase() || "syrup" in form.lowercase() -> "ml"
    "gota" in form.lowercase() || "drop" in form.lowercase() -> "gota"
    "saqueta" in form.lowercase() || "sachet" in form.lowercase() -> "saqueta"
    "comprim" in form.lowercase() || "tablete" in form.lowercase() || "tablet" in form.lowercase() -> "comprimido"
    else -> "unidade"
}
