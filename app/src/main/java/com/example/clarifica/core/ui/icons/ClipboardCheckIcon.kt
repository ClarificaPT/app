package com.example.clarifica.core.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun ClipboardCheckIcon(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF005B3D)
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        val w = size.width
        val h = size.height

        val boardRect = Rect(w * 0.2f, h * 0.2f, w * 0.8f, h * 0.9f)
        drawRoundRect(
            color = color,
            topLeft = Offset(boardRect.left, boardRect.top),
            size = Size(boardRect.width, boardRect.height),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )

        val clipRect = Rect(w * 0.35f, h * 0.12f, w * 0.65f, h * 0.24f)
        drawRoundRect(
            color = color,
            topLeft = Offset(clipRect.left, clipRect.top),
            size = Size(clipRect.width, clipRect.height),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )

        val checkPath = Path().apply {
            moveTo(w * 0.3f, h * 0.42f)
            lineTo(w * 0.38f, h * 0.48f)
            lineTo(w * 0.48f, h * 0.38f)

            moveTo(w * 0.3f, h * 0.62f)
            lineTo(w * 0.38f, h * 0.68f)
            lineTo(w * 0.48f, h * 0.58f)
        }
        drawPath(checkPath, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))

        drawLine(color = color, start = Offset(w * 0.54f, h * 0.42f), end = Offset(w * 0.72f, h * 0.42f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(color = color, start = Offset(w * 0.54f, h * 0.62f), end = Offset(w * 0.72f, h * 0.62f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
    }
}
