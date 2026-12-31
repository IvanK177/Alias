package com.aliasparty.game.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CompareArrows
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.DeckInfo
import com.aliasparty.game.data.model.GameCategories
import com.aliasparty.game.data.model.formatWordsCount
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartyMint
import com.aliasparty.game.ui.theme.PartyOrange
import com.aliasparty.game.ui.theme.PartySky
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.PartySurfaceStroke
import com.aliasparty.game.ui.theme.PartyViolet
import com.aliasparty.game.ui.theme.SkipRed
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.WordCardInk

@Composable
fun DeckSelectorSection(
    selectedCategories: Set<String>,
    categoryWordCounts: Map<String, Int>,
    onToggleCategory: (String) -> Unit,
    onSelectAll: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedWordsTotal = selectedCategories.sumOf { categoryWordCounts[it] ?: 0 }
    val allSelected = selectedCategories.size == GameCategories.ALL.size
    val noneSelected = selectedCategories.isEmpty()

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = PartySurface,
        border = BorderStroke(1.dp, if (noneSelected) SkipRed.copy(alpha = 0.7f) else PartySurfaceStroke),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Style,
                        contentDescription = null,
                        tint = PartyMint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Колоды слов",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (!allSelected) {
                        TextButton(onClick = onSelectAll) {
                            Text(
                                text = "Выбрать все",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = PartyMint
                            )
                        }
                    }
                    if (!noneSelected) {
                        TextButton(onClick = onClearAll) {
                            Text(
                                text = "Сбросить",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // 2-column grid of selectable deck cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GameCategories.DECKS.chunked(2).forEach { rowDecks ->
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
                        if (rowDecks.size == 1) {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Selected words summary bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (noneSelected) {
                    SkipRed.copy(alpha = 0.16f)
                } else {
                    PartyMint.copy(alpha = 0.12f)
                },
                border = BorderStroke(
                    1.dp,
                    if (noneSelected) SkipRed.copy(alpha = 0.5f) else PartyMint.copy(alpha = 0.35f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (noneSelected) {
                            "Выберите хотя бы одну колоду"
                        } else {
                            "Выбрано колод: ${selectedCategories.size} из ${GameCategories.ALL.size}"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = if (noneSelected) SkipRed else TextSecondary
                    )
                    Text(
                        text = "Выбрано слов: $selectedWordsTotal",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        ),
                        color = if (noneSelected) SkipRed else PartyMint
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
    val (accent, icon) = deckVisual(deck.id)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accent.copy(alpha = 0.18f) else PartySurfaceElevated,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else PartySurfaceStroke
        ),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(12.dp),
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
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) accent.copy(alpha = 0.25f) else PartySurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) accent else TextMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (selected) accent else PartySurface),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Выбрано",
                                tint = WordCardInk,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Text(
                    text = deck.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp
                    ),
                    color = if (selected) TextPrimary else TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = deck.description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    ),
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = if (selected) accent.copy(alpha = 0.24f) else PartySurface,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = formatWordsCount(wordCount),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (selected) accent else TextSecondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

private fun deckVisual(deckId: String): Pair<Color, ImageVector> = when (deckId) {
    GameCategories.LIFE -> PartyMint to Icons.Rounded.Home
    GameCategories.CINEMA_MUSIC -> PartyCoral to Icons.Rounded.Movie
    GameCategories.INTERNET_GAMES -> PartySky to Icons.Rounded.SportsEsports
    GameCategories.GENERATION_GAP -> PartyGold to Icons.Rounded.CompareArrows
    GameCategories.HARDCORE -> PartyViolet to Icons.Rounded.Psychology
    GameCategories.TRAVEL_FUN -> PartyOrange to Icons.Rounded.FlightTakeoff
    else -> PartyMint to Icons.Rounded.Style
}
