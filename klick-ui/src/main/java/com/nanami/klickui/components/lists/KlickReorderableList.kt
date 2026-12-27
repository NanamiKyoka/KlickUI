package com.nanami.klickui.components.lists

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.nanami.klickui.R
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.abs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class KlickReorderDragMode {
    HandleAndLongPress,
    HandleOnly,
    LongPressItem,
}

fun <T> List<T>.klickReordered(
    fromIndex: Int,
    toIndex: Int,
): List<T> {
    if (fromIndex == toIndex || fromIndex !in indices || toIndex !in indices) {
        return toList()
    }
    val mutable = toMutableList()
    val moved = mutable.removeAt(fromIndex)
    mutable.add(toIndex, moved)
    return mutable.toList()
}

@Immutable
internal data class KlickReorderVisibleItem(
    val key: Any,
    val layoutIndex: Int,
    val logicalIndex: Int,
    val offset: Int,
    val size: Int,
) {
    val end: Int get() = offset + size
    val center: Float get() = offset + size * 0.5f
}

internal fun resolveKlickReorderTarget(
    draggedKey: Any,
    dragOffsetPx: Float,
    visibleItems: List<KlickReorderVisibleItem>,
    hysteresisPx: Float = 0f,
    canDragOver: ((fromIndex: Int, toIndex: Int) -> Boolean)? = null,
): KlickReorderVisibleItem? {
    if (dragOffsetPx == 0f || visibleItems.size < 2) return null
    val dragged = visibleItems.firstOrNull { it.key == draggedKey } ?: return null
    val safeHysteresis = hysteresisPx.coerceAtLeast(0f)
    val dragTop = dragged.offset + dragOffsetPx
    val dragBottom = dragTop + dragged.size

    return if (dragOffsetPx > 0f) {
        var best: KlickReorderVisibleItem? = null
        for (item in visibleItems) {
            if (item.layoutIndex <= dragged.layoutIndex) continue
            if (dragBottom > item.center + safeHysteresis) {
                if (canDragOver == null || canDragOver(dragged.logicalIndex, item.logicalIndex)) {
                    if (best == null || item.layoutIndex > best.layoutIndex) {
                        best = item
                    }
                }
            }
        }
        best
    } else {
        var best: KlickReorderVisibleItem? = null
        for (item in visibleItems) {
            if (item.layoutIndex >= dragged.layoutIndex) continue
            if (dragTop < item.center - safeHysteresis) {
                if (canDragOver == null || canDragOver(dragged.logicalIndex, item.logicalIndex)) {
                    if (best == null || item.layoutIndex < best.layoutIndex) {
                        best = item
                    }
                }
            }
        }
        best
    }
}

internal fun calculateKlickReorderCompensatedOffsetPx(
    currentDragOffsetPx: Float,
    oldItemOffsetPx: Int,
    newItemOffsetPx: Int,
): Float = currentDragOffsetPx + (oldItemOffsetPx - newItemOffsetPx).toFloat()

internal fun calculateKlickReorderEdgeAutoScrollPxPerSec(
    dragTopPx: Float,
    dragBottomPx: Float,
    viewportStartPx: Float,
    viewportEndPx: Float,
    edgeThresholdPx: Float,
    maxSpeedPxPerSec: Float,
): Float {
    if (edgeThresholdPx <= 0f || maxSpeedPxPerSec <= 0f || viewportEndPx <= viewportStartPx) {
        return 0f
    }
    val topPenetration = (viewportStartPx + edgeThresholdPx - dragTopPx).coerceAtLeast(0f)
    val bottomPenetration = (dragBottomPx - (viewportEndPx - edgeThresholdPx)).coerceAtLeast(0f)
    if (topPenetration <= 0f && bottomPenetration <= 0f) return 0f

    return when {
        topPenetration > bottomPenetration -> {
            val fraction = (topPenetration / edgeThresholdPx).coerceIn(0f, 1f)
            -(fraction * fraction * maxSpeedPxPerSec)
        }

        bottomPenetration > topPenetration -> {
            val fraction = (bottomPenetration / edgeThresholdPx).coerceIn(0f, 1f)
            fraction * fraction * maxSpeedPxPerSec
        }

        else -> 0f
    }
}

internal fun resolveKlickReorderAdjacentMove(
    currentIndex: Int,
    itemCount: Int,
    delta: Int,
    canDragOver: ((fromIndex: Int, toIndex: Int) -> Boolean)? = null,
): Int? {
    if (delta == 0 || itemCount <= 1 || currentIndex !in 0 until itemCount) return null
    val step = if (delta > 0) 1 else -1
    var candidate = currentIndex + step
    while (candidate in 0 until itemCount) {
        if (canDragOver == null || canDragOver(currentIndex, candidate)) {
            return candidate
        }
        candidate += step
    }
    return null
}

internal fun remapKlickReorderLogicalIndicesAfterMove(
    logicalIndexByKey: MutableMap<Any, Int>,
    fromIndex: Int,
    toIndex: Int,
) {
    if (fromIndex == toIndex) return
    val updates = ArrayList<Pair<Any, Int>>(logicalIndexByKey.size)
    for ((key, index) in logicalIndexByKey) {
        val next = when {
            index == fromIndex -> toIndex
            fromIndex < toIndex && index in (fromIndex + 1)..toIndex -> index - 1
            fromIndex > toIndex && index in toIndex until fromIndex -> index + 1
            else -> index
        }
        if (next != index) {
            updates.add(key to next)
        }
    }
    for ((key, next) in updates) {
        logicalIndexByKey[key] = next
    }
}

@Stable
class KlickReorderableListState internal constructor(
    val lazyListState: LazyListState,
    private val scope: CoroutineScope,
    private val onMoveProvider: () -> (fromIndex: Int, toIndex: Int) -> Unit,
    private val canDragOverProvider: () -> ((fromIndex: Int, toIndex: Int) -> Boolean)?,
    private val onDragStartProvider: () -> ((index: Int, key: Any) -> Unit)?,
    private val onDragEndProvider: () -> ((fromIndex: Int, toIndex: Int) -> Unit)?,
) {
    private val registeredLogicalIndices = mutableMapOf<Any, Int>()
    private val settleAnimatable = Animatable(0f)
    private var settleJob: Job? = null
    private var autoScrollJob: Job? = null

    internal var edgeAutoScrollThresholdPx: Float = 0f
    internal var maxAutoScrollSpeedPxPerSec: Float = 0f
    internal var swapHysteresisPx: Float = 0f
    internal var listCanDragOverOverride: ((fromIndex: Int, toIndex: Int) -> Boolean)? = null

    private var dragStartLogicalIndex: Int? = null
    private var lastKnownLayoutOffsetPx: Int? = null
    private var lastKnownItemSizePx: Int = 0
    private var pendingSwapLayoutIndex: Int? = null
    private var pendingSwapTimestampNanos: Long = 0L

    var draggedItemKey: Any? by mutableStateOf(null)
        private set

    var draggedItemIndex: Int? by mutableStateOf(null)
        private set

    var draggedItemOffsetPx: Float by mutableFloatStateOf(0f)
        private set

    var settlingItemKey: Any? by mutableStateOf(null)
        private set

    val settlingItemOffsetPx: Float
        get() = settleAnimatable.value

    val isDragging: Boolean
        get() = draggedItemKey != null

    internal fun registerItem(key: Any, logicalIndex: Int) {
        registeredLogicalIndices[key] = logicalIndex
        if (draggedItemKey == key) {
            draggedItemIndex = logicalIndex
        }
    }

    internal fun unregisterItem(key: Any, expectedLogicalIndex: Int) {
        if (draggedItemKey == key) return
        if (registeredLogicalIndices[key] == expectedLogicalIndex) {
            registeredLogicalIndices.remove(key)
        }
    }

    internal fun effectiveCanDragOver(): ((fromIndex: Int, toIndex: Int) -> Boolean)? {
        val stateRule = canDragOverProvider()
        val listRule = listCanDragOverOverride
        return when {
            stateRule == null -> listRule
            listRule == null || stateRule === listRule -> stateRule
            else -> { from, to -> stateRule(from, to) && listRule(from, to) }
        }
    }

    internal fun startDrag(itemKey: Any): Boolean {
        if (draggedItemKey != null) return false
        val info = findVisibleItemInfo(itemKey) ?: return false
        val logicalIndex = registeredLogicalIndices[itemKey] ?: info.index

        settleJob?.cancel()
        settleJob = null
        settlingItemKey = null

        draggedItemKey = itemKey
        draggedItemIndex = logicalIndex
        dragStartLogicalIndex = logicalIndex
        draggedItemOffsetPx = 0f
        lastKnownLayoutOffsetPx = info.offset
        lastKnownItemSizePx = info.size
        pendingSwapLayoutIndex = null
        pendingSwapTimestampNanos = 0L

        onDragStartProvider()?.invoke(logicalIndex, itemKey)
        startAutoScrollLoop()
        return true
    }

    internal fun onDragDelta(deltaY: Float) {
        if (draggedItemKey == null || deltaY == 0f) return
        syncDraggedLayoutOffset()
        draggedItemOffsetPx += deltaY
        checkAndPerformSwap()
    }

    internal fun endDrag() {
        finishDrag(notifyEnd = true)
    }

    internal fun cancelDrag() {
        finishDrag(notifyEnd = true)
    }

    internal fun moveItemByDelta(
        currentLogicalIndex: Int,
        itemCount: Int,
        delta: Int,
    ): Boolean {
        if (isDragging) return false
        val targetIndex = resolveKlickReorderAdjacentMove(
            currentIndex = currentLogicalIndex,
            itemCount = itemCount,
            delta = delta,
            canDragOver = effectiveCanDragOver(),
        ) ?: return false
        onMoveProvider().invoke(currentLogicalIndex, targetIndex)
        remapKlickReorderLogicalIndicesAfterMove(
            logicalIndexByKey = registeredLogicalIndices,
            fromIndex = currentLogicalIndex,
            toIndex = targetIndex,
        )
        return true
    }

    internal fun canMoveItemByDelta(
        currentLogicalIndex: Int,
        itemCount: Int,
        delta: Int,
    ): Boolean = resolveKlickReorderAdjacentMove(
        currentIndex = currentLogicalIndex,
        itemCount = itemCount,
        delta = delta,
        canDragOver = effectiveCanDragOver(),
    ) != null

    private fun finishDrag(notifyEnd: Boolean) {
        val activeKey = draggedItemKey ?: return
        val startIndex = dragStartLogicalIndex
        val finalIndex = draggedItemIndex
        val remainingOffset = draggedItemOffsetPx

        autoScrollJob?.cancel()
        autoScrollJob = null
        draggedItemKey = null
        draggedItemIndex = null
        dragStartLogicalIndex = null
        draggedItemOffsetPx = 0f
        lastKnownLayoutOffsetPx = null
        pendingSwapLayoutIndex = null

        if (notifyEnd && startIndex != null && finalIndex != null) {
            onDragEndProvider()?.invoke(startIndex, finalIndex)
        }

        if (abs(remainingOffset) > 0.5f) {
            settlingItemKey = activeKey
            settleJob?.cancel()
            settleJob = scope.launch {
                try {
                    settleAnimatable.snapTo(remainingOffset)
                    settleAnimatable.animateTo(
                        targetValue = 0f,
                        animationSpec = KlickMotion.navPillSlideSpec(),
                    )
                } finally {
                    if (settlingItemKey == activeKey) {
                        settlingItemKey = null
                    }
                }
            }
        }
    }

    private fun findVisibleItemInfo(key: Any): LazyListItemInfo? =
        lazyListState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }

    private fun buildVisibleReorderItems(): List<KlickReorderVisibleItem> {
        val raw = lazyListState.layoutInfo.visibleItemsInfo
        if (raw.isEmpty()) return emptyList()
        val result = ArrayList<KlickReorderVisibleItem>(raw.size)
        for (info in raw) {
            val logicalIndex = registeredLogicalIndices[info.key] ?: continue
            result.add(
                KlickReorderVisibleItem(
                    key = info.key,
                    layoutIndex = info.index,
                    logicalIndex = logicalIndex,
                    offset = info.offset,
                    size = info.size,
                ),
            )
        }
        return result
    }

    private fun syncDraggedLayoutOffset(): LazyListItemInfo? {
        val key = draggedItemKey ?: return null
        val info = findVisibleItemInfo(key) ?: return null
        val prevOffset = lastKnownLayoutOffsetPx
        if (prevOffset != null && prevOffset != info.offset) {
            draggedItemOffsetPx = calculateKlickReorderCompensatedOffsetPx(
                currentDragOffsetPx = draggedItemOffsetPx,
                oldItemOffsetPx = prevOffset,
                newItemOffsetPx = info.offset,
            )
        }
        lastKnownLayoutOffsetPx = info.offset
        lastKnownItemSizePx = info.size
        if (pendingSwapLayoutIndex == info.index) {
            pendingSwapLayoutIndex = null
        }
        return info
    }

    private fun checkAndPerformSwap() {
        val key = draggedItemKey ?: return
        val info = syncDraggedLayoutOffset() ?: return

        val pending = pendingSwapLayoutIndex
        if (pending != null && info.index != pending) {
            val elapsedNanos = System.nanoTime() - pendingSwapTimestampNanos
            if (elapsedNanos < 40_000_000L) {
                return
            }
            pendingSwapLayoutIndex = null
        }

        val visibleItems = buildVisibleReorderItems()
        val target = resolveKlickReorderTarget(
            draggedKey = key,
            dragOffsetPx = draggedItemOffsetPx,
            visibleItems = visibleItems,
            hysteresisPx = swapHysteresisPx,
            canDragOver = effectiveCanDragOver(),
        ) ?: return

        val dragged = visibleItems.firstOrNull { it.key == key } ?: return
        if (dragged.logicalIndex == target.logicalIndex) return

        val firstVisibleIndex = lazyListState.firstVisibleItemIndex
        val firstVisibleOffset = lazyListState.firstVisibleItemScrollOffset
        val touchesViewportAnchor =
            dragged.layoutIndex == firstVisibleIndex || target.layoutIndex == firstVisibleIndex

        onMoveProvider().invoke(dragged.logicalIndex, target.logicalIndex)
        remapKlickReorderLogicalIndicesAfterMove(
            logicalIndexByKey = registeredLogicalIndices,
            fromIndex = dragged.logicalIndex,
            toIndex = target.logicalIndex,
        )
        draggedItemIndex = target.logicalIndex
        pendingSwapLayoutIndex = target.layoutIndex
        pendingSwapTimestampNanos = System.nanoTime()

        if (touchesViewportAnchor) {
            lazyListState.requestScrollToItem(firstVisibleIndex, firstVisibleOffset)
        }
    }

    private fun startAutoScrollLoop() {
        autoScrollJob?.cancel()
        autoScrollJob = scope.launch {
            var lastFrameNanos = withFrameNanos { it }
            while (isActive && draggedItemKey != null) {
                val frameNanos = withFrameNanos { it }
                val dtSec = ((frameNanos - lastFrameNanos).coerceIn(0L, 50_000_000L)) / 1_000_000_000f
                lastFrameNanos = frameNanos

                if (draggedItemKey == null) break
                val info = syncDraggedLayoutOffset() ?: continue
                val layoutInfo = lazyListState.layoutInfo
                val dragTop = info.offset + draggedItemOffsetPx
                val dragBottom = dragTop + info.size

                val speedPxPerSec = calculateKlickReorderEdgeAutoScrollPxPerSec(
                    dragTopPx = dragTop,
                    dragBottomPx = dragBottom,
                    viewportStartPx = layoutInfo.viewportStartOffset.toFloat(),
                    viewportEndPx = layoutInfo.viewportEndOffset.toFloat(),
                    edgeThresholdPx = edgeAutoScrollThresholdPx,
                    maxSpeedPxPerSec = maxAutoScrollSpeedPxPerSec,
                )

                val canScroll = (speedPxPerSec < 0f && lazyListState.canScrollBackward) ||
                    (speedPxPerSec > 0f && lazyListState.canScrollForward)
                if (canScroll && dtSec > 0f) {
                    val consumed = lazyListState.scrollBy(speedPxPerSec * dtSec)
                    if (abs(consumed) > 0.01f) {
                        syncDraggedLayoutOffset()
                        checkAndPerformSwap()
                    }
                }
            }
        }
    }
}

@Composable
fun rememberKlickReorderableListState(
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    lazyListState: LazyListState = rememberLazyListState(),
    canDragOver: ((fromIndex: Int, toIndex: Int) -> Boolean)? = null,
    onDragStart: ((index: Int, key: Any) -> Unit)? = null,
    onDragEnd: ((fromIndex: Int, toIndex: Int) -> Unit)? = null,
    edgeAutoScrollThreshold: Dp = 56.dp,
    maxAutoScrollSpeed: Dp = 720.dp,
): KlickReorderableListState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val currentOnMove by rememberUpdatedState(onMove)
    val currentCanDragOver by rememberUpdatedState(canDragOver)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

    val state = remember(lazyListState, scope) {
        KlickReorderableListState(
            lazyListState = lazyListState,
            scope = scope,
            onMoveProvider = { currentOnMove },
            canDragOverProvider = { currentCanDragOver },
            onDragStartProvider = { currentOnDragStart },
            onDragEndProvider = { currentOnDragEnd },
        )
    }

    val thresholdPx = with(density) { edgeAutoScrollThreshold.coerceAtLeast(0.dp).toPx() }
    val maxSpeedPx = with(density) { maxAutoScrollSpeed.coerceAtLeast(0.dp).toPx() }
    val hysteresisPx = with(density) { 4.dp.toPx() }

    SideEffect {
        state.edgeAutoScrollThresholdPx = thresholdPx
        state.maxAutoScrollSpeedPxPerSec = maxSpeedPx
        state.swapHysteresisPx = hysteresisPx
    }

    return state
}

@Stable
interface KlickReorderableItemScope {
    val isDragging: Boolean
    val isSettling: Boolean
    val index: Int
    val itemCount: Int
    val canMoveUp: Boolean
    val canMoveDown: Boolean

    fun Modifier.reorderDragHandle(enabled: Boolean = true): Modifier

    fun Modifier.reorderLongPressHandle(enabled: Boolean = true): Modifier

    fun moveUp(): Boolean

    fun moveDown(): Boolean
}

@Stable
private class KlickReorderableItemScopeImpl(
    private val state: KlickReorderableListState,
    private val itemKey: Any,
    private val dragMode: KlickReorderDragMode,
    private val itemEnabled: Boolean,
    private val performHaptic: () -> Unit,
    override val isDragging: Boolean,
    override val isSettling: Boolean,
    override val index: Int,
    override val itemCount: Int,
    override val canMoveUp: Boolean,
    override val canMoveDown: Boolean,
) : KlickReorderableItemScope {

    override fun Modifier.reorderDragHandle(enabled: Boolean): Modifier {
        val active = enabled && itemEnabled && itemCount > 1 && dragMode != KlickReorderDragMode.LongPressItem
        if (!active) return this
        return this.pointerInput(state, itemKey, active) {
            val slop = viewConfiguration.touchSlop * 0.5f
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (state.isDragging) return@awaitEachGesture
                var pointerId: PointerId = down.id
                var totalY = 0f
                var started = false

                while (!started) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == pointerId }
                        ?: event.changes.firstOrNull { it.pressed }
                        ?: return@awaitEachGesture
                    pointerId = change.id
                    if (!change.pressed || change.isConsumed) return@awaitEachGesture

                    totalY += change.positionChange().y
                    if (abs(totalY) >= slop) {
                        if (!state.startDrag(itemKey)) return@awaitEachGesture
                        performHaptic()
                        change.consume()
                        started = true
                        state.onDragDelta(totalY)
                    }
                }

                try {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId }
                            ?: event.changes.firstOrNull { it.pressed }
                        if (change == null || !change.pressed) {
                            state.endDrag()
                            break
                        }
                        pointerId = change.id
                        val deltaY = change.positionChange().y
                        change.consume()
                        if (deltaY != 0f) {
                            state.onDragDelta(deltaY)
                        }
                    }
                } catch (e: CancellationException) {
                    state.cancelDrag()
                    throw e
                }
            }
        }
    }

    override fun Modifier.reorderLongPressHandle(enabled: Boolean): Modifier {
        val active = enabled && itemEnabled && itemCount > 1 && dragMode != KlickReorderDragMode.HandleOnly
        if (!active) return this
        return this.pointerInput(state, itemKey, active) {
            detectDragGesturesAfterLongPress(
                onDragStart = {
                    if (state.startDrag(itemKey)) {
                        performHaptic()
                    }
                },
                onDrag = { change, dragAmount ->
                    if (state.draggedItemKey == itemKey) {
                        change.consume()
                        state.onDragDelta(dragAmount.y)
                    }
                },
                onDragEnd = {
                    if (state.draggedItemKey == itemKey) {
                        state.endDrag()
                    }
                },
                onDragCancel = {
                    if (state.draggedItemKey == itemKey) {
                        state.cancelDrag()
                    }
                },
            )
        }
    }

    override fun moveUp(): Boolean {
        if (!itemEnabled) return false
        return state.moveItemByDelta(currentLogicalIndex = index, itemCount = itemCount, delta = -1)
    }

    override fun moveDown(): Boolean {
        if (!itemEnabled) return false
        return state.moveItemByDelta(currentLogicalIndex = index, itemCount = itemCount, delta = 1)
    }
}

@Composable
fun KlickReorderableItemScope.KlickReorderDragHandle(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
) {
    val colors = KlickTheme.colors
    val shapes = KlickTheme.shapes
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    var keyboardGrabbed by remember { mutableStateOf(false) }

    LaunchedEffect(isFocused, enabled) {
        if (!isFocused || !enabled) {
            keyboardGrabbed = false
        }
    }

    val resolvedDescription = contentDescription ?: stringResource(R.string.klick_reorder_drag_handle)
    val positionState = stringResource(
        R.string.klick_reorder_position,
        (index + 1).coerceAtLeast(1),
        itemCount.coerceAtLeast(1),
    )
    val grabbedState = stringResource(R.string.klick_reorder_grabbed)
    val moveUpLabel = stringResource(R.string.klick_reorder_move_up)
    val moveDownLabel = stringResource(R.string.klick_reorder_move_down)

    val isActive = isDragging || keyboardGrabbed
    val activeBg = accent.resolve(colors)
    val bgColor = when {
        !enabled -> Color.Transparent
        isActive -> activeBg
        else -> colors.surfaceSubtle
    }
    val iconTint = when {
        !enabled -> colors.onSurfaceDisabled
        isActive -> colors.contentColorFor(activeBg)
        else -> colors.onSurfaceMuted
    }
    val shape = shapes.small

    val currentCanMoveUp by rememberUpdatedState(canMoveUp)
    val currentCanMoveDown by rememberUpdatedState(canMoveDown)
    val currentMoveUp by rememberUpdatedState(::moveUp)
    val currentMoveDown by rememberUpdatedState(::moveDown)

    Box(
        modifier = modifier
            .size(36.dp)
            .clip(shape)
            .background(bgColor)
            .then(
                when {
                    enabled && isFocused -> Modifier.border(2.dp, colors.outlineFocus, shape)
                    enabled && isActive -> Modifier.border(KlickTheme.elevation.borderWidth, colors.borderColorFor(activeBg), shape)
                    else -> Modifier
                },
            )
            .focusable(enabled = enabled, interactionSource = interactionSource)
            .onKeyEvent { keyEvent ->
                if (!enabled || keyEvent.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (keyEvent.key) {
                    Key.Spacebar, Key.Enter -> {
                        if (itemCount > 1) {
                            keyboardGrabbed = !keyboardGrabbed
                            true
                        } else {
                            false
                        }
                    }

                    Key.Escape -> {
                        if (keyboardGrabbed) {
                            keyboardGrabbed = false
                            true
                        } else {
                            false
                        }
                    }

                    Key.DirectionUp -> {
                        if (keyboardGrabbed || keyEvent.isAltPressed || keyEvent.isShiftPressed) {
                            currentMoveUp()
                            true
                        } else {
                            false
                        }
                    }

                    Key.DirectionDown -> {
                        if (keyboardGrabbed || keyEvent.isAltPressed || keyEvent.isShiftPressed) {
                            currentMoveDown()
                            true
                        } else {
                            false
                        }
                    }

                    else -> false
                }
            }
            .reorderDragHandle(enabled = enabled)
            .semantics {
                this.contentDescription = resolvedDescription
                stateDescription = if (keyboardGrabbed) grabbedState else positionState
                if (!enabled) disabled()
                if (enabled) {
                    val actions = buildList {
                        if (currentCanMoveUp) {
                            add(CustomAccessibilityAction(moveUpLabel) { currentMoveUp() })
                        }
                        if (currentCanMoveDown) {
                            add(CustomAccessibilityAction(moveDownLabel) { currentMoveDown() })
                        }
                    }
                    if (actions.isNotEmpty()) {
                        customActions = actions
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        KlickIcon(
            imageVector = KlickIcons.DragHandle,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun LazyItemScope.KlickReorderableItem(
    state: KlickReorderableListState,
    itemKey: Any,
    index: Int,
    itemCount: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    dragMode: KlickReorderDragMode = KlickReorderDragMode.HandleAndLongPress,
    itemShape: Shape = KlickTheme.shapes.medium,
    dragAccent: KlickAccent = KlickAccent.Primary,
    showDragElevation: Boolean = true,
    content: @Composable KlickReorderableItemScope.() -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val performHaptic = remember(haptic) {
        { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
    }

    SideEffect {
        state.registerItem(itemKey, index)
    }
    DisposableEffect(state, itemKey, index) {
        onDispose {
            state.unregisterItem(itemKey, index)
        }
    }

    val isDragging = state.draggedItemKey == itemKey
    val isSettling = state.settlingItemKey == itemKey
    val canMoveUp = enabled && state.canMoveItemByDelta(index, itemCount, delta = -1)
    val canMoveDown = enabled && state.canMoveItemByDelta(index, itemCount, delta = 1)

    val itemScope = remember(
        state,
        itemKey,
        dragMode,
        enabled,
        performHaptic,
        isDragging,
        isSettling,
        index,
        itemCount,
        canMoveUp,
        canMoveDown,
    ) {
        KlickReorderableItemScopeImpl(
            state = state,
            itemKey = itemKey,
            dragMode = dragMode,
            itemEnabled = enabled,
            performHaptic = performHaptic,
            isDragging = isDragging,
            isSettling = isSettling,
            index = index,
            itemCount = itemCount,
            canMoveUp = canMoveUp,
            canMoveDown = canMoveDown,
        )
    }

    val placementModifier = if (isDragging || isSettling) {
        Modifier
    } else {
        Modifier.animateItem(
            fadeInSpec = null,
            placementSpec = KlickMotion.navPillSlideSpec(),
            fadeOutSpec = null,
        )
    }

    val longPressAutoModifier = if (enabled && dragMode != KlickReorderDragMode.HandleOnly) {
        with(itemScope) { Modifier.reorderLongPressHandle(enabled = true) }
    } else {
        Modifier
    }

    KlickReorderableItemContainer(
        state = state,
        isDragging = isDragging,
        isSettling = isSettling,
        canMoveUp = canMoveUp,
        canMoveDown = canMoveDown,
        enabled = enabled,
        itemShape = itemShape,
        dragAccent = dragAccent,
        showDragElevation = showDragElevation,
        onMoveUp = { itemScope.moveUp() },
        onMoveDown = { itemScope.moveDown() },
        modifier = modifier
            .then(placementModifier)
            .then(longPressAutoModifier),
    ) {
        itemScope.content()
    }
}

@Composable
private fun KlickReorderableItemContainer(
    state: KlickReorderableListState,
    isDragging: Boolean,
    isSettling: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    enabled: Boolean,
    itemShape: Shape,
    dragAccent: KlickAccent,
    showDragElevation: Boolean,
    onMoveUp: () -> Boolean,
    onMoveDown: () -> Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val moveUpLabel = stringResource(R.string.klick_reorder_move_up)
    val moveDownLabel = stringResource(R.string.klick_reorder_move_down)

    val liftDp by animateDpAsState(
        targetValue = if (isDragging && showDragElevation) 2.dp else 0.dp,
        animationSpec = KlickMotion.pressSpec(isDragging),
        label = "klickReorderLift",
    )
    val extraShadowDp by animateDpAsState(
        targetValue = if (isDragging && showDragElevation) elevation.shadowOffset + 4.dp else 0.dp,
        animationSpec = KlickMotion.pressSpec(isDragging),
        label = "klickReorderShadow",
    )
    val liftPx = with(density) { liftDp.toPx() }
    val shadowColor = colors.shadow
    val highlightColor = dragAccent.resolve(colors)
    val highlightBorderWidth = elevation.borderWidth + 0.5.dp

    val currentCanMoveUp by rememberUpdatedState(canMoveUp)
    val currentCanMoveDown by rememberUpdatedState(canMoveDown)
    val currentOnMoveUp by rememberUpdatedState(onMoveUp)
    val currentOnMoveDown by rememberUpdatedState(onMoveDown)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .zIndex(
                when {
                    isDragging -> 1f
                    isSettling -> 0.5f
                    else -> 0f
                },
            )
            .graphicsLayer {
                clip = false
                val dynamicOffsetY = when {
                    isDragging -> state.draggedItemOffsetPx
                    isSettling -> state.settlingItemOffsetPx
                    else -> 0f
                }
                translationX = -liftPx
                translationY = dynamicOffsetY - liftPx
            }
            .drawBehind {
                if (extraShadowDp > 0.dp) {
                    val shadowPx = extraShadowDp.toPx()
                    val outline = itemShape.createOutline(size, layoutDirection, this)
                    translate(left = shadowPx, top = shadowPx) {
                        when (outline) {
                            is Outline.Rectangle -> drawRect(color = shadowColor)
                            is Outline.Rounded -> {
                                val path = Path().apply { addOutline(outline) }
                                drawPath(path = path, color = shadowColor)
                            }
                            is Outline.Generic -> drawPath(path = outline.path, color = shadowColor)
                        }
                    }
                }
            }
            .drawWithContent {
                drawContent()
                if (isDragging && showDragElevation) {
                    val strokePx = highlightBorderWidth.toPx()
                    val outline = itemShape.createOutline(size, layoutDirection, this)
                    val path = Path().apply { addOutline(outline) }
                    drawPath(
                        path = path,
                        color = highlightColor,
                        style = Stroke(width = strokePx),
                    )
                }
            }
            .semantics {
                if (enabled) {
                    val actions = buildList {
                        if (currentCanMoveUp) {
                            add(CustomAccessibilityAction(moveUpLabel) { currentOnMoveUp() })
                        }
                        if (currentCanMoveDown) {
                            add(CustomAccessibilityAction(moveDownLabel) { currentOnMoveDown() })
                        }
                    }
                    if (actions.isNotEmpty()) {
                        customActions = actions
                    }
                }
            },
    ) {
        content()
    }
}

@Composable
fun <T> KlickReorderableList(
    items: List<T>,
    key: (item: T) -> Any,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
    canDragOver: ((fromIndex: Int, toIndex: Int) -> Boolean)? = null,
    state: KlickReorderableListState = rememberKlickReorderableListState(
        onMove = onMove,
        canDragOver = canDragOver,
    ),
    dragMode: KlickReorderDragMode = KlickReorderDragMode.HandleAndLongPress,
    enabled: Boolean = true,
    itemEnabled: (index: Int, item: T) -> Boolean = { _, _ -> true },
    contentPadding: PaddingValues = PaddingValues(
        horizontal = KlickTheme.spacing.pageMargin,
        vertical = KlickTheme.spacing.gutterSm,
    ),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(KlickTheme.spacing.gutterSm),
    itemShape: Shape = KlickTheme.shapes.medium,
    dragAccent: KlickAccent = KlickAccent.Primary,
    showDragElevation: Boolean = true,
    itemContent: @Composable KlickReorderableItemScope.(index: Int, item: T) -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    val elevation = KlickTheme.elevation
    val dragShadowMargin = if (showDragElevation) elevation.shadowOffset + 4.dp else elevation.shadowOffset
    val liftMargin = if (showDragElevation) 2.dp else 0.dp

    SideEffect {
        state.listCanDragOverOverride = canDragOver
    }

    val safeContentPadding = PaddingValues(
        start = contentPadding.calculateStartPadding(layoutDirection).coerceAtLeast(liftMargin),
        top = contentPadding.calculateTopPadding().coerceAtLeast(liftMargin),
        end = contentPadding.calculateEndPadding(layoutDirection).coerceAtLeast(dragShadowMargin),
        bottom = contentPadding.calculateBottomPadding().coerceAtLeast(dragShadowMargin),
    )

    LazyColumn(
        state = state.lazyListState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = safeContentPadding,
        verticalArrangement = verticalArrangement,
    ) {
        itemsIndexed(
            items = items,
            key = { _, item -> key(item) },
        ) { index, item ->
            val itemKey = key(item)
            KlickReorderableItem(
                state = state,
                itemKey = itemKey,
                index = index,
                itemCount = items.size,
                enabled = enabled && itemEnabled(index, item),
                dragMode = dragMode,
                itemShape = itemShape,
                dragAccent = dragAccent,
                showDragElevation = showDragElevation,
            ) {
                itemContent(index, item)
            }
        }
    }
}

@Preview(name = "KlickReorderableList Light", showBackground = true)
@Composable
private fun KlickReorderableListLightPreview() {
    KlickReorderableListPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickReorderableList Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickReorderableListDarkPreview() {
    KlickReorderableListPreviewContent(darkTheme = true)
}

@Composable
private fun KlickReorderableListPreviewContent(darkTheme: Boolean) {
    var rows by remember {
        mutableStateOf(
            listOf(
                "1" to "优先导出 PNG 原图",
                "2" to "嵌入 ICC 色彩配置",
                "3" to "生成 2x 预览缩略图",
                "4" to "归档至本地目录",
            ),
        )
    }

    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .height(320.dp),
        ) {
            KlickReorderableList(
                items = rows,
                key = { it.first },
                onMove = { from, to -> rows = rows.klickReordered(from, to) },
                dragAccent = KlickAccent.Yellow,
            ) { index, (id, title) ->
                KlickListItem(
                    headline = title,
                    supportingText = "序号 #${index + 1} · ID $id",
                    leading = {
                        KlickReorderDragHandle(accent = KlickAccent.Yellow)
                    },
                    trailing = {
                        KlickStatusBadge(text = "#${index + 1}", accent = KlickAccent.Mint)
                    },
                    onClick = {},
                )
            }
        }
    }
}
