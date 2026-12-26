package com.example.clarifica.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.clarifica.R
import com.example.clarifica.core.ui.theme.GreenPrimary

@Composable
fun UlsLogoBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val clipPath = Path().apply {
            addOval(Rect(0f, 0f, w, h))
        }

        drawContext.canvas.save()
        drawContext.canvas.clipPath(clipPath)

        // Yellow background specific to the ULS emblem
        drawRect(color = Color(0xFFF3CA3E))

        // Left dark green organic curve
        val greenPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.9f, 0f)
            cubicTo(
                w * 0.7f, h * 0.4f,
                w * 0.4f, h * 0.6f,
                w * 0.2f, h * 0.8f
            )
            lineTo(0f, h)
            close()
        }
        drawPath(greenPath, color = GreenPrimary)

        drawContext.canvas.restore()
    }
}

/**
 * Modern pill header badge displaying the official SNS logo.
 */
@Composable
fun UlsHeaderBadge(
    modifier: Modifier = Modifier,
    logoSize: Dp = 26.dp,
    title: String = "SNS"
) {
    Surface(
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_sns_logo),
                contentDescription = "SNS - Serviço Nacional de Saúde",
                modifier = Modifier.height(20.dp)
            )
        }
    }
}

@Composable
fun SnsHeaderBadge(
    modifier: Modifier = Modifier
) {
    UlsHeaderBadge(modifier = modifier)
}
