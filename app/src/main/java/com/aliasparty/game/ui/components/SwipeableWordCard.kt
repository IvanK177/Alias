package com.aliasparty.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aliasparty.game.data.model.WordItem
import com.aliasparty.game.data.model.WordOutcome
import com.aliasparty.game.data.model.formatPoints
import com.aliasparty.game.ui.theme.GuessedGreen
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
        // Peeking next card behind the active card
        val dragProgressState = remember { mutableStateOf(0f) }

        if (nextWord != null) {
            val scale = 0.93f + 0.07f * dragProgressState.value.coerceIn(0f, 1f)
            val translateY = with(density) { (14.dp.toPx()) * (1f - dragProgressState.value.coerceIn(0f, 1f)) }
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
                        alpha = 0.68f + 0.32f * dragProgressState.value.coerceIn(0f, 1f)
                    }
            )
        }

        // Active card keyed by word.id so every card gets a fresh Animatable state
        androidx.compose.runtime.key(currentWord.id) {
            val scope = rememberCoroutineScope()
            val offsetY = remember { Animatable(0f) }
            val offsetX = remember { Animatable(0f) }
            val rotation = remember { Animatable(0f) }
            val isCommitting = remember { mutableStateOf(false) }

            val thresholdPx = with(density) { 115.dp.toPx() }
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
                val targetRot = if (outcome == WordOutcome.GUESSED) -8f else 8f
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
                                    val newX = (offsetX.value + dragAmount.x * 0.25f)
                                    val newY = (offsetY.value + dragAmount.y)
                                    offsetX.snapTo(newX)
                                    offsetY.snapTo(newY)
                                    rotation.snapTo((newX / 32f).coerceIn(-10f, 10f))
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

                // Color tint + stamp overlay during vertical swipe
                if (isDraggingUp || isDraggingDown) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(32.dp))
                            .background(overlayColor.copy(alpha = 0.22f * swipeAlpha))
                            .border(
                                width = 4.dp,
                                color = overlayColor.copy(alpha = 0.9f * swipeAlpha),
                                shape = RoundedCornerShape(32.dp)
                            ),
                        contentAlignment = if (isDraggingUp) Alignment.BottomCenter else Alignment.TopCenter
                    ) {
                        Surface(
                            color = overlayColor,
                            shape = RoundedCornerShape(50),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .padding(28.dp)
                                .alpha(swipeAlpha)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDraggingUp) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Rounded.Close
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = if (isDraggingUp) "УГАДАНО" else "ПРОПУСК",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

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
        shape = RoundedCornerShape(32.dp),
        color = cardColor,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, Color(0xFFE3DCFA))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top badges: category + optional points value
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFEDE8FA)
                ) {
                    Text(
                        text = word.category,
                        style = MaterialTheme.typography.labelMedium,
                        color = WordCardMutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                if (showVariablePoints) {
                    val badgeColor = pointsBadgeColor(word.points)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeColor
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = formatPoints(word.points),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Center main word
            val wordFontSize = when {
                word.word.length >= 15 -> 30.sp
                word.word.length >= 11 -> 34.sp
                else -> 40.sp
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = word.word,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = wordFontSize,
                        lineHeight = (wordFontSize.value + 6f).sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = WordCardInk,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }

            // Bottom optional Taboo section
            if (showTaboo) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFFFFEEF1))
                        .border(
                            width = 1.5.dp,
                            color = Color(0xFFFFC1CC),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp
                            ),
                            color = SkipRed
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                    ) {
                        word.taboo.forEach { forbidden ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFFFB2C0)),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Text(
                                    text = forbidden,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = WordCardInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
