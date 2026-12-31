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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aliasparty.game.data.model.GameUiState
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
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.bottomBarSafePadding
import com.aliasparty.game.ui.theme.rememberAdaptiveMetrics
import com.aliasparty.game.ui.theme.teamColor
import com.aliasparty.game.ui.theme.topBarSafePadding

@Composable
fun MatchSetupScreen(
    uiState: GameUiState,
    onBack: () -> Unit,
    onAddTeam: () -> Unit,
    onUpdateTeamName: (Int, String) -> Unit,
    onRemoveTeam: (Int) -> Unit,
    onToggleCategory: (String) -> Unit,
    onSelectAllCategories: () -> Unit,
    onClearCategories: () -> Unit,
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
                        text = "Настройки матча",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Классика+",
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
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Начать игру",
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
            // Teams card
            SetupSectionCard(
                title = "Участники (${settings.teams.size}/${MatchSettings.MAX_TEAMS})",
                icon = Icons.Rounded.Groups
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
                                        contentDescription = "Удалить участника",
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

            // Multi-select decks
            DeckSelectorSection(
                selectedCategories = settings.selectedCategories,
                categoryWordCounts = uiState.categoryWordCounts,
                onToggleCategory = onToggleCategory,
                onSelectAll = onSelectAllCategories,
                onClearAll = onClearCategories
            )

            // Round parameters
            SetupSectionCard(title = "Параметры раунда") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OptionRow(
                        label = "Длительность раунда",
                        options = MatchSettings.DURATION_OPTIONS,
                        selectedValue = settings.roundDurationSeconds,
                        formatLabel = { "$it сек" },
                        onSelect = onSelectDuration
                    )
                    TargetScoreSelector(
                        selectedValue = settings.targetScore,
                        onSelect = onSelectTargetScore
                    )
                    OptionRow(
                        label = "Штраф за пропуск",
                        options = MatchSettings.SKIP_PENALTY_OPTIONS,
                        selectedValue = settings.skipPenalty,
                        formatLabel = { if (it == 0) "Нет" else "−$it" },
                        onSelect = onSelectSkipPenalty
                    )
                }
            }

            // Feature toggles
            SetupSectionCard(title = "Правила «Классика+»") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FeatureToggleRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Модификаторы раунда",
                        subtitle = "Случайное правило перед каждым раундом",
                        checked = settings.modifiersEnabled,
                        onCheckedChange = onToggleModifiers
                    )
                    FeatureToggleRow(
                        icon = Icons.Rounded.Block,
                        title = "Режим Табу",
                        subtitle = "Показывает 3 запретных слова на карточке",
                        checked = settings.tabooEnabled,
                        onCheckedChange = onToggleTaboo
                    )
                    FeatureToggleRow(
                        icon = Icons.Rounded.Star,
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

            Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SetupSectionCard(
    title: String,
    icon: ImageVector? = null,
    content: @Composable () -> Unit
) {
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
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = AccentPrimaryLight,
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
private fun TargetScoreSelector(
    selectedValue: Int,
    onSelect: (Int) -> Unit
) {
    var rawText by remember { mutableStateOf(selectedValue.toString()) }

    LaunchedEffect(selectedValue) {
        if (rawText.toIntOrNull() != selectedValue) {
            rawText = selectedValue.toString()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Целевые очки для победы",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MatchSettings.TARGET_SCORE_OPTIONS.forEach { option ->
                val selected = option == selectedValue
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) AccentPrimary else PartySurfaceElevated,
                    modifier = Modifier
                        .wrapContentHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(option) }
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
                            text = "$option",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) AccentOnPrimary else TextSecondary
                        )
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = {
                    val next = if (selectedValue > 5) {
                        (selectedValue - 5).coerceAtLeast(MatchSettings.MIN_TARGET_SCORE)
                    } else {
                        (selectedValue - 1).coerceAtLeast(MatchSettings.MIN_TARGET_SCORE)
                    }
                    onSelect(next)
                },
                enabled = selectedValue > MatchSettings.MIN_TARGET_SCORE,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PartySurfaceElevated)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Уменьшить целевые очки",
                    tint = if (selectedValue > MatchSettings.MIN_TARGET_SCORE) TextPrimary else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            OutlinedTextField(
                value = rawText,
                onValueChange = { input ->
                    val filtered = input.filter(Char::isDigit).take(3)
                    rawText = filtered
                    val parsed = filtered.toIntOrNull()
                    if (parsed != null && parsed > 0) {
                        onSelect(parsed.coerceIn(MatchSettings.MIN_TARGET_SCORE, MatchSettings.MAX_TARGET_SCORE))
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                placeholder = {
                    Text(
                        text = "Своё значение (1–500)",
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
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

            IconButton(
                onClick = {
                    val next = (selectedValue + 5).coerceAtMost(MatchSettings.MAX_TARGET_SCORE)
                    onSelect(next)
                },
                enabled = selectedValue < MatchSettings.MAX_TARGET_SCORE,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PartySurfaceElevated)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Увеличить целевые очки",
                    tint = if (selectedValue < MatchSettings.MAX_TARGET_SCORE) TextPrimary else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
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
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val selected = option == selectedValue
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) AccentPrimary else PartySurfaceElevated,
                    modifier = Modifier
                        .wrapContentHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(option) }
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
                            text = formatLabel(option),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) AccentOnPrimary else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PartySurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clip(RoundedCornerShape(16.dp))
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
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (checked) AccentPrimary.copy(alpha = 0.2f) else PartySurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) AccentPrimaryLight else TextMuted,
                    modifier = Modifier.size(20.dp)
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
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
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
}
