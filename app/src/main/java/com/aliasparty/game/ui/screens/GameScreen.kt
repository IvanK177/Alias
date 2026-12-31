package com.aliasparty.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.WordOutcome
import com.aliasparty.game.data.model.formatPointsDelta
import com.aliasparty.game.ui.components.SwipeableWordDeck
import com.aliasparty.game.ui.components.rememberSwipeCardTrigger
import com.aliasparty.game.ui.theme.GuessedGreen
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartyMint
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.PartySurfaceStroke
import com.aliasparty.game.ui.theme.SkipRed
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.WordCardInk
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
                    "Мы перейдём к экрану проверки уже сыгранных слов.",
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
                    Text("Завершить", color = PartyCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text("Продолжить", color = PartyMint)
                }
            }
        )
    }

    val totalSeconds = uiState.settings.roundDurationSeconds.coerceAtLeast(1)
    val timerFractionTarget = (uiState.remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val timerFraction by animateFloatAsState(
        targetValue = timerFractionTarget,
        animationSpec = tween(durationMillis = 300),
        label = "timerFraction"
    )
    val isUrgent = uiState.remainingSeconds <= 10
    val timerColor by animateColorAsState(
        targetValue = when {
            uiState.remainingSeconds <= 10 -> SkipRed
            uiState.remainingSeconds <= 20 -> PartyGold
            else -> PartyMint
        },
        label = "timerColor"
    )
    val pulseTransition = rememberInfiniteTransition(label = "urgentPulse")
    val urgentScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420),
            repeatMode = RepeatMode.Reverse
        ),
        label = "urgentScale"
    )

    val activeTeam = uiState.currentTeam
    val activeTeamColor = teamColor(activeTeam?.colorIndex ?: 0)

    Scaffold(containerColor = PartyBackground) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top HUD: team, timer, stop button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(activeTeamColor)
                        )
                        Text(
                            text = activeTeam?.name ?: "Команда",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "За раунд: ${formatPointsDelta(uiState.roundDelta)}",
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

                // Timer badge
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isUrgent) SkipRed.copy(alpha = 0.2f) else PartySurfaceElevated,
                    border = BorderStroke(2.dp, timerColor),
                    modifier = Modifier.graphicsLayer {
                        val s = if (isUrgent && uiState.isRoundActive) urgentScale else 1f
                        scaleX = s
                        scaleY = s
                    }
                ) {
                    Text(
                        text = formatTimer(uiState.remainingSeconds),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum"
                        ),
                        color = timerColor,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.size(8.dp))

                IconButton(
                    onClick = { showFinishDialog = true },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(PartySurfaceElevated)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Завершить раунд",
                        tint = TextSecondary
                    )
                }
            }

            // Timer progress bar
            LinearProgressIndicator(
                progress = { timerFraction },
                color = timerColor,
                trackColor = PartySurfaceElevated,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )

            // Active modifier reminder ribbon
            val modifierRule = uiState.currentModifier
            if (uiState.settings.modifiersEnabled && modifierRule != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PartySurface,
                    border = BorderStroke(1.dp, PartyGold.copy(alpha = 0.55f)),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = PartyGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = modifierRule.title,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PartyGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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
                    text = "Свайп вверх — Угадано",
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
                    text = if (uiState.settings.skipPenalty > 0) {
                        "Свайп вниз — Пропуск (-${uiState.settings.skipPenalty})"
                    } else {
                        "Свайп вниз — Пропуск"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = SkipRed.copy(alpha = 0.9f)
                )
            }

            // Duplicate action buttons for accessibility / quick tapping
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
                        .weight(1f)
                        .height(64.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Пропуск",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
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
                        .weight(1f)
                        .height(64.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Угадано",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        )
                    )
                }
            }
        }
    }
}

private fun formatTimer(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val min = safe / 60
    val sec = safe % 60
    return if (min > 0) "%d:%02d".format(min, sec) else "$sec"
}
