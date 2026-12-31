package com.example.clarifica.features.home.ui

import com.example.clarifica.core.ui.components.pressFeedback
import com.example.clarifica.core.ui.icons.HeartPulseIcon
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.core.ui.components.MainPageLayout
import com.example.clarifica.core.ui.theme.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import com.example.clarifica.features.health.ui.StockAlertsViewModel
import com.example.clarifica.features.learn.ui.LearnViewModel
import com.example.clarifica.features.medications.ui.MedicationScheduleWidgetProvider
import com.example.clarifica.features.medications.ui.MedicationsViewModel
import com.example.clarifica.features.medications.ui.nextScheduledMedicationDose
import com.example.clarifica.features.procedures.ui.ProceduresViewModel
import com.example.clarifica.navigation.Screen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    innerPadding: PaddingValues = PaddingValues(),
    onNavigate: (String) -> Unit = {},
    medications: MedicationsViewModel = hiltViewModel(),
    procedures: ProceduresViewModel = hiltViewModel(),
    learn: LearnViewModel = hiltViewModel(),
    stockAlerts: StockAlertsViewModel = hiltViewModel()
) {
    val homeContext = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(learn) { learn.observeArticleProgress() }
    LaunchedEffect(procedures.checklistInstances) {
        MedicationScheduleWidgetProvider.syncProcedures(homeContext, procedures.checklistInstances)
    }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(60_000L)
            now = System.currentTimeMillis()
        }
    }
    val nextDoses = remember(medications.savedMedications, now) {
        medications.savedMedications.mapNotNull { medication ->
            nextScheduledMedicationDose(medication, now)?.let { medication to it }
        }.sortedBy { it.second.first }
    }
    val upcomingProcedures = procedures.activeChecklists.filter { it.procedureDateMillis >= startOfToday(now) }
    val continuing = learn.incompleteArticleProgress.firstNotNullOfOrNull { progress ->
        (learn.topics.flatMap { it.subtopics } + learn.featuredSubtopics)
            .firstOrNull { it.slug == progress.subtopicSlug }?.let { progress to it }
    }

    val simplified = AppearanceSettings.get(androidx.compose.ui.platform.LocalContext.current).simplified
    MainPageLayout(
        title = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Bom dia"
            in 12..19 -> "Boa tarde"
            else -> "Boa noite"
        },
        subtitle = "Bem-vindo ao Clarifica.",
        titleAction = { HomeHealthHeaderCard { onNavigate(Screen.HealthTools.route) } },
        innerPadding = innerPadding
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.xxl)
        ) {
            val lowStock = stockAlerts.lowStock.filter { stock -> medications.savedMedications.any { it.slug == stock.medicationSlug } }
            if (lowStock.isNotEmpty()) {
                HomeSummary(Icons.Outlined.Medication, "Stock baixo", "${lowStock.size} medicamento(s) a verificar") {
                    onNavigate(Screen.HealthStock.route)
                }
            }

            val layout = HomeLayoutSettings.get(androidx.compose.ui.platform.LocalContext.current)
            layout.order.filter { it.name !in layout.hidden }.forEach { section ->
                key(section) {
                    when (section) {
                        HomeSectionId.CALENDAR -> {
                            if (!simplified && medications.savedMedications.isNotEmpty()) {
                                HomeMiniCalendar(medications.savedMedications, procedures.checklistInstances, now)
                            }
                        }
                        HomeSectionId.SHORTCUTS -> {
                            if (simplified) {
                                HomeWideQuickTile("Medicação", "Ver o seu plano", Icons.Outlined.Medication) { onNavigate(Screen.Medications.route) }
                                HomeWideQuickTile("Tomas", "Registar uma toma", Icons.Outlined.Schedule) { onNavigate(Screen.MedicationDoses.route) }
                                HomeWideQuickTile("Exames", "Consultar procedimentos", Icons.Outlined.Event) { onNavigate(Screen.Procedures.route) }
                            } else HomeQuickAccess(onNavigate)
                        }
                        HomeSectionId.DOSES -> HomeSection("Próximas tomas", "Ver medicação", { onNavigate(Screen.Medications.route) }) {
                            if (nextDoses.isEmpty()) {
                                HomeEmpty("Ainda não tem tomas planeadas.", "Adicionar medicação") { onNavigate(Screen.Medications.route) }
                            } else {
                                nextDoses.take(if (simplified) 1 else 3).forEach { (medication, dose) ->
                                    HomeSummary(
                                        icon = Icons.Outlined.Medication,
                                        title = medication.displayName.ifBlank { medication.name },
                                        subtitle = "${homeDate(dose.first, now)} · ${dose.second}"
                                    ) { onNavigate(Screen.MedicationDetail.createRoute(medication.slug)) }
                                }
                            }
                        }
                        HomeSectionId.PROCEDURES -> if (!simplified) {
                            HomeSection("Procedimentos", "Ver exames", { onNavigate(Screen.Procedures.route) }) {
                                if (upcomingProcedures.isEmpty()) {
                                    HomeEmpty("Não tem procedimentos próximos no plano.", "Explorar procedimentos") { onNavigate(Screen.Procedures.route) }
                                } else {
                                    upcomingProcedures.take(2).forEach { instance ->
                                        HomeSummary(
                                            icon = Icons.Outlined.Event,
                                            title = instance.procedureTitle.ifBlank { instance.title },
                                            subtitle = homeDate(instance.procedureDateMillis, now)
                                        ) { onNavigate(Screen.ProcedureChecklist.createRoute(instance.id)) }
                                    }
                                }
                            }
                        }
                        HomeSectionId.LEARNING -> if (!simplified) {
                            HomeSection("Continuar a aprender", "Ver conteúdos", { onNavigate(Screen.Learn.route) }) {
                                if (continuing != null) {
                                    val (progress, item) = continuing
                                    HomeSummary(
                                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                                        title = item.title,
                                        subtitle = "Retomar na etapa ${progress.currentSectionIndex + 1}"
                                    ) { onNavigate(Screen.ArticleDetail.createRoute(item.topicSlug, item.slug)) }
                                } else {
                                    HomeEmpty("Não tem conteúdos por terminar.", "Explorar conteúdos") { onNavigate(Screen.Learn.route) }
                                }
                            }
                        }
                        HomeSectionId.ACHIEVEMENTS -> if (!simplified) {
                            TextButton(onClick = { onNavigate(Screen.Achievements.route) }) {
                                Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = GreenPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text("As minhas conquistas", fontSize = AppTextSize.body, color = GreenPrimary)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun HomeHealthHeaderCard(onClick: () -> Unit) {
    Surface(
        modifier = Modifier.pressFeedback(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceColor,
        border = BorderStroke(1.dp, BorderCard),
        shadowElevation = 1.dp
    ) {
        Row(
            Modifier.heightIn(min = 52.dp).padding(start = 7.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(13.dp), color = GreenContainer, modifier = Modifier.size(36.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    HeartPulseIcon(modifier = Modifier.size(22.dp), color = GreenPrimary)
                }
            }
            Spacer(Modifier.width(8.dp))
            Text("A minha saúde", fontSize = AppTextSize.body, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Spacer(Modifier.width(3.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null,
                tint = GreenPrimary, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun HomeQuickAccess(onNavigate: (String) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val tileHeight = (maxWidth - 12.dp) / 2
        val useWideTiles = maxWidth < 320.dp || LocalDensity.current.fontScale > 1.4f
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
            Text("Acesso rápido", fontSize = AppTextSize.section, fontWeight = FontWeight.Bold, color = TextPrimary)
            if (useWideTiles) {
                HomeWideQuickTile("Aprender", "Explore conteúdos de saúde", Icons.AutoMirrored.Outlined.MenuBook) { onNavigate(Screen.Learn.route) }
                HomeWideQuickTile("Medicação", "Consulte e registe as suas tomas", Icons.Outlined.Medication) { onNavigate(Screen.Medications.route) }
                HomeWideQuickTile("Tomas", "Veja o calendário e o histórico", Icons.Outlined.Schedule) { onNavigate(Screen.MedicationDoses.route) }
                HomeWideQuickTile("Exames", "Prepare os seus procedimentos", Icons.AutoMirrored.Outlined.Assignment) { onNavigate(Screen.Procedures.route) }
            } else {
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                    HomeQuickTile(
                        "Aprender", "Explore conteúdos de saúde", Icons.AutoMirrored.Outlined.MenuBook,
                        Modifier.weight(1f).heightIn(min = tileHeight).fillMaxHeight()
                    ) { onNavigate(Screen.Learn.route) }
                    HomeQuickTile(
                        "Medicação", "Consulte e registe as suas tomas", Icons.Outlined.Medication,
                        Modifier.weight(1f).heightIn(min = tileHeight).fillMaxHeight()
                    ) { onNavigate(Screen.Medications.route) }
                }
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                    HomeQuickTile(
                        "Tomas", "Veja o calendário e o histórico", Icons.Outlined.Schedule,
                        Modifier.weight(1f).heightIn(min = tileHeight).fillMaxHeight()
                    ) { onNavigate(Screen.MedicationDoses.route) }
                    HomeQuickTile(
                        "Exames", "Prepare os seus procedimentos", Icons.AutoMirrored.Outlined.Assignment,
                        Modifier.weight(1f).heightIn(min = tileHeight).fillMaxHeight()
                    ) { onNavigate(Screen.Procedures.route) }
                }
            }
        }
    }
}

@Composable
private fun HomeWideQuickTile(label: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    HomeSummary(icon, label, description, onClick)
}

@Composable
private fun HomeQuickTile(
    label: String,
    description: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.pressFeedback(onClick = onClick),
        color = SurfaceColor,
        shape = RoundedCornerShape(CornerRadius.largeCard),
        border = BorderStroke(1.dp, BorderCard)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(shape = RoundedCornerShape(CornerRadius.input), color = GreenContainer, modifier = Modifier.size(42.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(23.dp))
                    }
                }
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = GreenPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(label, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(Modifier.height(4.dp))
            Text(description, fontSize = AppTextSize.body, lineHeight = AppLineHeight.caption, color = TextSecondary)
        }
    }
}

@Composable
private fun HomeSection(
    title: String,
    action: String,
    onClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        HomeSectionTitle(title, action, onClick)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
            content = content
        )
    }
}

@Composable
private fun HomeSectionTitle(title: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), fontSize = AppTextSize.section, fontWeight = FontWeight.Bold, color = TextPrimary)
        TextButton(onClick = onClick) { Text(action, fontSize = AppTextSize.body, color = GreenPrimary) }
    }
}

@Composable
private fun HomeSummary(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().pressFeedback(onClick = onClick).padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(CornerRadius.input), color = GreenContainer, modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = GreenPrimary, modifier = Modifier.size(23.dp))
                }
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text(subtitle, fontSize = AppTextSize.body, color = TextSecondary)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = GreenPrimary, modifier = Modifier.size(18.dp))
        }
        HorizontalDivider(color = BorderCard.copy(alpha = 0.7f))
    }
}

@Composable
private fun HomeEmpty(message: String, action: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(Icons.Outlined.Event, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
        Text(message, fontSize = AppTextSize.body, color = TextSecondary)
        TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 0.dp)) {
            Text(action, fontSize = AppTextSize.body, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
        }
    }
}

private fun startOfToday(now: Long): Long = Calendar.getInstance().apply {
    timeInMillis = now
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun homeDate(time: Long, now: Long): String {
    val today = startOfToday(now)
    val tomorrow = Calendar.getInstance().apply { timeInMillis = today; add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
    val day = startOfToday(time)
    val label = when (day) {
        today -> "Hoje"
        tomorrow -> "Amanhã"
        else -> SimpleDateFormat("d MMM", Locale.forLanguageTag("pt-PT")).format(Date(time))
    }
    return "$label · ${SimpleDateFormat("HH:mm", Locale.forLanguageTag("pt-PT")).format(Date(time))}"
}
