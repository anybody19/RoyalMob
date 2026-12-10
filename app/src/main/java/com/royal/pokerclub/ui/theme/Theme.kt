package com.royal.pokerclub.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val RoyalScheme = lightColorScheme(
    primary = RoyalGold,
    onPrimary = RoyalLightGold,
    primaryContainer = RoyalBronze,
    onPrimaryContainer = RoyalLightGold,
    secondary = RoyalBronze,
    onSecondary = RoyalLightGold,
    background = RoyalCashmere,
    onBackground = RoyalText,
    surface = RoyalMilk,
    onSurface = RoyalText,
    surfaceVariant = RoyalTaupe,
    onSurfaceVariant = RoyalWarmBlack,
    outline = RoyalGoldText,
    outlineVariant = RoyalCardBorder,
    error = androidx.compose.ui.graphics.Color(0xFF8B2E21),
    onError = androidx.compose.ui.graphics.Color(0xFFFFF3E7)
)

@Composable
fun ROYALTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = RoyalScheme, typography = Typography, content = content)
}
