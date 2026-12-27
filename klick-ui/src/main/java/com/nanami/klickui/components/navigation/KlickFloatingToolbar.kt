package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickFloatingActionButton
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedVisibility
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

enum class KlickToolbarOrientation {
    Horizontal,
    Vertical,
}

@Immutable
data class KlickToolbarAction(
    val icon: ImageVector,
    val contentDescription: String,
    val onClick: () -> Unit,
    val label: String? = null,
    val enabled: Boolean = true,
    val selected: Boolean = false,
    val highlighted: Boolean = false,
    val destructive: Boolean = false,
    val supportingText: String? = null,
)

@Immutable
internal data class KlickToolbarActionPartition(
    val visibleItems: List<KlickToolbarAction>,
    val overflowItems: List<KlickToolbarAction>,
)

internal fun partitionKlickToolbarActions(
    items: List<KlickToolbarAction>,
    maxVisibleActions: Int,
): KlickToolbarActionPartition {
    if (items.isEmpty()) return KlickToolbarActionPartition(emptyList(), emptyList())
    val safeMax = maxVisibleActions.coerceAtLeast(1)
    if (items.size <= safeMax) {
        return KlickToolbarActionPartition(visibleItems = items, overflowItems = emptyList())
    }
    val directCount = (safeMax - 1).coerceAtLeast(0)
    return KlickToolbarActionPartition(
        visibleItems = items.take(directCount),
        overflowItems = items.drop(directCount),
    )
}

internal fun buildKlickToolbarOverflowEntries(
    overflowItems: List<KlickToolbarAction>,
): List<KlickPopupMenuEntry> = overflowItems.map { action ->
    KlickPopupMenuEntry.Item(
        label = action.label?.takeIf { it.isNotBlank() } ?: action.contentDescription,
        onClick = action.onClick,
        icon = action.icon,
        supportingText = action.supportingText,
        enabled = action.enabled,
        highlighted = action.highlighted,
        destructive = action.destructive,
        selected = if (action.selected) true else null,
    )
}

@Immutable
internal data class KlickToolbarScrollStep(
    val expanded: Boolean,
    val accumulatedDeltaPx: Float,
)

internal fun reduceKlickToolbarScrollDelta(
    currentExpanded: Boolean,
    accumulatedDeltaPx: Float,
    deltaY: Float,
    collapseThresholdPx: Float,
    expandThresholdPx: Float,
): KlickToolbarScrollStep {
    if (deltaY == 0f) {
        return KlickToolbarScrollStep(
            expanded = currentExpanded,
            accumulatedDeltaPx = accumulatedDeltaPx,
        )
    }
    val safeCollapse = collapseThresholdPx.coerceAtLeast(1f)
    val safeExpand = expandThresholdPx.coerceAtLeast(1f)
    return if (deltaY < 0f) {
        if (!currentExpanded) {
            KlickToolbarScrollStep(expanded = false, accumulatedDeltaPx = 0f)
        } else {
            val base = if (accumulatedDeltaPx > 0f) 0f else accumulatedDeltaPx
            val next = base + deltaY
            if (next <= -safeCollapse) {
                KlickToolbarScrollStep(expanded = false, accumulatedDeltaPx = 0f)
            } else {
                KlickToolbarScrollStep(expanded = true, accumulatedDeltaPx = next)
            }
        }
    } else {
        if (currentExpanded) {
            KlickToolbarScrollStep(expanded = true, accumulatedDeltaPx = 0f)
        } else {
            val base = if (accumulatedDeltaPx < 0f) 0f else accumulatedDeltaPx
            val next = base + deltaY
            if (next >= safeExpand) {
                KlickToolbarScrollStep(expanded = true, accumulatedDeltaPx = 0f)
            } else {
                KlickToolbarScrollStep(expanded = false, accumulatedDeltaPx = next)
            }
        }
    }
}

internal fun resolveKlickFloatingToolbarContainerVisible(
    visible: Boolean,
    expanded: Boolean,
    hasToolbarContent: Boolean,
    hasFab: Boolean,
): Boolean = visible && (hasFab || (expanded && hasToolbarContent))

@Stable
class KlickToolbarScrollState(
    initialExpanded: Boolean = true,
) {
    var expanded: Boolean by mutableStateOf(initialExpanded)
        private set

    private var accumulatedDeltaPx: Float = 0f

    fun expand() {
        expanded = true
        accumulatedDeltaPx = 0f
    }

    fun collapse() {
        expanded = false
        accumulatedDeltaPx = 0f
    }

    fun updateExpanded(expanded: Boolean) {
        this.expanded = expanded
        accumulatedDeltaPx = 0f
    }

    fun toggle() {
        updateExpanded(!expanded)
    }

    internal fun onScrollDelta(
        deltaY: Float,
        collapseThresholdPx: Float,
        expandThresholdPx: Float,
    ) {
        val step = reduceKlickToolbarScrollDelta(
            currentExpanded = expanded,
            accumulatedDeltaPx = accumulatedDeltaPx,
            deltaY = deltaY,
            collapseThresholdPx = collapseThresholdPx,
            expandThresholdPx = expandThresholdPx,
        )
        expanded = step.expanded
        accumulatedDeltaPx = step.accumulatedDeltaPx
    }

    companion object {
        val Saver: Saver<KlickToolbarScrollState, Boolean> = Saver(
            save = { it.expanded },
            restore = { KlickToolbarScrollState(initialExpanded = it) },
        )
    }
}

@Composable
fun rememberKlickToolbarScrollState(
    initialExpanded: Boolean = true,
): KlickToolbarScrollState = rememberSaveable(saver = KlickToolbarScrollState.Saver) {
    KlickToolbarScrollState(initialExpanded = initialExpanded)
}

@Composable
fun rememberKlickToolbarNestedScrollConnection(
    state: KlickToolbarScrollState,
    collapseThreshold: Dp = 24.dp,
    expandThreshold: Dp = 16.dp,
): NestedScrollConnection {
    val density = LocalDensity.current
    val collapseThresholdPx = with(density) { collapseThreshold.coerceAtLeast(1.dp).toPx() }
    val expandThresholdPx = with(density) { expandThreshold.coerceAtLeast(1.dp).toPx() }
    return remember(state, collapseThresholdPx, expandThresholdPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y != 0f) {
                    state.onScrollDelta(
                        deltaY = available.y,
                        collapseThresholdPx = collapseThresholdPx,
                        expandThresholdPx = expandThresholdPx,
                    )
                }
                return Offset.Zero
            }
        }
    }
}

@Composable
fun KlickToolbarActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    selected: Boolean = false,
    highlighted: Boolean = false,
    destructive: Boolean = false,
    accent: KlickAccent = KlickAccent.Primary,
    onVibrantSurface: Boolean = false,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val accentColor = accent.resolve(colors)
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()
    val pressProgress = rememberKlickPressProgress(
        interactionSource = resolvedInteraction,
        enabled = enabled,
        pressDownSpec = KlickMotion.navItemPressSpec(),
        pressReleaseSpec = KlickMotion.pressReleaseSpec(),
    )

    val resolvedLabel = label?.trim()?.takeIf { it.isNotEmpty() }
    val activeFill = selected || highlighted
    val vibrantContent = colors.contentColorFor(accentColor)
    val baseContainer = when {
        !enabled -> Color.Transparent
        activeFill && destructive -> colors.error
        activeFill && onVibrantSurface -> colors.surface
        activeFill -> accentColor
        else -> Color.Transparent
    }
    val pressedOverlay = when {
        activeFill -> baseContainer
        destructive -> colors.error.copy(alpha = 0.14f)
        onVibrantSurface -> vibrantContent.copy(alpha = 0.14f)
        else -> colors.surfaceSubtle
    }
    val containerColor by animateColorAsState(
        targetValue = lerp(baseContainer, pressedOverlay, pressProgress.value),
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickToolbarActionBg",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            !enabled -> if (onVibrantSurface) vibrantContent.copy(alpha = 0.42f) else colors.onSurfaceDisabled
            activeFill -> colors.contentColorFor(baseContainer)
            destructive -> colors.error
            onVibrantSurface -> vibrantContent
            else -> colors.onSurface
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickToolbarActionContent",
    )
    val borderModifier = when {
        enabled && isFocused -> Modifier.border(2.dp, colors.outlineFocus, CircleShape)
        activeFill && enabled -> Modifier.border(1.dp, colors.borderColorFor(baseContainer), CircleShape)
        else -> Modifier
    }

    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
            .graphicsLayer {
                val progress = pressProgress.value
                val scale = 1f - 0.04f * progress
                scaleX = scale
                scaleY = scale
                translationY = (1.5.dp * progress).toPx()
            }
            .clip(CircleShape)
            .background(containerColor)
            .then(borderModifier)
            .semantics {
                if (selected) {
                    this.selected = true
                }
                if (resolvedLabel == null) {
                    this.contentDescription = contentDescription
                }
            }
            .clickable(
                interactionSource = resolvedInteraction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(
                horizontal = if (resolvedLabel != null) 12.dp else 10.dp,
                vertical = 8.dp,
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KlickIcon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(20.dp),
        )
        if (resolvedLabel != null) {
            Spacer(modifier = Modifier.width(spacing.gutterXs + 2.dp))
            KlickText(
                text = resolvedLabel,
                style = KlickTextStyle.LabelMedium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun KlickFloatingToolbar(
    actions: List<KlickToolbarAction>,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    visible: Boolean = true,
    orientation: KlickToolbarOrientation = KlickToolbarOrientation.Horizontal,
    accent: KlickAccent = KlickAccent.Primary,
    vibrant: Boolean = false,
    maxVisibleActions: Int = 5,
    overflowLabel: String? = null,
    overflowIcon: ImageVector = KlickIcons.MoreVert,
    floatingActionButton: (@Composable () -> Unit)? = null,
) {
    val resolvedOverflowDescription = overflowLabel ?: stringResource(R.string.klick_more_actions)
    var overflowExpanded by remember { mutableStateOf(false) }

    val partition = remember(actions, maxVisibleActions) {
        partitionKlickToolbarActions(actions, maxVisibleActions)
    }
    val overflowEntries = remember(partition.overflowItems) {
        buildKlickToolbarOverflowEntries(partition.overflowItems)
    }

    LaunchedEffect(visible, expanded, partition.overflowItems.isEmpty()) {
        if (!visible || !expanded || partition.overflowItems.isEmpty()) {
            overflowExpanded = false
        }
    }

    KlickFloatingToolbarShell(
        modifier = modifier,
        visible = resolveKlickFloatingToolbarContainerVisible(
            visible = visible,
            expanded = expanded,
            hasToolbarContent = actions.isNotEmpty(),
            hasFab = floatingActionButton != null,
        ),
        capsuleVisible = expanded && actions.isNotEmpty(),
        orientation = orientation,
        accent = accent,
        vibrant = vibrant,
        floatingActionButton = floatingActionButton,
    ) {
        val showLabels = orientation == KlickToolbarOrientation.Horizontal
        partition.visibleItems.forEachIndexed { index, action ->
            KlickToolbarActionButton(
                icon = action.icon,
                contentDescription = action.contentDescription,
                label = if (showLabels) action.label else null,
                enabled = action.enabled,
                selected = action.selected,
                highlighted = action.highlighted,
                destructive = action.destructive,
                accent = accent,
                onVibrantSurface = vibrant,
                onClick = action.onClick,
                interactionSource = remember(index, action.contentDescription) {
                    MutableInteractionSource()
                },
            )
        }

        if (partition.overflowItems.isNotEmpty()) {
            Box(contentAlignment = Alignment.Center) {
                KlickToolbarActionButton(
                    icon = overflowIcon,
                    contentDescription = resolvedOverflowDescription,
                    enabled = true,
                    highlighted = overflowExpanded,
                    accent = accent,
                    onVibrantSurface = vibrant,
                    onClick = { overflowExpanded = !overflowExpanded },
                    interactionSource = remember { MutableInteractionSource() },
                )
                KlickPopupMenu(
                    expanded = overflowExpanded,
                    onDismissRequest = { overflowExpanded = false },
                    entries = overflowEntries,
                    horizontalAlignment = Alignment.End,
                    offset = DpOffset(0.dp, 6.dp),
                    accent = accent,
                )
            }
        }
    }
}

@Composable
fun KlickFloatingToolbar(
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    visible: Boolean = true,
    orientation: KlickToolbarOrientation = KlickToolbarOrientation.Horizontal,
    accent: KlickAccent = KlickAccent.Primary,
    vibrant: Boolean = false,
    floatingActionButton: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    KlickFloatingToolbarShell(
        modifier = modifier,
        visible = resolveKlickFloatingToolbarContainerVisible(
            visible = visible,
            expanded = expanded,
            hasToolbarContent = true,
            hasFab = floatingActionButton != null,
        ),
        capsuleVisible = expanded,
        orientation = orientation,
        accent = accent,
        vibrant = vibrant,
        floatingActionButton = floatingActionButton,
        capsuleContent = content,
    )
}

@Composable
private fun KlickFloatingToolbarShell(
    modifier: Modifier,
    visible: Boolean,
    capsuleVisible: Boolean,
    orientation: KlickToolbarOrientation,
    accent: KlickAccent,
    vibrant: Boolean,
    floatingActionButton: (@Composable () -> Unit)?,
    capsuleContent: @Composable () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val containerColor = if (vibrant) accent.resolve(colors) else colors.surfaceElevated
    val contentColor = colors.contentColorFor(containerColor)
    val borderColor = if (vibrant) colors.borderColorFor(containerColor) else colors.outlineStrong

    KlickShadowSafeAnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) +
            slideInVertically(animationSpec = KlickMotion.navDockSlideSpec()) { it / 2 },
        exit = fadeOut(animationSpec = KlickMotion.surfaceExitSpec()) +
            slideOutVertically(animationSpec = KlickMotion.navDockSlideSpec()) { it / 2 },
        label = "klickFloatingToolbarVisible",
    ) {
        when (orientation) {
            KlickToolbarOrientation.Horizontal -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    KlickShadowSafeAnimatedVisibility(
                        visible = capsuleVisible,
                        enter = fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) +
                            expandHorizontally(
                                animationSpec = KlickMotion.navDockSlideSpec(),
                                expandFrom = Alignment.End,
                            ),
                        exit = fadeOut(animationSpec = KlickMotion.surfaceExitSpec()) +
                            shrinkHorizontally(
                                animationSpec = KlickMotion.navDockSlideSpec(),
                                shrinkTowards = Alignment.End,
                            ),
                        label = "klickFloatingToolbarHorizontalCollapse",
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KlickSurface(
                                shape = CircleShape,
                                backgroundColor = containerColor,
                                contentColor = contentColor,
                                borderColor = borderColor,
                                shadowEnabled = true,
                                contentPadding = PaddingValues(
                                    horizontal = spacing.gutterSm,
                                    vertical = spacing.gutterXs + 2.dp,
                                ),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    capsuleContent()
                                }
                            }
                            if (floatingActionButton != null) {
                                Spacer(modifier = Modifier.width(spacing.gutterSm))
                            }
                        }
                    }
                    floatingActionButton?.invoke()
                }
            }

            KlickToolbarOrientation.Vertical -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    KlickShadowSafeAnimatedVisibility(
                        visible = capsuleVisible,
                        enter = fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) +
                            expandVertically(
                                animationSpec = KlickMotion.navDockSlideSpec(),
                                expandFrom = Alignment.Bottom,
                            ),
                        exit = fadeOut(animationSpec = KlickMotion.surfaceExitSpec()) +
                            shrinkVertically(
                                animationSpec = KlickMotion.navDockSlideSpec(),
                                shrinkTowards = Alignment.Bottom,
                            ),
                        label = "klickFloatingToolbarVerticalCollapse",
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            KlickSurface(
                                shape = CircleShape,
                                backgroundColor = containerColor,
                                contentColor = contentColor,
                                borderColor = borderColor,
                                shadowEnabled = true,
                                contentPadding = PaddingValues(
                                    horizontal = spacing.gutterXs + 2.dp,
                                    vertical = spacing.gutterSm,
                                ),
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    capsuleContent()
                                }
                            }
                            if (floatingActionButton != null) {
                                Spacer(modifier = Modifier.height(spacing.gutterSm))
                            }
                        }
                    }
                    floatingActionButton?.invoke()
                }
            }
        }
    }
}

@Preview(name = "KlickFloatingToolbar Light", showBackground = true)
@Composable
private fun KlickFloatingToolbarLightPreview() {
    KlickFloatingToolbarPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickFloatingToolbar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickFloatingToolbarDarkPreview() {
    KlickFloatingToolbarPreviewContent(darkTheme = true)
}

@Composable
private fun KlickFloatingToolbarPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val sampleActions = listOf(
            KlickToolbarAction(
                icon = KlickIcons.Edit,
                contentDescription = "编辑",
                selected = true,
                onClick = {},
            ),
            KlickToolbarAction(
                icon = KlickIcons.Bookmark,
                contentDescription = "收藏",
                onClick = {},
            ),
            KlickToolbarAction(
                icon = KlickIcons.Share,
                contentDescription = "分享",
                onClick = {},
            ),
            KlickToolbarAction(
                icon = KlickIcons.Download,
                contentDescription = "导出",
                onClick = {},
            ),
        )
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickFloatingToolbar(
                actions = sampleActions,
                floatingActionButton = {
                    KlickFloatingActionButton(
                        icon = KlickIcons.Add,
                        contentDescription = "新建",
                        accent = KlickAccent.Yellow,
                        onClick = {},
                    )
                },
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickFloatingToolbar(
                    actions = sampleActions.take(3),
                    vibrant = true,
                    accent = KlickAccent.Mint,
                )
                KlickFloatingToolbar(
                    actions = sampleActions.take(3),
                    orientation = KlickToolbarOrientation.Vertical,
                    floatingActionButton = {
                        KlickFloatingActionButton(
                            icon = KlickIcons.Bolt,
                            contentDescription = "快捷执行",
                            accent = KlickAccent.Blue,
                            size = 48.dp,
                            onClick = {},
                        )
                    },
                )
            }
        }
    }
}
