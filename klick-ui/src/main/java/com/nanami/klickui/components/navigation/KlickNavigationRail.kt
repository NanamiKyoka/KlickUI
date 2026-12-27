package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.display.KlickBadge
import com.nanami.klickui.components.display.KlickBadgeTone
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.rememberKlickPressProgress
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.launch

@Immutable
data class KlickNavRailItem(
    val label: String,
    val icon: ImageVector,
    val contentDescription: String = label,
    val badge: KlickNavBadge = KlickNavBadge.None,
)

private data class RailSlotBounds(
    val y: Float,
    val height: Float,
)

internal fun resolveKlickNavRailTargetWidth(
    expanded: Boolean,
    showLabels: Boolean,
    expandedWidth: Dp,
): Dp = when {
    expanded -> expandedWidth.coerceAtLeast(160.dp)
    showLabels -> 88.dp
    else -> 68.dp
}

internal fun resolveKlickNavRailToggleIconRotation(
    expanded: Boolean,
    isRtl: Boolean,
): Float = when {
    !isRtl && !expanded -> 0f
    !isRtl && expanded -> 180f
    isRtl && !expanded -> 180f
    else -> 0f
}

internal fun resolveKlickNavRailExpandedLabelAlpha(expansionProgress: Float): Float =
    ((expansionProgress - 0.25f) / 0.75f).coerceIn(0f, 1f)

@Composable
fun KlickNavigationRail(
    items: List<KlickNavRailItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
    activeIndicatorColor: Color? = null,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    expanded: Boolean = false,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    expandedWidth: Dp = 220.dp,
    expandButtonDescription: String? = null,
    collapseButtonDescription: String? = null,
) {
    if (items.isEmpty()) return

    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val resolvedSelected = selectedIndex.coerceIn(0, items.lastIndex)
    val resolvedPillColor = activeIndicatorColor ?: colors.primary
    val resolvedActiveContent = colors.contentColorFor(resolvedPillColor)
    val targetRailWidth = resolveKlickNavRailTargetWidth(
        expanded = expanded,
        showLabels = showLabels,
        expandedWidth = expandedWidth,
    )
    val railWidth by animateDpAsState(
        targetValue = targetRailWidth,
        animationSpec = KlickMotion.navDockSlideSpec(),
        label = "klickRailWidth",
    )
    val expansionProgress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = KlickMotion.navDockSlideSpec(),
        label = "klickRailExpansionProgress",
    )
    val toggleRotation by animateFloatAsState(
        targetValue = resolveKlickNavRailToggleIconRotation(expanded = expanded, isRtl = isRtl),
        animationSpec = KlickMotion.navDockSlideSpec(),
        label = "klickRailToggleRotation",
    )
    val expandedLabelAlpha = resolveKlickNavRailExpandedLabelAlpha(expansionProgress)
    val railShape = RoundedCornerShape(28.dp)
    val pillShape = RoundedCornerShape(18.dp)

    val slotBounds = remember(items.size) { mutableStateMapOf<Int, RailSlotBounds>() }
    val pillY = remember { Animatable(0f) }
    val pillHeight = remember { Animatable(0f) }
    var hasInitializedPill by remember { mutableStateOf(false) }

    val targetBounds = slotBounds[resolvedSelected]
    LaunchedEffect(resolvedSelected, targetBounds) {
        val bounds = targetBounds ?: return@LaunchedEffect
        if (!hasInitializedPill) {
            pillY.snapTo(bounds.y)
            pillHeight.snapTo(bounds.height)
            hasInitializedPill = true
        } else {
            launch {
                pillY.animateTo(bounds.y, animationSpec = KlickMotion.navPillSlideSpec())
            }
            launch {
                pillHeight.animateTo(bounds.height, animationSpec = KlickMotion.navPillSlideSpec())
            }
        }
    }

    val resolvedExpandDesc = expandButtonDescription ?: stringResource(R.string.klick_rail_expand)
    val resolvedCollapseDesc = collapseButtonDescription ?: stringResource(R.string.klick_rail_collapse)
    val railStateDesc = stringResource(
        if (expanded) R.string.klick_rail_expanded else R.string.klick_rail_collapsed,
    )

    KlickSurface(
        modifier = modifier.width(railWidth),
        shape = railShape,
        backgroundColor = colors.surfaceElevated,
        contentColor = colors.onSurface,
        borderColor = colors.outlineStrong,
        shadowEnabled = true,
        contentPadding = PaddingValues(horizontal = spacing.gutterSm, vertical = spacing.gutterMd),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (expanded) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            if (onExpandedChange != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (expanded) spacing.gutterXs else 0.dp),
                    horizontalArrangement = if (expanded) Arrangement.End else Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickIconButton(
                        icon = KlickIcons.ChevronRight,
                        contentDescription = if (expanded) resolvedCollapseDesc else resolvedExpandDesc,
                        onClick = { onExpandedChange(!expanded) },
                        size = 36.dp,
                        iconSize = 18.dp,
                        modifier = Modifier
                            .semantics { stateDescription = railStateDesc }
                            .graphicsLayer { rotationZ = toggleRotation },
                    )
                }
                Spacer(modifier = Modifier.height(spacing.gutterMd))
            }

            if (header != null) {
                header()
                Spacer(modifier = Modifier.height(spacing.gutterMd))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        val height = pillHeight.value
                        if (hasInitializedPill && height > 0f && size.width > 0f) {
                            val outline = pillShape.createOutline(
                                size = Size(size.width, height),
                                layoutDirection = layoutDirection,
                                density = this,
                            )
                            translate(left = 0f, top = pillY.value) {
                                drawOutline(outline = outline, color = resolvedPillColor)
                            }
                        }
                    },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    items.forEachIndexed { index, item ->
                        KlickNavRailItemSlot(
                            item = item,
                            index = index,
                            isSelected = index == resolvedSelected,
                            showLabels = showLabels,
                            expanded = expanded,
                            expandedLabelAlpha = expandedLabelAlpha,
                            pillShape = pillShape,
                            activeContentColor = resolvedActiveContent,
                            onBoundsChanged = { bounds ->
                                if (slotBounds[index] != bounds) {
                                    slotBounds[index] = bounds
                                }
                            },
                            onClick = { onSelect(index) },
                        )
                    }
                }
            }

            if (footer != null) {
                Spacer(modifier = Modifier.height(spacing.gutterMd))
                footer()
            }
        }
    }
}

@Composable
private fun KlickNavRailItemSlot(
    item: KlickNavRailItem,
    index: Int,
    isSelected: Boolean,
    showLabels: Boolean,
    expanded: Boolean,
    expandedLabelAlpha: Float,
    pillShape: Shape,
    activeContentColor: Color,
    onBoundsChanged: (RailSlotBounds) -> Unit,
    onClick: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val interactionSource = remember(index) { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val pressProgress = rememberKlickPressProgress(
        interactionSource = interactionSource,
        pressDownSpec = KlickMotion.navItemPressSpec(),
        pressReleaseSpec = KlickMotion.pressReleaseSpec(),
    )
    val itemContentColor by animateColorAsState(
        targetValue = if (isSelected) activeContentColor else colors.onSurfaceMuted,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickRailItemColor",
    )

    val badgeSpec = resolveKlickNavBadgeSpec(item.badge)
    val badgeStateDescription = resolveKlickNavBadgeStateDescription(item.badge)

    val slotModifier = Modifier
        .fillMaxWidth()
        .onGloballyPositioned { coordinates ->
            onBoundsChanged(
                RailSlotBounds(
                    y = coordinates.positionInParent().y,
                    height = coordinates.size.height.toFloat(),
                ),
            )
        }
        .graphicsLayer {
            val progress = pressProgress.value
            val itemScale = 1f - 0.04f * progress
            translationY = (1.5.dp * progress).toPx()
            scaleX = itemScale
            scaleY = itemScale
        }
        .then(
            if (isFocused) {
                Modifier.border(width = 2.dp, color = colors.outlineFocus, shape = pillShape)
            } else {
                Modifier
            },
        )
        .semantics {
            if (badgeStateDescription != null) {
                stateDescription = badgeStateDescription
            }
        }
        .selectable(
            selected = isSelected,
            role = Role.Tab,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        )

    if (expanded) {
        Row(
            modifier = slotModifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            KlickIcon(
                imageVector = item.icon,
                contentDescription = if (item.contentDescription != item.label) item.contentDescription else null,
                tint = itemContentColor,
                modifier = Modifier.size(20.dp),
            )
            KlickText(
                text = item.label,
                style = KlickTextStyle.LabelLarge,
                color = itemContentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer { alpha = expandedLabelAlpha },
            )
            if (badgeSpec.visible) {
                Box(modifier = Modifier.graphicsLayer { alpha = expandedLabelAlpha }) {
                    KlickBadge(
                        count = badgeSpec.count,
                        maxCount = badgeSpec.maxCount,
                        tone = badgeSpec.tone,
                        showBorder = true,
                    )
                }
            }
        }
    } else {
        Column(
            modifier = slotModifier.padding(horizontal = 6.dp, vertical = if (showLabels) 10.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            KlickNavBadgedIcon(
                icon = item.icon,
                contentDescription = item.contentDescription,
                tint = itemContentColor,
                badge = item.badge,
                reserveHorizontalOverflow = false,
            )
            if (showLabels) {
                Spacer(modifier = Modifier.height(spacing.gutterXs))
                KlickText(
                    text = item.label,
                    style = KlickTextStyle.LabelSmall,
                    color = itemContentColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(name = "KlickNavigationRail Light", showBackground = true)
@Composable
private fun KlickNavigationRailLightPreview() {
    KlickNavigationRailPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickNavigationRail Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickNavigationRailDarkPreview() {
    KlickNavigationRailPreviewContent(darkTheme = true)
}

@Composable
private fun KlickNavigationRailPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val sampleItems = listOf(
            KlickNavRailItem("目录", KlickIcons.Widgets),
            KlickNavRailItem("消息", KlickIcons.Inbox, badge = KlickNavBadge.Count(128)),
            KlickNavRailItem(
                "搜索",
                KlickIcons.Search,
                badge = KlickNavBadge.Dot(tone = KlickBadgeTone.Success),
            ),
            KlickNavRailItem("设置", KlickIcons.Tune),
        )
        Row(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickNavigationRail(
                items = sampleItems,
                selectedIndex = 1,
                onSelect = {},
                expanded = false,
                onExpandedChange = {},
            )
            KlickNavigationRail(
                items = sampleItems,
                selectedIndex = 1,
                onSelect = {},
                expanded = true,
                onExpandedChange = {},
            )
        }
    }
}
