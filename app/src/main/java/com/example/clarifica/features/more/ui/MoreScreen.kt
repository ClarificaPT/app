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
import com.example.clarifica.core.ui.components.PageHeader
import com.example.clarifica.core.ui.theme.*

@Composable
fun MoreScreen(
    innerPadding: PaddingValues = PaddingValues(),
    viewModel: SettingsViewModel = hiltViewModel(),
    onSignOut: () -> Unit = {}
) {
    var showFontDialog by remember { mutableStateOf(false) }
    var showEmergencyDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier.fillMaxSize().background(BackgroundScreen)
    ) {
        PageHeader(
            title = "Mais",
            subtitle = "Personalize o aspeto visual, tamanhos de letra, PIN e contactos de emergência."
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Spacer(modifier = Modifier.height(200.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
                color = BackgroundScreen
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Section 1: Appearance & Accessibility
                    SettingsSectionHeader(title = "Aparência & Acessibilidade")
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.linearGradient(listOf(BorderCard, BorderCard))
                        )
                    ) {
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
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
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
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.linearGradient(listOf(BorderCard, BorderCard))
                        )
                    ) {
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
                                color = TextSecondary
                            )
                        }
                    }

                    // Section 4: Account / Sign Out
                    SettingsSectionHeader(title = "Conta")
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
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

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }

    // Font Scale Dialog
    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            title = { Text("Tamanho da Letra (Acessibilidade)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Escolha a dimensão ideal para leitura confortável:")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ElevatedButton(
                            onClick = {
                                viewModel.updateFontScale(1.0f)
                                showFontDialog = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("100%")
                        }
                        ElevatedButton(
                            onClick = {
                                viewModel.updateFontScale(1.15f)
                                showFontDialog = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("115%")
                        }
                        ElevatedButton(
                            onClick = {
                                viewModel.updateFontScale(1.3f)
                                showFontDialog = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("130%")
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
                    Text("Contacto direto para situações urgentes:", fontSize = 13.sp, color = TextSecondary)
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
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.White)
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
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Introduza o PIN atual e o novo código de 6 dígitos.", fontSize = 13.sp, color = TextSecondary)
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
                        Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPinDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.White)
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
        fontSize = 17.sp,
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
                Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(text = subtitle, fontSize = 12.sp, color = TextSecondary)
            }
        }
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
                Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(text = subtitle, fontSize = 12.sp, color = TextSecondary)
            }
        }
        Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
    }
}
