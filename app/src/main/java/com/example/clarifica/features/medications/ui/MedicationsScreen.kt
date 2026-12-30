package com.example.clarifica.features.medications.ui

import com.example.clarifica.core.ui.components.medicationSharedIcon
import com.example.clarifica.core.ui.components.medicationSharedTitle

import androidx.compose.foundation.BorderStroke
import com.example.clarifica.core.ui.theme.BorderCard
import com.example.clarifica.core.ui.theme.CornerRadius
import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.AppLineHeight
import com.example.clarifica.core.ui.theme.AppTextSize
import com.example.clarifica.core.ui.components.pressFeedback
import com.example.clarifica.core.ui.theme.OnGreenPrimary
import com.example.clarifica.core.ui.theme.SurfaceColor
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.core.ui.components.MainPageLayout
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.BackgroundScreen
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
    val context = LocalContext.current
    val viewPrefs = remember(context) { context.getSharedPreferences("medication_view", android.content.Context.MODE_PRIVATE) }
    var compact by rememberSaveable { mutableStateOf(viewPrefs.getBoolean("compact", false)) }
    var isEditing by remember { mutableStateOf(false) }
    var draggedSlug by remember { mutableStateOf<String?>(null) }
    var draggedOffsetY by remember { mutableStateOf(0f) }
    var draggedPointerY by remember { mutableStateOf(0f) }
    var draggedBaseCenterY by remember { mutableStateOf(0f) }
    var medicationPendingRemoval by remember { mutableStateOf<Medication?>(null) }
    val medicationCenters = remember { mutableStateMapOf<String, Float>() }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(60_000L)
            now = System.currentTimeMillis()
        }
    }

    LaunchedEffect(viewModel.scanResultSuccessMessage) {
        viewModel.scanResultSuccessMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearScanMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { scaffoldPadding ->
        MainPageLayout(
            title = "Medicação",
            subtitle = "Acompanhe e registe as suas tomas.",
            remainderBackground = BackgroundScreen,
            innerPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + scaffoldPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + scaffoldPadding.calculateBottomPadding()
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "A minha medicação",
                    modifier = Modifier.weight(1f),
                    fontSize = AppTextSize.section,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                if (viewModel.savedMedications.isNotEmpty()) {
                    IconButton(onClick = {
                        compact = !compact
                        viewPrefs.edit().putBoolean("compact", compact).apply()
                    }) {
                        Icon(if (compact) Icons.Filled.ViewAgenda else Icons.Filled.ViewList,
                            if (compact) "Vista detalhada" else "Vista compacta", tint = GreenPrimary)
                    }
                    TextButton(onClick = {
                        if (isEditing) viewModel.persistSavedMedicationOrder()
                        isEditing = !isEditing
                    }) {
                        Text(if (isEditing) "Concluído" else "Editar", fontSize = AppTextSize.body, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            if (viewModel.savedMedications.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onNavigate(Screen.MedicationDoses.route) },
                    shape = RoundedCornerShape(CornerRadius.largeCard),
                    color = SurfaceColor,
                    border = BorderStroke(1.dp, BorderCard)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Ver tomas",
                            modifier = Modifier.weight(1f),
                            fontSize = AppTextSize.title,
                            fontWeight = FontWeight.SemiBold,
                            color = GreenPrimary
                        )
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = GreenPrimary)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            if (viewModel.savedMedications.isEmpty()) {
                EmptyMedicationPlan(onAddMedication = { onNavigate(Screen.AddMedication.route) })
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.l)) {
                    viewModel.savedMedications.forEach { medication ->
                        key(medication.slug) {
                            SavedMedicationRow(
                                medication = medication,
                                now = now,
                                isEditing = isEditing,
                                compact = compact,
                                onAsk = { onNavigate(Screen.Questions.createRoute(medication.displayName.ifBlank { medication.name })) },
                                onDoses = { onNavigate(Screen.MedicationDoses.route) },
                                dragOffsetY = if (draggedSlug == medication.slug) draggedOffsetY else 0f,
                                onPositioned = { medicationCenters[medication.slug] = it },
                                onDragStart = {
                                    draggedSlug = medication.slug
                                    draggedBaseCenterY = medicationCenters[medication.slug] ?: 0f
                                    draggedPointerY = draggedBaseCenterY
                                    draggedOffsetY = 0f
                                },
                                onDrag = { deltaY ->
                                    draggedSlug?.let { slug ->
                                        val ordered = viewModel.savedMedications
                                        val firstCenter = ordered.firstOrNull()?.let { medicationCenters[it.slug] }
                                        val lastCenter = ordered.lastOrNull()?.let { medicationCenters[it.slug] }
                                        val proposedPointerY = draggedPointerY + deltaY
                                        draggedPointerY = if (firstCenter != null && lastCenter != null) {
                                            proposedPointerY.coerceIn(firstCenter, lastCenter)
                                        } else {
                                            proposedPointerY
                                        }
                                        val from = ordered.indexOfFirst { it.slug == slug }
                                        val nextIndex = when {
                                            from < 0 -> from
                                            draggedPointerY > draggedBaseCenterY && from < ordered.lastIndex -> from + 1
                                            draggedPointerY < draggedBaseCenterY && from > 0 -> from - 1
                                            else -> from
                                        }
                                        if (nextIndex != from && from >= 0) {
                                            val nextCenter = medicationCenters[ordered[nextIndex].slug] ?: draggedBaseCenterY
                                            val crossedBoundary = if (nextIndex > from) {
                                                draggedPointerY > (draggedBaseCenterY + nextCenter) / 2f
                                            } else {
                                                draggedPointerY < (draggedBaseCenterY + nextCenter) / 2f
                                            }
                                            if (crossedBoundary) {
                                                viewModel.moveSavedMedication(from, nextIndex)
                                                draggedBaseCenterY = nextCenter
                                            }
                                        }
                                        draggedOffsetY = draggedPointerY - draggedBaseCenterY
                                    }
                                },
                                onDragEnd = {
                                    if (draggedSlug != null) viewModel.persistSavedMedicationOrder()
                                    draggedSlug = null
                                    draggedOffsetY = 0f
                                },
                                onOpen = { onNavigate(Screen.MedicationDetail.createRoute(medication.slug)) },
                                onRemove = { medicationPendingRemoval = medication }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onNavigate(Screen.AddMedication.route) },
                    shape = RoundedCornerShape(CornerRadius.largeCard),
                    color = SurfaceColor,
                    border = BorderStroke(1.dp, BorderCard)
                ) {
                    Text("+  Adicionar medicamento", modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp), fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
                }
            }
        }
    }

    medicationPendingRemoval?.let { medication ->
        AlertDialog(
            onDismissRequest = { medicationPendingRemoval = null },
            title = { Text("Remover medicação", color = TextPrimary) },
            text = {
                Text(
                    "Tem a certeza de que quer remover ${medication.displayName.ifBlank { medication.name }} da sua lista?",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeSavedMedication(medication.slug)
                        medicationPendingRemoval = null
                    }
                ) {
                    Text("Remover", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { medicationPendingRemoval = null }) {
                    Text("Cancelar", color = GreenPrimary)
                }
            },
            containerColor = SurfaceColor
        )
    }
}

@Composable
private fun EmptyMedicationPlan(onAddMedication: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.m)
    ) {
        Text("Ainda não adicionou medicação", fontSize = AppTextSize.section, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(
            "Crie a sua lista para acompanhar e registar as tomas.",
            fontSize = AppTextSize.body,
            lineHeight = AppLineHeight.body,
            color = TextSecondary
        )
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = onAddMedication,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = OnGreenPrimary)
        ) {
            Text("Adicionar medicamento", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SavedMedicationRow(
    medication: Medication,
    now: Long,
    isEditing: Boolean,
    compact: Boolean,
    onAsk: () -> Unit,
    onDoses: () -> Unit,
    dragOffsetY: Float,
    onPositioned: (Float) -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    Box {
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = if (compact) 76.dp else 124.dp)
            .onGloballyPositioned { coordinates -> onPositioned(coordinates.boundsInRoot().center.y) }
            .graphicsLayer {
                translationY = dragOffsetY
                shadowElevation = if (dragOffsetY != 0f) 18.dp.toPx() else 0f
                scaleX = if (dragOffsetY != 0f) 1.015f else 1f
                scaleY = if (dragOffsetY != 0f) 1.015f else 1f
            }
            .zIndex(if (dragOffsetY != 0f) 1f else 0f)
            .combinedClickable(enabled = !isEditing, onClick = onOpen, onLongClick = { menuOpen = true }),
        shape = RoundedCornerShape(CornerRadius.largeCard),
        color = SurfaceColor,
        border = BorderStroke(1.dp, BorderCard)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.width(if (compact) 64.dp else 96.dp).fillMaxHeight().background(medicationColor(medication.iconBackgroundHex, GreenPrimary)),
                contentAlignment = Alignment.Center
            ) {
                Icon(medicationIcon(medication.iconKey), contentDescription = null, tint = medicationColor(medication.iconTintHex, Color.White), modifier = Modifier.size(44.dp).medicationSharedIcon(medication.slug))
            }
            Column(modifier = Modifier.weight(1f).padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(medication.displayName.ifBlank { medication.name }, modifier = Modifier.medicationSharedTitle(medication.slug), fontSize = AppTextSize.title, lineHeight = AppLineHeight.title, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 2)
                val presentation = listOf(medication.pharmaceuticalForm, medication.strength).filter { it.isNotBlank() }.joinToString(" · ")
                if (!compact && presentation.isNotBlank()) Text(presentation, fontSize = AppTextSize.caption, lineHeight = AppLineHeight.caption, color = TextPrimary, maxLines = 1)
                val nextDose = remember(medication, now) { nextScheduledMedicationDose(medication, now) }
                if (nextDose != null) {
                    val time = java.text.SimpleDateFormat("HH:mm", java.util.Locale.forLanguageTag("pt-PT")).format(java.util.Date(nextDose.first))
                    val day = if (android.text.format.DateUtils.isToday(nextDose.first)) "Hoje" else
                        java.text.SimpleDateFormat("EEE", java.util.Locale.forLanguageTag("pt-PT")).format(java.util.Date(nextDose.first))
                    Text("Próxima toma · $day, $time", fontSize = AppTextSize.caption, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
                }
                Spacer(Modifier.height(3.dp))
                if (!compact) medicationScheduleLines(medication).forEach { line ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                        Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                        Text(line, fontSize = AppTextSize.caption, lineHeight = AppLineHeight.caption, color = TextSecondary, maxLines = 1)
                    }
                }
            }
            if (isEditing) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onRemove, modifier = Modifier.size(42.dp)) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remover ${medication.name}", tint = TextSecondary)
                    }
                    Icon(
                        Icons.Filled.DragHandle,
                        contentDescription = "Arrastar para reordenar ${medication.name}",
                        tint = TextSecondary,
                        modifier = Modifier.size(48.dp).pointerInput(medication.slug, isEditing) {
                            detectDragGestures(
                                onDragStart = { onDragStart() },
                                onDragEnd = onDragEnd,
                                onDragCancel = onDragEnd,
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDrag(dragAmount.y)
                                }
                            )
                        }.padding(11.dp)
                    )
                }
            } else {
                Icon(Icons.Filled.ChevronRight, contentDescription = "Abrir detalhes", tint = TextSecondary, modifier = Modifier.padding(horizontal = 10.dp).size(22.dp))
            }
        }
    }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(text = { Text("Abrir detalhes") }, onClick = { menuOpen = false; onOpen() })
            DropdownMenuItem(text = { Text("Ver tomas") }, onClick = { menuOpen = false; onDoses() })
            DropdownMenuItem(text = { Text("Guardar pergunta") }, onClick = { menuOpen = false; onAsk() })
        }
    }
}

private fun medicationScheduleLines(medication: Medication): List<String> {
    val schedules = medication.scheduleDays
    if (schedules.isEmpty()) return listOf("Horário por definir")
    val grouped = schedules.groupBy { day -> day.doses.sortedBy { it.time }.joinToString(", ") { it.time } }
    val entries = grouped.entries.toList()
    val visibleEntries = entries.take(2)
    return visibleEntries.mapIndexed { index, (doseSummary, days) ->
        val dayLabel = if (medication.scheduleEveryDay) "Todos os dias" else days.mapNotNull { schedule ->
            listOf("", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom").getOrNull(schedule.dayOfWeek)
        }.distinct().joinToString(", ").ifBlank { "Dias específicos" }
        val overflow = if (index == visibleEntries.lastIndex && entries.size > visibleEntries.size) " · +${entries.size - visibleEntries.size} horários" else ""
        if (doseSummary.isBlank()) dayLabel else "$dayLabel · $doseSummary$overflow"
    }
}
