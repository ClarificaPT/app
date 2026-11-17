package com.example.clarifica.core.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.clarifica.core.ui.theme.GreenPrimary

@Composable
fun ShieldCrossIcon(
    modifier: Modifier = Modifier,
    color: Color = GreenPrimary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val shieldPath = Path().apply {
            moveTo(w * 0.5f, h * 0.15f)
            cubicTo(w * 0.75f, h * 0.18f, w * 0.85f, h * 0.25f, w * 0.85f, h * 0.45f)
            cubicTo(w * 0.85f, h * 0.70f, w * 0.60f, h * 0.85f, w * 0.5f, h * 0.88f)
            cubicTo(w * 0.40f, h * 0.85f, w * 0.15f, h * 0.70f, w * 0.15f, h * 0.45f)
            cubicTo(w * 0.15f, h * 0.25f, w * 0.25f, h * 0.18f, w * 0.5f, h * 0.15f)
            close()
        }
        drawPath(shieldPath, color = color)

        val strokeWidth = 2.5.dp.toPx()
        val centerX = w * 0.5f
        val centerY = h * 0.48f
        val arm = w * 0.12f

        drawLine(color = Color.White, start = Offset(centerX - arm, centerY), end = Offset(centerX + arm, centerY), strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(color = Color.White, start = Offset(centerX, centerY - arm), end = Offset(centerX, centerY + arm), strokeWidth = strokeWidth, cap = StrokeCap.Round)
    }
}
