package com.aliasparty.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { deckSize = it },
        contentAlignment = Alignment.Center
    ) {
        val dragProgressState = remember { mutableStateOf(0f) }

        if (nextWord != null) {
            val scale = 0.94f + 0.06f * dragProgressState.value.coerceIn(0f, 1f)
            val translateY = with(density) { (12.dp.toPx()) * (1f - dragProgressState.value.coerceIn(0f, 1f)) }
            WordCardFace(
                word = nextWord,
                showTaboo = showTaboo,
                showVariablePoints = showVariablePoints,
                cardColor = WordCardBack,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationY = translateY
                        alpha = 0.65f + 0.35f * dragProgressState.value.coerceIn(0f, 1f)
                    }
            )
        }

        androidx.compose.runtime.key(currentWord.id) {
            val scope = rememberCoroutineScope()
            val offsetY = remember { Animatable(0f) }
            val offsetX = remember { Animatable(0f) }
            val rotation = remember { Animatable(0f) }
            val isCommitting = remember { mutableStateOf(false) }

            val thresholdPx = with(density) { 110.dp.toPx() }
            val flingDistance = (deckSize.height.takeIf { it > 0 } ?: 1200) * 1.45f

            val progress = (abs(offsetY.value) / thresholdPx).coerceIn(0f, 1f)
            LaunchedEffect(progress) {
                dragProgressState.value = progress
            }

            fun commitAnimated(outcome: WordOutcome) {
                if (isCommitting.value) return
                isCommitting.value = true
                haptics.performHapticFeedback(
                    if (outcome == WordOutcome.GUESSED) {
                        HapticFeedbackType.LongPress
                    } else {
                        HapticFeedbackType.TextHandleMove
                    }
                )
                val targetY = if (outcome == WordOutcome.GUESSED) -flingDistance else flingDistance
                val targetRot = if (outcome == WordOutcome.GUESSED) -7f else 7f
                scope.launch {
                    launch { offsetY.animateTo(targetY, tween(durationMillis = 220)) }
                    launch { rotation.animateTo(targetRot, tween(durationMillis = 220)) }
                    kotlinx.coroutines.delay(200)
                    dragProgressState.value = 0f
                    currentOnCommit(outcome)
                }
            }

            LaunchedEffect(trigger, currentWord.id) {
                trigger.onProgrammaticSwipe = { outcome -> commitAnimated(outcome) }
            }

            val swipeAlpha = (abs(offsetY.value) / (thresholdPx * 0.9f)).coerceIn(0f, 1f)
            val isDraggingUp = offsetY.value < -12f
            val isDraggingDown = offsetY.value > 12f
            val overlayColor = when {
                isDraggingUp -> GuessedGreen
                isDraggingDown -> SkipRed
                else -> Color.Transparent
            }
            val stampTextColor = if (isDraggingUp) OnGuessedGreen else Color.White

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = offsetX.value
                        translationY = offsetY.value
                        rotationZ = rotation.value
                    }
                    .pointerInput(currentWord.id) {
                        detectDragGestures(
                            onDragEnd = {
                                if (isCommitting.value) return@detectDragGestures
                                when {
                                    offsetY.value <= -thresholdPx -> commitAnimated(WordOutcome.GUESSED)
                                    offsetY.value >= thresholdPx -> commitAnimated(WordOutcome.SKIPPED)
                                    else -> scope.launch {
                                        launch {
                                            offsetY.animateTo(
                                                0f,
                                                spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMedium
                                                )
                                            )
                                        }
                                        launch {
                                            offsetX.animateTo(
                                                0f,
                                                spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMedium
                                                )
                                            )
                                        }
                                        launch {
                                            rotation.animateTo(
                                                0f,
                                                spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMedium
                                                )
                                            )
                                        }
                                    }
                                }
                            },
                            onDragCancel = {
                                if (isCommitting.value) return@detectDragGestures
                                scope.launch {
                                    launch { offsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium)) }
                                    launch { offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium)) }
                                    launch { rotation.animateTo(0f, spring(stiffness = Spring.StiffnessMedium)) }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                if (isCommitting.value) return@detectDragGestures
                                change.consume()
                                scope.launch {
                                    val newX = offsetX.value + dragAmount.x * 0.25f
                                    val newY = offsetY.value + dragAmount.y
                                    offsetX.snapTo(newX)
                                    offsetY.snapTo(newY)
                                    rotation.snapTo((newX / 32f).coerceIn(-9f, 9f))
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

                // Functional drag state overlay
                if (isDraggingUp || isDraggingDown) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(overlayColor.copy(alpha = 0.16f * swipeAlpha))
                            .border(
                                width = 3.dp,
                                color = overlayColor.copy(alpha = 0.9f * swipeAlpha),
                                shape = RoundedCornerShape(24.dp)
                            ),
                        contentAlignment = if (isDraggingUp) Alignment.BottomCenter else Alignment.TopCenter
                    ) {
                        Surface(
                            color = overlayColor,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .padding(24.dp)
                                .alpha(swipeAlpha)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDraggingUp) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Rounded.Close
                                    },
                                    contentDescription = null,
                                    tint = stampTextColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isDraggingUp) "УГАДАНО" else "ПРОПУСК",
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
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 20.dp),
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

            // Center main word with smart sizing for long Russian words
            val longestToken = word.word.split(" ").maxOfOrNull { it.length } ?: word.word.length
            val wordFontSize = when {
                longestToken >= 15 || word.word.length >= 20 -> 26.sp
                longestToken >= 12 || word.word.length >= 16 -> 30.sp
                longestToken >= 9 -> 34.sp
                else -> 38.sp
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 16.dp),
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
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = WordCardInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
