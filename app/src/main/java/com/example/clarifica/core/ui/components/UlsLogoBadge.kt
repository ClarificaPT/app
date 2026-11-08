package com.example.clarifica.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
