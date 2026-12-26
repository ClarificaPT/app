package com.example.clarifica.features.procedures.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.GreenPrimary

@Composable
internal fun ProcedureCategoryIcon(category: String, size: Dp = 48.dp) {
    val icon = when (category.uppercase()) {
        "SURGERY" -> Icons.Outlined.Healing
        "ENDOSCOPY" -> Icons.Outlined.Biotech
        "IMAGING_EXAM" -> Icons.Outlined.MonitorHeart
        "LAB_TEST" -> Icons.Outlined.Science
        "NURSING_CARE" -> Icons.Outlined.LocalHospital
        else -> Icons.Outlined.MedicalServices
    }
    Surface(
        modifier = Modifier.size(size),
        shape = RoundedCornerShape(size * 0.3f),
        color = GreenContainer.copy(alpha = 0.65f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(size * 0.5f))
        }
    }
}
