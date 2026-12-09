package com.nanami.klickui.components.lists

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedVisibility
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.klickHardShadowOverflow
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Immutable
internal data class KlickFastScrollMetrics(
    val progress: Float,
    val maxScrollableItems: Float,
    val itemStridePx: Float,
    val lanes: Int,
)

internal fun calculateKlickFastScrollThumbOffsetPx(
    progress: Float,
    trackHeightPx: Float,
    thumbHeightPx: Float,
): Float {
    val usable = (trackHeightPx - thumbHeightPx).coerceAtLeast(0f)
    return progress.coerceIn(0f, 1f) * usable
}

internal fun calculateKlickFastScrollDragFraction(
    pointerY: Float,
    thumbHeightPx: Float,
    trackHeightPx: Float,
): Float {
    val usable = (trackHeightPx - thumbHeightPx).coerceAtLeast(1f)
    return ((pointerY - thumbHeightPx * 0.5f) / usable).coerceIn(0f, 1f)
}

internal fun calculateKlickFastScrollProgress(
    firstVisibleItemIndex: Int,
    firstItemOffsetPx: Int,
    canScrollBackward: Boolean,
    canScrollForward: Boolean,
    totalItemsCount: Int,
    firstRowItemCount: Int,
    itemStridePx: Float,
    viewportHeightPx: Float,
): KlickFastScrollMetrics {
    val safeLanes = firstRowItemCount.coerceAtLeast(1)
    if (totalItemsCount <= 0 || (!canScrollBackward && !canScrollForward)) {
        return KlickFastScrollMetrics(
            progress = 0f,
            maxScrollableItems = 0f,
            itemStridePx = itemStridePx.coerceAtLeast(1f),
            lanes = safeLanes,
        )
    }
    val safeStride = itemStridePx.coerceAtLeast(1f)
    val visibleRows = (viewportHeightPx.coerceAtLeast(safeStride) / safeStride).coerceAtLeast(1f)
    val estimatedVisibleItems = (visibleRows * safeLanes).coerceAtMost(totalItemsCount.toFloat())
    val maxScrollableItems = (totalItemsCount.toFloat() - estimatedVisibleItems).coerceAtLeast(1f)
    val rowFraction = (-firstItemOffsetPx.toFloat() / safeStride).coerceAtLeast(0f)
    val smoothIndex = firstVisibleItemIndex.toFloat() + rowFraction * safeLanes
    val progress = when {
        !canScrollBackward -> 0f
        !canScrollForward -> 1f
        else -> (smoothIndex / maxScrollableItems).coerceIn(0f, 1f)
    }
    return KlickFastScrollMetrics(
        progress = progress,
        maxScrollableItems = maxScrollableItems,
        itemStridePx = safeStride,
        lanes = safeLanes,
    )
}

internal fun calculateKlickFastScrollTargetPosition(
    fraction: Float,
    totalItemsCount: Int,
    maxScrollableItems: Float,
    itemStridePx: Float,
    lanes: Int,
): Pair<Int, Int> {
    if (totalItemsCount <= 0) return 0 to 0
    val clamped = fraction.coerceIn(0f, 1f)
    if (clamped <= 0f) return 0 to 0
    if (clamped >= 0.999f) {
        val bottomOffset = (itemStridePx * 4f).roundToInt().coerceAtLeast(2000)
        return (totalItemsCount - 1) to bottomOffset
    }
    val safeLanes = lanes.coerceAtLeast(1)
    val targetSmoothItem = clamped * maxScrollableItems.coerceAtLeast(0f)
    val rowIndex = (targetSmoothItem / safeLanes).toInt()
    val rowStartItem = (rowIndex * safeLanes).coerceIn(0, totalItemsCount - 1)
    val fractionWithinRow = ((targetSmoothItem - rowIndex * safeLanes) / safeLanes).coerceIn(0f, 1f)
    val scrollOffset = (fractionWithinRow * itemStridePx.coerceAtLeast(0f)).roundToInt().coerceAtLeast(0)
    return rowStartItem to scrollOffset
}

@Stable
private interface KlickFastScrollStateAdapter {
    val isScrollInProgress: Boolean
    val canScrollBackward: Boolean
    val canScrollForward: Boolean
    val firstVisibleItemIndex: Int
    val totalItemsCount: Int
    val metrics: KlickFastScrollMetrics
    suspend fun scrollToItem(index: Int, scrollOffset: Int)
}

private class LazyListFastScrollAdapter(
    private val state: LazyListState,
) : KlickFastScrollStateAdapter {
    override val isScrollInProgress: Boolean
        get() = state.isScrollInProgress

    override val canScrollBackward: Boolean
        get() = state.canScrollBackward

    override val canScrollForward: Boolean
        get() = state.canScrollForward

    override val firstVisibleItemIndex: Int
        get() = state.firstVisibleItemIndex

    override val totalItemsCount: Int
        get() = state.layoutInfo.totalItemsCount

    override val metrics: KlickFastScrollMetrics
        get() {
            val info = state.layoutInfo
            val visible = info.visibleItemsInfo
            if (visible.isEmpty()) {
                return KlickFastScrollMetrics(0f, 0f, 1f, 1)
            }
            val spacing = info.mainAxisItemSpacing
            val avgStride = (visible.sumOf { it.size }.toFloat() / visible.size) + spacing
            val viewportHeight = (info.viewportSize.height - info.beforeContentPadding - info.afterContentPadding)
                .toFloat()
                .coerceAtLeast(1f)
            val first = visible.first()
            return calculateKlickFastScrollProgress(
                firstVisibleItemIndex = first.index,
                firstItemOffsetPx = first.offset,
                canScrollBackward = state.canScrollBackward,
                canScrollForward = state.canScrollForward,
                totalItemsCount = info.totalItemsCount,
                firstRowItemCount = 1,
                itemStridePx = avgStride,
                viewportHeightPx = viewportHeight,
            )
        }

    override suspend fun scrollToItem(index: Int, scrollOffset: Int) {
        state.scrollToItem(index = index, scrollOffset = scrollOffset)
    }
}

private class LazyGridFastScrollAdapter(
    private val state: LazyGridState,
) : KlickFastScrollStateAdapter {
    override val isScrollInProgress: Boolean
        get() = state.isScrollInProgress

    override val canScrollBackward: Boolean
        get() = state.canScrollBackward

    override val canScrollForward: Boolean
        get() = state.canScrollForward

    override val firstVisibleItemIndex: Int
        get() = state.firstVisibleItemIndex

    override val totalItemsCount: Int
        get() = state.layoutInfo.totalItemsCount

    override val metrics: KlickFastScrollMetrics
        get() {
            val info = state.layoutInfo
            val visible = info.visibleItemsInfo
            if (visible.isEmpty()) {
                return KlickFastScrollMetrics(0f, 0f, 1f, 1)
            }
            val spacing = info.mainAxisItemSpacing
            val distinctRows = visible
                .groupBy { if (it.row >= 0) it.row else it.offset.y }
                .values
            val avgRowHeight = distinctRows
                .map { rowItems -> rowItems.maxOf { it.size.height } }
                .average()
                .toFloat() + spacing
            val lanes = (visible.maxOfOrNull { it.column + 1 } ?: 1).coerceAtLeast(1)
            val viewportHeight = (info.viewportSize.height - info.beforeContentPadding - info.afterContentPadding)
                .toFloat()
                .coerceAtLeast(1f)
            val first = visible.first()
            return calculateKlickFastScrollProgress(
                firstVisibleItemIndex = first.index,
                firstItemOffsetPx = first.offset.y,
                canScrollBackward = state.canScrollBackward,
                canScrollForward = state.canScrollForward,
                totalItemsCount = info.totalItemsCount,
                firstRowItemCount = lanes,
                itemStridePx = avgRowHeight,
                viewportHeightPx = viewportHeight,
            )
        }

    override suspend fun scrollToItem(index: Int, scrollOffset: Int) {
        state.scrollToItem(index = index, scrollOffset = scrollOffset)
    }
}

/**
 * 绑定 [LazyListState] 的垂直快速滚动条容器。
 *
 * 在右侧提供可点击与拖拽的滑块轨道，支持可选的悬浮气泡标签（如当前首字母或章节进度提示）。
 * 列表滚动或拖拽时滑块清晰显现，静止一段时间后自动淡出。
 *
 * @param listState 要绑定的 [LazyListState]。
 * @param modifier 作用于外层容器的修饰符。
 * @param bubbleLabel 可选的悬浮气泡文本回调，接收当前首个可见项索引；返回 `null` 或空白字符串时不显示气泡。
 * @param accent 滑块拖拽态与气泡标签的强调色。
 * @param alwaysShowThumb 是否在可滚动时始终保持滑块可见；为 `false` 时会在静止后自动淡出。
 * @param hideDelayMillis 停止滚动或拖拽后滑块淡出的延迟毫秒数。
 * @param contentPadding 滑块轨道上下的安全内边距，用于避让顶栏或悬浮底栏。
 * @param content 内部滚动列表内容。
 */
@Composable
fun KlickVerticalFastScroller(
    listState: LazyListState,
    modifier: Modifier = Modifier,
    bubbleLabel: ((firstVisibleItemIndex: Int) -> String?)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    alwaysShowThumb: Boolean = false,
    hideDelayMillis: Long = 1200L,
    contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
    content: @Composable () -> Unit,
) {
    val adapter = remember(listState) { LazyListFastScrollAdapter(listState) }
    Box(modifier = modifier) {
        content()
        KlickVerticalFastScrollerOverlay(
            adapter = adapter,
            bubbleLabel = bubbleLabel,
            accent = accent,
            alwaysShowThumb = alwaysShowThumb,
            hideDelayMillis = hideDelayMillis,
            contentPadding = contentPadding,
            modifier = Modifier.matchParentSize(),
        )
    }
}

/**
 * 绑定 [LazyListState] 的独立浮层版垂直快速滚动条。
 *
 * 适合直接放置在 `Box` 内部叠加在列表上方使用。
 *
 * @param listState 要绑定的 [LazyListState]。
 * @param modifier 作用于浮层轨道容器的修饰符，建议传入 `Modifier.matchParentSize()`。
 * @param bubbleLabel 可选的悬浮气泡文本回调，接收当前首个可见项索引。
 * @param accent 滑块拖拽态与气泡标签的强调色。
 * @param alwaysShowThumb 是否在可滚动时始终保持滑块可见。
 * @param hideDelayMillis 静止后自动淡出的延迟毫秒数。
 * @param contentPadding 滑块轨道上下的安全内边距。
 */
@Composable
fun KlickVerticalFastScroller(
    listState: LazyListState,
    modifier: Modifier = Modifier,
    bubbleLabel: ((firstVisibleItemIndex: Int) -> String?)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    alwaysShowThumb: Boolean = false,
    hideDelayMillis: Long = 1200L,
    contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
) {
    val adapter = remember(listState) { LazyListFastScrollAdapter(listState) }
    KlickVerticalFastScrollerOverlay(
        adapter = adapter,
        bubbleLabel = bubbleLabel,
        accent = accent,
        alwaysShowThumb = alwaysShowThumb,
        hideDelayMillis = hideDelayMillis,
        contentPadding = contentPadding,
        modifier = modifier,
    )
}

/**
 * 绑定 [LazyGridState] 的垂直快速滚动条容器。
 *
 * 在右侧提供可点击与拖拽的滑块轨道，自动适配多列网格的行高与列数，支持可选的悬浮气泡标签。
 *
 * @param gridState 要绑定的 [LazyGridState]。
 * @param modifier 作用于外层容器的修饰符。
 * @param bubbleLabel 可选的悬浮气泡文本回调，接收当前首个可见项索引。
 * @param accent 滑块拖拽态与气泡标签的强调色。
 * @param alwaysShowThumb 是否在可滚动时始终保持滑块可见。
 * @param hideDelayMillis 静止后自动淡出的延迟毫秒数。
 * @param contentPadding 滑块轨道上下的安全内边距。
 * @param content 内部滚动网格内容。
 */
@Composable
fun KlickVerticalFastScroller(
    gridState: LazyGridState,
    modifier: Modifier = Modifier,
    bubbleLabel: ((firstVisibleItemIndex: Int) -> String?)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    alwaysShowThumb: Boolean = false,
    hideDelayMillis: Long = 1200L,
    contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
    content: @Composable () -> Unit,
) {
    val adapter = remember(gridState) { LazyGridFastScrollAdapter(gridState) }
    Box(modifier = modifier) {
        content()
        KlickVerticalFastScrollerOverlay(
            adapter = adapter,
            bubbleLabel = bubbleLabel,
            accent = accent,
            alwaysShowThumb = alwaysShowThumb,
            hideDelayMillis = hideDelayMillis,
            contentPadding = contentPadding,
            modifier = Modifier.matchParentSize(),
        )
    }
}

/**
 * 绑定 [LazyGridState] 的独立浮层版垂直快速滚动条。
 *
 * 适合直接放置在 `Box` 内部叠加在网格上方使用。
 *
 * @param gridState 要绑定的 [LazyGridState]。
 * @param modifier 作用于浮层轨道容器的修饰符，建议传入 `Modifier.matchParentSize()`。
 * @param bubbleLabel 可选的悬浮气泡文本回调，接收当前首个可见项索引。
 * @param accent 滑块拖拽态与气泡标签的强调色。
 * @param alwaysShowThumb 是否在可滚动时始终保持滑块可见。
 * @param hideDelayMillis 静止后自动淡出的延迟毫秒数。
 * @param contentPadding 滑块轨道上下的安全内边距。
 */
@Composable
fun KlickVerticalFastScroller(
    gridState: LazyGridState,
    modifier: Modifier = Modifier,
    bubbleLabel: ((firstVisibleItemIndex: Int) -> String?)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    alwaysShowThumb: Boolean = false,
    hideDelayMillis: Long = 1200L,
    contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
) {
    val adapter = remember(gridState) { LazyGridFastScrollAdapter(gridState) }
    KlickVerticalFastScrollerOverlay(
        adapter = adapter,
        bubbleLabel = bubbleLabel,
        accent = accent,
        alwaysShowThumb = alwaysShowThumb,
        hideDelayMillis = hideDelayMillis,
        contentPadding = contentPadding,
        modifier = modifier,
    )
}

@Composable
private fun KlickVerticalFastScrollerOverlay(
    adapter: KlickFastScrollStateAdapter,
    bubbleLabel: ((firstVisibleItemIndex: Int) -> String?)?,
    accent: KlickAccent,
    alwaysShowThumb: Boolean,
    hideDelayMillis: Long,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scope = rememberCoroutineScope()

    val accentColor = accent.resolve(colors)
    val thumbHeight = 44.dp
    val thumbHeightPx = with(density) { thumbHeight.toPx() }
    val touchStripWidth = 36.dp

    val isScrollable by remember(adapter) {
        derivedStateOf {
            adapter.totalItemsCount > 0 && (adapter.canScrollBackward || adapter.canScrollForward)
        }
    }
    val scrollMetrics by remember(adapter) {
        derivedStateOf { adapter.metrics }
    }

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var trackHeightPx by remember { mutableFloatStateOf(0f) }
    var bubbleHeightPx by remember { mutableIntStateOf(0) }
    var isVisible by remember { mutableStateOf(false) }

    val isScrollActive = adapter.isScrollInProgress || isDragging
    LaunchedEffect(isScrollActive, isScrollable, alwaysShowThumb, hideDelayMillis) {
        if (!isScrollable) {
            isVisible = false
        } else if (alwaysShowThumb || isScrollActive) {
            isVisible = true
        } else {
            delay(hideDelayMillis.coerceAtLeast(0L))
            isVisible = false
        }
    }

    val overlayAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = if (isVisible) KlickMotion.surfaceEnterSpec() else KlickMotion.surfaceExitSpec(),
        label = "klickFastScrollerAlpha",
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (isDragging) 12.dp else 9.dp,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickFastScrollerThumbWidth",
    )
    val thumbFillColor by animateColorAsState(
        targetValue = if (isDragging) accentColor else colors.surfaceElevated,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickFastScrollerThumbColor",
    )

    val activeProgress = if (isDragging) dragFraction else scrollMetrics.progress
    val thumbOffsetPx = calculateKlickFastScrollThumbOffsetPx(
        progress = activeProgress,
        trackHeightPx = trackHeightPx,
        thumbHeightPx = thumbHeightPx,
    )

    val currentIndex by remember(adapter) {
        derivedStateOf { adapter.firstVisibleItemIndex }
    }
    val resolvedBubbleText = if (isDragging && bubbleLabel != null) {
        bubbleLabel(currentIndex)?.takeIf { it.isNotBlank() }
    } else {
        null
    }
    var lastBubbleText by remember { mutableStateOf("") }
    if (!resolvedBubbleText.isNullOrBlank()) {
        lastBubbleText = resolvedBubbleText
    }
    val showBubble = isDragging && isScrollable && resolvedBubbleText != null

    val latestMetrics by rememberUpdatedState(scrollMetrics)
    val latestTotalCount by rememberUpdatedState(adapter.totalItemsCount)
    val latestCanInteract by rememberUpdatedState(isScrollable && isVisible)

    Box(
        modifier = modifier
            .padding(contentPadding)
            .klickHardShadowOverflow(elevation.shadowOffset)
            .graphicsLayer { alpha = overlayAlpha }
            .absolutePadding(
                right = elevation.shadowOffset,
                bottom = elevation.shadowOffset,
            ),
        contentAlignment = Alignment.TopEnd,
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(touchStripWidth)
                .onSizeChanged { trackHeightPx = it.height.toFloat() }
                .pointerInput(adapter, thumbHeightPx) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (!latestCanInteract) return@awaitEachGesture
                        down.consume()
                        isDragging = true

                        fun updatePosition(pointerY: Float) {
                            val nextFraction = calculateKlickFastScrollDragFraction(
                                pointerY = pointerY,
                                thumbHeightPx = thumbHeightPx,
                                trackHeightPx = size.height.toFloat(),
                            )
                            dragFraction = nextFraction
                            val metricsSnapshot = latestMetrics
                            val (targetIndex, targetOffset) = calculateKlickFastScrollTargetPosition(
                                fraction = nextFraction,
                                totalItemsCount = latestTotalCount,
                                maxScrollableItems = metricsSnapshot.maxScrollableItems,
                                itemStridePx = metricsSnapshot.itemStridePx,
                                lanes = metricsSnapshot.lanes,
                            )
                            scope.launch {
                                adapter.scrollToItem(targetIndex, targetOffset)
                            }
                        }

                        updatePosition(down.position.y)

                        var pointerId = down.id
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == pointerId }
                                ?: event.changes.firstOrNull()
                                ?: break
                            pointerId = change.id
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            if (change.position.y != change.previousPosition.y) {
                                change.consume()
                                updatePosition(change.position.y)
                            }
                        }
                        isDragging = false
                    }
                },
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 4.dp)
                    .width(6.dp)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(colors.outline.copy(alpha = 0.14f)),
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset { IntOffset(x = 0, y = thumbOffsetPx.roundToInt()) }
                    .padding(end = 3.dp)
                    .width(thumbWidth)
                    .height(thumbHeight)
                    .clip(CircleShape)
                    .background(thumbFillColor)
                    .border(elevation.borderWidth, colors.outlineStrong, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(14.dp)
                        .clip(CircleShape)
                        .background(colors.contentColorFor(thumbFillColor).copy(alpha = 0.72f)),
                )
            }
        }

        val maxBubbleY = (trackHeightPx.roundToInt() - bubbleHeightPx).coerceAtLeast(0)
        val bubbleY = ((thumbOffsetPx + thumbHeightPx * 0.5f) - bubbleHeightPx * 0.5f)
            .roundToInt()
            .coerceIn(0, maxBubbleY)

        KlickShadowSafeAnimatedVisibility(
            visible = showBubble,
            shadowOffset = elevation.shadowOffset,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = touchStripWidth + 6.dp)
                .offset { IntOffset(x = 0, y = bubbleY) }
                .onSizeChanged { bubbleHeightPx = it.height },
            enter = fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) +
                scaleIn(
                    initialScale = 0.88f,
                    transformOrigin = TransformOrigin(if (isRtl) 0f else 1f, 0.5f),
                    animationSpec = KlickMotion.surfaceEnterSpec(),
                ),
            exit = fadeOut(animationSpec = KlickMotion.surfaceExitSpec()) +
                scaleOut(
                    targetScale = 0.92f,
                    transformOrigin = TransformOrigin(if (isRtl) 0f else 1f, 0.5f),
                    animationSpec = KlickMotion.surfaceExitSpec(),
                ),
            label = "klickFastScrollerBubble",
        ) {
            val contentColor = colors.contentColorFor(accentColor)
            KlickSurface(
                shape = KlickTheme.shapes.medium,
                backgroundColor = accentColor,
                contentColor = contentColor,
                borderColor = colors.borderColorFor(accentColor),
                shadowEnabled = true,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            ) {
                KlickText(
                    text = resolvedBubbleText ?: lastBubbleText,
                    style = KlickTextStyle.LabelLarge,
                    color = contentColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview(name = "KlickVerticalFastScroller Light", showBackground = true)
@Composable
private fun KlickVerticalFastScrollerLightPreview() {
    KlickVerticalFastScrollerPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickVerticalFastScroller Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickVerticalFastScrollerDarkPreview() {
    KlickVerticalFastScrollerPreviewContent(darkTheme = true)
}

@Composable
private fun KlickVerticalFastScrollerPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val listState = rememberLazyListState()
        val items = remember { (1..40).map { "第 ${it.toString().padStart(2, '0')} 话" } }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(KlickTheme.colors.canvas)
                .padding(12.dp),
        ) {
            KlickVerticalFastScroller(
                listState = listState,
                alwaysShowThumb = true,
                bubbleLabel = { idx -> items.getOrNull(idx) },
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(items) { label ->
                        KlickListItem(
                            headline = label,
                            supportingText = "快速滚动轨道始终显示（Preview）",
                        )
                    }
                }
            }
        }
    }
}
