package com.example.clarifica.core.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ThreeDotsIcon(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF53616A)
) {
    Canvas(modifier = modifier) {
        val radius = 2.2.dp.toPx()
        val w = size.width
        val centerY = size.height * 0.5f

        drawCircle(color = color, radius = radius, center = Offset(w * 0.2f, centerY))
        drawCircle(color = color, radius = radius, center = Offset(w * 0.5f, centerY))
        drawCircle(color = color, radius = radius, center = Offset(w * 0.8f, centerY))
    }
}
