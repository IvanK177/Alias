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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.HotPotatoPenalty
import com.aliasparty.game.data.model.MatchSettings
import com.aliasparty.game.data.model.SoundPack
import com.aliasparty.game.ui.components.DeckSelectorSection
import com.aliasparty.game.ui.components.GoldenMomentsToggleCard
import com.aliasparty.game.ui.components.SoundPackCard
import com.aliasparty.game.ui.theme.AccentOnPrimary
import com.aliasparty.game.ui.theme.AccentPrimary
import com.aliasparty.game.ui.theme.AccentPrimaryLight
import com.aliasparty.game.ui.theme.AdaptiveScreenContent
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.bottomBarSafePadding
import com.aliasparty.game.ui.theme.rememberAdaptiveMetrics
import com.aliasparty.game.ui.theme.teamColor
import com.aliasparty.game.ui.theme.topBarSafePadding

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HotPotatoSetupScreen(
    uiState: GameUiState,
    onBack: () -> Unit,
    onAddTeam: () -> Unit,
    onUpdateTeamName: (Int, String) -> Unit,
    onRemoveTeam: (Int) -> Unit,
    onToggleCategory: (String) -> Unit,
    onSelectAllCategories: () -> Unit,
    onClearCategories: () -> Unit,
    onSelectRounds: (Int) -> Unit,
    onSelectPenalty: (HotPotatoPenalty) -> Unit,
    onToggleTaboo: (Boolean) -> Unit,
    onSelectSoundPack: (SoundPack) -> Unit,
    onToggleGoldenMoments: (Boolean) -> Unit,
    onStartMatch: () -> Unit
) {
    val metrics = rememberAdaptiveMetrics()
    val settings = uiState.settings

    Scaffold(
        containerColor = PartyBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .topBarSafePadding()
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
                        text = "Горячая картошка",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Скрытый таймер 30–90 сек",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }
        },
        bottomBar = {
            Surface(color = PartyBackground) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bottomBarSafePadding(includeIme = true)
                        .padding(horizontal = metrics.horizontalPadding, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = onStartMatch,
                        enabled = uiState.canStartMatch,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentPrimary,
                            contentColor = AccentOnPrimary,
                            disabledContainerColor = PartySurfaceElevated,
                            disabledContentColor = TextMuted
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
                            text = "Зажечь фитиль",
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
                verticalArrangement = Arrangement.spacedBy(metrics.sectionSpacing)
            ) {
            // Players / Teams
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PartySurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = PartyCoral,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Участники (${settings.teams.size}/${MatchSettings.MAX_TEAMS})",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        settings.teams.forEach { team ->
                            val color = teamColor(team.colorIndex)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                OutlinedTextField(
                                    value = team.name,
                                    onValueChange = { onUpdateTeamName(team.id, it) },
                                    singleLine = true,
                                    placeholder = { Text("Имя или команда", color = TextMuted) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AccentPrimary,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedContainerColor = PartySurfaceElevated,
                                        unfocusedContainerColor = PartySurfaceElevated,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                        cursorColor = AccentPrimary
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                if (settings.teams.size > MatchSettings.MIN_TEAMS) {
                                    IconButton(
                                        onClick = { onRemoveTeam(team.id) },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(PartySurfaceElevated)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Удалить",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (settings.teams.size < MatchSettings.MAX_TEAMS) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PartySurfaceElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(onClick = onAddTeam)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(vertical = 14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = AccentPrimaryLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = "Добавить участника",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AccentPrimaryLight
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Rounds & penalty
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PartySurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Правила раунда",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Количество раундов",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MatchSettings.HOT_POTATO_ROUNDS_OPTIONS.forEach { rounds ->
                                PotatoPill(
                                    text = "$rounds",
                                    selected = rounds == settings.hotPotatoRounds,
                                    onClick = { onSelectRounds(rounds) }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Штраф при срабатывании таймера",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HotPotatoPenalty.entries.forEach { penalty ->
                                PotatoPill(
                                    text = penalty.label,
                                    selected = penalty == settings.hotPotatoPenalty,
                                    onClick = { onSelectPenalty(penalty) }
                                )
                            }
                        }
                        Text(
                            text = when (settings.hotPotatoPenalty) {
                                HotPotatoPenalty.NONE -> "При взрыве очки не снимаются. За каждое угаданное слово команда получает +1 балл."
                                HotPotatoPenalty.POINTS_3 -> "У кого взорвался телефон — теряет 3 балла. За угаданное слово +1 балл."
                                HotPotatoPenalty.POINTS_5 -> "У кого взорвался телефон — теряет 5 баллов. Более жёсткий режим."
                                HotPotatoPenalty.ELIMINATION -> "Проигравший выбывает до конца раунда. Последний получает +3 балла."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }
            }

            // Multi-select decks
            DeckSelectorSection(
                selectedCategories = settings.selectedCategories,
                categoryWordCounts = uiState.categoryWordCounts,
                onToggleCategory = onToggleCategory,
                onSelectAll = onSelectAllCategories,
                onClearAll = onClearCategories
            )

            // Optional Taboo toggle
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PartySurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onToggleTaboo(!settings.hotPotatoTabooEnabled) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (settings.hotPotatoTabooEnabled) AccentPrimary.copy(alpha = 0.2f) else PartySurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Block,
                            contentDescription = null,
                            tint = if (settings.hotPotatoTabooEnabled) AccentPrimaryLight else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Режим Табу",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Показывать запретные слова на карточке",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                    Switch(
                        checked = settings.hotPotatoTabooEnabled,
                        onCheckedChange = onToggleTaboo,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AccentOnPrimary,
                            checkedTrackColor = AccentPrimary,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = PartyBackground,
                            uncheckedBorderColor = PartyBackground
                        )
                    )
                }
            }

            SoundPackCard(
                selectedPack = settings.soundPack,
                onSelectPack = onSelectSoundPack
            )

            GoldenMomentsToggleCard(
                enabled = settings.goldenMomentsEnabled,
                onEnabledChange = onToggleGoldenMoments
            )

            Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PotatoPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) AccentPrimary else PartySurfaceElevated,
        modifier = Modifier
            .wrapContentHeight()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = AccentOnPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) AccentOnPrimary else TextSecondary
            )
        }
    }
}
