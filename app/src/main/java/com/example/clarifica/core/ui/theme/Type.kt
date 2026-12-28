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

/** Shared text sizes for page hierarchy and readable supporting text. */
object AppTextSize {
    val caption = 14.sp
    val body = 16.sp
    val title = 18.sp
    val section = 22.sp
    val heading = 24.sp
    val display = 28.sp
    val hero = 32.sp
    val timer = 40.sp
}

object AppLineHeight {
    val caption = 20.sp
    val body = 24.sp
    val title = 24.sp
    val section = 28.sp
    val heading = 32.sp
    val display = 34.sp
    val hero = 40.sp
    val timer = 48.sp
}

private fun appTextStyle(size: androidx.compose.ui.unit.TextUnit, height: androidx.compose.ui.unit.TextUnit, weight: FontWeight) =
    TextStyle(fontFamily = ArimoFontFamily, fontSize = size, lineHeight = height, fontWeight = weight)

val Typography = Typography(
    displayLarge = appTextStyle(AppTextSize.hero, AppLineHeight.hero, FontWeight.Bold),
    displayMedium = appTextStyle(AppTextSize.hero, AppLineHeight.hero, FontWeight.Bold),
    displaySmall = appTextStyle(AppTextSize.display, AppLineHeight.display, FontWeight.Bold),
    headlineLarge = appTextStyle(AppTextSize.hero, AppLineHeight.hero, FontWeight.Bold),
    headlineMedium = appTextStyle(AppTextSize.heading, AppLineHeight.heading, FontWeight.Bold),
    headlineSmall = appTextStyle(AppTextSize.section, AppLineHeight.section, FontWeight.SemiBold),
    titleLarge = appTextStyle(AppTextSize.title, AppLineHeight.title, FontWeight.SemiBold),
    titleMedium = appTextStyle(AppTextSize.title, AppLineHeight.title, FontWeight.Medium),
    titleSmall = appTextStyle(AppTextSize.body, AppLineHeight.body, FontWeight.SemiBold),
    bodyLarge = appTextStyle(AppTextSize.body, AppLineHeight.body, FontWeight.Normal),
    bodyMedium = appTextStyle(AppTextSize.body, AppLineHeight.body, FontWeight.Normal),
    bodySmall = appTextStyle(AppTextSize.caption, AppLineHeight.caption, FontWeight.Normal),
    labelLarge = appTextStyle(AppTextSize.body, AppLineHeight.body, FontWeight.Medium),
    labelMedium = appTextStyle(AppTextSize.caption, AppLineHeight.caption, FontWeight.Medium),
    labelSmall = appTextStyle(AppTextSize.caption, AppLineHeight.caption, FontWeight.Medium)
)
