package com.example.clarifica.core.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.clarifica.core.ui.theme.GreenPrimary

@Composable
fun HeartPulseIcon(
    modifier: Modifier = Modifier,
    color: Color = GreenPrimary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 2.2.dp.toPx()

        // Heart outline
        val heartPath = Path().apply {
            moveTo(w * 0.5f, h * 0.30f)
            cubicTo(w * 0.45f, h * 0.14f, w * 0.12f, h * 0.14f, w * 0.12f, h * 0.40f)
            cubicTo(w * 0.12f, h * 0.62f, w * 0.42f, h * 0.82f, w * 0.5f, h * 0.88f)
            cubicTo(w * 0.58f, h * 0.82f, w * 0.88f, h * 0.62f, w * 0.88f, h * 0.40f)
            cubicTo(w * 0.88f, h * 0.14f, w * 0.55f, h * 0.14f, w * 0.5f, h * 0.30f)
            close()
        }
        drawPath(heartPath, color = color, style = Stroke(width = strokeWidth))

        // Pulse line inside heart
        val pulsePath = Path().apply {
            moveTo(w * 0.22f, h * 0.48f)
            lineTo(w * 0.38f, h * 0.48f)
            lineTo(w * 0.44f, h * 0.32f)
            lineTo(w * 0.54f, h * 0.64f)
            lineTo(w * 0.62f, h * 0.42f)
            lineTo(w * 0.68f, h * 0.48f)
            lineTo(w * 0.78f, h * 0.48f)
        }
        drawPath(pulsePath, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
    }
}
