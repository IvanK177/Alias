package com.aliasparty.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.WordItem
import com.aliasparty.game.data.model.WordOutcome
import com.aliasparty.game.data.model.formatPoints
import com.aliasparty.game.ui.theme.GuessedGreen
import com.aliasparty.game.ui.theme.OnGuessedGreen
import com.aliasparty.game.ui.theme.SkipRed
import com.aliasparty.game.ui.theme.WordCardBack
import com.aliasparty.game.ui.theme.WordCardInk
import com.aliasparty.game.ui.theme.WordCardMutedInk
import com.aliasparty.game.ui.theme.WordCardWhite
import com.aliasparty.game.ui.theme.pointsBadgeColor
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

class SwipeCardTrigger {
    internal var onProgrammaticSwipe: ((WordOutcome) -> Unit)? = null

    fun trigger(outcome: WordOutcome) {
        onProgrammaticSwipe?.invoke(outcome)
    }
}

@Composable
fun rememberSwipeCardTrigger(): SwipeCardTrigger = remember { SwipeCardTrigger() }

@Composable
fun SwipeableWordDeck(
    currentWord: WordItem,
    nextWord: WordItem?,
    showTaboo: Boolean,
    showVariablePoints: Boolean,
    onCommit: (WordOutcome) -> Unit,
    trigger: SwipeCardTrigger,
    modifier: Modifier = Modifier
) {
    val currentOnCommit by rememberUpdatedState(onCommit)
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    var deckSize by remember { mutableStateOf(IntSize(1, 1)) }

    val thresholdPx = with(density) { 88.dp.toPx() }
    val deadzonePx = with(density) { 10.dp.toPx() }
    val minFlickDistancePx = with(density) { 24.dp.toPx() }
    val velocityThresholdPx = with(density) { 450.dp.toPx() }
    val backCardOffsetPx = with(density) { 12.dp.toPx() }

    val offsetX = remember(currentWord.id) { Animatable(0f) }
    val offsetY = remember(currentWord.id) { Animatable(0f) }
    val rotation = remember(currentWord.id) { Animatable(0f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { deckSize = it },
        contentAlignment = Alignment.Center
    ) {
        if (nextWord != null) {
            WordCardFace(
                word = nextWord,
                showTaboo = showTaboo,
                showVariablePoints = showVariablePoints,
                cardColor = WordCardBack,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val progress = (abs(offsetY.value) / thresholdPx).coerceIn(0f, 1f)
                        val scale = 0.94f + 0.06f * progress
                        scaleX = scale
                        scaleY = scale
                        translationY = backCardOffsetPx * (1f - progress)
                        alpha = 0.65f + 0.35f * progress
                    }
            )
        }

        androidx.compose.runtime.key(currentWord.id) {
            val scope = rememberCoroutineScope()
            var snapBackJob by remember { mutableStateOf<Job?>(null) }
            var commitJob by remember { mutableStateOf<Job?>(null) }
            var pendingOutcome by remember { mutableStateOf<WordOutcome?>(null) }
            var hasCommitted by remember { mutableStateOf(false) }

            val flingDistance = (deckSize.height.takeIf { it > 0 } ?: 1200) * 1.25f

            fun finishCommitOnce(outcome: WordOutcome) {
                if (hasCommitted) return
                hasCommitted = true
                currentOnCommit(outcome)
            }

            fun commitAnimated(outcome: WordOutcome) {
                val activePending = pendingOutcome
                if (activePending != null) {
                    commitJob?.cancel()
                    finishCommitOnce(activePending)
                    return
                }
                pendingOutcome = outcome
                snapBackJob?.cancel()
                haptics.performHapticFeedback(
                    if (outcome == WordOutcome.GUESSED) {
                        HapticFeedbackType.LongPress
                    } else {
                        HapticFeedbackType.TextHandleMove
                    }
                )
                val targetY = if (outcome == WordOutcome.GUESSED) -flingDistance else flingDistance
                val targetRot = if (outcome == WordOutcome.GUESSED) -6f else 6f
                commitJob = scope.launch {
                    val yAnim = launch {
                        offsetY.animateTo(
                            targetValue = targetY,
                            animationSpec = tween(durationMillis = 115, easing = FastOutLinearInEasing)
                        )
                    }
                    launch {
                        rotation.animateTo(
                            targetValue = targetRot,
                            animationSpec = tween(durationMillis = 115, easing = FastOutLinearInEasing)
                        )
                    }
                    yAnim.join()
                    finishCommitOnce(outcome)
                }
            }

            fun springBack() {
                snapBackJob?.cancel()
                snapBackJob = scope.launch {
                    val spec = spring<Float>(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessHigh
                    )
                    launch { offsetY.animateTo(0f, spec) }
                    launch { offsetX.animateTo(0f, spec) }
                    launch { rotation.animateTo(0f, spec) }
                }
            }

            LaunchedEffect(trigger, currentWord.id) {
                trigger.onProgrammaticSwipe = { outcome -> commitAnimated(outcome) }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = offsetX.value
                        translationY = offsetY.value
                        rotationZ = rotation.value
                    }
                    .pointerInput(currentWord.id) {
                        val velocityTracker = VelocityTracker()
                        detectDragGestures(
                            onDragStart = {
                                if (pendingOutcome != null) return@detectDragGestures
                                snapBackJob?.cancel()
                                velocityTracker.resetTracking()
                            },
                            onDragEnd = {
                                if (pendingOutcome != null) return@detectDragGestures
                                val velocityY = velocityTracker.calculateVelocity().y
                                when {
                                    offsetY.value <= -thresholdPx ||
                                        (velocityY <= -velocityThresholdPx && offsetY.value < -minFlickDistancePx) ->
                                        commitAnimated(WordOutcome.GUESSED)
                                    offsetY.value >= thresholdPx ||
                                        (velocityY >= velocityThresholdPx && offsetY.value > minFlickDistancePx) ->
                                        commitAnimated(WordOutcome.SKIPPED)
                                    else -> springBack()
                                }
                            },
                            onDragCancel = {
                                if (pendingOutcome == null) {
                                    springBack()
                                }
                            },
                            onDrag = { change, dragAmount ->
                                if (pendingOutcome != null) return@detectDragGestures
                                change.consume()
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                val newX = offsetX.value + dragAmount.x * 0.22f
                                val newY = offsetY.value + dragAmount.y
                                scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                    offsetX.snapTo(newX)
                                    offsetY.snapTo(newY)
                                    rotation.snapTo((newX / 34f).coerceIn(-8f, 8f))
                                }
                            }
                        )
                    }
            ) {
                WordCardFace(
                    word = currentWord,
                    showTaboo = showTaboo,
                    showVariablePoints = showVariablePoints,
                    cardColor = WordCardWhite,
                    modifier = Modifier.fillMaxSize()
                )

                // Always-composed draw-phase overlays to avoid mid-drag layout passes
                SwipeStampOverlay(
                    isGuessed = true,
                    alphaProvider = {
                        ((-offsetY.value - deadzonePx) / (thresholdPx * 0.85f)).coerceIn(0f, 1f)
                    }
                )
                SwipeStampOverlay(
                    isGuessed = false,
                    alphaProvider = {
                        ((offsetY.value - deadzonePx) / (thresholdPx * 0.85f)).coerceIn(0f, 1f)
                    }
                )
            }
        }
    }
}

@Composable
private fun SwipeStampOverlay(
    isGuessed: Boolean,
    alphaProvider: () -> Float
) {
    val overlayColor = if (isGuessed) GuessedGreen else SkipRed
    val stampTextColor = if (isGuessed) OnGuessedGreen else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = alphaProvider() }
            .clip(RoundedCornerShape(24.dp))
            .background(overlayColor.copy(alpha = 0.16f))
            .border(
                width = 3.dp,
                color = overlayColor.copy(alpha = 0.9f),
                shape = RoundedCornerShape(24.dp)
            ),
        contentAlignment = if (isGuessed) Alignment.BottomCenter else Alignment.TopCenter
    ) {
        Surface(
            color = overlayColor,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = if (isGuessed) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.Close
                    },
                    contentDescription = null,
                    tint = stampTextColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isGuessed) "УГАДАНО" else "ПРОПУСК",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    ),
                    color = stampTextColor
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordCardFace(
    word: WordItem,
    showTaboo: Boolean,
    showVariablePoints: Boolean,
    cardColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        shadowElevation = 0.dp
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isCompactCard = maxHeight < 300.dp || maxWidth < 290.dp
            val cardPadH = if (isCompactCard) 14.dp else 20.dp
            val cardPadV = if (isCompactCard) 14.dp else 20.dp
            val wordScaleAdjust = if (isCompactCard) -5f else 0f
            val tabooChipFont = if (isCompactCard) 12.sp else 13.sp
            val tabooPad = if (isCompactCard) 10.dp else 14.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = cardPadH, vertical = cardPadV),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top badges: category + optional points value
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEFEFF4),
                        modifier = Modifier.wrapContentHeight()
                    ) {
                        Text(
                            text = word.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = WordCardMutedInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    if (showVariablePoints) {
                        val badgeColor = pointsBadgeColor(word.points)
                        val badgeInk = if (word.points == 2) WordCardInk else Color.White
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = badgeColor,
                            modifier = Modifier.wrapContentHeight()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = badgeInk,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = formatPoints(word.points),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = badgeInk
                                )
                            }
                        }
                    }
                }

                // Center main word with smart sizing for long Russian words and compact screens
                val wordFontSize = remember(word.word, wordScaleAdjust) {
                    val longestToken = word.word.split(" ").maxOfOrNull { it.length } ?: word.word.length
                    val base = when {
                        longestToken >= 15 || word.word.length >= 20 -> 26f
                        longestToken >= 12 || word.word.length >= 16 -> 30f
                        longestToken >= 9 -> 34f
                        else -> 38f
                    }
                    (base + wordScaleAdjust).coerceAtLeast(20f).sp
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = if (isCompactCard) 8.dp else 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = word.word,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = wordFontSize,
                            lineHeight = (wordFontSize.value + 6f).sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = WordCardInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                    )
                }

                // Bottom optional Taboo section (flat, no borders, wraps naturally)
                if (showTaboo) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFFFF1F2))
                            .padding(horizontal = tabooPad, vertical = tabooPad),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (isCompactCard) 6.dp else 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Block,
                                contentDescription = null,
                                tint = SkipRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "НЕЛЬЗЯ ГОВОРИТЬ",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                ),
                                color = SkipRed
                            )
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            word.taboo.forEach { forbidden ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White,
                                    modifier = Modifier.wrapContentHeight()
                                ) {
                                    Text(
                                        text = forbidden,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = tabooChipFont,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = WordCardInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(
                                            horizontal = if (isCompactCard) 9.dp else 12.dp,
                                            vertical = if (isCompactCard) 4.dp else 6.dp
                                        )
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(if (isCompactCard) 4.dp else 8.dp))
                }
            }
        }
    }
}
