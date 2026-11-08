package com.example.clarifica.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.example.clarifica.R

val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val ArimoGoogleFont = GoogleFont("Arimo")

val ArimoFontFamily = FontFamily(
    Font(googleFont = ArimoGoogleFont, fontProvider = fontProvider),
    Font(googleFont = ArimoGoogleFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = ArimoGoogleFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = ArimoGoogleFont, fontProvider = fontProvider, weight = FontWeight.Bold)
)

val Typography = Typography(
    displayLarge = TextStyle(fontFamily = ArimoFontFamily),
    displayMedium = TextStyle(fontFamily = ArimoFontFamily),
    displaySmall = TextStyle(fontFamily = ArimoFontFamily),
    headlineLarge = TextStyle(fontFamily = ArimoFontFamily),
    headlineMedium = TextStyle(fontFamily = ArimoFontFamily),
    headlineSmall = TextStyle(fontFamily = ArimoFontFamily),
    titleLarge = TextStyle(fontFamily = ArimoFontFamily),
    titleMedium = TextStyle(fontFamily = ArimoFontFamily),
    titleSmall = TextStyle(fontFamily = ArimoFontFamily),
    bodyLarge = TextStyle(
        fontFamily = ArimoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(fontFamily = ArimoFontFamily),
    bodySmall = TextStyle(fontFamily = ArimoFontFamily),
    labelLarge = TextStyle(fontFamily = ArimoFontFamily),
    labelMedium = TextStyle(fontFamily = ArimoFontFamily),
    labelSmall = TextStyle(fontFamily = ArimoFontFamily)
)
