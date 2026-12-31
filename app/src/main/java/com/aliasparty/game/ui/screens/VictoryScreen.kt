package com.aliasparty.game.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.GameMode
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.formatCardsCount
import com.aliasparty.game.data.model.formatPoints
import com.aliasparty.game.data.model.formatSecondsDecimal
import com.aliasparty.game.data.model.formatWordsCount
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartyMint
import com.aliasparty.game.ui.theme.PartyOrange
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.PartySurfaceStroke
import com.aliasparty.game.ui.theme.PartyViolet
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.WordCardInk
import com.aliasparty.game.ui.theme.teamColor

@Composable
fun VictoryScreen(
    uiState: GameUiState,
    onOpenGoldenMoments: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler(onBack = onBackHome)

    val sortedTeams = uiState.teams.sortedByDescending { it.score }
    val winner = uiState.winnerTeam ?: sortedTeams.firstOrNull()
    val nominations = uiState.matchNominations
    val modeLabel = if (uiState.gameMode == GameMode.HOT_POTATO) {
        "ГОРЯЧАЯ КАРТОШКА"
    } else {
        "КЛАССИКА+"
    }

    Scaffold(containerColor = PartyBackground) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PartyViolet.copy(alpha = 0.45f),
                            PartyBackground,
                            Color(0xFF0E091E)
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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = CircleShape,
                    color = PartyGold,
                    shadowElevation = 18.dp,
                    modifier = Modifier.size(92.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Кубок победителя",
                            tint = WordCardInk,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PartySurfaceElevated,
                        border = BorderStroke(1.dp, PartySurfaceStroke)
                    ) {
                        Text(
                            text = modeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.4.sp
                            ),
                            color = if (uiState.gameMode == GameMode.HOT_POTATO) {
                                PartyOrange
                            } else {
                                PartyMint
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = "ПОБЕДА!",
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 2.sp,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = PartyGold
                    )
                    Text(
                        text = winner?.name ?: "Чемпионы",
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp),
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Финальный счёт: ${formatPoints(winner?.score ?: 0)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = PartyMint
                    )
                }

                // Full standings
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = PartySurface,
                    border = BorderStroke(1.dp, PartySurfaceStroke),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                shape = RoundedCornerShape(16.dp),
                                color = if (place == 1) {
                                    PartyGold.copy(alpha = 0.16f)
                                } else {
                                    PartySurfaceElevated
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (place == 1) PartyGold else Color.Transparent
                                )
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
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Black
                                        ),
                                        color = if (place == 1) PartyGold else TextSecondary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Text(
                                        text = team.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${team.score}",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Black
                                        ),
                                        color = color
                                    )
                                }
                            }
                        }
                    }
                }

                // Match Nominations / Achievements
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = PartySurface,
                    border = BorderStroke(1.dp, PartyGold.copy(alpha = 0.45f)),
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
                                tint = PartyGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Номинации матча",
                                style = MaterialTheme.typography.titleLarge,
                                color = PartyGold
                            )
                        }

                        // Слово-убийца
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

                        // Пулемёт
                        val machineGun = nominations.machineGun
                        NominationCard(
                            icon = Icons.Rounded.Bolt,
                            accent = PartyMint,
                            title = "Пулемёт",
                            winner = machineGun?.teamName ?: "Нет данных",
                            detail = if (machineGun != null) {
                                val avgMs = (machineGun.avgSecondsPerWord * 1000.0).toLong()
                                "${formatWordsCount(machineGun.streakCount)} подряд • ${formatSecondsDecimal(avgMs)}/слово"
                            } else {
                                "Не было серии угадываний"
                            }
                        )

                        // Мастер скипов
                        val skipMaster = nominations.skipMaster
                        NominationCard(
                            icon = Icons.Rounded.FastForward,
                            accent = PartyOrange,
                            title = "Мастер скипов",
                            winner = skipMaster?.teamName ?: "Никого!",
                            detail = if (skipMaster != null) {
                                "Пропущено: ${formatCardsCount(skipMaster.skipCount)}"
                            } else {
                                "Ни одного пропуска за весь матч!"
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.allMatchMoments.isNotEmpty()) {
                        Button(
                            onClick = onOpenGoldenMoments,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PartyGold,
                                contentColor = WordCardInk
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "Золотые моменты матча (${uiState.allMatchMoments.size})",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black
                                )
                            )
                        }
                    }

                    Button(
                        onClick = onPlayAgain,
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.gameMode == GameMode.HOT_POTATO) {
                                PartyOrange
                            } else {
                                PartyCoral
                            },
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Сыграть ещё раз",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp)
                        )
                    }

                    OutlinedButton(
                        onClick = onBackHome,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.5.dp, PartySurfaceStroke),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "В главное меню",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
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
        shape = RoundedCornerShape(18.dp),
        color = PartySurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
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
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 0.9.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = accent
                )
                Text(
                    text = winner,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = TextPrimary
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = TextMuted
                )
            }
        }
    }
}
