package com.aliasparty.game.ui.theme

import androidx.compose.ui.graphics.Color

// Graphite + Indigo flat palette
val PartyBackground = Color(0xFF121216)
val PartySurface = Color(0xFF1C1C22)
val PartySurfaceElevated = Color(0xFF26262F)
val PartySurfaceStroke = Color(0xFF353542)

// Primary indigo accent
val AccentPrimary = Color(0xFF6366F1)
val AccentPrimaryLight = Color(0xFFA5B4FC)
val AccentOnPrimary = Color(0xFFFFFFFF)

// Supporting accents
val PartyMint = AccentPrimary
val PartyCoral = Color(0xFFEF4444)
val PartyCoralDark = Color(0xFFDC2626)
val PartyMintDark = Color(0xFF4F46E5)
val PartyGold = Color(0xFFF59E0B)
val PartyViolet = Color(0xFF818CF8)
val PartyOrange = Color(0xFFEF4444)
val PartySky = Color(0xFF38BDF8)

// Functional game status colors (white text on green and red)
val GuessedGreen = Color(0xFF16A34A)
val GuessedGreenDark = Color(0xFF15803D)
val OnGuessedGreen = Color(0xFFFFFFFF)
val SkipRed = Color(0xFFEF4444)
val SkipRedDark = Color(0xFFDC2626)

// Softer off-white word card for dark rooms
val WordCardWhite = Color(0xFFF4F4F7)
val WordCardBack = Color(0xFFDCDCE4)
val WordCardInk = Color(0xFF121216)
val WordCardMutedInk = Color(0xFF5A5A68)

// Typography ink hierarchy
val TextPrimary = Color(0xFFF4F4F6)
val TextSecondary = Color(0xFF9CA3AF)
val TextMuted = Color(0xFF6B7280)

// Team accent palette
val TeamColors = listOf(
    Color(0xFF6366F1),
    Color(0xFFEF4444),
    Color(0xFF16A34A),
    Color(0xFFF59E0B),
    Color(0xFF38BDF8),
    Color(0xFFC084FC)
)

fun teamColor(index: Int): Color = TeamColors[index.mod(TeamColors.size)]

fun pointsBadgeColor(points: Int): Color = when (points) {
    1 -> Color(0xFF16A34A)
    2 -> Color(0xFFF59E0B)
    3 -> Color(0xFFEF4444)
    else -> AccentPrimary
}
