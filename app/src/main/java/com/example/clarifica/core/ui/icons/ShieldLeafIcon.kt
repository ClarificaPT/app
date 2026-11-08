package com.example.clarifica.core.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp

@Composable
fun ShieldLeafIcon(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF005B3D)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val leaf1 = Path().apply {
            moveTo(w * 0.1f, h * 0.7f)
            cubicTo(w * 0.05f, h * 0.4f, w * 0.3f, h * 0.3f, w * 0.35f, h * 0.55f)
            close()
        }
        drawPath(leaf1, color = Color(0xFFB8DCCF))

        val leaf2 = Path().apply {
            moveTo(w * 0.9f, h * 0.7f)
            cubicTo(w * 0.95f, h * 0.4f, w * 0.7f, h * 0.3f, w * 0.65f, h * 0.55f)
            close()
        }
        drawPath(leaf2, color = Color(0xFFB8DCCF))

        val shieldPath = Path().apply {
            moveTo(w * 0.5f, h * 0.2f)
            cubicTo(w * 0.65f, h * 0.22f, w * 0.75f, h * 0.28f, w * 0.75f, h * 0.45f)
            cubicTo(w * 0.75f, h * 0.68f, w * 0.55f, h * 0.82f, w * 0.5f, h * 0.85f)
            cubicTo(w * 0.45f, h * 0.82f, w * 0.25f, h * 0.68f, w * 0.25f, h * 0.45f)
            cubicTo(w * 0.25f, h * 0.28f, w * 0.35f, h * 0.22f, w * 0.5f, h * 0.2f)
            close()
        }
        drawPath(shieldPath, color = color)

        val strokeWidth = 2.5.dp.toPx()
        val centerX = w * 0.5f
        val centerY = h * 0.48f
        val arm = w * 0.1f

        drawLine(color = Color.White, start = Offset(centerX - arm, centerY), end = Offset(centerX + arm, centerY), strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(color = Color.White, start = Offset(centerX, centerY - arm), end = Offset(centerX, centerY + arm), strokeWidth = strokeWidth, cap = StrokeCap.Round)
    }
}
