package com.example.clarifica.features.more.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.*

@Composable
fun MoreScreen(
    innerPadding: PaddingValues = PaddingValues(),
    viewModel: SettingsViewModel = hiltViewModel(),
    onSignOut: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    var showHomeLayout by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showEmergencyDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinMessage by remember { mutableStateOf<String?>(null) }

    SubpageLayout(title = "Definições", onBackClick = onBackClick) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.l)
        ) {
            Text("Personalizar a aplicação", fontSize = AppTextSize.heading, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Ajuste a apresentação e consulte as opções da sua conta.", fontSize = AppTextSize.body, color = TextSecondary)
                    // Section 1: Appearance & Accessibility
                    SettingsSectionHeader(title = "Aparência & Acessibilidade")
                    Card(
                        shape = RoundedCornerShape(CornerRadius.largeCard),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.linearGradient(listOf(BorderCard, BorderCard))
                        )
                    ) {
                        Column {
                            SettingsSwitchItem(
                                icon = Icons.Filled.DarkMode,
                                title = "Modo Escuro",
                                subtitle = if (viewModel.isDarkTheme) "Tema escuro ativo" else "Tema claro ativo",
                                checked = viewModel.isDarkTheme,
                                onCheckedChange = { viewModel.toggleDarkTheme(it) }
                            )
                            HorizontalDivider(color = BorderCard, thickness = 1.dp, modifier = Modifier.padding(start = 52.dp))
                            SettingsSwitchItem(
                                icon = Icons.Filled.Visibility,
                                title = "Modo Daltónico",
                                subtitle = "Contraste otimizado e paleta acessível",
                                checked = viewModel.isColorBlindMode,
                                onCheckedChange = { viewModel.toggleColorBlindMode(it) }
                            )
                            HorizontalDivider(color = BorderCard, thickness = 1.dp, modifier = Modifier.padding(start = 52.dp))
                            SettingsSwitchItem(
                                icon = Icons.Filled.Accessibility,
                                title = "Modo simplificado",
                                subtitle = "Texto maior e menos informação no início",
                                checked = viewModel.simplifiedMode,
                                onCheckedChange = viewModel::toggleSimplifiedMode
                            )
                            HorizontalDivider(color = BorderCard, thickness = 1.dp, modifier = Modifier.padding(start = 52.dp))
                            SettingsClickableItem(
                                icon = Icons.Filled.Dashboard,
                                title = "Personalizar início",
                                subtitle = "Organizar e escolher as secções",
                                onClick = { showHomeLayout = true }
                            )
                            HorizontalDivider(color = BorderCard, modifier = Modifier.padding(start = 52.dp))
                            SettingsClickableItem(
                                icon = Icons.Filled.FormatSize,
                                title = "Tamanho da letra",
                                subtitle = when (viewModel.fontScale) {
                                    1.15f -> "Grande (115%)"
                                    1.3f -> "Muito Grande (130%)"
                                    else -> "Normal (100%)"
                                },
                                onClick = { showFontDialog = true }
                            )
                        }
                    }

                    // Section 2: Security & Emergency
                    SettingsSectionHeader(title = "Segurança & Emergência")
                    Card(
                        shape = RoundedCornerShape(CornerRadius.largeCard),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.linearGradient(listOf(BorderCard, BorderCard))
                        )
                    ) {
                        Column {
                            SettingsClickableItem(
                                icon = Icons.Filled.LockReset,
                                title = "Alterar Código PIN",
                                subtitle = "Atualize o seu código de acesso de 6 dígitos",
                                onClick = {
                                    pinMessage = null
                                    showPinDialog = true
                                }
                            )
                            HorizontalDivider(color = BorderCard, thickness = 1.dp, modifier = Modifier.padding(start = 52.dp))
                            SettingsClickableItem(
                                icon = Icons.Filled.LocalHospital,
                                title = "Contacto de Emergência (ICE)",
                                subtitle = viewModel.emergencyContact,
                                onClick = { showEmergencyDialog = true }
                            )
                        }
                    }

                    // Section 3: About & Clinical Validation
                    SettingsSectionHeader(title = "Sobre & Credenciação")
                    Card(
                        shape = RoundedCornerShape(CornerRadius.largeCard),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.linearGradient(listOf(BorderCard, BorderCard))
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.Verified, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = "Clarifica - Centro de Saúde Digital", fontSize = AppTextSize.body, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(text = "Versão 1.0.0 • Validação ULS & SNS", fontSize = AppTextSize.caption, color = TextSecondary)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Plataforma oficial de apoio ao cidadão, telemedicina preventiva e gestão farmacológica segura.",
                                fontSize = AppTextSize.caption,
                                color = TextSecondary
                            )
                        }
                    }

                    // Section 4: Account / Sign Out
                    SettingsSectionHeader(title = "Conta")
                    Card(
                        shape = RoundedCornerShape(CornerRadius.largeCard),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.linearGradient(listOf(BorderCard, BorderCard))
                        )
                    ) {
                        SettingsClickableItem(
                            icon = Icons.AutoMirrored.Filled.Logout,
                            title = "Terminar Sessão",
                            subtitle = "Terminar a sessão atual na aplicação",
                            onClick = {
                                viewModel.signOut {
                                    onSignOut()
                                }
                            }
                        )
                    }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Font Scale Dialog
    if (showHomeLayout) HomeLayoutDialog { showHomeLayout = false }
    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            title = { Text("Tamanho da letra") },
            text = {
                Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Spacing.s)
                ) {
                    Text("Escolha o tamanho mais confortável para ler.", color = TextSecondary)
                    listOf("Normal" to 1f, "Grande" to 1.15f, "Muito grande" to 1.3f).forEach { (label, scale) ->
                        val selected = viewModel.fontScale == scale
                        Row(
                            Modifier.fillMaxWidth()
                                .selectable(selected = selected, role = Role.RadioButton) {
                                    viewModel.updateFontScale(scale)
                                    showFontDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.m)
                        ) {
                            RadioButton(selected = selected, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = GreenPrimary))
                            Text(label, color = TextPrimary, fontSize = AppTextSize.title)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontDialog = false }) { Text("Fechar") }
            }
        )
    }

    // Emergency Contact Dialog
    if (showEmergencyDialog) {
        var tempContact by remember { mutableStateOf(viewModel.emergencyContact) }
        AlertDialog(
            onDismissRequest = { showEmergencyDialog = false },
            title = { Text("Contacto de Emergência (ICE)") },
            text = {
                Column {
                    Text("Contacto direto para situações urgentes:", fontSize = AppTextSize.caption, color = TextSecondary)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = tempContact,
                        onValueChange = { tempContact = it },
                        label = { Text("Nome / Telefone") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateEmergencyContact(tempContact)
                        showEmergencyDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = OnGreenPrimary)
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmergencyDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // PIN Dialog
    if (showPinDialog) {
        var oldPin by remember { mutableStateOf("") }
        var newPin by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Alterar Código PIN") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
                    Text("Introduza o PIN atual e o novo código de 6 dígitos.", fontSize = AppTextSize.caption, color = TextSecondary)
                    OutlinedTextField(
                        value = oldPin,
                        onValueChange = { if (it.length <= 6) oldPin = it },
                        label = { Text("PIN Atual") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 6) newPin = it },
                        label = { Text("Novo PIN (6 dígitos)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    pinMessage?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = AppTextSize.caption)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPinDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = OnGreenPrimary)
                ) {
                    Text("Atualizar PIN")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = AppTextSize.title,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
    )
}

@Composable
fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = GreenContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(text = title, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text(text = subtitle, fontSize = AppTextSize.body, color = TextSecondary)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnGreenPrimary,
                checkedTrackColor = GreenPrimary
            )
        )
    }
}

@Composable
fun SettingsClickableItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = GreenContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(text = title, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text(text = subtitle, fontSize = AppTextSize.body, color = TextSecondary)
            }
        }
        Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
    }
}
