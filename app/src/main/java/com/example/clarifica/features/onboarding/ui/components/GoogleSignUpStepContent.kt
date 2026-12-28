package com.example.clarifica.features.onboarding.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.R
import com.example.clarifica.core.ui.components.ClarificaLogo
import com.example.clarifica.core.ui.theme.*

@Composable
fun GoogleSignUpStepContent(
    errorMessage: String?,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availableHeight = maxHeight
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = availableHeight)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(88.dp),
                    shape = CircleShape,
                    color = GreenContainer.copy(alpha = 0.6f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ClarificaLogo(modifier = Modifier.size(52.dp))
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "Registar o seu perfil",
                    fontSize = AppTextSize.display,
                    lineHeight = AppLineHeight.display,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Continue com a sua conta Google para concluir o registo no Clarifica.",
                    fontSize = AppTextSize.title,
                    lineHeight = AppLineHeight.body,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = AppTextSize.body,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun GoogleContinueButton(
    isAuthenticating: Boolean,
    onGoogleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onGoogleClick,
        enabled = !isAuthenticating,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, BorderCard),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SurfaceColor,
            contentColor = TextPrimary,
            disabledContainerColor = BackgroundScreen,
            disabledContentColor = TextSecondary
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (isAuthenticating) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = GreenPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.ic_google),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = if (isAuthenticating) "A continuar..." else "Continuar com o Google",
            fontSize = AppTextSize.title,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GoogleSignUpStepContentPreview() {
    ClarificaTheme {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            GoogleSignUpStepContent(errorMessage = null, modifier = Modifier.weight(1f))
            GoogleContinueButton(isAuthenticating = false, onGoogleClick = {})
        }
    }
}
