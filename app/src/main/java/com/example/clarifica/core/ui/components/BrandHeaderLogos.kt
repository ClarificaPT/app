package com.example.clarifica.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.clarifica.R

@Composable
fun BrandHeaderLogos(modifier: Modifier = Modifier, logoHeight: Dp = 34.dp) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        ClarificaLogo(modifier = Modifier.size(logoHeight * 1.4f))
        Spacer(Modifier.width(6.dp))
        Image(
            painter = painterResource(R.drawable.ic_sns_logo),
            contentDescription = "SNS - Serviço Nacional de Saúde",
            modifier = Modifier.height(logoHeight)
        )
    }
}
