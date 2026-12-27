package com.nanami.klickui.components.overlays

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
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
    data class SectionHeader(val title: String) : KlickPopupMenuEntry

    data object Divider : KlickPopupMenuEntry
}

internal fun resolveKlickPopupMenuTrailingText(trailingText: String?): String? =
    trailingText?.trim()?.takeIf { it.isNotEmpty() }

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
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val accentColor = accent.resolve(colors)

    KlickSurface(
        modifier = modifier,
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
                    onDismissRequest = onDismissRequest,
                )
            }
        }
    }
}

@Composable
private fun KlickPopupMenuEntryRow(
    entry: KlickPopupMenuEntry,
    index: Int,
    accentColor: Color,
    onDismissRequest: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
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
                            entry.onClick()
                            if (entry.dismissOnClick) {
                                onDismissRequest()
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
