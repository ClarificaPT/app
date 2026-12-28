package com.example.clarifica.features.onboarding.ui.steps

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.*

@Composable
fun BiometricStepContent(
    onAcceptBiometrics: () -> Unit,
    onSkipBiometrics: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Acesso Rápido",
            fontSize = AppTextSize.display,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            lineHeight = AppLineHeight.display
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Pretende usar a impressão digital ou\nreconhecimento facial para entrar na aplicação?",
            fontSize = AppTextSize.body,
            fontWeight = FontWeight.Normal,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = AppLineHeight.title
        )

        Spacer(modifier = Modifier.height(48.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Biometric Icon
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = "Autenticação Biométrica",
                    modifier = Modifier.size(120.dp),
                    tint = GreenPrimary
                )

                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Mais rápido e seguro.",
                    fontSize = AppTextSize.title,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))

        // Buttons Action Area
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.l)
        ) {
            // Accept Button
            Button(
                onClick = onAcceptBiometrics,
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

            // Skip Button
            TextButton(
                onClick = onSkipBiometrics,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "Não, usar apenas o PIN",
                    fontSize = AppTextSize.body,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
    }
}
