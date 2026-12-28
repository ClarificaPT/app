package com.example.clarifica.features.auth.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.clarifica.core.ui.components.UlsHeaderBadge
import com.example.clarifica.core.ui.data.security.BiometricHelper
import com.example.clarifica.core.ui.theme.*

@Composable
fun BiometricSetupScreen(
    activity: FragmentActivity,
    uid: String,
    pin: String,
    onSetupComplete: (Boolean) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundScreen)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        UlsHeaderBadge(logoSize = 24.dp)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = GreenContainer,
                modifier = Modifier.size(96.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = null,
                        tint = GreenPrimary,
                        modifier = Modifier.size(52.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Ativar Biometria",
                fontSize = AppTextSize.display,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Deseja utilizar a impressão digital ou reconhecimento facial para desbloquear a aplicação de forma rápida e segura?",
                fontSize = AppTextSize.body,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = AppLineHeight.title
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    val canAuth = BiometricHelper.canAuthenticate(context)
                    if (canAuth) {
                        BiometricHelper.showBiometricPrompt(
                            activity = activity,
                            onSuccess = {
                                Toast.makeText(context, "Biometria ativada com sucesso!", Toast.LENGTH_SHORT).show()
                                onSetupComplete(true)
                            },
                            onError = { err ->
                                Toast.makeText(context, "Falha na biometria: $err", Toast.LENGTH_LONG).show()
                                onSetupComplete(false)
                            }
                        )
                    } else {
                        Toast.makeText(context, "Biometria indisponível no dispositivo.", Toast.LENGTH_LONG).show()
                        onSetupComplete(false)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = OnGreenPrimary),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(
                    text = "Sim, usar biometria",
                    fontSize = AppTextSize.title,
                    fontWeight = FontWeight.Bold,
                    color = OnGreenPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = { onSetupComplete(false) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(
                    text = "Agora não, usar apenas PIN",
                    fontSize = AppTextSize.title,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
            }
        }
    }
}
