package com.aliasparty.game.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
@Serializable
data class MatchHistoryTeam(
    val name: String,
    val score: Int,
    val colorIndex: Int
)

@Immutable
@Serializable
data class MatchHistoryNominations(
    val killerWord: String? = null,
    val killerWordDurationMillis: Long? = null,
    val machineGunTeam: String? = null,
    val machineGunStreak: Int? = null,
    val machineGunAvgSeconds: Double? = null,
    val skipMasterTeam: String? = null,
    val skipMasterCount: Int? = null
)

@Immutable
@Serializable
data class MatchHistoryEntry(
    val id: String,
    val playedAtMillis: Long,
    val gameMode: String,
    val winnerName: String,
    val winnerScore: Int,
    val totalRounds: Int,
    val teams: List<MatchHistoryTeam>,
    val selectedCategories: List<String>,
    val nominations: MatchHistoryNominations = MatchHistoryNominations()
)

fun formatMatchDate(epochMillis: Long): String {
    val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return formatter.format(Date(epochMillis))
}

fun formatMatchesCount(count: Int): String {
    val absValue = kotlin.math.abs(count)
    val mod10 = absValue % 10
    val mod100 = absValue % 100
    val suffix = when {
        mod100 in 11..14 -> "матчей"
        mod10 == 1 -> "матч"
        mod10 in 2..4 -> "матча"
        else -> "матчей"
    }
    return "$count $suffix"
}

fun formatRoundsCount(count: Int): String {
    val absValue = kotlin.math.abs(count)
    val mod10 = absValue % 10
    val mod100 = absValue % 100
    val suffix = when {
        mod100 in 11..14 -> "раундов"
        mod10 == 1 -> "раунд"
        mod10 in 2..4 -> "раунда"
        else -> "раундов"
    }
    return "$count $suffix"
}
