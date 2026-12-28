package com.example.clarifica.features.auth.ui

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.clarifica.core.data.auth.SessionManagerImpl
import com.example.clarifica.core.ui.components.ClarificaLogo
import com.example.clarifica.core.ui.components.UlsHeaderBadge
import com.example.clarifica.core.ui.components.UlsLogoBadge
import com.example.clarifica.core.ui.data.preferences.UserPreferencesManager
import com.example.clarifica.core.ui.data.security.BiometricHelper
import com.example.clarifica.core.ui.data.security.PinManager
import com.example.clarifica.core.ui.data.security.PinVerificationResult
import com.example.clarifica.core.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun UnlockScreen(
    activity: FragmentActivity,
    onUnlockSuccess: () -> Unit,
    onSignOut: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val pinManager = remember { PinManager(context) }
    val sessionManager = remember { SessionManagerImpl(FirebaseAuth.getInstance()) }
    val userPreferencesManager = remember { UserPreferencesManager(context) }
    
    val currentUser = sessionManager.getCurrentUser()
    val userEmail = currentUser?.email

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
            .background(BackgroundScreen)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Top Bar: Official Institution Logo Badge + Sign Out Action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            UlsHeaderBadge(logoSize = 24.dp)

            TextButton(
                onClick = {
                    coroutineScope.launch {
                        sessionManager.signOut()
                        onSignOut()
                    }
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = "Sair",
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Mudar de conta",
                    fontSize = AppTextSize.caption,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Central Branding Header & Welcome
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = CircleShape,
                color = GreenContainer.copy(alpha = 0.6f),
                modifier = Modifier
                    .size(72.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        spotColor = GreenPrimary.copy(alpha = 0.15f)
                    )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ClarificaLogo(modifier = Modifier.size(48.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Clarifica",
                fontSize = AppTextSize.section,
                fontWeight = FontWeight.Bold,
                color = GreenPrimary,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Bem-vindo de volta",
                fontSize = AppTextSize.display,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (!userEmail.isNullOrBlank()) userEmail else "Introduza o seu PIN para aceder",
                fontSize = AppTextSize.caption,
                fontWeight = FontWeight.Normal,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // 3. 6 PIN Dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.l),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until 6) {
                val isFilled = i < enteredPin.length
                val isError = pinErrorMessage != null && enteredPin.isEmpty()
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .then(
                            if (isFilled) {
                                Modifier
                                    .background(GreenPrimary, CircleShape)
                                    .shadow(2.dp, CircleShape, spotColor = GreenPrimary)
                            } else if (isError) {
                                Modifier.border(2.dp, Color(0xFFDC2626), CircleShape)
                            } else {
                                Modifier.border(2.dp, GreenAccent.copy(alpha = 0.7f), CircleShape)
                            }
                        )
                )
            }
        }

        if (pinErrorMessage != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFEF2F2),
                border = BorderStroke(1.dp, Color(0xFFFECACA))
            ) {
                Text(
                    text = pinErrorMessage!!,
                    color = Color(0xFF991B1B),
                    fontSize = AppTextSize.caption,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        if (biometricErrorMessage != null && pinErrorMessage == null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = biometricErrorMessage!!,
                color = TextSecondary,
                fontSize = AppTextSize.caption,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // 4. Biometrics trigger button if enabled
        if (useBiometrics == true) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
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
                shape = RoundedCornerShape(20.dp),
                color = GreenContainer.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, GreenPrimary.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Usar Biometria",
                        tint = GreenPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Usar Biometria",
                        fontSize = AppTextSize.caption,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 5. Custom Numeric Keypad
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
