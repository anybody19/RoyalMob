package com.royal.pokerclub.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush

val RoyalGold = Color(0xFFD0A64E)
val RoyalLightGold = Color(0xFFF0D58D)
val RoyalBlack = Color(0xFF12100D)
val RoyalGraphite = Color(0xFF201D18)
val RoyalCard = Color(0xFF2A261F)
val RoyalFeaturedCard = Color(0xFF372D1D)
val RoyalCardBorder = Color(0xFF5A482B)
val RoyalText = Color(0xFFF3EEE3)
val RoyalMuted = Color(0xFFBDB5A5)
val RoyalBackdrop = Brush.linearGradient(
    colors = listOf(Color(0xFF27231E), RoyalBlack, Color(0xFF211A13))
)
val RoyalCardSurface = Brush.verticalGradient(
    colors = listOf(Color(0xFF342D23), RoyalCard)
)
