package com.example.clarifica.features.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.clarifica.core.data.auth.SessionManagerImpl
import com.example.clarifica.core.ui.data.preferences.UserPreferencesManager
import com.example.clarifica.core.ui.data.security.BiometricHelper
import com.example.clarifica.core.ui.data.security.PinManager
import com.example.clarifica.core.ui.data.security.PinVerificationResult
import com.example.clarifica.core.ui.theme.GreenAccent
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

import android.util.Log
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun UnlockScreen(
    activity: FragmentActivity,
    onUnlockSuccess: () -> Unit
) {
    val context = LocalContext.current
    val pinManager = remember { PinManager(context) }
    val sessionManager = remember { SessionManagerImpl(FirebaseAuth.getInstance()) }
    val userPreferencesManager = remember { UserPreferencesManager(context) }
    
    val useBiometrics by userPreferencesManager.useBiometrics.collectAsState(initial = null)
    
    var enteredPin by remember { mutableStateOf("") }
    var pinErrorMessage by remember { mutableStateOf<String?>(null) }
    var biometricErrorMessage by remember { mutableStateOf<String?>(null) }
    var hasPromptedBiometrics by remember { mutableStateOf(false) }

    // Trigger biometrics automatically if enabled
    LaunchedEffect(useBiometrics, hasPromptedBiometrics) {
        Log.d("UnlockScreen", "LaunchedEffect: useBiometrics=$useBiometrics, hasPromptedBiometrics=$hasPromptedBiometrics")
        if (useBiometrics == true && !hasPromptedBiometrics && BiometricHelper.canAuthenticate(context)) {
            hasPromptedBiometrics = true
            Log.d("UnlockScreen", "Vai chamar showBiometricPrompt automaticamente.")
            BiometricHelper.showBiometricPrompt(
                activity = activity,
                onSuccess = {
                    Log.d("UnlockScreen", "showBiometricPrompt: onSuccess()")
                    onUnlockSuccess()
                },
                onError = { err ->
                    Log.e("UnlockScreen", "showBiometricPrompt: onError() -> $err")
                    biometricErrorMessage = "Biometria cancelada ou falhou. Introduza o PIN."
                }
            )
        }
    }

    // Verify PIN when 6 digits are entered
    LaunchedEffect(enteredPin) {
        if (enteredPin.length == 6) {
            val uid = sessionManager.getCurrentUid() ?: ""
            val result = pinManager.verifyPin(uid, enteredPin)
            when (result) {
                is PinVerificationResult.Success -> {
                    onUnlockSuccess()
                }
                is PinVerificationResult.InvalidPin -> {
                    pinErrorMessage = "PIN incorreto. Restam ${result.remainingAttempts} tentativas."
                    delay(500.milliseconds)
                    enteredPin = ""
                }
                is PinVerificationResult.LockedOut -> {
                    pinErrorMessage = "Demasiadas tentativas. Aguarde ${result.remainingSeconds}s."
                    delay(1000.milliseconds)
                    enteredPin = ""
                }
                is PinVerificationResult.NoPinFound -> {
                    pinErrorMessage = "Nenhum PIN configurado."
                    delay(500.milliseconds)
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
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        Text(
            text = "Bem-vindo de volta",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Introduza o seu PIN para aceder",
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 6 PIN Dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until 6) {
                val isFilled = i < enteredPin.length
                val isError = pinErrorMessage != null && enteredPin.isEmpty() // Highlight error
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .then(
                            if (isFilled) {
                                Modifier.background(GreenPrimary, CircleShape)
                            } else if (isError) {
                                Modifier.border(2.dp, Color.Red, CircleShape)
                            } else {
                                Modifier.border(2.dp, GreenAccent.copy(alpha = 0.7f), CircleShape)
                            }
                        )
                )
            }
        }

        if (pinErrorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = pinErrorMessage!!,
                color = Color.Red,
                fontSize = 14.sp
            )
        }

        if (biometricErrorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = biometricErrorMessage!!,
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        if (useBiometrics == true) {
            IconButton(
                onClick = {
                    Log.d("UnlockScreen", "Botão de impressão digital clicado no teclado do PIN")
                    if (BiometricHelper.canAuthenticate(context)) {
                        BiometricHelper.showBiometricPrompt(
                            activity = activity,
                            onSuccess = { 
                                Log.d("UnlockScreen", "Botão dedo - showBiometricPrompt: onSuccess()")
                                onUnlockSuccess() 
                            },
                            onError = { err -> 
                                Log.e("UnlockScreen", "Botão dedo - showBiometricPrompt: onError() -> $err")
                            }
                        )
                    }
                },
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = "Usar Biometria",
                    tint = GreenPrimary,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Custom Numeric Keypad
        NumericKeypad(
            onDigitClick = { digit ->
                if (enteredPin.length < 6) {
                    enteredPin += digit
                    pinErrorMessage = null
                }
            },
            onDeleteClick = {
                if (enteredPin.isNotEmpty()) {
                    enteredPin = enteredPin.dropLast(1)
                    pinErrorMessage = null
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}
