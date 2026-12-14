package com.nanami.klickui.components.lists

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

internal const val KlickSwipeDefaultOvertravelDamping = 0.35f
internal const val KlickSwipeDefaultPositionalThreshold = 0.45f
internal const val KlickSwipeDefaultVelocityThresholdPxPerSec = 900f
private const val KlickSwipeHorizontalSlopBias = 1.25f

@Immutable
data class KlickSwipeAction(
    val label: String,
    val icon: ImageVector? = null,
    val containerColor: Color,
    val contentColor: Color,
    val onClick: () -> Unit,
)

enum class KlickSwipeActionValue {
    Closed,
    StartOpen,
    EndOpen,
}

internal fun calculateKlickSwipeOffset(
    rawOffsetPx: Float,
    startWidthPx: Float,
    endWidthPx: Float,
    maxOvertravelPx: Float,
    dampingFactor: Float = KlickSwipeDefaultOvertravelDamping,
): Float {
    val safeStart = startWidthPx.coerceAtLeast(0f)
    val safeEnd = endWidthPx.coerceAtLeast(0f)
    val safeMaxOvertravel = maxOvertravelPx.coerceAtLeast(0f)
    val safeDamping = dampingFactor.coerceIn(0f, 1f)

    return when {
        rawOffsetPx > 0f -> {
            if (safeStart <= 0f) {
                0f
            } else if (rawOffsetPx <= safeStart) {
                rawOffsetPx
            } else if (safeMaxOvertravel <= 0f || safeDamping <= 0f) {
                safeStart
            } else {
                val overshoot = rawOffsetPx - safeStart
                val damped = safeMaxOvertravel * (overshoot / (overshoot + safeMaxOvertravel / safeDamping))
                safeStart + damped
            }
        }

        rawOffsetPx < 0f -> {
            if (safeEnd <= 0f) {
                0f
            } else if (-rawOffsetPx <= safeEnd) {
                rawOffsetPx
            } else if (safeMaxOvertravel <= 0f || safeDamping <= 0f) {
                -safeEnd
            } else {
                val overshoot = -rawOffsetPx - safeEnd
                val damped = safeMaxOvertravel * (overshoot / (overshoot + safeMaxOvertravel / safeDamping))
                -(safeEnd + damped)
            }
        }

        else -> 0f
    }
}

internal fun invertKlickSwipeOffset(
    dampedOffsetPx: Float,
    startWidthPx: Float,
    endWidthPx: Float,
    maxOvertravelPx: Float,
    dampingFactor: Float = KlickSwipeDefaultOvertravelDamping,
): Float {
    val safeStart = startWidthPx.coerceAtLeast(0f)
    val safeEnd = endWidthPx.coerceAtLeast(0f)
    val safeMaxOvertravel = maxOvertravelPx.coerceAtLeast(0f)
    val safeDamping = dampingFactor.coerceIn(0f, 1f)

    return when {
        dampedOffsetPx > 0f -> {
            if (safeStart <= 0f) {
                0f
            } else if (dampedOffsetPx <= safeStart || safeMaxOvertravel <= 0f || safeDamping <= 0f) {
                dampedOffsetPx.coerceAtMost(safeStart)
            } else {
                val dampedOvershoot = (dampedOffsetPx - safeStart).coerceIn(0f, safeMaxOvertravel * 0.999f)
                val overshoot = (dampedOvershoot * (safeMaxOvertravel / safeDamping)) /
                    (safeMaxOvertravel - dampedOvershoot)
                safeStart + overshoot
            }
        }

        dampedOffsetPx < 0f -> {
            if (safeEnd <= 0f) {
                0f
            } else if (-dampedOffsetPx <= safeEnd || safeMaxOvertravel <= 0f || safeDamping <= 0f) {
                dampedOffsetPx.coerceAtLeast(-safeEnd)
            } else {
                val dampedOvershoot = (-dampedOffsetPx - safeEnd).coerceIn(0f, safeMaxOvertravel * 0.999f)
                val overshoot = (dampedOvershoot * (safeMaxOvertravel / safeDamping)) /
                    (safeMaxOvertravel - dampedOvershoot)
                -(safeEnd + overshoot)
            }
        }

        else -> 0f
    }
}

internal fun applyKlickSwipeDragDelta(
    currentOffsetPx: Float,
    deltaPx: Float,
    startWidthPx: Float,
    endWidthPx: Float,
    maxOvertravelPx: Float,
    dampingFactor: Float = KlickSwipeDefaultOvertravelDamping,
): Float {
    if (deltaPx == 0f) return currentOffsetPx
    val safeStart = startWidthPx.coerceAtLeast(0f)
    val safeEnd = endWidthPx.coerceAtLeast(0f)

    if (currentOffsetPx > safeStart && deltaPx < 0f) {
        val candidate = currentOffsetPx + deltaPx
        return if (candidate >= safeStart) {
            candidate
        } else {
            calculateKlickSwipeOffset(
                rawOffsetPx = candidate,
                startWidthPx = safeStart,
                endWidthPx = safeEnd,
                maxOvertravelPx = maxOvertravelPx,
                dampingFactor = dampingFactor,
            )
        }
    }

    if (currentOffsetPx < -safeEnd && deltaPx > 0f) {
        val candidate = currentOffsetPx + deltaPx
        return if (candidate <= -safeEnd) {
            candidate
        } else {
            calculateKlickSwipeOffset(
                rawOffsetPx = candidate,
                startWidthPx = safeStart,
                endWidthPx = safeEnd,
                maxOvertravelPx = maxOvertravelPx,
                dampingFactor = dampingFactor,
            )
        }
    }

    val rawBase = invertKlickSwipeOffset(
        dampedOffsetPx = currentOffsetPx,
        startWidthPx = safeStart,
        endWidthPx = safeEnd,
        maxOvertravelPx = maxOvertravelPx,
        dampingFactor = dampingFactor,
    )
    return calculateKlickSwipeOffset(
        rawOffsetPx = rawBase + deltaPx,
        startWidthPx = safeStart,
        endWidthPx = safeEnd,
        maxOvertravelPx = maxOvertravelPx,
        dampingFactor = dampingFactor,
    )
}

internal fun resolveKlickSwipeTargetValue(
    offsetPx: Float,
    velocityPxPerSec: Float,
    startWidthPx: Float,
    endWidthPx: Float,
    positionalThresholdFraction: Float = KlickSwipeDefaultPositionalThreshold,
    velocityThresholdPxPerSec: Float = KlickSwipeDefaultVelocityThresholdPxPerSec,
): KlickSwipeActionValue {
    val safeStart = startWidthPx.coerceAtLeast(0f)
    val safeEnd = endWidthPx.coerceAtLeast(0f)
    val fraction = positionalThresholdFraction.coerceIn(0f, 1f)
    val velThreshold = velocityThresholdPxPerSec.coerceAtLeast(0f)

    return when {
        offsetPx > 0f -> {
            if (safeStart <= 0f) {
                KlickSwipeActionValue.Closed
            } else if (velThreshold > 0f && velocityPxPerSec >= velThreshold) {
                KlickSwipeActionValue.StartOpen
            } else if (velThreshold > 0f && velocityPxPerSec <= -velThreshold) {
                KlickSwipeActionValue.Closed
            } else if (offsetPx >= safeStart * fraction) {
                KlickSwipeActionValue.StartOpen
            } else {
                KlickSwipeActionValue.Closed
            }
        }

        offsetPx < 0f -> {
            if (safeEnd <= 0f) {
                KlickSwipeActionValue.Closed
            } else if (velThreshold > 0f && velocityPxPerSec <= -velThreshold) {
                KlickSwipeActionValue.EndOpen
            } else if (velThreshold > 0f && velocityPxPerSec >= velThreshold) {
                KlickSwipeActionValue.Closed
            } else if (-offsetPx >= safeEnd * fraction) {
                KlickSwipeActionValue.EndOpen
            } else {
                KlickSwipeActionValue.Closed
            }
        }

        else -> {
            when {
                velThreshold > 0f && velocityPxPerSec >= velThreshold && safeStart > 0f ->
                    KlickSwipeActionValue.StartOpen
                velThreshold > 0f && velocityPxPerSec <= -velThreshold && safeEnd > 0f ->
                    KlickSwipeActionValue.EndOpen
                else -> KlickSwipeActionValue.Closed
            }
        }
    }
}

internal fun resolveKlickSwipeTargetOffsetPx(
    target: KlickSwipeActionValue,
    startWidthPx: Float,
    endWidthPx: Float,
): Float = when (target) {
    KlickSwipeActionValue.Closed -> 0f
    KlickSwipeActionValue.StartOpen -> startWidthPx.coerceAtLeast(0f)
    KlickSwipeActionValue.EndOpen -> -endWidthPx.coerceAtLeast(0f)
}

internal sealed interface KlickSwipeDragEvent {
    data class Delta(val deltaPx: Float) : KlickSwipeDragEvent
    data class End(val velocityPxPerSec: Float) : KlickSwipeDragEvent
    data object Cancel : KlickSwipeDragEvent
}

@Stable
class KlickSwipeActionState(
    initialValue: KlickSwipeActionValue = KlickSwipeActionValue.Closed,
) {
    private val mutatorMutex = MutatorMutex()
    private val offsetAnimatable = Animatable(0f)

    internal var startRevealWidthPx by mutableFloatStateOf(0f)
        private set
    internal var endRevealWidthPx by mutableFloatStateOf(0f)
        private set
    private var boundsInitialized by mutableStateOf(false)
    private var pendingTargetValue: KlickSwipeActionValue? =
        if (initialValue == KlickSwipeActionValue.Closed) null else initialValue

    var currentValue: KlickSwipeActionValue by mutableStateOf(initialValue)
        private set

    var targetValue: KlickSwipeActionValue by mutableStateOf(initialValue)
        private set

    var isDragging: Boolean by mutableStateOf(false)
        private set

    val offsetPx: Float
        get() = offsetAnimatable.value

    val isOpen: Boolean
        get() = currentValue != KlickSwipeActionValue.Closed || abs(offsetPx) > 0.5f

    val isAnimationRunning: Boolean
        get() = offsetAnimatable.isRunning

    suspend fun close() {
        animateTo(KlickSwipeActionValue.Closed)
    }

    suspend fun openStart() {
        animateTo(KlickSwipeActionValue.StartOpen)
    }

    suspend fun openEnd() {
        animateTo(KlickSwipeActionValue.EndOpen)
    }

    suspend fun animateTo(target: KlickSwipeActionValue) {
        mutatorMutex.mutate(MutatePriority.Default) {
            if (!boundsInitialized) {
                pendingTargetValue = target
                targetValue = target
                return@mutate
            }
            animateToInternal(target)
        }
    }

    internal suspend fun syncBounds(startWidthPx: Float, endWidthPx: Float) {
        val safeStart = startWidthPx.coerceAtLeast(0f)
        val safeEnd = endWidthPx.coerceAtLeast(0f)
        startRevealWidthPx = safeStart
        endRevealWidthPx = safeEnd

        if (!boundsInitialized) {
            boundsInitialized = true
            val initial = pendingTargetValue ?: currentValue
            pendingTargetValue = null
            val resolved = resolveAvailableTarget(initial, safeStart, safeEnd)
            targetValue = resolved
            currentValue = resolved
            offsetAnimatable.snapTo(resolveKlickSwipeTargetOffsetPx(resolved, safeStart, safeEnd))
            return
        }

        if (!isDragging && !isAnimationRunning) {
            val resolved = resolveAvailableTarget(currentValue, safeStart, safeEnd)
            val targetOffset = resolveKlickSwipeTargetOffsetPx(resolved, safeStart, safeEnd)
            currentValue = resolved
            targetValue = resolved
            if (abs(offsetAnimatable.value - targetOffset) > 0.5f) {
                offsetAnimatable.snapTo(targetOffset)
            }
        }
    }

    internal suspend fun runDragSession(
        events: Channel<KlickSwipeDragEvent>,
        startWidthPx: Float,
        endWidthPx: Float,
        maxOvertravelPx: Float,
        velocityThresholdPxPerSec: Float,
    ) {
        mutatorMutex.mutate(MutatePriority.UserInput) {
            isDragging = true
            try {
                for (event in events) {
                    when (event) {
                        is KlickSwipeDragEvent.Delta -> {
                            val next = applyKlickSwipeDragDelta(
                                currentOffsetPx = offsetAnimatable.value,
                                deltaPx = event.deltaPx,
                                startWidthPx = startWidthPx,
                                endWidthPx = endWidthPx,
                                maxOvertravelPx = maxOvertravelPx,
                            )
                            offsetAnimatable.snapTo(next)
                        }

                        is KlickSwipeDragEvent.End -> {
                            isDragging = false
                            val nextTarget = resolveKlickSwipeTargetValue(
                                offsetPx = offsetAnimatable.value,
                                velocityPxPerSec = event.velocityPxPerSec,
                                startWidthPx = startWidthPx,
                                endWidthPx = endWidthPx,
                                velocityThresholdPxPerSec = velocityThresholdPxPerSec,
                            )
                            animateToInternal(nextTarget)
                            return@mutate
                        }

                        KlickSwipeDragEvent.Cancel -> {
                            isDragging = false
                            val nextTarget = resolveKlickSwipeTargetValue(
                                offsetPx = offsetAnimatable.value,
                                velocityPxPerSec = 0f,
                                startWidthPx = startWidthPx,
                                endWidthPx = endWidthPx,
                                velocityThresholdPxPerSec = velocityThresholdPxPerSec,
                            )
                            animateToInternal(nextTarget)
                            return@mutate
                        }
                    }
                }
            } finally {
                isDragging = false
            }
        }
    }

    private suspend fun animateToInternal(target: KlickSwipeActionValue) {
        val resolved = resolveAvailableTarget(target, startRevealWidthPx, endRevealWidthPx)
        targetValue = resolved
        val targetOffset = resolveKlickSwipeTargetOffsetPx(resolved, startRevealWidthPx, endRevealWidthPx)
        if (abs(offsetAnimatable.value - targetOffset) > 0.5f) {
            val easing = if (resolved == KlickSwipeActionValue.Closed) {
                KlickMotion.StandardEasing
            } else {
                KlickMotion.SnappyBrakeEasing
            }
            offsetAnimatable.animateTo(
                targetValue = targetOffset,
                animationSpec = tween(
                    durationMillis = KlickMotion.NavDockSlideDurationMillis,
                    easing = easing,
                ),
            )
        } else {
            offsetAnimatable.snapTo(targetOffset)
        }
        currentValue = resolved
    }

    private fun resolveAvailableTarget(
        target: KlickSwipeActionValue,
        startWidthPx: Float,
        endWidthPx: Float,
    ): KlickSwipeActionValue = when (target) {
        KlickSwipeActionValue.StartOpen ->
            if (startWidthPx > 0f) KlickSwipeActionValue.StartOpen else KlickSwipeActionValue.Closed
        KlickSwipeActionValue.EndOpen ->
            if (endWidthPx > 0f) KlickSwipeActionValue.EndOpen else KlickSwipeActionValue.Closed
        KlickSwipeActionValue.Closed -> KlickSwipeActionValue.Closed
    }
}

@Composable
fun rememberKlickSwipeActionState(
    initialValue: KlickSwipeActionValue = KlickSwipeActionValue.Closed,
): KlickSwipeActionState = remember {
    KlickSwipeActionState(initialValue = initialValue)
}

@Composable
fun KlickSwipeActionItem(
    modifier: Modifier = Modifier,
    state: KlickSwipeActionState = rememberKlickSwipeActionState(),
    startActions: List<KlickSwipeAction> = emptyList(),
    endActions: List<KlickSwipeAction> = emptyList(),
    enabled: Boolean = true,
    closeOnForegroundClick: Boolean = true,
    closeOnActionClick: Boolean = true,
    actionWidth: Dp = 72.dp,
    actionSpacing: Dp = 6.dp,
    contentGap: Dp = KlickTheme.spacing.gutterSm,
    actionShape: Shape = KlickTheme.shapes.medium,
    foregroundShape: Shape = KlickTheme.shapes.medium,
    shadowEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    val groupedContext = LocalKlickGroupedRowContext.current
    val isGrouped = groupedContext != null

    val effectiveShadowEnabled = shadowEnabled && !isGrouped
    val effectiveActionSpacing = if (isGrouped) 0.dp else actionSpacing
    val effectiveContentGap = if (isGrouped) 0.dp else contentGap
    val effectiveActionShape = if (isGrouped) RectangleShape else actionShape
    val shadowOffset = elevation.shadowOffset
    val rtlSign = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f

    val startContentWidthDp = if (startActions.isEmpty()) {
        0.dp
    } else {
        actionWidth * startActions.size + effectiveActionSpacing * (startActions.size - 1)
    }
    val endContentWidthDp = if (endActions.isEmpty()) {
        0.dp
    } else {
        actionWidth * endActions.size + effectiveActionSpacing * (endActions.size - 1)
    }

    val startRevealWidthPx = with(density) {
        if (startActions.isEmpty()) 0f else (startContentWidthDp + effectiveContentGap).toPx()
    }
    val endRevealWidthPx = with(density) {
        if (endActions.isEmpty()) 0f else (endContentWidthDp + effectiveContentGap).toPx()
    }
    val maxOvertravelPx = with(density) { 40.dp.toPx() }
    val velocityThresholdPxPerSec = with(density) { 360.dp.toPx() }

    LaunchedEffect(startRevealWidthPx, endRevealWidthPx) {
        state.syncBounds(startRevealWidthPx, endRevealWidthPx)
    }

    val closeActionsLabel = stringResource(R.string.klick_swipe_close_actions)
    val currentStartActions by rememberUpdatedState(startActions)
    val currentEndActions by rememberUpdatedState(endActions)
    val currentCloseOnActionClick by rememberUpdatedState(closeOnActionClick)

    val customA11yActions = remember(
        startActions,
        endActions,
        enabled,
        state.isOpen,
        closeActionsLabel,
        closeOnActionClick,
    ) {
        if (!enabled) {
            emptyList()
        } else {
            buildList {
                currentStartActions.forEach { action ->
                    add(
                        CustomAccessibilityAction(label = action.label) {
                            action.onClick()
                            if (currentCloseOnActionClick) {
                                scope.launch { state.close() }
                            }
                            true
                        },
                    )
                }
                currentEndActions.forEach { action ->
                    add(
                        CustomAccessibilityAction(label = action.label) {
                            action.onClick()
                            if (currentCloseOnActionClick) {
                                scope.launch { state.close() }
                            }
                            true
                        },
                    )
                }
                if (state.isOpen) {
                    add(
                        CustomAccessibilityAction(label = closeActionsLabel) {
                            scope.launch { state.close() }
                            true
                        },
                    )
                }
            }
        }
    }

    val hasStartActions = startActions.isNotEmpty()
    val hasEndActions = endActions.isNotEmpty()
    val hasAnyActions = hasStartActions || hasEndActions
    val currentOffsetPx = state.offsetPx
    val visualOffsetPx = currentOffsetPx * rtlSign

    val keyModifier = if (enabled && hasAnyActions) {
        Modifier.onPreviewKeyEvent { keyEvent ->
            if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            val logicalRight = if (layoutDirection == LayoutDirection.Rtl) Key.DirectionLeft else Key.DirectionRight
            val logicalLeft = if (layoutDirection == LayoutDirection.Rtl) Key.DirectionRight else Key.DirectionLeft

            when (keyEvent.key) {
                logicalRight -> {
                    when {
                        state.currentValue == KlickSwipeActionValue.EndOpen -> {
                            scope.launch { state.close() }
                            true
                        }
                        state.currentValue == KlickSwipeActionValue.Closed && hasStartActions -> {
                            scope.launch { state.openStart() }
                            true
                        }
                        else -> false
                    }
                }

                logicalLeft -> {
                    when {
                        state.currentValue == KlickSwipeActionValue.StartOpen -> {
                            scope.launch { state.close() }
                            true
                        }
                        state.currentValue == KlickSwipeActionValue.Closed && hasEndActions -> {
                            scope.launch { state.openEnd() }
                            true
                        }
                        else -> false
                    }
                }

                Key.Escape -> {
                    if (state.isOpen) {
                        scope.launch { state.close() }
                        true
                    } else {
                        false
                    }
                }

                else -> false
            }
        }
    } else {
        Modifier
    }

    val dragModifier = if (enabled && hasAnyActions) {
        Modifier.pointerInput(
            state,
            hasStartActions,
            hasEndActions,
            rtlSign,
            startRevealWidthPx,
            endRevealWidthPx,
            maxOvertravelPx,
            velocityThresholdPxPerSec,
        ) {
            val touchSlop = viewConfiguration.touchSlop
            val maxFling = viewConfiguration.maximumFlingVelocity
            coroutineScope {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var activePointerId: PointerId = down.id
                    var totalX = 0f
                    var totalY = 0f
                    var dragging = false
                    val velocityTracker = VelocityTracker()
                    velocityTracker.addPointerInputChange(down)

                    while (!dragging) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == activePointerId }
                            ?: event.changes.firstOrNull { it.pressed }
                            ?: return@awaitEachGesture
                        activePointerId = change.id

                        if (!change.pressed || change.isConsumed) {
                            return@awaitEachGesture
                        }

                        val delta = change.positionChange()
                        totalX += delta.x
                        totalY += delta.y
                        velocityTracker.addPointerInputChange(change)

                        val absX = abs(totalX)
                        val absY = abs(totalY)
                        if (absY > touchSlop && absY * KlickSwipeHorizontalSlopBias >= absX) {
                            return@awaitEachGesture
                        }

                        if (absX > touchSlop && absX > absY * KlickSwipeHorizontalSlopBias) {
                            val logicalDelta = totalX * rtlSign
                            val canDrag = state.isOpen ||
                                (logicalDelta > 0f && hasStartActions) ||
                                (logicalDelta < 0f && hasEndActions)
                            if (!canDrag) {
                                return@awaitEachGesture
                            }
                            change.consume()
                            dragging = true
                        }
                    }

                    val channel = Channel<KlickSwipeDragEvent>(Channel.UNLIMITED)
                    scope.launch {
                        state.runDragSession(
                            events = channel,
                            startWidthPx = startRevealWidthPx,
                            endWidthPx = endRevealWidthPx,
                            maxOvertravelPx = maxOvertravelPx,
                            velocityThresholdPxPerSec = velocityThresholdPxPerSec,
                        )
                    }

                    val initialOvershoot = (abs(totalX) - touchSlop).coerceAtLeast(0f) * sign(totalX) * rtlSign
                    if (initialOvershoot != 0f) {
                        channel.trySend(KlickSwipeDragEvent.Delta(initialOvershoot))
                    }

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == activePointerId }
                                ?: event.changes.firstOrNull { it.pressed }
                            if (change == null || !change.pressed) {
                                val velocity = velocityTracker
                                    .calculateVelocity(Velocity(maxFling, maxFling))
                                    .x * rtlSign
                                channel.trySend(KlickSwipeDragEvent.End(velocity))
                                channel.close()
                                break
                            }
                            activePointerId = change.id
                            if (change.isConsumed) {
                                channel.trySend(KlickSwipeDragEvent.Cancel)
                                channel.close()
                                break
                            }
                            val delta = change.positionChange()
                            change.consume()
                            velocityTracker.addPointerInputChange(change)
                            if (delta.x != 0f) {
                                channel.trySend(KlickSwipeDragEvent.Delta(delta.x * rtlSign))
                            }
                        }
                    } catch (e: CancellationException) {
                        channel.trySend(KlickSwipeDragEvent.Cancel)
                        channel.close()
                        throw e
                    }
                }
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(keyModifier)
            .semantics {
                if (customA11yActions.isNotEmpty()) {
                    customActions = customA11yActions
                }
            },
    ) {
        if (hasStartActions && currentOffsetPx > 0.5f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawWithContent {
                        val shadowPx = if (effectiveShadowEnabled) shadowOffset.toPx() else 0f
                        val revealPx = currentOffsetPx.coerceAtLeast(0f)
                        if (revealPx > 0.5f) {
                            if (layoutDirection == LayoutDirection.Ltr) {
                                clipRect(
                                    left = 0f,
                                    top = -shadowPx,
                                    right = revealPx,
                                    bottom = size.height + shadowPx,
                                ) {
                                    this@drawWithContent.drawContent()
                                }
                            } else {
                                clipRect(
                                    left = (size.width - revealPx).coerceAtLeast(0f),
                                    top = -shadowPx,
                                    right = size.width + shadowPx,
                                    bottom = size.height + shadowPx,
                                ) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                SwipeActionTray(
                    actions = startActions,
                    actionWidth = actionWidth,
                    actionSpacing = effectiveActionSpacing,
                    actionShape = effectiveActionShape,
                    shadowEnabled = effectiveShadowEnabled,
                    isGrouped = isGrouped,
                    enabled = enabled,
                    onActionClick = { action ->
                        action.onClick()
                        if (closeOnActionClick) {
                            scope.launch { state.close() }
                        }
                    },
                )
            }
        }

        if (hasEndActions && currentOffsetPx < -0.5f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawWithContent {
                        val shadowPx = if (effectiveShadowEnabled) shadowOffset.toPx() else 0f
                        val revealPx = (-currentOffsetPx).coerceAtLeast(0f)
                        if (revealPx > 0.5f) {
                            if (layoutDirection == LayoutDirection.Ltr) {
                                clipRect(
                                    left = (size.width - revealPx).coerceAtLeast(0f),
                                    top = -shadowPx,
                                    right = size.width + shadowPx,
                                    bottom = size.height + shadowPx,
                                ) {
                                    this@drawWithContent.drawContent()
                                }
                            } else {
                                clipRect(
                                    left = 0f,
                                    top = -shadowPx,
                                    right = revealPx,
                                    bottom = size.height + shadowPx,
                                ) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.CenterEnd,
            ) {
                SwipeActionTray(
                    actions = endActions,
                    actionWidth = actionWidth,
                    actionSpacing = effectiveActionSpacing,
                    actionShape = effectiveActionShape,
                    shadowEnabled = effectiveShadowEnabled,
                    isGrouped = isGrouped,
                    enabled = enabled,
                    onActionClick = { action ->
                        action.onClick()
                        if (closeOnActionClick) {
                            scope.launch { state.close() }
                        }
                    },
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { clip = false }
                .offset { IntOffset(visualOffsetPx.roundToInt(), 0) }
                .then(dragModifier),
        ) {
            content()

            if (enabled && closeOnForegroundClick && state.isOpen) {
                val closeInteraction = remember { MutableInteractionSource() }
                val isCloseFocused by closeInteraction.collectIsFocusedAsState()
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .then(
                            if (isCloseFocused) {
                                Modifier.border(2.dp, colors.outlineFocus, foregroundShape)
                            } else {
                                Modifier
                            },
                        )
                        .clickable(
                            interactionSource = closeInteraction,
                            indication = null,
                            role = Role.Button,
                            onClickLabel = closeActionsLabel,
                            onClick = { scope.launch { state.close() } },
                        ),
                )
            }
        }
    }
}

@Composable
private fun SwipeActionTray(
    actions: List<KlickSwipeAction>,
    actionWidth: Dp,
    actionSpacing: Dp,
    actionShape: Shape,
    shadowEnabled: Boolean,
    isGrouped: Boolean,
    enabled: Boolean,
    onActionClick: (KlickSwipeAction) -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val borderWidth = if (isGrouped) 0.dp else KlickTheme.elevation.borderWidth

    Row(
        modifier = Modifier.fillMaxHeight(),
        horizontalArrangement = Arrangement.spacedBy(actionSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        actions.forEach { action ->
            KlickSurface(
                modifier = Modifier
                    .width(actionWidth)
                    .fillMaxHeight(),
                shape = actionShape,
                backgroundColor = if (enabled) action.containerColor else colors.disabledContainer,
                contentColor = if (enabled) action.contentColor else colors.onSurfaceDisabled,
                borderColor = if (enabled) colors.borderColorFor(action.containerColor) else colors.outlineDisabled,
                borderWidth = borderWidth,
                shadowEnabled = shadowEnabled && enabled,
                pressTranslation = if (isGrouped) 0.dp else KlickTheme.elevation.pressTranslation,
                enabled = enabled,
                role = Role.Button,
                onClick = { onActionClick(action) },
                contentPadding = PaddingValues(horizontal = spacing.gutterXs, vertical = spacing.gutterSm),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (action.icon != null) {
                        KlickIcon(
                            imageVector = action.icon,
                            contentDescription = null,
                            tint = if (enabled) action.contentColor else colors.onSurfaceDisabled,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.height(spacing.gutterXs))
                    }
                    KlickText(
                        text = action.label,
                        style = KlickTextStyle.LabelSmall,
                        color = if (enabled) action.contentColor else colors.onSurfaceDisabled,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview(name = "KlickSwipeActionItem Light", showBackground = true)
@Composable
private fun KlickSwipeActionItemLightPreview() {
    KlickSwipeActionItemPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSwipeActionItem Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSwipeActionItemDarkPreview() {
    KlickSwipeActionItemPreviewContent(darkTheme = true)
}

@Composable
private fun KlickSwipeActionItemPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val colors = KlickTheme.colors
        val startActions = listOf(
            KlickSwipeAction(
                label = "置顶",
                icon = KlickIcons.Bolt,
                containerColor = colors.accents.yellow,
                contentColor = colors.contentColorFor(colors.accents.yellow),
                onClick = {},
            ),
            KlickSwipeAction(
                label = "收藏",
                icon = KlickIcons.Star,
                containerColor = colors.accents.mint,
                contentColor = colors.contentColorFor(colors.accents.mint),
                onClick = {},
            ),
        )
        val endActions = listOf(
            KlickSwipeAction(
                label = "归档",
                icon = KlickIcons.Inbox,
                containerColor = colors.accents.blue,
                contentColor = colors.contentColorFor(colors.accents.blue),
                onClick = {},
            ),
            KlickSwipeAction(
                label = "删除",
                icon = KlickIcons.Delete,
                containerColor = colors.error,
                contentColor = colors.onError,
                onClick = {},
            ),
        )

        Column(
            modifier = Modifier
                .background(colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickSwipeActionItem(
                state = rememberKlickSwipeActionState(KlickSwipeActionValue.Closed),
                startActions = startActions,
                endActions = endActions,
            ) {
                KlickListItem(
                    headline = "默认收起状态",
                    supportingText = "左右滑动可展开两侧操作",
                    onClick = {},
                )
            }
            KlickSwipeActionItem(
                state = rememberKlickSwipeActionState(KlickSwipeActionValue.StartOpen),
                startActions = startActions,
                endActions = endActions,
            ) {
                KlickListItem(
                    headline = "起点侧已展开",
                    supportingText = "点击前景可自动收起",
                    onClick = {},
                )
            }
            KlickSwipeActionItem(
                state = rememberKlickSwipeActionState(KlickSwipeActionValue.EndOpen),
                startActions = startActions,
                endActions = endActions,
            ) {
                KlickListItem(
                    headline = "终点侧已展开",
                    supportingText = "支持无障碍 customActions",
                    onClick = {},
                )
            }
        }
    }
}
