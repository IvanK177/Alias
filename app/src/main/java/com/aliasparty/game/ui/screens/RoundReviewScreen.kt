package com.aliasparty.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.WordOutcome
import com.aliasparty.game.data.model.formatPoints
import com.aliasparty.game.data.model.formatPointsDelta
import com.aliasparty.game.ui.theme.AccentOnPrimary
import com.aliasparty.game.ui.theme.AccentPrimary
import com.aliasparty.game.ui.theme.AccentPrimaryLight
import com.aliasparty.game.ui.theme.AdaptiveScreenContent
import com.aliasparty.game.ui.theme.GuessedGreen
import com.aliasparty.game.ui.theme.PartyBackground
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

@Composable
fun RoundReviewScreen(
    uiState: GameUiState,
    onToggleWord: (Int) -> Unit,
    onOpenGoldenMoments: () -> Unit,
    onConfirmResults: () -> Unit
) {
    BackHandler { /* require confirming round results */ }

    val metrics = rememberAdaptiveMetrics()
    val activeTeam = uiState.currentTeam
    val activeColor = teamColor(activeTeam?.colorIndex ?: 0)
    val deltaColor by animateColorAsState(
        targetValue = when {
            uiState.roundDelta > 0 -> GuessedGreen
            uiState.roundDelta < 0 -> SkipRed
            else -> PartyGold
        },
        label = "deltaColor"
    )
    val willWin = uiState.wouldCurrentTeamWin

    Scaffold(
        containerColor = PartyBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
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
                        onClick = onConfirmResults,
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
                            text = if (willWin) "Показать победителя" else "Следующий раунд",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Icon(
                            imageVector = if (willWin) {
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
        AdaptiveScreenContent(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = metrics.horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ПРОВЕРКА РАУНДА ${uiState.roundNumber}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextMuted
                    )
                    Text(
                        text = activeTeam?.name ?: "Команда",
                        style = MaterialTheme.typography.headlineLarge,
                        color = activeColor,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Round delta summary card (flat, no border)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PartySurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = formatPointsDelta(uiState.roundDelta),
                            style = MaterialTheme.typography.displayLarge,
                            color = deltaColor
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MiniStat(
                                label = "Угадано",
                                value = "${uiState.guessedCount} (+${uiState.roundGuessedPoints})",
                                color = GuessedGreen
                            )
                            MiniStat(
                                label = "Пропуски",
                                value = if (uiState.settings.skipPenalty > 0) {
                                    "${uiState.skippedCount} (−${uiState.roundPenaltyPoints})"
                                } else {
                                    "${uiState.skippedCount}"
                                },
                                color = SkipRed
                            )
                            if (uiState.ignoredCount > 0) {
                                MiniStat(
                                    label = "Не учтено",
                                    value = "${uiState.ignoredCount}",
                                    color = TextMuted
                                )
                            }
                        }
                        if (uiState.roundPlayedWords.isNotEmpty()) {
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
                                    color = TextMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.lastRoundMoments.isNotEmpty()) {
                item {
                    Button(
                        onClick = onOpenGoldenMoments,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PartySurfaceElevated,
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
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
            }

            // Played words list
            if (uiState.roundPlayedWords.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PartySurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "В этом раунде ни одно слово не было засчитано.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(
                    items = uiState.roundPlayedWords,
                    key = { index, item -> "${item.word.id}_$index" }
                ) { index, played ->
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
                    val pointValue = uiState.wordPoints(played.word)
                    val scoreLabel = when (played.outcome) {
                        WordOutcome.GUESSED -> "+$pointValue"
                        WordOutcome.SKIPPED -> if (uiState.settings.skipPenalty > 0) {
                            "−${uiState.settings.skipPenalty}"
                        } else {
                            "Пропуск"
                        }
                        WordOutcome.IGNORED -> "0"
                    }
                    val subtitleBase = if (uiState.settings.variablePointsEnabled) {
                        "${played.word.category} • ${formatPoints(played.word.points)}"
                    } else {
                        played.word.category
                    }
                    val subtitle = if (played.isLastOnTimer) {
                        "$subtitleBase • На таймере"
                    } else {
                        subtitleBase
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PartySurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onToggleWord(index) }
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
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(statusColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(18.dp)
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
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Projected team standings (flat, no border)
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PartySurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Счёт (цель: ${uiState.settings.targetScore})",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        uiState.teams.forEachIndexed { index, team ->
                            val isActive = index == uiState.currentTeamIndex
                            val displayedScore = if (isActive) {
                                uiState.projectedCurrentTeamScore
                            } else {
                                team.score
                            }
                            val color = teamColor(team.colorIndex)
                            val progress = (displayedScore.toFloat() / uiState.settings.targetScore.coerceAtLeast(1))
                                .coerceIn(0f, 1f)

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                        )
                                        Text(
                                            text = team.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isActive) TextPrimary else TextSecondary
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (isActive) {
                                            Text(
                                                text = formatPointsDelta(uiState.roundDelta).substringBefore(" "),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = deltaColor
                                            )
                                        }
                                        Text(
                                            text = "$displayedScore",
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = color
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = color,
                                    trackColor = PartySurfaceElevated,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}
