package com.aliasparty.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.GameCategories
import com.aliasparty.game.data.model.GameUiState
import com.aliasparty.game.data.model.SoundPack
import com.aliasparty.game.ui.components.SoundPackBadge
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartyMint
import com.aliasparty.game.ui.theme.PartyOrange
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceStroke
import com.aliasparty.game.ui.theme.PartyViolet
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    uiState: GameUiState,
    onClassicSelected: () -> Unit,
    onHotPotatoSelected: () -> Unit,
    onSelectSoundPack: (SoundPack) -> Unit
) {
    Scaffold(containerColor = PartyBackground) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF211447),
                            PartyBackground,
                            Color(0xFF0E091E)
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            // Decorative background glows
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp)
                    .clip(CircleShape)
                    .background(PartyCoral.copy(alpha = 0.14f))
            )
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .align(Alignment.BottomStart)
                    .clip(CircleShape)
                    .background(PartyMint.copy(alpha = 0.10f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Party Logo Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PartyCoral,
                        shadowElevation = 10.dp,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Style,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "АЛИАС+",
                            style = MaterialTheme.typography.displayLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "ИГРА ДЛЯ ВЕЧЕРИНОК ОФЛАЙН",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                            color = PartyMint
                        )
                    }
                    SoundPackBadge(
                        selectedPack = uiState.settings.soundPack,
                        onSelectPack = onSelectSoundPack
                    )
                }

                // Offline database status pill
                if (uiState.isDataLoaded) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PartySurface.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, PartySurfaceStroke)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = PartyGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${uiState.totalWordsCount} слов • ${GameCategories.ALL.size} колод • ${uiState.totalModifiersCount} правил",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = TextSecondary
                            )
                        }
                    }
                } else if (uiState.dataError != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PartyCoral.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, PartyCoral)
                    ) {
                        Text(
                            text = "Ошибка загрузки базы: ${uiState.dataError}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Выбери режим",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )

                // Active mode: Классика+
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .clickable(enabled = uiState.isDataLoaded, onClick = onClassicSelected)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(PartyCoral, PartyViolet)
                                )
                            )
                            .padding(24.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "ХИТ ВЕЧЕРИНКИ",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Играть в Классику+",
                                        tint = PartyCoral,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(28.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Классика+",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Команды, таймер, свайпы карточек, режим «Табу», разная цена слов и безумные правила раунда.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                FeatureTag("Табу")
                                FeatureTag("Модификаторы")
                                FeatureTag("1–3 балла")
                            }
                        }
                    }
                }

                // Active mode: Горячая картошка
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .clickable(enabled = uiState.isDataLoaded, onClick = onHotPotatoSelected)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(PartyOrange, PartyCoral)
                                )
                            )
                            .padding(24.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.22f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Whatshot,
                                                contentDescription = null,
                                                tint = PartyGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "НОВЫЙ РЕЖИМ",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Играть в Горячую картошку",
                                        tint = PartyOrange,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(28.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Горячая картошка",
                                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 30.sp),
                                    color = Color.White
                                )
                                Text(
                                    text = "Скрытый таймер 30–90 сек! Объясняй слово, жми «Угадано» и скорее передавай телефон по кругу!",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                FeatureTag("Скрытый таймер")
                                FeatureTag("30–90 сек")
                                FeatureTag("По кругу")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Quick rules hint card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PartySurface.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, PartySurfaceStroke)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Как играть",
                                style = MaterialTheme.typography.titleMedium,
                                color = PartyMint
                            )
                            Text(
                                text = "Свайп вверх — слово угадано. Свайп вниз — пропуск. В конце матча смотри номинации и ачивки команд!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureTag(label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.24f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
