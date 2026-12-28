package com.example.clarifica.features.onboarding.ui.steps

import com.example.clarifica.core.ui.theme.Spacing
import com.example.clarifica.core.ui.theme.AppLineHeight
import com.example.clarifica.core.ui.theme.AppTextSize
import com.example.clarifica.core.ui.theme.BorderCard
import com.example.clarifica.core.ui.theme.SurfaceColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.ClarificaTheme
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary

@Composable
fun GenderStepContent(
    selectedGender: String?,
    onGenderSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Qual é o seu sexo?",
            fontSize = AppTextSize.display,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            lineHeight = AppLineHeight.display
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Esta informação ajuda-nos a personalizar\nconteúdos relevantes para si.",
            fontSize = AppTextSize.body,
            fontWeight = FontWeight.Normal,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = AppLineHeight.title
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.l),
                modifier = Modifier.fillMaxWidth()
            ) {
                GenderSelectionButton( // Repurposing your existing button code
                    text = "Feminino",
                    icon = Icons.Default.Female,
                    isSelected = selectedGender == "Feminino",
                    onClick = { onGenderSelect("Feminino") }
                )

                GenderSelectionButton(
                    text = "Masculino",
                    icon = Icons.Default.Male,
                    isSelected = selectedGender == "Masculino",
                    onClick = { onGenderSelect("Masculino") }
                )
            }
        }
    }
}

@Composable
fun GenderSelectionButton(
    text: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) GreenContainer else SurfaceColor
    val borderColor = if (isSelected) GreenPrimary else BorderCard
    val contentColor = if (isSelected) GreenPrimary else TextPrimary

    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = contentColor
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = text,
                fontSize = AppTextSize.section,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
@Preview
fun GenderStepContentPreview() {
    ClarificaTheme() {
        GenderStepContent(selectedGender = null, onGenderSelect = {})
    }
}
