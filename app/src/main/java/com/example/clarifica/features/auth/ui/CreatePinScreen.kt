package com.example.clarifica.features.auth.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.components.UlsHeaderBadge
import com.example.clarifica.core.ui.theme.*

@Composable
fun CreatePinScreen(
    onPinCreated: (String) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    var pin by remember { mutableStateOf("") }

    // Auto-advance when 6 digits are entered
    LaunchedEffect(pin) {
        if (pin.length == 6) {
            onPinCreated(pin)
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
        // Top Bar: Back Arrow + ULS Logo Badge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Voltar",
                    tint = GreenPrimary
                )
            }

            UlsHeaderBadge(
                logoSize = 22.dp,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lock Illustration
        Box(
            modifier = Modifier
                .size(180.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Background soft mint oval
                drawOval(
                    color = GreenContainer.copy(alpha = 0.75f),
                    topLeft = Offset(size.width * 0.1f, size.height * 0.15f),
                    size = Size(size.width * 0.8f, size.height * 0.75f)
                )
            }

            LockCheckIllustration(modifier = Modifier.size(110.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title
        Text(
            text = "Criar PIN",
            fontSize = AppTextSize.display,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtitle
        Text(
            text = "Crie um código de 6 dígitos\npara proteger o acesso à aplicação.",
            fontSize = AppTextSize.body,
            fontWeight = FontWeight.Normal,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = AppLineHeight.title
        )

        Spacer(modifier = Modifier.height(28.dp))

        // 6 PIN Dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.l),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until 6) {
                val isFilled = i < pin.length
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .then(
                            if (isFilled) {
                                Modifier.background(GreenPrimary, CircleShape)
                            } else {
                                Modifier.border(2.dp, GreenAccent.copy(alpha = 0.7f), CircleShape)
                            }
                        )
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Custom Numeric Keypad
        NumericKeypad(
            onDigitClick = { digit ->
                if (pin.length < 6) {
                    pin += digit
                }
            },
            onDeleteClick = {
                if (pin.isNotEmpty()) {
                    pin = pin.dropLast(1)
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))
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
                                color = ControlSurface,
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
fun LockCheckIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Lock shackle (top arch)
        val shacklePath = Path().apply {
            moveTo(w * 0.35f, h * 0.45f)
            lineTo(w * 0.35f, h * 0.28f)
            cubicTo(w * 0.35f, h * 0.12f, w * 0.65f, h * 0.12f, w * 0.65f, h * 0.28f)
            lineTo(w * 0.65f, h * 0.45f)
        }
        drawPath(
            path = shacklePath,
            color = GreenPrimary,
            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
        )

        // Lock body (rounded box)
        val bodyRect = Rect(w * 0.22f, h * 0.38f, w * 0.78f, h * 0.88f)
        drawRoundRect(
            color = Color(0xFF007347),
            topLeft = Offset(bodyRect.left, bodyRect.top),
            size = Size(bodyRect.width, bodyRect.height),
            cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
        )

        // Checkmark inside lock
        val checkPath = Path().apply {
            moveTo(w * 0.38f, h * 0.62f)
            lineTo(w * 0.48f, h * 0.72f)
            lineTo(w * 0.64f, h * 0.52f)
        }
        drawPath(
            path = checkPath,
            color = Color.White,
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Yellow accent rays top right
        val yellowColor = Color(0xFFF3CA3E)
        val rayWidth = 3.dp.toPx()

        drawLine(color = yellowColor, start = Offset(w * 0.82f, h * 0.18f), end = Offset(w * 0.92f, h * 0.12f), strokeWidth = rayWidth, cap = StrokeCap.Round)
        drawLine(color = yellowColor, start = Offset(w * 0.86f, h * 0.30f), end = Offset(w * 0.98f, h * 0.28f), strokeWidth = rayWidth, cap = StrokeCap.Round)
        drawLine(color = yellowColor, start = Offset(w * 0.78f, h * 0.38f), end = Offset(w * 0.90f, h * 0.44f), strokeWidth = rayWidth, cap = StrokeCap.Round)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CreatePinScreenPreview() {
    ClarificaTheme {
        CreatePinScreen()
    }
}
