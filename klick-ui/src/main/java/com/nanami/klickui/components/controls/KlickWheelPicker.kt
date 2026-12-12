package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.abs
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Immutable
internal data class KlickWheelItemVisuals(
    val alpha: Float,
    val scale: Float,
)

internal fun resolveKlickWheelVisibleCount(visibleItemCount: Int): Int {
    val safe = visibleItemCount.coerceAtLeast(3)
    return if (safe % 2 == 0) safe + 1 else safe
}

internal fun buildKlickWheelIntValues(
    valueRange: IntRange,
    step: Int = 1,
): List<Int> {
    if (valueRange.isEmpty()) return emptyList()
    val safeStep = step.coerceAtLeast(1)
    return (valueRange.first..valueRange.last step safeStep).toList()
}

internal fun resolveKlickWheelNearestIndex(
    values: List<Int>,
    targetValue: Int,
): Int {
    if (values.isEmpty()) return 0
    var bestIndex = 0
    var bestDiff = abs(values[0] - targetValue)
    for (i in 1..values.lastIndex) {
        val diff = abs(values[i] - targetValue)
        if (diff < bestDiff) {
            bestDiff = diff
            bestIndex = i
        }
    }
    return bestIndex
}

internal fun resolveKlickWheelCenteredIndex(
    itemCenters: List<Pair<Int, Int>>,
    viewportCenterPx: Int,
): Int? = itemCenters.minByOrNull { (_, centerPx) -> abs(centerPx - viewportCenterPx) }?.first

internal fun resolveKlickWheelKeyIndex(
    currentIndex: Int,
    itemCount: Int,
    delta: Int,
): Int? {
    if (itemCount <= 0) return null
    val target = (currentIndex + delta).coerceIn(0, itemCount - 1)
    return target.takeIf { it != currentIndex }
}

internal fun resolveKlickWheelItemVisuals(
    distanceFromCenterItems: Float,
    halfVisibleCount: Int,
): KlickWheelItemVisuals {
    val safeHalf = halfVisibleCount.coerceAtLeast(1).toFloat()
    val normalized = (abs(distanceFromCenterItems) / safeHalf).coerceIn(0f, 1f)
    return KlickWheelItemVisuals(
        alpha = (1f - normalized * 0.65f).coerceIn(0.25f, 1f),
        scale = (1f - normalized * 0.14f).coerceIn(0.84f, 1f),
    )
}

/**
 * 垂直滚轮选择器，支持任意条目列表、居中选中高亮、惯性吸附（Snap）及上下渐变遮罩。
 *
 * @param items 供滚动选择的条目列表。
 * @param selectedIndex 当前选中条目的索引。
 * @param onSelectedIndexChange 选中索引变化回调（滚动吸附完成或点击目标条目时触发）。
 * @param modifier 作用于外层容器的修饰符。
 * @param itemLabel 条目展示文案转换函数。
 * @param visibleItemCount 可视槽位数量（自动修正为 `>= 3` 的奇数）。
 * @param itemHeight 单个条目的固定高度。
 * @param accent 居中选中框的强调色。
 * @param enabled 是否允许滚动与点击交互。
 */
@Composable
fun <T> KlickWheelPicker(
    items: List<T>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    itemLabel: (T) -> String = { it.toString() },
    visibleItemCount: Int = 5,
    itemHeight: Dp = 44.dp,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val shapes = KlickTheme.shapes
    val elevation = KlickTheme.elevation
    val resolvedVisibleCount = resolveKlickWheelVisibleCount(visibleItemCount)
    val halfVisible = resolvedVisibleCount / 2
    val verticalPadding = itemHeight * halfVisible
    val totalHeight = itemHeight * resolvedVisibleCount
    val containerColor = if (enabled) colors.surface else colors.disabledContainer
    val borderColor = if (enabled) colors.outline else colors.outlineDisabled
    val accentColor = accent.resolve(colors)
    val highlightBg = accentColor.copy(alpha = if (enabled) 0.24f else 0.10f)
    val highlightBorder = if (enabled) colors.outline else colors.outlineDisabled

    if (items.isEmpty()) {
        KlickSurface(
            modifier = modifier.height(totalHeight),
            shape = shapes.medium,
            backgroundColor = containerColor,
            borderColor = borderColor,
            shadowEnabled = enabled,
            enabled = enabled,
        ) {}
        return
    }

    val resolvedIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val currentSelectedIndex by rememberUpdatedState(resolvedIndex)
    val currentOnSelectedIndexChange by rememberUpdatedState(onSelectedIndexChange)
    val pickerInteraction = remember { MutableInteractionSource() }
    val isPickerFocused by pickerInteraction.collectIsFocusedAsState()
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = resolvedIndex)
    val flingBehavior = rememberSnapFlingBehavior(
        lazyListState = listState,
        snapPosition = SnapPosition.Center,
    )
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val activeCenteredIndex by remember(listState, items.size) {
        derivedStateOf {
            val info = listState.layoutInfo
            if (info.visibleItemsInfo.isEmpty()) {
                resolvedIndex
            } else {
                val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2
                resolveKlickWheelCenteredIndex(
                    itemCenters = info.visibleItemsInfo.map { it.index to (it.offset + it.size / 2) },
                    viewportCenterPx = viewportCenter,
                )?.coerceIn(0, items.lastIndex) ?: resolvedIndex
            }
        }
    }

    LaunchedEffect(resolvedIndex, items.size) {
        if (!listState.isScrollInProgress && activeCenteredIndex != resolvedIndex) {
            listState.animateScrollToItem(resolvedIndex)
        }
    }

    LaunchedEffect(listState, items.size) {
        snapshotFlow { listState.isScrollInProgress to activeCenteredIndex }
            .distinctUntilChanged()
            .collect { (scrolling, centered) ->
                if (scrolling && enabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                } else if (!scrolling && centered != currentSelectedIndex) {
                    currentOnSelectedIndexChange(centered)
                }
            }
    }

    val effectiveBorderColor = when {
        !enabled -> colors.outlineDisabled
        isPickerFocused -> colors.outlineFocus
        else -> borderColor
    }
    val effectiveBorderWidth = if (enabled && isPickerFocused) maxOf(elevation.borderWidth, 2.dp) else elevation.borderWidth

    KlickSurface(
        modifier = modifier
            .height(totalHeight)
            .focusable(enabled = enabled, interactionSource = pickerInteraction)
            .onKeyEvent { event ->
                if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val targetIndex = when (event.key) {
                    Key.DirectionUp -> resolveKlickWheelKeyIndex(resolvedIndex, items.size, -1)
                    Key.DirectionDown -> resolveKlickWheelKeyIndex(resolvedIndex, items.size, 1)
                    Key.PageUp -> resolveKlickWheelKeyIndex(resolvedIndex, items.size, -3)
                    Key.PageDown -> resolveKlickWheelKeyIndex(resolvedIndex, items.size, 3)
                    Key.MoveHome -> 0.takeIf { resolvedIndex != 0 }
                    Key.MoveEnd -> items.lastIndex.takeIf { resolvedIndex != items.lastIndex }
                    else -> return@onKeyEvent false
                } ?: return@onKeyEvent true
                coroutineScope.launch {
                    listState.animateScrollToItem(targetIndex)
                }
                currentOnSelectedIndexChange(targetIndex)
                true
            }
            .semantics {
                if (!enabled) disabled()
                stateDescription = itemLabel(items[resolvedIndex])
            },
        shape = shapes.medium,
        backgroundColor = containerColor,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
        borderColor = effectiveBorderColor,
        borderWidth = effectiveBorderWidth,
        shadowEnabled = enabled,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = spacing.gutterSm)
                    .height(itemHeight)
                    .background(color = highlightBg, shape = shapes.small)
                    .border(
                        width = elevation.borderWidth,
                        color = highlightBorder,
                        shape = shapes.small,
                    ),
            )

            LazyColumn(
                state = listState,
                flingBehavior = flingBehavior,
                userScrollEnabled = enabled,
                contentPadding = PaddingValues(vertical = verticalPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize(),
            ) {
                items(
                    count = items.size,
                    key = { index -> index },
                ) { index ->
                    val isCentered = index == activeCenteredIndex
                    val distanceItems by remember(listState, index) {
                        derivedStateOf {
                            val info = listState.layoutInfo
                            val itemInfo = info.visibleItemsInfo.firstOrNull { it.index == index }
                            if (itemInfo == null || itemInfo.size <= 0) {
                                abs(index - activeCenteredIndex).toFloat()
                            } else {
                                val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                                val itemCenter = itemInfo.offset + itemInfo.size / 2f
                                abs(itemCenter - viewportCenter) / itemInfo.size.toFloat()
                            }
                        }
                    }
                    val visuals = resolveKlickWheelItemVisuals(
                        distanceFromCenterItems = distanceItems,
                        halfVisibleCount = halfVisible,
                    )
                    val itemInteraction = remember(index) { MutableInteractionSource() }
                    val isItemFocused by itemInteraction.collectIsFocusedAsState()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .graphicsLayer {
                                alpha = visuals.alpha
                                scaleX = visuals.scale
                                scaleY = visuals.scale
                            }
                            .then(
                                if (enabled && isItemFocused) {
                                    Modifier.border(
                                        width = 2.dp,
                                        color = colors.outlineFocus,
                                        shape = shapes.small,
                                    )
                                } else {
                                    Modifier
                                },
                            )
                            .semantics {
                                selected = isCentered
                                if (!enabled) disabled()
                            }
                            .clickable(
                                interactionSource = itemInteraction,
                                indication = null,
                                enabled = enabled,
                                role = Role.Button,
                                onClick = {
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(index)
                                    }
                                    if (index != currentSelectedIndex) {
                                        currentOnSelectedIndexChange(index)
                                    }
                                },
                            )
                            .padding(horizontal = spacing.gutterMd),
                        contentAlignment = Alignment.Center,
                    ) {
                        KlickText(
                            text = itemLabel(items[index]),
                            style = if (isCentered) KlickTextStyle.TitleMedium else KlickTextStyle.BodyMedium,
                            color = when {
                                !enabled -> colors.onSurfaceDisabled
                                isCentered -> colors.onSurface
                                else -> colors.onSurfaceMuted
                            },
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (verticalPadding > 0.dp) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(verticalPadding)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(containerColor, containerColor.copy(alpha = 0f)),
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(verticalPadding)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(containerColor.copy(alpha = 0f), containerColor),
                            ),
                        ),
                )
            }
        }
    }
}

/**
 * 面向连续整数范围的 [KlickWheelPicker] 便捷重载。
 *
 * @param valueRange 可选整数范围。
 * @param selectedValue 当前选中的整数值。
 * @param onValueChange 选中数值变化回调。
 * @param modifier 作用于外层容器的修饰符。
 * @param step 步长（最小为 1）。
 * @param valueLabel 数值展示格式化函数。
 * @param visibleItemCount 可视槽位数量（自动修正为 `>= 3` 的奇数）。
 * @param itemHeight 单个条目的固定高度。
 * @param accent 居中选中框的强调色。
 * @param enabled 是否允许交互。
 */
@Composable
fun KlickWheelPicker(
    valueRange: IntRange,
    selectedValue: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    step: Int = 1,
    valueLabel: (Int) -> String = { it.toString() },
    visibleItemCount: Int = 5,
    itemHeight: Dp = 44.dp,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
) {
    val values = remember(valueRange, step) {
        buildKlickWheelIntValues(valueRange = valueRange, step = step)
    }
    val selectedIndex = remember(values, selectedValue) {
        resolveKlickWheelNearestIndex(values = values, targetValue = selectedValue)
    }
    KlickWheelPicker(
        items = values,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = { index ->
            values.getOrNull(index)?.let(onValueChange)
        },
        modifier = modifier,
        itemLabel = valueLabel,
        visibleItemCount = visibleItemCount,
        itemHeight = itemHeight,
        accent = accent,
        enabled = enabled,
    )
}

@Preview(name = "KlickWheelPicker Narrow Light", showBackground = true, widthDp = 380)
@Composable
private fun KlickWheelPickerNarrowLightPreview() {
    KlickWheelPickerPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickWheelPicker Narrow Dark",
    showBackground = true,
    widthDp = 380,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickWheelPickerNarrowDarkPreview() {
    KlickWheelPickerPreviewContent(darkTheme = true)
}

@Preview(name = "KlickWheelPicker Tablet Light", showBackground = true, widthDp = 840)
@Composable
private fun KlickWheelPickerTabletLightPreview() {
    KlickWheelPickerPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickWheelPicker Tablet Dark",
    showBackground = true,
    widthDp = 840,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickWheelPickerTabletDarkPreview() {
    KlickWheelPickerPreviewContent(darkTheme = true)
}

@Composable
private fun KlickWheelPickerPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        ) {
            Column(
                modifier = Modifier.width(140.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                KlickText(text = "预设列表", style = KlickTextStyle.LabelMedium, muted = true)
                KlickWheelPicker(
                    items = listOf("JPG 85%", "PNG 无损", "WebP 90%", "AVIF 80%", "HEIF 85%"),
                    selectedIndex = 2,
                    onSelectedIndexChange = {},
                    accent = KlickAccent.Yellow,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Column(
                modifier = Modifier.width(120.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                KlickText(text = "数值范围", style = KlickTextStyle.LabelMedium, muted = true)
                KlickWheelPicker(
                    valueRange = 10..100,
                    step = 10,
                    selectedValue = 60,
                    valueLabel = { "$it%" },
                    onValueChange = {},
                    accent = KlickAccent.Mint,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
