package com.example.clarifica.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.clarifica.core.ui.theme.BorderCard
import com.example.clarifica.core.ui.theme.CornerRadius

@Composable
fun AppleCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CornerRadius.card,
    backgroundColor: Color = Color.White,
    borderColor: Color = BorderCard,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val surfaceModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = surfaceModifier
    ) {
        Box {
            content()
        }
    }
}
