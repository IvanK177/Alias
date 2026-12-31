package com.aliasparty.game.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aliasparty.game.audio.ClipAudioPlayer
import com.aliasparty.game.audio.shareAudioClip
import com.aliasparty.game.audio.trimAudioClip
import com.aliasparty.game.data.model.GoldenMoment
import com.aliasparty.game.data.model.GoldenMomentType
import com.aliasparty.game.data.model.formatSecondsDecimal
import com.aliasparty.game.data.model.formatTimestampMmSs
import com.aliasparty.game.ui.theme.AccentOnPrimary
import com.aliasparty.game.ui.theme.AccentPrimary
import com.aliasparty.game.ui.theme.AccentPrimaryLight
import com.aliasparty.game.ui.theme.AdaptiveScreenContent
import com.aliasparty.game.ui.theme.PartyBackground
import com.aliasparty.game.ui.theme.PartyCoral
import com.aliasparty.game.ui.theme.PartyGold
import com.aliasparty.game.ui.theme.PartySurface
import com.aliasparty.game.ui.theme.PartySurfaceElevated
import com.aliasparty.game.ui.theme.PartySurfaceStroke
import com.aliasparty.game.ui.theme.TextMuted
import com.aliasparty.game.ui.theme.TextPrimary
import com.aliasparty.game.ui.theme.TextSecondary
import com.aliasparty.game.ui.theme.rememberAdaptiveMetrics
import com.aliasparty.game.ui.theme.topBarSafePadding
import kotlinx.coroutines.launch

@Composable
fun GoldenMomentsScreen(
    title: String,
    moments: List<GoldenMoment>,
    onUpdateTrimRange: (String, Long, Long) -> Unit,
    onBack: () -> Unit
) {
    val metrics = rememberAdaptiveMetrics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val player = remember { ClipAudioPlayer() }
    val playingMomentId by player.playingMomentId.collectAsStateWithLifecycle()
    val currentPosMillis by player.currentPositionMillis.collectAsStateWithLifecycle()
    var exportingMomentId by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            player.release()
        }
    }

    Scaffold(
        containerColor = PartyBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .topBarSafePadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    player.stop()
                    onBack()
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Назад",
                        tint = TextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Подрежьте фрагмент и отправьте друзьям",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }
        }
    ) { innerPadding ->
        AdaptiveScreenContent(modifier = Modifier.padding(innerPadding)) {
            if (moments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Пока нет записанных моментов",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Включите «Запись золотых моментов» в настройках перед раундом.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = metrics.horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { Spacer(modifier = Modifier.height(2.dp)) }

                items(items = moments, key = { it.id }) { moment ->
                    GoldenMomentCard(
                        moment = moment,
                        isPlaying = playingMomentId == moment.id,
                        currentPositionMillis = if (playingMomentId == moment.id) currentPosMillis else moment.trimStartMillis,
                        isExporting = exportingMomentId == moment.id,
                        onTogglePlay = {
                            player.togglePlay(
                                momentId = moment.id,
                                filePath = moment.audioFilePath,
                                startMillis = moment.trimStartMillis,
                                endMillis = moment.trimEndMillis,
                                scope = scope
                            )
                        },
                        onTrimChange = { start, end ->
                            if (playingMomentId == moment.id) {
                                player.stop()
                            }
                            onUpdateTrimRange(moment.id, start, end)
                        },
                        onShareClip = {
                            player.stop()
                            exportingMomentId = moment.id
                            scope.launch {
                                val result = trimAudioClip(
                                    context = context,
                                    sourcePath = moment.audioFilePath,
                                    startMillis = moment.trimStartMillis,
                                    endMillis = moment.trimEndMillis,
                                    filePrefix = moment.id
                                )
                                exportingMomentId = null
                                result
                                    .onSuccess { clipFile ->
                                        runCatching {
                                            shareAudioClip(context, clipFile, moment.title)
                                        }.onFailure {
                                            snackbarHostState.showSnackbar("Не удалось открыть меню отправки")
                                        }
                                    }
                                    .onFailure { error ->
                                        snackbarHostState.showSnackbar(
                                            error.message ?: "Ошибка при сохранении клипа"
                                        )
                                    }
                            }
                        }
                    )
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
        }
    }
}

@Composable
private fun GoldenMomentCard(
    moment: GoldenMoment,
    isPlaying: Boolean,
    currentPositionMillis: Long,
    isExporting: Boolean,
    onTogglePlay: () -> Unit,
    onTrimChange: (Long, Long) -> Unit,
    onShareClip: () -> Unit
) {
    val (accent, icon) = when (moment.type) {
        GoldenMomentType.LAUGH_PEAK -> PartyGold to Icons.Rounded.AutoAwesome
        GoldenMomentType.LONGEST_WORD -> AccentPrimaryLight to Icons.Rounded.Timer
        GoldenMomentType.FINAL_PANIC -> PartyCoral to Icons.Rounded.Whatshot
    }

    val maxDuration = moment.recordingDurationMillis.coerceAtLeast(1_000L)
    val startMs = moment.trimStartMillis.coerceIn(0L, (maxDuration - 1_000L).coerceAtLeast(0L))
    val endMs = moment.trimEndMillis.coerceIn(startMs + 1_000L, maxDuration)
    val clipDurationMs = (endMs - startMs).coerceAtLeast(1_000L)

    val rawProgress = if (isPlaying) {
        ((currentPositionMillis - startMs).toFloat() / clipDurationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val progress by animateFloatAsState(targetValue = rawProgress, label = "clipProgress")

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
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = moment.type.label.uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                    Text(
                        text = moment.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = moment.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }

            // Flat mini-player
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PartySurfaceElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AccentPrimary)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Пауза" else "Воспроизвести",
                            tint = AccentOnPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            color = AccentPrimary,
                            trackColor = PartySurfaceStroke,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${formatTimestampMmSs(startMs)} – ${formatTimestampMmSs(endMs)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = formatSecondsDecimal(clipDurationMs),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = AccentPrimaryLight
                            )
                        }
                    }
                }
            }

            // Trim RangeSlider
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCut,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Обрезать фрагмент (запись ${formatTimestampMmSs(maxDuration)})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
                RangeSlider(
                    value = startMs.toFloat()..endMs.toFloat(),
                    onValueChange = { range ->
                        val newStart = range.start.toLong()
                        val newEnd = range.endInclusive.toLong()
                        if (newEnd - newStart >= 1_000L) {
                            onTrimChange(newStart, newEnd)
                        }
                    },
                    valueRange = 0f..maxDuration.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = AccentPrimary,
                        activeTrackColor = AccentPrimary,
                        inactiveTrackColor = PartySurfaceStroke
                    )
                )
            }

            // Share / Save button (56.dp height, 16.dp radius)
            Button(
                onClick = onShareClip,
                enabled = !isExporting,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentPrimary,
                    contentColor = AccentOnPrimary,
                    disabledContainerColor = PartySurfaceElevated,
                    disabledContentColor = TextMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (isExporting) {
                    CircularProgressIndicator(
                        color = AccentOnPrimary,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = "Нарезаем клип...",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Поделиться / Сохранить клип",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
