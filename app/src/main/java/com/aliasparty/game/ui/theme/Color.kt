package com.aliasparty.game.ui.theme

import androidx.compose.ui.graphics.Color

// Core deep party backdrop & surfaces
val PartyBackground = Color(0xFF120D26)
val PartySurface = Color(0xFF1E173D)
val PartySurfaceElevated = Color(0xFF2A2152)
val PartySurfaceStroke = Color(0xFF3D3170)

// Vibrant accents
val PartyCoral = Color(0xFFFF3D71)
val PartyCoralDark = Color(0xFFD62558)
val PartyMint = Color(0xFF00E5C3)
val PartyMintDark = Color(0xFF00A890)
val PartyGold = Color(0xFFFFC700)
val PartyViolet = Color(0xFF7B5CFF)
val PartyOrange = Color(0xFFFF7A2F)
val PartySky = Color(0xFF39B8FF)

// Semantic game status colors
val GuessedGreen = Color(0xFF00D68F)
val GuessedGreenDark = Color(0xFF009B67)
val SkipRed = Color(0xFFFF5252)
val SkipRedDark = Color(0xFFD32F2F)

// Card & text colors
val WordCardWhite = Color(0xFFFFFDF9)
val WordCardBack = Color(0xFFEBE4FF)
val WordCardInk = Color(0xFF18122B)
val WordCardMutedInk = Color(0xFF5C5278)

val TextPrimary = Color(0xFFF9F7FF)
val TextSecondary = Color(0xFFC2B8E0)
val TextMuted = Color(0xFF8C81B3)

// Team accent palette (6 vibrant high-contrast colors)
val TeamColors = listOf(
    PartyCoral,
    PartyMint,
    PartyGold,
    PartyViolet,
    PartyOrange,
    PartySky
)

fun teamColor(index: Int): Color = TeamColors[index.mod(TeamColors.size)]

fun pointsBadgeColor(points: Int): Color = when (points) {
    1 -> Color(0xFF00B87A)
    2 -> Color(0xFFFF9800)
    3 -> Color(0xFFFF3D71)
    else -> PartyViolet
}
