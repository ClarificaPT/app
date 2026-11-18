package com.example.clarifica.features.onboarding.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.clarifica.features.onboarding.ui.steps.AgeStepContent
import com.example.clarifica.features.onboarding.ui.steps.GenderStepContent
import com.example.clarifica.features.onboarding.ui.steps.PinStepContent
import com.example.clarifica.features.onboarding.ui.steps.BiometricStepContent
import com.example.clarifica.core.ui.data.security.BiometricHelper
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity

import android.widget.Toast

data class OnboardingPage(
    val topHeaderTitle: String,
    val title: String,
    val subtitle: String,
    val imageResId: Int,
    val buttonText: String,
    val bottomFooterText: String? = null
)

val onboardingPages = listOf(
    OnboardingPage(
        topHeaderTitle = "ULS BARCELOS/ESPOSENDE",
        title = "A sua saúde,\ncom mais informação.",
        subtitle = "Uma aplicação para aprender,\nprevenir e cuidar melhor de si.",
        imageResId = R.drawable.onboarding_elderly,
        buttonText = "Começar"
    ),
    OnboardingPage(
        topHeaderTitle = "CONHEÇA A APLICAÇÃO",
        title = "Tudo o que precisa\npara cuidar melhor\nda sua saúde.",
        subtitle = "Explore conteúdos simples e úteis\npara o ajudar no dia a dia.",
        imageResId = R.drawable.onboarding_learn_book,
        buttonText = "Continuar",
        bottomFooterText = "Pode explorar estas funcionalidades quando quiser."
    ),
    OnboardingPage(
        topHeaderTitle = "GESTÃO DE MEDICAÇÃO",
        title = "Guarde a sua medicação\ncom total segurança.",
        subtitle = "Os seus dados são privados e ficam guardados apenas no seu telemóvel.",
        imageResId = R.drawable.onboarding_medication,
        buttonText = "Continuar",
        bottomFooterText = "Pode explorar estas funcionalidades quando quiser."
    )
)

@Composable
fun OnboardingScreen(
    activity: FragmentActivity,
    onFinish: (gender: String, age: Int, finalPin: String, useBiometrics: Boolean) -> Unit = { _, _, _, _ -> }
) {
    var currentStep by remember { mutableIntStateOf(0) }
    
    // State to hold user choices
    var selectedGender by remember { mutableStateOf<String?>(null) }
    var ageInput by remember { mutableStateOf("") }

    // PIN State
    var firstPin by remember { mutableStateOf("") }
    var enteredPin by remember { mutableStateOf("") }
    var isConfirmingPin by remember { mutableStateOf(false) }
    var pinErrorMessage by remember { mutableStateOf<String?>(null) }
    
    // Context for Biometrics (O Activity agora vem injetado de cima)
    val context = LocalContext.current
    
    val totalSteps = 7 // 3 intro + 1 gender + 1 age + 1 PIN + 1 Biometrics

    // Handle PIN input completion
    LaunchedEffect(enteredPin) {
        if (currentStep == 5 && enteredPin.length == 6) {
            if (!isConfirmingPin) {
                // Step 1 of PIN completed
                firstPin = enteredPin
                enteredPin = ""
                isConfirmingPin = true
                pinErrorMessage = null
            } else {
                // Step 2 of PIN completed
                if (enteredPin == firstPin) {
                    // SE ACERTOU O PIN, AVANÇA PARA A PERGUNTA DA BIOMETRIA (Passo 6)
                    currentStep++
                } else {
                    // SE ERRAR O PIN, MOSTRA ERRO MAS VOLTA AO INÍCIO DA CRIAÇÃO DO PIN!
                    pinErrorMessage = "Os PINs não coincidem. Tente novamente."
                    // Pequeno delay ou reset imediato
                    isConfirmingPin = false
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
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
                // Left side: Either Back Button or Top Header Title
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (currentStep > 0) {
                    IconButton(
                        onClick = {
                            if (currentStep == 5 && isConfirmingPin) {
                                isConfirmingPin = false
                                firstPin = ""
                                enteredPin = ""
                                pinErrorMessage = null
                            } else {
                                currentStep--
                            }
                        },
                        modifier = Modifier
                            .size(24.dp)
                            .padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Voltar",
                            tint = GreenPrimary
                        )
                    }
                }
                
                Text(
                    text = if (currentStep < 3) onboardingPages[currentStep].topHeaderTitle else if (currentStep == 6) "BIOMETRIA" else "PERFIL",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary
                )
            }

            Text(
                text = "${currentStep + 1} de 7",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Progress Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 0 until 7) {
                val isActive = i <= currentStep
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(
                            color = if (isActive) GreenPrimary else Color(0xFFE2EBE6),
                            shape = RoundedCornerShape(50)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Content Area with Animation
        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    if (targetState > initialState) {
                        // Moving forward: slide in from right, slide out to left
                        (slideInHorizontally(animationSpec = tween(300)) { width -> width } + fadeIn(tween(300))) togetherWith
                        (slideOutHorizontally(animationSpec = tween(300)) { width -> -width } + fadeOut(tween(300)))
                    } else {
                        // Moving backward: slide in from left, slide out to right
                        (slideInHorizontally(animationSpec = tween(300)) { width -> -width } + fadeIn(tween(300))) togetherWith
                        (slideOutHorizontally(animationSpec = tween(300)) { width -> width } + fadeOut(tween(300)))
                    }
                },
                label = "onboarding_step_animation"
            ) { targetStep ->
                when (targetStep) {
                    0, 1, 2 -> IntroStepContent(page = onboardingPages[targetStep])
                    3 -> GenderStepContent(
                        selectedGender = selectedGender,
                        onGenderSelect = { selectedGender = it }
                    )
                    4 -> AgeStepContent(
                        ageInput = ageInput,
                        onAgeChange = { ageInput = it }
                    )
                    5 -> PinStepContent(
                        enteredPin = enteredPin,
                        isConfirmingStep = isConfirmingPin,
                        errorMessage = pinErrorMessage,
                        onDigitClick = { digit ->
                            if (enteredPin.length < 6) enteredPin += digit
                        },
                        onDeleteClick = {
                            if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                        }
                    )
                    6 -> BiometricStepContent(
                        onAcceptBiometrics = {
                            Log.d("BiometricHelper", "Botão 'Sim, usar biometria' clicado.")
                            val canAuth = BiometricHelper.canAuthenticate(context)
                            Log.d("BiometricHelper", "canAuthenticate result: $canAuth")
                            
                            if (canAuth) {
                                Log.d("BiometricHelper", "Vai chamar showBiometricPrompt()")
                                BiometricHelper.showBiometricPrompt(
                                    activity = activity,
                                    onSuccess = {
                                        Log.d("BiometricHelper", "showBiometricPrompt: onSuccess()")
                                        Toast.makeText(context, "Biometria ativada com sucesso!", Toast.LENGTH_SHORT).show()
                                        onFinish(selectedGender!!, ageInput.toInt(), firstPin, true)
                                    },
                                    onError = { err ->
                                        Log.e("BiometricHelper", "showBiometricPrompt: onError() -> $err")
                                        Toast.makeText(context, "Falha na biometria: $err", Toast.LENGTH_LONG).show()
                                        onFinish(selectedGender!!, ageInput.toInt(), firstPin, false)
                                    }
                                )
                            } else {
                                Log.e("BiometricHelper", "Abortou. Hardware ou permissão falharam.")
                                Toast.makeText(context, "Biometria indisponível no dispositivo.", Toast.LENGTH_LONG).show()
                                onFinish(selectedGender!!, ageInput.toInt(), firstPin, false)
                            }
                        },
                        onSkipBiometrics = {
                            Log.d("BiometricHelper", "Botão 'Não, usar apenas PIN' clicado.")
                            onFinish(selectedGender!!, ageInput.toInt(), firstPin, false)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Button (Hidden on PIN screen and Biometric Screen as they have custom buttons)
        if (currentStep < 5) {
            val isNextEnabled = when (currentStep) {
                3 -> selectedGender != null
                4 -> ageInput.toIntOrNull()?.let { it in 1..120 } ?: false
                else -> true
            }

            Button(
                onClick = { currentStep++ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenPrimary,
                    disabledContainerColor = GreenAccent
                ),
                shape = RoundedCornerShape(28.dp),
                enabled = isNextEnabled
            ) {
                Text(
                    text = if (currentStep < 3) onboardingPages[currentStep].buttonText else "Continuar",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Footer Text (only for intro pages)
            if (currentStep < 3 && onboardingPages[currentStep].bottomFooterText != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = onboardingPages[currentStep].bottomFooterText!!,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Spacer(modifier = Modifier.height(30.dp)) // Maintain height if no footer
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun IntroStepContent(page: OnboardingPage) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = page.title,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            lineHeight = 34.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = page.subtitle,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize(0.85f)) {
                drawOval(color = GreenContainer.copy(alpha = 0.75f))
            }
            Image(
                painter = painterResource(id = page.imageResId),
                contentDescription = null,
                modifier = Modifier.fillMaxHeight(0.92f),
                contentScale = ContentScale.Fit
            )
        }
    }
}






@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OnboardingScreenPreview() {
    // ClarificaTheme {
    //    OnboardingScreen()
    // }
}

