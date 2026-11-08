package com.example.clarifica.core.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun BookIcon(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF005B3D)
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        val w = size.width
        val h = size.height

        val leftPage = Path().apply {
            moveTo(w * 0.5f, h * 0.25f)
            cubicTo(w * 0.35f, h * 0.15f, w * 0.15f, h * 0.18f, w * 0.1f, h * 0.22f)
            lineTo(w * 0.1f, h * 0.82f)
            cubicTo(w * 0.15f, h * 0.78f, w * 0.35f, h * 0.75f, w * 0.5f, h * 0.85f)
            close()
        }
        drawPath(leftPage, color = color, style = Stroke(width = strokeWidth))

        val rightPage = Path().apply {
            moveTo(w * 0.5f, h * 0.25f)
            cubicTo(w * 0.65f, h * 0.15f, w * 0.85f, h * 0.18f, w * 0.9f, h * 0.22f)
            lineTo(w * 0.9f, h * 0.82f)
            cubicTo(w * 0.85f, h * 0.78f, w * 0.65f, h * 0.75f, w * 0.5f, h * 0.85f)
            close()
        }
        drawPath(rightPage, color = color, style = Stroke(width = strokeWidth))

        drawLine(color = color, start = Offset(w * 0.5f, h * 0.25f), end = Offset(w * 0.5f, h * 0.85f), strokeWidth = strokeWidth)
    }
}

@Composable
fun BookOutlineIcon(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF53616A)
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.8.dp.toPx()
        val w = size.width
        val h = size.height

        val leftPage = Path().apply {
            moveTo(w * 0.5f, h * 0.2f)
            cubicTo(w * 0.35f, h * 0.1f, w * 0.15f, h * 0.15f, w * 0.1f, h * 0.2f)
            lineTo(w * 0.1f, h * 0.8f)
            cubicTo(w * 0.15f, h * 0.75f, w * 0.35f, h * 0.7f, w * 0.5f, h * 0.8f)
            close()
        }
        drawPath(leftPage, color = color, style = Stroke(width = strokeWidth))

        val rightPage = Path().apply {
            moveTo(w * 0.5f, h * 0.2f)
            cubicTo(w * 0.65f, h * 0.1f, w * 0.85f, h * 0.15f, w * 0.9f, h * 0.2f)
            lineTo(w * 0.9f, h * 0.8f)
            cubicTo(w * 0.85f, h * 0.75f, w * 0.65f, h * 0.7f, w * 0.5f, h * 0.8f)
            close()
        }
        drawPath(rightPage, color = color, style = Stroke(width = strokeWidth))
    }
}
