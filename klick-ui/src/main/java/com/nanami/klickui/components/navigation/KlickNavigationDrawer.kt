package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.LocalKlickContentColor
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sign
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

internal const val KlickDrawerDefaultOpenThresholdFraction = 0.4f
internal const val KlickDrawerDefaultCloseThresholdFraction = 0.6f
internal const val KlickDrawerDefaultVelocityThresholdPxPerSec = 900f
private const val KlickDrawerHorizontalSlopBias = 1.25f

enum class KlickDrawerSide {
    Start,
    End,
}

enum class KlickDrawerValue {
    Closed,
    StartOpen,
    EndOpen,
}

internal fun KlickDrawerSide.toOpenValue(): KlickDrawerValue = when (this) {
    KlickDrawerSide.Start -> KlickDrawerValue.StartOpen
    KlickDrawerSide.End -> KlickDrawerValue.EndOpen
}

internal fun KlickDrawerValue.toSideOrNull(): KlickDrawerSide? = when (this) {
    KlickDrawerValue.Closed -> null
    KlickDrawerValue.StartOpen -> KlickDrawerSide.Start
    KlickDrawerValue.EndOpen -> KlickDrawerSide.End
}

internal fun resolveKlickDrawerWidthPx(
    containerWidthPx: Float,
    desiredWidthPx: Float,
    maxWidthFraction: Float,
): Float {
    val safeContainer = containerWidthPx.coerceAtLeast(0f)
    val safeDesired = desiredWidthPx.coerceAtLeast(0f)
    if (safeContainer <= 0f) return safeDesired
    val safeFraction = maxWidthFraction.coerceIn(0.1f, 1f)
    return min(safeDesired, safeContainer * safeFraction).coerceAtLeast(0f)
}

internal fun resolveKlickDrawerAvailableValue(
    requested: KlickDrawerValue,
    hasStartDrawer: Boolean,
    hasEndDrawer: Boolean,
): KlickDrawerValue = when (requested) {
    KlickDrawerValue.Closed -> KlickDrawerValue.Closed
    KlickDrawerValue.StartOpen ->
        if (hasStartDrawer) KlickDrawerValue.StartOpen else KlickDrawerValue.Closed
    KlickDrawerValue.EndOpen ->
        if (hasEndDrawer) KlickDrawerValue.EndOpen else KlickDrawerValue.Closed
}

internal fun resolveKlickDrawerToggleTarget(
    currentValue: KlickDrawerValue,
    side: KlickDrawerSide,
    hasStartDrawer: Boolean,
    hasEndDrawer: Boolean,
): KlickDrawerValue? {
    val sideAvailable = when (side) {
        KlickDrawerSide.Start -> hasStartDrawer
        KlickDrawerSide.End -> hasEndDrawer
    }
    if (!sideAvailable) return null
    val desiredOpen = side.toOpenValue()
    return if (currentValue == desiredOpen) KlickDrawerValue.Closed else desiredOpen
}

internal fun resolveKlickDrawerEdgeDragSide(
    downX: Float,
    containerWidthPx: Float,
    edgeWidthPx: Float,
    hasStartDrawer: Boolean,
    hasEndDrawer: Boolean,
    isRtl: Boolean,
): KlickDrawerSide? {
    if (containerWidthPx <= 0f || edgeWidthPx <= 0f) return null
    if (!hasStartDrawer && !hasEndDrawer) return null

    val hasLeftDrawer = if (isRtl) hasEndDrawer else hasStartDrawer
    val hasRightDrawer = if (isRtl) hasStartDrawer else hasEndDrawer
    val effectiveEdge = if (hasLeftDrawer && hasRightDrawer) {
        min(edgeWidthPx, containerWidthPx * 0.5f)
    } else {
        min(edgeWidthPx, containerWidthPx)
    }

    val inLeftEdge = downX >= 0f && downX <= effectiveEdge
    val inRightEdge = downX >= (containerWidthPx - effectiveEdge) && downX <= containerWidthPx

    return when {
        hasLeftDrawer && inLeftEdge -> if (isRtl) KlickDrawerSide.End else KlickDrawerSide.Start
        hasRightDrawer && inRightEdge -> if (isRtl) KlickDrawerSide.Start else KlickDrawerSide.End
        else -> null
    }
}

internal fun resolveKlickDrawerInwardSign(
    side: KlickDrawerSide,
    isRtl: Boolean,
): Float = when (side) {
    KlickDrawerSide.Start -> if (isRtl) -1f else 1f
    KlickDrawerSide.End -> if (isRtl) 1f else -1f
}

internal fun clampKlickDrawerOffsetPx(
    rawOffsetPx: Float,
    drawerWidthPx: Float,
): Float {
    val safeWidth = drawerWidthPx.coerceAtLeast(0f)
    if (safeWidth <= 0f) return 0f
    return rawOffsetPx.coerceIn(0f, safeWidth)
}

internal fun calculateKlickDrawerOpenFraction(
    offsetPx: Float,
    drawerWidthPx: Float,
): Float {
    val safeWidth = drawerWidthPx.coerceAtLeast(0f)
    if (safeWidth <= 0.5f) return 0f
    return (offsetPx / safeWidth).coerceIn(0f, 1f)
}

internal fun resolveKlickDrawerTargetOpen(
    currentOpen: Boolean,
    openFraction: Float,
    velocityTowardOpenPxPerSec: Float,
    openThresholdFraction: Float = KlickDrawerDefaultOpenThresholdFraction,
    closeThresholdFraction: Float = KlickDrawerDefaultCloseThresholdFraction,
    velocityThresholdPxPerSec: Float = KlickDrawerDefaultVelocityThresholdPxPerSec,
): Boolean {
    val safeVel = velocityThresholdPxPerSec.coerceAtLeast(0f)
    if (safeVel > 0f) {
        if (velocityTowardOpenPxPerSec >= safeVel) return true
        if (velocityTowardOpenPxPerSec <= -safeVel) return false
    }
    val clamped = openFraction.coerceIn(0f, 1f)
    val openThreshold = openThresholdFraction.coerceIn(0f, 1f)
    val closeThreshold = closeThresholdFraction.coerceIn(0f, 1f)
    return if (currentOpen) clamped >= closeThreshold else clamped >= openThreshold
}

internal fun resolveKlickDrawerPanelTranslationX(
    side: KlickDrawerSide,
    openFraction: Float,
    drawerWidthPx: Float,
    isRtl: Boolean,
): Float {
    val safeWidth = drawerWidthPx.coerceAtLeast(0f)
    val closedDistance = (1f - openFraction.coerceIn(0f, 1f)) * safeWidth
    val inwardSign = resolveKlickDrawerInwardSign(side = side, isRtl = isRtl)
    return -inwardSign * closedDistance
}

internal sealed interface KlickDrawerDragEvent {
    data class Delta(val inwardDeltaPx: Float) : KlickDrawerDragEvent
    data class End(val inwardVelocityPxPerSec: Float) : KlickDrawerDragEvent
    data object Cancel : KlickDrawerDragEvent
}

@Stable
class KlickNavigationDrawerState(
    initialValue: KlickDrawerValue = KlickDrawerValue.Closed,
) {
    private val mutatorMutex = MutatorMutex()
    private val offsetAnimatable = Animatable(0f)

    internal var drawerWidthPx by mutableFloatStateOf(0f)
        private set
    internal var hasStartDrawer by mutableStateOf(false)
        private set
    internal var hasEndDrawer by mutableStateOf(false)
        private set
    private var configInitialized by mutableStateOf(false)
    private var pendingTargetValue: KlickDrawerValue? =
        if (initialValue == KlickDrawerValue.Closed) null else initialValue

    var currentValue: KlickDrawerValue by mutableStateOf(initialValue)
        private set

    var targetValue: KlickDrawerValue by mutableStateOf(initialValue)
        private set

    var isDragging: Boolean by mutableStateOf(false)
        private set

    var activeSide: KlickDrawerSide? by mutableStateOf(initialValue.toSideOrNull())
        private set

    val offsetPx: Float
        get() = offsetAnimatable.value

    val openFraction: Float
        get() = calculateKlickDrawerOpenFraction(offsetPx = offsetAnimatable.value, drawerWidthPx = drawerWidthPx)

    val isOpen: Boolean
        get() = currentValue != KlickDrawerValue.Closed || openFraction > 0.001f

    val isStartOpen: Boolean
        get() = currentValue == KlickDrawerValue.StartOpen

    val isEndOpen: Boolean
        get() = currentValue == KlickDrawerValue.EndOpen

    val isAnimationRunning: Boolean
        get() = offsetAnimatable.isRunning

    suspend fun open(side: KlickDrawerSide = KlickDrawerSide.Start) {
        mutatorMutex.mutate(MutatePriority.Default) {
            if (!configInitialized) {
                pendingTargetValue = side.toOpenValue()
                targetValue = side.toOpenValue()
                activeSide = side
                return@mutate
            }
            if (!isSideAvailable(side)) return@mutate
            animateToSideInternal(side)
        }
    }

    suspend fun openStart() = open(KlickDrawerSide.Start)

    suspend fun openEnd() = open(KlickDrawerSide.End)

    suspend fun close() {
        mutatorMutex.mutate(MutatePriority.Default) {
            if (!configInitialized) {
                pendingTargetValue = KlickDrawerValue.Closed
                targetValue = KlickDrawerValue.Closed
                currentValue = KlickDrawerValue.Closed
                activeSide = null
                return@mutate
            }
            animateCloseInternal()
        }
    }

    suspend fun toggle(side: KlickDrawerSide = KlickDrawerSide.Start) {
        mutatorMutex.mutate(MutatePriority.Default) {
            if (!configInitialized) {
                val next = if (targetValue == side.toOpenValue()) {
                    KlickDrawerValue.Closed
                } else {
                    side.toOpenValue()
                }
                pendingTargetValue = next
                targetValue = next
                activeSide = next.toSideOrNull()
                return@mutate
            }
            val next = resolveKlickDrawerToggleTarget(
                currentValue = currentValue,
                side = side,
                hasStartDrawer = hasStartDrawer,
                hasEndDrawer = hasEndDrawer,
            ) ?: return@mutate
            if (next == KlickDrawerValue.Closed) {
                animateCloseInternal()
            } else {
                animateToSideInternal(side)
            }
        }
    }

    suspend fun snapTo(target: KlickDrawerValue) {
        mutatorMutex.mutate(MutatePriority.Default) {
            if (!configInitialized) {
                pendingTargetValue = target
                targetValue = target
                currentValue = target
                activeSide = target.toSideOrNull()
                return@mutate
            }
            if (target != KlickDrawerValue.Closed &&
                resolveKlickDrawerAvailableValue(target, hasStartDrawer, hasEndDrawer) == KlickDrawerValue.Closed
            ) {
                return@mutate
            }
            targetValue = target
            currentValue = target
            activeSide = target.toSideOrNull()
            val targetOffset = if (target == KlickDrawerValue.Closed) 0f else drawerWidthPx
            offsetAnimatable.snapTo(targetOffset)
        }
    }

    internal suspend fun syncConfiguration(
        widthPx: Float,
        hasStart: Boolean,
        hasEnd: Boolean,
    ) {
        val safeWidth = widthPx.coerceAtLeast(0f)
        val previousWidth = drawerWidthPx
        hasStartDrawer = hasStart
        hasEndDrawer = hasEnd
        drawerWidthPx = safeWidth

        if (safeWidth <= 0.5f) return

        if (!configInitialized) {
            configInitialized = true
            val initial = pendingTargetValue ?: currentValue
            pendingTargetValue = null
            val resolved = resolveKlickDrawerAvailableValue(initial, hasStart, hasEnd)
            targetValue = resolved
            currentValue = resolved
            activeSide = resolved.toSideOrNull()
            offsetAnimatable.snapTo(if (resolved == KlickDrawerValue.Closed) 0f else safeWidth)
            return
        }

        if (!isDragging && !isAnimationRunning) {
            val resolved = resolveKlickDrawerAvailableValue(currentValue, hasStart, hasEnd)
            val resolvedChanged = resolved != currentValue
            currentValue = resolved
            targetValue = resolved
            activeSide = resolved.toSideOrNull()
            val expectedOffset = if (resolved == KlickDrawerValue.Closed) 0f else safeWidth
            if (resolvedChanged || abs(previousWidth - safeWidth) > 0.5f || abs(offsetAnimatable.value - expectedOffset) > 0.5f) {
                offsetAnimatable.snapTo(expectedOffset)
            }
        }
    }

    internal suspend fun runDragSession(
        side: KlickDrawerSide,
        startedOpen: Boolean,
        events: Channel<KlickDrawerDragEvent>,
        velocityThresholdPxPerSec: Float,
    ) {
        mutatorMutex.mutate(MutatePriority.UserInput) {
            if (!isSideAvailable(side) || drawerWidthPx <= 0.5f) {
                events.cancel()
                return@mutate
            }
            isDragging = true
            activeSide = side
            try {
                for (event in events) {
                    when (event) {
                        is KlickDrawerDragEvent.Delta -> {
                            val next = clampKlickDrawerOffsetPx(
                                rawOffsetPx = offsetAnimatable.value + event.inwardDeltaPx,
                                drawerWidthPx = drawerWidthPx,
                            )
                            offsetAnimatable.snapTo(next)
                        }

                        is KlickDrawerDragEvent.End -> {
                            isDragging = false
                            val shouldOpen = resolveKlickDrawerTargetOpen(
                                currentOpen = startedOpen,
                                openFraction = calculateKlickDrawerOpenFraction(offsetAnimatable.value, drawerWidthPx),
                                velocityTowardOpenPxPerSec = event.inwardVelocityPxPerSec,
                                velocityThresholdPxPerSec = velocityThresholdPxPerSec,
                            )
                            if (shouldOpen) {
                                animateOpenCurrentSideInternal(side)
                            } else {
                                animateCloseInternal()
                            }
                            return@mutate
                        }

                        KlickDrawerDragEvent.Cancel -> {
                            isDragging = false
                            val shouldOpen = resolveKlickDrawerTargetOpen(
                                currentOpen = startedOpen,
                                openFraction = calculateKlickDrawerOpenFraction(offsetAnimatable.value, drawerWidthPx),
                                velocityTowardOpenPxPerSec = 0f,
                                velocityThresholdPxPerSec = velocityThresholdPxPerSec,
                            )
                            if (shouldOpen) {
                                animateOpenCurrentSideInternal(side)
                            } else {
                                animateCloseInternal()
                            }
                            return@mutate
                        }
                    }
                }
            } finally {
                isDragging = false
            }
        }
    }

    private fun isSideAvailable(side: KlickDrawerSide): Boolean = when (side) {
        KlickDrawerSide.Start -> hasStartDrawer
        KlickDrawerSide.End -> hasEndDrawer
    }

    private suspend fun animateToSideInternal(side: KlickDrawerSide) {
        val currentSide = activeSide
        if (currentSide != null && currentSide != side && offsetAnimatable.value > 0.5f) {
            animateCloseInternal()
        }
        animateOpenCurrentSideInternal(side)
    }

    private suspend fun animateOpenCurrentSideInternal(side: KlickDrawerSide) {
        if (!isSideAvailable(side) || drawerWidthPx <= 0.5f) return
        val desiredValue = side.toOpenValue()
        activeSide = side
        targetValue = desiredValue
        if (abs(offsetAnimatable.value - drawerWidthPx) > 0.5f) {
            offsetAnimatable.animateTo(
                targetValue = drawerWidthPx,
                animationSpec = KlickMotion.modalEnterSpec(),
            )
        } else {
            offsetAnimatable.snapTo(drawerWidthPx)
        }
        currentValue = desiredValue
    }

    private suspend fun animateCloseInternal() {
        targetValue = KlickDrawerValue.Closed
        if (offsetAnimatable.value > 0.5f) {
            offsetAnimatable.animateTo(
                targetValue = 0f,
                animationSpec = KlickMotion.modalExitSpec(),
            )
        } else {
            offsetAnimatable.snapTo(0f)
        }
        currentValue = KlickDrawerValue.Closed
        activeSide = null
    }

    companion object {
        val Saver: Saver<KlickNavigationDrawerState, String> = Saver(
            save = { it.currentValue.name },
            restore = { savedName ->
                val restored = KlickDrawerValue.entries.firstOrNull { it.name == savedName }
                    ?: KlickDrawerValue.Closed
                KlickNavigationDrawerState(initialValue = restored)
            },
        )
    }
}

@Composable
fun rememberKlickNavigationDrawerState(
    initialValue: KlickDrawerValue = KlickDrawerValue.Closed,
): KlickNavigationDrawerState = rememberSaveable(saver = KlickNavigationDrawerState.Saver) {
    KlickNavigationDrawerState(initialValue = initialValue)
}

@Composable
private fun KlickSafeBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = enabled, onBack = onBack)
    }
}

@Composable
fun KlickNavigationDrawer(
    modifier: Modifier = Modifier,
    state: KlickNavigationDrawerState = rememberKlickNavigationDrawerState(),
    startDrawerContent: (@Composable ColumnScope.() -> Unit)? = null,
    endDrawerContent: (@Composable ColumnScope.() -> Unit)? = null,
    drawerWidth: Dp = 304.dp,
    maxDrawerWidthFraction: Float = 0.85f,
    edgeDragWidth: Dp = 28.dp,
    gesturesEnabled: Boolean = true,
    closeOnScrimClick: Boolean = true,
    closeOnBackPress: Boolean = true,
    scrimColor: Color = KlickTheme.colors.scrim,
    drawerContainerColor: Color = KlickTheme.colors.surfaceElevated,
    drawerBorderColor: Color = KlickTheme.colors.outline,
    shadowEnabled: Boolean = true,
    drawerWindowInsets: WindowInsets = WindowInsets.systemBars,
    drawerContentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.gutterLg),
    startDrawerPaneTitle: String? = null,
    endDrawerPaneTitle: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    val hasStartDrawer = startDrawerContent != null
    val hasEndDrawer = endDrawerContent != null
    val hasAnyDrawer = hasStartDrawer || hasEndDrawer

    var containerWidthPx by remember { mutableIntStateOf(0) }
    val desiredWidthPx = with(density) { drawerWidth.coerceAtLeast(0.dp).toPx() }
    val resolvedWidthPx = resolveKlickDrawerWidthPx(
        containerWidthPx = containerWidthPx.toFloat(),
        desiredWidthPx = desiredWidthPx,
        maxWidthFraction = maxDrawerWidthFraction,
    )
    val resolvedWidthDp = with(density) { resolvedWidthPx.toDp() }
    val edgeDragWidthPx = with(density) { edgeDragWidth.coerceAtLeast(0.dp).toPx() }
    val velocityThresholdPxPerSec = with(density) { 360.dp.toPx() }

    LaunchedEffect(resolvedWidthPx, hasStartDrawer, hasEndDrawer) {
        state.syncConfiguration(
            widthPx = resolvedWidthPx,
            hasStart = hasStartDrawer,
            hasEnd = hasEndDrawer,
        )
    }

    val drawerEngaged = state.isOpen || state.isDragging || state.targetValue != KlickDrawerValue.Closed
    val activeSide = state.activeSide
    val openFraction = state.openFraction

    KlickSafeBackHandler(
        enabled = closeOnBackPress && drawerEngaged,
        onBack = { scope.launch { state.close() } },
    )

    val drawerFocusRequester = remember { FocusRequester() }
    LaunchedEffect(state.currentValue) {
        if (state.currentValue != KlickDrawerValue.Closed) {
            focusManager.clearFocus(force = true)
            withFrameNanos { }
            runCatching { drawerFocusRequester.requestFocus() }
        }
    }

    val closeDrawerLabel = stringResource(R.string.klick_close_drawer)
    val resolvedStartPaneTitle = startDrawerPaneTitle ?: stringResource(R.string.klick_start_drawer)
    val resolvedEndPaneTitle = endDrawerPaneTitle ?: stringResource(R.string.klick_end_drawer)

    val edgeOpenGestureModifier = if (gesturesEnabled && hasAnyDrawer) {
        Modifier.pointerInput(
            state,
            hasStartDrawer,
            hasEndDrawer,
            isRtl,
            edgeDragWidthPx,
            velocityThresholdPxPerSec,
        ) {
            val touchSlop = viewConfiguration.touchSlop
            val maxFling = viewConfiguration.maximumFlingVelocity
            coroutineScope {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (state.isOpen || state.isDragging || state.targetValue != KlickDrawerValue.Closed) {
                        return@awaitEachGesture
                    }
                    val side = resolveKlickDrawerEdgeDragSide(
                        downX = down.position.x,
                        containerWidthPx = size.width.toFloat(),
                        edgeWidthPx = edgeDragWidthPx,
                        hasStartDrawer = hasStartDrawer,
                        hasEndDrawer = hasEndDrawer,
                        isRtl = isRtl,
                    ) ?: return@awaitEachGesture

                    val inwardSign = resolveKlickDrawerInwardSign(side = side, isRtl = isRtl)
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
                        if (absY > touchSlop && absY * KlickDrawerHorizontalSlopBias >= absX) {
                            return@awaitEachGesture
                        }
                        if (absX > touchSlop && absX > absY * KlickDrawerHorizontalSlopBias) {
                            if (totalX * inwardSign <= 0f) {
                                return@awaitEachGesture
                            }
                            change.consume()
                            dragging = true
                        }
                    }

                    val channel = Channel<KlickDrawerDragEvent>(Channel.UNLIMITED)
                    scope.launch {
                        state.runDragSession(
                            side = side,
                            startedOpen = false,
                            events = channel,
                            velocityThresholdPxPerSec = velocityThresholdPxPerSec,
                        )
                    }
                    val initialInward = (abs(totalX) - touchSlop).coerceAtLeast(0f)
                    if (initialInward > 0f) {
                        channel.trySend(KlickDrawerDragEvent.Delta(initialInward))
                    }

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == activePointerId }
                                ?: event.changes.firstOrNull { it.pressed }
                            if (change == null || !change.pressed) {
                                val velocity = velocityTracker
                                    .calculateVelocity(Velocity(maxFling, maxFling))
                                    .x * inwardSign
                                channel.trySend(KlickDrawerDragEvent.End(velocity))
                                channel.close()
                                break
                            }
                            activePointerId = change.id
                            if (change.isConsumed) {
                                channel.trySend(KlickDrawerDragEvent.Cancel)
                                channel.close()
                                break
                            }
                            val delta = change.positionChange()
                            change.consume()
                            velocityTracker.addPointerInputChange(change)
                            if (delta.x != 0f) {
                                channel.trySend(KlickDrawerDragEvent.Delta(delta.x * inwardSign))
                            }
                        }
                    } catch (e: CancellationException) {
                        channel.trySend(KlickDrawerDragEvent.Cancel)
                        channel.close()
                        throw e
                    }
                }
            }
        }
    } else {
        Modifier
    }

    val openCloseDragModifier = if (gesturesEnabled && activeSide != null) {
        Modifier.pointerInput(
            state,
            activeSide,
            isRtl,
            velocityThresholdPxPerSec,
        ) {
            val touchSlop = viewConfiguration.touchSlop
            val maxFling = viewConfiguration.maximumFlingVelocity
            val inwardSign = resolveKlickDrawerInwardSign(side = activeSide, isRtl = isRtl)
            coroutineScope {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (state.isDragging) return@awaitEachGesture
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
                        if (absY > touchSlop && absY * KlickDrawerHorizontalSlopBias >= absX) {
                            return@awaitEachGesture
                        }
                        if (absX > touchSlop && absX > absY * KlickDrawerHorizontalSlopBias) {
                            if (totalX * inwardSign >= 0f && state.openFraction >= 0.999f) {
                                return@awaitEachGesture
                            }
                            change.consume()
                            dragging = true
                        }
                    }

                    val channel = Channel<KlickDrawerDragEvent>(Channel.UNLIMITED)
                    scope.launch {
                        state.runDragSession(
                            side = activeSide,
                            startedOpen = true,
                            events = channel,
                            velocityThresholdPxPerSec = velocityThresholdPxPerSec,
                        )
                    }
                    val initialInward = (abs(totalX) - touchSlop).coerceAtLeast(0f) * sign(totalX) * inwardSign
                    if (initialInward != 0f) {
                        channel.trySend(KlickDrawerDragEvent.Delta(initialInward))
                    }

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == activePointerId }
                                ?: event.changes.firstOrNull { it.pressed }
                            if (change == null || !change.pressed) {
                                val velocity = velocityTracker
                                    .calculateVelocity(Velocity(maxFling, maxFling))
                                    .x * inwardSign
                                channel.trySend(KlickDrawerDragEvent.End(velocity))
                                channel.close()
                                break
                            }
                            activePointerId = change.id
                            if (change.isConsumed) {
                                channel.trySend(KlickDrawerDragEvent.Cancel)
                                channel.close()
                                break
                            }
                            val delta = change.positionChange()
                            change.consume()
                            velocityTracker.addPointerInputChange(change)
                            if (delta.x != 0f) {
                                channel.trySend(KlickDrawerDragEvent.Delta(delta.x * inwardSign))
                            }
                        }
                    } catch (e: CancellationException) {
                        channel.trySend(KlickDrawerDragEvent.Cancel)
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
            .fillMaxSize()
            .onSizeChanged { containerWidthPx = it.width }
            .onPreviewKeyEvent { keyEvent ->
                if (closeOnBackPress &&
                    drawerEngaged &&
                    keyEvent.type == KeyEventType.KeyDown &&
                    keyEvent.key == Key.Escape
                ) {
                    scope.launch { state.close() }
                    true
                } else {
                    false
                }
            }
            .then(edgeOpenGestureModifier),
    ) {
        val backgroundIsolationModifier = if (drawerEngaged) {
            Modifier
                .focusGroup()
                .focusProperties {
                    canFocus = false
                    onEnter = { cancelFocusChange() }
                }
                .clearAndSetSemantics { hideFromAccessibility() }
        } else {
            Modifier
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(backgroundIsolationModifier),
        ) {
            content()
        }

        if (activeSide != null && (openFraction > 0.001f || drawerEngaged)) {
            val activeContent = when (activeSide) {
                KlickDrawerSide.Start -> startDrawerContent
                KlickDrawerSide.End -> endDrawerContent
            }
            if (activeContent != null) {
                val activePaneTitle = when (activeSide) {
                    KlickDrawerSide.Start -> resolvedStartPaneTitle
                    KlickDrawerSide.End -> resolvedEndPaneTitle
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(scrimColor.copy(alpha = scrimColor.alpha * openFraction))
                        .then(openCloseDragModifier)
                        .pointerInput(closeOnScrimClick) {
                            detectTapGestures {
                                if (closeOnScrimClick) {
                                    scope.launch { state.close() }
                                }
                            }
                        },
                )

                val alignment = when (activeSide) {
                    KlickDrawerSide.Start -> Alignment.CenterStart
                    KlickDrawerSide.End -> Alignment.CenterEnd
                }
                val translationX = resolveKlickDrawerPanelTranslationX(
                    side = activeSide,
                    openFraction = openFraction,
                    drawerWidthPx = resolvedWidthPx,
                    isRtl = isRtl,
                )
                val sideWindowInsets = when (activeSide) {
                    KlickDrawerSide.Start -> drawerWindowInsets.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start)
                    KlickDrawerSide.End -> drawerWindowInsets.only(WindowInsetsSides.Vertical + WindowInsetsSides.End)
                }
                val panelShape = when (activeSide) {
                    KlickDrawerSide.Start -> RoundedCornerShape(
                        topStart = 0.dp,
                        bottomStart = 0.dp,
                        topEnd = 18.dp,
                        bottomEnd = 18.dp,
                    )
                    KlickDrawerSide.End -> RoundedCornerShape(
                        topStart = 18.dp,
                        bottomStart = 18.dp,
                        topEnd = 0.dp,
                        bottomEnd = 0.dp,
                    )
                }
                val isFlushLeft = (activeSide == KlickDrawerSide.Start && !isRtl) ||
                    (activeSide == KlickDrawerSide.End && isRtl)
                val shadowOffset = elevation.shadowOffset
                val borderWidth = elevation.borderWidth
                val shadowColor = colors.shadow
                val panelContentColor = colors.contentColorFor(drawerContainerColor)

                Box(
                    modifier = Modifier
                        .align(alignment)
                        .fillMaxHeight()
                        .width(resolvedWidthDp)
                        .graphicsLayer {
                            clip = false
                            this.translationX = translationX
                        }
                        .drawBehind {
                            if (shadowEnabled && openFraction > 0.001f) {
                                val shadowPx = shadowOffset.toPx() * openFraction
                                val radiusPx = 18.dp.toPx()
                                val cornerRadius = CornerRadius(radiusPx, radiusPx)
                                val leftX = if (isFlushLeft) shadowPx else -shadowPx
                                val shadowRoundRect = if (isFlushLeft) {
                                    RoundRect(
                                        left = leftX,
                                        top = 0f,
                                        right = leftX + size.width,
                                        bottom = size.height,
                                        topLeftCornerRadius = CornerRadius.Zero,
                                        bottomLeftCornerRadius = CornerRadius.Zero,
                                        topRightCornerRadius = cornerRadius,
                                        bottomRightCornerRadius = cornerRadius,
                                    )
                                } else {
                                    RoundRect(
                                        left = leftX,
                                        top = 0f,
                                        right = leftX + size.width,
                                        bottom = size.height,
                                        topLeftCornerRadius = cornerRadius,
                                        bottomLeftCornerRadius = cornerRadius,
                                        topRightCornerRadius = CornerRadius.Zero,
                                        bottomRightCornerRadius = CornerRadius.Zero,
                                    )
                                }
                                drawPath(
                                    path = Path().apply { addRoundRect(shadowRoundRect) },
                                    color = shadowColor,
                                )
                            }
                        }
                        .clip(panelShape)
                        .background(drawerContainerColor)
                        .drawWithContent {
                            drawContent()
                            val strokePx = borderWidth.toPx()
                            val halfStroke = strokePx * 0.5f
                            val radiusPx = (18.dp.toPx() - halfStroke).coerceAtLeast(0f)
                            val cr = CornerRadius(radiusPx, radiusPx)
                            val outlineRect = if (isFlushLeft) {
                                RoundRect(
                                    left = -strokePx,
                                    top = halfStroke,
                                    right = size.width - halfStroke,
                                    bottom = size.height - halfStroke,
                                    topLeftCornerRadius = CornerRadius.Zero,
                                    bottomLeftCornerRadius = CornerRadius.Zero,
                                    topRightCornerRadius = cr,
                                    bottomRightCornerRadius = cr,
                                )
                            } else {
                                RoundRect(
                                    left = halfStroke,
                                    top = halfStroke,
                                    right = size.width + strokePx,
                                    bottom = size.height - halfStroke,
                                    topLeftCornerRadius = cr,
                                    bottomLeftCornerRadius = cr,
                                    topRightCornerRadius = CornerRadius.Zero,
                                    bottomRightCornerRadius = CornerRadius.Zero,
                                )
                            }
                            drawPath(
                                path = Path().apply { addRoundRect(outlineRect) },
                                color = drawerBorderColor,
                                style = Stroke(width = strokePx),
                            )
                        }
                        .then(openCloseDragModifier)
                        .pointerInput(Unit) {
                            detectTapGestures { }
                        }
                        .focusRequester(drawerFocusRequester)
                        .focusGroup()
                        .focusProperties {
                            onExit = { cancelFocusChange() }
                        }
                        .focusTarget()
                        .semantics {
                            isTraversalGroup = true
                            paneTitle = activePaneTitle
                            customActions = listOf(
                                CustomAccessibilityAction(label = closeDrawerLabel) {
                                    scope.launch { state.close() }
                                    true
                                },
                            )
                        },
                ) {
                    CompositionLocalProvider(LocalKlickContentColor provides panelContentColor) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(sideWindowInsets)
                                .padding(drawerContentPadding),
                            content = activeContent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KlickNavigationDrawerItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    supportingText: String? = null,
    badge: (@Composable () -> Unit)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val shapes = KlickTheme.shapes
    val shape = shapes.small
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val accentColor = accent.resolve(colors)
    val bgColor = when {
        !enabled -> if (selected) colors.disabledContainer else Color.Transparent
        selected -> accentColor
        else -> Color.Transparent
    }
    val fgColor = when {
        !enabled -> colors.onSurfaceDisabled
        selected -> colors.contentColorFor(accentColor)
        else -> colors.onSurface
    }
    val mutedColor = when {
        !enabled -> colors.onSurfaceDisabled
        selected -> fgColor.copy(alpha = 0.8f)
        else -> colors.onSurfaceMuted
    }

    if (selected) {
        KlickSurface(
            modifier = modifier
                .fillMaxWidth()
                .semantics {
                    this.selected = true
                    if (!enabled) disabled()
                },
            shape = shape,
            backgroundColor = bgColor,
            contentColor = fgColor,
            borderColor = if (enabled) colors.borderColorFor(accentColor) else colors.outlineDisabled,
            shadowEnabled = enabled,
            enabled = enabled,
            onClick = onClick,
            role = Role.Button,
            interactionSource = interactionSource,
            contentPadding = PaddingValues(horizontal = spacing.gutterMd, vertical = 10.dp),
        ) {
            KlickNavigationDrawerItemRow(
                label = label,
                icon = icon,
                supportingText = supportingText,
                badge = badge,
                contentColor = fgColor,
                mutedColor = mutedColor,
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .background(bgColor)
                .then(
                    if (enabled && isFocused) {
                        Modifier.border(width = 2.dp, color = colors.outlineFocus, shape = shape)
                    } else {
                        Modifier
                    },
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .semantics {
                    this.selected = false
                    if (!enabled) disabled()
                }
                .padding(horizontal = spacing.gutterMd, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickNavigationDrawerItemRow(
                label = label,
                icon = icon,
                supportingText = supportingText,
                badge = badge,
                contentColor = fgColor,
                mutedColor = mutedColor,
            )
        }
    }
}

@Composable
private fun KlickNavigationDrawerItemRow(
    label: String,
    icon: ImageVector?,
    supportingText: String?,
    badge: (@Composable () -> Unit)?,
    contentColor: Color,
    mutedColor: Color,
) {
    val spacing = KlickTheme.spacing
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
    ) {
        if (icon != null) {
            KlickIcon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            KlickText(
                text = label,
                style = KlickTextStyle.TitleMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!supportingText.isNullOrBlank()) {
                KlickText(
                    text = supportingText,
                    style = KlickTextStyle.LabelSmall,
                    color = mutedColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (badge != null) {
            badge()
        }
    }
}

@Preview(name = "KlickNavigationDrawer Light", showBackground = true)
@Composable
private fun KlickNavigationDrawerLightPreview() {
    KlickNavigationDrawerPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickNavigationDrawer Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickNavigationDrawerDarkPreview() {
    KlickNavigationDrawerPreviewContent(darkTheme = true)
}

@Composable
private fun KlickNavigationDrawerPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val state = rememberKlickNavigationDrawerState(initialValue = KlickDrawerValue.StartOpen)
        val scope = rememberCoroutineScope()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp)
                .background(KlickTheme.colors.canvas),
        ) {
            KlickNavigationDrawer(
                state = state,
                drawerWidth = 260.dp,
                drawerWindowInsets = WindowInsets(0),
                startDrawerContent = {
                    KlickText(text = "工作区目录", style = KlickTextStyle.HeadlineMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    KlickDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KlickNavigationDrawerItem(
                            label = "首页概览",
                            icon = KlickIcons.Home,
                            selected = true,
                            accent = KlickAccent.Yellow,
                            onClick = {},
                        )
                        KlickNavigationDrawerItem(
                            label = "本地文件夹",
                            icon = KlickIcons.Folder,
                            selected = false,
                            onClick = {},
                        )
                        KlickNavigationDrawerItem(
                            label = "偏好设置",
                            icon = KlickIcons.Settings,
                            selected = false,
                            onClick = {},
                        )
                    }
                },
                endDrawerContent = {
                    KlickText(text = "筛选面板", style = KlickTextStyle.HeadlineMedium)
                },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    KlickButton(
                        text = "打开抽屉",
                        variant = KlickButtonVariant.Primary,
                        onClick = { scope.launch { state.openStart() } },
                    )
                }
            }
        }
    }
}
