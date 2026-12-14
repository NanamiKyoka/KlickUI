package com.nanami.klickui.components.overlays

import android.content.res.Configuration
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.klickShadowSafeVerticalScroll
import com.nanami.klickui.theme.KlickColors
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.delay

enum class KlickTooltipPlacement {
    Auto,
    Top,
    Bottom,
    Start,
    End,
}

enum class KlickTooltipTone {
    Surface,
    Inverse,
}

@Stable
class KlickTooltipState(
    initialIsVisible: Boolean = false,
) {
    var isVisible: Boolean by mutableStateOf(initialIsVisible)
        private set

    fun show() {
        isVisible = true
    }

    fun dismiss() {
        isVisible = false
    }
}

@Composable
fun rememberKlickTooltipState(
    initialIsVisible: Boolean = false,
): KlickTooltipState = remember {
    KlickTooltipState(initialIsVisible = initialIsVisible)
}

@Immutable
internal data class KlickTooltipPositionResult(
    val offset: IntOffset,
    val resolvedPlacement: KlickTooltipPlacement,
)

@Immutable
internal data class KlickTooltipStyle(
    val backgroundColor: Color,
    val contentColor: Color,
    val borderColor: Color,
)

private data class KlickTooltipCandidate(
    val placement: KlickTooltipPlacement,
    val rawX: Int,
    val rawY: Int,
    val slack: Int,
)

internal fun resolveKlickTooltipStyle(
    tone: KlickTooltipTone,
    colors: KlickColors,
): KlickTooltipStyle = when (tone) {
    KlickTooltipTone.Surface -> KlickTooltipStyle(
        backgroundColor = colors.surfaceElevated,
        contentColor = colors.onSurface,
        borderColor = colors.outline,
    )

    KlickTooltipTone.Inverse -> KlickTooltipStyle(
        backgroundColor = colors.inverseSurface,
        contentColor = colors.onInverseSurface,
        borderColor = colors.borderColorFor(colors.inverseSurface),
    )
}

internal fun calculateKlickTooltipPosition(
    anchorBounds: IntRect,
    windowSize: IntSize,
    layoutDirection: LayoutDirection,
    popupContentSize: IntSize,
    preferredPlacement: KlickTooltipPlacement,
    shadowOffsetPx: Int,
    gapPx: Int,
    edgeMarginPx: Int,
    extraOffset: IntOffset = IntOffset.Zero,
): KlickTooltipPositionResult {
    val safeShadowPx = shadowOffsetPx.coerceAtLeast(0)
    val safeGapPx = gapPx.coerceAtLeast(0)
    val safeEdgePx = edgeMarginPx.coerceAtLeast(0)
    val bodyWidth = (popupContentSize.width - safeShadowPx).coerceAtLeast(0)
    val bodyHeight = (popupContentSize.height - safeShadowPx).coerceAtLeast(0)

    val maxX = (windowSize.width - popupContentSize.width - safeEdgePx).coerceAtLeast(0)
    val minX = safeEdgePx.coerceAtMost(maxX)
    val maxY = (windowSize.height - popupContentSize.height - safeEdgePx).coerceAtLeast(0)
    val minY = safeEdgePx.coerceAtMost(maxY)

    val directedExtraX = if (layoutDirection == LayoutDirection.Rtl) -extraOffset.x else extraOffset.x
    val centeredX = anchorBounds.left + (anchorBounds.width - bodyWidth) / 2 + directedExtraX
    val centeredY = anchorBounds.top + (anchorBounds.height - bodyHeight) / 2 + extraOffset.y

    fun evaluate(placement: KlickTooltipPlacement): KlickTooltipCandidate {
        return when (placement) {
            KlickTooltipPlacement.Top,
            KlickTooltipPlacement.Auto,
            -> {
                val rawY = anchorBounds.top - bodyHeight - safeGapPx + extraOffset.y
                val topSlack = rawY - safeEdgePx
                val bottomSlack = (windowSize.height - safeEdgePx) - (rawY + popupContentSize.height)
                KlickTooltipCandidate(
                    placement = KlickTooltipPlacement.Top,
                    rawX = centeredX,
                    rawY = rawY,
                    slack = minOf(topSlack, bottomSlack),
                )
            }

            KlickTooltipPlacement.Bottom -> {
                val rawY = anchorBounds.bottom + safeGapPx + extraOffset.y
                val topSlack = rawY - safeEdgePx
                val bottomSlack = (windowSize.height - safeEdgePx) - (rawY + popupContentSize.height)
                KlickTooltipCandidate(
                    placement = KlickTooltipPlacement.Bottom,
                    rawX = centeredX,
                    rawY = rawY,
                    slack = minOf(topSlack, bottomSlack),
                )
            }

            KlickTooltipPlacement.Start -> {
                val rawX = if (layoutDirection == LayoutDirection.Ltr) {
                    anchorBounds.left - bodyWidth - safeGapPx + directedExtraX
                } else {
                    anchorBounds.right + safeGapPx + directedExtraX
                }
                val leftSlack = rawX - safeEdgePx
                val rightSlack = (windowSize.width - safeEdgePx) - (rawX + popupContentSize.width)
                KlickTooltipCandidate(
                    placement = KlickTooltipPlacement.Start,
                    rawX = rawX,
                    rawY = centeredY,
                    slack = minOf(leftSlack, rightSlack),
                )
            }

            KlickTooltipPlacement.End -> {
                val rawX = if (layoutDirection == LayoutDirection.Ltr) {
                    anchorBounds.right + safeGapPx + directedExtraX
                } else {
                    anchorBounds.left - bodyWidth - safeGapPx + directedExtraX
                }
                val leftSlack = rawX - safeEdgePx
                val rightSlack = (windowSize.width - safeEdgePx) - (rawX + popupContentSize.width)
                KlickTooltipCandidate(
                    placement = KlickTooltipPlacement.End,
                    rawX = rawX,
                    rawY = centeredY,
                    slack = minOf(leftSlack, rightSlack),
                )
            }
        }
    }

    val candidateOrder = when (preferredPlacement) {
        KlickTooltipPlacement.Auto -> listOf(
            KlickTooltipPlacement.Top,
            KlickTooltipPlacement.Bottom,
            KlickTooltipPlacement.End,
            KlickTooltipPlacement.Start,
        )

        KlickTooltipPlacement.Top -> listOf(
            KlickTooltipPlacement.Top,
            KlickTooltipPlacement.Bottom,
        )

        KlickTooltipPlacement.Bottom -> listOf(
            KlickTooltipPlacement.Bottom,
            KlickTooltipPlacement.Top,
        )

        KlickTooltipPlacement.Start -> listOf(
            KlickTooltipPlacement.Start,
            KlickTooltipPlacement.End,
        )

        KlickTooltipPlacement.End -> listOf(
            KlickTooltipPlacement.End,
            KlickTooltipPlacement.Start,
        )
    }

    val evaluated = candidateOrder.map(::evaluate)
    val chosen = evaluated.firstOrNull { it.slack >= 0 } ?: evaluated.maxBy { it.slack }

    return KlickTooltipPositionResult(
        offset = IntOffset(
            x = chosen.rawX.coerceIn(minX, maxX),
            y = chosen.rawY.coerceIn(minY, maxY),
        ),
        resolvedPlacement = chosen.placement,
    )
}

internal class KlickAnchorPopupPositionProvider(
    private val density: Density,
    private val preferredPlacement: KlickTooltipPlacement,
    private val contentOffset: DpOffset,
    private val shadowOffset: Dp,
    private val gap: Dp = 8.dp,
    private val edgeMargin: Dp = 8.dp,
    private val onPlacementResolved: (KlickTooltipPlacement) -> Unit = {},
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val result = with(density) {
            calculateKlickTooltipPosition(
                anchorBounds = anchorBounds,
                windowSize = windowSize,
                layoutDirection = layoutDirection,
                popupContentSize = popupContentSize,
                preferredPlacement = preferredPlacement,
                shadowOffsetPx = shadowOffset.roundToPx(),
                gapPx = gap.roundToPx(),
                edgeMarginPx = edgeMargin.roundToPx(),
                extraOffset = IntOffset(contentOffset.x.roundToPx(), contentOffset.y.roundToPx()),
            )
        }
        onPlacementResolved(result.resolvedPlacement)
        return result.offset
    }
}

@Composable
fun KlickTooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    state: KlickTooltipState = rememberKlickTooltipState(),
    placement: KlickTooltipPlacement = KlickTooltipPlacement.Auto,
    tone: KlickTooltipTone = KlickTooltipTone.Surface,
    enableUserInput: Boolean = true,
    focusable: Boolean = true,
    maxWidth: Dp = 240.dp,
    maxLines: Int = 3,
    offset: DpOffset = DpOffset.Zero,
    content: @Composable () -> Unit,
) {
    KlickTooltipBox(
        tooltip = {
            KlickText(
                text = text,
                style = KlickTextStyle.LabelMedium,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
        },
        modifier = modifier,
        state = state,
        placement = placement,
        tone = tone,
        enableUserInput = enableUserInput && text.isNotEmpty(),
        focusable = focusable,
        maxWidth = maxWidth,
        offset = offset,
        content = content,
    )
}

@Composable
fun KlickTooltipBox(
    tooltip: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    state: KlickTooltipState = rememberKlickTooltipState(),
    placement: KlickTooltipPlacement = KlickTooltipPlacement.Auto,
    tone: KlickTooltipTone = KlickTooltipTone.Surface,
    enableUserInput: Boolean = true,
    focusable: Boolean = true,
    maxWidth: Dp = 260.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
    offset: DpOffset = DpOffset.Zero,
    content: @Composable () -> Unit,
) {
    val showTooltipLabel = stringResource(R.string.klick_show_tooltip)
    val tooltipPaneTitle = stringResource(R.string.klick_tooltip)
    val dismissTooltipLabel = stringResource(R.string.klick_dismiss_tooltip)

    Box(
        modifier = modifier
            .onPreviewKeyEvent { keyEvent ->
                if (state.isVisible && keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.Escape) {
                    state.dismiss()
                    true
                } else {
                    false
                }
            }
            .klickTooltipGestures(
                enabled = enableUserInput,
                state = state,
            )
            .then(
                if (enableUserInput) {
                    Modifier.semantics(mergeDescendants = false) {
                        onLongClick(label = showTooltipLabel) {
                            state.show()
                            true
                        }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        content()

        KlickAnchoredPopup(
            visible = state.isVisible,
            onDismissRequest = state::dismiss,
            placement = placement,
            offset = offset,
            gap = 8.dp,
            focusable = focusable,
            paneTitle = tooltipPaneTitle,
            dismissLabel = dismissTooltipLabel,
            announceAsLiveRegion = true,
        ) {
            KlickTooltipBubble(
                tone = tone,
                maxWidth = maxWidth,
                contentPadding = contentPadding,
                content = tooltip,
            )
        }
    }
}

@Composable
fun KlickPopover(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    placement: KlickTooltipPlacement = KlickTooltipPlacement.Bottom,
    offset: DpOffset = DpOffset.Zero,
    minWidth: Dp = 180.dp,
    maxWidth: Dp = 320.dp,
    maxHeight: Dp = 360.dp,
    shape: Shape = KlickTheme.shapes.medium,
    backgroundColor: Color = KlickTheme.colors.surfaceElevated,
    borderColor: Color = KlickTheme.colors.outline,
    contentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.gutterMd),
    focusable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val popoverPaneTitle = stringResource(R.string.klick_popover)
    val closeLabel = stringResource(R.string.klick_close)

    KlickAnchoredPopup(
        visible = visible,
        onDismissRequest = onDismissRequest,
        placement = placement,
        offset = offset,
        gap = 8.dp,
        focusable = focusable,
        paneTitle = popoverPaneTitle,
        dismissLabel = closeLabel,
        announceAsLiveRegion = false,
    ) {
        KlickPopoverCard(
            modifier = modifier,
            minWidth = minWidth,
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            shape = shape,
            backgroundColor = backgroundColor,
            borderColor = borderColor,
            contentPadding = contentPadding,
            content = content,
        )
    }
}

@Composable
private fun KlickTooltipBubble(
    tone: KlickTooltipTone,
    maxWidth: Dp,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val style = resolveKlickTooltipStyle(tone = tone, colors = KlickTheme.colors)
    KlickSurface(
        modifier = modifier.widthIn(max = maxWidth),
        shape = KlickTheme.shapes.small,
        backgroundColor = style.backgroundColor,
        contentColor = style.contentColor,
        borderColor = style.borderColor,
        shadowEnabled = true,
        contentPadding = contentPadding,
    ) {
        content()
    }
}

@Composable
private fun KlickPopoverCard(
    minWidth: Dp,
    maxWidth: Dp,
    maxHeight: Dp,
    shape: Shape,
    backgroundColor: Color,
    borderColor: Color,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val elevation = KlickTheme.elevation
    val scrollState = rememberScrollState()

    KlickSurface(
        modifier = modifier,
        shape = shape,
        backgroundColor = backgroundColor,
        borderColor = borderColor,
        shadowEnabled = true,
        contentPadding = contentPadding,
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = minWidth, max = maxWidth)
                .heightIn(max = maxHeight)
                .klickShadowSafeVerticalScroll(
                    state = scrollState,
                    shadowOffset = elevation.shadowOffset,
                ),
            content = content,
        )
    }
}

@Composable
private fun KlickAnchoredPopup(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    placement: KlickTooltipPlacement,
    offset: DpOffset,
    gap: Dp,
    focusable: Boolean,
    paneTitle: String,
    dismissLabel: String,
    announceAsLiveRegion: Boolean,
    content: @Composable () -> Unit,
) {
    val elevation = KlickTheme.elevation
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current

    var shouldShowPopup by remember { mutableStateOf(visible) }
    var animatingOpen by remember { mutableStateOf(false) }
    var resolvedPlacement by remember(placement) {
        mutableStateOf(
            if (placement == KlickTooltipPlacement.Auto) KlickTooltipPlacement.Top else placement,
        )
    }

    LaunchedEffect(visible) {
        if (visible) {
            shouldShowPopup = true
            withFrameNanos { }
            animatingOpen = true
        } else if (shouldShowPopup) {
            animatingOpen = false
            delay(KlickMotion.ModalExitDurationMillis.toLong())
            shouldShowPopup = false
        }
    }

    if (!shouldShowPopup) return

    val popupScale by animateFloatAsState(
        targetValue = if (animatingOpen) 1f else 0.96f,
        animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickAnchoredPopupScale",
    )
    val popupAlpha by animateFloatAsState(
        targetValue = if (animatingOpen) 1f else 0f,
        animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickAnchoredPopupAlpha",
    )

    val isPhysicalLeft = (resolvedPlacement == KlickTooltipPlacement.Start && layoutDirection == LayoutDirection.Ltr) ||
        (resolvedPlacement == KlickTooltipPlacement.End && layoutDirection == LayoutDirection.Rtl)
    val isPhysicalRight = (resolvedPlacement == KlickTooltipPlacement.End && layoutDirection == LayoutDirection.Ltr) ||
        (resolvedPlacement == KlickTooltipPlacement.Start && layoutDirection == LayoutDirection.Rtl)

    val closedOffsetX = when {
        isPhysicalLeft -> 6.dp
        isPhysicalRight -> (-6).dp
        else -> 0.dp
    }
    val closedOffsetY = when (resolvedPlacement) {
        KlickTooltipPlacement.Top -> 6.dp
        KlickTooltipPlacement.Bottom -> (-6).dp
        else -> 0.dp
    }
    val popupOffsetX by animateDpAsState(
        targetValue = if (animatingOpen) 0.dp else closedOffsetX,
        animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickAnchoredPopupOffsetX",
    )
    val popupOffsetY by animateDpAsState(
        targetValue = if (animatingOpen) 0.dp else closedOffsetY,
        animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickAnchoredPopupOffsetY",
    )

    val positionProvider = remember(
        density,
        placement,
        offset,
        elevation.shadowOffset,
        gap,
    ) {
        KlickAnchorPopupPositionProvider(
            density = density,
            preferredPlacement = placement,
            contentOffset = offset,
            shadowOffset = elevation.shadowOffset,
            gap = gap,
            onPlacementResolved = { nextPlacement ->
                if (resolvedPlacement != nextPlacement) {
                    resolvedPlacement = nextPlacement
                }
            },
        )
    }

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(
            focusable = focusable,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        Box(
            modifier = Modifier
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.Escape) {
                        onDismissRequest()
                        true
                    } else {
                        false
                    }
                }
                .graphicsLayer {
                    val bodyWidth = (size.width - elevation.shadowOffset.toPx()).coerceAtLeast(0f)
                    val bodyHeight = (size.height - elevation.shadowOffset.toPx()).coerceAtLeast(0f)
                    val bodyCenterX = if (size.width > 0f) (bodyWidth * 0.5f) / size.width else 0.5f
                    val bodyCenterY = if (size.height > 0f) (bodyHeight * 0.5f) / size.height else 0.5f
                    val bodyRight = if (size.width > 0f) bodyWidth / size.width else 1f
                    val bodyBottom = if (size.height > 0f) bodyHeight / size.height else 1f
                    transformOrigin = when {
                        resolvedPlacement == KlickTooltipPlacement.Top -> TransformOrigin(bodyCenterX, bodyBottom)
                        resolvedPlacement == KlickTooltipPlacement.Bottom -> TransformOrigin(bodyCenterX, 0f)
                        isPhysicalLeft -> TransformOrigin(bodyRight, bodyCenterY)
                        isPhysicalRight -> TransformOrigin(0f, bodyCenterY)
                        else -> TransformOrigin(bodyCenterX, bodyCenterY)
                    }
                    scaleX = popupScale
                    scaleY = popupScale
                    alpha = popupAlpha
                    translationX = popupOffsetX.toPx()
                    translationY = popupOffsetY.toPx()
                }
                .absolutePadding(
                    right = elevation.shadowOffset,
                    bottom = elevation.shadowOffset,
                )
                .semantics {
                    this.paneTitle = paneTitle
                    if (announceAsLiveRegion) {
                        liveRegion = LiveRegionMode.Polite
                    }
                    dismiss(label = dismissLabel) {
                        onDismissRequest()
                        true
                    }
                },
        ) {
            content()
        }
    }
}

private fun Modifier.klickTooltipGestures(
    enabled: Boolean,
    state: KlickTooltipState,
): Modifier {
    if (!enabled) return this
    return this
        .pointerInput(state) {
            awaitEachGesture {
                val longPressTimeout = viewConfiguration.longPressTimeoutMillis
                val touchSlop = viewConfiguration.touchSlop
                val pass = PointerEventPass.Initial
                val down = awaitFirstDown(requireUnconsumed = false, pass = pass)
                if (down.type != PointerType.Touch && down.type != PointerType.Stylus) {
                    return@awaitEachGesture
                }
                try {
                    withTimeout(longPressTimeout) {
                        while (true) {
                            val event = awaitPointerEvent(pass = pass)
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed || change.isConsumed) {
                                break
                            }
                            if ((change.position - down.position).getDistance() > touchSlop) {
                                break
                            }
                        }
                    }
                } catch (_: PointerEventTimeoutCancellationException) {
                    state.show()
                    while (currentEvent.changes.any { it.pressed }) {
                        val event = awaitPointerEvent(pass = pass)
                        event.changes.forEach { it.consume() }
                    }
                }
            }
        }
        .pointerInput(state) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(pass = PointerEventPass.Main)
                    when (event.type) {
                        PointerEventType.Enter -> {
                            if (event.changes.any { it.type == PointerType.Mouse || it.type == PointerType.Stylus }) {
                                state.show()
                            }
                        }

                        PointerEventType.Exit -> {
                            if (state.isVisible &&
                                event.changes.any { it.type == PointerType.Mouse || it.type == PointerType.Stylus }
                            ) {
                                state.dismiss()
                            }
                        }
                    }
                }
            }
        }
}

@Preview(name = "KlickTooltip & Popover Light", showBackground = true)
@Composable
private fun KlickTooltipLightPreview() {
    KlickTooltipPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickTooltip & Popover Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickTooltipDarkPreview() {
    KlickTooltipPreviewContent(darkTheme = true)
}

@Composable
private fun KlickTooltipPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val spacing = KlickTheme.spacing
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                KlickTooltipBubble(
                    tone = KlickTooltipTone.Surface,
                    maxWidth = 220.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    KlickText(text = "Surface tooltip", style = KlickTextStyle.LabelMedium)
                }
                KlickTooltipBubble(
                    tone = KlickTooltipTone.Inverse,
                    maxWidth = 220.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    KlickText(text = "Inverse tooltip", style = KlickTextStyle.LabelMedium)
                }
            }

            KlickPopoverCard(
                minWidth = 220.dp,
                maxWidth = 280.dp,
                maxHeight = 260.dp,
                shape = KlickTheme.shapes.medium,
                backgroundColor = KlickTheme.colors.surfaceElevated,
                borderColor = KlickTheme.colors.outline,
                contentPadding = PaddingValues(spacing.gutterMd),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                    KlickText(text = "Quick Filters", style = KlickTextStyle.LabelLarge)
                    KlickText(
                        text = "Anchor popover with hard border and offset shadow.",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }
            }
        }
    }
}
