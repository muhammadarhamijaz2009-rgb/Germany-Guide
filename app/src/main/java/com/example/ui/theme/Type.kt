package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val PlayfairDisplayFontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Medium),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold),
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

val NotoNastaliqUrduFontFamily = FontFamily(
    Font(R.font.noto_nastaliq_urdu, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Medium),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Bold),
)

fun buildAppTypography(isUrdu: Boolean): Typography {
    val displayFamily = if (isUrdu) NotoNastaliqUrduFontFamily else PlayfairDisplayFontFamily
    val bodyFamily = if (isUrdu) NotoNastaliqUrduFontFamily else PlusJakartaSansFontFamily
    val lineHeightBoost = if (isUrdu) 1.45f else 1.0f

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isUrdu) 28.sp else 34.sp,
            lineHeight = (40f * lineHeightBoost).sp,
            letterSpacing = if (isUrdu) 0.sp else (-0.5).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isUrdu) 22.sp else 26.sp,
            lineHeight = (32f * lineHeightBoost).sp,
            letterSpacing = if (isUrdu) 0.sp else (-0.3).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isUrdu) 19.sp else 22.sp,
            lineHeight = (28f * lineHeightBoost).sp,
            letterSpacing = 0.sp
        ),
        titleLarge = TextStyle(
            fontFamily = if (isUrdu) NotoNastaliqUrduFontFamily else PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isUrdu) 17.sp else 19.sp,
            lineHeight = (26f * lineHeightBoost).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isUrdu) 15.sp else 16.sp,
            lineHeight = (22f * lineHeightBoost).sp,
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isUrdu) 13.sp else 14.sp,
            lineHeight = (20f * lineHeightBoost).sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isUrdu) 14.sp else 15.sp,
            lineHeight = (22f * lineHeightBoost).sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isUrdu) 13.sp else 13.5.sp,
            lineHeight = (20f * lineHeightBoost).sp,
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = (17f * lineHeightBoost).sp,
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isUrdu) 13.sp else 14.sp,
            lineHeight = (20f * lineHeightBoost).sp,
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = (16f * lineHeightBoost).sp,
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = (15f * lineHeightBoost).sp,
        )
    )
}
