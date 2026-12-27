package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.lerp as lerpTextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedContent
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.LocalKlickContentColor
import kotlin.math.abs
import kotlin.math.roundToInt

enum class KlickTopBarMode {
    Title,
    Search,
    Action,
}

enum class KlickTopBarSize {
    Small,
    Medium,
    Large,
}

internal enum class KlickTopBarScrollMode {
    Pinned,
    EnterAlways,
    ExitUntilCollapsed,
}

@Immutable
internal data class KlickTopBarPreScrollStep(
    val nextHeightOffset: Float,
    val consumedY: Float,
)

@Immutable
internal data class KlickTopBarPostScrollStep(
    val nextHeightOffset: Float,
    val nextContentOffset: Float,
    val consumedY: Float,
)

@Immutable
internal data class KlickTopBarMorphMetrics(
    val totalHeightPx: Int,
    val titleStartXPx: Int,
    val titleYPx: Int,
    val titleMaxWidthPx: Int,
)

internal fun calculateKlickTopBarCollapsedFraction(
    heightOffset: Float,
    heightOffsetLimit: Float,
): Float {
    if (heightOffsetLimit >= -0.001f) return 0f
    return (heightOffset / heightOffsetLimit).coerceIn(0f, 1f)
}

internal fun calculateKlickTopBarOverlappedFraction(
    heightOffsetLimit: Float,
    contentOffset: Float,
): Float {
    val safeContent = contentOffset.coerceAtMost(0f)
    return if (heightOffsetLimit < -0.001f) {
        1f - ((heightOffsetLimit - safeContent).coerceIn(heightOffsetLimit, 0f) / heightOffsetLimit)
    } else {
        if (safeContent < -0.5f) 1f else 0f
    }
}

internal fun reduceKlickTopBarPreScroll(
    mode: KlickTopBarScrollMode,
    heightOffset: Float,
    heightOffsetLimit: Float,
    availableY: Float,
    canScroll: Boolean = true,
): KlickTopBarPreScrollStep {
    val safeLimit = heightOffsetLimit.coerceAtMost(0f)
    val clampedCurrent = heightOffset.coerceIn(safeLimit, 0f)
    if (!canScroll || availableY == 0f || safeLimit >= -0.001f) {
        return KlickTopBarPreScrollStep(nextHeightOffset = clampedCurrent, consumedY = 0f)
    }
    val shouldConsume = when (mode) {
        KlickTopBarScrollMode.Pinned -> false
        KlickTopBarScrollMode.EnterAlways -> true
        KlickTopBarScrollMode.ExitUntilCollapsed -> availableY < 0f
    }
    if (!shouldConsume) {
        return KlickTopBarPreScrollStep(nextHeightOffset = clampedCurrent, consumedY = 0f)
    }
    val next = (clampedCurrent + availableY).coerceIn(safeLimit, 0f)
    return KlickTopBarPreScrollStep(
        nextHeightOffset = next,
        consumedY = next - clampedCurrent,
    )
}

internal fun reduceKlickTopBarPostScroll(
    mode: KlickTopBarScrollMode,
    heightOffset: Float,
    heightOffsetLimit: Float,
    contentOffset: Float,
    consumedY: Float,
    availableY: Float,
    canScroll: Boolean = true,
): KlickTopBarPostScrollStep {
    val safeLimit = heightOffsetLimit.coerceAtMost(0f)
    val clampedCurrent = heightOffset.coerceIn(safeLimit, 0f)
    val safeContent = contentOffset.coerceAtMost(0f)
    if (!canScroll) {
        return KlickTopBarPostScrollStep(
            nextHeightOffset = clampedCurrent,
            nextContentOffset = safeContent,
            consumedY = 0f,
        )
    }
    val nextContentOffset = if (consumedY == 0f && availableY > 0f) {
        0f
    } else {
        (safeContent + consumedY).coerceAtMost(0f)
    }
    if (mode == KlickTopBarScrollMode.Pinned || safeLimit >= -0.001f || availableY == 0f) {
        return KlickTopBarPostScrollStep(
            nextHeightOffset = clampedCurrent,
            nextContentOffset = nextContentOffset,
            consumedY = 0f,
        )
    }
    val nextHeight = (clampedCurrent + availableY).coerceIn(safeLimit, 0f)
    return KlickTopBarPostScrollStep(
        nextHeightOffset = nextHeight,
        nextContentOffset = nextContentOffset,
        consumedY = nextHeight - clampedCurrent,
    )
}

internal fun resolveKlickTopBarSnapTarget(
    heightOffset: Float,
    heightOffsetLimit: Float,
): Float? {
    val safeLimit = heightOffsetLimit.coerceAtMost(0f)
    if (safeLimit >= -0.5f) return null
    val fraction = calculateKlickTopBarCollapsedFraction(heightOffset, safeLimit)
    if (fraction <= 0.001f || fraction >= 0.999f) return null
    return if (fraction < 0.5f) 0f else safeLimit
}

internal fun resolveKlickTopBarExpandedExtraHeight(
    size: KlickTopBarSize,
    hasSubtitle: Boolean,
): Dp = when (size) {
    KlickTopBarSize.Small -> 0.dp
    KlickTopBarSize.Medium -> if (hasSubtitle) 64.dp else 52.dp
    KlickTopBarSize.Large -> if (hasSubtitle) 88.dp else 76.dp
}

internal fun calculateKlickTopBarMorphMetrics(
    progress: Float,
    totalWidthPx: Int,
    pinnedHeightPx: Int,
    expandedExtraHeightPx: Int,
    navReservedStartPx: Int,
    actionsReservedEndPx: Int,
    titleHeightPx: Int,
    bottomPaddingPx: Int = 0,
): KlickTopBarMorphMetrics {
    val t = progress.coerceIn(0f, 1f)
    val safeWidth = totalWidthPx.coerceAtLeast(0)
    val safePinned = pinnedHeightPx.coerceAtLeast(0)
    val safeExtra = expandedExtraHeightPx.coerceAtLeast(0)
    val safeNav = navReservedStartPx.coerceAtLeast(0)
    val safeActions = actionsReservedEndPx.coerceAtLeast(0)
    val safeTitleHeight = titleHeightPx.coerceAtLeast(0)
    val safeBottom = bottomPaddingPx.coerceAtLeast(0)

    val currentExtra = (safeExtra * (1f - t)).roundToInt().coerceAtLeast(0)
    val totalHeightPx = safePinned + currentExtra

    val collapsedMaxWidth = (safeWidth - safeNav - safeActions).coerceAtLeast(0)
    val titleMaxWidthPx = (safeWidth + (collapsedMaxWidth - safeWidth) * t)
        .roundToInt()
        .coerceIn(0, safeWidth)

    val titleStartXPx = (safeNav * t).roundToInt().coerceAtLeast(0)

    val expandedTitleY = (safePinned + safeExtra - safeBottom - safeTitleHeight)
        .coerceAtLeast(safePinned)
    val collapsedTitleY = ((safePinned - safeBottom - safeTitleHeight) / 2f)
        .roundToInt()
        .coerceAtLeast(0)
    val titleYPx = (expandedTitleY + (collapsedTitleY - expandedTitleY) * t).roundToInt()

    return KlickTopBarMorphMetrics(
        totalHeightPx = totalHeightPx,
        titleStartXPx = titleStartXPx,
        titleYPx = titleYPx,
        titleMaxWidthPx = titleMaxWidthPx,
    )
}

@Stable
class KlickTopBarState(
    initialHeightOffsetLimit: Float = 0f,
    initialHeightOffset: Float = 0f,
    initialContentOffset: Float = 0f,
) {
    private var _heightOffsetLimit by mutableFloatStateOf(initialHeightOffsetLimit.coerceAtMost(0f))
    private var _heightOffset by mutableFloatStateOf(
        initialHeightOffset.coerceIn(initialHeightOffsetLimit.coerceAtMost(0f), 0f),
    )

    var heightOffsetLimit: Float
        get() = _heightOffsetLimit
        set(value) {
            val coerced = value.coerceAtMost(0f)
            _heightOffsetLimit = coerced
            _heightOffset = _heightOffset.coerceIn(coerced, 0f)
        }

    var heightOffset: Float
        get() = _heightOffset
        set(value) {
            _heightOffset = value.coerceIn(_heightOffsetLimit, 0f)
        }

    var contentOffset: Float by mutableFloatStateOf(initialContentOffset.coerceAtMost(0f))

    val collapsedFraction: Float
        get() = calculateKlickTopBarCollapsedFraction(
            heightOffset = _heightOffset,
            heightOffsetLimit = _heightOffsetLimit,
        )

    val overlappedFraction: Float
        get() = calculateKlickTopBarOverlappedFraction(
            heightOffsetLimit = _heightOffsetLimit,
            contentOffset = contentOffset,
        )

    val isScrolled: Boolean
        get() = collapsedFraction > 0.01f || overlappedFraction > 0.01f

    companion object {
        val Saver: Saver<KlickTopBarState, *> = listSaver(
            save = { listOf(it.heightOffsetLimit, it.heightOffset, it.contentOffset) },
            restore = { saved ->
                KlickTopBarState(
                    initialHeightOffsetLimit = saved[0],
                    initialHeightOffset = saved[1],
                    initialContentOffset = saved[2],
                )
            },
        )
    }
}

@Composable
fun rememberKlickTopBarState(
    initialHeightOffsetLimit: Float = 0f,
    initialHeightOffset: Float = 0f,
    initialContentOffset: Float = 0f,
): KlickTopBarState = rememberSaveable(saver = KlickTopBarState.Saver) {
    KlickTopBarState(
        initialHeightOffsetLimit = initialHeightOffsetLimit,
        initialHeightOffset = initialHeightOffset,
        initialContentOffset = initialContentOffset,
    )
}

@Stable
interface KlickTopBarScrollBehavior {
    val state: KlickTopBarState
    val isPinned: Boolean
    val snapAnimationSpec: AnimationSpec<Float>?
    val flingAnimationSpec: DecayAnimationSpec<Float>?
    val nestedScrollConnection: NestedScrollConnection
}

private suspend fun settleKlickTopBar(
    state: KlickTopBarState,
    velocity: Float,
    flingAnimationSpec: DecayAnimationSpec<Float>?,
    snapAnimationSpec: AnimationSpec<Float>?,
): Velocity {
    if (state.heightOffsetLimit >= -0.5f) return Velocity.Zero
    var remainingVelocity = velocity
    if (flingAnimationSpec != null && abs(velocity) > 1f) {
        var lastValue = 0f
        AnimationState(
            initialValue = 0f,
            initialVelocity = velocity,
        ).animateDecay(flingAnimationSpec) {
            val delta = value - lastValue
            val initialHeightOffset = state.heightOffset
            state.heightOffset = initialHeightOffset + delta
            val consumed = abs(initialHeightOffset - state.heightOffset)
            lastValue = value
            remainingVelocity = this.velocity
            if (abs(delta - consumed) > 0.5f) {
                this.cancelAnimation()
            }
        }
    }
    if (snapAnimationSpec != null) {
        val targetOffset = resolveKlickTopBarSnapTarget(
            heightOffset = state.heightOffset,
            heightOffsetLimit = state.heightOffsetLimit,
        )
        if (targetOffset != null && abs(state.heightOffset - targetOffset) > 0.5f) {
            AnimationState(initialValue = state.heightOffset).animateTo(
                targetValue = targetOffset,
                animationSpec = snapAnimationSpec,
            ) {
                state.heightOffset = value
            }
        }
    }
    return Velocity(0f, velocity - remainingVelocity)
}

@Stable
private class KlickTopBarScrollBehaviorImpl(
    private val mode: KlickTopBarScrollMode,
    override val state: KlickTopBarState,
    private val canScroll: () -> Boolean,
    override val snapAnimationSpec: AnimationSpec<Float>?,
    override val flingAnimationSpec: DecayAnimationSpec<Float>?,
) : KlickTopBarScrollBehavior {
    override val isPinned: Boolean = mode == KlickTopBarScrollMode.Pinned

    override val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val step = reduceKlickTopBarPreScroll(
                mode = mode,
                heightOffset = state.heightOffset,
                heightOffsetLimit = state.heightOffsetLimit,
                availableY = available.y,
                canScroll = canScroll(),
            )
            state.heightOffset = step.nextHeightOffset
            return if (step.consumedY != 0f) Offset(0f, step.consumedY) else Offset.Zero
        }

        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource,
        ): Offset {
            val step = reduceKlickTopBarPostScroll(
                mode = mode,
                heightOffset = state.heightOffset,
                heightOffsetLimit = state.heightOffsetLimit,
                contentOffset = state.contentOffset,
                consumedY = consumed.y,
                availableY = available.y,
                canScroll = canScroll(),
            )
            state.heightOffset = step.nextHeightOffset
            state.contentOffset = step.nextContentOffset
            return if (step.consumedY != 0f) Offset(0f, step.consumedY) else Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            if (isPinned || !canScroll()) return Velocity.Zero
            return settleKlickTopBar(
                state = state,
                velocity = available.y,
                flingAnimationSpec = flingAnimationSpec,
                snapAnimationSpec = snapAnimationSpec,
            )
        }
    }
}

@Composable
fun rememberKlickPinnedTopBarScrollBehavior(
    state: KlickTopBarState = rememberKlickTopBarState(),
    canScroll: () -> Boolean = { true },
): KlickTopBarScrollBehavior {
    val currentCanScroll by rememberUpdatedState(canScroll)
    return remember(state) {
        KlickTopBarScrollBehaviorImpl(
            mode = KlickTopBarScrollMode.Pinned,
            state = state,
            canScroll = { currentCanScroll() },
            snapAnimationSpec = null,
            flingAnimationSpec = null,
        )
    }
}

@Composable
fun rememberKlickEnterAlwaysTopBarScrollBehavior(
    state: KlickTopBarState = rememberKlickTopBarState(),
    canScroll: () -> Boolean = { true },
    snapAnimationSpec: AnimationSpec<Float>? = KlickMotion.tabSwitchSpec(),
    flingAnimationSpec: DecayAnimationSpec<Float>? = rememberSplineBasedDecay(),
): KlickTopBarScrollBehavior {
    val currentCanScroll by rememberUpdatedState(canScroll)
    return remember(state, snapAnimationSpec, flingAnimationSpec) {
        KlickTopBarScrollBehaviorImpl(
            mode = KlickTopBarScrollMode.EnterAlways,
            state = state,
            canScroll = { currentCanScroll() },
            snapAnimationSpec = snapAnimationSpec,
            flingAnimationSpec = flingAnimationSpec,
        )
    }
}

@Composable
fun rememberKlickExitUntilCollapsedTopBarScrollBehavior(
    state: KlickTopBarState = rememberKlickTopBarState(),
    canScroll: () -> Boolean = { true },
    snapAnimationSpec: AnimationSpec<Float>? = KlickMotion.tabSwitchSpec(),
    flingAnimationSpec: DecayAnimationSpec<Float>? = rememberSplineBasedDecay(),
): KlickTopBarScrollBehavior {
    val currentCanScroll by rememberUpdatedState(canScroll)
    return remember(state, snapAnimationSpec, flingAnimationSpec) {
        KlickTopBarScrollBehaviorImpl(
            mode = KlickTopBarScrollMode.ExitUntilCollapsed,
            state = state,
            canScroll = { currentCanScroll() },
            snapAnimationSpec = snapAnimationSpec,
            flingAnimationSpec = flingAnimationSpec,
        )
    }
}

internal fun resolveKlickActionBarSelectedCount(selectedCount: Int): Int =
    selectedCount.coerceAtLeast(0)

internal fun resolveKlickTopBarSubtitle(subtitle: String?): String? =
    subtitle?.trim()?.takeIf { it.isNotEmpty() }

@Composable
private fun KlickTopBarChrome(
    scrolled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val containerColor by animateColorAsState(
        targetValue = if (scrolled) colors.surface else Color.Transparent,
        animationSpec = KlickMotion.tabSwitchSpec(),
        label = "klickTopBarScrolledBg",
    )
    val dividerColor by animateColorAsState(
        targetValue = if (scrolled) colors.outline else Color.Transparent,
        animationSpec = KlickMotion.tabSwitchSpec(),
        label = "klickTopBarScrolledDivider",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = elevation.shadowOffset + 2.dp),
        ) {
            content()
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(elevation.borderWidth)
                .background(dividerColor),
        )
    }
}

@Composable
private fun KlickTopBarTitleBlock(
    title: String,
    subtitle: String?,
    centered: Boolean,
) {
    val colors = KlickTheme.colors
    val resolvedSubtitle = resolveKlickTopBarSubtitle(subtitle)
    val titleStyle = when {
        centered -> KlickTextStyle.HeadlineMedium
        resolvedSubtitle != null -> KlickTextStyle.HeadlineMedium
        else -> KlickTextStyle.HeadlineLargeMobile
    }
    val textAlign = if (centered) TextAlign.Center else null

    Column(
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        KlickText(
            text = title,
            style = titleStyle,
            color = colors.onSurface,
            textAlign = textAlign,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (resolvedSubtitle != null) {
            KlickText(
                text = resolvedSubtitle,
                style = KlickTextStyle.LabelSmall,
                color = colors.onSurfaceMuted,
                textAlign = textAlign,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun KlickTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    subtitle: String? = null,
    scrolled: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    KlickTopBar(
        titleContent = {
            KlickTopBarTitleBlock(
                title = title,
                subtitle = subtitle,
                centered = onNavigateBack != null,
            )
        },
        modifier = modifier,
        onNavigateBack = onNavigateBack,
        navigationDescription = navigationDescription,
        scrolled = scrolled,
        actions = actions,
    )
}

@Composable
fun KlickTopBar(
    title: String,
    size: KlickTopBarSize,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    subtitle: String? = null,
    scrolled: Boolean = false,
    scrollBehavior: KlickTopBarScrollBehavior? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val typography = KlickTheme.typography
    val density = LocalDensity.current
    val resolvedSubtitle = resolveKlickTopBarSubtitle(subtitle)
    val resolvedNavDescription = navigationDescription ?: stringResource(R.string.klick_navigate_back)

    val resolvedNavContent: (@Composable () -> Unit)? = navigationIcon ?: onNavigateBack?.let { back ->
        {
            KlickIconButton(
                icon = KlickIcons.ArrowBack,
                contentDescription = resolvedNavDescription,
                onClick = back,
            )
        }
    }

    val isCollapsible = scrollBehavior != null && !scrollBehavior.isPinned
    val barDragModifier = if (isCollapsible) {
        Modifier.draggable(
            orientation = Orientation.Vertical,
            state = rememberDraggableState { delta ->
                scrollBehavior.state.heightOffset = scrollBehavior.state.heightOffset + delta
            },
            onDragStopped = { velocity ->
                settleKlickTopBar(
                    state = scrollBehavior.state,
                    velocity = velocity,
                    flingAnimationSpec = scrollBehavior.flingAnimationSpec,
                    snapAnimationSpec = scrollBehavior.snapAnimationSpec,
                )
            },
        )
    } else {
        Modifier
    }

    if (size == KlickTopBarSize.Small) {
        val collapsedFraction = if (isCollapsible) scrollBehavior.state.collapsedFraction else 0f
        val effectiveScrolled = scrolled || (scrollBehavior?.state?.isScrolled == true)

        Layout(
            modifier = modifier
                .fillMaxWidth()
                .then(if (collapsedFraction > 0.001f) Modifier.clipToBounds() else Modifier)
                .then(barDragModifier),
            content = {
                KlickTopBarChrome(
                    scrolled = effectiveScrolled && collapsedFraction < 0.99f,
                    modifier = Modifier.graphicsLayer {
                        alpha = (1f - collapsedFraction).coerceIn(0f, 1f)
                    },
                ) {
                    if (resolvedNavContent == null) {
                        KlickTopBarRow(
                            titleContent = {
                                KlickTopBarTitleBlock(
                                    title = title,
                                    subtitle = resolvedSubtitle,
                                    centered = false,
                                )
                            },
                            onNavigateBack = null,
                            navigationDescription = resolvedNavDescription,
                            actions = actions,
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            resolvedNavContent()
                            Spacer(modifier = Modifier.width(spacing.gutterSm))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                CompositionLocalProvider(LocalKlickContentColor provides colors.onSurface) {
                                    KlickTopBarTitleBlock(
                                        title = title,
                                        subtitle = resolvedSubtitle,
                                        centered = true,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(spacing.gutterSm))
                            Box(
                                modifier = Modifier
                                    .widthIn(min = 40.dp)
                                    .heightIn(min = 40.dp),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                    content = actions,
                                )
                            }
                        }
                    }
                }
            },
        ) { measurables, constraints ->
            val placeable = measurables.first().measure(constraints.copy(minHeight = 0))
            if (scrollBehavior != null) {
                val limit = if (scrollBehavior.isPinned) 0f else -placeable.height.toFloat()
                if (scrollBehavior.state.heightOffsetLimit != limit) {
                    scrollBehavior.state.heightOffsetLimit = limit
                }
            }
            val heightOffset = if (isCollapsible) scrollBehavior.state.heightOffset else 0f
            val layoutHeight = (placeable.height + heightOffset).roundToInt().coerceAtLeast(0)
            layout(placeable.width, layoutHeight) {
                placeable.place(0, heightOffset.roundToInt())
            }
        }
        return
    }

    val expandedExtraHeight = resolveKlickTopBarExpandedExtraHeight(
        size = size,
        hasSubtitle = resolvedSubtitle != null,
    )
    val expandedExtraHeightPx = with(density) { expandedExtraHeight.roundToPx() }
    SideEffect {
        if (scrollBehavior != null) {
            val targetLimit = if (scrollBehavior.isPinned) 0f else -expandedExtraHeightPx.toFloat()
            if (scrollBehavior.state.heightOffsetLimit != targetLimit) {
                scrollBehavior.state.heightOffsetLimit = targetLimit
            }
        }
    }

    val collapsedFraction = if (isCollapsible) scrollBehavior.state.collapsedFraction else 0f
    val chromeProgress = maxOf(
        if (scrolled) 1f else 0f,
        collapsedFraction,
        scrollBehavior?.state?.overlappedFraction ?: 0f,
    ).coerceIn(0f, 1f)
    val containerColor = lerp(Color.Transparent, colors.surface, chromeProgress)
    val dividerColor = lerp(Color.Transparent, colors.outline, chromeProgress)

    val expandedTitleStyle = if (size == KlickTopBarSize.Large) {
        typography.headlineLarge
    } else {
        typography.headlineLargeMobile
    }
    val collapsedTitleStyle = typography.headlineMedium
    val morphedTitleStyle = lerpTextStyle(expandedTitleStyle, collapsedTitleStyle, collapsedFraction)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor)
            .then(barDragModifier),
    ) {
        val shadowBottomPx = with(density) { (elevation.shadowOffset + 2.dp).roundToPx() }
        val minPinnedHeightPx = with(density) { 48.dp.roundToPx() } + shadowBottomPx
        val gutterSmPx = with(density) { spacing.gutterSm.roundToPx() }

        Layout(
            modifier = Modifier.fillMaxWidth(),
            content = {
                Box {
                    if (resolvedNavContent != null) {
                        CompositionLocalProvider(LocalKlickContentColor provides colors.onSurface) {
                            resolvedNavContent()
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    content = actions,
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.semantics { heading() },
                ) {
                    BasicText(
                        text = title,
                        style = morphedTitleStyle.copy(color = colors.onSurface),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (resolvedSubtitle != null) {
                        KlickText(
                            text = resolvedSubtitle,
                            style = KlickTextStyle.LabelSmall,
                            color = colors.onSurfaceMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
        ) { measurables, constraints ->
            val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
            val navPlaceable = measurables[0].measure(looseConstraints)
            val actionsPlaceable = measurables[1].measure(looseConstraints)

            val totalWidth = if (constraints.hasBoundedWidth) {
                constraints.maxWidth
            } else {
                maxOf(navPlaceable.width + actionsPlaceable.width, 0)
            }
            val pinnedHeightPx = maxOf(
                minPinnedHeightPx,
                navPlaceable.height + shadowBottomPx,
                actionsPlaceable.height + shadowBottomPx,
            )
            val navReservedStart = if (navPlaceable.width > 0) navPlaceable.width + gutterSmPx else 0
            val actionsReservedEnd = if (actionsPlaceable.width > 0) actionsPlaceable.width + gutterSmPx else 0

            val widthMetrics = calculateKlickTopBarMorphMetrics(
                progress = collapsedFraction,
                totalWidthPx = totalWidth,
                pinnedHeightPx = pinnedHeightPx,
                expandedExtraHeightPx = expandedExtraHeightPx,
                navReservedStartPx = navReservedStart,
                actionsReservedEndPx = actionsReservedEnd,
                titleHeightPx = 0,
                bottomPaddingPx = shadowBottomPx,
            )
            val titlePlaceable = measurables[2].measure(
                Constraints(
                    minWidth = 0,
                    maxWidth = widthMetrics.titleMaxWidthPx,
                    minHeight = 0,
                    maxHeight = Constraints.Infinity,
                ),
            )
            val metrics = calculateKlickTopBarMorphMetrics(
                progress = collapsedFraction,
                totalWidthPx = totalWidth,
                pinnedHeightPx = pinnedHeightPx,
                expandedExtraHeightPx = expandedExtraHeightPx,
                navReservedStartPx = navReservedStart,
                actionsReservedEndPx = actionsReservedEnd,
                titleHeightPx = titlePlaceable.height,
                bottomPaddingPx = shadowBottomPx,
            )

            val navY = ((pinnedHeightPx - shadowBottomPx - navPlaceable.height) / 2).coerceAtLeast(0)
            val actionsY = ((pinnedHeightPx - shadowBottomPx - actionsPlaceable.height) / 2).coerceAtLeast(0)

            layout(totalWidth, metrics.totalHeightPx) {
                if (navPlaceable.width > 0) {
                    navPlaceable.placeRelative(0, navY)
                }
                if (actionsPlaceable.width > 0) {
                    actionsPlaceable.placeRelative(totalWidth - actionsPlaceable.width, actionsY)
                }
                titlePlaceable.placeRelative(metrics.titleStartXPx, metrics.titleYPx)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(elevation.borderWidth)
                .background(dividerColor),
        )
    }
}

@Composable
fun KlickMediumTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    subtitle: String? = null,
    scrolled: Boolean = false,
    scrollBehavior: KlickTopBarScrollBehavior? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    KlickTopBar(
        title = title,
        size = KlickTopBarSize.Medium,
        modifier = modifier,
        onNavigateBack = onNavigateBack,
        navigationDescription = navigationDescription,
        navigationIcon = navigationIcon,
        subtitle = subtitle,
        scrolled = scrolled,
        scrollBehavior = scrollBehavior,
        actions = actions,
    )
}

@Composable
fun KlickLargeTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    subtitle: String? = null,
    scrolled: Boolean = false,
    scrollBehavior: KlickTopBarScrollBehavior? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    KlickTopBar(
        title = title,
        size = KlickTopBarSize.Large,
        modifier = modifier,
        onNavigateBack = onNavigateBack,
        navigationDescription = navigationDescription,
        navigationIcon = navigationIcon,
        subtitle = subtitle,
        scrolled = scrolled,
        scrollBehavior = scrollBehavior,
        actions = actions,
    )
}

@Composable
fun KlickTopBar(
    titleContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    scrolled: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    KlickTopBarChrome(
        scrolled = scrolled,
        modifier = modifier,
    ) {
        KlickTopBarRow(
            titleContent = titleContent,
            onNavigateBack = onNavigateBack,
            navigationDescription = navigationDescription,
            actions = actions,
        )
    }
}

@Composable
private fun KlickTopBarRow(
    titleContent: @Composable () -> Unit,
    onNavigateBack: (() -> Unit)?,
    navigationDescription: String?,
    actions: @Composable RowScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedNavDescription = navigationDescription ?: stringResource(R.string.klick_navigate_back)

    if (onNavigateBack == null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                CompositionLocalProvider(LocalKlickContentColor provides colors.onSurface) {
                    titleContent()
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                content = actions,
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickIconButton(
                icon = KlickIcons.ArrowBack,
                contentDescription = resolvedNavDescription,
                onClick = onNavigateBack,
            )
            Spacer(modifier = Modifier.width(spacing.gutterSm))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalKlickContentColor provides colors.onSurface) {
                    titleContent()
                }
            }
            Spacer(modifier = Modifier.width(spacing.gutterSm))
            Box(
                modifier = Modifier
                    .widthIn(min = 40.dp)
                    .heightIn(min = 40.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    content = actions,
                )
            }
        }
    }
}

@Composable
fun KlickSearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    onSearch: (String) -> Unit = {},
    onClear: (() -> Unit)? = null,
    closeDescription: String? = null,
    autoFocus: Boolean = true,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val spacing = KlickTheme.spacing
    val resolvedCloseDescription = closeDescription ?: stringResource(R.string.klick_close_search)
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            focusRequester.requestFocus()
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KlickIconButton(
            icon = KlickIcons.ArrowBack,
            contentDescription = resolvedCloseDescription,
            onClick = onCloseSearch,
        )
        Spacer(modifier = Modifier.width(spacing.gutterSm))
        KlickSearchInputSurface(
            query = query,
            onQueryChange = onQueryChange,
            modifier = Modifier.weight(1f),
            placeholder = placeholder,
            onSearch = onSearch,
            onClear = onClear,
            enabled = enabled,
            contentPadding = PaddingValues(horizontal = spacing.gutterMd, vertical = 8.dp),
            focusRequester = focusRequester,
            interactionSource = interactionSource,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            modifier = Modifier.padding(start = spacing.gutterXs),
            content = actions,
        )
    }
}

@Composable
fun KlickActionTopBar(
    selectedCount: Int,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onSelectAll: (() -> Unit)? = null,
    onInvertSelection: (() -> Unit)? = null,
    selectedCountFormatter: ((Int) -> String)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    closeDescription: String? = null,
    selectAllDescription: String? = null,
    invertSelectionDescription: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val safeCount = resolveKlickActionBarSelectedCount(selectedCount)
    val resolvedCountText = selectedCountFormatter?.invoke(safeCount)
        ?: stringResource(R.string.klick_selected_count, safeCount)
    val resolvedCloseDesc = closeDescription ?: stringResource(R.string.klick_exit_selection)
    val resolvedSelectAllDesc = selectAllDescription ?: stringResource(R.string.klick_select_all)
    val resolvedInvertDesc = invertSelectionDescription ?: stringResource(R.string.klick_invert_selection)

    val containerColor = accent.resolve(colors)
    val contentColor = colors.contentColorFor(containerColor)
    val borderColor = colors.borderColorFor(containerColor)

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.medium,
        backgroundColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
        contentPadding = PaddingValues(horizontal = spacing.gutterSm, vertical = spacing.gutterXs),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickIconButton(
                icon = KlickIcons.Close,
                contentDescription = resolvedCloseDesc,
                onClick = onClose,
                size = 36.dp,
                iconSize = 18.dp,
            )
            Spacer(modifier = Modifier.width(spacing.gutterSm))
            KlickText(
                text = resolvedCountText,
                style = KlickTextStyle.HeadlineMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
            ) {
                if (onSelectAll != null) {
                    KlickIconButton(
                        icon = KlickIcons.SelectAll,
                        contentDescription = resolvedSelectAllDesc,
                        onClick = onSelectAll,
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                }
                if (onInvertSelection != null) {
                    KlickIconButton(
                        icon = KlickIcons.Flip,
                        contentDescription = resolvedInvertDesc,
                        onClick = onInvertSelection,
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                }
                actions()
            }
        }
    }
}

@Composable
fun KlickTopBar(
    title: String,
    mode: KlickTopBarMode,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    selectedCount: Int,
    onCloseActionMode: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    subtitle: String? = null,
    scrolled: Boolean = false,
    titleActions: @Composable RowScope.() -> Unit = {},
    searchPlaceholder: String? = null,
    onSearch: (String) -> Unit = {},
    onClearSearch: (() -> Unit)? = null,
    searchAutoFocus: Boolean = true,
    searchActions: @Composable RowScope.() -> Unit = {},
    onSelectAll: (() -> Unit)? = null,
    onInvertSelection: (() -> Unit)? = null,
    selectedCountFormatter: ((Int) -> String)? = null,
    actionAccent: KlickAccent = KlickAccent.Primary,
    actionBarActions: @Composable RowScope.() -> Unit = {},
) {
    KlickTopBar(
        titleContent = {
            KlickTopBarTitleBlock(
                title = title,
                subtitle = subtitle,
                centered = onNavigateBack != null,
            )
        },
        mode = mode,
        searchQuery = searchQuery,
        onSearchQueryChange = onSearchQueryChange,
        onCloseSearch = onCloseSearch,
        selectedCount = selectedCount,
        onCloseActionMode = onCloseActionMode,
        modifier = modifier,
        onNavigateBack = onNavigateBack,
        navigationDescription = navigationDescription,
        scrolled = scrolled,
        titleActions = titleActions,
        searchPlaceholder = searchPlaceholder,
        onSearch = onSearch,
        onClearSearch = onClearSearch,
        searchAutoFocus = searchAutoFocus,
        searchActions = searchActions,
        onSelectAll = onSelectAll,
        onInvertSelection = onInvertSelection,
        selectedCountFormatter = selectedCountFormatter,
        actionAccent = actionAccent,
        actionBarActions = actionBarActions,
    )
}

@Composable
fun KlickTopBar(
    titleContent: @Composable () -> Unit,
    mode: KlickTopBarMode,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    selectedCount: Int,
    onCloseActionMode: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    scrolled: Boolean = false,
    titleActions: @Composable RowScope.() -> Unit = {},
    searchPlaceholder: String? = null,
    onSearch: (String) -> Unit = {},
    onClearSearch: (() -> Unit)? = null,
    searchAutoFocus: Boolean = true,
    searchActions: @Composable RowScope.() -> Unit = {},
    onSelectAll: (() -> Unit)? = null,
    onInvertSelection: (() -> Unit)? = null,
    selectedCountFormatter: ((Int) -> String)? = null,
    actionAccent: KlickAccent = KlickAccent.Primary,
    actionBarActions: @Composable RowScope.() -> Unit = {},
) {
    KlickTopBarChrome(
        scrolled = scrolled,
        modifier = modifier,
    ) {
        KlickShadowSafeAnimatedContent(
            targetState = mode,
            modifier = Modifier.fillMaxWidth(),
            transitionSpec = {
                val enter = fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) +
                    slideInVertically(animationSpec = KlickMotion.surfaceEnterSpec()) { -it / 4 }
                val exit = fadeOut(animationSpec = KlickMotion.surfaceExitSpec()) +
                    slideOutVertically(animationSpec = KlickMotion.surfaceExitSpec()) { -it / 4 }
                (enter togetherWith exit).using(SizeTransform(clip = false))
            },
            label = "klickMultiStateTopBar",
        ) { targetMode ->
            when (targetMode) {
                KlickTopBarMode.Title -> KlickTopBarRow(
                    titleContent = titleContent,
                    onNavigateBack = onNavigateBack,
                    navigationDescription = navigationDescription,
                    actions = titleActions,
                )

                KlickTopBarMode.Search -> KlickSearchTopBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    onCloseSearch = onCloseSearch,
                    placeholder = searchPlaceholder,
                    onSearch = onSearch,
                    onClear = onClearSearch,
                    autoFocus = searchAutoFocus,
                    actions = searchActions,
                )

                KlickTopBarMode.Action -> KlickActionTopBar(
                    selectedCount = selectedCount,
                    onClose = onCloseActionMode,
                    onSelectAll = onSelectAll,
                    onInvertSelection = onInvertSelection,
                    selectedCountFormatter = selectedCountFormatter,
                    accent = actionAccent,
                    actions = actionBarActions,
                )
            }
        }
    }
}

@Preview(name = "KlickTopBar Light", showBackground = true)
@Composable
private fun KlickTopBarLightPreview() {
    KlickTopBarPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickTopBar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickTopBarDarkPreview() {
    KlickTopBarPreviewContent(darkTheme = true)
}

@Composable
private fun KlickTopBarPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickTopBar(
                title = "KlickUI",
                subtitle = "12 个本地工作区",
                scrolled = true,
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.Layers,
                        contentDescription = "组件信息",
                        onClick = {},
                    )
                },
            )
            KlickTopBar(
                title = "图片压缩",
                subtitle = "已加载 8 张素材",
                onNavigateBack = {},
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.Tune,
                        contentDescription = "参数",
                        onClick = {},
                    )
                },
            )
            KlickTopBar(
                titleContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KlickIcon(
                            imageVector = KlickIcons.Widgets,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        KlickText(text = "自定义槽", style = KlickTextStyle.HeadlineMedium)
                        KlickStatusBadge(text = "BETA", accent = KlickAccent.Mint)
                    }
                },
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.MoreVert,
                        contentDescription = "更多",
                        onClick = {},
                    )
                },
            )
            KlickSearchTopBar(
                query = "电锯人",
                onQueryChange = {},
                onCloseSearch = {},
                placeholder = "搜索书架漫画...",
                autoFocus = false,
            )
            KlickActionTopBar(
                selectedCount = 3,
                onClose = {},
                onSelectAll = {},
                onInvertSelection = {},
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.Delete,
                        contentDescription = "删除",
                        onClick = {},
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                },
            )
        }
    }
}

@Preview(name = "KlickCollapsingTopBar Light", showBackground = true)
@Composable
private fun KlickCollapsingTopBarLightPreview() {
    KlickCollapsingTopBarPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickCollapsingTopBar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickCollapsingTopBarDarkPreview() {
    KlickCollapsingTopBarPreviewContent(darkTheme = true)
}

@Composable
private fun KlickCollapsingTopBarPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickMediumTopBar(
                title = "Medium 顶栏",
                subtitle = "展开态标题",
                onNavigateBack = {},
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.Search,
                        contentDescription = "搜索",
                        onClick = {},
                    )
                },
            )
            val collapsedState = rememberKlickTopBarState(
                initialHeightOffsetLimit = -1000f,
                initialHeightOffset = -1000f,
                initialContentOffset = -1000f,
            )
            val collapsedBehavior = rememberKlickExitUntilCollapsedTopBarScrollBehavior(state = collapsedState)
            KlickLargeTopBar(
                title = "Large 顶栏",
                subtitle = "已折叠吸附",
                onNavigateBack = {},
                scrollBehavior = collapsedBehavior,
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.MoreVert,
                        contentDescription = "更多",
                        onClick = {},
                    )
                },
            )
        }
    }
}

@Preview(name = "KlickSearchTopBar Light", showBackground = true)
@Composable
private fun KlickSearchTopBarLightPreview() {
    KlickTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickSearchTopBar(
                query = "间谍过家家",
                onQueryChange = {},
                onCloseSearch = {},
                placeholder = "搜索漫画、作者...",
                autoFocus = false,
            )
        }
    }
}

@Preview(
    name = "KlickSearchTopBar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSearchTopBarDarkPreview() {
    KlickTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickSearchTopBar(
                query = "",
                onQueryChange = {},
                onCloseSearch = {},
                placeholder = "搜索漫画、作者...",
                autoFocus = false,
            )
        }
    }
}

@Preview(name = "KlickActionTopBar Light", showBackground = true)
@Composable
private fun KlickActionTopBarLightPreview() {
    KlickTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickActionTopBar(
                selectedCount = 5,
                onClose = {},
                onSelectAll = {},
                onInvertSelection = {},
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.Delete,
                        contentDescription = "删除",
                        onClick = {},
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                },
            )
        }
    }
}

@Preview(
    name = "KlickActionTopBar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickActionTopBarDarkPreview() {
    KlickTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickActionTopBar(
                selectedCount = 5,
                onClose = {},
                onSelectAll = {},
                onInvertSelection = {},
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.Delete,
                        contentDescription = "删除",
                        onClick = {},
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                },
            )
        }
    }
}
