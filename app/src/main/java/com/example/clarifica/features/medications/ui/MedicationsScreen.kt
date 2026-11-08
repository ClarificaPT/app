package com.example.clarifica.features.medications.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MedicationsScreen(
    innerPadding: PaddingValues = PaddingValues()
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = innerPadding.calculateBottomPadding())
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Medicamentos",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF005B3D)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Gestão da medicação em breve...",
                fontSize = 16.sp,
                color = Color(0xFF4B5861)
            )
        }
    }
}
