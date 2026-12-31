package com.aliasparty.game.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aliasparty.game.data.model.GameMode
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.formatCardsCount
import com.aliasparty.game.data.model.formatPoints
import com.aliasparty.game.data.model.formatSecondsDecimal
import com.aliasparty.game.data.model.formatWordsCount
import com.aliasparty.game.ui.theme.AccentOnPrimary
import com.aliasparty.game.ui.theme.AccentPrimary
import com.aliasparty.game.ui.theme.AccentPrimaryLight
import com.aliasparty.game.ui.theme.AdaptiveScreenContent
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartyOrange
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.rememberAdaptiveMetrics
import com.aliasparty.game.ui.theme.teamColor

@Composable
fun VictoryScreen(
    uiState: GameUiState,
    onOpenGoldenMoments: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler(onBack = onBackHome)

    val metrics = rememberAdaptiveMetrics()
    val sortedTeams = uiState.teams.sortedByDescending { it.score }
    val winner = uiState.winnerTeam ?: sortedTeams.firstOrNull()
    val nominations = uiState.matchNominations
    val modeLabel = if (uiState.gameMode == GameMode.HOT_POTATO) {
        "Горячая картошка"
    } else {
        "Классика+"
    }

    Scaffold(
        containerColor = PartyBackground,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        AdaptiveScreenContent(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PartyBackground)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = metrics.horizontalPadding, vertical = if (metrics.isCompactHeight) 16.dp else 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(metrics.sectionSpacing)
            ) {
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(AccentPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Кубок победителя",
                    tint = AccentOnPrimary,
                    modifier = Modifier.size(40.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PartySurface
                ) {
                    Text(
                        text = modeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = winner?.name ?: "Победитель",
                    style = MaterialTheme.typography.displayLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Победа • ${formatPoints(winner?.score ?: 0)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = AccentPrimaryLight
                )
            }

            // Full standings (flat, no borders)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PartySurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Турнирная таблица",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    sortedTeams.forEachIndexed { index, team ->
                        val place = index + 1
                        val color = teamColor(team.colorIndex)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (place == 1) {
                                AccentPrimary.copy(alpha = 0.14f)
                            } else {
                                PartySurfaceElevated
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "#$place",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (place == 1) AccentPrimaryLight else TextMuted
                                )
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Text(
                                    text = team.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${team.score}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (place == 1) AccentPrimaryLight else TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Match Nominations (flat, no borders)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PartySurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = AccentPrimaryLight,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Номинации матча",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }

                    val killer = nominations.killerWord
                    NominationCard(
                        icon = Icons.Rounded.Timer,
                        accent = PartyCoral,
                        title = "Слово-убийца",
                        winner = killer?.word ?: "Нет данных",
                        detail = if (killer != null) {
                            "Зависли на ${formatSecondsDecimal(killer.durationMillis)}"
                        } else {
                            "Недостаточно сыгранных слов"
                        }
                    )

                    val machineGun = nominations.machineGun
                    NominationCard(
                        icon = Icons.Rounded.Bolt,
                        accent = AccentPrimaryLight,
                        title = "Пулемёт",
                        winner = machineGun?.teamName ?: "Нет данных",
                        detail = if (machineGun != null) {
                            val avgMs = (machineGun.avgSecondsPerWord * 1000.0).toLong()
                            "${formatWordsCount(machineGun.streakCount)} подряд • ${formatSecondsDecimal(avgMs)}/слово"
                        } else {
                            "Не было серии угадываний"
                        }
                    )

                    val skipMaster = nominations.skipMaster
                    NominationCard(
                        icon = Icons.Rounded.FastForward,
                        accent = PartyOrange,
                        title = "Мастер скипов",
                        winner = skipMaster?.teamName ?: "Никого",
                        detail = if (skipMaster != null) {
                            "Пропущено: ${formatCardsCount(skipMaster.skipCount)}"
                        } else {
                            "Ни одного пропуска за матч"
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Actions (56.dp height, 16.dp radius, flat)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.allMatchMoments.isNotEmpty()) {
                    Button(
                        onClick = onOpenGoldenMoments,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PartySurfaceElevated,
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(metrics.buttonHeight)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = PartyGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Золотые моменты матча (${uiState.allMatchMoments.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Button(
                    onClick = onPlayAgain,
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
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Сыграть ещё раз",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Button(
                    onClick = onBackHome,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PartySurface,
                        contentColor = TextSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(metrics.buttonHeight)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "В главное меню",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun NominationCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    winner: String,
    detail: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PartySurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
                Text(
                    text = winner,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        }
    }
}
