package com.example.clarifica.features.onboarding.ui

import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CustomCredential
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.clarifica.R
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.onboarding.ui.steps.AgeStepContent
import com.example.clarifica.features.onboarding.ui.steps.GenderStepContent
import com.example.clarifica.features.onboarding.ui.viewmodel.OnboardingViewModel
import com.example.clarifica.navigation.Screen
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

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

private fun isNetworkException(e: Throwable): Boolean {
    val msg = e.localizedMessage?.lowercase() ?: ""
    return e is UnknownHostException ||
            e is SocketTimeoutException ||
            e is IOException ||
            msg.contains("network") ||
            msg.contains("internet") ||
            msg.contains("unable to resolve host")
}

@Composable
fun OnboardingScreen(
    activity: FragmentActivity,
    viewModel: OnboardingViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit = {}
) {
    var flowMode by remember { mutableStateOf<String?>(null) }
    var currentStep by remember { mutableIntStateOf(0) }

    var selectedGender by remember { mutableStateOf<String?>(null) }
    var ageInput by remember { mutableStateOf("") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val totalSteps = 6 // 3 intro + gender + age + google signup

    suspend fun getIdTokenFromGoogle(): String? {
        return try {
            val credentialManager = CredentialManager.create(context)
            val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
            val serverClientId = if (resId != 0) context.resources.getString(resId) else ""

            if (serverClientId.isBlank()) {
                Toast.makeText(context, "Erro: Configuração do Google Sign-In em falta (default_web_client_id).", Toast.LENGTH_LONG).show()
                return null
            }

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(request = request, context = context)
            val credential = result.credential

            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                googleIdTokenCredential.idToken
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("GoogleSignIn", "Erro no Google Sign-In: ${e.localizedMessage}", e)
            val msg = if (isNetworkException(e)) {
                "Sem ligação à internet. Verifique a sua conexão Wi-Fi ou dados móveis e tente novamente."
            } else {
                "Erro de autenticação Google: ${e.localizedMessage}"
            }
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            null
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
        if (flowMode != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (currentStep > 0) {
                                currentStep--
                            } else {
                                flowMode = null
                            }
                        },
                        modifier = Modifier.size(24.dp).padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Voltar",
                            tint = GreenPrimary
                        )
                    }

                    Text(
                        text = if (currentStep < 3) onboardingPages[currentStep].topHeaderTitle
                        else if (currentStep == 5) "CONTA GOOGLE"
                        else "PERFIL",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                }

                Text(
                    text = "${currentStep + 1} de $totalSteps",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (i in 0 until totalSteps) {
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
        }

        Box(modifier = Modifier.weight(1f)) {
            if (flowMode == null) {
                WelcomeChoiceScreen(
                    onExistingAccountClick = {
                        coroutineScope.launch {
                            val token = getIdTokenFromGoogle()
                            if (token != null) {
                                viewModel.signInExistingWithGoogle(
                                    idToken = token,
                                    onSuccess = { uid, hasPin ->
                                        if (hasPin) {
                                            onNavigate(Screen.Unlock.route)
                                        } else {
                                            onNavigate(Screen.CreatePin.createRoute(uid))
                                        }
                                    },
                                    onError = { msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                )
                            }
                        }
                    },
                    onCreateAccountClick = {
                        flowMode = "SIGN_UP"
                        currentStep = 0
                    }
                )
            } else {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        (slideInHorizontally(animationSpec = tween(300)) { width -> width } + fadeIn(tween(300))) togetherWith
                                (slideOutHorizontally(animationSpec = tween(300)) { width -> -width } + fadeOut(tween(300)))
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
                        5 -> GoogleSignUpStepContent(
                            isAuthenticating = viewModel.isAuthenticating,
                            errorMessage = viewModel.authErrorMessage,
                            onGoogleClick = {
                                coroutineScope.launch {
                                    val token = getIdTokenFromGoogle()
                                    if (token != null) {
                                        viewModel.signUpWithGoogle(
                                            idToken = token,
                                            gender = selectedGender ?: "Outro",
                                            age = ageInput.toIntOrNull() ?: 25,
                                            onSuccess = { uid ->
                                                onNavigate(Screen.CreatePin.createRoute(uid))
                                            },
                                            onError = { msg ->
                                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                            }
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (flowMode == "SIGN_UP" && currentStep < 5) {
            val isNextEnabled = when (currentStep) {
                3 -> selectedGender != null
                4 -> ageInput.toIntOrNull()?.let { it in 1..120 } ?: false
                else -> true
            }

            Button(
                onClick = {
                    if (currentStep == 4) {
                        viewModel.saveStepProfileData(selectedGender ?: "Outro", ageInput.toIntOrNull() ?: 25)
                    }
                    currentStep++
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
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
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun WelcomeChoiceScreen(
    onExistingAccountClick: () -> Unit,
    onCreateAccountClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Bem-vindo à Clarifica",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Como deseja prosseguir?",
            fontSize = 16.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onExistingAccountClick,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
            shape = RoundedCornerShape(28.dp)
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Login, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Já tenho conta", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onCreateAccountClick,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = GreenPrimary)
        ) {
            Icon(imageVector = Icons.Filled.PersonAdd, contentDescription = null, tint = GreenPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Quero criar conta", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
        }
    }
}

@Composable
fun GoogleSignUpStepContent(
    isAuthenticating: Boolean,
    errorMessage: String?,
    onGoogleClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = Icons.Filled.AccountCircle, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(72.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Criar Conta na Clarifica", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Autentique-se com o Google para registar o seu perfil.", fontSize = 15.sp, color = TextSecondary, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(32.dp))

        if (isAuthenticating) {
            CircularProgressIndicator(color = GreenPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "A criar conta...", fontSize = 14.sp, color = TextSecondary)
        } else {
            Button(
                onClick = onGoogleClick,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(text = "Continuar com o Google", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = errorMessage, color = Color.Red, fontSize = 13.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun IntroStepContent(page: OnboardingPage) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = page.title, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextPrimary, textAlign = TextAlign.Center, lineHeight = 34.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = page.subtitle, fontSize = 16.sp, fontWeight = FontWeight.Normal, color = TextSecondary, textAlign = TextAlign.Center, lineHeight = 22.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize(0.85f)) {
                drawOval(color = GreenContainer.copy(alpha = 0.75f))
            }
            Image(painter = painterResource(id = page.imageResId), contentDescription = null, modifier = Modifier.fillMaxHeight(0.92f), contentScale = ContentScale.Fit)
        }
    }
}
