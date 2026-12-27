package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.display.KlickBadgeTone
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
) {
    if (items.isEmpty()) return

    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedSelected = selectedIndex.coerceIn(0, items.lastIndex)
    val resolvedPillColor = activeIndicatorColor ?: colors.primary
    val resolvedActiveContent = colors.contentColorFor(resolvedPillColor)
    val railWidth = if (showLabels) 88.dp else 68.dp
    val railShape = RoundedCornerShape(28.dp)
    val pillShape = RoundedCornerShape(18.dp)

    val slotBounds = remember(items.size, showLabels) { mutableStateMapOf<Int, RailSlotBounds>() }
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
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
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

    val badgeStateDescription = resolveKlickNavBadgeStateDescription(item.badge)

    Column(
        modifier = Modifier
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
            .padding(horizontal = 6.dp, vertical = if (showLabels) 10.dp else 12.dp),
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
        Box(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickNavigationRail(
                items = listOf(
                    KlickNavRailItem("目录", KlickIcons.Widgets),
                    KlickNavRailItem("消息", KlickIcons.Inbox, badge = KlickNavBadge.Count(128)),
                    KlickNavRailItem(
                        "搜索",
                        KlickIcons.Search,
                        badge = KlickNavBadge.Dot(tone = KlickBadgeTone.Success),
                    ),
                    KlickNavRailItem("设置", KlickIcons.Tune),
                ),
                selectedIndex = 1,
                onSelect = {},
            )
        }
    }
}
