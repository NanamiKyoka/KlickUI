package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.abs
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

enum class KlickCarouselStyle {
    Hero,
    MultiBrowse,
    Uncontained,
}

@Immutable
data class KlickCarouselItemInfo(
    val index: Int,
    val itemCount: Int,
    val isFocused: Boolean,
    val focalProgress: Float,
    val itemWidth: Dp,
)

@Immutable
internal data class KlickCarouselVisibleItemMetrics(
    val index: Int,
    val offset: Int,
    val size: Int,
)

internal enum class KlickCarouselIndicatorMode {
    Hidden,
    Dots,
    Counter,
}

internal fun resolveKlickCarouselSafeContentPadding(
    contentPadding: PaddingValues,
    shadowOffset: Dp,
    layoutDirection: LayoutDirection,
): PaddingValues {
    val safeShadow = shadowOffset.coerceAtLeast(0.dp)
    val start = contentPadding.calculateStartPadding(layoutDirection)
    val end = contentPadding.calculateEndPadding(layoutDirection)
    val top = contentPadding.calculateTopPadding()
    val bottom = contentPadding.calculateBottomPadding()
    return PaddingValues(
        start = if (layoutDirection == LayoutDirection.Rtl) maxOf(start, safeShadow) else start,
        top = top,
        end = maxOf(end, safeShadow),
        bottom = maxOf(bottom, safeShadow),
    )
}

internal fun resolveKlickCarouselItemWidth(
    viewportWidth: Dp,
    horizontalPadding: Dp,
    itemCount: Int,
    style: KlickCarouselStyle,
    preferredItemWidth: Dp,
    heroWidthFraction: Float,
    multiBrowseWidthFraction: Float,
): Dp {
    val availableWidth = (viewportWidth - horizontalPadding.coerceAtLeast(0.dp)).coerceAtLeast(0.dp)
    if (availableWidth <= 0.dp) return 0.dp
    if (itemCount <= 1) return availableWidth
    val minCardWidth = minOf(72.dp, availableWidth)
    val safePreferred = preferredItemWidth.coerceAtLeast(minCardWidth)
    return when (style) {
        KlickCarouselStyle.Hero -> {
            val fraction = heroWidthFraction.coerceIn(0.55f, 0.95f)
            (availableWidth * fraction).coerceIn(minCardWidth, availableWidth)
        }

        KlickCarouselStyle.MultiBrowse -> {
            val fraction = multiBrowseWidthFraction.coerceIn(0.35f, 0.80f)
            minOf(safePreferred, availableWidth * fraction).coerceIn(minCardWidth, availableWidth)
        }

        KlickCarouselStyle.Uncontained -> {
            safePreferred.coerceIn(minCardWidth, availableWidth)
        }
    }
}

internal fun resolveKlickCarouselItemHeight(
    itemWidth: Dp,
    itemAspectRatio: Float?,
    itemHeight: Dp,
): Dp = when {
    itemAspectRatio != null && itemAspectRatio.isFinite() && itemAspectRatio > 0f && itemWidth > 0.dp ->
        itemWidth / itemAspectRatio
    itemHeight != Dp.Unspecified && itemHeight > 0.dp ->
        itemHeight
    else -> Dp.Unspecified
}

internal fun resolveKlickCarouselActiveIndex(
    visibleItems: List<KlickCarouselVisibleItemMetrics>,
    viewportStartOffset: Int,
    viewportEndOffset: Int,
    totalItemCount: Int,
    canScrollBackward: Boolean,
    canScrollForward: Boolean,
): Int {
    if (visibleItems.isEmpty() || totalItemCount <= 0) return 0
    if (!canScrollBackward) return 0
    if (!canScrollForward) return (totalItemCount - 1).coerceAtLeast(0)

    val viewportSpan = (viewportEndOffset - viewportStartOffset).coerceAtLeast(1)
    val focalAnchor = viewportStartOffset
    return visibleItems.minByOrNull { item ->
        val distanceFromStart = abs(item.offset - focalAnchor)
        val clampedStart = item.offset.coerceIn(viewportStartOffset, viewportEndOffset)
        val clampedEnd = (item.offset + item.size).coerceIn(viewportStartOffset, viewportEndOffset)
        val visibleSize = (clampedEnd - clampedStart).coerceAtLeast(0)
        val penalty = if (visibleSize < item.size / 2) viewportSpan else 0
        distanceFromStart + penalty
    }?.index?.coerceIn(0, totalItemCount - 1) ?: 0
}

internal fun calculateKlickCarouselFocalProgress(
    itemOffset: Int,
    itemSize: Int,
    viewportStartOffset: Int,
): Float {
    val safeSize = itemSize.coerceAtLeast(1)
    val distance = abs(itemOffset - viewportStartOffset).toFloat()
    return (1f - (distance / safeSize)).coerceIn(0f, 1f)
}

internal fun resolveKlickCarouselIndicatorMode(
    showIndicator: Boolean,
    itemCount: Int,
    maxIndicatorDots: Int,
): KlickCarouselIndicatorMode {
    if (!showIndicator || itemCount <= 1) return KlickCarouselIndicatorMode.Hidden
    val safeMaxDots = maxIndicatorDots.coerceAtLeast(2)
    return if (itemCount <= safeMaxDots) {
        KlickCarouselIndicatorMode.Dots
    } else {
        KlickCarouselIndicatorMode.Counter
    }
}

@Stable
class KlickCarouselState(
    val listState: LazyListState,
) {
    val currentIndex: Int by derivedStateOf {
        val layoutInfo = listState.layoutInfo
        val visibleItems = layoutInfo.visibleItemsInfo.map { item ->
            KlickCarouselVisibleItemMetrics(
                index = item.index,
                offset = item.offset,
                size = item.size,
            )
        }
        resolveKlickCarouselActiveIndex(
            visibleItems = visibleItems,
            viewportStartOffset = layoutInfo.viewportStartOffset,
            viewportEndOffset = layoutInfo.viewportEndOffset,
            totalItemCount = layoutInfo.totalItemsCount,
            canScrollBackward = listState.canScrollBackward,
            canScrollForward = listState.canScrollForward,
        )
    }

    fun focalProgressFor(index: Int): Float {
        val layoutInfo = listState.layoutInfo
        val target = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return 0f
        if (listState.canScrollBackward && !listState.canScrollForward && index == layoutInfo.totalItemsCount - 1) {
            return 1f
        }
        return calculateKlickCarouselFocalProgress(
            itemOffset = target.offset,
            itemSize = target.size,
            viewportStartOffset = layoutInfo.viewportStartOffset,
        )
    }

    suspend fun animateScrollToItem(index: Int) {
        val totalCount = listState.layoutInfo.totalItemsCount
        val target = if (totalCount > 0) index.coerceIn(0, totalCount - 1) else index.coerceAtLeast(0)
        listState.animateScrollToItem(target)
    }

    suspend fun scrollToItem(index: Int) {
        val totalCount = listState.layoutInfo.totalItemsCount
        val target = if (totalCount > 0) index.coerceIn(0, totalCount - 1) else index.coerceAtLeast(0)
        listState.scrollToItem(target)
    }
}

@Composable
fun rememberKlickCarouselState(
    initialIndex: Int = 0,
): KlickCarouselState {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex.coerceAtLeast(0))
    return remember(listState) { KlickCarouselState(listState) }
}

@Composable
fun <T> KlickCarousel(
    items: List<T>,
    modifier: Modifier = Modifier,
    state: KlickCarouselState = rememberKlickCarouselState(),
    style: KlickCarouselStyle = KlickCarouselStyle.Hero,
    key: ((index: Int, item: T) -> Any)? = null,
    itemAspectRatio: Float? = null,
    itemHeight: Dp = Dp.Unspecified,
    preferredItemWidth: Dp = 240.dp,
    heroWidthFraction: Float = 0.82f,
    multiBrowseWidthFraction: Float = 0.62f,
    itemSpacing: Dp = KlickTheme.spacing.gutterMd,
    contentPadding: PaddingValues = PaddingValues(horizontal = KlickTheme.spacing.pageMargin),
    snapEnabled: Boolean = true,
    userScrollEnabled: Boolean = true,
    showIndicator: Boolean = true,
    maxIndicatorDots: Int = 7,
    indicatorAccent: KlickAccent = KlickAccent.Primary,
    onCurrentItemChanged: ((Int) -> Unit)? = null,
    itemContent: @Composable BoxScope.(item: T, info: KlickCarouselItemInfo) -> Unit,
) {
    if (items.isEmpty()) return

    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()

    val safeSpacing = itemSpacing.coerceAtLeast(0.dp)
    val safeContentPadding = resolveKlickCarouselSafeContentPadding(
        contentPadding = contentPadding,
        shadowOffset = elevation.shadowOffset,
        layoutDirection = layoutDirection,
    )
    val horizontalPadding = safeContentPadding.calculateStartPadding(layoutDirection) +
        safeContentPadding.calculateEndPadding(layoutDirection)

    val flingBehavior = if (snapEnabled) {
        rememberSnapFlingBehavior(
            lazyListState = state.listState,
            snapPosition = SnapPosition.Start,
        )
    } else {
        ScrollableDefaults.flingBehavior()
    }

    val currentOnItemChanged by rememberUpdatedState(onCurrentItemChanged)
    LaunchedEffect(state, items.size) {
        snapshotFlow { state.currentIndex }
            .distinctUntilChanged()
            .collect { index ->
                if (index in items.indices) {
                    currentOnItemChanged?.invoke(index)
                }
            }
    }

    val indicatorMode = resolveKlickCarouselIndicatorMode(
        showIndicator = showIndicator,
        itemCount = items.size,
        maxIndicatorDots = maxIndicatorDots,
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val resolvedItemWidth = resolveKlickCarouselItemWidth(
                viewportWidth = maxWidth,
                horizontalPadding = horizontalPadding,
                itemCount = items.size,
                style = style,
                preferredItemWidth = preferredItemWidth,
                heroWidthFraction = heroWidthFraction,
                multiBrowseWidthFraction = multiBrowseWidthFraction,
            )
            val resolvedItemHeight = resolveKlickCarouselItemHeight(
                itemWidth = resolvedItemWidth,
                itemAspectRatio = itemAspectRatio,
                itemHeight = itemHeight,
            )

            LazyRow(
                state = state.listState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = safeContentPadding,
                horizontalArrangement = Arrangement.spacedBy(safeSpacing),
                flingBehavior = flingBehavior,
                userScrollEnabled = userScrollEnabled,
            ) {
                itemsIndexed(
                    items = items,
                    key = key,
                ) { index, item ->
                    val focalProgress by remember(state, index) {
                        derivedStateOf { state.focalProgressFor(index) }
                    }
                    val isFocused by remember(state, index) {
                        derivedStateOf { state.currentIndex == index }
                    }
                    val info = KlickCarouselItemInfo(
                        index = index,
                        itemCount = items.size,
                        isFocused = isFocused,
                        focalProgress = focalProgress,
                        itemWidth = resolvedItemWidth,
                    )

                    Box(
                        modifier = Modifier
                            .width(resolvedItemWidth)
                            .then(
                                if (resolvedItemHeight != Dp.Unspecified) {
                                    Modifier.height(resolvedItemHeight)
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        itemContent(item, info)
                    }
                }
            }
        }

        if (indicatorMode != KlickCarouselIndicatorMode.Hidden) {
            Spacer(modifier = Modifier.height(spacing.gutterSm))
            KlickCarouselIndicator(
                itemCount = items.size,
                currentIndex = state.currentIndex.coerceIn(0, items.lastIndex),
                mode = indicatorMode,
                accent = indicatorAccent,
                onSelectPage = { targetIndex ->
                    scope.launch {
                        state.animateScrollToItem(targetIndex)
                    }
                },
            )
        }
    }
}

@Composable
private fun KlickCarouselIndicator(
    itemCount: Int,
    currentIndex: Int,
    mode: KlickCarouselIndicatorMode,
    accent: KlickAccent,
    onSelectPage: (Int) -> Unit,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val activeColor = accent.resolve(colors)
    val activeBorderColor = colors.borderColorFor(activeColor)
    val statusText = stringResource(R.string.klick_carousel_page_status, currentIndex + 1, itemCount)

    when (mode) {
        KlickCarouselIndicatorMode.Hidden -> Unit

        KlickCarouselIndicatorMode.Dots -> {
            Row(
                modifier = Modifier.semantics {
                    stateDescription = statusText
                },
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(itemCount) { index ->
                    val isCurrent = index == currentIndex
                    val interactionSource = remember(index) { MutableInteractionSource() }
                    val isFocused by interactionSource.collectIsFocusedAsState()
                    val dotWidth by animateDpAsState(
                        targetValue = if (isCurrent) 22.dp else 8.dp,
                        animationSpec = KlickMotion.navPillSlideSpec(),
                        label = "klickCarouselDotWidth_$index",
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (isCurrent) activeColor else colors.surfaceSubtle,
                        animationSpec = KlickMotion.stateSwitchSpec(),
                        label = "klickCarouselDotColor_$index",
                    )
                    val dotBorderColor = when {
                        isFocused -> colors.outlineFocus
                        isCurrent -> activeBorderColor
                        else -> colors.outline
                    }
                    val dotBorderWidth = when {
                        isFocused -> 2.dp
                        isCurrent -> elevation.borderWidth
                        else -> 1.dp
                    }
                    val goToPageLabel = stringResource(R.string.klick_carousel_go_to_page, index + 1)

                    Box(
                        modifier = Modifier
                            .height(20.dp)
                            .semantics {
                                selected = isCurrent
                                contentDescription = goToPageLabel
                            }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelectPage(index) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(dotWidth)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                                .border(
                                    width = dotBorderWidth,
                                    color = dotBorderColor,
                                    shape = CircleShape,
                                ),
                        )
                    }
                }
            }
        }

        KlickCarouselIndicatorMode.Counter -> {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(
                        width = elevation.borderWidth,
                        color = colors.outline,
                        shape = CircleShape,
                    )
                    .semantics {
                        stateDescription = statusText
                    }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                KlickText(
                    text = "${currentIndex + 1} / $itemCount",
                    style = KlickTextStyle.LabelSmall,
                    color = colors.onSurface,
                    fontFeatureSettings = "tnum",
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview(name = "KlickCarousel Light", showBackground = true, widthDp = 380)
@Composable
private fun KlickCarouselLightPreview() {
    KlickCarouselPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickCarousel Dark",
    showBackground = true,
    widthDp = 380,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickCarouselDarkPreview() {
    KlickCarouselPreviewContent(darkTheme = true)
}

@Composable
private fun KlickCarouselPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val slides = listOf(
            Triple("电光黄主题卡片", "Hero 82% 视口宽 + 吸附滚动", KlickAccent.Yellow),
            Triple("薄荷绿工作区", "硬阴影安全区自动防裁切", KlickAccent.Mint),
            Triple("宝蓝分析视图", "支持宽高比与焦点进度", KlickAccent.Blue),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickCarousel(
                items = slides,
                style = KlickCarouselStyle.Hero,
                itemAspectRatio = 16f / 9f,
                indicatorAccent = KlickAccent.Yellow,
            ) { (title, subtitle, accent), info ->
                val bg = accent.resolve(KlickTheme.colors)
                KlickSurface(
                    modifier = Modifier.fillMaxSize(),
                    shape = KlickTheme.shapes.large,
                    backgroundColor = bg,
                    contentColor = KlickTheme.colors.contentColorFor(bg),
                    borderColor = KlickTheme.colors.borderColorFor(bg),
                    onClick = {},
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KlickIcon(
                                imageVector = KlickIcons.Layers,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                            KlickText(
                                text = "0${info.index + 1}",
                                style = KlickTextStyle.LabelLarge,
                                fontFeatureSettings = "tnum",
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            KlickText(text = title, style = KlickTextStyle.HeadlineMedium)
                            KlickText(text = subtitle, style = KlickTextStyle.BodyMedium)
                        }
                    }
                }
            }
        }
    }
}
