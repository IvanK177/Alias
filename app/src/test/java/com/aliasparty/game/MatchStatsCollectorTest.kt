package com.aliasparty.game

import com.aliasparty.game.data.model.MatchStatsCollector
import com.aliasparty.game.data.model.Team
import com.aliasparty.game.data.model.WordOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MatchStatsCollectorTest {

    private val teams = listOf(
        Team(id = 1, name = "Лисы", score = 10, colorIndex = 0),
        Team(id = 2, name = "Панды", score = 8, colorIndex = 1)
    )

    @Test
    fun `killer word picks slowest word including stuck word`() {
        val collector = MatchStatsCollector()
        collector.recordWordAttempt(1, "Пицца", WordOutcome.GUESSED, 2500L)
        collector.recordWordAttempt(2, "Компас", WordOutcome.SKIPPED, 8400L)
        collector.recordStuckWord("Прокрастинация", 15200L, teamId = 1)

        val nominations = collector.buildNominations(teams)
        assertNotNull(nominations.killerWord)
        assertEquals("Прокрастинация", nominations.killerWord!!.word)
        assertEquals(15200L, nominations.killerWord!!.durationMillis)
    }

    @Test
    fun `machine gun picks fastest multi-guess streak and breaks on skip`() {
        val collector = MatchStatsCollector()
        // Team 1: 2-word streak with avg 3.0s, then skip breaks streak
        collector.recordWordAttempt(1, "А", WordOutcome.GUESSED, 2000L)
        collector.recordWordAttempt(1, "Б", WordOutcome.GUESSED, 4000L)
        collector.recordWordAttempt(1, "В", WordOutcome.SKIPPED, 1000L)
        collector.recordWordAttempt(1, "Г", WordOutcome.GUESSED, 500L)

        // Team 2: 3-word streak with avg 1.5s -> should win Machine Gun!
        collector.recordWordAttempt(2, "Д", WordOutcome.GUESSED, 1000L)
        collector.recordWordAttempt(2, "Е", WordOutcome.GUESSED, 2000L)
        collector.recordWordAttempt(2, "Ж", WordOutcome.GUESSED, 1500L)

        val nominations = collector.buildNominations(teams)
        assertNotNull(nominations.machineGun)
        assertEquals("Панды", nominations.machineGun!!.teamName)
        assertEquals(3, nominations.machineGun!!.streakCount)
        assertEquals(1.5, nominations.machineGun!!.avgSecondsPerWord, 0.001)
    }

    @Test
    fun `skip master picks team with most skips and returns null when zero skips`() {
        val collector = MatchStatsCollector()
        collector.recordWordAttempt(1, "А", WordOutcome.GUESSED, 2000L)
        assertNull(collector.buildNominations(teams).skipMaster)

        collector.recordWordAttempt(1, "Б", WordOutcome.SKIPPED, 1500L)
        collector.recordWordAttempt(2, "В", WordOutcome.SKIPPED, 1500L)
        collector.recordWordAttempt(2, "Г", WordOutcome.SKIPPED, 1500L)

        val nominations = collector.buildNominations(teams)
        assertNotNull(nominations.skipMaster)
        assertEquals("Панды", nominations.skipMaster!!.teamName)
        assertEquals(2, nominations.skipMaster!!.skipCount)
    }

    @Test
    fun `ignored outcome does not count as skip break streak or set killer word`() {
        val collector = MatchStatsCollector()
        collector.recordWordAttempt(1, "А", WordOutcome.GUESSED, 1000L)
        collector.recordWordAttempt(1, "Случайное", WordOutcome.IGNORED, 30000L)
        collector.recordWordAttempt(1, "Б", WordOutcome.GUESSED, 1000L)

        val nominations = collector.buildNominations(teams)
        assertNull(nominations.skipMaster)
        assertNotNull(nominations.machineGun)
        assertEquals(2, nominations.machineGun!!.streakCount)
        assertEquals(1.0, nominations.machineGun!!.avgSecondsPerWord, 0.001)
        assertEquals("А", nominations.killerWord?.word)
    }
}
