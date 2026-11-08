package com.example.clarifica.core.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun PillCapsuleIcon(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF005B3D)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val pillPath = Path().apply {
            moveTo(w * 0.25f, h * 0.75f)
            lineTo(w * 0.65f, h * 0.35f)
            cubicTo(w * 0.82f, h * 0.18f, w * 0.92f, h * 0.28f, w * 0.75f, h * 0.45f)
            lineTo(w * 0.35f, h * 0.85f)
            cubicTo(w * 0.18f, h * 1.02f, w * 0.08f, h * 0.92f, w * 0.25f, h * 0.75f)
            close()
        }
        drawPath(pillPath, color = color)

        drawLine(
            color = Color.White,
            start = Offset(w * 0.38f, h * 0.38f),
            end = Offset(w * 0.58f, h * 0.58f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawCircle(color = color, radius = w * 0.18f, center = Offset(w * 0.74f, h * 0.74f))
        drawLine(
            color = Color.White,
            start = Offset(w * 0.64f, h * 0.74f),
            end = Offset(w * 0.84f, h * 0.74f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun PillOutlineIcon(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF53616A)
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.8.dp.toPx()
        val w = size.width
        val h = size.height

        val pillPath = Path().apply {
            moveTo(w * 0.3f, h * 0.7f)
            lineTo(w * 0.7f, h * 0.3f)
            cubicTo(w * 0.85f, h * 0.15f, w * 0.95f, h * 0.25f, w * 0.8f, h * 0.4f)
            lineTo(w * 0.4f, h * 0.8f)
            cubicTo(w * 0.25f, h * 0.95f, w * 0.15f, h * 0.85f, w * 0.3f, h * 0.7f)
            close()
        }
        drawPath(pillPath, color = color, style = Stroke(width = strokeWidth))

        drawLine(color = color, start = Offset(w * 0.42f, h * 0.42f), end = Offset(w * 0.58f, h * 0.58f), strokeWidth = strokeWidth)
    }
}
