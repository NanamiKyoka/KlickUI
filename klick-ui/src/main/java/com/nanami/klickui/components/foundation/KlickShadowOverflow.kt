package com.nanami.klickui.components.foundation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import com.nanami.klickui.theme.KlickTheme

internal fun Modifier.klickHardShadowOverflow(shadowOffset: Dp): Modifier = layout { measurable, constraints ->
    val shadowPx = shadowOffset.roundToPx().coerceAtLeast(0)
    if (shadowPx == 0) {
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) {
            placeable.place(0, 0)
        }
    } else {
        val expandedConstraints = constraints.copy(
            minWidth = if (constraints.minWidth > 0) constraints.minWidth + shadowPx else 0,
            maxWidth = if (constraints.hasBoundedWidth) {
                (constraints.maxWidth + shadowPx).coerceAtLeast(constraints.minWidth + shadowPx)
            } else {
                constraints.maxWidth
            },
            minHeight = if (constraints.minHeight > 0) constraints.minHeight + shadowPx else 0,
            maxHeight = if (constraints.hasBoundedHeight) {
                (constraints.maxHeight + shadowPx).coerceAtLeast(constraints.minHeight + shadowPx)
            } else {
                constraints.maxHeight
            },
        )
        val placeable = measurable.measure(expandedConstraints)
        val layoutWidth = (placeable.width - shadowPx).coerceIn(constraints.minWidth, constraints.maxWidth)
        val layoutHeight = (placeable.height - shadowPx).coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(layoutWidth, layoutHeight) {
            placeable.place(0, 0)
        }
    }
}

@Composable
internal fun KlickShadowSafeAnimatedVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    shadowOffset: Dp = KlickTheme.elevation.shadowOffset,
    enter: EnterTransition = fadeIn() + expandIn(),
    exit: ExitTransition = shrinkOut() + fadeOut(),
    label: String = "KlickShadowSafeAnimatedVisibility",
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier.klickHardShadowOverflow(shadowOffset),
        enter = enter,
        exit = exit,
        label = label,
    ) {
        Box(
            modifier = Modifier.absolutePadding(
                right = shadowOffset,
                bottom = shadowOffset,
            ),
            propagateMinConstraints = true,
        ) {
            content()
        }
    }
}

@Composable
internal fun <S> KlickShadowSafeAnimatedContent(
    targetState: S,
    modifier: Modifier = Modifier,
    shadowOffset: Dp = KlickTheme.elevation.shadowOffset,
    transitionSpec: AnimatedContentTransitionScope<S>.() -> ContentTransform = {
        (fadeIn(animationSpec = tween(220, delayMillis = 90)) +
            scaleIn(initialScale = 0.92f, animationSpec = tween(220, delayMillis = 90)))
            .togetherWith(fadeOut(animationSpec = tween(90)))
    },
    contentAlignment: Alignment = Alignment.TopStart,
    label: String = "KlickShadowSafeAnimatedContent",
    contentKey: (targetState: S) -> Any? = { it },
    content: @Composable AnimatedContentScope.(targetState: S) -> Unit,
) {
    AnimatedContent(
        targetState = targetState,
        modifier = modifier.klickHardShadowOverflow(shadowOffset),
        transitionSpec = transitionSpec,
        contentAlignment = contentAlignment,
        label = label,
        contentKey = contentKey,
    ) { state ->
        Box(
            modifier = Modifier.absolutePadding(
                right = shadowOffset,
                bottom = shadowOffset,
            ),
            contentAlignment = contentAlignment,
            propagateMinConstraints = true,
        ) {
            content(state)
        }
    }
}
