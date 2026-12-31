package com.aliasparty.game.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aliasparty.game.data.model.GameMode
import com.aliasparty.game.data.model.MatchHistoryEntry
import com.aliasparty.game.data.model.MatchHistoryNominations
import com.aliasparty.game.data.model.formatCardsCount
import com.aliasparty.game.data.model.formatMatchDate
import com.aliasparty.game.data.model.formatMatchesCount
import com.aliasparty.game.data.model.formatPoints
import com.aliasparty.game.data.model.formatRoundsCount
import com.aliasparty.game.data.model.formatSecondsDecimal
import com.aliasparty.game.data.model.formatWordsCount
import com.aliasparty.game.ui.theme.AccentPrimary
import com.aliasparty.game.ui.theme.AccentPrimaryLight
import com.aliasparty.game.ui.theme.AdaptiveScreenContent
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyOrange
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.SkipRed
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.rememberAdaptiveMetrics
import com.aliasparty.game.ui.theme.teamColor
import com.aliasparty.game.ui.theme.topBarSafePadding

@Composable
fun MatchHistoryScreen(
    entries: List<MatchHistoryEntry>,
    onDeleteEntry: (String) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit
) {
    val metrics = rememberAdaptiveMetrics()
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = PartySurface,
            title = { Text("Очистить историю?", color = TextPrimary) },
            text = {
                Text(
                    "Все сохранённые результаты матчей будут удалены с устройства.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    }
                ) {
                    Text("Очистить", color = SkipRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Отмена", color = AccentPrimaryLight)
                }
            }
        )
    }

    Scaffold(
        containerColor = PartyBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .topBarSafePadding(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Назад",
                            tint = TextPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "История игр",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (entries.isEmpty()) "Пока нет сыгранных матчей" else formatMatchesCount(entries.size),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                    if (entries.isNotEmpty()) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "Очистить историю",
                                tint = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        AdaptiveScreenContent(modifier = Modifier.padding(innerPadding)) {
            if (entries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = metrics.horizontalPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PartySurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(PartySurfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = AccentPrimaryLight,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = "История пока пуста",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Доиграйте любой матч в «Классике+» или «Горячей картошке», и здесь появятся счёт, участники и номинации.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = metrics.horizontalPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }

                    items(items = entries, key = { it.id }) { entry ->
                        MatchHistoryCard(
                            entry = entry,
                            cardPadding = metrics.cardPadding,
                            onDelete = { onDeleteEntry(entry.id) }
                        )
                    }

                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MatchHistoryCard(
    entry: MatchHistoryEntry,
    cardPadding: androidx.compose.ui.unit.Dp,
    onDelete: () -> Unit
) {
    var expanded by remember(entry.id) { mutableStateOf(false) }
    val isHotPotato = entry.gameMode == GameMode.HOT_POTATO.name
    val modeLabel = if (isHotPotato) "Горячая картошка" else "Классика+"
    val modeColor = if (isHotPotato) PartyCoral else AccentPrimaryLight
    val modeBg = if (isHotPotato) PartyCoral.copy(alpha = 0.18f) else AccentPrimary.copy(alpha = 0.20f)
    val hasNominations = entry.nominations.killerWord != null ||
        entry.nominations.machineGunTeam != null ||
        entry.nominations.skipMasterTeam != null

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PartySurface,
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clip(RoundedCornerShape(20.dp))
            .clickable { expanded = !expanded }
    ) {
        Column(
            modifier = Modifier.padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mode badge + date + delete action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = modeBg
                ) {
                    Text(
                        text = modeLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = modeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = formatMatchDate(entry.playedAtMillis),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Удалить запись",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Winner row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PartySurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = AccentPrimaryLight,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.winnerName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "${formatPoints(entry.winnerScore)}  ${formatRoundsCount(entry.totalRounds)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Свернуть" else "Подробнее",
                    tint = TextSecondary
                )
            }

            // Compact preview pills when collapsed
            if (!expanded && entry.teams.isNotEmpty()) {
                val previewTeams = entry.teams.take(4)
                val remaining = (entry.teams.size - previewTeams.size).coerceAtLeast(0)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    previewTeams.forEach { team ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PartySurfaceElevated
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(teamColor(team.colorIndex))
                                )
                                Text(
                                    text = "${team.name} ${team.score}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    if (remaining > 0) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PartySurfaceElevated
                        ) {
                            Text(
                                text = "+$remaining",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Expanded details
            if (expanded) {
                HorizontalDivider(color = PartySurfaceElevated)

                // Full sorted standings
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Результаты",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    entry.teams.forEachIndexed { index, team ->
                        val place = index + 1
                        val color = teamColor(team.colorIndex)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (place == 1) AccentPrimary.copy(alpha = 0.14f) else PartySurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "#$place",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (place == 1) AccentPrimaryLight else TextMuted
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Text(
                                    text = team.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${team.score}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (place == 1) AccentPrimaryLight else TextPrimary
                                )
                            }
                        }
                    }
                }

                // Nominations
                if (hasNominations) {
                    HistoryNominationsBlock(nominations = entry.nominations)
                }

                // Decks played
                if (entry.selectedCategories.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Колоды",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            entry.selectedCategories.forEach { category ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PartySurfaceElevated
                                ) {
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryNominationsBlock(nominations: MatchHistoryNominations) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = AccentPrimaryLight,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Номинации",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
        }
        nominations.killerWord?.let { word ->
            val detail = nominations.killerWordDurationMillis?.let { formatSecondsDecimal(it) } ?: ""
            HistoryNominationRow(
                icon = Icons.Rounded.Timer,
                accent = PartyCoral,
                label = "Слово-убийца",
                value = if (detail.isNotEmpty()) "$word ($detail)" else word
            )
        }
        nominations.machineGunTeam?.let { team ->
            val parts = buildList {
                nominations.machineGunStreak?.let { add(formatWordsCount(it)) }
                nominations.machineGunAvgSeconds?.let {
                    add("${formatSecondsDecimal((it * 1000.0).toLong())}/слово")
                }
            }
            HistoryNominationRow(
                icon = Icons.Rounded.Bolt,
                accent = AccentPrimaryLight,
                label = "Пулемёт",
                value = if (parts.isNotEmpty()) "$team (${parts.joinToString(", ")})" else team
            )
        }
        nominations.skipMasterTeam?.let { team ->
            val detail = nominations.skipMasterCount?.let { formatCardsCount(it) } ?: ""
            HistoryNominationRow(
                icon = Icons.Rounded.FastForward,
                accent = PartyOrange,
                label = "Мастер скипов",
                value = if (detail.isNotEmpty()) "$team ($detail)" else team
            )
        }
    }
}

@Composable
private fun HistoryNominationRow(
    icon: ImageVector,
    accent: Color,
    label: String,
    value: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PartySurfaceElevated,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
