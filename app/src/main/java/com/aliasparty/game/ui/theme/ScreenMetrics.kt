package com.aliasparty.game.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class AdaptiveMetrics(
    val screenWidthDp: Int,
    val screenHeightDp: Int,
    val isCompactWidth: Boolean,
    val isVeryNarrowWidth: Boolean,
    val isCompactHeight: Boolean,
    val horizontalPadding: Dp,
    val sectionSpacing: Dp,
    val cardPadding: Dp,
    val buttonHeight: Dp,
    val maxContentWidth: Dp = 560.dp
)

@Composable
fun rememberAdaptiveMetrics(): AdaptiveMetrics {
    val configuration = LocalConfiguration.current
    val widthDp = configuration.screenWidthDp
    val heightDp = configuration.screenHeightDp
    return remember(widthDp, heightDp) {
        val isCompactWidth = widthDp < 360
        val isVeryNarrowWidth = widthDp < 340
        val isCompactHeight = heightDp < 700
        AdaptiveMetrics(
            screenWidthDp = widthDp,
            screenHeightDp = heightDp,
            isCompactWidth = isCompactWidth,
            isVeryNarrowWidth = isVeryNarrowWidth,
            isCompactHeight = isCompactHeight,
            horizontalPadding = if (isCompactWidth) 14.dp else 20.dp,
            sectionSpacing = if (isCompactHeight) 10.dp else 14.dp,
            cardPadding = if (isCompactWidth || isCompactHeight) 14.dp else 18.dp,
            buttonHeight = if (isCompactHeight) 50.dp else 56.dp
        )
    }
}

@Composable
fun AdaptiveScreenContent(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 560.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = maxWidth),
            content = content
        )
    }
}

@Composable
fun Modifier.topBarSafePadding(): Modifier = this.windowInsetsPadding(
    WindowInsets.statusBars
        .union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
)

@Composable
fun Modifier.bottomBarSafePadding(includeIme: Boolean = false): Modifier {
    val navModifier = this.windowInsetsPadding(
        WindowInsets.navigationBars
            .union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
    )
    return if (includeIme) navModifier.imePadding() else navModifier
}
