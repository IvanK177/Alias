package com.aliasparty.game.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aliasparty.game.audio.MediaRoundRecorder
import com.aliasparty.game.audio.NoOpRoundRecorder
import com.aliasparty.game.audio.NoOpSoundEngine
import com.aliasparty.game.audio.RoundRecorder
import com.aliasparty.game.audio.SoundEngine
import com.aliasparty.game.audio.SoundEvent
import com.aliasparty.game.audio.SoundPoolManager
import com.aliasparty.game.data.model.AmplitudeSample
import com.aliasparty.game.data.model.GameCategories
import com.aliasparty.game.data.model.GameDatabase
import com.aliasparty.game.data.model.GameMode
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.GoldenMomentsBuilder
import com.aliasparty.game.data.model.HotPotatoPenalty
import com.aliasparty.game.data.model.HotPotatoPhase
import com.aliasparty.game.data.model.MatchHistoryEntry
import com.aliasparty.game.data.model.MatchHistoryNominations
import com.aliasparty.game.data.model.MatchHistoryTeam
import com.aliasparty.game.data.model.MatchNominations
import com.aliasparty.game.data.model.MatchSettings
import com.aliasparty.game.data.model.MatchStatsCollector
import com.aliasparty.game.data.model.PlayedWord
import com.aliasparty.game.data.model.RoundModifier
import com.aliasparty.game.data.model.SoundPack
import com.aliasparty.game.data.model.Team
import com.aliasparty.game.data.model.WordDeckEngine
import com.aliasparty.game.data.model.WordItem
import com.aliasparty.game.data.model.WordOutcome
import com.aliasparty.game.data.model.WordTimeSpan
import com.aliasparty.game.data.repository.AssetGameDataRepository
import com.aliasparty.game.data.repository.FileMatchHistoryRepository
import com.aliasparty.game.data.repository.GameDataRepository
import com.aliasparty.game.data.repository.InMemoryMatchHistoryRepository
import com.aliasparty.game.data.repository.MatchHistoryRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class GameViewModel(
    private val repository: GameDataRepository,
    private val tickMillis: Long = 1000L,
    private val random: Random = Random.Default,
    private val timeProvider: () -> Long = { System.currentTimeMillis() },
    private val soundEngine: SoundEngine = NoOpSoundEngine,
    private val roundRecorder: RoundRecorder = NoOpRoundRecorder,
    private val ioDispatcher: CoroutineDispatcher? = null,
    private val historyRepository: MatchHistoryRepository = InMemoryMatchHistoryRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var database: GameDatabase? = null
    private val wordDeckEngine = WordDeckEngine()
    private val modifierDeck = ArrayDeque<RoundModifier>()
    private val statsCollector = MatchStatsCollector()
    private var wordShownAtMillis: Long = 0L
    private var classicRoundStuckWord: Pair<String, Long>? = null
    private var hotPotatoStuckWord: Triple<String, Long, Int>? = null
    private var nextTeamId = 3
    private var timerJob: Job? = null
    private var amplitudeJob: Job? = null
    private var recordingStartedAtMillis: Long = 0L
    private val roundAmplitudeSamples = mutableListOf<AmplitudeSample>()
    private val roundWordSpans = mutableListOf<WordTimeSpan>()

    init {
        soundEngine.setSoundPack(_uiState.value.settings.soundPack)
        loadData()
    }

    fun loadData() {
        val dispatcher = ioDispatcher
        if (dispatcher != null) {
            viewModelScope.launch {
                val (result, history) = withContext(dispatcher) {
                    val dbResult = runCatching { repository.loadGameDatabase() }
                    val loadedHistory = runCatching { historyRepository.loadHistory() }.getOrDefault(emptyList())
                    dbResult to loadedHistory
                }
                _uiState.update { it.copy(matchHistory = history) }
                applyLoadedDatabase(result)
            }
        } else {
            val loadedHistory = runCatching { historyRepository.loadHistory() }.getOrDefault(emptyList())
            _uiState.update { it.copy(matchHistory = loadedHistory) }
            applyLoadedDatabase(runCatching { repository.loadGameDatabase() })
        }
    }

    fun deleteMatchHistoryEntry(entryId: String) {
        val updated = _uiState.value.matchHistory.filterNot { it.id == entryId }
        _uiState.update { it.copy(matchHistory = updated) }
        persistHistory(updated)
    }

    fun clearMatchHistory() {
        _uiState.update { it.copy(matchHistory = emptyList()) }
        persistHistory(emptyList())
    }

    private fun recordCompletedMatch(
        gameMode: GameMode,
        winner: Team,
        teams: List<Team>,
        totalRounds: Int,
        selectedCategories: Set<String>,
        nominations: MatchNominations
    ) {
        val now = timeProvider()
        val entry = MatchHistoryEntry(
            id = "${now}_${gameMode.name}",
            playedAtMillis = now,
            gameMode = gameMode.name,
            winnerName = winner.name,
            winnerScore = winner.score,
            totalRounds = totalRounds,
            teams = teams.sortedByDescending { it.score }.map {
                MatchHistoryTeam(name = it.name, score = it.score, colorIndex = it.colorIndex)
            },
            selectedCategories = selectedCategories.toList().sorted(),
            nominations = MatchHistoryNominations(
                killerWord = nominations.killerWord?.word,
                killerWordDurationMillis = nominations.killerWord?.durationMillis,
                machineGunTeam = nominations.machineGun?.teamName,
                machineGunStreak = nominations.machineGun?.streakCount,
                machineGunAvgSeconds = nominations.machineGun?.avgSecondsPerWord,
                skipMasterTeam = nominations.skipMaster?.teamName,
                skipMasterCount = nominations.skipMaster?.skipCount
            )
        )
        val updated = (listOf(entry) + _uiState.value.matchHistory)
            .take(MatchHistoryRepository.MAX_HISTORY_ENTRIES)
        _uiState.update { it.copy(matchHistory = updated) }
        persistHistory(updated)
    }

    private fun persistHistory(entries: List<MatchHistoryEntry>) {
        val dispatcher = ioDispatcher
        if (dispatcher != null) {
            viewModelScope.launch(dispatcher) {
                historyRepository.saveHistory(entries)
            }
        } else {
            historyRepository.saveHistory(entries)
        }
    }

    private fun ensureDatabaseLoaded() {
        if (database == null) {
            applyLoadedDatabase(runCatching { repository.loadGameDatabase() })
        }
    }

    private fun applyLoadedDatabase(result: Result<GameDatabase>) {
        result
            .onSuccess { db ->
                database = db
                nextTeamId = (_uiState.value.settings.teams.maxOfOrNull { it.id } ?: 0) + 1
                val counts = db.words.groupingBy { it.category }.eachCount()
                _uiState.update {
                    it.copy(
                        isDataLoaded = true,
                        dataError = null,
                        totalWordsCount = db.words.size,
                        totalModifiersCount = db.modifiers.size,
                        categoryWordCounts = counts
                    )
                }
            }
            .onFailure { error ->
                _uiState.update {
                    it.copy(
                        isDataLoaded = false,
                        dataError = error.message ?: "Не удалось загрузить базу слов"
                    )
                }
            }
    }

    fun addTeam() {
        _uiState.update { state ->
            val currentTeams = state.settings.teams
            if (currentTeams.size >= MatchSettings.MAX_TEAMS) return@update state
            val newId = nextTeamId++
            val existingNames = currentTeams.map { it.name.trim() }.toSet()
            val nextNumber = (1..MatchSettings.MAX_TEAMS)
                .firstOrNull { "Игрок $it" !in existingNames }
                ?: (currentTeams.size + 1)
            val usedColors = currentTeams.map { it.colorIndex }.toSet()
            val colorIndex = (0 until MatchSettings.MAX_TEAMS)
                .firstOrNull { it !in usedColors }
                ?: (currentTeams.size % MatchSettings.MAX_TEAMS)
            val newTeam = Team(
                id = newId,
                name = "Игрок $nextNumber",
                score = 0,
                colorIndex = colorIndex
            )
            state.copy(settings = state.settings.copy(teams = currentTeams + newTeam))
        }
    }

    fun updateTeamName(teamId: Int, newName: String) {
        val limitedName = newName.take(24)
        _uiState.update { state ->
            val updated = state.settings.teams.map { team ->
                if (team.id == teamId) team.copy(name = limitedName) else team
            }
            state.copy(settings = state.settings.copy(teams = updated))
        }
    }

    fun removeTeam(teamId: Int) {
        _uiState.update { state ->
            val currentTeams = state.settings.teams
            if (currentTeams.size <= MatchSettings.MIN_TEAMS) return@update state
            state.copy(
                settings = state.settings.copy(
                    teams = currentTeams.filterNot { it.id == teamId }
                )
            )
        }
    }

    fun toggleCategory(category: String) {
        _uiState.update { state ->
            val current = state.settings.selectedCategories
            val updated = if (category in current) current - category else current + category
            state.copy(settings = state.settings.copy(selectedCategories = updated))
        }
    }

    fun selectAllCategories() {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(selectedCategories = GameCategories.ALL.toSet()))
        }
    }

    fun clearSelectedCategories() {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(selectedCategories = emptySet()))
        }
    }

    fun setRoundDuration(seconds: Int) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(roundDurationSeconds = seconds))
        }
    }

    fun setTargetScore(score: Int) {
        val clamped = score.coerceIn(MatchSettings.MIN_TARGET_SCORE, MatchSettings.MAX_TARGET_SCORE)
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(targetScore = clamped))
        }
    }

    fun setSkipPenalty(penalty: Int) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(skipPenalty = penalty))
        }
    }

    fun setModifiersEnabled(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(modifiersEnabled = enabled))
        }
    }

    fun setTabooEnabled(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(tabooEnabled = enabled))
        }
    }

    fun setVariablePointsEnabled(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(variablePointsEnabled = enabled))
        }
    }

    fun setHotPotatoRounds(rounds: Int) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(hotPotatoRounds = rounds))
        }
    }

    fun setHotPotatoPenalty(penalty: HotPotatoPenalty) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(hotPotatoPenalty = penalty))
        }
    }

    fun setHotPotatoTabooEnabled(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(hotPotatoTabooEnabled = enabled))
        }
    }

    fun setSoundPack(pack: SoundPack) {
        soundEngine.setSoundPack(pack)
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(soundPack = pack))
        }
        if (pack != SoundPack.MUTE) {
            soundEngine.play(SoundEvent.CORRECT)
        }
    }

    fun setGoldenMomentsEnabled(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(goldenMomentsEnabled = enabled))
        }
    }

    fun updateMomentTrimRange(momentId: String, startMillis: Long, endMillis: Long) {
        val minClipMillis = 1_000L
        fun updateList(list: List<com.aliasparty.game.data.model.GoldenMoment>) = list.map { moment ->
            if (moment.id == momentId) {
                val maxDur = moment.recordingDurationMillis.coerceAtLeast(minClipMillis)
                val safeStart = startMillis.coerceIn(0L, (maxDur - minClipMillis).coerceAtLeast(0L))
                val safeEnd = endMillis.coerceIn(safeStart + minClipMillis, maxDur)
                moment.copy(trimStartMillis = safeStart, trimEndMillis = safeEnd)
            } else {
                moment
            }
        }
        _uiState.update { state ->
            state.copy(
                lastRoundMoments = updateList(state.lastRoundMoments),
                allMatchMoments = updateList(state.allMatchMoments)
            )
        }
    }

    fun startNewMatch() {
        ensureDatabaseLoaded()
        val state = _uiState.value
        if (state.settings.selectedCategories.isEmpty()) return
        cancelTimer()
        stopAndCancelRecording()
        roundRecorder.clearAllCache()
        val normalizedTeams = normalizeTeams(state.settings.teams)

        wordDeckEngine.configure(
            allWords = database?.words.orEmpty(),
            selectedCategories = state.settings.selectedCategories,
            random = random
        )
        modifierDeck.clear()
        statsCollector.reset()
        classicRoundStuckWord = null
        hotPotatoStuckWord = null
        refillModifierDeck()

        val firstModifier = if (state.settings.modifiersEnabled) drawNextModifier() else null

        _uiState.update {
            it.copy(
                gameMode = GameMode.CLASSIC,
                settings = it.settings.copy(teams = normalizedTeams),
                teams = normalizedTeams,
                currentTeamIndex = 0,
                roundNumber = 1,
                currentModifier = firstModifier,
                currentWord = null,
                nextWord = null,
                remainingSeconds = it.settings.roundDurationSeconds,
                isRoundActive = false,
                isRoundFinished = false,
                roundPlayedWords = emptyList(),
                winnerTeam = null,
                matchNominations = MatchNominations(),
                lastRoundMoments = emptyList(),
                allMatchMoments = emptyList(),
                isRecordingAudio = false
            )
        }
    }

    fun startRound() {
        cancelTimer()
        val state = _uiState.value
        val firstWord = drawNextWord(state.settings.selectedCategories)
        val secondWord = drawNextWord(state.settings.selectedCategories)
        wordShownAtMillis = timeProvider()
        classicRoundStuckWord = null

        _uiState.update {
            it.copy(
                currentWord = firstWord,
                nextWord = secondWord,
                remainingSeconds = it.settings.roundDurationSeconds,
                isRoundActive = true,
                isRoundFinished = false,
                roundPlayedWords = emptyList(),
                lastRoundMoments = emptyList()
            )
        }
        beginRoundRecordingIfEnabled(state.roundNumber)

        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingSeconds > 0 && _uiState.value.isRoundActive) {
                delay(tickMillis)
                if (!_uiState.value.isRoundActive) break
                val nextSeconds = (_uiState.value.remainingSeconds - 1).coerceAtLeast(0)
                if (nextSeconds == 0) {
                    recordClassicStuckWord()
                    finalizeRoundRecording(
                        teamName = _uiState.value.currentTeam?.name ?: "Команда",
                        gameMode = GameMode.CLASSIC,
                        stuckWord = _uiState.value.currentWord
                    )
                    soundEngine.play(SoundEvent.ROUND_END)
                    _uiState.update {
                        it.copy(
                            remainingSeconds = 0,
                            isRoundActive = false,
                            isRoundFinished = true,
                            roundPlayedWords = appendLastClassicWordIfPresent(it)
                        )
                    }
                    break
                } else {
                    when (nextSeconds) {
                        3 -> soundEngine.play(SoundEvent.COUNTDOWN_3S)
                        5, 4, 2, 1 -> {
                            val tickRate = 1.0f + (5 - nextSeconds) * 0.08f
                            soundEngine.play(SoundEvent.TICK, rate = tickRate)
                        }
                    }
                    _uiState.update { it.copy(remainingSeconds = nextSeconds) }
                }
            }
        }
    }

    fun markCurrentWord(outcome: WordOutcome) {
        val state = _uiState.value
        if (!state.isRoundActive || state.isRoundFinished) return
        val word = state.currentWord ?: return

        val now = timeProvider()
        val elapsed = (now - wordShownAtMillis).coerceAtLeast(0L)
        recordWordSpanIfRecording(word.word, wordShownAtMillis, now)
        wordShownAtMillis = now

        soundEngine.play(
            if (outcome == WordOutcome.GUESSED) SoundEvent.CORRECT else SoundEvent.SKIP
        )

        val updatedPlayed = state.roundPlayedWords + PlayedWord(
            word = word,
            outcome = outcome,
            durationMillis = elapsed,
            teamId = state.currentTeam?.id,
            teamName = state.currentTeam?.name,
            isLastOnTimer = false
        )
        val newCurrent = state.nextWord ?: drawNextWord(state.settings.selectedCategories)
        val newNext = drawNextWord(state.settings.selectedCategories)

        _uiState.update {
            it.copy(
                roundPlayedWords = updatedPlayed,
                currentWord = newCurrent,
                nextWord = newNext
            )
        }
    }

    fun finishRoundEarly() {
        cancelTimer()
        val state = _uiState.value
        val updatedPlayed = if (state.isRoundActive) {
            recordClassicStuckWord()
            finalizeRoundRecording(
                teamName = state.currentTeam?.name ?: "Команда",
                gameMode = GameMode.CLASSIC,
                stuckWord = state.currentWord
            )
            appendLastClassicWordIfPresent(state)
        } else {
            state.roundPlayedWords
        }
        _uiState.update {
            it.copy(
                isRoundActive = false,
                isRoundFinished = true,
                roundPlayedWords = updatedPlayed
            )
        }
    }

    private fun appendLastClassicWordIfPresent(state: GameUiState): List<PlayedWord> {
        val current = state.currentWord ?: return state.roundPlayedWords
        val elapsed = (timeProvider() - wordShownAtMillis).coerceAtLeast(0L)
        return state.roundPlayedWords + PlayedWord(
            word = current,
            outcome = WordOutcome.IGNORED,
            durationMillis = elapsed,
            teamId = state.currentTeam?.id,
            teamName = state.currentTeam?.name,
            isLastOnTimer = true
        )
    }

    fun togglePlayedWord(index: Int) {
        _uiState.update { state ->
            val list = state.roundPlayedWords
            if (index !in list.indices) return@update state
            val oldItem = list[index]
            val toggled = when (oldItem.outcome) {
                WordOutcome.GUESSED -> WordOutcome.SKIPPED
                WordOutcome.SKIPPED -> WordOutcome.IGNORED
                WordOutcome.IGNORED -> WordOutcome.GUESSED
            }
            val updated = list.mapIndexed { i, item ->
                if (i == index) item.copy(outcome = toggled) else item
            }

            if (state.gameMode == GameMode.HOT_POTATO) {
                val oldPoints = if (oldItem.outcome == WordOutcome.GUESSED) 1 else 0
                val newPoints = if (toggled == WordOutcome.GUESSED) 1 else 0
                val delta = newPoints - oldPoints
                val targetTeamId = oldItem.teamId
                val updatedTeams = if (delta != 0 && targetTeamId != null) {
                    state.teams.map { team ->
                        if (team.id == targetTeamId) team.copy(score = team.score + delta) else team
                    }
                } else {
                    state.teams
                }
                val updatedExploded = state.hotPotatoExplodedTeam?.let { exploded ->
                    if (delta != 0 && exploded.id == targetTeamId) {
                        exploded.copy(score = exploded.score + delta)
                    } else {
                        exploded
                    }
                }
                val updatedSurvivor = state.hotPotatoRoundSurvivor?.let { survivor ->
                    if (delta != 0 && survivor.id == targetTeamId) {
                        survivor.copy(score = survivor.score + delta)
                    } else {
                        survivor
                    }
                }
                state.copy(
                    roundPlayedWords = updated,
                    teams = updatedTeams,
                    hotPotatoExplodedTeam = updatedExploded,
                    hotPotatoRoundSurvivor = updatedSurvivor,
                    hotPotatoRoundWordsGuessed = (state.hotPotatoRoundWordsGuessed + delta).coerceAtLeast(0)
                )
            } else {
                state.copy(roundPlayedWords = updated)
            }
        }
    }

    fun confirmRoundResults() {
        cancelTimer()
        val state = _uiState.value
        val activeIndex = state.currentTeamIndex
        val activeTeam = state.teams.getOrNull(activeIndex) ?: return

        // Commit final reviewed word outcomes into match statistics
        state.roundPlayedWords.forEach { played ->
            statsCollector.recordWordAttempt(
                teamId = activeTeam.id,
                word = played.word.word,
                outcome = played.outcome,
                durationMillis = played.durationMillis
            )
        }
        classicRoundStuckWord?.let { (stuckWord, stuckDuration) ->
            statsCollector.recordStuckWord(
                word = stuckWord,
                durationMillis = stuckDuration,
                teamId = activeTeam.id
            )
        }
        classicRoundStuckWord = null
        statsCollector.breakTeamStreak(activeTeam.id)

        val updatedScore = (activeTeam.score + state.roundDelta).coerceAtLeast(0)
        val updatedActiveTeam = activeTeam.copy(score = updatedScore)
        val updatedTeams = state.teams.mapIndexed { i, team ->
            if (i == activeIndex) updatedActiveTeam else team
        }

        if (updatedScore >= state.settings.targetScore) {
            val nominations = statsCollector.buildNominations(updatedTeams)
            _uiState.update {
                it.copy(
                    teams = updatedTeams,
                    winnerTeam = updatedActiveTeam,
                    matchNominations = nominations,
                    isRoundActive = false,
                    isRoundFinished = false,
                    roundPlayedWords = emptyList(),
                    currentWord = null,
                    nextWord = null
                )
            }
            recordCompletedMatch(
                gameMode = GameMode.CLASSIC,
                winner = updatedActiveTeam,
                teams = updatedTeams,
                totalRounds = state.roundNumber,
                selectedCategories = state.settings.selectedCategories,
                nominations = nominations
            )
        } else {
            val nextIndex = (activeIndex + 1) % updatedTeams.size
            val nextModifier = if (state.settings.modifiersEnabled) drawNextModifier() else null
            _uiState.update {
                it.copy(
                    teams = updatedTeams,
                    currentTeamIndex = nextIndex,
                    roundNumber = it.roundNumber + 1,
                    currentModifier = nextModifier,
                    currentWord = null,
                    nextWord = null,
                    remainingSeconds = it.settings.roundDurationSeconds,
                    isRoundActive = false,
                    isRoundFinished = false,
                    roundPlayedWords = emptyList()
                )
            }
        }
    }

    // region Hot Potato mode

    fun startHotPotatoMatch() {
        ensureDatabaseLoaded()
        val state = _uiState.value
        if (state.settings.selectedCategories.isEmpty()) return
        cancelTimer()
        stopAndCancelRecording()
        roundRecorder.clearAllCache()
        val normalizedTeams = normalizeTeams(state.settings.teams)

        wordDeckEngine.configure(
            allWords = database?.words.orEmpty(),
            selectedCategories = state.settings.selectedCategories,
            random = random
        )
        statsCollector.reset()
        classicRoundStuckWord = null
        hotPotatoStuckWord = null

        _uiState.update {
            it.copy(
                gameMode = GameMode.HOT_POTATO,
                settings = it.settings.copy(teams = normalizedTeams),
                teams = normalizedTeams,
                currentTeamIndex = 0,
                roundNumber = 1,
                currentModifier = null,
                currentWord = null,
                nextWord = null,
                isRoundActive = false,
                isRoundFinished = false,
                roundPlayedWords = emptyList(),
                winnerTeam = null,
                hotPotatoPhase = HotPotatoPhase.READY,
                hotPotatoTotalRounds = it.settings.hotPotatoRounds,
                hotPotatoExplodedTeam = null,
                hotPotatoRoundSurvivor = null,
                hotPotatoEliminatedTeamIds = emptySet(),
                hotPotatoRoundWordsGuessed = 0,
                hotPotatoLastPassedFrom = null,
                matchNominations = MatchNominations(),
                lastRoundMoments = emptyList(),
                allMatchMoments = emptyList(),
                isRecordingAudio = false
            )
        }
    }

    fun startHotPotatoRound() {
        cancelTimer()
        val state = _uiState.value
        val firstWord = drawNextWord(state.settings.selectedCategories)
        val secondWord = drawNextWord(state.settings.selectedCategories)
        wordShownAtMillis = timeProvider()
        hotPotatoStuckWord = null

        // Hidden random timer between 30 and 90 seconds inclusive
        val hiddenSeconds = random.nextInt(30, 91)

        _uiState.update {
            it.copy(
                currentWord = firstWord,
                nextWord = secondWord,
                hotPotatoPhase = HotPotatoPhase.PLAYING,
                hotPotatoExplodedTeam = null,
                hotPotatoRoundSurvivor = null,
                hotPotatoLastPassedFrom = null,
                isRoundActive = true,
                isRoundFinished = false,
                roundPlayedWords = emptyList(),
                lastRoundMoments = emptyList()
            )
        }
        beginRoundRecordingIfEnabled(state.roundNumber)

        timerJob = viewModelScope.launch {
            val totalMillis = hiddenSeconds * tickMillis
            var elapsedMillis = 0L
            var countdown3sPlayed = false
            while (elapsedMillis < totalMillis && _uiState.value.isRoundActive) {
                val progress = elapsedMillis.toFloat() / totalMillis.coerceAtLeast(1L).toFloat()
                val (intervalFactor, rate, volume) = when {
                    progress < 0.50f -> Triple(1.00f, 0.95f, 0.55f)
                    progress < 0.75f -> Triple(0.65f, 1.12f, 0.72f)
                    progress < 0.90f -> Triple(0.40f, 1.32f, 0.88f)
                    else -> Triple(0.22f, 1.52f, 1.00f)
                }
                val intervalMillis = (tickMillis * intervalFactor).toLong().coerceAtLeast(1L)
                val stepMillis = minOf(intervalMillis, totalMillis - elapsedMillis)
                delay(stepMillis)
                elapsedMillis += stepMillis
                if (!_uiState.value.isRoundActive) return@launch
                if (elapsedMillis < totalMillis) {
                    val remainingMillis = totalMillis - elapsedMillis
                    if (!countdown3sPlayed && remainingMillis <= 3L * tickMillis) {
                        countdown3sPlayed = true
                        soundEngine.play(SoundEvent.COUNTDOWN_3S)
                    } else {
                        soundEngine.play(SoundEvent.TENSION_PULSE, rate = rate, volume = volume)
                    }
                }
            }
            if (_uiState.value.isRoundActive && _uiState.value.hotPotatoPhase == HotPotatoPhase.PLAYING) {
                handleHotPotatoExplosion()
            }
        }
    }

    fun markHotPotatoWord(outcome: WordOutcome) {
        val state = _uiState.value
        if (state.gameMode != GameMode.HOT_POTATO ||
            state.hotPotatoPhase != HotPotatoPhase.PLAYING ||
            !state.isRoundActive
        ) return

        val word = state.currentWord ?: return
        val activeIndex = state.currentTeamIndex
        val activeTeam = state.teams.getOrNull(activeIndex) ?: return

        val now = timeProvider()
        val elapsed = (now - wordShownAtMillis).coerceAtLeast(0L)
        recordWordSpanIfRecording(word.word, wordShownAtMillis, now)
        wordShownAtMillis = now

        val playedWord = PlayedWord(
            word = word,
            outcome = outcome,
            durationMillis = elapsed,
            teamId = activeTeam.id,
            teamName = activeTeam.name,
            isLastOnTimer = false
        )

        soundEngine.play(
            if (outcome == WordOutcome.GUESSED) SoundEvent.CORRECT else SoundEvent.SKIP
        )

        val newCurrent = state.nextWord ?: drawNextWord(state.settings.selectedCategories)
        val newNext = drawNextWord(state.settings.selectedCategories)

        if (outcome == WordOutcome.GUESSED) {
            val updatedTeams = state.teams.mapIndexed { i, team ->
                if (i == activeIndex) team.copy(score = team.score + 1) else team
            }
            val nextIndex = findNextActiveTeamIndex(
                teams = updatedTeams,
                startIndex = activeIndex,
                eliminatedIds = state.hotPotatoEliminatedTeamIds
            )
            _uiState.update {
                it.copy(
                    teams = updatedTeams,
                    currentTeamIndex = nextIndex,
                    currentWord = newCurrent,
                    nextWord = newNext,
                    roundPlayedWords = it.roundPlayedWords + playedWord,
                    hotPotatoRoundWordsGuessed = it.hotPotatoRoundWordsGuessed + 1,
                    hotPotatoLastPassedFrom = activeTeam.name
                )
            }
        } else {
            // Skipping keeps the phone with the current team
            _uiState.update {
                it.copy(
                    currentWord = newCurrent,
                    nextWord = newNext,
                    roundPlayedWords = it.roundPlayedWords + playedWord
                )
            }
        }
    }

    private fun handleHotPotatoExplosion() {
        cancelTimer()
        soundEngine.play(SoundEvent.EXPLOSION)
        val state = _uiState.value
        val activeIndex = state.currentTeamIndex
        val activeTeam = state.teams.getOrNull(activeIndex) ?: return

        finalizeRoundRecording(
            teamName = activeTeam.name,
            gameMode = GameMode.HOT_POTATO,
            stuckWord = state.currentWord
        )

        val stuckDuration = (timeProvider() - wordShownAtMillis).coerceAtLeast(0L)
        hotPotatoStuckWord = state.currentWord?.let { word ->
            Triple(word.word, stuckDuration, activeTeam.id)
        }
        val updatedPlayedWords = state.currentWord?.let { word ->
            state.roundPlayedWords + PlayedWord(
                word = word,
                outcome = WordOutcome.IGNORED,
                durationMillis = stuckDuration,
                teamId = activeTeam.id,
                teamName = activeTeam.name,
                isLastOnTimer = true
            )
        } ?: state.roundPlayedWords

        val penalty = state.settings.hotPotatoPenalty
        if (penalty == HotPotatoPenalty.ELIMINATION) {
            val updatedEliminated = state.hotPotatoEliminatedTeamIds + activeTeam.id
            val survivors = state.teams.filter { it.id !in updatedEliminated }
            var updatedTeams = state.teams
            var roundSurvivor: Team? = null

            if (survivors.size == 1) {
                val survivor = survivors.first()
                val boosted = survivor.copy(score = survivor.score + 3)
                updatedTeams = state.teams.map { if (it.id == survivor.id) boosted else it }
                roundSurvivor = boosted
            }

            _uiState.update {
                it.copy(
                    teams = updatedTeams,
                    roundPlayedWords = updatedPlayedWords,
                    hotPotatoEliminatedTeamIds = updatedEliminated,
                    hotPotatoExplodedTeam = activeTeam,
                    hotPotatoRoundSurvivor = roundSurvivor,
                    hotPotatoPhase = HotPotatoPhase.EXPLODED,
                    isRoundActive = false
                )
            }
        } else {
            val updatedTeam = activeTeam.copy(score = activeTeam.score - penalty.pointsPenalty)
            val updatedTeams = state.teams.mapIndexed { i, team ->
                if (i == activeIndex) updatedTeam else team
            }
            _uiState.update {
                it.copy(
                    teams = updatedTeams,
                    roundPlayedWords = updatedPlayedWords,
                    hotPotatoExplodedTeam = updatedTeam,
                    hotPotatoRoundSurvivor = null,
                    hotPotatoPhase = HotPotatoPhase.EXPLODED,
                    isRoundActive = false
                )
            }
        }
    }

    fun advanceAfterHotPotatoExplosion() {
        val state = _uiState.value
        if (state.hotPotatoPhase != HotPotatoPhase.EXPLODED) return

        // Commit final reviewed word outcomes into match statistics
        state.roundPlayedWords.forEach { played ->
            val teamId = played.teamId ?: return@forEach
            statsCollector.recordWordAttempt(
                teamId = teamId,
                word = played.word.word,
                outcome = played.outcome,
                durationMillis = played.durationMillis
            )
        }
        hotPotatoStuckWord?.let { (word, duration, teamId) ->
            statsCollector.recordStuckWord(
                word = word,
                durationMillis = duration,
                teamId = teamId
            )
        }
        hotPotatoStuckWord = null

        val aliveCount = state.teams.count { it.id !in state.hotPotatoEliminatedTeamIds }
        if (state.settings.hotPotatoPenalty == HotPotatoPenalty.ELIMINATION && aliveCount > 1) {
            val nextIndex = findNextActiveTeamIndex(
                teams = state.teams,
                startIndex = state.currentTeamIndex,
                eliminatedIds = state.hotPotatoEliminatedTeamIds
            )
            _uiState.update { it.copy(currentTeamIndex = nextIndex) }
            startHotPotatoRound()
        } else if (state.roundNumber < state.hotPotatoTotalRounds) {
            val nextRound = state.roundNumber + 1
            val nextStarter = (nextRound - 1) % state.teams.size
            _uiState.update {
                it.copy(
                    roundNumber = nextRound,
                    currentTeamIndex = nextStarter,
                    hotPotatoEliminatedTeamIds = emptySet(),
                    hotPotatoExplodedTeam = null,
                    hotPotatoRoundSurvivor = null,
                    hotPotatoRoundWordsGuessed = 0,
                    hotPotatoLastPassedFrom = null,
                    hotPotatoPhase = HotPotatoPhase.READY,
                    roundPlayedWords = emptyList(),
                    currentWord = null,
                    nextWord = null,
                    isRoundActive = false
                )
            }
        } else {
            val winner = state.teams.maxByOrNull { it.score }
            val nominations = statsCollector.buildNominations(state.teams)
            _uiState.update {
                it.copy(
                    winnerTeam = winner,
                    matchNominations = nominations,
                    isRoundActive = false,
                    roundPlayedWords = emptyList(),
                    currentWord = null,
                    nextWord = null
                )
            }
            if (winner != null) {
                recordCompletedMatch(
                    gameMode = GameMode.HOT_POTATO,
                    winner = winner,
                    teams = state.teams,
                    totalRounds = state.hotPotatoTotalRounds,
                    selectedCategories = state.settings.selectedCategories,
                    nominations = nominations
                )
            }
        }
    }

    // endregion

    fun stopTimerAndReset() {
        cancelTimer()
        stopAndCancelRecording()
        classicRoundStuckWord = null
        hotPotatoStuckWord = null
        _uiState.update {
            it.copy(
                isRoundActive = false,
                isRoundFinished = false,
                currentWord = null,
                nextWord = null,
                roundPlayedWords = emptyList(),
                hotPotatoPhase = HotPotatoPhase.READY,
                hotPotatoExplodedTeam = null,
                hotPotatoRoundSurvivor = null,
                hotPotatoEliminatedTeamIds = emptySet(),
                hotPotatoRoundWordsGuessed = 0,
                hotPotatoLastPassedFrom = null,
                remainingSeconds = it.settings.roundDurationSeconds,
                isRecordingAudio = false
            )
        }
    }

    private fun beginRoundRecordingIfEnabled(roundNumber: Int) {
        stopAndCancelRecording()
        roundAmplitudeSamples.clear()
        roundWordSpans.clear()

        if (!_uiState.value.settings.goldenMomentsEnabled) {
            _uiState.update { it.copy(isRecordingAudio = false) }
            return
        }

        val started = roundRecorder.startRecording("round_${timeProvider()}_r$roundNumber.m4a")
        if (!started) {
            _uiState.update { it.copy(isRecordingAudio = false) }
            return
        }

        recordingStartedAtMillis = timeProvider()
        _uiState.update { it.copy(isRecordingAudio = true) }

        amplitudeJob = viewModelScope.launch {
            while (_uiState.value.isRecordingAudio) {
                delay(250L)
                if (!_uiState.value.isRecordingAudio) break
                val amplitude = roundRecorder.pollMaxAmplitude()
                val offset = (timeProvider() - recordingStartedAtMillis).coerceAtLeast(0L)
                roundAmplitudeSamples += AmplitudeSample(offsetMillis = offset, amplitude = amplitude)
            }
        }
    }

    private fun recordWordSpanIfRecording(word: String, startMillis: Long, endMillis: Long) {
        if (!_uiState.value.isRecordingAudio) return
        val startOffset = (startMillis - recordingStartedAtMillis).coerceAtLeast(0L)
        val endOffset = (endMillis - recordingStartedAtMillis).coerceAtLeast(startOffset)
        roundWordSpans += WordTimeSpan(
            word = word,
            startOffsetMillis = startOffset,
            endOffsetMillis = endOffset
        )
    }

    private fun finalizeRoundRecording(
        teamName: String,
        gameMode: GameMode,
        stuckWord: WordItem?
    ) {
        amplitudeJob?.cancel()
        amplitudeJob = null

        val wasRecording = _uiState.value.isRecordingAudio
        if (!wasRecording) return

        val now = timeProvider()
        if (stuckWord != null) {
            recordWordSpanIfRecording(stuckWord.word, wordShownAtMillis, now)
        }

        val result = roundRecorder.stopRecording()
        _uiState.update { it.copy(isRecordingAudio = false) }

        if (result == null) return
        val duration = result.durationMillis.coerceAtLeast(
            (now - recordingStartedAtMillis).coerceAtLeast(0L)
        )
        val moments = GoldenMomentsBuilder.buildMoments(
            roundNumber = _uiState.value.roundNumber,
            teamName = teamName,
            gameMode = gameMode,
            audioFilePath = result.filePath,
            recordingDurationMillis = duration,
            amplitudeSamples = roundAmplitudeSamples.toList(),
            wordSpans = roundWordSpans.toList()
        )
        roundAmplitudeSamples.clear()
        roundWordSpans.clear()

        if (moments.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    lastRoundMoments = moments,
                    allMatchMoments = it.allMatchMoments + moments
                )
            }
        }
    }

    private fun stopAndCancelRecording() {
        amplitudeJob?.cancel()
        amplitudeJob = null
        roundRecorder.cancelAndDeleteCurrent()
        roundAmplitudeSamples.clear()
        roundWordSpans.clear()
    }

    fun categoryWordCount(category: String): Int =
        database?.words?.count { it.category == category } ?: 0

    private fun recordClassicStuckWord() {
        val current = _uiState.value.currentWord ?: return
        val elapsed = (timeProvider() - wordShownAtMillis).coerceAtLeast(0L)
        classicRoundStuckWord = current.word to elapsed
    }

    private fun normalizeTeams(teams: List<Team>): List<Team> =
        teams.mapIndexed { index, team ->
            val cleanName = team.name.trim().ifEmpty { "Игрок ${index + 1}" }
            team.copy(name = cleanName, score = 0)
        }

    private fun findNextActiveTeamIndex(
        teams: List<Team>,
        startIndex: Int,
        eliminatedIds: Set<Int>
    ): Int {
        if (teams.isEmpty()) return 0
        for (offset in 1..teams.size) {
            val candidateIndex = (startIndex + offset) % teams.size
            if (teams[candidateIndex].id !in eliminatedIds) {
                return candidateIndex
            }
        }
        return startIndex
    }

    private fun drawNextWord(selectedCategories: Set<String>): WordItem? {
        if (wordDeckEngine.poolSize() == 0) {
            wordDeckEngine.configure(
                allWords = database?.words.orEmpty(),
                selectedCategories = selectedCategories,
                random = random
            )
        }
        return wordDeckEngine.drawNext(random)
    }

    private fun drawNextModifier(): RoundModifier? {
        if (modifierDeck.isEmpty()) {
            refillModifierDeck()
        }
        return modifierDeck.removeFirstOrNull()
    }

    private fun refillModifierDeck() {
        val allModifiers = database?.modifiers.orEmpty()
        if (allModifiers.isNotEmpty()) {
            modifierDeck.addAll(allModifiers.shuffled(random))
        }
    }

    private fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        cancelTimer()
        amplitudeJob?.cancel()
        amplitudeJob = null
        soundEngine.release()
        roundRecorder.release()
        super.onCleared()
    }
}

class GameViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            val appContext = context.applicationContext
            return GameViewModel(
                repository = AssetGameDataRepository(appContext),
                soundEngine = SoundPoolManager(appContext),
                roundRecorder = MediaRoundRecorder(appContext),
                ioDispatcher = Dispatchers.IO,
                historyRepository = FileMatchHistoryRepository(appContext)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
