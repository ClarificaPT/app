package com.example.clarifica.features.medications.ui

import com.example.clarifica.core.ui.theme.CornerRadius
import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.AppTextSize
import com.example.clarifica.core.ui.theme.SurfaceColor
import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.core.result.Resource
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.BorderCard
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.navigation.Screen
import kotlinx.coroutines.launch

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun AddMedicationScreen(
    innerPadding: PaddingValues = PaddingValues(),
    viewModel: MedicationsViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val medicationState by viewModel.medicationsState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var isCapturingMedicationLabel by remember { mutableStateOf(false) }
    var medicationPhotoMessage by remember { mutableStateOf<String?>(null) }
    val launchMedicationLabelCapture = rememberMedicationLabelCapture(
        onResult = { result ->
            medicationPhotoMessage = result.message
            viewModel.promptConfigureMedication(createManualMedication(result.fields))
        },
        onError = { message -> coroutineScope.launch { snackbarHostState.showSnackbar(message) } },
        onLoadingChanged = { isCapturingMedicationLabel = it }
    )

    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let { message -> snackbarHostState.showSnackbar(message) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
    ) {
        SubpageLayout(
            title = "Adicionar medicação",
            onBackClick = onBackClick,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Column(Modifier.fillMaxSize().imePadding()) {
                MedicationSearchField(
                    query = viewModel.searchQuery,
                    onQueryChange = viewModel::updateSearchQuery,
                    onPhoto = launchMedicationLabelCapture,
                    isCapturingPhoto = isCapturingMedicationLabel,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                TextButton(onClick = {
                    medicationPhotoMessage = null
                    viewModel.promptConfigureMedication(createManualMedication())
                }) { Text("+  Adicionar manualmente", color = GreenPrimary, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold) }

                when (val state = medicationState) {
                    Resource.Loading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 28.dp),
                        color = GreenPrimary
                    )
                    is Resource.Error -> Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(Spacing.m)
                    ) {
                        Text(state.message, fontSize = AppTextSize.body, color = MaterialTheme.colorScheme.error)
                        Button(onClick = viewModel::loadCatalog) { Text("Tentar novamente", fontSize = AppTextSize.body) }
                    }
                    is Resource.Success -> {
                        if (viewModel.medications.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                                verticalArrangement = Arrangement.spacedBy(Spacing.s)
                            ) {
                                Text("Não encontrámos medicamentos", fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text("Tenta outro nome ou princípio ativo.", fontSize = AppTextSize.body, color = TextSecondary)
                                if (viewModel.searchQuery.isNotBlank()) {
                                    TextButton(onClick = { viewModel.updateSearchQuery("") }) {
                                        Text("Limpar pesquisa", fontSize = AppTextSize.body, color = GreenPrimary)
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                contentPadding = PaddingValues(top = 8.dp, bottom = 20.dp)
                            ) {
                                items(viewModel.medications, key = { it.slug }) { medication ->
                                    val isSaved = viewModel.savedMedications.any { it.slug == medication.slug }
                                    MedicationRow(
                                        medication = medication,
                                        isSaved = isSaved,
                                        onClick = { onNavigate(Screen.MedicationDetail.createRoute(medication.slug)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    viewModel.configuringMedication?.let { medication ->
        AddMedicationSheet(
            medication = medication,
            startAt = if (medication.slug.startsWith("manual-")) MedicationSheetStart.DETAILS else MedicationSheetStart.SCHEDULE,
            initialPhotoMessage = medicationPhotoMessage.takeIf { medication.slug.startsWith("manual-") },
            onDismiss = viewModel::closeConfigureMedication,
            onConfirm = { configured, everyDay, days, iconKey, iconTint, iconBackground, displayName, notes ->
                viewModel.saveMedicationWithSchedule(configured, everyDay, days, iconKey, iconTint, iconBackground, displayName, notes)
            }
        )
    }
}

@Composable
private fun MedicationSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onPhoto: () -> Unit,
    isCapturingPhoto: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CornerRadius.card),
        color = SurfaceColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderCard)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp).padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = AppTextSize.title, color = TextPrimary),
                decorationBox = { innerTextField ->
                    if (query.isBlank()) Text("Nome ou princípio ativo", fontSize = AppTextSize.body, color = TextSecondary)
                    innerTextField()
                }
            )
            IconButton(onClick = onPhoto, enabled = !isCapturingPhoto) {
                if (isCapturingPhoto) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = GreenPrimary)
                } else {
                    Icon(Icons.Filled.CameraAlt, contentDescription = "Fotografar embalagem do medicamento", tint = GreenPrimary)
                }
            }
        }
    }
}

private fun createManualMedication(fields: MedicationLabelFields? = null): Medication {
    val strength = listOfNotNull(fields?.strength, fields?.unit).joinToString(" ")
    return Medication(
        slug = "manual-${java.util.UUID.randomUUID()}",
        name = fields?.name.orEmpty(),
        activeSubstance = "",
        description = "",
        maxDailyDose = "",
        barcode = "",
        tags = emptyList(),
        presentations = emptyList(),
        dos = emptyList(),
        donts = emptyList(),
        strength = strength,
        pharmaceuticalForm = fields?.form.orEmpty()
    )
}

@Composable
private fun MedicationRow(
    medication: Medication,
    isSaved: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(medication.name, fontSize = AppTextSize.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                val productDetails = listOf(medication.activeSubstance, medication.strength, medication.pharmaceuticalForm)
                    .filter(String::isNotBlank)
                    .joinToString(" · ")
                if (productDetails.isNotBlank()) {
                    Text(productDetails, fontSize = AppTextSize.body, color = TextSecondary)
                }
                if (medication.requiresRx || isSaved) {
                    Text(
                        when {
                            medication.requiresRx && isSaved -> "Sujeito a receita · Já adicionado"
                            medication.requiresRx -> "Sujeito a receita médica"
                            else -> "Já adicionado"
                        },
                        fontSize = AppTextSize.caption,
                        fontWeight = FontWeight.Medium,
                        color = GreenPrimary
                    )
                }
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = "Ver detalhes", tint = TextSecondary)
        }
        androidx.compose.material3.HorizontalDivider(color = BorderCard)
    }
}
