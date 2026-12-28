package com.example.clarifica.core.ui.components

import com.example.clarifica.core.ui.theme.HeaderStart
import com.example.clarifica.core.ui.theme.HeaderEnd
import com.example.clarifica.core.ui.theme.HeaderAccent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.example.clarifica.core.ui.theme.GreenContainer

@Composable
fun TopBackgroundHeader(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(HeaderStart, HeaderEnd)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width

            // Outer mint organic arc
            val outerPath = Path().apply {
                moveTo(w * 0.40f, 0f)
                cubicTo(
                    w * 0.52f, 110.dp.toPx(),
                    w * 0.70f, 230.dp.toPx(),
                    w, 250.dp.toPx()
                )
                lineTo(w, 0f)
                close()
            }
            drawPath(outerPath, color = GreenContainer.copy(alpha = 0.85f))

            // Inner green organic arc
            val innerPath = Path().apply {
                moveTo(w * 0.62f, 0f)
                cubicTo(
                    w * 0.74f, 80.dp.toPx(),
                    w * 0.85f, 165.dp.toPx(),
                    w, 180.dp.toPx()
                )
                lineTo(w, 0f)
                close()
            }
            drawPath(innerPath, color = HeaderAccent.copy(alpha = 0.75f))
        }
    }
}
