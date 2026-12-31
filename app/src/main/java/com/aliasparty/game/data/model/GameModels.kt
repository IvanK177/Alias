package com.aliasparty.game.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import java.util.Locale

@Immutable
@Serializable
data class WordItem(
    val id: Int,
    val word: String,
    val points: Int,
    val taboo: List<String>,
    val category: String
)

@Immutable
@Serializable
data class RoundModifier(
    val title: String,
    val description: String
)

@Serializable
data class GameDatabase(
    val words: List<WordItem>,
    val modifiers: List<RoundModifier>
)

@Immutable
data class Team(
    val id: Int,
    val name: String,
    val score: Int = 0,
    val colorIndex: Int = 0
)

enum class GameMode {
    CLASSIC,
    HOT_POTATO
}

enum class HotPotatoPenalty(
    val label: String,
    val pointsPenalty: Int
) {
    NONE("Без штрафа", 0),
    POINTS_3("−3 балла", 3),
    POINTS_5("−5 баллов", 5),
    ELIMINATION("Выбывание", 0)
}

enum class HotPotatoPhase {
    READY,
    PLAYING,
    EXPLODED
}

enum class SoundPack(
    val label: String,
    val subtitle: String
) {
    CLASSIC("Классика", "Чистые игровые сигналы"),
    MEMES("Мемы", "Весёлые мемные эффекты"),
    MUTE("Без звука", "Тихий режим")
}

@Immutable
data class DeckInfo(
    val id: String,
    val title: String,
    val description: String
)

object GameCategories {
    const val LIFE = "Быт и жизнь"
    const val CINEMA_MUSIC = "Кино и музыка"
    const val INTERNET_GAMES = "Интернет и игры"
    const val GENERATION_GAP = "Конфликт поколений"
    const val HARDCORE = "Хардкор"
    const val TRAVEL_FUN = "Путешествия и отдых"

    val DECKS = listOf(
        DeckInfo(LIFE, LIFE, "Дедлайны, быт и будни"),
        DeckInfo(CINEMA_MUSIC, CINEMA_MUSIC, "Фильмы, аниме и хиты"),
        DeckInfo(INTERNET_GAMES, INTERNET_GAMES, "Мемы, игры и нейросети"),
        DeckInfo(GENERATION_GAP, GENERATION_GAP, "Зумеры против 90-х"),
        DeckInfo(HARDCORE, HARDCORE, "Абстракции на 2–3 балла"),
        DeckInfo(TRAVEL_FUN, TRAVEL_FUN, "Отпуск, драйв и тусовки")
    )

    val ALL: List<String> = DECKS.map { it.id }
}

@Immutable
data class MatchSettings(
    val teams: List<Team> = defaultTeams(),
    val selectedCategories: Set<String> = GameCategories.ALL.toSet(),
    val roundDurationSeconds: Int = 60,
    val targetScore: Int = 30,
    val skipPenalty: Int = 1,
    val modifiersEnabled: Boolean = true,
    val tabooEnabled: Boolean = true,
    val variablePointsEnabled: Boolean = true,
    val hotPotatoRounds: Int = 5,
    val hotPotatoPenalty: HotPotatoPenalty = HotPotatoPenalty.POINTS_3,
    val hotPotatoTabooEnabled: Boolean = false,
    val soundPack: SoundPack = SoundPack.CLASSIC,
    val goldenMomentsEnabled: Boolean = false
) {
    companion object {
        const val MIN_TEAMS = 2
        const val MAX_TEAMS = 16
        const val MIN_TARGET_SCORE = 1
        const val MAX_TARGET_SCORE = 500

        val DURATION_OPTIONS = listOf(30, 45, 60, 90)
        val TARGET_SCORE_OPTIONS = listOf(20, 30, 40, 50, 75)
        val SKIP_PENALTY_OPTIONS = listOf(0, 1, 2)
        val HOT_POTATO_ROUNDS_OPTIONS = listOf(3, 5, 7, 10)

        fun defaultTeams(): List<Team> = listOf(
            Team(id = 1, name = "Игрок 1", score = 0, colorIndex = 0),
            Team(id = 2, name = "Игрок 2", score = 0, colorIndex = 1)
        )
    }
}

enum class WordOutcome {
    GUESSED,
    SKIPPED,
    IGNORED
}

@Immutable
data class PlayedWord(
    val word: WordItem,
    val outcome: WordOutcome,
    val durationMillis: Long = 0L,
    val teamId: Int? = null,
    val teamName: String? = null,
    val isLastOnTimer: Boolean = false
)

@Immutable
data class KillerWordAward(
    val word: String,
    val durationMillis: Long
)

@Immutable
data class MachineGunAward(
    val teamName: String,
    val teamColorIndex: Int,
    val streakCount: Int,
    val avgSecondsPerWord: Double
)

@Immutable
data class SkipMasterAward(
    val teamName: String,
    val teamColorIndex: Int,
    val skipCount: Int
)

@Immutable
data class MatchNominations(
    val killerWord: KillerWordAward? = null,
    val machineGun: MachineGunAward? = null,
    val skipMaster: SkipMasterAward? = null
)

enum class GoldenMomentType(val label: String) {
    LAUGH_PEAK("Пик смеха"),
    LONGEST_WORD("Слово-убийца"),
    FINAL_PANIC("Финал")
}

@Immutable
data class GoldenMoment(
    val id: String,
    val roundNumber: Int,
    val teamName: String,
    val type: GoldenMomentType,
    val title: String,
    val subtitle: String,
    val audioFilePath: String,
    val recordingDurationMillis: Long,
    val trimStartMillis: Long,
    val trimEndMillis: Long
)

@Immutable
data class GameUiState(
    val isDataLoaded: Boolean = false,
    val dataError: String? = null,
    val totalWordsCount: Int = 0,
    val totalModifiersCount: Int = 0,
    val categoryWordCounts: Map<String, Int> = emptyMap(),
    val gameMode: GameMode = GameMode.CLASSIC,
    val settings: MatchSettings = MatchSettings(),
    val teams: List<Team> = MatchSettings.defaultTeams(),
    val currentTeamIndex: Int = 0,
    val roundNumber: Int = 1,
    val currentModifier: RoundModifier? = null,
    val currentWord: WordItem? = null,
    val nextWord: WordItem? = null,
    val remainingSeconds: Int = 60,
    val isRoundActive: Boolean = false,
    val isRoundFinished: Boolean = false,
    val roundPlayedWords: List<PlayedWord> = emptyList(),
    val winnerTeam: Team? = null,
    val hotPotatoPhase: HotPotatoPhase = HotPotatoPhase.READY,
    val hotPotatoTotalRounds: Int = 5,
    val hotPotatoExplodedTeam: Team? = null,
    val hotPotatoRoundSurvivor: Team? = null,
    val hotPotatoEliminatedTeamIds: Set<Int> = emptySet(),
    val hotPotatoRoundWordsGuessed: Int = 0,
    val hotPotatoLastPassedFrom: String? = null,
    val matchNominations: MatchNominations = MatchNominations(),
    val lastRoundMoments: List<GoldenMoment> = emptyList(),
    val allMatchMoments: List<GoldenMoment> = emptyList(),
    val isRecordingAudio: Boolean = false,
    val matchHistory: List<MatchHistoryEntry> = emptyList()
) {
    val currentTeam: Team?
        get() = teams.getOrNull(currentTeamIndex)

    val selectedWordsCount: Int
        get() = settings.selectedCategories.sumOf { categoryWordCounts[it] ?: 0 }

    val canStartMatch: Boolean
        get() = isDataLoaded &&
            settings.teams.size >= MatchSettings.MIN_TEAMS &&
            settings.selectedCategories.isNotEmpty() &&
            selectedWordsCount > 0

    val nextActiveTeam: Team?
        get() {
            if (teams.isEmpty()) return null
            for (offset in 1..teams.size) {
                val candidate = teams[(currentTeamIndex + offset) % teams.size]
                if (candidate.id !in hotPotatoEliminatedTeamIds) return candidate
            }
            return null
        }

    val guessedCount: Int
        get() = roundPlayedWords.count { it.outcome == WordOutcome.GUESSED }

    val skippedCount: Int
        get() = roundPlayedWords.count { it.outcome == WordOutcome.SKIPPED }

    val ignoredCount: Int
        get() = roundPlayedWords.count { it.outcome == WordOutcome.IGNORED }

    val roundGuessedPoints: Int
        get() = roundPlayedWords
            .filter { it.outcome == WordOutcome.GUESSED }
            .sumOf { wordPoints(it.word) }

    val roundPenaltyPoints: Int
        get() = skippedCount * settings.skipPenalty

    val roundDelta: Int
        get() = roundGuessedPoints - roundPenaltyPoints

    val projectedCurrentTeamScore: Int
        get() = ((currentTeam?.score ?: 0) + roundDelta).coerceAtLeast(0)

    val wouldCurrentTeamWin: Boolean
        get() = projectedCurrentTeamScore >= settings.targetScore

    val isHotPotatoRoundComplete: Boolean
        get() = settings.hotPotatoPenalty != HotPotatoPenalty.ELIMINATION ||
            teams.count { it.id !in hotPotatoEliminatedTeamIds } <= 1

    val isHotPotatoMatchOverOnExplosion: Boolean
        get() = hotPotatoPhase == HotPotatoPhase.EXPLODED &&
            isHotPotatoRoundComplete &&
            roundNumber >= hotPotatoTotalRounds

    fun wordPoints(word: WordItem): Int =
        if (settings.variablePointsEnabled) word.points else 1
}

fun formatPoints(points: Int): String {
    val absValue = kotlin.math.abs(points)
    val mod10 = absValue % 10
    val mod100 = absValue % 100
    val suffix = when {
        mod100 in 11..14 -> "баллов"
        mod10 == 1 -> "балл"
        mod10 in 2..4 -> "балла"
        else -> "баллов"
    }
    return "$points $suffix"
}

fun formatPointsDelta(delta: Int): String {
    val prefix = if (delta > 0) "+" else ""
    return "$prefix${formatPoints(delta)}"
}

fun formatSecondsDecimal(durationMillis: Long): String {
    val seconds = durationMillis.coerceAtLeast(0L) / 1000.0
    return "%.1f сек".format(Locale.US, seconds)
}

fun formatWordsCount(count: Int): String {
    val absValue = kotlin.math.abs(count)
    val mod10 = absValue % 10
    val mod100 = absValue % 100
    val suffix = when {
        mod100 in 11..14 -> "слов"
        mod10 == 1 -> "слово"
        mod10 in 2..4 -> "слова"
        else -> "слов"
    }
    return "$count $suffix"
}

fun formatCardsCount(count: Int): String {
    val absValue = kotlin.math.abs(count)
    val mod10 = absValue % 10
    val mod100 = absValue % 100
    val suffix = when {
        mod100 in 11..14 -> "карточек"
        mod10 == 1 -> "карточка"
        mod10 in 2..4 -> "карточки"
        else -> "карточек"
    }
    return "$count $suffix"
}

fun formatTimestampMmSs(millis: Long): String {
    val totalSeconds = (millis.coerceAtLeast(0L) / 1000L).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(Locale.US, minutes, seconds)
}
