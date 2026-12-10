package com.royal.pokerclub.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.ExperimentalTextApi
import com.royal.pokerclub.R
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalTextApi::class)
private fun variableFont(resource: Int, weight: Int) = Font(
    resource,
    FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight))
)

val RoyalTextFont = FontFamily(
    variableFont(R.font.manrope, 400),
    variableFont(R.font.manrope, 500),
    variableFont(R.font.manrope, 600),
    variableFont(R.font.manrope, 700),
    variableFont(R.font.manrope, 800),
    variableFont(R.font.manrope, 900)
)

val RoyalDisplayFont = FontFamily(
    variableFont(R.font.cormorant_garamond, 400),
    variableFont(R.font.cormorant_garamond, 500),
    variableFont(R.font.cormorant_garamond, 600),
    variableFont(R.font.cormorant_garamond, 700)
)

val Typography = Typography().copy(
    displayLarge = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    displayMedium = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    displaySmall = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    headlineLarge = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    headlineMedium = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    headlineSmall = TextStyle(fontFamily = RoyalDisplayFont, fontWeight = FontWeight.Medium),
    titleLarge = TextStyle(fontFamily = RoyalTextFont, fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    titleMedium = TextStyle(fontFamily = RoyalTextFont, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontFamily = RoyalTextFont, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(
        fontFamily = RoyalTextFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(fontFamily = RoyalTextFont, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = RoyalTextFont, fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = RoyalTextFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    labelMedium = TextStyle(fontFamily = RoyalTextFont, fontWeight = FontWeight.Medium, fontSize = 13.sp),
    labelSmall = TextStyle(fontFamily = RoyalTextFont, fontWeight = FontWeight.Medium, fontSize = 12.sp)
)
