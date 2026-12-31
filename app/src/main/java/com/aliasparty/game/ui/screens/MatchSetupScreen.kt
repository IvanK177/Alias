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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.GameCategories
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.MatchSettings
import com.aliasparty.game.data.model.SoundPack
import com.aliasparty.game.ui.components.GoldenMomentsToggleCard
import com.aliasparty.game.ui.components.SoundPackCard
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartyMint
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.PartySurfaceStroke
import com.aliasparty.game.ui.theme.PartyViolet
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.WordCardInk
import com.aliasparty.game.ui.theme.teamColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchSetupScreen(
    uiState: GameUiState,
    categoryCount: (String) -> Int,
    onBack: () -> Unit,
    onAddTeam: () -> Unit,
    onUpdateTeamName: (Int, String) -> Unit,
    onRemoveTeam: (Int) -> Unit,
    onToggleCategory: (String) -> Unit,
    onSelectDuration: (Int) -> Unit,
    onSelectTargetScore: (Int) -> Unit,
    onSelectSkipPenalty: (Int) -> Unit,
    onToggleModifiers: (Boolean) -> Unit,
    onToggleTaboo: (Boolean) -> Unit,
    onToggleVariablePoints: (Boolean) -> Unit,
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
                        text = "Настройки матча",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Режим «Классика+»",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PartyMint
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
                            containerColor = PartyCoral,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Начать игру",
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
            // Teams card
            SetupSectionCard(
                title = "Команды (${settings.teams.size}/${MatchSettings.MAX_TEAMS})",
                icon = Icons.Rounded.Groups,
                accent = PartyCoral
            ) {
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
                                placeholder = { Text("Название команды", color = TextMuted) },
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
                                        contentDescription = "Удалить команду",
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
                            border = BorderStroke(1.dp, PartyCoral.copy(alpha = 0.6f)),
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
                                    tint = PartyCoral,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "Добавить команду",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PartyCoral
                                )
                            }
                        }
                    }
                }
            }

            // Categories
            SetupSectionCard(title = "Категории слов") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameCategories.ALL.forEach { category ->
                        val selected = category in settings.selectedCategories
                        val count = categoryCount(category)
                        SelectablePill(
                            text = if (count > 0) "$category ($count)" else category,
                            selected = selected,
                            selectedColor = PartyMint,
                            selectedTextColor = WordCardInk,
                            onClick = { onToggleCategory(category) }
                        )
                    }
                }
            }

            // Duration, target score, skip penalty
            SetupSectionCard(title = "Параметры раунда") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OptionRow(
                        label = "Длительность раунда",
                        options = MatchSettings.DURATION_OPTIONS,
                        selectedValue = settings.roundDurationSeconds,
                        formatLabel = { "$it сек" },
                        onSelect = onSelectDuration,
                        accent = PartyViolet
                    )
                    OptionRow(
                        label = "Целевые очки для победы",
                        options = MatchSettings.TARGET_SCORE_OPTIONS,
                        selectedValue = settings.targetScore,
                        formatLabel = { "$it" },
                        onSelect = onSelectTargetScore,
                        accent = PartyGold,
                        selectedTextColor = WordCardInk
                    )
                    OptionRow(
                        label = "Штраф за пропуск",
                        options = MatchSettings.SKIP_PENALTY_OPTIONS,
                        selectedValue = settings.skipPenalty,
                        formatLabel = { if (it == 0) "Нет" else "-$it" },
                        onSelect = onSelectSkipPenalty,
                        accent = PartyCoral
                    )
                }
            }

            // Feature toggles
            SetupSectionCard(title = "Фишки «Классика+»") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FeatureToggleRow(
                        icon = Icons.Rounded.AutoAwesome,
                        iconTint = PartyGold,
                        title = "Модификаторы раунда",
                        subtitle = "Случайное правило перед каждым раундом",
                        checked = settings.modifiersEnabled,
                        onCheckedChange = onToggleModifiers
                    )
                    FeatureToggleRow(
                        icon = Icons.Rounded.Block,
                        iconTint = PartyCoral,
                        title = "Режим Табу",
                        subtitle = "Показывает 3 запретных слова на карточке",
                        checked = settings.tabooEnabled,
                        onCheckedChange = onToggleTaboo
                    )
                    FeatureToggleRow(
                        icon = Icons.Rounded.Star,
                        iconTint = PartyMint,
                        title = "Разная цена слов",
                        subtitle = "От 1 до 3 баллов за сложность слова",
                        checked = settings.variablePointsEnabled,
                        onCheckedChange = onToggleVariablePoints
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

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SetupSectionCard(
    title: String,
    icon: ImageVector? = null,
    accent: Color = PartyMint,
    content: @Composable () -> Unit
) {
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
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionRow(
    label: String,
    options: List<Int>,
    selectedValue: Int,
    formatLabel: (Int) -> String,
    onSelect: (Int) -> Unit,
    accent: Color,
    selectedTextColor: Color = Color.White
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                SelectablePill(
                    text = formatLabel(option),
                    selected = option == selectedValue,
                    selectedColor = accent,
                    selectedTextColor = selectedTextColor,
                    onClick = { onSelect(option) }
                )
            }
        }
    }
}

@Composable
private fun SelectablePill(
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

@Composable
private fun FeatureToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PartySurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onCheckedChange(!checked) }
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
                    .background(iconTint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = TextMuted
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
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
