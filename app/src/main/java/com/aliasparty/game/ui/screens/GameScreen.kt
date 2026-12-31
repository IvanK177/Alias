package com.aliasparty.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.WordOutcome
import com.aliasparty.game.data.model.formatPointsDelta
import com.aliasparty.game.ui.components.SwipeableWordDeck
import com.aliasparty.game.ui.components.rememberSwipeCardTrigger
import com.aliasparty.game.ui.theme.AccentPrimary
import com.aliasparty.game.ui.theme.AccentPrimaryLight
import com.aliasparty.game.ui.theme.AdaptiveScreenContent
import com.aliasparty.game.ui.theme.GuessedGreen
import com.aliasparty.game.ui.theme.OnGuessedGreen
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.SkipRed
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.rememberAdaptiveMetrics
import com.aliasparty.game.ui.theme.teamColor

@Composable
fun GameScreen(
    uiState: GameUiState,
    onWordOutcome: (WordOutcome) -> Unit,
    onFinishRoundEarly: () -> Unit,
    onRoundFinished: () -> Unit
) {
    var showFinishDialog by remember { mutableStateOf(false) }
    val swipeTrigger = rememberSwipeCardTrigger()

    LaunchedEffect(uiState.isRoundFinished) {
        if (uiState.isRoundFinished) {
            onRoundFinished()
        }
    }

    BackHandler { showFinishDialog = true }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            containerColor = PartySurface,
            title = { Text("Завершить раунд?", color = TextPrimary) },
            text = {
                Text(
                    "Мы перейдём к проверке уже сыгранных слов.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFinishDialog = false
                        onFinishRoundEarly()
                    }
                ) {
                    Text("Завершить", color = SkipRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text("Продолжить", color = AccentPrimaryLight)
                }
            }
        )
    }

    val metrics = rememberAdaptiveMetrics()
    val activeTeam = uiState.currentTeam
    val activeTeamColor = teamColor(activeTeam?.colorIndex ?: 0)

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
            // Top HUD: team, timer, close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(activeTeamColor)
                        )
                        Text(
                            text = activeTeam?.name ?: "Команда",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatPointsDelta(uiState.roundDelta),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (uiState.roundDelta >= 0) GuessedGreen else SkipRed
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

                // Isolated flat timer badge so urgent pulse never recomposes the card deck
                GameTimerBadge(
                    remainingSeconds = uiState.remainingSeconds,
                    isRoundActive = uiState.isRoundActive
                )

                IconButton(
                    onClick = { showFinishDialog = true },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PartySurface)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Завершить раунд",
                        tint = TextSecondary
                    )
                }
            }

            // Isolated progress bar
            GameTimerProgressBar(
                remainingSeconds = uiState.remainingSeconds,
                totalSeconds = uiState.settings.roundDurationSeconds
            )

            // Active modifier reminder (soft indigo highlight so players never miss the rule)
            val modifierRule = uiState.currentModifier
            if (uiState.settings.modifiersEnabled && modifierRule != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AccentPrimary.copy(alpha = 0.20f),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .wrapContentHeight()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = AccentPrimaryLight,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = modifierRule.title,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = AccentPrimaryLight,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            val showSwipeHints = uiState.roundNumber == 1 && uiState.roundPlayedWords.isEmpty()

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
                        text = "Свайп вверх — Угадано",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                }
            }

            // Central swipeable word card
            val word = uiState.currentWord
            if (word != null) {
                SwipeableWordDeck(
                    currentWord = word,
                    nextWord = uiState.nextWord,
                    showTaboo = uiState.settings.tabooEnabled,
                    showVariablePoints = uiState.settings.variablePointsEnabled,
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
                        text = if (uiState.settings.skipPenalty > 0) {
                            "Свайп вниз — Пропуск (−${uiState.settings.skipPenalty})"
                        } else {
                            "Свайп вниз — Пропуск"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                }
            }

            // Tactile bottom buttons (56.dp height, 16.dp radius)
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
                        .weight(1f)
                        .height(metrics.buttonHeight)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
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
                        .weight(1f)
                        .height(metrics.buttonHeight)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Угадано",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun GameTimerBadge(
    remainingSeconds: Int,
    isRoundActive: Boolean
) {
    val isUrgent = remainingSeconds <= 10
    val timerColor by animateColorAsState(
        targetValue = when {
            remainingSeconds <= 10 -> SkipRed
            remainingSeconds <= 20 -> PartyGold
            else -> TextPrimary
        },
        label = "timerColor"
    )

    val pulseModifier = if (isUrgent && isRoundActive) {
        val pulseTransition = rememberInfiniteTransition(label = "urgentPulse")
        val urgentScale by pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 420),
                repeatMode = RepeatMode.Reverse
            ),
            label = "urgentScale"
        )
        Modifier.graphicsLayer {
            scaleX = urgentScale
            scaleY = urgentScale
        }
    } else {
        Modifier
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isUrgent) SkipRed.copy(alpha = 0.18f) else PartySurface,
        modifier = pulseModifier
    ) {
        Text(
            text = formatTimer(remainingSeconds),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = timerColor,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun GameTimerProgressBar(
    remainingSeconds: Int,
    totalSeconds: Int
) {
    val safeTotal = totalSeconds.coerceAtLeast(1)
    val isUrgent = remainingSeconds <= 10
    val timerFractionTarget = (remainingSeconds.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val timerFraction by animateFloatAsState(
        targetValue = timerFractionTarget,
        animationSpec = tween(durationMillis = 300),
        label = "timerFraction"
    )

    LinearProgressIndicator(
        progress = { timerFraction },
        color = if (isUrgent) SkipRed else if (remainingSeconds <= 20) PartyGold else AccentPrimary,
        trackColor = PartySurfaceElevated,
        strokeCap = StrokeCap.Round,
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(50))
    )
}

private fun formatTimer(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val min = safe / 60
    val sec = safe % 60
    return if (min > 0) "%d:%02d".format(min, sec) else "$sec"
}
