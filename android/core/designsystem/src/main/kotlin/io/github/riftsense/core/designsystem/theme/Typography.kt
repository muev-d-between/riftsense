package io.github.riftsense.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.riftsense.core.designsystem.R

private val LatinFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_semibold, FontWeight.SemiBold),
)

private val ArabicFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
)

fun riftFontFamily(language: String): FontFamily =
    if (language.startsWith("ar")) ArabicFontFamily else LatinFontFamily

fun riftTypography(language: String): Typography {
    val family = riftFontFamily(language)
    val isArabic = language.startsWith("ar")
    val tracking = if (isArabic) 0.sp else 0.sp
    fun style(
        size: Float,
        lineHeight: Float,
        weight: FontWeight,
        letterSpacing: Float = 0f,
        arabicLineHeightExtra: Float = 0f,
    ) = TextStyle(
        fontFamily = family,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = (lineHeight + if (isArabic) arabicLineHeightExtra else 0f).sp,
        letterSpacing = if (isArabic) 0.sp else letterSpacing.sp,
    )

    return Typography(
        displayLarge = style(57f, 64f, FontWeight.Normal, tracking.value),
        displayMedium = style(45f, 52f, FontWeight.Normal, tracking.value),
        displaySmall = style(36f, 44f, FontWeight.Normal, tracking.value),
        headlineLarge = style(32f, 40f, FontWeight.Normal, tracking.value),
        headlineMedium = style(28f, 36f, FontWeight.Normal, tracking.value),
        headlineSmall = style(24f, 32f, FontWeight.Normal, tracking.value),
        titleLarge = style(22f, 28f, FontWeight.Normal, tracking.value),
        titleMedium = style(16f, 24f, FontWeight.Medium, 0.15f),
        titleSmall = style(14f, 20f, FontWeight.Medium, 0.1f),
        bodyLarge = style(16f, 24f, FontWeight.Normal, 0.5f, arabicLineHeightExtra = 4f),
        bodyMedium = style(14f, 20f, FontWeight.Normal, 0.25f, arabicLineHeightExtra = 4f),
        bodySmall = style(12f, 16f, FontWeight.Normal, 0.4f, arabicLineHeightExtra = 4f),
        labelLarge = style(14f, 20f, FontWeight.Medium, 0.1f, arabicLineHeightExtra = 4f),
        labelMedium = style(12f, 16f, FontWeight.Medium, 0.5f, arabicLineHeightExtra = 4f),
        labelSmall = style(11f, 16f, FontWeight.Medium, 0.5f, arabicLineHeightExtra = 4f),
    )
}
