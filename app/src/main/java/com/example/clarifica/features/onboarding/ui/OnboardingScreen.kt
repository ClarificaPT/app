package com.example.clarifica.features.onboarding.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.R
import com.example.clarifica.core.ui.theme.*
import kotlinx.coroutines.launch

data class OnboardingPage(
    val topHeaderTitle: String,
    val title: String,
    val subtitle: String,
    val imageResId: Int,
    val buttonText: String,
    val bottomFooterText: String? = null
)

val onboardingPages = listOf(
    OnboardingPage(
        topHeaderTitle = "ULS BARCELOS/ESPOSENDE",
        title = "A sua saúde,\ncom mais informação.",
        subtitle = "Uma aplicação para aprender,\nprevenir e cuidar melhor de si.",
        imageResId = R.drawable.onboarding_elderly,
        buttonText = "Começar",
        bottomFooterText = null
    ),
    OnboardingPage(
        topHeaderTitle = "CONHEÇA A APLICAÇÃO",
        title = "Tudo o que precisa\npara cuidar melhor\nda sua saúde.",
        subtitle = "Explore conteúdos simples e úteis\npara o ajudar no dia a dia.",
        imageResId = R.drawable.onboarding_learn_book,
        buttonText = "Continuar",
        bottomFooterText = "Pode explorar estas funcionalidades quando quiser."
    ),
    OnboardingPage(
        topHeaderTitle = "GESTÃO DE MEDICAÇÃO",
        title = "Guarde a sua medicação\ncom total segurança.",
        subtitle = "Os seus dados são privados e ficam guardados apenas no seu telemóvel.",
        imageResId = R.drawable.onboarding_medication,
        buttonText = "Continuar",
        bottomFooterText = "Pode explorar estas funcionalidades quando quiser."
    )
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit = {}
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val coroutineScope = rememberCoroutineScope()

    val currentPage = onboardingPages[pagerState.currentPage]
    val totalPages = onboardingPages.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header Info
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currentPage.topHeaderTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = GreenPrimary
            )

            Text(
                text = "${pagerState.currentPage + 1} de $totalPages",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Progress Bar Segments
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 0 until totalPages) {
                val isActive = i <= pagerState.currentPage
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(
                            if (isActive) GreenPrimary else Color(0xFFE2EBE6),
                            CircleShape
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Pager for Onboarding Pages
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { pageIndex ->
            val page = onboardingPages[pageIndex]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title
                Text(
                    text = page.title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    lineHeight = 34.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Subtitle
                Text(
                    text = page.subtitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Illustration Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier.fillMaxSize(0.85f)
                    ) {
                        drawOval(color = GreenContainer.copy(alpha = 0.75f))
                    }

                    Image(
                        painter = painterResource(id = page.imageResId),
                        contentDescription = null,
                        modifier = Modifier.fillMaxHeight(0.92f),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Button
        Button(
            onClick = {
                if (pagerState.currentPage < totalPages - 1) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                } else {
                    onFinish()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
        ) {
            Text(
                text = currentPage.buttonText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Footer helper text
        if (currentPage.bottomFooterText != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = currentPage.bottomFooterText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OnboardingScreenPreview() {
    ClarificaTheme {
        OnboardingScreen()
    }
}
