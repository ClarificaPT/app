package com.example.clarifica.features.auth.ui

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun UnlockScreen(
    activity: FragmentActivity,
    onUnlockSuccess: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val pinManager = remember { PinManager(context) }
    val sessionManager = remember { SessionManagerImpl(FirebaseAuth.getInstance()) }
    val userPreferencesManager = remember { UserPreferencesManager(context) }

    val useBiometrics by userPreferencesManager.useBiometrics.collectAsState(initial = null)

    var enteredPin by remember { mutableStateOf("") }
    var pinErrorMessage by remember { mutableStateOf<String?>(null) }
    var isErrorState by remember { mutableStateOf(false) }
    var hasPromptedBiometrics by remember { mutableStateOf(false) }

    val shakeOffset = remember { Animatable(0f) }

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
                }
            )
        }
    }

    // Function to trigger error shake animation
    fun triggerShakeAndError(message: String, delayMillis: Long) {
        scope.launch {
            pinErrorMessage = message
            isErrorState = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)

            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 450
                    0f at 0
                    (-24f) at 60
                    24f at 120
                    (-18f) at 180
                    18f at 240
                    (-10f) at 300
                    10f at 360
                    (-4f) at 410
                    0f at 450
                }
            )

            delay(delayMillis.milliseconds)
            enteredPin = ""
            isErrorState = false
        }
    }

    // Verify PIN when 6 digits are entered
    LaunchedEffect(enteredPin) {
        if (enteredPin.length == 6) {
            val uid = sessionManager.getCurrentUid() ?: ""
            val result = pinManager.verifyPin(uid, enteredPin)
            when (result) {
                is PinVerificationResult.Success -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onUnlockSuccess()
                }
                is PinVerificationResult.InvalidPin -> {
                    triggerShakeAndError(
                        message = "PIN incorreto. Restam ${result.remainingAttempts} tentativas.",
                        delayMillis = 600
                    )
                }
                is PinVerificationResult.LockedOut -> {
                    triggerShakeAndError(
                        message = "Demasiadas tentativas. Aguarde ${result.remainingSeconds}s.",
                        delayMillis = 1000
                    )
                }
                is PinVerificationResult.NoPinFound -> {
                    triggerShakeAndError(
                        message = "Nenhum PIN configurado.",
                        delayMillis = 600
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Security Lock Header Badge
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(GreenContainer.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = "Segurança",
                tint = GreenPrimary,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Bem-vindo de volta",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Introduza o seu PIN para aceder",
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 6 PIN Dots with Shake Animation
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .graphicsLayer { translationX = shakeOffset.value }
                .padding(vertical = 8.dp)
        ) {
            for (i in 0 until 6) {
                val isFilled = i < enteredPin.length
                val dotColor by animateColorAsState(
                    targetValue = when {
                        isErrorState -> MaterialTheme.colorScheme.error
                        isFilled -> GreenPrimary
                        else -> Color.Transparent
                    },
                    animationSpec = tween(durationMillis = 150),
                    label = "dot_color"
                )
                val borderColor by animateColorAsState(
                    targetValue = when {
                        isErrorState -> MaterialTheme.colorScheme.error
                        isFilled -> GreenPrimary
                        else -> GreenAccent.copy(alpha = 0.5f)
                    },
                    animationSpec = tween(durationMillis = 150),
                    label = "border_color"
                )
                val dotSize by animateDpAsState(
                    targetValue = if (isFilled) 18.dp else 16.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "dot_size"
                )

                Box(
                    modifier = Modifier
                        .size(dotSize)
                        .background(dotColor, CircleShape)
                        .border(2.dp, borderColor, CircleShape)
                )
            }
        }

        // Animated Error Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            contentAlignment = Alignment.Center
        ) {
            Column {
                AnimatedVisibility(
                    visible = pinErrorMessage != null,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { -10 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { -10 })
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = pinErrorMessage ?: "",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Android Numeric Keypad
        NumericKeypad(
            onDigitClick = { digit ->
                if (enteredPin.length < 6 && !isErrorState) {
                    enteredPin += digit
                    pinErrorMessage = null
                }
            },
            onDeleteClick = {
                if (enteredPin.isNotEmpty() && !isErrorState) {
                    enteredPin = enteredPin.dropLast(1)
                    pinErrorMessage = null
                }
            },
            onBiometricClick = if (useBiometrics == true && BiometricHelper.canAuthenticate(context)) {
                {
                    Log.d("UnlockScreen", "Biometria clicada no teclado")
                    BiometricHelper.showBiometricPrompt(
                        activity = activity,
                        onSuccess = {
                            Log.d("UnlockScreen", "Biometria com sucesso")
                            onUnlockSuccess()
                        },
                        onError = { err ->
                            Log.e("UnlockScreen", "Biometria erro -> $err")
                        }
                    )
                }
            } else null
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun NumericKeypad(
    onDigitClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBiometricClick: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val keypadButtons = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("biometric", "0", "delete")
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        keypadButtons.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { key ->
                    Box(
                        modifier = Modifier.size(68.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (key) {
                            "biometric" -> {
                                if (onBiometricClick != null) {
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onBiometricClick()
                                        },
                                        shape = CircleShape,
                                        color = Color(0xFFF0F4F2),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Fingerprint,
                                                contentDescription = "Usar Biometria",
                                                tint = GreenPrimary,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            "delete" -> {
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDeleteClick()
                                    },
                                    shape = CircleShape,
                                    color = Color.Transparent,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                            contentDescription = "Apagar",
                                            tint = TextPrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                            "" -> {
                                // Blank space
                            }
                            else -> {
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDigitClick(key)
                                    },
                                    shape = CircleShape,
                                    color = Color(0xFFF0F4F2),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Text(
                                            text = key,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.SemiBold,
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
