package com.nanami.klickui.components.overlays

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.rememberKlickPressProgress
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.delay

@Immutable
sealed interface KlickPopupMenuEntry {
    /**
     * 弹出菜单操作项。
     *
     * - [highlighted] 仅表示视觉主色强调（整行填充强调色，常用于推荐或默认主动作），不表达“可选中”语义。
     * - [selected] 表示可选菜单项的勾选状态：`null` 为普通动作项；`false` 为未勾选可选态；`true` 为已勾选态（渲染尾部对勾并写入无障碍选中语义）。
     * - [trailingText] 用于展示轻量尾部辅助信息（如快捷键、倍速或短状态），保持数据类不可变与重组稳定。
     */
    @Immutable
    data class Item(
        val label: String,
        val onClick: () -> Unit,
        val icon: ImageVector? = null,
        val supportingText: String? = null,
        val enabled: Boolean = true,
        val highlighted: Boolean = false,
        val destructive: Boolean = false,
        val dismissOnClick: Boolean = true,
        val selected: Boolean? = null,
        val trailingText: String? = null,
    ) : KlickPopupMenuEntry

    @Immutable
    data class Submenu(
        val label: String,
        val entries: List<KlickPopupMenuEntry>,
        val icon: ImageVector? = null,
        val supportingText: String? = null,
        val enabled: Boolean = true,
        val trailingText: String? = null,
    ) : KlickPopupMenuEntry

    @Immutable
    data class SectionHeader(val title: String) : KlickPopupMenuEntry

    data object Divider : KlickPopupMenuEntry
}

internal const val KlickPopupMenuMaxSubmenuDepth = 4

internal fun resolveKlickPopupMenuTrailingText(trailingText: String?): String? =
    trailingText?.trim()?.takeIf { it.isNotEmpty() }

internal fun isKlickPopupMenuEntryFocusable(entry: KlickPopupMenuEntry): Boolean = when (entry) {
    is KlickPopupMenuEntry.Item -> entry.enabled
    is KlickPopupMenuEntry.Submenu -> entry.enabled && entry.entries.isNotEmpty()
    is KlickPopupMenuEntry.SectionHeader,
    KlickPopupMenuEntry.Divider,
    -> false
}

internal fun resolveKlickPopupMenuNextFocusIndex(
    entries: List<KlickPopupMenuEntry>,
    currentIndex: Int,
    delta: Int,
): Int {
    if (entries.isEmpty() || delta == 0) return -1
    val step = if (delta > 0) 1 else -1
    val start = if (currentIndex in entries.indices) {
        currentIndex
    } else if (step > 0) {
        -1
    } else {
        entries.size
    }
    for (offset in 1..entries.size) {
        val candidate = (start + offset * step).mod(entries.size)
        if (isKlickPopupMenuEntryFocusable(entries[candidate])) {
            return candidate
        }
    }
    return -1
}

internal fun resolveKlickPopupMenuBoundaryFocusIndex(
    entries: List<KlickPopupMenuEntry>,
    first: Boolean,
): Int {
    if (entries.isEmpty()) return -1
    return if (first) {
        entries.indexOfFirst { isKlickPopupMenuEntryFocusable(it) }
    } else {
        entries.indexOfLast { isKlickPopupMenuEntryFocusable(it) }
    }
}

internal enum class KlickPopupMenuKeyAction {
    MoveNext,
    MovePrevious,
    MoveFirst,
    MoveLast,
    OpenSubmenu,
    CloseLevel,
    Dismiss,
    None,
}

internal fun resolveKlickPopupMenuKeyAction(
    key: Key,
    isRtl: Boolean,
    depth: Int,
    isCurrentSubmenu: Boolean,
): KlickPopupMenuKeyAction = when (key) {
    Key.DirectionDown -> KlickPopupMenuKeyAction.MoveNext
    Key.DirectionUp -> KlickPopupMenuKeyAction.MovePrevious
    Key.MoveHome -> KlickPopupMenuKeyAction.MoveFirst
    Key.MoveEnd -> KlickPopupMenuKeyAction.MoveLast
    Key.Escape -> if (depth > 0) KlickPopupMenuKeyAction.CloseLevel else KlickPopupMenuKeyAction.Dismiss
    Key.DirectionRight -> when {
        !isRtl && isCurrentSubmenu -> KlickPopupMenuKeyAction.OpenSubmenu
        isRtl && depth > 0 -> KlickPopupMenuKeyAction.CloseLevel
        else -> KlickPopupMenuKeyAction.None
    }
    Key.DirectionLeft -> when {
        isRtl && isCurrentSubmenu -> KlickPopupMenuKeyAction.OpenSubmenu
        !isRtl && depth > 0 -> KlickPopupMenuKeyAction.CloseLevel
        else -> KlickPopupMenuKeyAction.None
    }
    else -> KlickPopupMenuKeyAction.None
}

internal data class KlickSubmenuPlacement(
    val offset: IntOffset,
    val openedOnEndSide: Boolean,
    val openedAbove: Boolean,
)

internal fun calculateKlickSubmenuPosition(
    anchorBounds: IntRect,
    windowSize: IntSize,
    layoutDirection: LayoutDirection,
    popupContentSize: IntSize,
    shadowOffsetPx: Int,
    horizontalGapPx: Int = 4,
    edgeMarginPx: Int = 8,
): KlickSubmenuPlacement {
    val safeShadowPx = shadowOffsetPx.coerceAtLeast(0)
    val safeEdgePx = edgeMarginPx.coerceAtLeast(0)
    val safeGapPx = horizontalGapPx.coerceAtLeast(0)
    val submenuBodyWidth = (popupContentSize.width - safeShadowPx).coerceAtLeast(0)
    val submenuBodyHeight = (popupContentSize.height - safeShadowPx).coerceAtLeast(0)

    val maxX = (windowSize.width - popupContentSize.width - safeEdgePx).coerceAtLeast(0)
    val minX = safeEdgePx.coerceAtMost(maxX)

    val rightX = anchorBounds.right + safeGapPx
    val leftX = anchorBounds.left - submenuBodyWidth - safeGapPx
    val fitsRight = rightX + popupContentSize.width <= windowSize.width - safeEdgePx
    val fitsLeft = leftX >= safeEdgePx
    val preferRight = layoutDirection == LayoutDirection.Ltr

    val (rawX, openedOnEndSide) = when {
        preferRight && fitsRight -> rightX to true
        !preferRight && fitsLeft -> leftX to true
        preferRight && fitsLeft -> leftX to false
        !preferRight && fitsRight -> rightX to false
        else -> {
            val spaceRight = (windowSize.width - anchorBounds.right).coerceAtLeast(0)
            val spaceLeft = anchorBounds.left.coerceAtLeast(0)
            val pickRight = if (preferRight) spaceRight >= spaceLeft else spaceRight > spaceLeft
            val pickedX = if (pickRight) rightX else leftX
            pickedX to (pickRight == preferRight)
        }
    }
    val x = rawX.coerceIn(minX, maxX)

    val maxY = (windowSize.height - popupContentSize.height - safeEdgePx).coerceAtLeast(0)
    val minY = safeEdgePx.coerceAtMost(maxY)
    val downY = anchorBounds.top
    val fitsDown = downY + popupContentSize.height <= windowSize.height - safeEdgePx
    val upY = anchorBounds.bottom - submenuBodyHeight
    val openedAbove = !fitsDown && upY < downY
    val y = if (fitsDown) {
        downY.coerceIn(minY, maxY)
    } else {
        upY.coerceIn(minY, maxY)
    }

    return KlickSubmenuPlacement(
        offset = IntOffset(x = x, y = y),
        openedOnEndSide = openedOnEndSide,
        openedAbove = openedAbove,
    )
}

private class KlickSubmenuPositionProvider(
    private val density: Density,
    private val shadowOffset: Dp,
    private val horizontalGap: Dp = 4.dp,
    private val edgeMargin: Dp = 8.dp,
    private val onPlacementResolved: (openedOnEndSide: Boolean, openedAbove: Boolean) -> Unit,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val placement = with(density) {
            calculateKlickSubmenuPosition(
                anchorBounds = anchorBounds,
                windowSize = windowSize,
                layoutDirection = layoutDirection,
                popupContentSize = popupContentSize,
                shadowOffsetPx = shadowOffset.roundToPx(),
                horizontalGapPx = horizontalGap.roundToPx(),
                edgeMarginPx = edgeMargin.roundToPx(),
            )
        }
        onPlacementResolved(placement.openedOnEndSide, placement.openedAbove)
        return placement.offset
    }
}

@Immutable
data class KlickPopupMenuGroup(
    val title: String? = null,
    val items: List<KlickPopupMenuEntry.Item>,
)

internal data class KlickPopupMenuPlacement(
    val offset: IntOffset,
    val openedAbove: Boolean,
)

internal fun flattenKlickPopupMenuGroups(
    groups: List<KlickPopupMenuGroup>,
): List<KlickPopupMenuEntry> {
    val nonEmptyGroups = groups.filter { it.items.isNotEmpty() }
    if (nonEmptyGroups.isEmpty()) return emptyList()
    return buildList {
        nonEmptyGroups.forEachIndexed { index, group ->
            if (!group.title.isNullOrBlank()) {
                add(KlickPopupMenuEntry.SectionHeader(group.title))
            }
            addAll(group.items)
            if (index < nonEmptyGroups.lastIndex) {
                add(KlickPopupMenuEntry.Divider)
            }
        }
    }
}

internal fun calculateKlickPopupMenuPosition(
    anchorBounds: IntRect,
    windowSize: IntSize,
    layoutDirection: LayoutDirection,
    popupContentSize: IntSize,
    horizontalAlignment: Alignment.Horizontal,
    shadowOffsetPx: Int,
    verticalGapPx: Int,
    edgeMarginPx: Int,
    extraOffset: IntOffset = IntOffset.Zero,
): KlickPopupMenuPlacement {
    val safeShadowPx = shadowOffsetPx.coerceAtLeast(0)
    val safeEdgePx = edgeMarginPx.coerceAtLeast(0)
    val menuBodyWidth = (popupContentSize.width - safeShadowPx).coerceAtLeast(0)
    val menuBodyHeight = (popupContentSize.height - safeShadowPx).coerceAtLeast(0)

    val alignLeft = when (horizontalAlignment) {
        Alignment.Start -> layoutDirection == LayoutDirection.Ltr
        Alignment.End -> layoutDirection == LayoutDirection.Rtl
        else -> null
    }
    val baseX = when (alignLeft) {
        true -> anchorBounds.left
        false -> anchorBounds.right - menuBodyWidth
        null -> anchorBounds.left + (anchorBounds.width - menuBodyWidth) / 2
    }
    val directedOffsetX = if (layoutDirection == LayoutDirection.Rtl) -extraOffset.x else extraOffset.x
    val maxX = (windowSize.width - popupContentSize.width - safeEdgePx).coerceAtLeast(0)
    val minX = safeEdgePx.coerceAtMost(maxX)
    val x = (baseX + directedOffsetX).coerceIn(minX, maxX)

    val belowY = anchorBounds.bottom + verticalGapPx + extraOffset.y
    val aboveY = anchorBounds.top - menuBodyHeight - verticalGapPx - extraOffset.y
    val maxY = (windowSize.height - popupContentSize.height - safeEdgePx).coerceAtLeast(0)
    val minY = safeEdgePx.coerceAtMost(maxY)

    val fitsBelow = belowY + popupContentSize.height <= windowSize.height - safeEdgePx
    val fitsAbove = aboveY >= safeEdgePx
    val openedAbove = !fitsBelow && fitsAbove
    val y = if (openedAbove) {
        aboveY.coerceIn(minY, maxY)
    } else {
        belowY.coerceIn(minY, maxY)
    }

    return KlickPopupMenuPlacement(
        offset = IntOffset(x = x, y = y),
        openedAbove = openedAbove,
    )
}

private class KlickPopupMenuPositionProvider(
    private val density: Density,
    private val horizontalAlignment: Alignment.Horizontal,
    private val contentOffset: DpOffset,
    private val shadowOffset: Dp,
    private val verticalGap: Dp = 6.dp,
    private val edgeMargin: Dp = 8.dp,
    private val onPlacementResolved: (Boolean) -> Unit,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val placement = with(density) {
            calculateKlickPopupMenuPosition(
                anchorBounds = anchorBounds,
                windowSize = windowSize,
                layoutDirection = layoutDirection,
                popupContentSize = popupContentSize,
                horizontalAlignment = horizontalAlignment,
                shadowOffsetPx = shadowOffset.roundToPx(),
                verticalGapPx = verticalGap.roundToPx(),
                edgeMarginPx = edgeMargin.roundToPx(),
                extraOffset = IntOffset(contentOffset.x.roundToPx(), contentOffset.y.roundToPx()),
            )
        }
        onPlacementResolved(placement.openedAbove)
        return placement.offset
    }
}

@JvmName("KlickPopupMenuGrouped")
@Composable
fun KlickPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    groups: List<KlickPopupMenuGroup>,
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    offset: DpOffset = DpOffset.Zero,
    minWidth: Dp = 180.dp,
    maxWidth: Dp = 280.dp,
    maxHeight: Dp = 320.dp,
    accent: KlickAccent = KlickAccent.Primary,
) {
    val flattenedEntries = remember(groups) { flattenKlickPopupMenuGroups(groups) }
    KlickPopupMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        entries = flattenedEntries,
        modifier = modifier,
        horizontalAlignment = horizontalAlignment,
        offset = offset,
        minWidth = minWidth,
        maxWidth = maxWidth,
        maxHeight = maxHeight,
        accent = accent,
    )
}

@Composable
fun KlickPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    entries: List<KlickPopupMenuEntry>,
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    offset: DpOffset = DpOffset.Zero,
    minWidth: Dp = 180.dp,
    maxWidth: Dp = 280.dp,
    maxHeight: Dp = 320.dp,
    accent: KlickAccent = KlickAccent.Primary,
) {
    val elevation = KlickTheme.elevation
    val density = LocalDensity.current

    var shouldShowPopup by remember { mutableStateOf(expanded) }
    var animatingOpen by remember { mutableStateOf(false) }
    var openedAbove by remember { mutableStateOf(false) }

    LaunchedEffect(expanded) {
        if (expanded) {
            shouldShowPopup = true
            withFrameNanos { }
            animatingOpen = true
        } else if (shouldShowPopup) {
            animatingOpen = false
            delay(KlickMotion.ModalExitDurationMillis.toLong())
            shouldShowPopup = false
        }
    }

    if (!shouldShowPopup || entries.isEmpty()) return

    val menuScale by animateFloatAsState(
        targetValue = if (animatingOpen) 1f else 0.96f,
        animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickPopupMenuScale",
    )
    val menuAlpha by animateFloatAsState(
        targetValue = if (animatingOpen) 1f else 0f,
        animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickPopupMenuAlpha",
    )
    val closedOffsetY = if (openedAbove) 6.dp else (-6).dp
    val menuOffsetY by animateDpAsState(
        targetValue = if (animatingOpen) 0.dp else closedOffsetY,
        animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickPopupMenuOffsetY",
    )

    val positionProvider = remember(
        density,
        horizontalAlignment,
        offset,
        elevation.shadowOffset,
    ) {
        KlickPopupMenuPositionProvider(
            density = density,
            horizontalAlignment = horizontalAlignment,
            contentOffset = offset,
            shadowOffset = elevation.shadowOffset,
            onPlacementResolved = { above ->
                if (openedAbove != above) {
                    openedAbove = above
                }
            },
        )
    }

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        Box(
            modifier = modifier
                .graphicsLayer {
                    val bodyWidth = (size.width - elevation.shadowOffset.toPx()).coerceAtLeast(0f)
                    val pivotX = if (size.width > 0f) (bodyWidth * 0.5f) / size.width else 0.5f
                    val pivotY = if (openedAbove) 1f else 0f
                    transformOrigin = TransformOrigin(pivotX, pivotY)
                    scaleX = menuScale
                    scaleY = menuScale
                    alpha = menuAlpha
                    translationY = menuOffsetY.toPx()
                }
                .absolutePadding(
                    right = elevation.shadowOffset,
                    bottom = elevation.shadowOffset,
                ),
        ) {
            KlickPopupMenuContent(
                entries = entries,
                onDismissRequest = onDismissRequest,
                minWidth = minWidth,
                maxWidth = maxWidth,
                maxHeight = maxHeight,
                accent = accent,
            )
        }
    }
}

@Composable
fun KlickPopupMenuContent(
    entries: List<KlickPopupMenuEntry>,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = 180.dp,
    maxWidth: Dp = 280.dp,
    maxHeight: Dp = 320.dp,
    accent: KlickAccent = KlickAccent.Primary,
) {
    KlickPopupMenuPanel(
        entries = entries,
        onDismissAll = onDismissRequest,
        onCloseLevel = onDismissRequest,
        depth = 0,
        autoFocusFirstItem = false,
        modifier = modifier,
        minWidth = minWidth,
        maxWidth = maxWidth,
        maxHeight = maxHeight,
        accent = accent,
    )
}

@Composable
private fun KlickPopupMenuPanel(
    entries: List<KlickPopupMenuEntry>,
    onDismissAll: () -> Unit,
    onCloseLevel: () -> Unit,
    depth: Int,
    autoFocusFirstItem: Boolean,
    modifier: Modifier = Modifier,
    minWidth: Dp = 180.dp,
    maxWidth: Dp = 280.dp,
    maxHeight: Dp = 320.dp,
    accent: KlickAccent = KlickAccent.Primary,
) {
    val colors = KlickTheme.colors
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val accentColor = accent.resolve(colors)

    val containerFocusRequester = remember { FocusRequester() }
    val itemFocusRequesters = remember(entries.size) { List(entries.size) { FocusRequester() } }
    var focusedIndex by remember(entries) { mutableIntStateOf(-1) }
    var openSubmenuIndex by remember(entries) { mutableIntStateOf(-1) }

    LaunchedEffect(entries, autoFocusFirstItem) {
        withFrameNanos { }
        if (autoFocusFirstItem) {
            val first = resolveKlickPopupMenuBoundaryFocusIndex(entries, first = true)
            if (first in itemFocusRequesters.indices) {
                focusedIndex = first
                runCatching { itemFocusRequesters[first].requestFocus() }
                return@LaunchedEffect
            }
        }
        runCatching { containerFocusRequester.requestFocus() }
    }

    KlickSurface(
        modifier = modifier
            .focusRequester(containerFocusRequester)
            .focusGroup()
            .focusTarget()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val currentEntry = entries.getOrNull(focusedIndex)
                val isCurrentSubmenu = currentEntry is KlickPopupMenuEntry.Submenu &&
                    currentEntry.enabled &&
                    currentEntry.entries.isNotEmpty() &&
                    depth < KlickPopupMenuMaxSubmenuDepth
                when (
                    resolveKlickPopupMenuKeyAction(
                        key = keyEvent.key,
                        isRtl = isRtl,
                        depth = depth,
                        isCurrentSubmenu = isCurrentSubmenu,
                    )
                ) {
                    KlickPopupMenuKeyAction.MoveNext -> {
                        val next = resolveKlickPopupMenuNextFocusIndex(entries, focusedIndex, +1)
                        if (next in itemFocusRequesters.indices) {
                            focusedIndex = next
                            openSubmenuIndex = -1
                            runCatching { itemFocusRequesters[next].requestFocus() }
                        }
                        true
                    }
                    KlickPopupMenuKeyAction.MovePrevious -> {
                        val prev = resolveKlickPopupMenuNextFocusIndex(entries, focusedIndex, -1)
                        if (prev in itemFocusRequesters.indices) {
                            focusedIndex = prev
                            openSubmenuIndex = -1
                            runCatching { itemFocusRequesters[prev].requestFocus() }
                        }
                        true
                    }
                    KlickPopupMenuKeyAction.MoveFirst -> {
                        val first = resolveKlickPopupMenuBoundaryFocusIndex(entries, first = true)
                        if (first in itemFocusRequesters.indices) {
                            focusedIndex = first
                            openSubmenuIndex = -1
                            runCatching { itemFocusRequesters[first].requestFocus() }
                        }
                        true
                    }
                    KlickPopupMenuKeyAction.MoveLast -> {
                        val last = resolveKlickPopupMenuBoundaryFocusIndex(entries, first = false)
                        if (last in itemFocusRequesters.indices) {
                            focusedIndex = last
                            openSubmenuIndex = -1
                            runCatching { itemFocusRequesters[last].requestFocus() }
                        }
                        true
                    }
                    KlickPopupMenuKeyAction.OpenSubmenu -> {
                        if (isCurrentSubmenu) {
                            openSubmenuIndex = focusedIndex
                            true
                        } else {
                            false
                        }
                    }
                    KlickPopupMenuKeyAction.CloseLevel -> {
                        onCloseLevel()
                        true
                    }
                    KlickPopupMenuKeyAction.Dismiss -> {
                        onDismissAll()
                        true
                    }
                    KlickPopupMenuKeyAction.None -> false
                }
            },
        shape = KlickTheme.shapes.medium,
        backgroundColor = colors.surfaceElevated,
        borderColor = colors.outline,
        shadowEnabled = true,
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = minWidth, max = maxWidth)
                .width(IntrinsicSize.Max)
                .heightIn(max = maxHeight)
                .verticalScroll(rememberScrollState()),
        ) {
            entries.forEachIndexed { index, entry ->
                KlickPopupMenuEntryRow(
                    entry = entry,
                    index = index,
                    accentColor = accentColor,
                    accent = accent,
                    depth = depth,
                    minWidth = minWidth,
                    maxWidth = maxWidth,
                    maxHeight = maxHeight,
                    focusRequester = itemFocusRequesters[index],
                    isSubmenuOpen = openSubmenuIndex == index,
                    onFocused = { focusedIndex = index },
                    onOpenSubmenu = {
                        openSubmenuIndex = if (openSubmenuIndex == index) -1 else index
                    },
                    onCloseSubmenu = {
                        if (openSubmenuIndex == index) {
                            openSubmenuIndex = -1
                        }
                        runCatching { itemFocusRequesters[index].requestFocus() }
                    },
                    onCloseSiblingSubmenus = { openSubmenuIndex = -1 },
                    onDismissAll = onDismissAll,
                )
            }
        }
    }
}

@Composable
private fun KlickSubmenuPopup(
    expanded: Boolean,
    label: String,
    entries: List<KlickPopupMenuEntry>,
    depth: Int,
    minWidth: Dp,
    maxWidth: Dp,
    maxHeight: Dp,
    accent: KlickAccent,
    onCloseLevel: () -> Unit,
    onDismissAll: () -> Unit,
) {
    val elevation = KlickTheme.elevation
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    var shouldShowPopup by remember { mutableStateOf(expanded) }
    var animatingOpen by remember { mutableStateOf(false) }
    var openedOnEndSide by remember { mutableStateOf(true) }
    var openedAbove by remember { mutableStateOf(false) }

    LaunchedEffect(expanded) {
        if (expanded) {
            shouldShowPopup = true
            withFrameNanos { }
            animatingOpen = true
        } else if (shouldShowPopup) {
            animatingOpen = false
            delay(KlickMotion.ModalExitDurationMillis.toLong())
            shouldShowPopup = false
        }
    }

    if (!shouldShowPopup || entries.isEmpty()) return

    val menuScale by animateFloatAsState(
        targetValue = if (animatingOpen) 1f else 0.96f,
        animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickSubmenuScale",
    )
    val menuAlpha by animateFloatAsState(
        targetValue = if (animatingOpen) 1f else 0f,
        animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickSubmenuAlpha",
    )
    val openedOnRight = (openedOnEndSide && !isRtl) || (!openedOnEndSide && isRtl)
    val closedOffsetX = if (openedOnRight) (-6).dp else 6.dp
    val menuOffsetX by animateDpAsState(
        targetValue = if (animatingOpen) 0.dp else closedOffsetX,
        animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickSubmenuOffsetX",
    )

    val positionProvider = remember(density, elevation.shadowOffset) {
        KlickSubmenuPositionProvider(
            density = density,
            shadowOffset = elevation.shadowOffset,
            onPlacementResolved = { endSide, above ->
                if (openedOnEndSide != endSide) openedOnEndSide = endSide
                if (openedAbove != above) openedAbove = above
            },
        )
    }

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onCloseLevel,
        properties = PopupProperties(focusable = true),
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    val pivotX = if (openedOnRight) 0f else 1f
                    val pivotY = if (openedAbove) 1f else 0f
                    transformOrigin = TransformOrigin(pivotX, pivotY)
                    scaleX = menuScale
                    scaleY = menuScale
                    alpha = menuAlpha
                    translationX = menuOffsetX.toPx()
                }
                .absolutePadding(
                    right = elevation.shadowOffset,
                    bottom = elevation.shadowOffset,
                )
                .semantics {
                    isTraversalGroup = true
                    paneTitle = label
                },
        ) {
            KlickPopupMenuPanel(
                entries = entries,
                onDismissAll = onDismissAll,
                onCloseLevel = onCloseLevel,
                depth = depth,
                autoFocusFirstItem = true,
                minWidth = minWidth,
                maxWidth = maxWidth,
                maxHeight = maxHeight,
                accent = accent,
            )
        }
    }
}

@Composable
private fun KlickPopupMenuEntryRow(
    entry: KlickPopupMenuEntry,
    index: Int,
    accentColor: Color,
    accent: KlickAccent,
    depth: Int,
    minWidth: Dp,
    maxWidth: Dp,
    maxHeight: Dp,
    focusRequester: FocusRequester,
    isSubmenuOpen: Boolean,
    onFocused: () -> Unit,
    onOpenSubmenu: () -> Unit,
    onCloseSubmenu: () -> Unit,
    onCloseSiblingSubmenus: () -> Unit,
    onDismissAll: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    when (entry) {
        is KlickPopupMenuEntry.SectionHeader -> {
            KlickText(
                text = entry.title,
                style = KlickTextStyle.LabelSmall,
                color = colors.onSurfaceMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            )
        }

        KlickPopupMenuEntry.Divider -> {
            KlickDivider(
                thickness = 1.dp,
                color = colors.divider,
            )
        }

        is KlickPopupMenuEntry.Submenu -> {
            val canOpen = entry.enabled && entry.entries.isNotEmpty() && depth < KlickPopupMenuMaxSubmenuDepth
            val interactionSource = remember(index, entry.label) { MutableInteractionSource() }
            val isFocused by interactionSource.collectIsFocusedAsState()
            val pressProgress = rememberKlickPressProgress(
                interactionSource = interactionSource,
                enabled = canOpen,
            )
            val baseContainer = when {
                !canOpen -> colors.surfaceElevated
                isSubmenuOpen -> colors.surfaceSubtle
                else -> colors.surfaceElevated
            }
            val targetContainer = lerp(baseContainer, colors.surfaceSubtle, pressProgress.value)
            val rowBackground by animateColorAsState(
                targetValue = targetContainer,
                animationSpec = KlickMotion.stateSwitchSpec(),
                label = "klickPopupSubmenuRowBg",
            )
            val rowContentColor = if (canOpen) colors.onSurface else colors.onSurfaceDisabled
            val mutedContentColor = if (canOpen) colors.onSurfaceMuted else colors.onSurfaceDisabled
            val resolvedTrailingText = resolveKlickPopupMenuTrailingText(entry.trailingText)
            val submenuStateDesc = stringResource(
                if (isSubmenuOpen) R.string.klick_submenu_expanded else R.string.klick_submenu_collapsed,
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { if (it.isFocused) onFocused() }
                        .background(rowBackground)
                        .then(
                            if (canOpen && isFocused) {
                                Modifier.border(width = 2.dp, color = colors.outlineFocus)
                            } else {
                                Modifier
                            },
                        )
                        .semantics {
                            stateDescription = submenuStateDesc
                        }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            enabled = canOpen,
                            role = Role.Button,
                            onClick = onOpenSubmenu,
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (entry.icon != null) {
                        KlickIcon(
                            imageVector = entry.icon,
                            contentDescription = null,
                            tint = rowContentColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(spacing.gutterSm))
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        KlickText(
                            text = entry.label,
                            style = if (isSubmenuOpen) KlickTextStyle.LabelLarge else KlickTextStyle.BodyMedium,
                            color = rowContentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!entry.supportingText.isNullOrBlank()) {
                            KlickText(
                                text = entry.supportingText,
                                style = KlickTextStyle.LabelSmall,
                                color = mutedContentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (resolvedTrailingText != null) {
                        Spacer(modifier = Modifier.width(spacing.gutterSm))
                        KlickText(
                            text = resolvedTrailingText,
                            style = KlickTextStyle.LabelSmall,
                            color = mutedContentColor,
                            fontFeatureSettings = "tnum",
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    KlickIcon(
                        imageVector = KlickIcons.ChevronRight,
                        contentDescription = null,
                        tint = mutedContentColor,
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer { scaleX = if (isRtl) -1f else 1f },
                    )
                }

                if (canOpen) {
                    KlickSubmenuPopup(
                        expanded = isSubmenuOpen,
                        label = entry.label,
                        entries = entry.entries,
                        depth = depth + 1,
                        minWidth = minWidth,
                        maxWidth = maxWidth,
                        maxHeight = maxHeight,
                        accent = accent,
                        onCloseLevel = onCloseSubmenu,
                        onDismissAll = onDismissAll,
                    )
                }
            }
        }

        is KlickPopupMenuEntry.Item -> {
            val interactionSource = remember(index, entry.label) { MutableInteractionSource() }
            val isFocused by interactionSource.collectIsFocusedAsState()
            val pressProgress = rememberKlickPressProgress(
                interactionSource = interactionSource,
                enabled = entry.enabled,
            )
            val baseContainer = when {
                !entry.enabled -> colors.surfaceElevated
                entry.highlighted && entry.destructive -> colors.error
                entry.highlighted -> accentColor
                else -> colors.surfaceElevated
            }
            val pressedOverlay = when {
                entry.highlighted -> baseContainer
                entry.destructive -> colors.error.copy(alpha = 0.14f)
                else -> colors.surfaceSubtle
            }
            val targetContainer = lerp(baseContainer, pressedOverlay, pressProgress.value)
            val rowBackground by animateColorAsState(
                targetValue = targetContainer,
                animationSpec = KlickMotion.stateSwitchSpec(),
                label = "klickPopupMenuRowBg",
            )
            val rowContentColor = when {
                !entry.enabled -> colors.onSurfaceDisabled
                entry.highlighted -> colors.contentColorFor(baseContainer)
                entry.destructive -> colors.error
                else -> colors.onSurface
            }

            val resolvedTrailingText = resolveKlickPopupMenuTrailingText(entry.trailingText)
            val mutedContentColor = when {
                !entry.enabled -> colors.onSurfaceDisabled
                entry.highlighted || entry.destructive -> rowContentColor.copy(alpha = 0.8f)
                else -> colors.onSurfaceMuted
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged { if (it.isFocused) onFocused() }
                    .background(rowBackground)
                    .then(
                        if (entry.enabled && isFocused) {
                            Modifier.border(width = 2.dp, color = colors.outlineFocus)
                        } else {
                            Modifier
                        },
                    )
                    .then(
                        if (entry.selected != null) {
                            Modifier.semantics {
                                selected = entry.selected
                            }
                        } else {
                            Modifier
                        },
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = entry.enabled,
                        role = Role.Button,
                        onClick = {
                            onCloseSiblingSubmenus()
                            entry.onClick()
                            if (entry.dismissOnClick) {
                                onDismissAll()
                            }
                        },
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (entry.icon != null) {
                    KlickIcon(
                        imageVector = entry.icon,
                        contentDescription = null,
                        tint = rowContentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    KlickText(
                        text = entry.label,
                        style = if (entry.highlighted || entry.selected == true) {
                            KlickTextStyle.LabelLarge
                        } else {
                            KlickTextStyle.BodyMedium
                        },
                        color = rowContentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!entry.supportingText.isNullOrBlank()) {
                        KlickText(
                            text = entry.supportingText,
                            style = KlickTextStyle.LabelSmall,
                            color = mutedContentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (resolvedTrailingText != null) {
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    KlickText(
                        text = resolvedTrailingText,
                        style = KlickTextStyle.LabelSmall,
                        color = mutedContentColor,
                        fontFeatureSettings = "tnum",
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                if (entry.selected != null) {
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    if (entry.selected) {
                        if (entry.enabled && !entry.highlighted && !entry.destructive) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(color = accentColor, shape = CircleShape)
                                    .border(
                                        width = KlickTheme.elevation.borderWidth,
                                        color = colors.borderColorFor(accentColor),
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                KlickIcon(
                                    imageVector = KlickIcons.Check,
                                    contentDescription = null,
                                    tint = colors.contentColorFor(accentColor),
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                        } else {
                            KlickIcon(
                                imageVector = KlickIcons.Check,
                                contentDescription = null,
                                tint = rowContentColor,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Preview(name = "KlickPopupMenu Light", showBackground = true)
@Composable
private fun KlickPopupMenuLightPreview() {
    KlickPopupMenuPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickPopupMenu Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickPopupMenuDarkPreview() {
    KlickPopupMenuPreviewContent(darkTheme = true)
}

@Composable
private fun KlickPopupMenuPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val entries = flattenKlickPopupMenuGroups(
            listOf(
                KlickPopupMenuGroup(
                    title = "Playback Speed",
                    items = listOf(
                        KlickPopupMenuEntry.Item(
                            label = "Normal",
                            selected = false,
                            trailingText = "1.0x",
                            onClick = {},
                        ),
                        KlickPopupMenuEntry.Item(
                            label = "Fast",
                            selected = true,
                            trailingText = "1.5x",
                            onClick = {},
                        ),
                    ),
                ),
                KlickPopupMenuGroup(
                    title = "Actions",
                    items = listOf(
                        KlickPopupMenuEntry.Item(
                            label = "Edit Preset",
                            icon = KlickIcons.Edit,
                            highlighted = true,
                            trailingText = "Ctrl+E",
                            onClick = {},
                        ),
                        KlickPopupMenuEntry.Item(
                            label = "Duplicate",
                            icon = KlickIcons.ContentCopy,
                            supportingText = "Create copy in workspace",
                            trailingText = "Ctrl+D",
                            onClick = {},
                        ),
                        KlickPopupMenuEntry.Item(
                            label = "Archive (Disabled)",
                            icon = KlickIcons.Bookmark,
                            enabled = false,
                            onClick = {},
                        ),
                    ),
                ),
                KlickPopupMenuGroup(
                    items = listOf(
                        KlickPopupMenuEntry.Item(
                            label = "Delete Preset",
                            icon = KlickIcons.Delete,
                            destructive = true,
                            onClick = {},
                        ),
                    ),
                ),
            ),
        ) + listOf(
            KlickPopupMenuEntry.Divider,
            KlickPopupMenuEntry.Submenu(
                label = "Export As",
                icon = KlickIcons.Share,
                entries = listOf(
                    KlickPopupMenuEntry.Item("PNG Lossless", onClick = {}, selected = true),
                    KlickPopupMenuEntry.Item("WebP 85%", onClick = {}, selected = false),
                ),
            ),
        )
        Box(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickPopupMenuContent(
                entries = entries,
                onDismissRequest = {},
            )
        }
    }
}
