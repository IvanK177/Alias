package com.aliasparty.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AliasDarkColorScheme = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = AccentOnPrimary,
    primaryContainer = PartySurfaceElevated,
    onPrimaryContainer = TextPrimary,
    secondary = PartyCoral,
    onSecondary = TextPrimary,
    secondaryContainer = PartySurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = PartyGold,
    onTertiary = WordCardInk,
    background = PartyBackground,
    onBackground = TextPrimary,
    surface = PartySurface,
    onSurface = TextPrimary,
    surfaceVariant = PartySurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = PartySurfaceStroke,
    error = SkipRed,
    onError = TextPrimary
)

@Composable
fun AliasPartyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AliasDarkColorScheme,
        typography = AliasTypography,
        content = content
    )
}
