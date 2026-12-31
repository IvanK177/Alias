package com.aliasparty.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.DeckInfo
import com.aliasparty.game.data.model.GameCategories
import com.aliasparty.game.data.model.formatWordsCount
import com.aliasparty.game.ui.theme.AccentOnPrimary
import com.aliasparty.game.ui.theme.AccentPrimary
import com.aliasparty.game.ui.theme.AccentPrimaryLight
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartySky
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.PartyViolet
import com.aliasparty.game.ui.theme.SkipRed
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.rememberAdaptiveMetrics

@Composable
fun DeckSelectorSection(
    selectedCategories: Set<String>,
    categoryWordCounts: Map<String, Int>,
    onToggleCategory: (String) -> Unit,
    onSelectAll: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val metrics = rememberAdaptiveMetrics()
    val selectedWordsTotal = selectedCategories.sumOf { categoryWordCounts[it] ?: 0 }
    val allSelected = selectedCategories.size == GameCategories.ALL.size
    val noneSelected = selectedCategories.isEmpty()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PartySurface,
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        Column(
            modifier = Modifier.padding(metrics.cardPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + quick select all / clear buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Style,
                        contentDescription = null,
                        tint = AccentPrimaryLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Колоды слов",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    if (!allSelected) {
                        TextButton(onClick = onSelectAll) {
                            Text(
                                text = "Все",
                                style = MaterialTheme.typography.labelLarge,
                                color = AccentPrimaryLight
                            )
                        }
                    }
                    if (!noneSelected) {
                        TextButton(onClick = onClearAll) {
                            Text(
                                text = "Сбросить",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Adaptive grid: 1 column on very narrow phones (< 340dp), 2 columns otherwise
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val columns = if (metrics.isVeryNarrowWidth) 1 else 2
                GameCategories.DECKS.chunked(columns).forEach { rowDecks ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowDecks.forEach { deck ->
                            val selected = deck.id in selectedCategories
                            val count = categoryWordCounts[deck.id] ?: 0
                            DeckCard(
                                deck = deck,
                                wordCount = count,
                                selected = selected,
                                onClick = { onToggleCategory(deck.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        if (columns == 2 && rowDecks.size == 1) {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Selected words summary bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (noneSelected) {
                    SkipRed.copy(alpha = 0.14f)
                } else {
                    PartySurfaceElevated
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (noneSelected) {
                            "Выберите хотя бы одну колоду"
                        } else {
                            "Колод: ${selectedCategories.size} из ${GameCategories.ALL.size}"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = if (noneSelected) SkipRed else TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Выбрано слов: $selectedWordsTotal",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (noneSelected) SkipRed else AccentPrimaryLight
                    )
                }
            }
        }
    }
}

@Composable
private fun DeckCard(
    deck: DeckInfo,
    wordCount: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconColor = deckIconColor(deck.id)
    val icon = deckIcon(deck.id)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) AccentPrimary.copy(alpha = 0.20f) else PartySurfaceElevated,
        modifier = modifier
            .wrapContentHeight()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) iconColor.copy(alpha = 0.22f) else PartySurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) iconColor else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(AccentPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Выбрано",
                                tint = AccentOnPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Text(
                    text = deck.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp
                    ),
                    color = if (selected) TextPrimary else TextSecondary
                )
            }

            Text(
                text = formatWordsCount(wordCount),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = if (selected) AccentPrimaryLight else TextMuted,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

private fun deckIconColor(deckId: String): Color = when (deckId) {
    GameCategories.LIFE -> AccentPrimaryLight
    GameCategories.CINEMA_MUSIC -> PartyCoral
    GameCategories.INTERNET_GAMES -> PartySky
    GameCategories.GENERATION_GAP -> PartyGold
    GameCategories.HARDCORE -> PartyViolet
    GameCategories.TRAVEL_FUN -> Color(0xFFFB923C)
    else -> AccentPrimaryLight
}

private fun deckIcon(deckId: String): ImageVector = when (deckId) {
    GameCategories.LIFE -> Icons.Rounded.Home
    GameCategories.CINEMA_MUSIC -> Icons.Rounded.Movie
    GameCategories.INTERNET_GAMES -> Icons.Rounded.SportsEsports
    GameCategories.GENERATION_GAP -> Icons.AutoMirrored.Rounded.CompareArrows
    GameCategories.HARDCORE -> Icons.Rounded.Psychology
    GameCategories.TRAVEL_FUN -> Icons.Rounded.FlightTakeoff
    else -> Icons.Rounded.Style
}
