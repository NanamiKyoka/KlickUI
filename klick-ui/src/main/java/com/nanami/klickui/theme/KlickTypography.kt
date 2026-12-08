package com.nanami.klickui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class KlickTypography(
    val headlineLarge: TextStyle,
    val headlineLargeMobile: TextStyle,
    val headlineMedium: TextStyle,
    val titleMedium: TextStyle,
    val labelLarge: TextStyle,
    val labelMedium: TextStyle,
    val bodyMedium: TextStyle,
    val labelSmall: TextStyle,
) {
    fun toMaterialTypography(): Typography = Typography(
        displayLarge = headlineLarge,
        displayMedium = headlineLargeMobile,
        displaySmall = headlineMedium,
        headlineLarge = headlineLarge,
        headlineMedium = headlineLargeMobile,
        headlineSmall = headlineMedium,
        titleLarge = headlineMedium,
        titleMedium = titleMedium,
        titleSmall = labelLarge,
        bodyLarge = bodyMedium,
        bodyMedium = bodyMedium,
        bodySmall = labelSmall,
        labelLarge = labelLarge,
        labelMedium = labelMedium,
        labelSmall = labelSmall,
    )
}

fun klickTypography(fontFamily: FontFamily = FontFamily.SansSerif): KlickTypography =
    KlickTypography(
        headlineLarge = TextStyle(
            fontFamily = fontFamily,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 34.sp,
            letterSpacing = (-0.5).sp,
        ),
        headlineLargeMobile = TextStyle(
            fontFamily = fontFamily,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 28.sp,
            letterSpacing = (-0.3).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 24.sp,
            letterSpacing = (-0.2).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 20.sp,
            letterSpacing = (-0.1).sp,
        ),
        labelLarge = TextStyle(
            fontFamily = fontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 18.sp,
            letterSpacing = 0.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 17.sp,
            letterSpacing = 0.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 20.sp,
            letterSpacing = 0.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = fontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 16.sp,
            letterSpacing = 0.sp,
        ),
    )

val LocalKlickTypography = staticCompositionLocalOf { klickTypography() }
