package com.aliasparty.game.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartyMint
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.PartySurfaceStroke
import com.aliasparty.game.ui.theme.PartyViolet
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.WordCardInk
import com.aliasparty.game.ui.theme.teamColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoundPrepScreen(
    uiState: GameUiState,
    onStartRound: () -> Unit,
    onExitMatch: () -> Unit
) {
    var showExitDialog by remember { mutableStateOf(false) }
    val activeTeam = uiState.currentTeam
    val activeColor = teamColor(activeTeam?.colorIndex ?: 0)

    BackHandler { showExitDialog = true }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = PartySurface,
            title = { Text("Выйти из матча?", color = TextPrimary) },
            text = {
                Text(
                    "Текущий прогресс и очки команд будут сброшены.",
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
                    border = BorderStroke(1.dp, PartySurfaceStroke)
                ) {
                    Text(
                        text = "РАУНД ${uiState.roundNumber} • ДО ${uiState.settings.targetScore}",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                        color = PartyMint,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                IconButton(
                    onClick = { showExitDialog = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PartySurfaceElevated)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Выйти из матча",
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
                            containerColor = activeColor,
                            contentColor = if (activeColor == PartyMint || activeColor == PartyGold) {
                                WordCardInk
                            } else {
                                Color.White
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Поехали!",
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Compact live scoreboard
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                uiState.teams.forEachIndexed { index, team ->
                    val isCurrent = index == uiState.currentTeamIndex
                    val color = teamColor(team.colorIndex)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isCurrent) color.copy(alpha = 0.2f) else PartySurface,
                        border = BorderStroke(
                            width = if (isCurrent) 2.dp else 1.dp,
                            color = if (isCurrent) color else PartySurfaceStroke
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
                                    .background(color)
                            )
                            Text(
                                text = team.name,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = if (isCurrent) TextPrimary else TextSecondary
                            )
                            Text(
                                text = "${team.score}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                ),
                                color = color
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Prominent current team card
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
                                colors = listOf(
                                    activeColor.copy(alpha = 0.26f),
                                    PartySurface
                                )
                            )
                        )
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "СЕЙЧАС ОБЪЯСНЯЮТ",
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${uiState.settings.roundDurationSeconds} секунд • Передай телефон ведущему",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Conditional random round modifier card
            val modifierRule = uiState.currentModifier
            if (uiState.settings.modifiersEnabled && modifierRule != null) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(PartyViolet, Color(0xFF4F34C2))
                                )
                            )
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PartyGold
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = WordCardInk,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "ПРАВИЛО РАУНДА",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    ),
                                    color = WordCardInk
                                )
                            }
                        }

                        Text(
                            text = modifierRule.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = modifierRule.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Active settings summary chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (uiState.settings.tabooEnabled) {
                    RuleSummaryChip("Режим Табу")
                }
                if (uiState.settings.variablePointsEnabled) {
                    RuleSummaryChip("Цена слов 1–3")
                }
                RuleSummaryChip(
                    if (uiState.settings.skipPenalty == 0) {
                        "Без штрафа за пропуск"
                    } else {
                        "Штраф за пропуск: -${uiState.settings.skipPenalty}"
                    }
                )
            }
        }
    }
}

@Composable
private fun RuleSummaryChip(label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = PartySurfaceElevated,
        border = BorderStroke(1.dp, PartySurfaceStroke)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
