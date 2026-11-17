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
import com.example.clarifica.core.ui.theme.GreenPrimary

@Composable
fun OpenBookIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Book outer base / cover
        val bookCover = Path().apply {
            moveTo(w * 0.5f, h * 0.45f)
            cubicTo(w * 0.35f, h * 0.35f, w * 0.15f, h * 0.40f, w * 0.1f, h * 0.48f)
            lineTo(w * 0.15f, h * 0.88f)
            cubicTo(w * 0.25f, h * 0.82f, w * 0.42f, h * 0.80f, w * 0.5f, h * 0.88f)
            cubicTo(w * 0.58f, h * 0.80f, w * 0.75f, h * 0.82f, w * 0.85f, h * 0.88f)
            lineTo(w * 0.9f, h * 0.48f)
            cubicTo(w * 0.85f, h * 0.40f, w * 0.65f, h * 0.35f, w * 0.5f, h * 0.45f)
            close()
        }
        drawPath(bookCover, color = Color(0xFF007347))

        // Left white page
        val leftPage = Path().apply {
            moveTo(w * 0.48f, h * 0.46f)
            cubicTo(w * 0.35f, h * 0.38f, w * 0.22f, h * 0.42f, w * 0.16f, h * 0.48f)
            lineTo(w * 0.20f, h * 0.82f)
            cubicTo(w * 0.28f, h * 0.78f, w * 0.40f, h * 0.76f, w * 0.48f, h * 0.82f)
            close()
        }
        drawPath(leftPage, color = Color(0xFFFFFDF8))

        // Right white page
        val rightPage = Path().apply {
            moveTo(w * 0.52f, h * 0.46f)
            cubicTo(w * 0.65f, h * 0.38f, w * 0.78f, h * 0.42f, w * 0.84f, h * 0.48f)
            lineTo(w * 0.80f, h * 0.82f)
            cubicTo(w * 0.72f, h * 0.78f, w * 0.60f, h * 0.76f, w * 0.52f, h * 0.82f)
            close()
        }
        drawPath(rightPage, color = Color(0xFFFFFDF8))

        // Heart badge floating above book
        val heartPath = Path().apply {
            moveTo(w * 0.5f, h * 0.22f)
            cubicTo(w * 0.45f, h * 0.12f, w * 0.28f, h * 0.12f, w * 0.28f, h * 0.28f)
            cubicTo(w * 0.28f, h * 0.40f, w * 0.45f, h * 0.50f, w * 0.5f, h * 0.54f)
            cubicTo(w * 0.55f, h * 0.50f, w * 0.72f, h * 0.40f, w * 0.72f, h * 0.28f)
            cubicTo(w * 0.72f, h * 0.12f, w * 0.55f, h * 0.12f, w * 0.5f, h * 0.22f)
            close()
        }
        drawPath(heartPath, color = GreenPrimary)

        // White cross in heart
        val strokeWidth = 2.5.dp.toPx()
        val cx = w * 0.5f
        val cy = h * 0.30f
        val arm = w * 0.08f
        drawLine(color = Color.White, start = Offset(cx - arm, cy), end = Offset(cx + arm, cy), strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(color = Color.White, start = Offset(cx, cy - arm), end = Offset(cx, cy + arm), strokeWidth = strokeWidth, cap = StrokeCap.Round)

        // Yellow accent rays top right
        val yellowColor = Color(0xFFF3CA3E)
        val rayWidth = 3.dp.toPx()
        drawLine(color = yellowColor, start = Offset(w * 0.78f, h * 0.18f), end = Offset(w * 0.88f, h * 0.12f), strokeWidth = rayWidth, cap = StrokeCap.Round)
        drawLine(color = yellowColor, start = Offset(w * 0.82f, h * 0.28f), end = Offset(w * 0.94f, h * 0.26f), strokeWidth = rayWidth, cap = StrokeCap.Round)
        drawLine(color = yellowColor, start = Offset(w * 0.76f, h * 0.36f), end = Offset(w * 0.88f, h * 0.42f), strokeWidth = rayWidth, cap = StrokeCap.Round)
    }
}
