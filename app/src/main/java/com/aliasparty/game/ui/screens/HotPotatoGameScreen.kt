package com.aliasparty.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.HotPotatoPenalty
import com.aliasparty.game.data.model.HotPotatoPhase
import com.aliasparty.game.data.model.PlayedWord
import com.aliasparty.game.data.model.Team
import com.aliasparty.game.data.model.WordOutcome
import com.aliasparty.game.ui.components.SwipeableWordDeck
import com.aliasparty.game.ui.components.rememberSwipeCardTrigger
import com.aliasparty.game.ui.theme.AccentOnPrimary
import com.aliasparty.game.ui.theme.AccentPrimary
import com.aliasparty.game.ui.theme.AccentPrimaryLight
import com.aliasparty.game.ui.theme.AdaptiveScreenContent
import com.aliasparty.game.ui.theme.GuessedGreen
import com.aliasparty.game.ui.theme.OnGuessedGreen
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.SkipRed
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.bottomBarSafePadding
import com.aliasparty.game.ui.theme.rememberAdaptiveMetrics
import com.aliasparty.game.ui.theme.teamColor
import com.aliasparty.game.ui.theme.topBarSafePadding
import com.aliasparty.game.ui.util.triggerBombVibration

@Composable
fun HotPotatoGameScreen(
    uiState: GameUiState,
    onStartRound: () -> Unit,
    onWordOutcome: (WordOutcome) -> Unit,
    onToggleWord: (Int) -> Unit,
    onAdvanceAfterExplosion: () -> Unit,
    onOpenGoldenMoments: () -> Unit,
    onMatchComplete: () -> Unit,
    onExitMatch: () -> Unit
) {
    var showExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.winnerTeam) {
        if (uiState.winnerTeam != null) {
            onMatchComplete()
        }
    }

    BackHandler { showExitDialog = true }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = PartySurface,
            title = { Text("Выйти из игры?", color = TextPrimary) },
            text = {
                Text(
                    "Скрытый таймер остановится, а текущий матч будет сброшен.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        onExitMatch()
                    }
                ) {
                    Text("Выйти", color = SkipRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Остаться", color = AccentPrimaryLight)
                }
            }
        )
    }

    when (uiState.hotPotatoPhase) {
        HotPotatoPhase.READY -> HotPotatoReadyContent(
            uiState = uiState,
            onStartRound = onStartRound,
            onRequestExit = { showExitDialog = true }
        )

        HotPotatoPhase.PLAYING -> HotPotatoPlayingContent(
            uiState = uiState,
            onWordOutcome = onWordOutcome,
            onRequestExit = { showExitDialog = true }
        )

        HotPotatoPhase.EXPLODED -> HotPotatoExplodedContent(
            uiState = uiState,
            onToggleWord = onToggleWord,
            onOpenGoldenMoments = onOpenGoldenMoments,
            onAdvance = onAdvanceAfterExplosion
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HotPotatoReadyContent(
    uiState: GameUiState,
    onStartRound: () -> Unit,
    onRequestExit: () -> Unit
) {
    val metrics = rememberAdaptiveMetrics()
    val activeTeam = uiState.currentTeam
    val activeColor = teamColor(activeTeam?.colorIndex ?: 0)

    Scaffold(
        containerColor = PartyBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .topBarSafePadding()
                    .padding(horizontal = metrics.horizontalPadding, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PartySurface
                ) {
                    Text(
                        text = "Раунд ${uiState.roundNumber} из ${uiState.hotPotatoTotalRounds}",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                IconButton(
                    onClick = onRequestExit,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PartySurface)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Выйти из игры",
                        tint = TextSecondary
                    )
                }
            }
        },
        bottomBar = {
            Surface(color = PartyBackground) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bottomBarSafePadding()
                        .padding(horizontal = metrics.horizontalPadding, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = onStartRound,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentPrimary,
                            contentColor = AccentOnPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(metrics.buttonHeight)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Whatshot,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Запустить раунд",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AdaptiveScreenContent(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = metrics.horizontalPadding, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(metrics.sectionSpacing)
            ) {
            HotPotatoScoreboardPills(uiState = uiState)

            Spacer(modifier = Modifier.height(12.dp))

            // Flat bomb icon badge
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(PartyCoral.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Whatshot,
                    contentDescription = null,
                    tint = PartyCoral,
                    modifier = Modifier.size(48.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PartySurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(activeColor)
                        )
                        Text(
                            text = "ПЕРВЫЙ ХОД",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = activeColor
                        )
                    }

                    Text(
                        text = activeTeam?.name ?: "Команда",
                        style = MaterialTheme.typography.displayLarge,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Передайте телефон этому участнику. Таймер скрыт и сработает случайно от 30 до 90 секунд.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PartySurface,
                    modifier = Modifier.wrapContentHeight()
                ) {
                    Text(
                        text = "Штраф: ${uiState.settings.hotPotatoPenalty.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PartySurface,
                    modifier = Modifier.wrapContentHeight()
                ) {
                    Text(
                        text = "Угадано: +1 балл и пас дальше",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun SecretFusePill() {
    val pulseTransition = rememberInfiniteTransition(label = "potatoFuse")
    val fuseScale by pulseTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fuseScale"
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PartyCoral.copy(alpha = 0.2f),
        modifier = Modifier.graphicsLayer {
            scaleX = fuseScale
            scaleY = fuseScale
        }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Whatshot,
                contentDescription = null,
                tint = PartyCoral,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "ТИКАЕТ",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                ),
                color = PartyCoral
            )
        }
    }
}

@Composable
private fun HolderTeamBanner(
    activeTeam: Team?,
    nextTeam: Team?
) {
    val activeColor by animateColorAsState(
        targetValue = teamColor(activeTeam?.colorIndex ?: 0),
        animationSpec = tween(durationMillis = 250),
        label = "activePotatoColor"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PartySurface,
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(activeColor)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Телефон у",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
                Text(
                    text = activeTeam?.name ?: "Команда",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
            if (nextTeam != null && nextTeam.id != activeTeam?.id) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = nextTeam.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun HotPotatoPlayingContent(
    uiState: GameUiState,
    onWordOutcome: (WordOutcome) -> Unit,
    onRequestExit: () -> Unit
) {
    val metrics = rememberAdaptiveMetrics()
    val swipeTrigger = rememberSwipeCardTrigger()

    Scaffold(
        containerColor = PartyBackground,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        AdaptiveScreenContent(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = metrics.horizontalPadding, vertical = if (metrics.isCompactHeight) 10.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(if (metrics.isCompactHeight) 8.dp else 12.dp)
            ) {
            // Top HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Раунд ${uiState.roundNumber}/${uiState.hotPotatoTotalRounds}",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Угадано: ${uiState.hotPotatoRoundWordsGuessed}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                        if (uiState.isRecordingAudio) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(SkipRed)
                                )
                                Text(
                                    text = "REC",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = SkipRed
                                )
                            }
                        }
                    }
                }

                // Isolated pulsing secret fuse pill (flat)
                SecretFusePill()

                IconButton(
                    onClick = onRequestExit,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PartySurface)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Выйти",
                        tint = TextSecondary
                    )
                }
            }

            // Holder banner (isolated color animation)
            HolderTeamBanner(
                activeTeam = uiState.currentTeam,
                nextTeam = uiState.nextActiveTeam
            )

            val showSwipeHints = uiState.roundNumber == 1 &&
                uiState.hotPotatoRoundWordsGuessed == 0 &&
                uiState.hotPotatoLastPassedFrom == null

            // Swipe up hint (shown only on the very first card of the match)
            if (showSwipeHints) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = null,
                        tint = GuessedGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Свайп вверх — Угадано и пас",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                }
            }

            // Central swipeable card deck
            val word = uiState.currentWord
            if (word != null) {
                SwipeableWordDeck(
                    currentWord = word,
                    nextWord = uiState.nextWord,
                    showTaboo = uiState.settings.hotPotatoTabooEnabled,
                    showVariablePoints = false,
                    onCommit = onWordOutcome,
                    trigger = swipeTrigger,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Готовим карточку...",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextMuted
                    )
                }
            }

            // Swipe down hint (shown only on the very first card of the match)
            if (showSwipeHints) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = SkipRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Свайп вниз — Пропуск (телефон остаётся)",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                }
            }

            // Bottom duplicate buttons (56.dp height, 16.dp radius)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { swipeTrigger.trigger(WordOutcome.SKIPPED) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkipRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(0.44f)
                        .height(metrics.buttonHeight)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = "Пропуск",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Button(
                    onClick = { swipeTrigger.trigger(WordOutcome.GUESSED) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuessedGreen,
                        contentColor = OnGuessedGreen
                    ),
                    modifier = Modifier
                        .weight(0.56f)
                        .height(metrics.buttonHeight)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Угадано и пас",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun HotPotatoExplodedContent(
    uiState: GameUiState,
    onToggleWord: (Int) -> Unit,
    onOpenGoldenMoments: () -> Unit,
    onAdvance: () -> Unit
) {
    val metrics = rememberAdaptiveMetrics()
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        triggerBombVibration(context)
    }

    // Flat solid flashing background on explosion (no gradients)
    val flashTransition = rememberInfiniteTransition(label = "explosionFlash")
    val flashProgress by flashTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flashProgress"
    )
    val bgColor = androidx.compose.ui.graphics.lerp(
        Color(0xFFB71C1C),
        Color(0xFFE65100),
        flashProgress
    )

    val explodedTeam = uiState.hotPotatoExplodedTeam
    val survivor = uiState.hotPotatoRoundSurvivor
    val penalty = uiState.settings.hotPotatoPenalty
    val isMatchOver = uiState.isHotPotatoMatchOverOnExplosion
    val isRoundOver = uiState.isHotPotatoRoundComplete

    val buttonText = when {
        isMatchOver -> "Итоги и номинации"
        isRoundOver -> "Следующий раунд"
        else -> "Продолжить раунд"
    }

    Scaffold(
        containerColor = bgColor,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Surface(color = bgColor) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bottomBarSafePadding()
                        .padding(horizontal = metrics.horizontalPadding, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (uiState.lastRoundMoments.isNotEmpty()) {
                        Button(
                            onClick = onOpenGoldenMoments,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PartySurface,
                                contentColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(metrics.buttonHeight)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                tint = AccentPrimaryLight,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "Золотые моменты раунда (${uiState.lastRoundMoments.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Button(
                        onClick = onAdvance,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentPrimary,
                            contentColor = AccentOnPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(metrics.buttonHeight)
                    ) {
                        Text(
                            text = buttonText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Icon(
                            imageVector = if (isMatchOver) {
                                Icons.Rounded.EmojiEvents
                            } else {
                                Icons.AutoMirrored.Rounded.ArrowForward
                            },
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AdaptiveScreenContent(
            modifier = Modifier
                .background(bgColor)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = metrics.horizontalPadding, vertical = if (metrics.isCompactHeight) 14.dp else 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(PartySurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Whatshot,
                    contentDescription = "Взрыв",
                    tint = SkipRed,
                    modifier = Modifier.size(50.dp)
                )
            }

            Text(
                text = "БУМ",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 48.sp,
                    lineHeight = 52.sp,
                    letterSpacing = 2.sp
                ),
                color = Color.White
            )

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PartySurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "ТАЙМЕР СРАБОТАЛ У",
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextMuted
                    )
                    Text(
                        text = explodedTeam?.name ?: "Команда",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (penalty == HotPotatoPenalty.NONE) PartySurfaceElevated else SkipRed
                    ) {
                        Text(
                            text = when (penalty) {
                                HotPotatoPenalty.NONE -> "Без штрафа"
                                HotPotatoPenalty.POINTS_3 -> "Штраф: −3 балла"
                                HotPotatoPenalty.POINTS_5 -> "Штраф: −5 баллов"
                                HotPotatoPenalty.ELIMINATION -> "Выбывает из раунда"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (penalty == HotPotatoPenalty.NONE) TextSecondary else Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }

                    if (survivor != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PartySurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = PartyGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Выжил: ${survivor.name} (+3 балла)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            HotPotatoScoreboardPills(uiState = uiState)

            if (uiState.roundPlayedWords.isNotEmpty()) {
                HotPotatoRoundWordsCard(
                    playedWords = uiState.roundPlayedWords,
                    onToggleWord = onToggleWord
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
        }
    }
}

@Composable
private fun HotPotatoRoundWordsCard(
    playedWords: List<PlayedWord>,
    onToggleWord: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PartySurface,
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Слова раунда",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Нажмите на слово: Угадано → Пропуск → 0",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }

            playedWords.forEachIndexed { index, played ->
                val statusColor = when (played.outcome) {
                    WordOutcome.GUESSED -> GuessedGreen
                    WordOutcome.SKIPPED -> SkipRed
                    WordOutcome.IGNORED -> TextMuted
                }
                val statusIcon = when (played.outcome) {
                    WordOutcome.GUESSED -> Icons.Rounded.CheckCircle
                    WordOutcome.SKIPPED -> Icons.Rounded.Close
                    WordOutcome.IGNORED -> Icons.Rounded.Remove
                }
                val scoreLabel = when (played.outcome) {
                    WordOutcome.GUESSED -> "+1"
                    WordOutcome.SKIPPED -> "Пропуск"
                    WordOutcome.IGNORED -> "0"
                }
                val subtitle = buildString {
                    if (!played.teamName.isNullOrBlank()) {
                        append(played.teamName)
                    } else {
                        append(played.word.category)
                    }
                    if (played.isLastOnTimer) {
                        append(" • На взрыве")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PartySurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleWord(index) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(statusColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = played.word.word,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (played.outcome == WordOutcome.IGNORED) TextSecondary else TextPrimary
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = statusColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = scoreLabel,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HotPotatoScoreboardPills(uiState: GameUiState) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        uiState.teams.forEach { team ->
            val isEliminated = team.id in uiState.hotPotatoEliminatedTeamIds
            val color = teamColor(team.colorIndex)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isEliminated) PartySurface.copy(alpha = 0.6f) else PartySurface,
                modifier = Modifier.wrapContentHeight()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (isEliminated) TextMuted else color)
                    )
                    Text(
                        text = team.name,
                        style = MaterialTheme.typography.labelMedium.copy(
                            textDecoration = if (isEliminated) TextDecoration.LineThrough else null
                        ),
                        color = if (isEliminated) TextMuted else TextPrimary
                    )
                    Text(
                        text = "${team.score}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (isEliminated) TextMuted else color
                    )
                }
            }
        }
    }
}
