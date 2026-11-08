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
fun HeartPlusIcon(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF005E40)
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.2.dp.toPx()
        val w = size.width
        val h = size.height

        val heartPath = Path().apply {
            moveTo(w * 0.5f, h * 0.32f)
            cubicTo(w * 0.45f, h * 0.16f, w * 0.12f, h * 0.16f, w * 0.12f, h * 0.42f)
            cubicTo(w * 0.12f, h * 0.64f, w * 0.42f, h * 0.84f, w * 0.5f, h * 0.90f)
            cubicTo(w * 0.58f, h * 0.84f, w * 0.88f, h * 0.64f, w * 0.88f, h * 0.42f)
            cubicTo(w * 0.88f, h * 0.16f, w * 0.55f, h * 0.16f, w * 0.5f, h * 0.32f)
            close()
        }

        drawPath(
            path = heartPath,
            color = color,
            style = Stroke(width = strokeWidth)
        )

        val centerX = w * 0.5f
        val centerY = h * 0.46f
        val arm = w * 0.12f

        drawLine(color = color, start = Offset(centerX - arm, centerY), end = Offset(centerX + arm, centerY), strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(color = color, start = Offset(centerX, centerY - arm), end = Offset(centerX, centerY + arm), strokeWidth = strokeWidth, cap = StrokeCap.Round)
    }
}
