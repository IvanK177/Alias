package com.aliasparty.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Mic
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.HotPotatoPenalty
import com.aliasparty.game.data.model.HotPotatoPhase
import com.aliasparty.game.data.model.WordOutcome
import com.aliasparty.game.ui.components.SwipeableWordDeck
import com.aliasparty.game.ui.components.rememberSwipeCardTrigger
import com.aliasparty.game.ui.theme.GuessedGreen
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartyMint
import com.aliasparty.game.ui.theme.PartyOrange
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.PartySurfaceStroke
import com.aliasparty.game.ui.theme.SkipRed
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.WordCardInk
import com.aliasparty.game.ui.theme.teamColor
import com.aliasparty.game.ui.util.triggerBombVibration

@Composable
fun HotPotatoGameScreen(
    uiState: GameUiState,
    onStartRound: () -> Unit,
    onWordOutcome: (WordOutcome) -> Unit,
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
                    Text("Выйти", color = PartyCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Остаться", color = PartyMint)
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
    val activeTeam = uiState.currentTeam
    val activeColor = teamColor(activeTeam?.colorIndex ?: 0)

    Scaffold(
        containerColor = PartyBackground,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PartySurfaceElevated,
                    border = BorderStroke(1.dp, PartyOrange.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "РАУНД ${uiState.roundNumber} ИЗ ${uiState.hotPotatoTotalRounds}",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                        color = PartyOrange,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                IconButton(
                    onClick = onRequestExit,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PartySurfaceElevated)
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
            Surface(color = PartyBackground.copy(alpha = 0.96f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Button(
                        onClick = onStartRound,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PartyOrange,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Whatshot,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Запустить раунд!",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            HotPotatoScoreboardPills(uiState = uiState)

            Spacer(modifier = Modifier.height(8.dp))

            // Fiery bomb badge
            Surface(
                shape = CircleShape,
                color = PartyOrange.copy(alpha = 0.2f),
                border = BorderStroke(2.dp, PartyOrange),
                modifier = Modifier.size(112.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Whatshot,
                        contentDescription = null,
                        tint = PartyGold,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(30.dp),
                color = PartySurface,
                border = BorderStroke(2.dp, activeColor),
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(activeColor.copy(alpha = 0.24f), PartySurface)
                            )
                        )
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ПЕРВЫЙ ХОД",
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = activeColor
                    )
                    Text(
                        text = activeTeam?.name ?: "Команда",
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Передай телефон этому участнику. Таймер скрыт и взорвётся случайно от 30 до 90 секунд!",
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
                    shape = RoundedCornerShape(50),
                    color = PartySurfaceElevated,
                    border = BorderStroke(1.dp, PartySurfaceStroke)
                ) {
                    Text(
                        text = "Штраф: ${uiState.settings.hotPotatoPenalty.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PartyCoral,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PartySurfaceElevated,
                    border = BorderStroke(1.dp, PartySurfaceStroke)
                ) {
                    Text(
                        text = "Угадано: +1 балл и пас дальше",
                        style = MaterialTheme.typography.labelMedium,
                        color = PartyMint,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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
    val swipeTrigger = rememberSwipeCardTrigger()
    val activeTeam = uiState.currentTeam
    val nextTeam = uiState.nextActiveTeam
    val activeColor by animateColorAsState(
        targetValue = teamColor(activeTeam?.colorIndex ?: 0),
        animationSpec = tween(durationMillis = 250),
        label = "activePotatoColor"
    )

    // Pulsing hidden fuse indicator (NO countdown digits shown!)
    val pulseTransition = rememberInfiniteTransition(label = "potatoFuse")
    val fuseScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fuseScale"
    )
    val fuseAlpha by pulseTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fuseAlpha"
    )

    Scaffold(containerColor = PartyBackground) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar: round info, secret fuse pill, exit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "РАУНД ${uiState.roundNumber}/${uiState.hotPotatoTotalRounds}",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                        color = PartyMint
                    )
                    Text(
                        text = "Угадано в раунде: ${uiState.hotPotatoRoundWordsGuessed}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    if (uiState.isRecordingAudio) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(SkipRed)
                            )
                            Text(
                                text = "REC",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp
                                ),
                                color = SkipRed
                            )
                        }
                    }
                }

                // Pulsing bomb indicator with hidden time
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PartyOrange.copy(alpha = 0.22f * fuseAlpha),
                    border = BorderStroke(2.dp, PartyOrange.copy(alpha = fuseAlpha)),
                    modifier = Modifier.graphicsLayer {
                        scaleX = fuseScale
                        scaleY = fuseScale
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Whatshot,
                            contentDescription = null,
                            tint = PartyGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "ТИКАЕТ...",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = PartyGold
                        )
                    }
                }

                IconButton(
                    onClick = onRequestExit,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(PartySurfaceElevated)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Выйти",
                        tint = TextSecondary
                    )
                }
            }

            // Current holder banner
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = activeColor.copy(alpha = 0.2f),
                border = BorderStroke(2.dp, activeColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ТЕЛЕФОН У",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = activeColor
                        )
                        Text(
                            text = activeTeam?.name ?: "Команда",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black
                            ),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Swipe up hint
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
                    text = "Свайп вверх — Угадано и передай дальше",
                    style = MaterialTheme.typography.labelMedium,
                    color = GuessedGreen.copy(alpha = 0.9f)
                )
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
                        style = MaterialTheme.typography.titleLarge,
                        color = TextMuted
                    )
                }
            }

            // Swipe down hint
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
                    text = "Свайп вниз — Пропуск (телефон остаётся у вас!)",
                    style = MaterialTheme.typography.labelMedium,
                    color = SkipRed.copy(alpha = 0.9f)
                )
            }

            // Bottom duplicate buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { swipeTrigger.trigger(WordOutcome.SKIPPED) },
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkipRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(0.42f)
                        .height(64.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = "Пропуск",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        ),
                        maxLines = 1
                    )
                }

                Button(
                    onClick = { swipeTrigger.trigger(WordOutcome.GUESSED) },
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuessedGreen,
                        contentColor = WordCardInk
                    ),
                    modifier = Modifier
                        .weight(0.58f)
                        .height(64.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Угадано → Пас",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun HotPotatoExplodedContent(
    uiState: GameUiState,
    onOpenGoldenMoments: () -> Unit,
    onAdvance: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        triggerBombVibration(context)
    }

    // Bright flashing explosion background animation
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
        Color(0xFFFF6D00),
        flashProgress
    )

    val explodedTeam = uiState.hotPotatoExplodedTeam
    val survivor = uiState.hotPotatoRoundSurvivor
    val penalty = uiState.settings.hotPotatoPenalty
    val isMatchOver = uiState.isHotPotatoMatchOverOnExplosion
    val isRoundOver = uiState.isHotPotatoRoundComplete

    val buttonText = when {
        isMatchOver -> "Итоги и номинации!"
        isRoundOver -> "Следующий раунд"
        else -> "Продолжить раунд"
    }

    Scaffold(containerColor = bgColor) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            bgColor,
                            Color(0xFF1F0918).copy(alpha = 0.85f)
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = CircleShape,
                    color = PartyGold,
                    shadowElevation = 20.dp,
                    modifier = Modifier.size(104.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Whatshot,
                            contentDescription = "Взрыв",
                            tint = Color(0xFFB71C1C),
                            modifier = Modifier.size(62.dp)
                        )
                    }
                }

                Text(
                    text = "БУМ!",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 3.sp
                    ),
                    color = Color.White
                )

                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFF1A0F28).copy(alpha = 0.94f),
                    border = BorderStroke(2.dp, PartyGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "КАРТОШКА ВЗОРВАЛАСЬ У",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = PartyGold
                        )
                        Text(
                            text = explodedTeam?.name ?: "Команда",
                            style = MaterialTheme.typography.displayMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SkipRed
                        ) {
                            Text(
                                text = when (penalty) {
                                    HotPotatoPenalty.POINTS_3 -> "Штраф: −3 балла"
                                    HotPotatoPenalty.POINTS_5 -> "Штраф: −5 баллов"
                                    HotPotatoPenalty.ELIMINATION -> "Выбывает из раунда!"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }

                        if (survivor != null) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = PartyGold.copy(alpha = 0.18f),
                                border = BorderStroke(1.5.dp, PartyGold),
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
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = "Выжил в раунде: ${survivor.name} (+3 балла)",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = PartyGold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                HotPotatoScoreboardPills(uiState = uiState)

                if (uiState.lastRoundMoments.isNotEmpty()) {
                    Button(
                        onClick = onOpenGoldenMoments,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PartyGold,
                            contentColor = WordCardInk
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Золотые моменты раунда (${uiState.lastRoundMoments.size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onAdvance,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isMatchOver) PartyGold else Color.White,
                        contentColor = WordCardInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    Text(
                        text = buttonText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Icon(
                        imageVector = if (isMatchOver) {
                            Icons.Rounded.EmojiEvents
                        } else {
                            Icons.AutoMirrored.Rounded.ArrowForward
                        },
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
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
                shape = RoundedCornerShape(50),
                color = if (isEliminated) PartySurface.copy(alpha = 0.5f) else PartySurface,
                border = BorderStroke(
                    1.dp,
                    if (isEliminated) SkipRed.copy(alpha = 0.5f) else color.copy(alpha = 0.7f)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isEliminated) TextMuted else color)
                    )
                    Text(
                        text = team.name,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            textDecoration = if (isEliminated) TextDecoration.LineThrough else null
                        ),
                        color = if (isEliminated) TextMuted else TextPrimary
                    )
                    Text(
                        text = "${team.score}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        ),
                        color = if (isEliminated) TextMuted else color
                    )
                }
            }
        }
    }
}
