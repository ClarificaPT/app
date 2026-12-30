package com.example.clarifica.core.ui.components

import androidx.compose.animation.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalMedicationSharedScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

val LocalMedicationVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.medicationSharedIcon(slug: String): Modifier {
    val shared = LocalMedicationSharedScope.current
    val visibility = LocalMedicationVisibilityScope.current
    return if (shared != null && visibility != null) {
        with(shared) { this@medicationSharedIcon.sharedElement(rememberSharedContentState("medication-icon-$slug"), visibility) }
    } else this
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.medicationSharedTitle(slug: String): Modifier {
    val shared = LocalMedicationSharedScope.current
    val visibility = LocalMedicationVisibilityScope.current
    return if (shared != null && visibility != null) {
        with(shared) { this@medicationSharedTitle.sharedBounds(rememberSharedContentState("medication-title-$slug"), visibility) }
    } else this
}
