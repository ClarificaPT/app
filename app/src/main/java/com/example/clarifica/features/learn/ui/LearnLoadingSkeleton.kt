package com.example.clarifica.features.learn.ui

import com.example.clarifica.core.ui.theme.CornerRadius
import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.SurfaceColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.clarifica.core.ui.theme.BorderCard
import com.example.clarifica.core.ui.theme.GreenContainer
@Composable
internal fun LearnLoadingSkeleton() {
    val transition = rememberInfiniteTransition(label = "learn-skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(animation = tween(850), repeatMode = RepeatMode.Reverse),
        label = "learn-skeleton-alpha"
    )
    val placeholderColor = GreenContainer.copy(alpha = alpha)
    val outline = androidx.compose.foundation.BorderStroke(1.dp, BorderCard)

    Column(verticalArrangement = Arrangement.spacedBy(Spacing.l)) {
        Surface(
            Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(CornerRadius.largeCard),
            color = SurfaceColor,
            border = outline
        ) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(24.dp).background(placeholderColor, CircleShape))
                Spacer(Modifier.width(12.dp))
                Box(Modifier.weight(1f).height(16.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
            }
        }

        Box(Modifier.fillMaxWidth(0.42f).height(25.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
        Surface(
            Modifier.fillMaxWidth().height(126.dp),
            shape = RoundedCornerShape(CornerRadius.largeCard),
            color = SurfaceColor,
            border = outline
        ) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
                    Box(Modifier.fillMaxWidth(0.72f).height(18.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
                    Box(Modifier.fillMaxWidth().height(13.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
                    Box(Modifier.fillMaxWidth(0.88f).height(13.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
                }
                Spacer(Modifier.width(14.dp))
                Box(Modifier.size(20.dp).background(placeholderColor, CircleShape))
            }
        }

        Box(Modifier.fillMaxWidth(0.6f).height(25.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                repeat(2) {
                    Surface(
                        Modifier.weight(1f).height(178.dp),
                        shape = RoundedCornerShape(CornerRadius.largeCard),
                        color = SurfaceColor,
                        border = outline
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
                            Box(Modifier.size(32.dp).background(placeholderColor, CircleShape))
                            Box(Modifier.fillMaxWidth(0.82f).height(18.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
                            Box(Modifier.fillMaxWidth().height(13.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
                            Box(Modifier.fillMaxWidth(0.72f).height(13.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
                        }
                    }
                }
            }
        }

        Box(Modifier.fillMaxWidth(0.55f).height(25.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
        repeat(2) {
            Surface(
                Modifier.fillMaxWidth().height(126.dp),
                shape = RoundedCornerShape(CornerRadius.largeCard),
                color = SurfaceColor,
                border = outline
            ) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
                        Box(Modifier.fillMaxWidth(0.72f).height(18.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
                        Box(Modifier.fillMaxWidth().height(13.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
                        Box(Modifier.fillMaxWidth(0.88f).height(13.dp).background(placeholderColor, RoundedCornerShape(CornerRadius.badge)))
                    }
                    Spacer(Modifier.width(14.dp))
                    Box(Modifier.size(20.dp).background(placeholderColor, CircleShape))
                }
            }
        }
    }
}
