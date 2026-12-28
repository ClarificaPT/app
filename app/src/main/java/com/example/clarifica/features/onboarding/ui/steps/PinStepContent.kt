package com.example.clarifica.features.onboarding.ui.steps

import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.AppLineHeight
import com.example.clarifica.core.ui.theme.AppTextSize
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.clarifica.core.ui.theme.ClarificaTheme
import com.example.clarifica.core.ui.theme.GreenAccent
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary

@Composable
fun PinStepContent(
    enteredPin: String,
    isConfirmingStep: Boolean,
    errorMessage: String?,
    onDigitClick: (String) -> Unit,
    onDeleteClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isConfirmingStep) "Confirmar PIN" else "Criar PIN",
            fontSize = AppTextSize.display,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            lineHeight = AppLineHeight.display
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (isConfirmingStep) {
                "Insira novamente o seu código \npara confirmar."
            } else {
                "Crie um código \npara proteger o acesso à aplicação."
            },
            fontSize = AppTextSize.body,
            fontWeight = FontWeight.Normal,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = AppLineHeight.title
        )

        // Reservar espaço fixo para a mensagem de erro (evita empurrar o layout)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column { // Wrap AnimatedVisibility in a Column to provide ColumnScope
                AnimatedVisibility(
                    visible = errorMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = errorMessage ?: "",
                        fontSize = AppTextSize.caption,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFD32F2F),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center // Center content vertically
            ) {
                // Center Lock Illustration (pin_lock.png)
                Box(
                    modifier = Modifier
                        .size(190.dp), // Removed fillMaxWidth() inside a fixed size box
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

                Spacer(modifier = Modifier.height(24.dp))

                // 6 PIN Indicator Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.l),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until 6) {
                        val isFilled = i < enteredPin.length
                        Box(
                            modifier = Modifier
                                .size(18.dp) // Maintain exact size
                                .clip(CircleShape) // Force circular clipping
                                .then(
                                    if (isFilled) {
                                        Modifier.background(GreenPrimary)
                                    } else {
                                        Modifier.border(2.dp, GreenAccent.copy(alpha = 0.7f), CircleShape)
                                    }
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        NumericKeypad(
            onDigitClick = onDigitClick,
            onDeleteClick = onDeleteClick
        )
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
        verticalArrangement = Arrangement.spacedBy(Spacing.m),
        modifier = Modifier.fillMaxWidth()
    ) {
        keypadButtons.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.m),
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
                                            fontSize = AppTextSize.section,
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

@Composable
@Preview
fun PinStepContentPreview() {
    ClarificaTheme() {
        PinStepContent(enteredPin = "", isConfirmingStep = false, errorMessage = null, onDigitClick = { }, onDeleteClick = { })
    }
}
