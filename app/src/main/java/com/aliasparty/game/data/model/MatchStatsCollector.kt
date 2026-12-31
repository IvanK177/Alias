package com.aliasparty.game.data.model

class MatchStatsCollector {

    private data class StreakRecord(
        val count: Int,
        val totalDurationMillis: Long
    ) {
        val avgDurationMillis: Double
            get() = totalDurationMillis.toDouble() / count.coerceAtLeast(1)
    }

    private class TeamStats {
        var skipCount: Int = 0
        var activeStreakCount: Int = 0
        var activeStreakDurationMillis: Long = 0L
        var bestMultiStreak: StreakRecord? = null
        var bestSingleDurationMillis: Long? = null
    }

    private val teamStatsMap = mutableMapOf<Int, TeamStats>()
    private var longestWord: KillerWordAward? = null

    fun reset() {
        teamStatsMap.clear()
        longestWord = null
    }

    fun recordWordAttempt(
        teamId: Int,
        word: String,
        outcome: WordOutcome,
        durationMillis: Long
    ) {
        if (outcome == WordOutcome.IGNORED) return
        val safeDuration = durationMillis.coerceAtLeast(0L)
        updateKillerWord(word, safeDuration)

        val stats = teamStatsMap.getOrPut(teamId) { TeamStats() }
        when (outcome) {
            WordOutcome.GUESSED -> {
                if (stats.bestSingleDurationMillis == null || safeDuration < stats.bestSingleDurationMillis!!) {
                    stats.bestSingleDurationMillis = safeDuration
                }
                stats.activeStreakCount += 1
                stats.activeStreakDurationMillis += safeDuration

                if (stats.activeStreakCount >= 2) {
                    val candidate = StreakRecord(
                        count = stats.activeStreakCount,
                        totalDurationMillis = stats.activeStreakDurationMillis
                    )
                    if (isBetterStreak(candidate, stats.bestMultiStreak)) {
                        stats.bestMultiStreak = candidate
                    }
                }
            }

            WordOutcome.SKIPPED -> {
                stats.skipCount += 1
                stats.activeStreakCount = 0
                stats.activeStreakDurationMillis = 0L
            }

            WordOutcome.IGNORED -> Unit
        }
    }

    fun recordStuckWord(
        word: String,
        durationMillis: Long,
        teamId: Int? = null
    ) {
        val safeDuration = durationMillis.coerceAtLeast(0L)
        updateKillerWord(word, safeDuration)
        if (teamId != null) {
            breakTeamStreak(teamId)
        }
    }

    fun breakTeamStreak(teamId: Int) {
        val stats = teamStatsMap[teamId] ?: return
        stats.activeStreakCount = 0
        stats.activeStreakDurationMillis = 0L
    }

    fun buildNominations(teams: List<Team>): MatchNominations {
        val machineGun = selectMachineGunWinner(teams)
        val skipMaster = selectSkipMasterWinner(teams)
        return MatchNominations(
            killerWord = longestWord,
            machineGun = machineGun,
            skipMaster = skipMaster
        )
    }

    private fun updateKillerWord(word: String, durationMillis: Long) {
        val current = longestWord
        if (current == null || durationMillis > current.durationMillis) {
            longestWord = KillerWordAward(word = word, durationMillis = durationMillis)
        }
    }

    private fun isBetterStreak(candidate: StreakRecord, current: StreakRecord?): Boolean {
        if (current == null) return true
        val cmp = candidate.avgDurationMillis.compareTo(current.avgDurationMillis)
        return if (cmp != 0) cmp < 0 else candidate.count > current.count
    }

    private fun selectMachineGunWinner(teams: List<Team>): MachineGunAward? {
        var bestMultiTeam: Team? = null
        var bestMultiRecord: StreakRecord? = null

        for (team in teams) {
            val record = teamStatsMap[team.id]?.bestMultiStreak ?: continue
            if (isBetterStreak(record, bestMultiRecord)) {
                bestMultiRecord = record
                bestMultiTeam = team
            }
        }

        if (bestMultiTeam != null && bestMultiRecord != null) {
            return MachineGunAward(
                teamName = bestMultiTeam.name,
                teamColorIndex = bestMultiTeam.colorIndex,
                streakCount = bestMultiRecord.count,
                avgSecondsPerWord = bestMultiRecord.avgDurationMillis / 1000.0
            )
        }

        // Fallback to fastest single guess if no team had a streak of 2+
        var bestSingleTeam: Team? = null
        var bestSingleMs: Long? = null
        for (team in teams) {
            val ms = teamStatsMap[team.id]?.bestSingleDurationMillis ?: continue
            if (bestSingleMs == null || ms < bestSingleMs) {
                bestSingleMs = ms
                bestSingleTeam = team
            }
        }

        return if (bestSingleTeam != null && bestSingleMs != null) {
            MachineGunAward(
                teamName = bestSingleTeam.name,
                teamColorIndex = bestSingleTeam.colorIndex,
                streakCount = 1,
                avgSecondsPerWord = bestSingleMs / 1000.0
            )
        } else {
            null
        }
    }

    private fun selectSkipMasterWinner(teams: List<Team>): SkipMasterAward? {
        val candidate = teams
            .mapNotNull { team ->
                val count = teamStatsMap[team.id]?.skipCount ?: 0
                if (count > 0) team to count else null
            }
            .maxByOrNull { it.second }
            ?: return null

        return SkipMasterAward(
            teamName = candidate.first.name,
            teamColorIndex = candidate.first.colorIndex,
            skipCount = candidate.second
        )
    }
}
