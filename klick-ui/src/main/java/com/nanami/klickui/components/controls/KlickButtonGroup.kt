package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.rememberKlickPressProgress
import com.nanami.klickui.components.overlays.KlickPopupMenu
import com.nanami.klickui.components.overlays.KlickPopupMenuEntry
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

enum class KlickButtonGroupStyle {
    Standard,
    Connected,
}

@Immutable
sealed interface KlickButtonGroupItem {
    val label: String
    val icon: ImageVector?
    val contentDescription: String?
    val enabled: Boolean
    val accent: KlickAccent?
    val supportingText: String?

    @Immutable
    data class Action(
        override val label: String,
        val onClick: () -> Unit,
        override val icon: ImageVector? = null,
        override val contentDescription: String? = null,
        override val enabled: Boolean = true,
        override val accent: KlickAccent? = null,
        val highlighted: Boolean = false,
        val destructive: Boolean = false,
        override val supportingText: String? = null,
    ) : KlickButtonGroupItem

    @Immutable
    data class Toggle(
        override val label: String,
        val checked: Boolean,
        val onCheckedChange: (Boolean) -> Unit,
        override val icon: ImageVector? = null,
        val checkedIcon: ImageVector? = null,
        override val contentDescription: String? = null,
        override val enabled: Boolean = true,
        override val accent: KlickAccent? = null,
        val showCheckIcon: Boolean = true,
        override val supportingText: String? = null,
    ) : KlickButtonGroupItem
}

@Immutable
internal data class KlickButtonGroupPartition(
    val visibleCount: Int,
    val hasOverflow: Boolean,
)

internal fun calculateKlickButtonGroupVisibleCount(
    itemWidths: List<Int>,
    availableWidth: Int,
    overflowTriggerWidth: Int,
    gapWidth: Int,
    maxVisibleItems: Int = Int.MAX_VALUE,
): KlickButtonGroupPartition {
    if (itemWidths.isEmpty()) {
        return KlickButtonGroupPartition(visibleCount = 0, hasOverflow = false)
    }
    val safeGap = gapWidth.coerceAtLeast(0)
    val safeOverflowWidth = overflowTriggerWidth.coerceAtLeast(0)
    val safeMaxVisible = maxVisibleItems.coerceAtLeast(0)

    if (availableWidth == Constraints.Infinity) {
        val visible = minOf(itemWidths.size, safeMaxVisible)
        return KlickButtonGroupPartition(
            visibleCount = visible,
            hasOverflow = visible < itemWidths.size,
        )
    }

    val safeAvailable = availableWidth.coerceAtLeast(0)
    if (itemWidths.size <= safeMaxVisible) {
        var totalAll = 0L
        itemWidths.forEachIndexed { index, width ->
            totalAll += width.coerceAtLeast(0)
            if (index > 0) totalAll += safeGap
        }
        if (totalAll <= safeAvailable) {
            return KlickButtonGroupPartition(
                visibleCount = itemWidths.size,
                hasOverflow = false,
            )
        }
    }

    var visible = 0
    var usedWithoutOverflow = 0L
    val limit = minOf(itemWidths.size, safeMaxVisible)
    while (visible < limit) {
        val nextWidth = itemWidths[visible].coerceAtLeast(0)
        val nextUsed = usedWithoutOverflow + nextWidth + if (visible > 0) safeGap else 0
        val totalWithOverflow = nextUsed + safeGap + safeOverflowWidth
        if (totalWithOverflow <= safeAvailable) {
            usedWithoutOverflow = nextUsed
            visible++
        } else {
            break
        }
    }

    return KlickButtonGroupPartition(
        visibleCount = visible,
        hasOverflow = visible < itemWidths.size,
    )
}

internal fun resolveKlickButtonGroupCellShape(
    index: Int,
    count: Int,
    shape: CornerBasedShape,
): CornerBasedShape {
    if (count <= 1) return shape
    return when {
        index <= 0 -> shape.copy(topEnd = ZeroCornerSize, bottomEnd = ZeroCornerSize)
        index >= count - 1 -> shape.copy(topStart = ZeroCornerSize, bottomStart = ZeroCornerSize)
        else -> shape.copy(
            topStart = ZeroCornerSize,
            topEnd = ZeroCornerSize,
            bottomEnd = ZeroCornerSize,
            bottomStart = ZeroCornerSize,
        )
    }
}

internal fun resolveKlickButtonGroupItemDisplayLabel(item: KlickButtonGroupItem): String =
    item.label.trim().ifEmpty { item.contentDescription?.trim().orEmpty() }

internal fun resolveKlickButtonGroupToggleLeadingIcon(
    item: KlickButtonGroupItem.Toggle,
): ImageVector? = when {
    item.checked && item.checkedIcon != null -> item.checkedIcon
    item.icon != null -> item.icon
    item.checked && item.showCheckIcon -> KlickIcons.Check
    else -> null
}

internal fun buildKlickButtonGroupOverflowEntries(
    overflowItems: List<KlickButtonGroupItem>,
    groupEnabled: Boolean = true,
    dismissOnToggle: Boolean = false,
): List<KlickPopupMenuEntry> = overflowItems.map { item ->
    val effectiveEnabled = groupEnabled && item.enabled
    val displayLabel = resolveKlickButtonGroupItemDisplayLabel(item)
    when (item) {
        is KlickButtonGroupItem.Action -> KlickPopupMenuEntry.Item(
            label = displayLabel,
            onClick = item.onClick,
            icon = item.icon,
            supportingText = item.supportingText,
            enabled = effectiveEnabled,
            highlighted = item.highlighted,
            destructive = item.destructive,
            dismissOnClick = true,
            selected = null,
        )

        is KlickButtonGroupItem.Toggle -> KlickPopupMenuEntry.Item(
            label = displayLabel,
            onClick = { item.onCheckedChange(!item.checked) },
            icon = if (item.checked && item.checkedIcon != null) item.checkedIcon else item.icon,
            supportingText = item.supportingText,
            enabled = effectiveEnabled,
            highlighted = false,
            destructive = false,
            dismissOnClick = dismissOnToggle,
            selected = item.checked,
        )
    }
}

private enum class KlickButtonGroupSlot {
    MeasureItems,
    MeasureOverflow,
    Content,
}

@Composable
fun KlickButtonGroup(
    items: List<KlickButtonGroupItem>,
    modifier: Modifier = Modifier,
    style: KlickButtonGroupStyle = KlickButtonGroupStyle.Standard,
    accent: KlickAccent = KlickAccent.Primary,
    shape: CornerBasedShape = KlickTheme.shapes.medium,
    checkedShape: Shape = CircleShape,
    itemSpacing: Dp = KlickTheme.spacing.gutterSm,
    minHeight: Dp = 42.dp,
    maxVisibleItems: Int = Int.MAX_VALUE,
    overflowIcon: ImageVector = KlickIcons.MoreVert,
    overflowContentDescription: String? = null,
    dismissOverflowOnToggle: Boolean = false,
    enabled: Boolean = true,
) {
    if (items.isEmpty()) return

    val elevation = KlickTheme.elevation
    val safeMinHeight = minHeight.coerceAtLeast(36.dp)
    val safeItemSpacing = itemSpacing.coerceAtLeast(0.dp)
    val resolvedOverflowDescription = overflowContentDescription ?: stringResource(R.string.klick_more_actions)
    var overflowExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(enabled) {
        if (!enabled) {
            overflowExpanded = false
        }
    }

    SubcomposeLayout(modifier = modifier) { constraints ->
        val minHeightPx = safeMinHeight.roundToPx()
        val gapPx = when (style) {
            KlickButtonGroupStyle.Standard -> safeItemSpacing.roundToPx()
            KlickButtonGroupStyle.Connected -> elevation.borderWidth.roundToPx()
        }
        val itemMeasureConstraints = Constraints(
            minWidth = 0,
            maxWidth = Constraints.Infinity,
            minHeight = minHeightPx,
            maxHeight = constraints.maxHeight.coerceAtLeast(minHeightPx),
        )

        val itemWidths = subcompose(KlickButtonGroupSlot.MeasureItems) {
            items.forEach { item ->
                KlickButtonGroupMeasureProbe(
                    item = item,
                    minHeight = safeMinHeight,
                )
            }
        }.map { measurable ->
            measurable.measure(itemMeasureConstraints).width
        }

        val overflowWidth = subcompose(KlickButtonGroupSlot.MeasureOverflow) {
            Box(modifier = Modifier.size(safeMinHeight))
        }.firstOrNull()?.measure(itemMeasureConstraints)?.width ?: minHeightPx

        val partition = calculateKlickButtonGroupVisibleCount(
            itemWidths = itemWidths,
            availableWidth = constraints.maxWidth,
            overflowTriggerWidth = overflowWidth,
            gapWidth = gapPx,
            maxVisibleItems = maxVisibleItems,
        )

        val visibleItems = items.take(partition.visibleCount)
        val overflowItems = if (partition.hasOverflow) items.drop(partition.visibleCount) else emptyList()
        val expandConnectedToFill = style == KlickButtonGroupStyle.Connected && constraints.hasFixedWidth

        val contentConstraints = when (style) {
            KlickButtonGroupStyle.Standard -> constraints.copy(minWidth = 0, minHeight = 0)
            KlickButtonGroupStyle.Connected -> constraints.copy(
                minWidth = if (expandConnectedToFill) constraints.minWidth else 0,
                minHeight = 0,
            )
        }

        val contentPlaceables = subcompose(KlickButtonGroupSlot.Content) {
            LaunchedEffect(overflowItems.isEmpty()) {
                if (overflowItems.isEmpty() && overflowExpanded) {
                    overflowExpanded = false
                }
            }

            when (style) {
                KlickButtonGroupStyle.Standard -> {
                    KlickButtonGroupStandardRow(
                        visibleItems = visibleItems,
                        overflowItems = overflowItems,
                        accent = accent,
                        shape = shape,
                        checkedShape = checkedShape,
                        itemSpacing = safeItemSpacing,
                        minHeight = safeMinHeight,
                        overflowIcon = overflowIcon,
                        overflowDescription = resolvedOverflowDescription,
                        overflowExpanded = overflowExpanded,
                        onOverflowExpandedChange = { overflowExpanded = it },
                        dismissOverflowOnToggle = dismissOverflowOnToggle,
                        enabled = enabled,
                    )
                }

                KlickButtonGroupStyle.Connected -> {
                    KlickButtonGroupConnectedBar(
                        visibleItems = visibleItems,
                        visibleItemWeights = itemWidths.take(partition.visibleCount),
                        overflowItems = overflowItems,
                        accent = accent,
                        shape = shape,
                        minHeight = safeMinHeight,
                        expandToFillWidth = expandConnectedToFill,
                        overflowIcon = overflowIcon,
                        overflowDescription = resolvedOverflowDescription,
                        overflowExpanded = overflowExpanded,
                        onOverflowExpandedChange = { overflowExpanded = it },
                        dismissOverflowOnToggle = dismissOverflowOnToggle,
                        enabled = enabled,
                    )
                }
            }
        }.map { it.measure(contentConstraints) }

        val contentWidth = contentPlaceables.maxOfOrNull { it.width } ?: 0
        val contentHeight = contentPlaceables.maxOfOrNull { it.height } ?: 0
        val layoutWidth = contentWidth.coerceIn(constraints.minWidth, constraints.maxWidth)
        val layoutHeight = contentHeight.coerceIn(constraints.minHeight, constraints.maxHeight)

        layout(layoutWidth, layoutHeight) {
            contentPlaceables.forEach { placeable ->
                placeable.placeRelative(0, 0)
            }
        }
    }
}

@Composable
private fun KlickButtonGroupMeasureProbe(
    item: KlickButtonGroupItem,
    minHeight: Dp,
) {
    val hasLabel = item.label.isNotBlank()
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = minHeight, minHeight = minHeight)
            .padding(horizontal = if (hasLabel) 14.dp else 0.dp),
        contentAlignment = Alignment.Center,
    ) {
        KlickButtonGroupItemLabelContent(
            item = item,
            contentColor = Color.Unspecified,
            animateCheckIcon = false,
        )
    }
}

@Composable
private fun KlickButtonGroupStandardRow(
    visibleItems: List<KlickButtonGroupItem>,
    overflowItems: List<KlickButtonGroupItem>,
    accent: KlickAccent,
    shape: CornerBasedShape,
    checkedShape: Shape,
    itemSpacing: Dp,
    minHeight: Dp,
    overflowIcon: ImageVector,
    overflowDescription: String,
    overflowExpanded: Boolean,
    onOverflowExpandedChange: (Boolean) -> Unit,
    dismissOverflowOnToggle: Boolean,
    enabled: Boolean,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(itemSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        visibleItems.forEachIndexed { index, item ->
            KlickButtonGroupStandardButton(
                item = item,
                index = index,
                groupAccent = accent,
                shape = shape,
                checkedShape = checkedShape,
                minHeight = minHeight,
                groupEnabled = enabled,
            )
        }
        if (overflowItems.isNotEmpty()) {
            KlickButtonGroupStandardOverflowButton(
                overflowItems = overflowItems,
                accent = accent,
                shape = shape,
                minHeight = minHeight,
                overflowIcon = overflowIcon,
                overflowDescription = overflowDescription,
                overflowExpanded = overflowExpanded,
                onOverflowExpandedChange = onOverflowExpandedChange,
                dismissOverflowOnToggle = dismissOverflowOnToggle,
                enabled = enabled,
            )
        }
    }
}

@Composable
private fun KlickButtonGroupStandardButton(
    item: KlickButtonGroupItem,
    index: Int,
    groupAccent: KlickAccent,
    shape: CornerBasedShape,
    checkedShape: Shape,
    minHeight: Dp,
    groupEnabled: Boolean,
) {
    val colors = KlickTheme.colors
    val effectiveEnabled = groupEnabled && item.enabled
    val resolvedAccentColor = (item.accent ?: groupAccent).resolve(colors)
    val hasLabel = item.label.isNotBlank()
    val interactionSource = remember(index, item.label) { MutableInteractionSource() }

    val isChecked = item is KlickButtonGroupItem.Toggle && item.checked
    val isHighlightedAction = item is KlickButtonGroupItem.Action && item.highlighted
    val isDestructiveAction = item is KlickButtonGroupItem.Action && item.destructive

    val targetContainer = when {
        !effectiveEnabled -> colors.disabledContainer
        isChecked -> resolvedAccentColor
        isHighlightedAction && isDestructiveAction -> colors.error
        isHighlightedAction -> resolvedAccentColor
        else -> colors.surface
    }
    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickButtonGroupStdBg_$index",
    )
    val contentColor = when {
        !effectiveEnabled -> colors.onSurfaceDisabled
        isChecked || isHighlightedAction -> colors.contentColorFor(targetContainer)
        isDestructiveAction -> colors.error
        else -> colors.onSurface
    }
    val borderColor = when {
        !effectiveEnabled -> colors.outlineDisabled
        isChecked || isHighlightedAction -> colors.borderColorFor(targetContainer)
        isDestructiveAction -> colors.error
        else -> colors.outline
    }

    val resolvedShape = if (isChecked) checkedShape else shape
    val semanticsModifier = when (item) {
        is KlickButtonGroupItem.Toggle -> Modifier.semantics {
            toggleableState = ToggleableState(item.checked)
            if (!hasLabel && !item.contentDescription.isNullOrBlank()) {
                contentDescription = item.contentDescription
            }
        }

        is KlickButtonGroupItem.Action -> if (!hasLabel && !item.contentDescription.isNullOrBlank()) {
            Modifier.semantics { contentDescription = item.contentDescription }
        } else {
            Modifier
        }
    }

    KlickSurface(
        modifier = Modifier
            .defaultMinSize(minWidth = minHeight)
            .height(minHeight)
            .then(semanticsModifier),
        shape = resolvedShape,
        backgroundColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
        shadowEnabled = effectiveEnabled,
        enabled = effectiveEnabled,
        onClick = {
            when (item) {
                is KlickButtonGroupItem.Action -> item.onClick()
                is KlickButtonGroupItem.Toggle -> item.onCheckedChange(!item.checked)
            }
        },
        role = if (item is KlickButtonGroupItem.Toggle) Role.Checkbox else Role.Button,
        interactionSource = interactionSource,
        contentPadding = PaddingValues(horizontal = if (hasLabel) 14.dp else 0.dp),
        contentAlignment = Alignment.Center,
    ) {
        KlickButtonGroupItemLabelContent(
            item = item,
            contentColor = contentColor,
            animateCheckIcon = true,
        )
    }
}

@Composable
private fun KlickButtonGroupStandardOverflowButton(
    overflowItems: List<KlickButtonGroupItem>,
    accent: KlickAccent,
    shape: CornerBasedShape,
    minHeight: Dp,
    overflowIcon: ImageVector,
    overflowDescription: String,
    overflowExpanded: Boolean,
    onOverflowExpandedChange: (Boolean) -> Unit,
    dismissOverflowOnToggle: Boolean,
    enabled: Boolean,
) {
    val colors = KlickTheme.colors
    val expandedStateText = stringResource(R.string.klick_button_group_overflow_expanded)
    val collapsedStateText = stringResource(R.string.klick_button_group_overflow_collapsed)
    val overflowEntries = remember(overflowItems, enabled, dismissOverflowOnToggle) {
        buildKlickButtonGroupOverflowEntries(
            overflowItems = overflowItems,
            groupEnabled = enabled,
            dismissOnToggle = dismissOverflowOnToggle,
        )
    }
    val containerColor = when {
        !enabled -> colors.disabledContainer
        overflowExpanded -> colors.surfaceSubtle
        else -> colors.surface
    }
    val contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled
    val borderColor = if (enabled) colors.outline else colors.outlineDisabled

    Box {
        KlickSurface(
            modifier = Modifier
                .size(minHeight)
                .semantics {
                    stateDescription = if (overflowExpanded) expandedStateText else collapsedStateText
                },
            shape = shape,
            backgroundColor = containerColor,
            contentColor = contentColor,
            borderColor = borderColor,
            shadowEnabled = enabled,
            pressed = overflowExpanded && enabled,
            enabled = enabled,
            onClick = { onOverflowExpandedChange(!overflowExpanded) },
            role = Role.Button,
            contentAlignment = Alignment.Center,
        ) {
            KlickIcon(
                imageVector = overflowIcon,
                contentDescription = overflowDescription,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
        }
        KlickPopupMenu(
            expanded = overflowExpanded && enabled && overflowEntries.isNotEmpty(),
            onDismissRequest = { onOverflowExpandedChange(false) },
            entries = overflowEntries,
            horizontalAlignment = Alignment.End,
            accent = accent,
        )
    }
}

@Composable
private fun KlickButtonGroupConnectedBar(
    visibleItems: List<KlickButtonGroupItem>,
    visibleItemWeights: List<Int>,
    overflowItems: List<KlickButtonGroupItem>,
    accent: KlickAccent,
    shape: CornerBasedShape,
    minHeight: Dp,
    expandToFillWidth: Boolean,
    overflowIcon: ImageVector,
    overflowDescription: String,
    overflowExpanded: Boolean,
    onOverflowExpandedChange: (Boolean) -> Unit,
    dismissOverflowOnToggle: Boolean,
    enabled: Boolean,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val borderColor = if (enabled) colors.outline else colors.outlineDisabled
    val hasOverflow = overflowItems.isNotEmpty()
    val totalCellCount = visibleItems.size + if (hasOverflow) 1 else 0

    KlickSurface(
        modifier = Modifier
            .then(if (expandToFillWidth) Modifier.fillMaxWidth() else Modifier)
            .height(minHeight),
        shape = shape,
        backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
        borderColor = borderColor,
        shadowEnabled = enabled,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
    ) {
        Row(
            modifier = Modifier
                .then(if (expandToFillWidth) Modifier.fillMaxWidth() else Modifier)
                .fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            visibleItems.forEachIndexed { index, item ->
                val cellShape = resolveKlickButtonGroupCellShape(
                    index = index,
                    count = totalCellCount,
                    shape = shape,
                )
                val itemWeight = visibleItemWeights.getOrElse(index) { 1 }.coerceAtLeast(1).toFloat()
                KlickButtonGroupConnectedCell(
                    item = item,
                    index = index,
                    groupAccent = accent,
                    cellShape = cellShape,
                    minHeight = minHeight,
                    groupEnabled = enabled,
                    modifier = Modifier
                        .then(if (expandToFillWidth) Modifier.weight(itemWeight) else Modifier)
                        .fillMaxHeight(),
                )
                if (index < totalCellCount - 1) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(elevation.borderWidth)
                            .background(borderColor),
                    )
                }
            }

            if (hasOverflow) {
                val overflowCellShape = resolveKlickButtonGroupCellShape(
                    index = totalCellCount - 1,
                    count = totalCellCount,
                    shape = shape,
                )
                KlickButtonGroupConnectedOverflowCell(
                    overflowItems = overflowItems,
                    accent = accent,
                    cellShape = overflowCellShape,
                    minHeight = minHeight,
                    overflowIcon = overflowIcon,
                    overflowDescription = overflowDescription,
                    overflowExpanded = overflowExpanded,
                    onOverflowExpandedChange = onOverflowExpandedChange,
                    dismissOverflowOnToggle = dismissOverflowOnToggle,
                    enabled = enabled,
                    modifier = Modifier
                        .width(minHeight)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun KlickButtonGroupConnectedCell(
    item: KlickButtonGroupItem,
    index: Int,
    groupAccent: KlickAccent,
    cellShape: CornerBasedShape,
    minHeight: Dp,
    groupEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val effectiveEnabled = groupEnabled && item.enabled
    val hasLabel = item.label.isNotBlank()
    val resolvedAccentColor = (item.accent ?: groupAccent).resolve(colors)
    val interactionSource = remember(index, item.label) { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val pressProgress = rememberKlickPressProgress(
        interactionSource = interactionSource,
        enabled = effectiveEnabled,
        pressDownSpec = KlickMotion.navItemPressSpec(),
        pressReleaseSpec = KlickMotion.pressReleaseSpec(),
    )

    val isChecked = item is KlickButtonGroupItem.Toggle && item.checked
    val isHighlightedAction = item is KlickButtonGroupItem.Action && item.highlighted
    val isDestructiveAction = item is KlickButtonGroupItem.Action && item.destructive

    val baseBackground = when {
        !effectiveEnabled && isChecked -> colors.surfaceSubtle
        !effectiveEnabled -> colors.disabledContainer
        isChecked -> resolvedAccentColor
        isHighlightedAction && isDestructiveAction -> colors.error
        isHighlightedAction -> resolvedAccentColor
        else -> colors.surface
    }
    val pressedOverlay = when {
        isChecked || isHighlightedAction -> baseBackground
        isDestructiveAction -> colors.error.copy(alpha = 0.14f)
        else -> colors.surfaceSubtle
    }
    val cellBackground by animateColorAsState(
        targetValue = lerp(baseBackground, pressedOverlay, pressProgress.value),
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickButtonGroupConnBg_$index",
    )
    val targetContent = when {
        !effectiveEnabled -> colors.onSurfaceDisabled
        isChecked || isHighlightedAction -> colors.contentColorFor(baseBackground)
        isDestructiveAction -> colors.error
        else -> colors.onSurface
    }
    val contentColor by animateColorAsState(
        targetValue = targetContent,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickButtonGroupConnFg_$index",
    )

    val interactionModifier = when (item) {
        is KlickButtonGroupItem.Action -> Modifier
            .then(
                if (!hasLabel && !item.contentDescription.isNullOrBlank()) {
                    Modifier.semantics { contentDescription = item.contentDescription }
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = effectiveEnabled,
                role = Role.Button,
                onClick = item.onClick,
            )

        is KlickButtonGroupItem.Toggle -> Modifier
            .then(
                if (!hasLabel && !item.contentDescription.isNullOrBlank()) {
                    Modifier.semantics { contentDescription = item.contentDescription }
                } else {
                    Modifier
                },
            )
            .toggleable(
                value = item.checked,
                enabled = effectiveEnabled,
                role = Role.Checkbox,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = item.onCheckedChange,
            )
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = minHeight)
            .background(cellBackground)
            .then(
                if (effectiveEnabled && isFocused) {
                    Modifier.border(width = 2.dp, color = colors.outlineFocus, shape = cellShape)
                } else {
                    Modifier
                },
            )
            .then(interactionModifier)
            .padding(horizontal = if (hasLabel) 14.dp else 0.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                val pressScale = if (effectiveEnabled) 1f - 0.04f * pressProgress.value else 1f
                scaleX = pressScale
                scaleY = pressScale
            },
        ) {
            KlickButtonGroupItemLabelContent(
                item = item,
                contentColor = contentColor,
                animateCheckIcon = true,
            )
        }
    }
}

@Composable
private fun KlickButtonGroupConnectedOverflowCell(
    overflowItems: List<KlickButtonGroupItem>,
    accent: KlickAccent,
    cellShape: CornerBasedShape,
    minHeight: Dp,
    overflowIcon: ImageVector,
    overflowDescription: String,
    overflowExpanded: Boolean,
    onOverflowExpandedChange: (Boolean) -> Unit,
    dismissOverflowOnToggle: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val pressProgress = rememberKlickPressProgress(
        interactionSource = interactionSource,
        pressed = overflowExpanded && enabled,
        enabled = enabled,
        pressDownSpec = KlickMotion.navItemPressSpec(),
        pressReleaseSpec = KlickMotion.pressReleaseSpec(),
    )
    val expandedStateText = stringResource(R.string.klick_button_group_overflow_expanded)
    val collapsedStateText = stringResource(R.string.klick_button_group_overflow_collapsed)
    val overflowEntries = remember(overflowItems, enabled, dismissOverflowOnToggle) {
        buildKlickButtonGroupOverflowEntries(
            overflowItems = overflowItems,
            groupEnabled = enabled,
            dismissOnToggle = dismissOverflowOnToggle,
        )
    }

    val baseBackground = when {
        !enabled -> colors.disabledContainer
        overflowExpanded -> colors.surfaceSubtle
        else -> colors.surface
    }
    val cellBackground by animateColorAsState(
        targetValue = lerp(baseBackground, colors.surfaceSubtle, pressProgress.value),
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickButtonGroupConnOverflowBg",
    )
    val contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = minHeight)
            .background(cellBackground)
            .then(
                if (enabled && isFocused) {
                    Modifier.border(width = 2.dp, color = colors.outlineFocus, shape = cellShape)
                } else {
                    Modifier
                },
            )
            .semantics {
                stateDescription = if (overflowExpanded) expandedStateText else collapsedStateText
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = { onOverflowExpandedChange(!overflowExpanded) },
            ),
        contentAlignment = Alignment.Center,
    ) {
        KlickIcon(
            imageVector = overflowIcon,
            contentDescription = overflowDescription,
            tint = contentColor,
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer {
                    val pressScale = if (enabled) 1f - 0.04f * pressProgress.value else 1f
                    scaleX = pressScale
                    scaleY = pressScale
                },
        )
        KlickPopupMenu(
            expanded = overflowExpanded && enabled && overflowEntries.isNotEmpty(),
            onDismissRequest = { onOverflowExpandedChange(false) },
            entries = overflowEntries,
            horizontalAlignment = Alignment.End,
            accent = accent,
        )
    }
}

@Composable
private fun KlickButtonGroupItemLabelContent(
    item: KlickButtonGroupItem,
    contentColor: Color,
    animateCheckIcon: Boolean,
) {
    val spacing = KlickTheme.spacing
    val hasLabel = item.label.isNotBlank()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        when (item) {
            is KlickButtonGroupItem.Action -> {
                if (item.icon != null) {
                    KlickIcon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    if (hasLabel) {
                        Spacer(modifier = Modifier.width(spacing.gutterXs))
                    }
                }
            }

            is KlickButtonGroupItem.Toggle -> {
                val resolvedIcon = resolveKlickButtonGroupToggleLeadingIcon(item)
                val usesAnimatedAutoCheck = item.icon == null && item.checkedIcon == null && item.showCheckIcon
                if (usesAnimatedAutoCheck && animateCheckIcon) {
                    AnimatedVisibility(
                        visible = item.checked,
                        enter = fadeIn(animationSpec = KlickMotion.stateSwitchSpec()) +
                            expandHorizontally(
                                animationSpec = KlickMotion.stateSwitchSpec(),
                                expandFrom = Alignment.Start,
                            ),
                        exit = fadeOut(animationSpec = KlickMotion.stateSwitchSpec()) +
                            shrinkHorizontally(
                                animationSpec = KlickMotion.stateSwitchSpec(),
                                shrinkTowards = Alignment.Start,
                            ),
                        label = "klickButtonGroupCheck",
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KlickIcon(
                                imageVector = KlickIcons.Check,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(15.dp),
                            )
                            if (hasLabel) {
                                Spacer(modifier = Modifier.width(spacing.gutterXs))
                            }
                        }
                    }
                } else if (resolvedIcon != null) {
                    KlickIcon(
                        imageVector = resolvedIcon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(if (item.icon == null) 15.dp else 18.dp),
                    )
                    if (hasLabel) {
                        Spacer(modifier = Modifier.width(spacing.gutterXs))
                    }
                }
            }
        }

        if (hasLabel) {
            val emphasized = (item is KlickButtonGroupItem.Toggle && item.checked) ||
                (item is KlickButtonGroupItem.Action && item.highlighted)
            KlickText(
                text = item.label,
                style = if (emphasized) KlickTextStyle.LabelLarge else KlickTextStyle.LabelMedium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(name = "KlickButtonGroup Light", showBackground = true, widthDp = 360)
@Composable
private fun KlickButtonGroupLightPreview() {
    KlickButtonGroupPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickButtonGroup Dark",
    showBackground = true,
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickButtonGroupDarkPreview() {
    KlickButtonGroupPreviewContent(darkTheme = true)
}

@Composable
private fun KlickButtonGroupPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val sampleItems = listOf(
            KlickButtonGroupItem.Toggle(
                label = "网格",
                icon = KlickIcons.GridView,
                checked = true,
                onCheckedChange = {},
            ),
            KlickButtonGroupItem.Toggle(
                label = "标尺",
                checked = false,
                onCheckedChange = {},
            ),
            KlickButtonGroupItem.Action(
                label = "导出",
                icon = KlickIcons.Download,
                highlighted = true,
                accent = KlickAccent.Mint,
                onClick = {},
            ),
            KlickButtonGroupItem.Action(
                label = "分享",
                icon = KlickIcons.Share,
                onClick = {},
            ),
            KlickButtonGroupItem.Action(
                label = "删除",
                icon = KlickIcons.Delete,
                destructive = true,
                onClick = {},
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            KlickButtonGroup(
                items = sampleItems,
                style = KlickButtonGroupStyle.Standard,
                accent = KlickAccent.Yellow,
            )
            KlickButtonGroup(
                items = sampleItems,
                style = KlickButtonGroupStyle.Connected,
                accent = KlickAccent.Mint,
                modifier = Modifier.fillMaxWidth(),
            )
            KlickButtonGroup(
                items = sampleItems.take(3),
                style = KlickButtonGroupStyle.Connected,
                enabled = false,
            )
        }
    }
}
