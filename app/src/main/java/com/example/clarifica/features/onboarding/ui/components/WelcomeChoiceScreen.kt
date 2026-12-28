package com.example.clarifica.features.onboarding.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.R
import com.example.clarifica.core.ui.components.ClarificaLogo
import com.example.clarifica.core.ui.components.UlsHeaderBadge
import com.example.clarifica.core.ui.theme.*

@Composable
fun WelcomeChoiceScreen(
    onExistingAccountClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Top Section: Institution Header + App Brand Logo + Title
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            UlsHeaderBadge(logoSize = 24.dp)

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = CircleShape,
                color = GreenContainer.copy(alpha = 0.6f),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ClarificaLogo(modifier = Modifier.size(42.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Clarifica",
                fontSize = AppTextSize.heading,
                fontWeight = FontWeight.Bold,
                color = GreenPrimary,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "A sua saúde,\ncom toda a clareza.",
                fontSize = AppTextSize.display,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                lineHeight = AppLineHeight.heading
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Uma aplicação para aprender,\nprevenir e cuidar melhor de si.",
                fontSize = AppTextSize.caption,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = AppLineHeight.caption
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Center Section: Onboarding Illustration with Oval Background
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
                painter = painterResource(id = R.drawable.onboarding_elderly),
                contentDescription = null,
                modifier = Modifier.fillMaxHeight(0.92f),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Bottom Section: Side-by-Side Action Buttons ("Entrar" e "Criar Conta")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // "Entrar" Button (Secondary Outlined)
            OutlinedButton(
                onClick = onExistingAccountClick,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.5.dp, GreenPrimary.copy(alpha = 0.35f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceColor,
                    contentColor = GreenPrimary
                ),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Login,
                    contentDescription = null,
                    tint = GreenPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Entrar",
                    fontSize = AppTextSize.body,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary
                )
            }

            // "Criar Conta" Button (Primary Filled)
            Button(
                onClick = onCreateAccountClick,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(28.dp),
                        spotColor = GreenPrimary.copy(alpha = 0.35f)
                    ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenPrimary,
                    contentColor = OnGreenPrimary
                ),
                shape = RoundedCornerShape(28.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PersonAdd,
                    contentDescription = null,
                    tint = OnGreenPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Criar Conta",
                    fontSize = AppTextSize.body,
                    fontWeight = FontWeight.Bold,
                    color = OnGreenPrimary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeChoiceScreenPreview() {
    ClarificaTheme {
        WelcomeChoiceScreen(
            onExistingAccountClick = {},
            onCreateAccountClick = {}
        )
    }
}
