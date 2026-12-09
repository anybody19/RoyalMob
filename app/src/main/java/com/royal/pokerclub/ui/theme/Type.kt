package com.royal.pokerclub.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.royal.pokerclub.R
import androidx.compose.ui.unit.sp

private val Manrope = FontFamily(Font(R.font.manrope, FontWeight.Normal))
val RoyalDisplayFont = FontFamily(Font(R.font.cormorant_garamond, FontWeight.Normal))

val Typography = Typography().copy(
    displayLarge = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    displayMedium = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    displaySmall = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    headlineLarge = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    headlineMedium = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    headlineSmall = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    titleLarge = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    titleMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Medium),
    titleSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Medium)
)
