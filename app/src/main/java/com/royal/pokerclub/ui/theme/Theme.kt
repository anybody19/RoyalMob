package com.royal.pokerclub.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RoyalScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = RoyalBlack,
    primaryContainer = RoyalFeaturedCard,
    onPrimaryContainer = RoyalLightGold,
    secondary = RoyalLightGold,
    background = RoyalBlack,
    onBackground = RoyalText,
    surface = RoyalCard,
    onSurface = RoyalText,
    surfaceVariant = RoyalGraphite,
    onSurfaceVariant = RoyalMuted
)

@Composable
fun ROYALTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = RoyalScheme, typography = Typography, content = content)
}
