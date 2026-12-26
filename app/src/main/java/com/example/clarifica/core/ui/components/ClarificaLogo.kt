package com.example.clarifica.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.clarifica.R

@Composable
fun ClarificaLogo(
    modifier: Modifier = Modifier,
    contentDescription: String = "Logótipo Clarifica"
) {
    Image(
        painter = painterResource(id = R.drawable.ic_clarifica_logo),
        contentDescription = contentDescription,
        modifier = modifier
    )
}
