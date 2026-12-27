package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.hideFromAccessibility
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
data class KlickBottomBarItem(
    val label: String,
    val icon: ImageVector,
    val contentDescription: String = label,
    val badge: KlickNavBadge = KlickNavBadge.None,
)

private data class TabSlotBounds(
    val x: Float,
    val width: Float,
)

@Composable
fun KlickFloatingBottomBar(
    items: List<KlickBottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    activeIndicatorColor: Color? = null,
) {
    if (items.isEmpty()) return

    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val density = LocalDensity.current
    val resolvedSelected = selectedIndex.coerceIn(0, items.lastIndex)

    val resolvedPillColor = activeIndicatorColor ?: colors.primary
    val resolvedActiveContent = colors.contentColorFor(resolvedPillColor)

    val hiddenOffsetPx = with(density) { 144.dp.toPx() }
    val dockOffsetY by animateFloatAsState(
        targetValue = if (visible) 0f else hiddenOffsetPx,
        animationSpec = KlickMotion.navDockSlideSpec(),
        label = "klickNavDockSlide",
    )

    val tabBounds = remember(items.size) { mutableStateMapOf<Int, TabSlotBounds>() }
    val pillX = remember { Animatable(0f) }
    val pillWidth = remember { Animatable(0f) }
    var hasInitializedPill by remember(items.size) { mutableStateOf(false) }

    val targetBounds = tabBounds[resolvedSelected]
    LaunchedEffect(resolvedSelected, targetBounds) {
        val bounds = targetBounds ?: return@LaunchedEffect
        if (!hasInitializedPill) {
            pillX.snapTo(bounds.x)
            pillWidth.snapTo(bounds.width)
            hasInitializedPill = true
        } else {
            launch {
                pillX.animateTo(bounds.x, animationSpec = KlickMotion.navPillSlideSpec())
            }
            launch {
                pillWidth.animateTo(bounds.width, animationSpec = KlickMotion.navPillSlideSpec())
            }
        }
    }

    KlickSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .graphicsLayer {
                translationY = dockOffsetY
                alpha = if (!visible && dockOffsetY >= hiddenOffsetPx - 0.5f) 0f else 1f
            }
            .semantics {
                if (!visible) {
                    hideFromAccessibility()
                }
            },
        shape = CircleShape,
        backgroundColor = colors.surfaceElevated,
        contentColor = colors.onSurface,
        borderColor = colors.outlineStrong,
        shadowEnabled = true,
        contentPadding = PaddingValues(horizontal = spacing.gutterSm),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val width = pillWidth.value
                    if (hasInitializedPill && width > 0f) {
                        val pillHeightPx = 44.dp.toPx()
                        val top = (size.height - pillHeightPx) * 0.5f
                        val outline = CircleShape.createOutline(
                            size = Size(width, pillHeightPx),
                            layoutDirection = layoutDirection,
                            density = this,
                        )
                        translate(left = pillX.value, top = top) {
                            drawOutline(outline = outline, color = resolvedPillColor)
                        }
                    }
                },
        ) {

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
            ) {
                items.forEachIndexed { index, item ->
                    KlickFloatingBottomBarSlot(
                        item = item,
                        index = index,
                        isSelected = index == resolvedSelected,
                        visible = visible,
                        activeContentColor = resolvedActiveContent,
                        onBoundsChanged = { bounds ->
                            if (tabBounds[index] != bounds) {
                                tabBounds[index] = bounds
                            }
                        },
                        onClick = { onSelect(index) },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun KlickFloatingBottomBarSlot(
    item: KlickBottomBarItem,
    index: Int,
    isSelected: Boolean,
    visible: Boolean,
    activeContentColor: Color,
    onBoundsChanged: (TabSlotBounds) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val interactionSource = remember(index) { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val pressProgress = rememberKlickPressProgress(
        interactionSource = interactionSource,
        enabled = visible,
        pressDownSpec = KlickMotion.navItemPressSpec(),
        pressReleaseSpec = KlickMotion.pressReleaseSpec(),
    )
    val itemContentColor by animateColorAsState(
        targetValue = if (isSelected) activeContentColor else colors.onSurfaceMuted,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickNavItemColor",
    )

    val badgeStateDescription = resolveKlickNavBadgeStateDescription(item.badge)

    Row(
        modifier = modifier
            .onGloballyPositioned { coordinates ->
                onBoundsChanged(
                    TabSlotBounds(
                        x = coordinates.positionInParent().x,
                        width = coordinates.size.width.toFloat(),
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
                if (visible && isFocused) {
                    Modifier.border(width = 2.dp, color = colors.outlineFocus, shape = CircleShape)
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
                enabled = visible,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        KlickNavBadgedIcon(
            icon = item.icon,
            contentDescription = item.contentDescription,
            tint = itemContentColor,
            badge = item.badge,
            reserveHorizontalOverflow = true,
        )
        Spacer(modifier = Modifier.width(spacing.gutterXs))
        KlickText(
            text = item.label,
            style = KlickTextStyle.LabelMedium,
            color = itemContentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(name = "KlickFloatingBottomBar Light", showBackground = true)
@Composable
private fun KlickFloatingBottomBarLightPreview() {
    KlickFloatingBottomBarPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickFloatingBottomBar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickFloatingBottomBarDarkPreview() {
    KlickFloatingBottomBarPreviewContent(darkTheme = true)
}

@Composable
private fun KlickFloatingBottomBarPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            KlickFloatingBottomBar(
                items = listOf(
                    KlickBottomBarItem("首页", KlickIcons.Widgets),
                    KlickBottomBarItem("消息", KlickIcons.Inbox, badge = KlickNavBadge.Count(8)),
                    KlickBottomBarItem(
                        "收藏",
                        KlickIcons.Bookmark,
                        badge = KlickNavBadge.Dot(tone = KlickBadgeTone.Primary),
                    ),
                    KlickBottomBarItem("我的", KlickIcons.Person),
                ),
                selectedIndex = 0,
                onSelect = {},
            )
        }
    }
}
