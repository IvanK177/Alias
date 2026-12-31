package com.aliasparty.game

import com.aliasparty.game.data.model.AmplitudeSample
import com.aliasparty.game.data.model.GameMode
import com.aliasparty.game.data.model.GoldenMomentType
import com.aliasparty.game.data.model.GoldenMomentsBuilder
import com.aliasparty.game.data.model.WordTimeSpan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GoldenMomentsBuilderTest {

    @Test
    fun `builds laugh peak, longest word, and final panic with clamped windows`() {
        val samples = listOf(
            AmplitudeSample(5_000L, 4_000),
            AmplitudeSample(12_000L, 22_000),
            AmplitudeSample(13_000L, 19_000), // too close to 12s peak
            AmplitudeSample(26_000L, 18_500)  // separated by >= 8s
        )
        val wordSpans = listOf(
            WordTimeSpan("Пицца", 0L, 3_000L),
            WordTimeSpan("Синхрофазотрон", 10_000L, 23_000L)
        )

        val moments = GoldenMomentsBuilder.buildMoments(
            roundNumber = 2,
            teamName = "Лисы",
            gameMode = GameMode.CLASSIC,
            audioFilePath = "/cache/round_2.m4a",
            recordingDurationMillis = 40_000L,
            amplitudeSamples = samples,
            wordSpans = wordSpans
        )

        val peaks = moments.filter { it.type == GoldenMomentType.LAUGH_PEAK }
        assertEquals(2, peaks.size)
        assertEquals("Пик смеха", peaks[0].title)
        assertEquals("Взрыв эмоций", peaks[1].title)

        val longest = moments.firstOrNull { it.type == GoldenMomentType.LONGEST_WORD }
        assertEquals("Слово: Синхрофазотрон", longest?.title)

        val finalPanic = moments.firstOrNull { it.type == GoldenMomentType.FINAL_PANIC }
        assertEquals("Финальная паника", finalPanic?.title)
        assertEquals(40_000L, finalPanic?.trimEndMillis)

        moments.forEach { m ->
            assertTrue(m.trimStartMillis >= 0L)
            assertTrue(m.trimEndMillis <= m.recordingDurationMillis)
            assertTrue(m.trimEndMillis > m.trimStartMillis)
        }
    }

    @Test
    fun `hot potato final highlight uses before explosion title and ignores short recordings`() {
        val shortMoments = GoldenMomentsBuilder.buildMoments(
            roundNumber = 1,
            teamName = "Панды",
            gameMode = GameMode.HOT_POTATO,
            audioFilePath = "/cache/short.m4a",
            recordingDurationMillis = 500L,
            amplitudeSamples = listOf(AmplitudeSample(200L, 25_000)),
            wordSpans = emptyList()
        )
        assertTrue(shortMoments.isEmpty())

        val valid = GoldenMomentsBuilder.buildMoments(
            roundNumber = 1,
            teamName = "Панды",
            gameMode = GameMode.HOT_POTATO,
            audioFilePath = "/cache/round_1.m4a",
            recordingDurationMillis = 20_000L,
            amplitudeSamples = emptyList(),
            wordSpans = emptyList()
        )
        assertEquals(1, valid.size)
        assertEquals("Перед взрывом!", valid[0].title)
    }
}
