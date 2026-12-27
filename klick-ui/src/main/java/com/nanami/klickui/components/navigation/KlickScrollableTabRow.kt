package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.display.KlickBadge
import com.nanami.klickui.components.display.KlickBadgeTone
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.LocalKlickContentColor
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

internal fun resolveKlickScrollableTabBadgeCount(
    badgeCounts: List<Int?>,
    index: Int,
): Int? = badgeCounts.getOrNull(index)?.takeIf { it > 0 }

internal fun calculateKlickScrollableTabTargetScroll(
    tabStartPx: Float,
    tabWidthPx: Float,
    viewportWidthPx: Int,
    maxScrollPx: Int,
    contentWidthPx: Int = viewportWidthPx + maxScrollPx.coerceAtLeast(0),
    layoutDirection: LayoutDirection = LayoutDirection.Ltr,
): Int {
    val safeMaxScroll = maxScrollPx.coerceAtLeast(0)
    if (safeMaxScroll == 0 || viewportWidthPx <= 0 || tabWidthPx <= 0f) return 0
    val tabCenterFromStart = if (layoutDirection == LayoutDirection.Rtl) {
        val safeContentWidth = contentWidthPx.coerceAtLeast(viewportWidthPx + safeMaxScroll)
        safeContentWidth - (tabStartPx + tabWidthPx * 0.5f)
    } else {
        tabStartPx + tabWidthPx * 0.5f
    }
    val rawTarget = (tabCenterFromStart - viewportWidthPx * 0.5f).roundToInt()
    return rawTarget.coerceIn(0, safeMaxScroll)
}

@Composable
fun KlickScrollableTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    badgeCounts: List<Int?> = emptyList(),
    maxBadgeCount: Int = 99,
    badgeTone: KlickBadgeTone = KlickBadgeTone.Primary,
    edgePadding: Dp = 8.dp,
    minTabWidth: Dp = 64.dp,
    scrollState: ScrollState = rememberScrollState(),
) {
    KlickScrollableTabRow(
        items = tabs,
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        modifier = modifier,
        accent = accent,
        enabled = enabled,
        edgePadding = edgePadding,
        minTabWidth = minTabWidth,
        scrollState = scrollState,
    ) { index, title, selected ->
        val badgeCount = resolveKlickScrollableTabBadgeCount(badgeCounts, index)
        KlickText(
            text = title,
            style = if (selected) KlickTextStyle.LabelLarge else KlickTextStyle.LabelMedium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        if (badgeCount != null) {
            Spacer(modifier = Modifier.width(6.dp))
            KlickBadge(
                count = badgeCount,
                maxCount = maxBadgeCount,
                tone = badgeTone,
                showBorder = true,
            )
        }
    }
}

@Composable
fun <T> KlickScrollableTabRow(
    items: List<T>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    edgePadding: Dp = 8.dp,
    minTabWidth: Dp = 64.dp,
    scrollState: ScrollState = rememberScrollState(),
    tabContent: @Composable RowScope.(index: Int, item: T, selected: Boolean) -> Unit,
) {
    if (items.isEmpty()) return

    val colors = KlickTheme.colors
    val layoutDirection = LocalLayoutDirection.current
    val resolvedIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val safeEdgePadding = edgePadding.coerceAtLeast(0.dp)
    val safeMinTabWidth = minTabWidth.coerceAtLeast(0.dp)
    val indicatorColor = if (enabled) accent.resolve(colors) else colors.onSurfaceDisabled

    val boundsMap = remember(items.size) { mutableStateMapOf<Int, TabIndicatorBounds>() }
    val indicatorX = remember { Animatable(0f) }
    val indicatorWidth = remember { Animatable(0f) }
    var initialized by remember(items.size) { mutableStateOf(false) }
    var lastScrolledIndex by remember(items.size) { mutableStateOf<Int?>(null) }
    var viewportWidthPx by remember { mutableIntStateOf(0) }
    var contentWidthPx by remember { mutableIntStateOf(0) }

    val targetBounds = boundsMap[resolvedIndex]
    LaunchedEffect(resolvedIndex, targetBounds) {
        val bounds = targetBounds ?: return@LaunchedEffect
        if (!initialized) {
            indicatorX.snapTo(bounds.x)
            indicatorWidth.snapTo(bounds.width)
            initialized = true
        } else {
            launch {
                indicatorX.animateTo(bounds.x, animationSpec = KlickMotion.navPillSlideSpec())
            }
            launch {
                indicatorWidth.animateTo(bounds.width, animationSpec = KlickMotion.navPillSlideSpec())
            }
        }
    }

    val isScrollLayoutReady = viewportWidthPx > 0 &&
        (contentWidthPx <= viewportWidthPx || scrollState.maxValue > 0)
    LaunchedEffect(resolvedIndex, targetBounds, viewportWidthPx, contentWidthPx, scrollState.maxValue, layoutDirection) {
        val bounds = targetBounds ?: return@LaunchedEffect
        if (!isScrollLayoutReady) return@LaunchedEffect
        val targetScroll = calculateKlickScrollableTabTargetScroll(
            tabStartPx = bounds.x,
            tabWidthPx = bounds.width,
            viewportWidthPx = viewportWidthPx,
            maxScrollPx = scrollState.maxValue,
            contentWidthPx = contentWidthPx,
            layoutDirection = layoutDirection,
        )
        if (lastScrolledIndex == null) {
            scrollState.scrollTo(targetScroll)
            lastScrolledIndex = resolvedIndex
        } else if (lastScrolledIndex != resolvedIndex) {
            scrollState.animateScrollTo(
                value = targetScroll,
                animationSpec = KlickMotion.navPillSlideSpec(),
            )
            lastScrolledIndex = resolvedIndex
        }
    }

    KlickSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = KlickTheme.shapes.small,
        backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
        borderColor = if (enabled) colors.outline else colors.outlineDisabled,
        shadowEnabled = false,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { viewportWidthPx = it.width },
        ) {
            KlickDivider(
                modifier = Modifier.align(Alignment.BottomCenter),
                thickness = KlickTheme.elevation.borderWidth,
                color = colors.outline,
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(scrollState)
                    .onSizeChanged { contentWidthPx = it.width }
                    .selectableGroup()
                    .drawBehind {
                        val width = indicatorWidth.value
                        if (initialized && width > 0f) {
                            val barHeight = 4.dp.toPx()
                            drawRect(
                                color = indicatorColor,
                                topLeft = Offset(indicatorX.value, size.height - barHeight),
                                size = Size(width, barHeight),
                            )
                        }
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (safeEdgePadding > 0.dp) {
                    Spacer(modifier = Modifier.width(safeEdgePadding))
                }
                items.forEachIndexed { index, item ->
                    KlickScrollableTabRowItem(
                        index = index,
                        isSelected = index == resolvedIndex,
                        enabled = enabled,
                        minTabWidth = safeMinTabWidth,
                        onBoundsChanged = { bounds ->
                            if (boundsMap[index] != bounds) {
                                boundsMap[index] = bounds
                            }
                        },
                        onClick = { onSelect(index) },
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        tabContent(index, item, index == resolvedIndex)
                    }
                }
                if (safeEdgePadding > 0.dp) {
                    Spacer(modifier = Modifier.width(safeEdgePadding))
                }
            }
        }
    }
}

@Composable
private fun KlickScrollableTabRowItem(
    index: Int,
    isSelected: Boolean,
    enabled: Boolean,
    minTabWidth: Dp,
    onBoundsChanged: (TabIndicatorBounds) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val interactionSource = remember(index) { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val contentColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.onSurfaceDisabled
            isSelected -> colors.onSurface
            else -> colors.onSurfaceMuted
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickScrollableTabColor",
    )

    Row(
        modifier = modifier
            .defaultMinSize(minWidth = minTabWidth)
            .onGloballyPositioned { coordinates ->
                onBoundsChanged(
                    TabIndicatorBounds(
                        x = coordinates.positionInParent().x,
                        width = coordinates.size.width.toFloat(),
                    ),
                )
            }
            .then(
                if (enabled && isFocused) {
                    Modifier.border(
                        width = 2.dp,
                        color = colors.outlineFocus,
                        shape = KlickTheme.shapes.small,
                    )
                } else {
                    Modifier
                },
            )
            .selectable(
                selected = isSelected,
                enabled = enabled,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalKlickContentColor provides contentColor) {
            content()
        }
    }
}

@Preview(name = "KlickScrollableTabRow Light", showBackground = true)
@Composable
private fun KlickScrollableTabRowLightPreview() {
    KlickScrollableTabRowPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickScrollableTabRow Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickScrollableTabRowDarkPreview() {
    KlickScrollableTabRowPreviewContent(darkTheme = true)
}

@Composable
private fun KlickScrollableTabRowPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickScrollableTabRow(
                tabs = listOf("全部", "未读", "设计", "组件", "动效", "无障碍", "已归档"),
                badgeCounts = listOf(24, 5, null, 12, null, null, 0),
                selectedIndex = 1,
                onSelect = {},
            )
            KlickScrollableTabRow(
                items = listOf(
                    "概览" to KlickIcons.Widgets,
                    "图层" to KlickIcons.Layers,
                    "收藏" to KlickIcons.Bookmark,
                    "筛选" to KlickIcons.Tune,
                    "历史" to KlickIcons.History,
                ),
                selectedIndex = 2,
                accent = KlickAccent.Mint,
                onSelect = {},
            ) { _, (label, icon), selected ->
                KlickIcon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                KlickText(
                    text = label,
                    style = if (selected) KlickTextStyle.LabelLarge else KlickTextStyle.LabelMedium,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}
