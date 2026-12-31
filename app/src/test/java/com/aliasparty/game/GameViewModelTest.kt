package com.aliasparty.game

import com.aliasparty.game.audio.RecordedRoundResult
import com.aliasparty.game.audio.RoundRecorder
import com.aliasparty.game.audio.SoundEngine
import com.aliasparty.game.audio.SoundEvent
import com.aliasparty.game.data.model.GameCategories
import com.aliasparty.game.data.model.GameDatabase
import com.aliasparty.game.data.model.HotPotatoPenalty
import com.aliasparty.game.data.model.HotPotatoPhase
import com.aliasparty.game.data.model.MatchHistoryEntry
import com.aliasparty.game.data.model.MatchHistoryTeam
import com.aliasparty.game.data.model.MatchSettings
import com.aliasparty.game.data.model.RoundModifier
import com.aliasparty.game.data.model.SoundPack
import com.aliasparty.game.data.model.WordItem
import com.aliasparty.game.data.model.WordOutcome
import com.aliasparty.game.data.model.formatCardsCount
import com.aliasparty.game.data.model.formatMatchesCount
import com.aliasparty.game.data.model.formatPoints
import com.aliasparty.game.data.model.formatRoundsCount
import com.aliasparty.game.data.model.formatSecondsDecimal
import com.aliasparty.game.data.model.formatWordsCount
import com.aliasparty.game.data.repository.GameDataRepository
import com.aliasparty.game.data.repository.InMemoryMatchHistoryRepository
import com.aliasparty.game.ui.viewmodel.GameViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private var fakeClockMillis = 1000L

    private val fakeDb = GameDatabase(
        words = listOf(
            WordItem(1, "Дедлайн", 1, listOf("срок", "успеть", "время"), GameCategories.LIFE),
            WordItem(2, "Ипотека", 2, listOf("кредит", "квартира", "банк"), GameCategories.LIFE),
            WordItem(3, "Сарказм", 3, listOf("насмешка", "ирония", "шутка"), GameCategories.HARDCORE),
            WordItem(4, "Матрица", 1, listOf("Нео", "таблетка", "симуляция"), GameCategories.CINEMA_MUSIC)
        ),
        modifiers = listOf(
            RoundModifier("Объяснять шёпотом", "Говори тихо."),
            RoundModifier("Только глаголами", "Используй только глаголы.")
        )
    )

    private val fakeRepo = object : GameDataRepository {
        override fun loadGameDatabase(): GameDatabase = fakeDb
    }

    @Before
    fun setUp() {
        fakeClockMillis = 1000L
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `scoring respects variable points toggle and skip penalty`() {
        val vm = GameViewModel(fakeRepo, tickMillis = 1000L, random = Random(42), timeProvider = { fakeClockMillis })
        vm.setVariablePointsEnabled(true)
        vm.setSkipPenalty(1)
        vm.startNewMatch()
        vm.startRound()

        val firstPoints = vm.uiState.value.currentWord!!.points
        vm.markCurrentWord(WordOutcome.GUESSED)
        vm.markCurrentWord(WordOutcome.SKIPPED)

        assertEquals(firstPoints, vm.uiState.value.roundGuessedPoints)
        assertEquals(1, vm.uiState.value.roundPenaltyPoints)
        assertEquals(firstPoints - 1, vm.uiState.value.roundDelta)

        vm.setVariablePointsEnabled(false)
        assertEquals(1, vm.uiState.value.roundGuessedPoints)
        assertEquals(0, vm.uiState.value.roundDelta)

        vm.setSkipPenalty(0)
        assertEquals(0, vm.uiState.value.roundPenaltyPoints)
        assertEquals(1, vm.uiState.value.roundDelta)
    }

    @Test
    fun `togglePlayedWord updates round score and team advances on confirm`() {
        val vm = GameViewModel(fakeRepo, tickMillis = 1000L, random = Random(7), timeProvider = { fakeClockMillis })
        vm.setVariablePointsEnabled(true)
        vm.setSkipPenalty(1)
        vm.setTargetScore(20)
        vm.startNewMatch()
        assertNotNull(vm.uiState.value.currentModifier)

        vm.startRound()
        val word = vm.uiState.value.currentWord!!
        fakeClockMillis += 3000L
        vm.markCurrentWord(WordOutcome.GUESSED)
        vm.finishRoundEarly()

        assertTrue(vm.uiState.value.isRoundFinished)
        assertEquals(word.points, vm.uiState.value.roundDelta)
        assertEquals(2, vm.uiState.value.roundPlayedWords.size)
        assertEquals(1, vm.uiState.value.ignoredCount)

        vm.togglePlayedWord(0)
        assertEquals(-1, vm.uiState.value.roundDelta)
        assertEquals(0, vm.uiState.value.projectedCurrentTeamScore)

        vm.togglePlayedWord(0)
        assertEquals(0, vm.uiState.value.roundDelta)
        assertEquals(WordOutcome.IGNORED, vm.uiState.value.roundPlayedWords[0].outcome)
        assertEquals(2, vm.uiState.value.ignoredCount)

        vm.togglePlayedWord(0)
        assertEquals(word.points, vm.uiState.value.roundDelta)
        assertEquals(1, vm.uiState.value.ignoredCount)
        vm.confirmRoundResults()

        assertEquals(word.points, vm.uiState.value.teams[0].score)
        assertEquals(1, vm.uiState.value.currentTeamIndex)
        assertEquals(2, vm.uiState.value.roundNumber)
        assertNull(vm.uiState.value.winnerTeam)
    }

    @Test
    fun `classic buzzer word is captured as ignored and can be toggled to guessed`() {
        val vm = GameViewModel(fakeRepo, tickMillis = 1000L, random = Random(12), timeProvider = { fakeClockMillis })
        vm.setVariablePointsEnabled(true)
        vm.setSkipPenalty(1)
        vm.setTargetScore(20)
        vm.startNewMatch()
        vm.startRound()

        val buzzerWord = vm.uiState.value.currentWord!!
        fakeClockMillis += 4000L
        vm.finishRoundEarly()

        val played = vm.uiState.value.roundPlayedWords
        assertEquals(1, played.size)
        assertEquals(buzzerWord.id, played[0].word.id)
        assertEquals(WordOutcome.IGNORED, played[0].outcome)
        assertTrue(played[0].isLastOnTimer)
        assertEquals(0, vm.uiState.value.roundDelta)
        assertEquals(1, vm.uiState.value.ignoredCount)

        // Single tap flips IGNORED -> GUESSED and counts its points
        vm.togglePlayedWord(0)
        assertEquals(WordOutcome.GUESSED, vm.uiState.value.roundPlayedWords[0].outcome)
        assertEquals(buzzerWord.points, vm.uiState.value.roundDelta)
        assertEquals(0, vm.uiState.value.ignoredCount)
    }

    @Test
    fun `hot potato explosion captures played words and allows review score recalculation`() = runTest(dispatcher) {
        val vm = GameViewModel(fakeRepo, tickMillis = 1000L, random = Random(99), timeProvider = { fakeClockMillis })
        vm.setHotPotatoRounds(1)
        vm.setHotPotatoPenalty(HotPotatoPenalty.NONE)
        vm.startHotPotatoMatch()
        vm.startHotPotatoRound()

        // Team 0 guesses -> +1, passes to Team 1
        fakeClockMillis += 1500L
        vm.markHotPotatoWord(WordOutcome.GUESSED)
        // Team 1 skips -> stays with Team 1
        fakeClockMillis += 1000L
        vm.markHotPotatoWord(WordOutcome.SKIPPED)
        val explosionWord = vm.uiState.value.currentWord!!

        fakeClockMillis += 2000L
        advanceTimeBy(95_000L)
        runCurrent()

        assertEquals(HotPotatoPhase.EXPLODED, vm.uiState.value.hotPotatoPhase)
        val words = vm.uiState.value.roundPlayedWords
        assertEquals(3, words.size)
        assertEquals(WordOutcome.GUESSED, words[0].outcome)
        assertEquals(WordOutcome.SKIPPED, words[1].outcome)
        assertEquals(WordOutcome.IGNORED, words[2].outcome)
        assertTrue(words[2].isLastOnTimer)
        assertEquals(explosionWord.id, words[2].word.id)
        assertEquals(1, vm.uiState.value.teams[0].score)
        assertEquals(0, vm.uiState.value.teams[1].score)

        // Undo team 0's accidental guess: GUESSED -> SKIPPED -> IGNORED (removes +1, avoids skipMaster)
        vm.togglePlayedWord(0)
        assertEquals(WordOutcome.SKIPPED, vm.uiState.value.roundPlayedWords[0].outcome)
        assertEquals(0, vm.uiState.value.teams[0].score)
        vm.togglePlayedWord(0)
        assertEquals(WordOutcome.IGNORED, vm.uiState.value.roundPlayedWords[0].outcome)
        assertEquals(0, vm.uiState.value.teams[0].score)

        // Team 1's skipped word -> IGNORED (so zero skips total)
        vm.togglePlayedWord(1)
        assertEquals(WordOutcome.IGNORED, vm.uiState.value.roundPlayedWords[1].outcome)

        // Credit explosion word to team 1: IGNORED -> GUESSED (+1)
        vm.togglePlayedWord(2)
        assertEquals(WordOutcome.GUESSED, vm.uiState.value.roundPlayedWords[2].outcome)
        assertEquals(1, vm.uiState.value.teams[1].score)
        assertEquals(1, vm.uiState.value.hotPotatoExplodedTeam?.score)

        vm.advanceAfterHotPotatoExplosion()
        assertNotNull(vm.uiState.value.winnerTeam)
        assertEquals(vm.uiState.value.teams[1].id, vm.uiState.value.winnerTeam!!.id)
        assertNull(vm.uiState.value.matchNominations.skipMaster)
    }

    @Test
    fun `reaching target score declares winner and populates match nominations`() {
        val vm = GameViewModel(fakeRepo, tickMillis = 1000L, random = Random(123), timeProvider = { fakeClockMillis })
        vm.setTargetScore(2)
        vm.setModifiersEnabled(false)
        vm.setVariablePointsEnabled(false)
        vm.startNewMatch()
        assertNull(vm.uiState.value.currentModifier)

        vm.startRound()
        fakeClockMillis += 2000L
        vm.markCurrentWord(WordOutcome.GUESSED)
        val slowWord = vm.uiState.value.currentWord!!.word
        fakeClockMillis += 9500L
        vm.markCurrentWord(WordOutcome.GUESSED)
        vm.finishRoundEarly()

        assertTrue(vm.uiState.value.wouldCurrentTeamWin)
        vm.confirmRoundResults()

        assertNotNull(vm.uiState.value.winnerTeam)
        assertEquals(vm.uiState.value.teams[0].id, vm.uiState.value.winnerTeam!!.id)
        assertEquals(2, vm.uiState.value.winnerTeam!!.score)

        val nominations = vm.uiState.value.matchNominations
        assertNotNull(nominations.killerWord)
        assertEquals(slowWord, nominations.killerWord!!.word)
        assertEquals(9500L, nominations.killerWord!!.durationMillis)
        assertNotNull(nominations.machineGun)
        assertEquals(vm.uiState.value.teams[0].name, nominations.machineGun!!.teamName)
        assertNull(nominations.skipMaster)
    }

    @Test
    fun `hot potato passes phone on guess, keeps on skip, explodes with penalty, and finishes match`() = runTest(dispatcher) {
        val vm = GameViewModel(fakeRepo, tickMillis = 1000L, random = Random(99), timeProvider = { fakeClockMillis })
        vm.setHotPotatoRounds(1)
        vm.setHotPotatoPenalty(HotPotatoPenalty.POINTS_3)
        vm.startHotPotatoMatch()
        assertEquals(HotPotatoPhase.READY, vm.uiState.value.hotPotatoPhase)

        vm.startHotPotatoRound()
        assertEquals(HotPotatoPhase.PLAYING, vm.uiState.value.hotPotatoPhase)
        assertEquals(0, vm.uiState.value.currentTeamIndex)

        // Skip keeps turn on team 0
        fakeClockMillis += 2000L
        vm.markHotPotatoWord(WordOutcome.SKIPPED)
        assertEquals(0, vm.uiState.value.currentTeamIndex)

        // Guess awards +1 to team 0 and passes phone to team 1
        fakeClockMillis += 1500L
        vm.markHotPotatoWord(WordOutcome.GUESSED)
        assertEquals(1, vm.uiState.value.teams[0].score)
        assertEquals(1, vm.uiState.value.currentTeamIndex)

        // Advance hidden timer past max 90s -> must explode on team 1
        fakeClockMillis += 45000L
        advanceTimeBy(95_000L)
        runCurrent()

        assertEquals(HotPotatoPhase.EXPLODED, vm.uiState.value.hotPotatoPhase)
        assertEquals(vm.uiState.value.teams[1].id, vm.uiState.value.hotPotatoExplodedTeam?.id)
        assertEquals(-3, vm.uiState.value.teams[1].score)
        assertTrue(vm.uiState.value.isHotPotatoMatchOverOnExplosion)

        vm.advanceAfterHotPotatoExplosion()
        assertNotNull(vm.uiState.value.winnerTeam)
        assertEquals(vm.uiState.value.teams[0].id, vm.uiState.value.winnerTeam!!.id)
        assertNotNull(vm.uiState.value.matchNominations.killerWord)
        assertNotNull(vm.uiState.value.matchNominations.skipMaster)
        assertEquals(vm.uiState.value.teams[0].name, vm.uiState.value.matchNominations.skipMaster!!.teamName)
    }

    @Test
    fun `hot potato none penalty deducts zero points on explosion`() = runTest(dispatcher) {
        val vm = GameViewModel(fakeRepo, tickMillis = 1000L, random = Random(99), timeProvider = { fakeClockMillis })
        vm.setHotPotatoRounds(1)
        vm.setHotPotatoPenalty(HotPotatoPenalty.NONE)
        vm.startHotPotatoMatch()
        vm.startHotPotatoRound()

        // Team 0 guesses -> score 1, passes phone to team 1
        vm.markHotPotatoWord(WordOutcome.GUESSED)
        assertEquals(1, vm.uiState.value.teams[0].score)
        assertEquals(0, vm.uiState.value.teams[1].score)

        advanceTimeBy(95_000L)
        runCurrent()

        assertEquals(HotPotatoPhase.EXPLODED, vm.uiState.value.hotPotatoPhase)
        assertEquals(0, vm.uiState.value.teams[1].score)
        assertEquals(vm.uiState.value.teams[1].id, vm.uiState.value.hotPotatoExplodedTeam?.id)
        assertTrue(vm.uiState.value.isHotPotatoMatchOverOnExplosion)
    }

    @Test
    fun `hot potato elimination mode removes exploded team and rewards survivor`() = runTest(dispatcher) {
        val vm = GameViewModel(fakeRepo, tickMillis = 1000L, random = Random(5), timeProvider = { fakeClockMillis })
        vm.setHotPotatoRounds(1)
        vm.setHotPotatoPenalty(HotPotatoPenalty.ELIMINATION)
        vm.startHotPotatoMatch()
        vm.startHotPotatoRound()

        advanceTimeBy(95_000L)
        runCurrent()

        assertEquals(HotPotatoPhase.EXPLODED, vm.uiState.value.hotPotatoPhase)
        assertEquals(1, vm.uiState.value.hotPotatoEliminatedTeamIds.size)
        assertNotNull(vm.uiState.value.hotPotatoRoundSurvivor)
        assertEquals(3, vm.uiState.value.hotPotatoRoundSurvivor!!.score)
        assertTrue(vm.uiState.value.isHotPotatoMatchOverOnExplosion)
    }

    @Test
    fun `sound pack switching previews only unmuted packs and classic emits ticks and round end`() = runTest(dispatcher) {
        data class PlayedSound(val event: SoundEvent, val rate: Float, val volume: Float)
        val recorded = mutableListOf<PlayedSound>()
        var currentPack = SoundPack.CLASSIC
        val recordingEngine = object : SoundEngine {
            override fun setSoundPack(pack: SoundPack) {
                currentPack = pack
            }
            override fun play(event: SoundEvent, rate: Float, volume: Float) {
                recorded += PlayedSound(event, rate, volume)
            }
            override fun release() = Unit
        }

        val vm = GameViewModel(
            repository = fakeRepo,
            tickMillis = 1000L,
            random = Random(11),
            timeProvider = { fakeClockMillis },
            soundEngine = recordingEngine
        )

        vm.setSoundPack(SoundPack.MEMES)
        assertEquals(SoundPack.MEMES, currentPack)
        assertEquals(SoundPack.MEMES, vm.uiState.value.settings.soundPack)
        assertEquals(1, recorded.size)
        assertEquals(SoundEvent.CORRECT, recorded.first().event)

        vm.setSoundPack(SoundPack.MUTE)
        assertEquals(SoundPack.MUTE, currentPack)
        // Mute must not play preview sound
        assertEquals(1, recorded.size)

        recorded.clear()
        vm.setRoundDuration(7)
        vm.startNewMatch()
        vm.startRound()

        vm.markCurrentWord(WordOutcome.GUESSED)
        vm.markCurrentWord(WordOutcome.SKIPPED)
        assertEquals(SoundEvent.CORRECT, recorded[0].event)
        assertEquals(SoundEvent.SKIP, recorded[1].event)

        advanceTimeBy(7_500L)
        runCurrent()

        val ticks = recorded.filter { it.event == SoundEvent.TICK }
        assertEquals(4, ticks.size)
        assertTrue(ticks.last().rate > ticks.first().rate)
        assertEquals(1, recorded.count { it.event == SoundEvent.COUNTDOWN_3S })
        assertEquals(1, recorded.count { it.event == SoundEvent.ROUND_END })
    }

    @Test
    fun `hot potato emits escalating tension pulses and explosion sound`() = runTest(dispatcher) {
        data class PlayedSound(val event: SoundEvent, val rate: Float, val volume: Float)
        val recorded = mutableListOf<PlayedSound>()
        val recordingEngine = object : SoundEngine {
            override fun setSoundPack(pack: SoundPack) = Unit
            override fun play(event: SoundEvent, rate: Float, volume: Float) {
                recorded += PlayedSound(event, rate, volume)
            }
            override fun release() = Unit
        }

        val vm = GameViewModel(
            repository = fakeRepo,
            tickMillis = 1000L,
            random = Random(99),
            timeProvider = { fakeClockMillis },
            soundEngine = recordingEngine
        )

        vm.setHotPotatoRounds(1)
        vm.startHotPotatoMatch()
        vm.startHotPotatoRound()
        vm.markHotPotatoWord(WordOutcome.GUESSED)
        vm.markHotPotatoWord(WordOutcome.SKIPPED)

        advanceTimeBy(95_000L)
        runCurrent()

        assertEquals(SoundEvent.CORRECT, recorded[0].event)
        assertEquals(SoundEvent.SKIP, recorded[1].event)

        val pulses = recorded.filter { it.event == SoundEvent.TENSION_PULSE }
        assertTrue("Expected tension pulses during Hot Potato round", pulses.size >= 10)
        assertTrue("First pulse should be slower (< 1.0f)", pulses.first().rate < 1.0f)
        assertTrue("Final pulse should escalate (>= 1.5f)", pulses.last().rate >= 1.5f)
        assertEquals(1, recorded.count { it.event == SoundEvent.COUNTDOWN_3S })
        assertEquals(1, recorded.count { it.event == SoundEvent.EXPLOSION })
    }

    @Test
    fun `golden moments recorder clears cache on new match, builds highlights, and updates trim`() = runTest(dispatcher) {
        var clearedCount = 0
        var startedCount = 0
        var stoppedCount = 0
        var cancelledCount = 0
        var ampCalls = 0
        val fakeRecorder = object : RoundRecorder {
            override fun startRecording(fileName: String): Boolean {
                startedCount++
                return true
            }
            override fun pollMaxAmplitude(): Int {
                ampCalls++
                return if (ampCalls == 4) 24_000 else 3_000
            }
            override fun stopRecording(): RecordedRoundResult {
                stoppedCount++
                return RecordedRoundResult(filePath = "/cache/fake_round.m4a", durationMillis = 15_000L)
            }
            override fun cancelAndDeleteCurrent() {
                cancelledCount++
            }
            override fun clearAllCache() {
                clearedCount++
            }
            override fun release() = Unit
        }

        val vm = GameViewModel(
            repository = fakeRepo,
            tickMillis = 1000L,
            random = Random(3),
            timeProvider = { fakeClockMillis },
            roundRecorder = fakeRecorder
        )

        // Disabled by default
        assertEquals(false, vm.uiState.value.settings.goldenMomentsEnabled)

        vm.setGoldenMomentsEnabled(true)
        vm.startNewMatch()
        assertEquals(1, clearedCount)

        vm.startRound()
        assertEquals(1, startedCount)
        assertTrue(vm.uiState.value.isRecordingAudio)

        fakeClockMillis += 6_000L
        vm.markCurrentWord(WordOutcome.GUESSED)
        advanceTimeBy(1_500L)
        fakeClockMillis += 1_500L
        runCurrent()

        vm.finishRoundEarly()
        assertEquals(1, stoppedCount)
        assertEquals(false, vm.uiState.value.isRecordingAudio)
        assertTrue("Expected highlights to be created", vm.uiState.value.lastRoundMoments.size >= 2)
        assertEquals(vm.uiState.value.lastRoundMoments.size, vm.uiState.value.allMatchMoments.size)

        val firstMoment = vm.uiState.value.lastRoundMoments.first()
        vm.updateMomentTrimRange(firstMoment.id, 1_000L, 5_000L)
        val updated = vm.uiState.value.lastRoundMoments.first { it.id == firstMoment.id }
        assertEquals(1_000L, updated.trimStartMillis)
        assertEquals(5_000L, updated.trimEndMillis)

        val cancelsBefore = cancelledCount
        vm.stopTimerAndReset()
        assertTrue(cancelledCount > cancelsBefore)
    }

    @Test
    fun `deck multi-select updates selectedWordsCount and disables match start when empty`() {
        val vm = GameViewModel(fakeRepo, tickMillis = 1000L, random = Random(1), timeProvider = { fakeClockMillis })
        assertEquals(4, vm.uiState.value.selectedWordsCount)
        assertTrue(vm.uiState.value.canStartMatch)

        vm.clearSelectedCategories()
        assertEquals(0, vm.uiState.value.selectedWordsCount)
        assertEquals(false, vm.uiState.value.canStartMatch)

        vm.toggleCategory(GameCategories.LIFE)
        assertEquals(2, vm.uiState.value.selectedWordsCount)
        assertTrue(vm.uiState.value.canStartMatch)

        vm.toggleCategory(GameCategories.LIFE)
        assertEquals(0, vm.uiState.value.selectedWordsCount)
        assertEquals(false, vm.uiState.value.canStartMatch)

        vm.selectAllCategories()
        assertEquals(4, vm.uiState.value.selectedWordsCount)
        assertTrue(vm.uiState.value.canStartMatch)
    }

    @Test
    fun `async ioDispatcher loads game database without blocking init`() = runTest(dispatcher) {
        val vm = GameViewModel(
            repository = fakeRepo,
            tickMillis = 1000L,
            random = Random(1),
            timeProvider = { fakeClockMillis },
            ioDispatcher = dispatcher
        )
        assertEquals(false, vm.uiState.value.isDataLoaded)
        runCurrent()
        assertTrue(vm.uiState.value.isDataLoaded)
        assertEquals(4, vm.uiState.value.totalWordsCount)
    }

    @Test
    fun `participants support up to 16 players with sequential default names and unique colors`() {
        val vm = GameViewModel(fakeRepo, tickMillis = 1000L, random = Random(1), timeProvider = { fakeClockMillis })
        assertEquals(listOf("Игрок 1", "Игрок 2"), vm.uiState.value.settings.teams.map { it.name })

        repeat(20) { vm.addTeam() }

        val teams = vm.uiState.value.settings.teams
        assertEquals(16, teams.size)
        assertEquals((1..16).map { "Игрок $it" }, teams.map { it.name })
        assertEquals(16, teams.map { it.colorIndex }.toSet().size)

        val player2Id = teams.first { it.name == "Игрок 2" }.id
        vm.removeTeam(player2Id)
        assertEquals(15, vm.uiState.value.settings.teams.size)

        vm.addTeam()
        val updatedNames = vm.uiState.value.settings.teams.map { it.name }
        assertEquals(16, updatedNames.size)
        assertTrue("Игрок 2" in updatedNames)
        assertEquals(16, updatedNames.toSet().size)
    }

    @Test
    fun `match history records classic and hot potato wins, persists, deletes, and clears`() = runTest(dispatcher) {
        val existing = MatchHistoryEntry(
            id = "old_1",
            playedAtMillis = 500L,
            gameMode = "CLASSIC",
            winnerName = "Архивный победитель",
            winnerScore = 30,
            totalRounds = 4,
            teams = listOf(MatchHistoryTeam("Архивный победитель", 30, 0)),
            selectedCategories = listOf(GameCategories.LIFE)
        )
        val historyRepo = InMemoryMatchHistoryRepository(listOf(existing))
        val vm = GameViewModel(
            repository = fakeRepo,
            tickMillis = 1000L,
            random = Random(42),
            timeProvider = { fakeClockMillis },
            historyRepository = historyRepo
        )
        assertEquals(1, vm.uiState.value.matchHistory.size)
        assertEquals("old_1", vm.uiState.value.matchHistory.first().id)

        // Win a Classic+ match
        vm.setTargetScore(1)
        vm.setVariablePointsEnabled(false)
        vm.startNewMatch()
        vm.startRound()
        fakeClockMillis += 2000L
        vm.markCurrentWord(WordOutcome.GUESSED)
        vm.finishRoundEarly()
        vm.confirmRoundResults()

        assertEquals(2, vm.uiState.value.matchHistory.size)
        assertEquals(2, historyRepo.loadHistory().size)
        val classicEntry = vm.uiState.value.matchHistory.first()
        assertEquals("CLASSIC", classicEntry.gameMode)
        assertEquals(1, classicEntry.winnerScore)
        assertNotNull(classicEntry.nominations.killerWord)

        // Win a Hot Potato match
        fakeClockMillis += 5000L
        vm.setHotPotatoRounds(1)
        vm.setHotPotatoPenalty(HotPotatoPenalty.NONE)
        vm.startHotPotatoMatch()
        vm.startHotPotatoRound()
        vm.markHotPotatoWord(WordOutcome.GUESSED)
        advanceTimeBy(95_000L)
        runCurrent()
        vm.advanceAfterHotPotatoExplosion()

        assertEquals(3, vm.uiState.value.matchHistory.size)
        assertEquals("HOT_POTATO", vm.uiState.value.matchHistory.first().gameMode)

        // Delete single entry
        vm.deleteMatchHistoryEntry("old_1")
        assertEquals(2, vm.uiState.value.matchHistory.size)
        assertEquals(2, historyRepo.loadHistory().size)

        // Clear all
        vm.clearMatchHistory()
        assertTrue(vm.uiState.value.matchHistory.isEmpty())
        assertTrue(historyRepo.loadHistory().isEmpty())

        // Russian pluralization for matches
        assertEquals("1 матч", formatMatchesCount(1))
        assertEquals("2 матча", formatMatchesCount(2))
        assertEquals("5 матчей", formatMatchesCount(5))
        assertEquals("11 матчей", formatMatchesCount(11))
        assertEquals("21 матч", formatMatchesCount(21))
    }

    @Test
    fun `custom target score clamps within valid bounds and rounds format properly`() {
        val vm = GameViewModel(fakeRepo, tickMillis = 1000L, random = Random(1), timeProvider = { fakeClockMillis })
        vm.setTargetScore(85)
        assertEquals(85, vm.uiState.value.settings.targetScore)

        vm.setTargetScore(0)
        assertEquals(MatchSettings.MIN_TARGET_SCORE, vm.uiState.value.settings.targetScore)

        vm.setTargetScore(9999)
        assertEquals(MatchSettings.MAX_TARGET_SCORE, vm.uiState.value.settings.targetScore)

        assertEquals("1 раунд", formatRoundsCount(1))
        assertEquals("2 раунда", formatRoundsCount(2))
        assertEquals("5 раундов", formatRoundsCount(5))
        assertEquals("11 раундов", formatRoundsCount(11))
        assertEquals("21 раунд", formatRoundsCount(21))
    }

    @Test
    fun `russian pluralization and seconds formatters work correctly`() {
        assertEquals("1 балл", formatPoints(1))
        assertEquals("2 балла", formatPoints(2))
        assertEquals("3 балла", formatPoints(3))
        assertEquals("5 баллов", formatPoints(5))
        assertEquals("11 баллов", formatPoints(11))
        assertEquals("21 балл", formatPoints(21))
        assertEquals("14.2 сек", formatSecondsDecimal(14200L))
        assertEquals("1 слово", formatWordsCount(1))
        assertEquals("3 слова", formatWordsCount(3))
        assertEquals("5 слов", formatWordsCount(5))
        assertEquals("1 карточка", formatCardsCount(1))
        assertEquals("2 карточки", formatCardsCount(2))
        assertEquals("5 карточек", formatCardsCount(5))
    }
}
