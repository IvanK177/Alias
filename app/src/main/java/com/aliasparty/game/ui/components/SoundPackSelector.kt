package com.aliasparty.game.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.SoundPack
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SoundPackCard(
    selectedPack: SoundPack,
    onSelectPack: (SoundPack) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = PartySurface,
        border = BorderStroke(1.dp, PartySurfaceStroke),
        modifier = modifier.fillMaxWidth()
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
                    tint = soundPackAccent(selectedPack),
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
                    val accent = soundPackAccent(pack)
                    val contentColor = if (pack == SoundPack.MUTE) Color.White else WordCardInk
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) accent else PartySurfaceElevated,
                        border = BorderStroke(1.dp, if (selected) accent else PartySurfaceStroke),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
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
                                tint = if (selected) contentColor else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = pack.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                ),
                                color = if (selected) contentColor else TextSecondary
                            )
                        }
                    }
                }
            }

            Text(
                text = selectedPack.subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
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
    val accent = soundPackAccent(selectedPack)
    Surface(
        shape = RoundedCornerShape(50),
        color = PartySurface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        modifier = modifier
            .clip(RoundedCornerShape(50))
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
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = selectedPack.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )
        }
    }
}

private fun soundPackIcon(pack: SoundPack): ImageVector = when (pack) {
    SoundPack.CLASSIC -> Icons.AutoMirrored.Rounded.VolumeUp
    SoundPack.MEMES -> Icons.Rounded.MusicNote
    SoundPack.MUTE -> Icons.AutoMirrored.Rounded.VolumeOff
}

private fun soundPackAccent(pack: SoundPack): Color = when (pack) {
    SoundPack.CLASSIC -> PartyMint
    SoundPack.MEMES -> PartyGold
    SoundPack.MUTE -> PartyViolet
}
