package com.aliasparty.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.GameCategories
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.HotPotatoPenalty
import com.aliasparty.game.data.model.MatchSettings
import com.aliasparty.game.data.model.SoundPack
import com.aliasparty.game.ui.components.GoldenMomentsToggleCard
import com.aliasparty.game.ui.components.SoundPackCard
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartyMint
import com.aliasparty.game.ui.theme.PartyOrange
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.PartySurfaceStroke
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.WordCardInk
import com.aliasparty.game.ui.theme.teamColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HotPotatoSetupScreen(
    uiState: GameUiState,
    categoryCount: (String) -> Int,
    onBack: () -> Unit,
    onAddTeam: () -> Unit,
    onUpdateTeamName: (Int, String) -> Unit,
    onRemoveTeam: (Int) -> Unit,
    onToggleCategory: (String) -> Unit,
    onSelectRounds: (Int) -> Unit,
    onSelectPenalty: (HotPotatoPenalty) -> Unit,
    onToggleTaboo: (Boolean) -> Unit,
    onSelectSoundPack: (SoundPack) -> Unit,
    onToggleGoldenMoments: (Boolean) -> Unit,
    onStartMatch: () -> Unit
) {
    val settings = uiState.settings

    Scaffold(
        containerColor = PartyBackground,
        topBar = {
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
                Column {
                    Text(
                        text = "Горячая картошка",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Скрытый таймер 30–90 сек",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PartyOrange
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = PartyBackground.copy(alpha = 0.96f),
                shadowElevation = 12.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = onStartMatch,
                        enabled = uiState.isDataLoaded && settings.teams.size >= MatchSettings.MIN_TEAMS,
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PartyOrange,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Whatshot,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Зажечь фитиль!",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp)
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Players / Teams
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PartySurface,
                border = BorderStroke(1.dp, PartySurfaceStroke),
                modifier = Modifier.fillMaxWidth()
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
                            tint = PartyOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Игроки / команды (${settings.teams.size}/${MatchSettings.MAX_TEAMS})",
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
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                OutlinedTextField(
                                    value = team.name,
                                    onValueChange = { onUpdateTeamName(team.id, it) },
                                    singleLine = true,
                                    placeholder = { Text("Имя или команда", color = TextMuted) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = color,
                                        unfocusedBorderColor = PartySurfaceStroke,
                                        focusedContainerColor = PartySurfaceElevated,
                                        unfocusedContainerColor = PartySurfaceElevated,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                        cursorColor = color
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                if (settings.teams.size > MatchSettings.MIN_TEAMS) {
                                    IconButton(
                                        onClick = { onRemoveTeam(team.id) },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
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
                                shape = RoundedCornerShape(16.dp),
                                color = PartySurfaceElevated,
                                border = BorderStroke(1.dp, PartyOrange.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = onAddTeam)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = PartyOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = "Добавить участника",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PartyOrange
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Rounds & penalty
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PartySurface,
                border = BorderStroke(1.dp, PartySurfaceStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Правила взрыва",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Количество раундов",
                            style = MaterialTheme.typography.bodyLarge,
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
                                    selectedColor = PartyGold,
                                    selectedTextColor = WordCardInk,
                                    onClick = { onSelectRounds(rounds) }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Штраф при срабатывании таймера",
                            style = MaterialTheme.typography.bodyLarge,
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
                                    selectedColor = PartyCoral,
                                    selectedTextColor = Color.White,
                                    onClick = { onSelectPenalty(penalty) }
                                )
                            }
                        }
                        Text(
                            text = when (settings.hotPotatoPenalty) {
                                HotPotatoPenalty.POINTS_3 -> "У кого взорвался телефон — теряет 3 балла. За каждое угаданное слово +1 балл."
                                HotPotatoPenalty.POINTS_5 -> "У кого взорвался телефон — теряет 5 баллов. Жёсткий режим для драйва!"
                                HotPotatoPenalty.ELIMINATION -> "Проигравший выбывает до конца раунда. Последний выживший получает +3 бонусных балла!"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }
            }

            // Categories
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PartySurface,
                border = BorderStroke(1.dp, PartySurfaceStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Категории слов",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GameCategories.ALL.forEach { category ->
                            val selected = category in settings.selectedCategories
                            val count = categoryCount(category)
                            PotatoPill(
                                text = if (count > 0) "$category ($count)" else category,
                                selected = selected,
                                selectedColor = PartyMint,
                                selectedTextColor = WordCardInk,
                                onClick = { onToggleCategory(category) }
                            )
                        }
                    }

                    // Optional Taboo toggle
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PartySurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onToggleTaboo(!settings.hotPotatoTabooEnabled) }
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
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PartyCoral.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Block,
                                    contentDescription = null,
                                    tint = PartyCoral,
                                    modifier = Modifier.size(22.dp)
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
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = TextMuted
                                )
                            }
                            Switch(
                                checked = settings.hotPotatoTabooEnabled,
                                onCheckedChange = onToggleTaboo,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = WordCardInk,
                                    checkedTrackColor = PartyMint,
                                    uncheckedThumbColor = TextMuted,
                                    uncheckedTrackColor = PartyBackground
                                )
                            )
                        }
                    }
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

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PotatoPill(
    text: String,
    selected: Boolean,
    selectedColor: Color,
    selectedTextColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) selectedColor else PartySurfaceElevated,
        border = BorderStroke(1.dp, if (selected) selectedColor else PartySurfaceStroke),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = selectedTextColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                ),
                color = if (selected) selectedTextColor else TextSecondary
            )
        }
    }
}
