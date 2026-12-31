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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.GameCategories
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.SoundPack
import com.aliasparty.game.data.model.formatMatchesCount
import com.aliasparty.game.ui.components.SoundPackBadge
import com.aliasparty.game.ui.theme.AccentOnPrimary
import com.aliasparty.game.ui.theme.AccentPrimary
import com.aliasparty.game.ui.theme.AccentPrimaryLight
import com.aliasparty.game.ui.theme.AdaptiveScreenContent
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.SkipRed
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.rememberAdaptiveMetrics

@Composable
fun HomeScreen(
    uiState: GameUiState,
    onClassicSelected: () -> Unit,
    onHotPotatoSelected: () -> Unit,
    onOpenHistory: () -> Unit,
    onSelectSoundPack: (SoundPack) -> Unit
) {
    val metrics = rememberAdaptiveMetrics()
    var showRulesDialog by remember { mutableStateOf(false) }

    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = PartySurface,
            title = {
                Text(
                    text = "Как играть",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RulesParagraph(
                        title = "Управление",
                        body = "Свайп вверх — слово угадано. Свайп вниз — пропуск. Можно нажимать и кнопки снизу."
                    )
                    RulesParagraph(
                        title = "Классика+",
                        body = "Команды объясняют слова на время до целевого счёта. Можно включить Табу, цену слов 1–3 и модификаторы раунда."
                    )
                    RulesParagraph(
                        title = "Горячая картошка",
                        body = "Скрытый таймер от 30 до 90 секунд. Угадал слово — передай телефон следующему участнику по кругу."
                    )
                    RulesParagraph(
                        title = "Золотые моменты",
                        body = "Включите запись в настройках, чтобы поймать смех, самое долгое слово и финал раунда и поделиться клипом."
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showRulesDialog = false },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentPrimary,
                        contentColor = AccentOnPrimary
                    )
                ) {
                    Text(
                        text = "Понятно",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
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
                    .padding(horizontal = metrics.horizontalPadding, vertical = if (metrics.isCompactHeight) 14.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(metrics.sectionSpacing)
            ) {
                if (!metrics.isCompactHeight) {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // Compact header: logo + title + help '?' + sound pack badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (metrics.isCompactWidth) 8.dp else 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (metrics.isCompactWidth) 38.dp else 42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AccentPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Style,
                            contentDescription = null,
                            tint = AccentOnPrimary,
                            modifier = Modifier.size(if (metrics.isCompactWidth) 20.dp else 24.dp)
                        )
                    }

                    Text(
                        text = "Алиас+",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = if (metrics.isCompactWidth) 21.sp else 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.2.sp
                        ),
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { showRulesDialog = true },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PartySurface)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "Как играть",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    SoundPackBadge(
                        selectedPack = uiState.settings.soundPack,
                        onSelectPack = onSelectSoundPack
                    )
                }

                // Quiet offline stats subtitle
                if (uiState.isDataLoaded) {
                    Text(
                        text = "${uiState.totalWordsCount} слов • ${GameCategories.ALL.size} колод • ${uiState.totalModifiersCount} правил • офлайн",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                } else if (uiState.dataError != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SkipRed.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Ошибка загрузки базы: ${uiState.dataError}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SkipRed,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                if (!metrics.isCompactHeight) {
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Text(
                    text = "Режимы игры",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextSecondary
                )

                // Active mode: Классика+ (timer icon so it doesn't duplicate app logo)
                ModeCard(
                    icon = Icons.Rounded.Timer,
                    iconContainerColor = AccentPrimary,
                    iconTint = AccentOnPrimary,
                    title = "Классика+",
                    description = "Команды или игроки, таймер, свайпы карточек, режим «Табу», цена слов и случайные правила раунда.",
                    tags = listOf("Табу", "Модификаторы", "1–3 балла"),
                    enabled = uiState.isDataLoaded,
                    cardPadding = metrics.cardPadding,
                    onClick = onClassicSelected
                )

                // Active mode: Горячая картошка
                ModeCard(
                    icon = Icons.Rounded.Whatshot,
                    iconContainerColor = PartyCoral,
                    iconTint = Color.White,
                    title = "Горячая картошка",
                    description = "Скрытый таймер от 30 до 90 секунд. Объясняй слово и передавай телефон дальше по кругу.",
                    tags = listOf("Скрытый таймер", "30–90 сек", "По кругу"),
                    enabled = uiState.isDataLoaded,
                    cardPadding = metrics.cardPadding,
                    onClick = onHotPotatoSelected
                )

                // Compact Match History entry card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PartySurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenHistory)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = metrics.cardPadding, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PartySurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = AccentPrimaryLight,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "История игр",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = if (uiState.matchHistory.isEmpty()) {
                                    "Результаты и номинации матчей"
                                } else {
                                    formatMatchesCount(uiState.matchHistory.size)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Открыть историю игр",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun RulesParagraph(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModeCard(
    icon: ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    title: String,
    description: String,
    tags: List<String>,
    enabled: Boolean,
    cardPadding: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PartySurface,
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Выбрать режим",
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PartySurfaceElevated,
                        modifier = Modifier.wrapContentHeight()
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
