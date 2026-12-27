package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.nanami.klickui.R
import com.nanami.klickui.components.display.KlickLoadingIndicator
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
import kotlin.math.roundToInt

@Immutable
internal data class KlickSplitButtonInteractiveState(
    val primaryInteractive: Boolean,
    val menuInteractive: Boolean,
)

@Immutable
internal data class KlickSplitButtonPlacement(
    val totalWidth: Int,
    val totalHeight: Int,
    val leadingX: Int,
    val trailingX: Int,
    val dividerX: Int,
)

internal fun resolveKlickSplitButtonInteractiveState(
    enabled: Boolean,
    primaryEnabled: Boolean,
    menuEnabled: Boolean,
    loading: Boolean,
    hasMenuEntries: Boolean = true,
): KlickSplitButtonInteractiveState = KlickSplitButtonInteractiveState(
    primaryInteractive = enabled && primaryEnabled && !loading,
    menuInteractive = enabled && menuEnabled && !loading && hasMenuEntries,
)

internal fun resolveKlickSplitLeadingShape(shape: CornerBasedShape): CornerBasedShape =
    shape.copy(topEnd = ZeroCornerSize, bottomEnd = ZeroCornerSize)

internal fun resolveKlickSplitTrailingShape(shape: CornerBasedShape): CornerBasedShape =
    shape.copy(topStart = ZeroCornerSize, bottomStart = ZeroCornerSize)

internal fun resolveKlickSplitButtonSegmentZIndex(
    isFocused: Boolean,
    isPressed: Boolean,
    isEnabled: Boolean,
): Float = when {
    isFocused -> 3f
    isEnabled && !isPressed -> 2f
    else -> 1f
}

internal fun resolveKlickSplitButtonLeadingMaxWidth(
    maxWidth: Int,
    trailingWidth: Int,
    seamOverlapPx: Int,
    dividerWidthPx: Int,
): Int {
    if (maxWidth == Constraints.Infinity) return Constraints.Infinity
    return (maxWidth - trailingWidth + seamOverlapPx - dividerWidthPx).coerceAtLeast(0)
}

internal fun resolveKlickSplitButtonPlacement(
    leadingWidth: Int,
    trailingWidth: Int,
    height: Int,
    seamOverlapPx: Int,
    dividerWidthPx: Int,
    layoutDirection: LayoutDirection,
): KlickSplitButtonPlacement {
    val safeLeading = leadingWidth.coerceAtLeast(0)
    val safeTrailing = trailingWidth.coerceAtLeast(0)
    val safeHeight = height.coerceAtLeast(0)
    val safeDivider = dividerWidthPx.coerceAtLeast(0)

    return if (safeDivider > 0) {
        val totalWidth = safeLeading + safeDivider + safeTrailing
        if (layoutDirection == LayoutDirection.Rtl) {
            KlickSplitButtonPlacement(
                totalWidth = totalWidth,
                totalHeight = safeHeight,
                leadingX = safeTrailing + safeDivider,
                trailingX = 0,
                dividerX = safeTrailing,
            )
        } else {
            KlickSplitButtonPlacement(
                totalWidth = totalWidth,
                totalHeight = safeHeight,
                leadingX = 0,
                trailingX = safeLeading + safeDivider,
                dividerX = safeLeading,
            )
        }
    } else {
        val effectiveOverlap = seamOverlapPx.coerceIn(0, minOf(safeLeading, safeTrailing))
        val totalWidth = (safeLeading + safeTrailing - effectiveOverlap).coerceAtLeast(0)
        if (layoutDirection == LayoutDirection.Rtl) {
            KlickSplitButtonPlacement(
                totalWidth = totalWidth,
                totalHeight = safeHeight,
                leadingX = (safeTrailing - effectiveOverlap).coerceAtLeast(0),
                trailingX = 0,
                dividerX = -1,
            )
        } else {
            KlickSplitButtonPlacement(
                totalWidth = totalWidth,
                totalHeight = safeHeight,
                leadingX = 0,
                trailingX = (safeLeading - effectiveOverlap).coerceAtLeast(0),
                dividerX = -1,
            )
        }
    }
}

@Composable
fun KlickSplitButton(
    text: String,
    onPrimaryClick: () -> Unit,
    menuEntries: List<KlickPopupMenuEntry>,
    modifier: Modifier = Modifier,
    variant: KlickButtonVariant = KlickButtonVariant.Primary,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    primaryEnabled: Boolean = true,
    menuEnabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    menuIcon: ImageVector = KlickIcons.KeyboardArrowDown,
    menuContentDescription: String? = null,
    shape: CornerBasedShape = KlickTheme.shapes.medium,
    borderWidth: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    menuHorizontalAlignment: Alignment.Horizontal = Alignment.End,
    menuOffset: DpOffset = DpOffset.Zero,
    menuMinWidth: Dp = 180.dp,
    menuMaxWidth: Dp = 280.dp,
    menuMaxHeight: Dp = 320.dp,
    primaryInteractionSource: MutableInteractionSource? = null,
    menuInteractionSource: MutableInteractionSource? = null,
) {
    val interactiveState = resolveKlickSplitButtonInteractiveState(
        enabled = enabled,
        primaryEnabled = primaryEnabled,
        menuEnabled = menuEnabled,
        loading = loading,
        hasMenuEntries = menuEntries.isNotEmpty(),
    )
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(interactiveState.menuInteractive) {
        if (!interactiveState.menuInteractive) {
            menuExpanded = false
        }
    }

    Box(
        modifier = modifier,
        propagateMinConstraints = true,
    ) {
        KlickSplitButtonCore(
            text = text,
            onPrimaryClick = onPrimaryClick,
            onMenuClick = { menuExpanded = !menuExpanded },
            menuExpanded = menuExpanded,
            variant = variant,
            accent = accent,
            enabled = enabled,
            primaryEnabled = primaryEnabled,
            menuEnabled = menuEnabled && menuEntries.isNotEmpty(),
            loading = loading,
            leadingIcon = leadingIcon,
            menuIcon = menuIcon,
            menuContentDescription = menuContentDescription,
            shape = shape,
            borderWidth = borderWidth,
            contentPadding = contentPadding,
            primaryInteractionSource = primaryInteractionSource,
            menuInteractionSource = menuInteractionSource,
        )
        KlickPopupMenu(
            expanded = menuExpanded && interactiveState.menuInteractive,
            onDismissRequest = { menuExpanded = false },
            entries = menuEntries,
            horizontalAlignment = menuHorizontalAlignment,
            offset = menuOffset,
            minWidth = menuMinWidth,
            maxWidth = menuMaxWidth,
            maxHeight = menuMaxHeight,
            accent = accent,
        )
    }
}

@Composable
fun KlickSplitButton(
    text: String,
    onPrimaryClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    menuExpanded: Boolean = false,
    variant: KlickButtonVariant = KlickButtonVariant.Primary,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    primaryEnabled: Boolean = true,
    menuEnabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    menuIcon: ImageVector = KlickIcons.KeyboardArrowDown,
    menuContentDescription: String? = null,
    shape: CornerBasedShape = KlickTheme.shapes.medium,
    borderWidth: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    primaryInteractionSource: MutableInteractionSource? = null,
    menuInteractionSource: MutableInteractionSource? = null,
) {
    KlickSplitButtonCore(
        text = text,
        onPrimaryClick = onPrimaryClick,
        onMenuClick = onMenuClick,
        modifier = modifier,
        menuExpanded = menuExpanded,
        variant = variant,
        accent = accent,
        enabled = enabled,
        primaryEnabled = primaryEnabled,
        menuEnabled = menuEnabled,
        loading = loading,
        leadingIcon = leadingIcon,
        menuIcon = menuIcon,
        menuContentDescription = menuContentDescription,
        shape = shape,
        borderWidth = borderWidth,
        contentPadding = contentPadding,
        primaryInteractionSource = primaryInteractionSource,
        menuInteractionSource = menuInteractionSource,
    )
}

@Composable
private fun KlickSplitButtonCore(
    text: String,
    onPrimaryClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    menuExpanded: Boolean = false,
    variant: KlickButtonVariant = KlickButtonVariant.Primary,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    primaryEnabled: Boolean = true,
    menuEnabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    menuIcon: ImageVector = KlickIcons.KeyboardArrowDown,
    menuContentDescription: String? = null,
    shape: CornerBasedShape = KlickTheme.shapes.medium,
    borderWidth: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    primaryInteractionSource: MutableInteractionSource? = null,
    menuInteractionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation

    val resolvedPrimaryInteraction = primaryInteractionSource ?: remember { MutableInteractionSource() }
    val resolvedMenuInteraction = menuInteractionSource ?: remember { MutableInteractionSource() }
    val primaryFocused by resolvedPrimaryInteraction.collectIsFocusedAsState()
    val primaryPressed by resolvedPrimaryInteraction.collectIsPressedAsState()
    val menuFocused by resolvedMenuInteraction.collectIsFocusedAsState()
    val menuPressed by resolvedMenuInteraction.collectIsPressedAsState()

    val primaryHalfEnabled = enabled && primaryEnabled
    val menuHalfEnabled = enabled && menuEnabled
    val interactiveState = resolveKlickSplitButtonInteractiveState(
        enabled = enabled,
        primaryEnabled = primaryEnabled,
        menuEnabled = menuEnabled,
        loading = loading,
    )

    val leadingStyleSpec = resolveKlickButtonStyleSpec(
        variant = variant,
        interactive = interactiveState.primaryInteractive,
        defaultBorderWidth = elevation.borderWidth,
        defaultPressTranslation = elevation.pressTranslation,
        borderWidthOverride = borderWidth,
    )
    val trailingStyleSpec = resolveKlickButtonStyleSpec(
        variant = variant,
        interactive = interactiveState.menuInteractive,
        defaultBorderWidth = elevation.borderWidth,
        defaultPressTranslation = elevation.pressTranslation,
        borderWidthOverride = borderWidth,
    )

    val leadingContainerColor = resolveSplitSegmentContainerColor(
        variant = variant,
        accent = accent,
        halfEnabled = primaryHalfEnabled,
        interactive = interactiveState.primaryInteractive,
        externallyPressed = loading && primaryHalfEnabled,
        interactionSource = resolvedPrimaryInteraction,
    )
    val leadingContentColor = when {
        !primaryHalfEnabled -> colors.onSurfaceDisabled
        variant == KlickButtonVariant.Ghost -> colors.onSurface
        else -> colors.contentColorFor(leadingContainerColor)
    }
    val leadingBorderColor = when {
        !primaryHalfEnabled -> colors.outlineDisabled
        variant == KlickButtonVariant.Ghost -> colors.outline
        else -> colors.borderColorFor(leadingContainerColor)
    }

    val trailingContainerColor = resolveSplitSegmentContainerColor(
        variant = variant,
        accent = accent,
        halfEnabled = menuHalfEnabled,
        interactive = interactiveState.menuInteractive,
        externallyPressed = menuExpanded && interactiveState.menuInteractive,
        interactionSource = resolvedMenuInteraction,
    )
    val trailingContentColor = when {
        !menuHalfEnabled -> colors.onSurfaceDisabled
        variant == KlickButtonVariant.Ghost -> colors.onSurface
        else -> colors.contentColorFor(trailingContainerColor)
    }
    val trailingBorderColor = when {
        !menuHalfEnabled -> colors.outlineDisabled
        variant == KlickButtonVariant.Ghost -> colors.outline
        else -> colors.borderColorFor(trailingContainerColor)
    }

    val leadingShape = remember(shape) { resolveKlickSplitLeadingShape(shape) }
    val trailingShape = remember(shape) { resolveKlickSplitTrailingShape(shape) }

    val resolvedMenuDescription = menuContentDescription ?: stringResource(R.string.klick_more_options)
    val expandedStateText = stringResource(R.string.klick_split_menu_expanded)
    val collapsedStateText = stringResource(R.string.klick_split_menu_collapsed)
    val chevronRotation by animateFloatAsState(
        targetValue = if (menuExpanded && interactiveState.menuInteractive) 180f else 0f,
        animationSpec = KlickMotion.tabSwitchSpec(),
        label = "klickSplitButtonChevronRotation",
    )

    val showStandaloneDivider = leadingStyleSpec.borderWidth <= 0.dp && trailingStyleSpec.borderWidth <= 0.dp
    val seamOverlapDp = if (showStandaloneDivider) 0.dp else minOf(leadingStyleSpec.borderWidth, trailingStyleSpec.borderWidth)
    val dividerWidthDp = if (showStandaloneDivider) elevation.borderWidth else 0.dp

    val leadingZIndex = resolveKlickSplitButtonSegmentZIndex(
        isFocused = primaryFocused,
        isPressed = primaryPressed || (loading && primaryHalfEnabled),
        isEnabled = interactiveState.primaryInteractive,
    )
    val trailingZIndex = resolveKlickSplitButtonSegmentZIndex(
        isFocused = menuFocused,
        isPressed = menuPressed || (menuExpanded && interactiveState.menuInteractive),
        isEnabled = interactiveState.menuInteractive,
    )

    Layout(
        modifier = modifier,
        content = {
            KlickSurface(
                modifier = Modifier.zIndex(leadingZIndex),
                shape = leadingShape,
                backgroundColor = leadingContainerColor,
                contentColor = leadingContentColor,
                borderColor = leadingBorderColor,
                borderWidth = leadingStyleSpec.borderWidth,
                shadowEnabled = leadingStyleSpec.shadowEnabled,
                pressTranslation = leadingStyleSpec.pressTranslation,
                pressed = loading && primaryHalfEnabled,
                enabled = interactiveState.primaryInteractive,
                onClick = onPrimaryClick,
                role = Role.Button,
                interactionSource = resolvedPrimaryInteraction,
                contentPadding = contentPadding,
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (loading) {
                        KlickLoadingIndicator(
                            size = 16.dp,
                            strokeWidth = 2.dp,
                            color = leadingContentColor,
                            trackColor = if (variant == KlickButtonVariant.Ghost) {
                                colors.surface
                            } else {
                                leadingContainerColor
                            },
                            borderColor = leadingBorderColor,
                        )
                        Spacer(modifier = Modifier.width(spacing.gutterSm))
                    } else if (leadingIcon != null) {
                        KlickIcon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = leadingContentColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(spacing.gutterSm))
                    }
                    KlickText(
                        text = text,
                        style = KlickTextStyle.LabelLarge,
                        color = leadingContentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            KlickSurface(
                modifier = Modifier
                    .zIndex(trailingZIndex)
                    .semantics {
                        stateDescription = if (menuExpanded && interactiveState.menuInteractive) {
                            expandedStateText
                        } else {
                            collapsedStateText
                        }
                    },
                shape = trailingShape,
                backgroundColor = trailingContainerColor,
                contentColor = trailingContentColor,
                borderColor = trailingBorderColor,
                borderWidth = trailingStyleSpec.borderWidth,
                shadowEnabled = trailingStyleSpec.shadowEnabled,
                pressTranslation = trailingStyleSpec.pressTranslation,
                pressed = menuExpanded && interactiveState.menuInteractive,
                enabled = interactiveState.menuInteractive,
                onClick = onMenuClick,
                role = Role.Button,
                interactionSource = resolvedMenuInteraction,
                contentAlignment = Alignment.Center,
            ) {
                KlickIcon(
                    imageVector = menuIcon,
                    contentDescription = resolvedMenuDescription,
                    tint = trailingContentColor,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer {
                            rotationZ = chevronRotation
                        },
                )
            }

            if (showStandaloneDivider) {
                Box(
                    modifier = Modifier
                        .zIndex(2.5f)
                        .background(if (enabled) colors.outline else colors.outlineDisabled),
                )
            }
        },
    ) { measurables, constraints ->
        val seamOverlapPx = seamOverlapDp.roundToPx()
        val dividerWidthPx = dividerWidthDp.roundToPx()
        val minButtonHeightPx = 40.dp.roundToPx()
        val desiredTrailingWidthPx = 42.dp.roundToPx()
        val trailingWidthPx = if (constraints.hasBoundedWidth) {
            minOf(desiredTrailingWidthPx, constraints.maxWidth)
        } else {
            desiredTrailingWidthPx
        }

        val leadingMaxWidth = resolveKlickSplitButtonLeadingMaxWidth(
            maxWidth = constraints.maxWidth,
            trailingWidth = trailingWidthPx,
            seamOverlapPx = seamOverlapPx,
            dividerWidthPx = dividerWidthPx,
        )
        val leadingMinWidth = if (constraints.minWidth > 0) {
            (constraints.minWidth - trailingWidthPx + seamOverlapPx - dividerWidthPx)
                .coerceIn(0, leadingMaxWidth)
        } else {
            0
        }

        val leadingPlaceable = measurables[0].measure(
            Constraints(
                minWidth = leadingMinWidth,
                maxWidth = leadingMaxWidth,
                minHeight = constraints.minHeight
                    .coerceAtLeast(minButtonHeightPx)
                    .coerceAtMost(constraints.maxHeight),
                maxHeight = constraints.maxHeight,
            ),
        )
        val resolvedHeight = leadingPlaceable.height.coerceIn(constraints.minHeight, constraints.maxHeight)
        val trailingPlaceable = measurables[1].measure(
            Constraints.fixed(
                width = trailingWidthPx,
                height = resolvedHeight,
            ),
        )
        val dividerPlaceable = if (measurables.size > 2 && dividerWidthPx > 0) {
            val dividerHeight = (resolvedHeight * 0.56f).roundToInt().coerceAtLeast(1)
            measurables[2].measure(
                Constraints.fixed(
                    width = dividerWidthPx,
                    height = dividerHeight,
                ),
            )
        } else {
            null
        }

        val placement = resolveKlickSplitButtonPlacement(
            leadingWidth = leadingPlaceable.width,
            trailingWidth = trailingPlaceable.width,
            height = resolvedHeight,
            seamOverlapPx = seamOverlapPx,
            dividerWidthPx = dividerWidthPx,
            layoutDirection = layoutDirection,
        )

        layout(placement.totalWidth, placement.totalHeight) {
            leadingPlaceable.place(
                x = placement.leadingX,
                y = 0,
                zIndex = leadingZIndex,
            )
            trailingPlaceable.place(
                x = placement.trailingX,
                y = 0,
                zIndex = trailingZIndex,
            )
            if (dividerPlaceable != null && placement.dividerX >= 0) {
                dividerPlaceable.place(
                    x = placement.dividerX,
                    y = (placement.totalHeight - dividerPlaceable.height) / 2,
                    zIndex = 2.5f,
                )
            }
        }
    }
}

@Composable
private fun resolveSplitSegmentContainerColor(
    variant: KlickButtonVariant,
    accent: KlickAccent,
    halfEnabled: Boolean,
    interactive: Boolean,
    externallyPressed: Boolean,
    interactionSource: MutableInteractionSource,
): Color {
    val colors = KlickTheme.colors
    return if (variant == KlickButtonVariant.Ghost) {
        if (!halfEnabled) {
            Color.Transparent
        } else {
            val pressProgress = rememberKlickPressProgress(
                interactionSource = interactionSource,
                pressed = externallyPressed,
                enabled = interactive,
            )
            val pressedTint = colors.onSurface.copy(alpha = if (colors.isDark) 0.12f else 0.08f)
            lerp(Color.Transparent, pressedTint, pressProgress.value)
        }
    } else {
        when {
            !halfEnabled -> colors.disabledContainer
            variant == KlickButtonVariant.Primary -> colors.primary
            variant == KlickButtonVariant.Accent -> accent.resolve(colors)
            variant == KlickButtonVariant.Surface -> colors.surface
            variant == KlickButtonVariant.Destructive -> colors.error
            else -> colors.surface
        }
    }
}

@Preview(name = "KlickSplitButton Light", showBackground = true)
@Composable
private fun KlickSplitButtonLightPreview() {
    KlickSplitButtonPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSplitButton Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSplitButtonDarkPreview() {
    KlickSplitButtonPreviewContent(darkTheme = true)
}

@Composable
private fun KlickSplitButtonPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val sampleMenu = listOf(
            KlickPopupMenuEntry.Item("保存为草稿", onClick = {}, icon = KlickIcons.Edit),
            KlickPopupMenuEntry.Item("定时发布", onClick = {}, icon = KlickIcons.Timer),
            KlickPopupMenuEntry.Divider,
            KlickPopupMenuEntry.Item("丢弃草稿", onClick = {}, icon = KlickIcons.Delete, destructive = true),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KlickSplitButton(
                    text = "立即发布",
                    leadingIcon = KlickIcons.Bolt,
                    variant = KlickButtonVariant.Primary,
                    onPrimaryClick = {},
                    menuEntries = sampleMenu,
                )
                KlickSplitButton(
                    text = "导出",
                    leadingIcon = KlickIcons.Download,
                    variant = KlickButtonVariant.Accent,
                    accent = KlickAccent.Mint,
                    onPrimaryClick = {},
                    menuEntries = sampleMenu,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KlickSplitButton(
                    text = "次要操作",
                    variant = KlickButtonVariant.Surface,
                    onPrimaryClick = {},
                    onMenuClick = {},
                )
                KlickSplitButton(
                    text = "删除",
                    variant = KlickButtonVariant.Destructive,
                    onPrimaryClick = {},
                    onMenuClick = {},
                )
                KlickSplitButton(
                    text = "Ghost",
                    variant = KlickButtonVariant.Ghost,
                    onPrimaryClick = {},
                    onMenuClick = {},
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KlickSplitButton(
                    text = "提交中...",
                    variant = KlickButtonVariant.Accent,
                    accent = KlickAccent.Yellow,
                    loading = true,
                    onPrimaryClick = {},
                    onMenuClick = {},
                )
                KlickSplitButton(
                    text = "仅菜单可用",
                    variant = KlickButtonVariant.Surface,
                    primaryEnabled = false,
                    menuEnabled = true,
                    onPrimaryClick = {},
                    onMenuClick = {},
                )
            }
        }
    }
}
