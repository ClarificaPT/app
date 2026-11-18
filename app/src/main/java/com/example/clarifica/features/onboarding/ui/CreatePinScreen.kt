package com.example.clarifica.features.onboarding.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.R
import com.example.clarifica.core.ui.theme.*


import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.clarifica.features.onboarding.ui.viewmodel.OnboardingViewModel

@Composable
fun CreatePinRoute(
    viewModel: OnboardingViewModel = viewModel(),
    onNavigateToHome: () -> Unit,
    onBackClick: () -> Unit
) {
    val pinSavedSuccess by viewModel.pinSavedSuccess.collectAsState()

    LaunchedEffect(pinSavedSuccess) {
        if (pinSavedSuccess) {
            onNavigateToHome()
        }
    }

    CreatePinScreen(
        onPinCreated = { finalPin ->
            viewModel.savePin(finalPin)
        },
        onBackClick = onBackClick
    )
}

@Composable
fun CreatePinScreen(
    onPinCreated: (String) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    var isConfirmingStep by remember { mutableStateOf(false) }
    var firstPin by remember { mutableStateOf("") }
    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Handle when 6 digits are entered for step 1 or step 2
    LaunchedEffect(enteredPin) {
        if (enteredPin.length == 6) {
            if (!isConfirmingStep) {
                // Step 1 completed -> move to confirmation step
                firstPin = enteredPin
                enteredPin = ""
                isConfirmingStep = true
                errorMessage = null
            } else {
                // Step 2 completed -> check if matches step 1
                if (enteredPin == firstPin) {
                    onPinCreated(firstPin)
                } else {
                    errorMessage = "Os PINs introduzidos não coincidem. Tente novamente."
                    isConfirmingStep = false
                    firstPin = ""
                    enteredPin = ""
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header Row: Back Arrow + Centered Title
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            IconButton(
                onClick = {
                    if (isConfirmingStep) {
                        isConfirmingStep = false
                        firstPin = ""
                        enteredPin = ""
                        errorMessage = null
                    } else {
                        onBackClick()
                    }
                },
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Voltar",
                    tint = GreenPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = "ULS BARCELOS/ESPOSENDE",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = GreenPrimary,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Center Lock Illustration (pin_lock.png)
        Box(
            modifier = Modifier
                .size(190.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawOval(
                    color = GreenContainer.copy(alpha = 0.75f),
                    topLeft = Offset(size.width * 0.1f, size.height * 0.15f),
                    size = Size(size.width * 0.8f, size.height * 0.75f)
                )
            }

            Image(
                painter = painterResource(id = R.drawable.pin_lock),
                contentDescription = "Cadeado de segurança",
                modifier = Modifier.fillMaxHeight(0.88f),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title & Subtitle based on step
        Text(
            text = if (isConfirmingStep) "Confirmar PIN" else "Criar PIN",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isConfirmingStep) {
                "Insira novamente o seu código de 6 dígitos\npara confirmar."
            } else {
                "Crie um código de 6 dígitos\npara proteger o acesso à aplicação."
            },
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 21.sp
        )

        // Error message if pins did not match
        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            errorMessage?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = msg,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFD32F2F),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 6 PIN Indicator Dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until 6) {
                val isFilled = i < enteredPin.length
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .then(
                            if (isFilled) {
                                Modifier.background(GreenPrimary, CircleShape)
                            } else {
                                Modifier.border(2.dp, GreenAccent.copy(alpha = 0.7f), CircleShape)
                            }
                        )
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Custom Numeric Keypad
        NumericKeypad(
            onDigitClick = { digit ->
                if (enteredPin.length < 6) {
                    enteredPin += digit
                }
            },
            onDeleteClick = {
                if (enteredPin.isNotEmpty()) {
                    enteredPin = enteredPin.dropLast(1)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun NumericKeypad(
    onDigitClick: (String) -> Unit,
    onDeleteClick: () -> Unit
) {
    val keypadButtons = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "delete")
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        keypadButtons.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { key ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        if (key.isNotEmpty()) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(26.dp))
                                    .clickable {
                                        if (key == "delete") onDeleteClick() else onDigitClick(key)
                                    },
                                color = Color(0xFFF2F4F5),
                                shape = RoundedCornerShape(26.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    if (key == "delete") {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                            contentDescription = "Apagar",
                                            tint = TextPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Text(
                                            text = key,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CreatePinScreenPreview() {
    ClarificaTheme {
        CreatePinScreen()
    }
}
