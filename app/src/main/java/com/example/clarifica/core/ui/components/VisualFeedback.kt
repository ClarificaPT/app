package com.example.clarifica.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.*

fun Modifier.pressFeedback(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.985f else 1f,
        animationSpec = tween(130),
        label = "card-press"
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CornerRadius.largeCard),
        color = SurfaceColor,
        border = BorderStroke(1.dp, BorderCard)
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            Box(Modifier.size(44.dp).background(GreenContainer, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(24.dp))
            }
            Text(title, fontSize = AppTextSize.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(description, fontSize = AppTextSize.body, color = TextSecondary)
        }
    }
}

@Composable
fun ListLoadingPlaceholder(modifier: Modifier = Modifier) {
    Column(modifier.clearAndSetSemantics { }, verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        repeat(3) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceColor,
                shape = RoundedCornerShape(CornerRadius.largeCard),
                border = BorderStroke(1.dp, BorderCard)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).background(GreenContainer, RoundedCornerShape(14.dp)))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Box(Modifier.fillMaxWidth(.65f).height(16.dp).background(BorderCard, RoundedCornerShape(6.dp)))
                        Box(Modifier.fillMaxWidth(.9f).height(12.dp).background(BorderCard, RoundedCornerShape(6.dp)))
                    }
                }
            }
        }
    }
}
