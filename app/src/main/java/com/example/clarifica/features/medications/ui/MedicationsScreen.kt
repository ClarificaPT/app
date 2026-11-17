package com.example.clarifica.features.medications.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.clarifica.core.ui.components.AppleCard
import com.example.clarifica.core.ui.components.TopBackgroundHeader
import com.example.clarifica.core.ui.components.UlsLogoBadge
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.medications.data.Medication
import com.example.clarifica.navigation.Screen
import java.util.Locale

@Composable
fun MedicationsScreen(
    innerPadding: PaddingValues = PaddingValues(),
    viewModel: MedicationsViewModel = viewModel(),
    onNavigate: (String) -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.scanResultSuccessMessage) {
        viewModel.scanResultSuccessMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearScanMessage()
        }
    }

    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let { err ->
            snackbarHostState.showSnackbar(err)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(BackgroundScreen)
    ) {
        // Background Header Area
        TopBackgroundHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.Transparent,
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.setScannerOpen(true) },
                    containerColor = GreenPrimary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(CornerRadius.pill),
                    elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = "Ler Código de Barras"
                        )
                    },
                    text = {
                        Text(
                            text = "Ler Código de Barras",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = paddingValues.calculateTopPadding(),
                        bottom = innerPadding.calculateBottomPadding()
                    )
            ) {
                // Top Header Content with statusBarsPadding
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            UlsLogoBadge(modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Medicamentos & Farmacologia",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                letterSpacing = (-0.3).sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "💊 Guia de Medicamentos",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary,
                        letterSpacing = (-0.5).sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Consulte posologia, doses máximas e faça scan da embalagem.",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Tab Selector: Catálogo vs Minha Medicação
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(CornerRadius.card))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TabButton(
                            title = "Catálogo Geral",
                            isSelected = viewModel.selectedTab == 0,
                            onClick = { viewModel.selectTab(0) },
                            modifier = Modifier.weight(1f)
                        )
                        TabButton(
                            title = "Minha Medicação (${viewModel.savedMedications.size})",
                            isSelected = viewModel.selectedTab == 1,
                            onClick = { viewModel.selectTab(1) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Search Bar
                    OutlinedTextField(
                        value = viewModel.searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { Text("Pesquisar por nome ou substância ativa...") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Outlined.Search, contentDescription = null, tint = TextSecondary)
                        },
                        trailingIcon = {
                            if (viewModel.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(imageVector = Icons.Filled.Clear, contentDescription = "Limpar", tint = TextSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(CornerRadius.input),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = BorderCard
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tags filter row (only in catalog tab)
                    if (viewModel.selectedTab == 0) {
                        val tags = listOf("dor-e-febre", "analgesicos", "anti-inflamatorios", "antibioticos", "infeccoes")
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                FilterChip(
                                    selected = viewModel.selectedTag == null,
                                    onClick = { viewModel.selectTag(null) },
                                    label = { Text("Todos") },
                                    shape = RoundedCornerShape(CornerRadius.badge),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GreenPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = Color.White
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = viewModel.selectedTag == null,
                                        borderColor = BorderCard,
                                        selectedBorderColor = GreenPrimary
                                    )
                                )
                            }
                            items(tags) { tag ->
                                val tagFormatted = tag.replace("-", " ").replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                                FilterChip(
                                    selected = viewModel.selectedTag == tag,
                                    onClick = { viewModel.selectTag(tag) },
                                    label = { Text(tagFormatted) },
                                    shape = RoundedCornerShape(CornerRadius.badge),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GreenPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = Color.White
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = viewModel.selectedTag == tag,
                                        borderColor = BorderCard,
                                        selectedBorderColor = GreenPrimary
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // List of Medications
                val currentList = if (viewModel.selectedTab == 0) viewModel.medications else viewModel.savedMedications

                if (viewModel.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GreenPrimary)
                    }
                } else if (currentList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        ) {
                            Icon(
                                imageVector = if (viewModel.selectedTab == 0) Icons.Filled.SearchOff else Icons.Filled.BookmarkBorder,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (viewModel.selectedTab == 0) "Nenhum medicamento encontrado." else "A sua lista de medicação guardada está vazia.\nUse o leitor de código de barras para adicionar.",
                                fontSize = 15.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 22.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 20.dp)
                    ) {
                        items(currentList) { medication ->
                            val isSaved = viewModel.savedMedications.any { it.slug == medication.slug }
                            MedicationCard(
                                medication = medication,
                                isSaved = isSaved,
                                onClick = { onNavigate(Screen.MedicationDetail.createRoute(medication.slug)) },
                                onToggleSave = {
                                    if (isSaved) {
                                        viewModel.removeSavedMedication(medication.slug)
                                    } else {
                                        viewModel.promptConfigureMedication(medication)
                                    }
                                }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            }
        }
    }

    // Configure Schedule Dialog
    viewModel.configuringMedication?.let { med ->
        ConfigureMedicationScheduleDialog(
            medication = med,
            onDismiss = { viewModel.closeConfigureMedication() },
            onConfirm = { intervalHours, dosageNote ->
                viewModel.saveMedicationWithSchedule(med, intervalHours, dosageNote)
                onNavigate(Screen.MedicationDetail.createRoute(med.slug))
            }
        )
    }

    // Barcode Scanner Dialog
    if (viewModel.isScannerOpen) {
        BarcodeScannerDialog(
            onDismiss = { viewModel.setScannerOpen(false) },
            onBarcodeScanned = { barcode ->
                viewModel.scanBarcode(barcode)
            }
        )
    }
}

@Composable
fun MedicationCard(
    medication: Medication,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit
) {
    AppleCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = medication.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(CornerRadius.badge),
                        color = GreenContainer
                    ) {
                        Text(
                            text = medication.activeSubstance,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GreenPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = medication.description,
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            IconButton(
                onClick = onToggleSave,
                modifier = Modifier
                    .background(if (isSaved) GreenContainer else Color(0xFFF1F5F9), CircleShape)
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = "Guardar",
                    tint = GreenPrimary
                )
            }
        }
    }
}

@Composable
fun TabButton(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(CornerRadius.button),
        color = if (isSelected) GreenPrimary else Color.Transparent,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else TextSecondary
            )
        }
    }
}
