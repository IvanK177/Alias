package com.aliasparty.game.data.model

data class AmplitudeSample(
    val offsetMillis: Long,
    val amplitude: Int
)

data class WordTimeSpan(
    val word: String,
    val startOffsetMillis: Long,
    val endOffsetMillis: Long
) {
    val durationMillis: Long
        get() = (endOffsetMillis - startOffsetMillis).coerceAtLeast(0L)
}

object GoldenMomentsBuilder {
    const val LAUGH_AMPLITUDE_THRESHOLD = 12_000
    const val MIN_PEAK_SEPARATION_MILLIS = 8_000L
    const val DEFAULT_WINDOW_MILLIS = 8_000L
    const val FINAL_PANIC_WINDOW_MILLIS = 9_500L
    const val MIN_RECORDING_MILLIS = 1_000L
    const val MIN_WORD_SPAN_MILLIS = 1_500L

    fun buildMoments(
        roundNumber: Int,
        teamName: String,
        gameMode: GameMode,
        audioFilePath: String,
        recordingDurationMillis: Long,
        amplitudeSamples: List<AmplitudeSample>,
        wordSpans: List<WordTimeSpan>
    ): List<GoldenMoment> {
        if (recordingDurationMillis < MIN_RECORDING_MILLIS) return emptyList()

        val moments = mutableListOf<GoldenMoment>()

        // 1. Amplitude spikes (laughter / screams) — up to 2 well-separated peaks
        val peaks = selectSeparatedPeaks(
            samples = amplitudeSamples,
            threshold = LAUGH_AMPLITUDE_THRESHOLD,
            minSeparationMillis = MIN_PEAK_SEPARATION_MILLIS,
            maxCount = 2
        )
        peaks.forEachIndexed { index, peak ->
            val (start, end) = buildCenteredWindow(
                centerMillis = peak.offsetMillis,
                windowMillis = DEFAULT_WINDOW_MILLIS,
                durationMillis = recordingDurationMillis
            )
            moments += GoldenMoment(
                id = "r${roundNumber}_peak_${index}_${peak.offsetMillis}",
                roundNumber = roundNumber,
                teamName = teamName,
                type = GoldenMomentType.LAUGH_PEAK,
                title = if (index == 0) "Пик смеха" else "Взрыв эмоций",
                subtitle = "Раунд $roundNumber • $teamName • ${formatTimestampMmSs(peak.offsetMillis)}",
                audioFilePath = audioFilePath,
                recordingDurationMillis = recordingDurationMillis,
                trimStartMillis = start,
                trimEndMillis = end
            )
        }

        // 2. Longest word of the round
        val longestSpan = wordSpans
            .filter { it.durationMillis >= MIN_WORD_SPAN_MILLIS }
            .maxByOrNull { it.durationMillis }
        if (longestSpan != null) {
            val end = longestSpan.endOffsetMillis.coerceIn(MIN_RECORDING_MILLIS, recordingDurationMillis)
            val start = (end - 9_000L)
                .coerceAtLeast(longestSpan.startOffsetMillis - 1_000L)
                .coerceIn(0L, (end - MIN_RECORDING_MILLIS).coerceAtLeast(0L))
            moments += GoldenMoment(
                id = "r${roundNumber}_word_${longestSpan.word.hashCode()}_${longestSpan.startOffsetMillis}",
                roundNumber = roundNumber,
                teamName = teamName,
                type = GoldenMomentType.LONGEST_WORD,
                title = "Слово: ${longestSpan.word}",
                subtitle = "Раунд $roundNumber • $teamName • ${formatSecondsDecimal(longestSpan.durationMillis)}",
                audioFilePath = audioFilePath,
                recordingDurationMillis = recordingDurationMillis,
                trimStartMillis = start,
                trimEndMillis = end
            )
        }

        // 3. Final 10 seconds of the round
        if (recordingDurationMillis >= 3_000L) {
            val start = (recordingDurationMillis - FINAL_PANIC_WINDOW_MILLIS).coerceAtLeast(0L)
            val title = if (gameMode == GameMode.HOT_POTATO) {
                "Перед взрывом!"
            } else {
                "Финальная паника"
            }
            moments += GoldenMoment(
                id = "r${roundNumber}_final_$recordingDurationMillis",
                roundNumber = roundNumber,
                teamName = teamName,
                type = GoldenMomentType.FINAL_PANIC,
                title = title,
                subtitle = "Раунд $roundNumber • $teamName • Последние секунды",
                audioFilePath = audioFilePath,
                recordingDurationMillis = recordingDurationMillis,
                trimStartMillis = start,
                trimEndMillis = recordingDurationMillis
            )
        }

        return moments
    }

    private fun selectSeparatedPeaks(
        samples: List<AmplitudeSample>,
        threshold: Int,
        minSeparationMillis: Long,
        maxCount: Int
    ): List<AmplitudeSample> {
        val sortedCandidates = samples
            .filter { it.amplitude >= threshold }
            .sortedByDescending { it.amplitude }

        val selected = mutableListOf<AmplitudeSample>()
        for (candidate in sortedCandidates) {
            if (selected.size >= maxCount) break
            val isFarEnough = selected.all {
                kotlin.math.abs(it.offsetMillis - candidate.offsetMillis) >= minSeparationMillis
            }
            if (isFarEnough) {
                selected += candidate
            }
        }
        return selected.sortedBy { it.offsetMillis }
    }

    private fun buildCenteredWindow(
        centerMillis: Long,
        windowMillis: Long,
        durationMillis: Long
    ): Pair<Long, Long> {
        if (durationMillis <= windowMillis) {
            return 0L to durationMillis
        }
        val half = windowMillis / 2L
        var start = (centerMillis - half).coerceAtLeast(0L)
        var end = start + windowMillis
        if (end > durationMillis) {
            end = durationMillis
            start = (end - windowMillis).coerceAtLeast(0L)
        }
        return start to end
    }
}
