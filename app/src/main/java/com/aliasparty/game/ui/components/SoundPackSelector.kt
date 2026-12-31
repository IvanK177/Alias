package com.aliasparty.game.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aliasparty.game.data.model.SoundPack
import com.aliasparty.game.ui.theme.AccentOnPrimary
import com.aliasparty.game.ui.theme.AccentPrimary
import com.aliasparty.game.ui.theme.AccentPrimaryLight
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SoundPackCard(
    selectedPack: SoundPack,
    onSelectPack: (SoundPack) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PartySurface,
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = soundPackIcon(selectedPack),
                    contentDescription = null,
                    tint = if (selectedPack == SoundPack.MUTE) TextMuted else AccentPrimaryLight,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Звуковой пакет",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SoundPack.entries.forEach { pack ->
                    val selected = pack == selectedPack
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) AccentPrimary else PartySurfaceElevated,
                        modifier = Modifier
                            .wrapContentHeight()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectPack(pack) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = soundPackIcon(pack),
                                contentDescription = null,
                                tint = if (selected) AccentOnPrimary else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = pack.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) AccentOnPrimary else TextSecondary
                            )
                        }
                    }
                }
            }

            Text(
                text = selectedPack.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }
    }
}

@Composable
fun SoundPackBadge(
    selectedPack: SoundPack,
    onSelectPack: (SoundPack) -> Unit,
    modifier: Modifier = Modifier
) {
    val isMuted = selectedPack == SoundPack.MUTE
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PartySurface,
        modifier = modifier
            .wrapContentHeight()
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                val entries = SoundPack.entries
                val next = entries[(entries.indexOf(selectedPack) + 1) % entries.size]
                onSelectPack(next)
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = soundPackIcon(selectedPack),
                contentDescription = "Сменить звуковой пакет",
                tint = if (isMuted) TextMuted else AccentPrimaryLight,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = selectedPack.label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isMuted) TextSecondary else TextPrimary
            )
        }
    }
}

private fun soundPackIcon(pack: SoundPack): ImageVector = when (pack) {
    SoundPack.CLASSIC -> Icons.AutoMirrored.Rounded.VolumeUp
    SoundPack.MEMES -> Icons.Rounded.MusicNote
    SoundPack.MUTE -> Icons.AutoMirrored.Rounded.VolumeOff
}
