package com.example.clarifica.features.more.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.AppTextSize
import com.example.clarifica.core.ui.theme.GreenAccent
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.features.auth.ui.NumericKeypad
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException

private enum class PinChangeStep {
    CURRENT,
    NEW,
    CONFIRM,
    COMPLETE
}

@Composable
fun ChangePinScreen(
    onBackClick: () -> Unit,
    onPinUpdated: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    var step by remember { mutableStateOf(PinChangeStep.CURRENT) }
    var enteredPin by remember { mutableStateOf("") }
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    LaunchedEffect(enteredPin, step) {
        if (enteredPin.length != 6 || isBusy || step == PinChangeStep.COMPLETE) return@LaunchedEffect
        isBusy = true
        try {
            when (step) {
                PinChangeStep.CURRENT -> when (val result = viewModel.verifyCurrentPin(enteredPin)) {
                    PinChangeResult.CurrentPinVerified -> {
                        currentPin = enteredPin
                        enteredPin = ""
                        errorMessage = null
                        step = PinChangeStep.NEW
                    }
                    is PinChangeResult.InvalidCurrentPin -> {
                        errorMessage = "PIN incorreto. Restam ${result.remainingAttempts} tentativas."
                        enteredPin = ""
                    }
                    is PinChangeResult.LockedOut -> {
                        errorMessage = "Demasiadas tentativas. Aguarde ${result.remainingSeconds} s."
                        enteredPin = ""
                    }
                    PinChangeResult.NoPinConfigured -> {
                        errorMessage = "Não existe um PIN configurado para esta conta."
                        enteredPin = ""
                    }
                    PinChangeResult.NoActiveUser -> {
                        errorMessage = "Não foi possível identificar a conta atual."
                        enteredPin = ""
                    }
                    PinChangeResult.Updated -> Unit
                }

                PinChangeStep.NEW -> {
                    if (enteredPin == currentPin) {
                        errorMessage = "Escolha um PIN diferente do atual."
                        enteredPin = ""
                    } else {
                        newPin = enteredPin
                        enteredPin = ""
                        errorMessage = null
                        step = PinChangeStep.CONFIRM
                    }
                }

                PinChangeStep.CONFIRM -> {
                    if (enteredPin != newPin) {
                        errorMessage = "Os PINs não coincidem. Introduza novamente o novo PIN."
                        enteredPin = ""
                        step = PinChangeStep.NEW
                    } else {
                        when (val result = viewModel.changePin(currentPin, newPin)) {
                            PinChangeResult.Updated -> {
                                errorMessage = null
                                enteredPin = ""
                                step = PinChangeStep.COMPLETE
                            }
                            is PinChangeResult.InvalidCurrentPin -> {
                                errorMessage = "PIN atual incorreto. Restam ${result.remainingAttempts} tentativas."
                                enteredPin = ""
                                step = PinChangeStep.CURRENT
                            }
                            is PinChangeResult.LockedOut -> {
                                errorMessage = "Demasiadas tentativas. Aguarde ${result.remainingSeconds} s."
                                enteredPin = ""
                                step = PinChangeStep.CURRENT
                            }
                            PinChangeResult.NoPinConfigured -> {
                                errorMessage = "Não existe um PIN configurado para esta conta."
                                enteredPin = ""
                                step = PinChangeStep.CURRENT
                            }
                            PinChangeResult.NoActiveUser -> {
                                errorMessage = "Não foi possível identificar a conta atual."
                                enteredPin = ""
                            }
                            PinChangeResult.CurrentPinVerified -> Unit
                        }
                    }
                }

                PinChangeStep.COMPLETE -> Unit
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            errorMessage = "Não foi possível atualizar o PIN. Tente novamente."
            enteredPin = ""
        } finally {
            isBusy = false
        }
    }

    LaunchedEffect(step) {
        if (step == PinChangeStep.COMPLETE) {
            delay(900)
            onPinUpdated()
        }
    }

    val title = when (step) {
        PinChangeStep.CURRENT -> "PIN atual"
        PinChangeStep.NEW -> "Novo PIN"
        PinChangeStep.CONFIRM -> "Confirmar PIN"
        PinChangeStep.COMPLETE -> "PIN atualizado"
    }
    val instruction = when (step) {
        PinChangeStep.CURRENT -> "Introduza o código atual para continuar."
        PinChangeStep.NEW -> "Escolha um novo código de 6 dígitos."
        PinChangeStep.CONFIRM -> "Introduza novamente o novo código."
        PinChangeStep.COMPLETE -> "O seu código de acesso foi alterado."
    }

    SubpageLayout(title = "Alterar PIN", onBackClick = onBackClick) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))
            Text(
                text = title,
                fontSize = AppTextSize.heading,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = instruction,
                fontSize = AppTextSize.body,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(6) { index ->
                    val filled = index < enteredPin.length || step == PinChangeStep.COMPLETE
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .then(
                                if (filled) Modifier.background(GreenPrimary, CircleShape)
                                else Modifier.border(2.dp, GreenAccent.copy(alpha = 0.75f), CircleShape)
                            )
                    )
                }
            }

            if (errorMessage != null) {
                Spacer(Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFF1F0)
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        color = Color(0xFF9B1C1C),
                        fontSize = AppTextSize.body,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

            Spacer(Modifier.weight(1f))
            if (isBusy || step == PinChangeStep.COMPLETE) {
                CircularProgressIndicator(color = GreenPrimary)
            } else {
                NumericKeypad(
                    onDigitClick = { digit ->
                        if (enteredPin.length < 6) {
                            enteredPin += digit
                            errorMessage = null
                        }
                    },
                    onDeleteClick = {
                        if (enteredPin.isNotEmpty()) {
                            enteredPin = enteredPin.dropLast(1)
                            errorMessage = null
                        }
                    }
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
