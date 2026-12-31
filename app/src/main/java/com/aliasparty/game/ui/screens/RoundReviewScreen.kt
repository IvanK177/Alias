package com.aliasparty.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
fun RoundReviewScreen(
    uiState: GameUiState,
    onToggleWord: (Int) -> Unit,
    onOpenGoldenMoments: () -> Unit,
    onConfirmResults: () -> Unit
) {
    // Prevent accidental back into finished game timer
    BackHandler { /* require confirming round results */ }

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
        bottomBar = {
            Surface(color = PartyBackground.copy(alpha = 0.96f), shadowElevation = 12.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = onConfirmResults,
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (willWin) PartyGold else PartyMint,
                            contentColor = WordCardInk
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                    ) {
                        Text(
                            text = if (willWin) "Показать победителя!" else "Следующий раунд",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Icon(
                            imageVector = if (willWin) {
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
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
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
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                        color = PartyMint
                    )
                    Text(
                        text = activeTeam?.name ?: "Команда",
                        style = MaterialTheme.typography.headlineLarge,
                        color = activeColor,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Round delta summary card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = PartySurface,
                    border = BorderStroke(1.5.dp, deltaColor.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = formatPointsDelta(uiState.roundDelta),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp),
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
                                    "${uiState.skippedCount} (-${uiState.roundPenaltyPoints})"
                                } else {
                                    "${uiState.skippedCount}"
                                },
                                color = SkipRed
                            )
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
                                    text = "Нажми на слово, чтобы поменять статус",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = TextMuted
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
            }

            // Played words list
            if (uiState.roundPlayedWords.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PartySurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "В этом раунде ни одно слово не было засчитано. В следующий раз точно получится!",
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
                    val isGuessed = played.outcome == WordOutcome.GUESSED
                    val statusColor = if (isGuessed) GuessedGreen else SkipRed
                    val pointValue = uiState.wordPoints(played.word)
                    val scoreLabel = if (isGuessed) {
                        "+$pointValue"
                    } else if (uiState.settings.skipPenalty > 0) {
                        "-${uiState.settings.skipPenalty}"
                    } else {
                        "0"
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PartySurface,
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onToggleWord(index) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(statusColor.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isGuessed) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Rounded.Close
                                    },
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = played.word.word,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (uiState.settings.variablePointsEnabled) {
                                        "${played.word.category} • ${formatPoints(played.word.points)}"
                                    } else {
                                        played.word.category
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = TextMuted
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = statusColor.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "${if (isGuessed) "Угадано" else "Пропуск"} ($scoreLabel)",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Projected team standings
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PartySurface,
                    border = BorderStroke(1.dp, PartySurfaceStroke),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Итоговый счёт (цель: ${uiState.settings.targetScore})",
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
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                        )
                                        Text(
                                            text = team.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium
                                            ),
                                            color = if (isActive) TextPrimary else TextSecondary
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (isActive) {
                                            Text(
                                                text = formatPointsDelta(uiState.roundDelta).substringBefore(" "),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Black
                                                ),
                                                color = deltaColor
                                            )
                                        }
                                        Text(
                                            text = "$displayedScore",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Black
                                            ),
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
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = TextSecondary
        )
    }
}
