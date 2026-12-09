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
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.nanami.klickui.theme.KlickTheme

internal fun resolveKlickHardShadowExpandedConstraints(
    constraints: Constraints,
    shadowPx: Int,
): Constraints {
    val safeShadowPx = shadowPx.coerceAtLeast(0)
    if (safeShadowPx == 0) return constraints
    val nextMinWidth = if (constraints.minWidth > 0) constraints.minWidth + safeShadowPx else 0
    val nextMaxWidth = if (constraints.hasBoundedWidth) {
        (constraints.maxWidth + safeShadowPx).coerceAtLeast(nextMinWidth)
    } else {
        constraints.maxWidth
    }
    val nextMinHeight = if (constraints.minHeight > 0) constraints.minHeight + safeShadowPx else 0
    val nextMaxHeight = if (constraints.hasBoundedHeight) {
        (constraints.maxHeight + safeShadowPx).coerceAtLeast(nextMinHeight)
    } else {
        constraints.maxHeight
    }
    return constraints.copy(
        minWidth = nextMinWidth,
        maxWidth = nextMaxWidth,
        minHeight = nextMinHeight,
        maxHeight = nextMaxHeight,
    )
}

internal fun resolveKlickHardShadowLayoutSize(
    constraints: Constraints,
    measuredWidth: Int,
    measuredHeight: Int,
    shadowPx: Int,
): IntSize {
    val safeShadowPx = shadowPx.coerceAtLeast(0)
    if (safeShadowPx == 0) {
        return IntSize(
            width = measuredWidth.coerceIn(constraints.minWidth, constraints.maxWidth),
            height = measuredHeight.coerceIn(constraints.minHeight, constraints.maxHeight),
        )
    }
    return IntSize(
        width = (measuredWidth - safeShadowPx).coerceIn(constraints.minWidth, constraints.maxWidth),
        height = (measuredHeight - safeShadowPx).coerceIn(constraints.minHeight, constraints.maxHeight),
    )
}

/**
 * 为外层带裁剪或离屏图层（如 `graphicsLayer`、`AnimatedVisibility`、滚动容器或分页器）的组件扩展硬阴影测量边界，
 * 在内部额外提供 [shadowOffset] 的右下角绘制空间，并对外保持原始布局尺寸不变。
 *
 * 通常与内部子节点的 `absolutePadding(right = shadowOffset, bottom = shadowOffset)` 配合使用。
 *
 * @param shadowOffset 硬阴影向右下方偏移的距离。
 */
fun Modifier.klickHardShadowOverflow(shadowOffset: Dp): Modifier = layout { measurable, constraints ->
    val shadowPx = shadowOffset.roundToPx().coerceAtLeast(0)
    if (shadowPx == 0) {
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) {
            placeable.place(0, 0)
        }
    } else {
        val expandedConstraints = resolveKlickHardShadowExpandedConstraints(
            constraints = constraints,
            shadowPx = shadowPx,
        )
        val placeable = measurable.measure(expandedConstraints)
        val layoutSize = resolveKlickHardShadowLayoutSize(
            constraints = constraints,
            measuredWidth = placeable.width,
            measuredHeight = placeable.height,
            shadowPx = shadowPx,
        )
        layout(layoutSize.width, layoutSize.height) {
            placeable.place(0, 0)
        }
    }
}

/**
 * 带硬阴影安全空间的垂直滚动修饰符。
 *
 * 结合 [klickHardShadowOverflow] 与内侧 `absolutePadding(right = shadowOffset, bottom = shadowOffset)`，
 * 避免 `verticalScroll` 裁切底部或右侧子组件的硬阴影，同时不改变外部布局尺寸及子内容宽度。
 *
 * @param state 垂直滚动状态。
 * @param shadowOffset 预留的硬阴影安全偏移量。
 * @param enabled 是否允许滚动交互。
 * @param flingBehavior 可选的惯性滑动行为。
 * @param reverseScrolling 是否反向滚动。
 */
fun Modifier.klickShadowSafeVerticalScroll(
    state: ScrollState,
    shadowOffset: Dp,
    enabled: Boolean = true,
    flingBehavior: FlingBehavior? = null,
    reverseScrolling: Boolean = false,
): Modifier {
    val safeShadowOffset = shadowOffset.coerceAtLeast(0.dp)
    return this
        .klickHardShadowOverflow(safeShadowOffset)
        .verticalScroll(
            state = state,
            enabled = enabled,
            flingBehavior = flingBehavior,
            reverseScrolling = reverseScrolling,
        )
        .absolutePadding(
            right = safeShadowOffset,
            bottom = safeShadowOffset,
        )
}

/**
 * 带硬阴影安全空间的水平滚动修饰符。
 *
 * 结合 [klickHardShadowOverflow] 与内侧 `absolutePadding(right = shadowOffset, bottom = shadowOffset)`，
 * 避免 `horizontalScroll` 裁切尾部或底部子组件的硬阴影，同时保持外部布局尺寸不变。
 *
 * @param state 水平滚动状态。
 * @param shadowOffset 预留的硬阴影安全偏移量。
 * @param enabled 是否允许滚动交互。
 * @param flingBehavior 可选的惯性滑动行为。
 * @param reverseScrolling 是否反向滚动。
 */
fun Modifier.klickShadowSafeHorizontalScroll(
    state: ScrollState,
    shadowOffset: Dp,
    enabled: Boolean = true,
    flingBehavior: FlingBehavior? = null,
    reverseScrolling: Boolean = false,
): Modifier {
    val safeShadowOffset = shadowOffset.coerceAtLeast(0.dp)
    return this
        .klickHardShadowOverflow(safeShadowOffset)
        .horizontalScroll(
            state = state,
            enabled = enabled,
            flingBehavior = flingBehavior,
            reverseScrolling = reverseScrolling,
        )
        .absolutePadding(
            right = safeShadowOffset,
            bottom = safeShadowOffset,
        )
}

/**
 * 防止硬阴影在显隐动画过程中被裁剪的 [AnimatedVisibility] 包装组件。
 *
 * 外层通过 [klickHardShadowOverflow] 扩展动画边界，内层自动追加右侧与底部 [shadowOffset] 内边距。
 *
 * @param visible 控制内容是否可见。
 * @param modifier 作用于外层容器的修饰符。
 * @param shadowOffset 硬阴影预留偏移量，默认读取当前主题的 [com.nanami.klickui.theme.KlickElevation.shadowOffset]。
 * @param enter 入场过渡动画。
 * @param exit 退场过渡动画。
 * @param label 动画调试标签。
 * @param content 可见状态下渲染的子内容。
 */
@Composable
fun KlickShadowSafeAnimatedVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    shadowOffset: Dp = KlickTheme.elevation.shadowOffset,
    enter: EnterTransition = fadeIn() + expandIn(),
    exit: ExitTransition = shrinkOut() + fadeOut(),
    label: String = "KlickShadowSafeAnimatedVisibility",
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    val safeShadowOffset = shadowOffset.coerceAtLeast(0.dp)
    AnimatedVisibility(
        visible = visible,
        modifier = modifier.klickHardShadowOverflow(safeShadowOffset),
        enter = enter,
        exit = exit,
        label = label,
    ) {
        Box(
            modifier = Modifier.absolutePadding(
                right = safeShadowOffset,
                bottom = safeShadowOffset,
            ),
            propagateMinConstraints = true,
        ) {
            content()
        }
    }
}

/**
 * 防止硬阴影在状态切换动画过程中被裁剪的 [AnimatedContent] 包装组件。
 *
 * 外层通过 [klickHardShadowOverflow] 扩展动画边界，内层自动追加右侧与底部 [shadowOffset] 内边距。
 *
 * @param targetState 驱动内容切换的目标状态。
 * @param modifier 作用于外层容器的修饰符。
 * @param shadowOffset 硬阴影预留偏移量，默认读取当前主题的 [com.nanami.klickui.theme.KlickElevation.shadowOffset]。
 * @param transitionSpec 状态切换过渡规范。
 * @param contentAlignment 内容对齐方式。
 * @param label 动画调试标签。
 * @param contentKey 状态标识键映射函数。
 * @param content 根据目标状态渲染的子内容。
 */
@Composable
fun <S> KlickShadowSafeAnimatedContent(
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
    val safeShadowOffset = shadowOffset.coerceAtLeast(0.dp)
    AnimatedContent(
        targetState = targetState,
        modifier = modifier.klickHardShadowOverflow(safeShadowOffset),
        transitionSpec = transitionSpec,
        contentAlignment = contentAlignment,
        label = label,
        contentKey = contentKey,
    ) { state ->
        Box(
            modifier = Modifier.absolutePadding(
                right = safeShadowOffset,
                bottom = safeShadowOffset,
            ),
            contentAlignment = contentAlignment,
            propagateMinConstraints = true,
        ) {
            content(state)
        }
    }
}
