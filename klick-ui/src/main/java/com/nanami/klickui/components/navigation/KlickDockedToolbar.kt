package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedVisibility
import com.nanami.klickui.components.overlays.KlickPopupMenu
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.LocalKlickContentColor

@Immutable
internal data class KlickDockedToolbarSides(
    val startItems: List<KlickToolbarAction>,
    val endItems: List<KlickToolbarAction>,
)

internal fun splitKlickDockedToolbarSides(
    visibleItems: List<KlickToolbarAction>,
    hasOverflow: Boolean,
): KlickDockedToolbarSides {
    if (visibleItems.isEmpty()) {
        return KlickDockedToolbarSides(emptyList(), emptyList())
    }
    val totalSlots = visibleItems.size + if (hasOverflow) 1 else 0
    val startCount = if (hasOverflow) {
        (totalSlots / 2).coerceIn(0, visibleItems.size)
    } else {
        ((totalSlots + 1) / 2).coerceIn(0, visibleItems.size)
    }
    return KlickDockedToolbarSides(
        startItems = visibleItems.take(startCount),
        endItems = visibleItems.drop(startCount),
    )
}

internal fun calculateKlickDockedToolbarSlotCapacity(
    availableWidthDp: Float,
    hasPrimaryAction: Boolean,
    primaryReservedWidthDp: Float = 104f,
    minSlotWidthDp: Float = 48f,
): Int {
    val safeMinSlot = minSlotWidthDp.coerceAtLeast(1f)
    val usable = (availableWidthDp - if (hasPrimaryAction) primaryReservedWidthDp else 0f)
        .coerceAtLeast(0f)
    return (usable / safeMinSlot).toInt().coerceAtLeast(1)
}

@Composable
fun KlickDockedToolbar(
    actions: List<KlickToolbarAction>,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    primaryAction: (@Composable () -> Unit)? = null,
    maxVisibleActions: Int = 4,
    accent: KlickAccent = KlickAccent.Primary,
    containerColor: Color = KlickTheme.colors.surfaceElevated,
    borderColor: Color = KlickTheme.colors.outlineStrong,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    overflowLabel: String? = null,
    overflowIcon: ImageVector = KlickIcons.MoreVert,
) {
    val spacing = KlickTheme.spacing
    val resolvedOverflowDescription = overflowLabel ?: stringResource(R.string.klick_more_actions)
    var overflowExpanded by remember { mutableStateOf(false) }

    KlickDockedToolbarChrome(
        visible = visible && (actions.isNotEmpty() || primaryAction != null),
        modifier = modifier,
        containerColor = containerColor,
        borderColor = borderColor,
        windowInsets = windowInsets,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val capacity = calculateKlickDockedToolbarSlotCapacity(
                availableWidthDp = maxWidth.value,
                hasPrimaryAction = primaryAction != null,
            )
            val effectiveMax = minOf(maxVisibleActions.coerceAtLeast(1), capacity)
            val partition = remember(actions, effectiveMax) {
                partitionKlickToolbarActions(actions, effectiveMax)
            }
            val overflowEntries = remember(partition.overflowItems) {
                buildKlickToolbarOverflowEntries(partition.overflowItems)
            }

            LaunchedEffect(visible, partition.overflowItems.isEmpty()) {
                if (!visible || partition.overflowItems.isEmpty()) {
                    overflowExpanded = false
                }
            }

            if (primaryAction != null) {
                val sides = remember(partition.visibleItems, partition.overflowItems.isNotEmpty()) {
                    splitKlickDockedToolbarSides(
                        visibleItems = partition.visibleItems,
                        hasOverflow = partition.overflowItems.isNotEmpty(),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs, Alignment.Start),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        sides.startItems.forEachIndexed { index, action ->
                            KlickToolbarActionButton(
                                icon = action.icon,
                                contentDescription = action.contentDescription,
                                enabled = action.enabled,
                                selected = action.selected,
                                highlighted = action.highlighted,
                                destructive = action.destructive,
                                accent = accent,
                                onClick = action.onClick,
                                interactionSource = remember("start:$index:${action.contentDescription}") {
                                    MutableInteractionSource()
                                },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    Box(contentAlignment = Alignment.Center) {
                        primaryAction()
                    }
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        sides.endItems.forEachIndexed { index, action ->
                            KlickToolbarActionButton(
                                icon = action.icon,
                                contentDescription = action.contentDescription,
                                enabled = action.enabled,
                                selected = action.selected,
                                highlighted = action.highlighted,
                                destructive = action.destructive,
                                accent = accent,
                                onClick = action.onClick,
                                interactionSource = remember("end:$index:${action.contentDescription}") {
                                    MutableInteractionSource()
                                },
                            )
                        }
                        if (partition.overflowItems.isNotEmpty()) {
                            KlickDockedToolbarOverflowButton(
                                expanded = overflowExpanded,
                                onExpandedChange = { overflowExpanded = it },
                                entries = overflowEntries,
                                icon = overflowIcon,
                                contentDescription = resolvedOverflowDescription,
                                accent = accent,
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    partition.visibleItems.forEachIndexed { index, action ->
                        KlickToolbarActionButton(
                            icon = action.icon,
                            contentDescription = action.contentDescription,
                            label = action.label,
                            enabled = action.enabled,
                            selected = action.selected,
                            highlighted = action.highlighted,
                            destructive = action.destructive,
                            accent = accent,
                            onClick = action.onClick,
                            interactionSource = remember("flat:$index:${action.contentDescription}") {
                                MutableInteractionSource()
                            },
                        )
                    }
                    if (partition.overflowItems.isNotEmpty()) {
                        KlickDockedToolbarOverflowButton(
                            expanded = overflowExpanded,
                            onExpandedChange = { overflowExpanded = it },
                            entries = overflowEntries,
                            icon = overflowIcon,
                            contentDescription = resolvedOverflowDescription,
                            accent = accent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KlickDockedToolbar(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    leadingActions: (@Composable RowScope.() -> Unit)? = null,
    centerAction: (@Composable BoxScope.() -> Unit)? = null,
    trailingActions: (@Composable RowScope.() -> Unit)? = null,
    overflowActions: List<KlickToolbarAction> = emptyList(),
    accent: KlickAccent = KlickAccent.Primary,
    containerColor: Color = KlickTheme.colors.surfaceElevated,
    borderColor: Color = KlickTheme.colors.outlineStrong,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    overflowLabel: String? = null,
    overflowIcon: ImageVector = KlickIcons.MoreVert,
) {
    val spacing = KlickTheme.spacing
    val resolvedOverflowDescription = overflowLabel ?: stringResource(R.string.klick_more_actions)
    var overflowExpanded by remember { mutableStateOf(false) }
    val overflowEntries = remember(overflowActions) {
        buildKlickToolbarOverflowEntries(overflowActions)
    }

    LaunchedEffect(visible, overflowActions.isEmpty()) {
        if (!visible || overflowActions.isEmpty()) {
            overflowExpanded = false
        }
    }

    KlickDockedToolbarChrome(
        visible = visible,
        modifier = modifier,
        containerColor = containerColor,
        borderColor = borderColor,
        windowInsets = windowInsets,
    ) {
        if (centerAction != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs, Alignment.Start),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    leadingActions?.invoke(this)
                }
                Spacer(modifier = Modifier.width(spacing.gutterSm))
                Box(contentAlignment = Alignment.Center, content = centerAction)
                Spacer(modifier = Modifier.width(spacing.gutterSm))
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    trailingActions?.invoke(this)
                    if (overflowEntries.isNotEmpty()) {
                        KlickDockedToolbarOverflowButton(
                            expanded = overflowExpanded,
                            onExpandedChange = { overflowExpanded = it },
                            entries = overflowEntries,
                            icon = overflowIcon,
                            contentDescription = resolvedOverflowDescription,
                            accent = accent,
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    leadingActions?.invoke(this)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    trailingActions?.invoke(this)
                    if (overflowEntries.isNotEmpty()) {
                        KlickDockedToolbarOverflowButton(
                            expanded = overflowExpanded,
                            onExpandedChange = { overflowExpanded = it },
                            entries = overflowEntries,
                            icon = overflowIcon,
                            contentDescription = resolvedOverflowDescription,
                            accent = accent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KlickDockedToolbarOverflowButton(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    entries: List<com.nanami.klickui.components.overlays.KlickPopupMenuEntry>,
    icon: ImageVector,
    contentDescription: String,
    accent: KlickAccent,
) {
    Box(contentAlignment = Alignment.Center) {
        KlickToolbarActionButton(
            icon = icon,
            contentDescription = contentDescription,
            enabled = true,
            highlighted = expanded,
            accent = accent,
            onClick = { onExpandedChange(!expanded) },
            interactionSource = remember { MutableInteractionSource() },
        )
        KlickPopupMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            entries = entries,
            horizontalAlignment = Alignment.End,
            offset = DpOffset(0.dp, 6.dp),
            accent = accent,
        )
    }
}

@Composable
private fun KlickDockedToolbarChrome(
    visible: Boolean,
    modifier: Modifier,
    containerColor: Color,
    borderColor: Color,
    windowInsets: WindowInsets,
    content: @Composable () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val contentColor = colors.contentColorFor(containerColor)

    KlickShadowSafeAnimatedVisibility(
        visible = visible,
        modifier = modifier.fillMaxWidth(),
        enter = fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) +
            slideInVertically(animationSpec = KlickMotion.navDockSlideSpec()) { it / 2 },
        exit = fadeOut(animationSpec = KlickMotion.surfaceExitSpec()) +
            slideOutVertically(animationSpec = KlickMotion.navDockSlideSpec()) { it / 2 },
        label = "klickDockedToolbarVisible",
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(containerColor),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(elevation.borderWidth)
                    .background(borderColor),
            )
            CompositionLocalProvider(LocalKlickContentColor provides contentColor) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(windowInsets)
                        .heightIn(min = 56.dp)
                        .padding(
                            start = spacing.gutterMd,
                            end = spacing.gutterMd + elevation.shadowOffset,
                            top = spacing.gutterSm,
                            bottom = spacing.gutterSm + elevation.shadowOffset,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    content()
                }
            }
        }
    }
}

@Preview(name = "KlickDockedToolbar Light", showBackground = true)
@Composable
private fun KlickDockedToolbarLightPreview() {
    KlickDockedToolbarPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickDockedToolbar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickDockedToolbarDarkPreview() {
    KlickDockedToolbarPreviewContent(darkTheme = true)
}

@Composable
private fun KlickDockedToolbarPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickDockedToolbar(
                windowInsets = WindowInsets(0),
                actions = listOf(
                    KlickToolbarAction(KlickIcons.FilterList, "筛选", onClick = {}, selected = true),
                    KlickToolbarAction(KlickIcons.Sort, "排序", onClick = {}),
                    KlickToolbarAction(KlickIcons.Bookmark, "收藏", onClick = {}),
                    KlickToolbarAction(KlickIcons.Share, "分享", onClick = {}),
                    KlickToolbarAction(KlickIcons.Delete, "删除", destructive = true, onClick = {}),
                ),
                primaryAction = {
                    KlickButton(
                        text = "新建",
                        leadingIcon = KlickIcons.Add,
                        variant = KlickButtonVariant.Accent,
                        accent = KlickAccent.Yellow,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        onClick = {},
                    )
                },
            )
            KlickDockedToolbar(
                windowInsets = WindowInsets(0),
                leadingActions = {
                    KlickToolbarActionButton(
                        icon = KlickIcons.Refresh,
                        contentDescription = "刷新",
                        onClick = {},
                    )
                    KlickToolbarActionButton(
                        icon = KlickIcons.ContentCopy,
                        contentDescription = "复制",
                        onClick = {},
                    )
                },
                trailingActions = {
                    KlickButton(
                        text = "导出",
                        leadingIcon = KlickIcons.Download,
                        variant = KlickButtonVariant.Primary,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        onClick = {},
                    )
                },
                overflowActions = listOf(
                    KlickToolbarAction(KlickIcons.Settings, "导出设置", onClick = {}),
                ),
            )
        }
    }
}
