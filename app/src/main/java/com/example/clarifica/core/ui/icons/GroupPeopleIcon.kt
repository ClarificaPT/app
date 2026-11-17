package com.example.clarifica.core.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.example.clarifica.core.ui.theme.GreenPrimary

@Composable
fun GroupPeopleIcon(
    modifier: Modifier = Modifier,
    color: Color = GreenPrimary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Center main person head
        drawCircle(color = color, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.32f))

        // Center main person body
        val mainBody = Path().apply {
            moveTo(w * 0.28f, h * 0.85f)
            cubicTo(w * 0.28f, h * 0.58f, w * 0.38f, h * 0.52f, w * 0.5f, h * 0.52f)
            cubicTo(w * 0.62f, h * 0.52f, w * 0.72f, h * 0.58f, w * 0.72f, h * 0.85f)
            close()
        }
        drawPath(mainBody, color = color)

        // Left person head
        drawCircle(color = color.copy(alpha = 0.85f), radius = w * 0.12f, center = Offset(w * 0.26f, h * 0.38f))

        // Left person body
        val leftBody = Path().apply {
            moveTo(w * 0.10f, h * 0.85f)
            cubicTo(w * 0.10f, h * 0.64f, w * 0.18f, h * 0.58f, w * 0.30f, h * 0.58f)
            lineTo(w * 0.30f, h * 0.85f)
            close()
        }
        drawPath(leftBody, color = color.copy(alpha = 0.85f))

        // Right person head
        drawCircle(color = color.copy(alpha = 0.85f), radius = w * 0.12f, center = Offset(w * 0.74f, h * 0.38f))

        // Right person body
        val rightBody = Path().apply {
            moveTo(w * 0.90f, h * 0.85f)
            cubicTo(w * 0.90f, h * 0.64f, w * 0.82f, h * 0.58f, w * 0.70f, h * 0.58f)
            lineTo(w * 0.70f, h * 0.85f)
            close()
        }
        drawPath(rightBody, color = color.copy(alpha = 0.85f))
    }
}
