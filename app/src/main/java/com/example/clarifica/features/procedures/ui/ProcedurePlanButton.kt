package com.example.clarifica.features.procedures.ui

import com.example.clarifica.core.ui.theme.CornerRadius
import com.example.clarifica.core.ui.theme.AppTextSize
import com.example.clarifica.core.ui.theme.OnGreenPrimary
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.GreenPrimary

@Composable
internal fun ProcedurePlanButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = RoundedCornerShape(CornerRadius.largeCard),
        colors = ButtonDefaults.buttonColors(
            containerColor = GreenPrimary,
            contentColor = OnGreenPrimary,
            disabledContainerColor = GreenPrimary.copy(alpha = 0.75f),
            disabledContentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        elevation = null
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = OnGreenPrimary, strokeWidth = 2.dp)
        } else {
            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(
            if (isLoading) "A adicionar..." else "Adicionar ao meu plano",
            fontSize = AppTextSize.title,
            fontWeight = FontWeight.SemiBold
        )
    }
}
