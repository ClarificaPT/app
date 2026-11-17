package com.example.clarifica.features.more.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.clarifica.core.ui.components.AppleCard
import com.example.clarifica.core.ui.components.TopBackgroundHeader
import com.example.clarifica.core.ui.components.UlsLogoBadge
import com.example.clarifica.core.ui.theme.*

@Composable
fun MoreScreen(
    innerPadding: PaddingValues = PaddingValues(),
    viewModel: SettingsViewModel = viewModel()
) {
    var showFontDialog by remember { mutableStateOf(false) }
    var showEmergencyDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier.fillMaxSize().background(BackgroundScreen)
    ) {
        TopBackgroundHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Header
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
                            text = "Preferências do Sistema",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            letterSpacing = (-0.3).sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "⚙️ Definições & Acessibilidade",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary,
                    letterSpacing = (-0.5).sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Personalize o aspeto visual, tamanhos de letra, PIN e contactos de emergência.",
                    fontSize = 14.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Scrollable Settings List (iOS Style)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Section 1: Appearance & Accessibility
                SettingsSectionHeader(title = "Aparência & Acessibilidade")
                AppleCard {
                    Column {
                        SettingsSwitchItem(
                            icon = Icons.Filled.DarkMode,
                            title = "Modo Escuro",
                            subtitle = "Tema escuro para poupar bateria e conforto visual",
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
                        SettingsClickableItem(
                            icon = Icons.Filled.FormatSize,
                            title = "Tamanho do Conteúdo",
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
                AppleCard {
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
                AppleCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.Verified, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = "Clarifica - Centro de Saúde Digital", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text(text = "Versão 1.0.0 • Validação ULS & SNS", fontSize = 13.sp, color = TextSecondary)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Plataforma oficial de apoio ao cidadão, telemedicina preventiva e gestão farmacológica segura.",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // Font Scale Dialog
    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            containerColor = Color.White,
            title = { Text("Tamanho do Conteúdo", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Normal (100%)" to 1.0f,
                        "Grande (115%)" to 1.15f,
                        "Muito Grande (130%)" to 1.3f
                    ).forEach { (label, scale) ->
                        Surface(
                            onClick = {
                                viewModel.updateFontScale(scale)
                                showFontDialog = false
                            },
                            shape = RoundedCornerShape(CornerRadius.input),
                            color = if (viewModel.fontScale == scale) GreenContainer else Color.Transparent,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = label,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (viewModel.fontScale == scale) GreenPrimary else TextPrimary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontDialog = false }) {
                    Text("Fechar", color = GreenPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Change PIN Dialog
    if (showPinDialog) {
        var currentPinInput by remember { mutableStateOf("") }
        var newPinInput by remember { mutableStateOf("") }
        var confirmPinInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = Color.White,
            title = { Text("Alterar Código PIN", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (pinMessage != null) {
                        Text(text = pinMessage!!, fontSize = 13.sp, color = Color(0xFFD32F2F), fontWeight = FontWeight.Medium)
                    }
                    Text("PIN Atual:", fontSize = 13.sp, color = TextSecondary)
                    OutlinedTextField(
                        value = currentPinInput,
                        onValueChange = { if (it.length <= 6) currentPinInput = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(CornerRadius.input),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenPrimary, unfocusedBorderColor = BorderCard),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Novo PIN (6 dígitos):", fontSize = 13.sp, color = TextSecondary)
                    OutlinedTextField(
                        value = newPinInput,
                        onValueChange = { if (it.length <= 6) newPinInput = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(CornerRadius.input),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenPrimary, unfocusedBorderColor = BorderCard),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Confirmar Novo PIN:", fontSize = 13.sp, color = TextSecondary)
                    OutlinedTextField(
                        value = confirmPinInput,
                        onValueChange = { if (it.length <= 6) confirmPinInput = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(CornerRadius.input),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenPrimary, unfocusedBorderColor = BorderCard),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!viewModel.verifyPin(currentPinInput)) {
                            pinMessage = "O PIN atual está incorreto."
                        } else if (newPinInput.length != 6) {
                            pinMessage = "O novo PIN deve ter exatamente 6 dígitos."
                        } else if (newPinInput != confirmPinInput) {
                            pinMessage = "Os novos PINs não coincidem."
                        } else {
                            viewModel.updatePin(newPinInput)
                            showPinDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                    shape = RoundedCornerShape(CornerRadius.button)
                ) {
                    Text("Atualizar PIN", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }

    // Emergency Contact Dialog
    if (showEmergencyDialog) {
        var textInput by remember { mutableStateOf(viewModel.emergencyContact) }
        AlertDialog(
            onDismissRequest = { showEmergencyDialog = false },
            containerColor = Color.White,
            title = { Text("Contacto de Emergência", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Insira o número ou contacto de emergência pessoal ou institucional (ICE):", fontSize = 13.sp, color = TextSecondary)
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        singleLine = true,
                        shape = RoundedCornerShape(CornerRadius.input),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenPrimary, unfocusedBorderColor = BorderCard),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateEmergencyContact(textInput)
                        showEmergencyDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                    shape = RoundedCornerShape(CornerRadius.button)
                ) {
                    Text("Guardar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmergencyDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = TextSecondary,
        letterSpacing = 0.5.sp,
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
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = GreenContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, fontSize = 12.sp, color = TextSecondary, maxLines = 1)
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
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
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GreenContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = icon, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = subtitle, fontSize = 12.sp, color = TextSecondary, maxLines = 1)
                }
            }
            Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
        }
    }
}
