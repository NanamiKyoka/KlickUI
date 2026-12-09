package com.nanami.klickui.components.lists

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.display.KlickLoadingIndicator
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.klickHardShadowOverflow
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.launch

private const val KlickPullDragMultiplier = 0.55f

internal fun calculateKlickPullOffset(
    rawPullPx: Float,
    thresholdPx: Float,
    maxPullPx: Float,
): Float {
    if (rawPullPx <= 0f || maxPullPx <= 0f) return 0f
    val safeThreshold = thresholdPx.coerceIn(1f, maxPullPx)
    val damped = rawPullPx * KlickPullDragMultiplier
    if (damped <= safeThreshold) return damped
    val extra = damped - safeThreshold
    val maxExtra = (maxPullPx - safeThreshold).coerceAtLeast(0f)
    if (maxExtra <= 0f) return safeThreshold
    return safeThreshold + maxExtra * (extra / (extra + maxExtra))
}

internal fun resolveKlickPullProgress(
    pullOffsetPx: Float,
    thresholdPx: Float,
): Float {
    if (thresholdPx <= 0f) return 0f
    return (pullOffsetPx / thresholdPx).coerceIn(0f, 1f)
}

internal fun shouldTriggerKlickPullRefresh(
    pullOffsetPx: Float,
    thresholdPx: Float,
    enabled: Boolean,
    isRefreshing: Boolean,
): Boolean = enabled && !isRefreshing && thresholdPx > 0f && pullOffsetPx >= thresholdPx

/**
 * 下拉刷新容器组件。
 *
 * 通过嵌套滚动拦截顶部的下拉过冲手势，并在顶部显示与 [KlickLoadingIndicator] 风格一致的
 * Soft Neo-Brutalist 悬浮指示器。支持与垂直可滚动容器（如 `LazyColumn`、`LazyVerticalGrid`）配合使用。
 *
 * @param isRefreshing 当前是否处于刷新中状态。为 `true` 时指示器保持悬停并持续旋转。
 * @param onRefresh 当下拉距离达到 [refreshThreshold] 且松手时触发的刷新回调。
 * @param modifier 作用于外层容器的修饰符。
 * @param enabled 是否启用下拉刷新手势。为 `false` 时不响应下拉手势。
 * @param accent 刷新指示器的强调色。
 * @param refreshThreshold 触发刷新所需的下拉阈值距离。
 * @param maxPullDistance 下拉阻尼的最大视觉偏移距离。
 * @param indicatorOffset 刷新状态下指示器距离容器顶部的悬停间距。
 * @param content 内部可垂直滚动的内容区域。
 */
@Composable
fun KlickPullRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: KlickAccent = KlickAccent.Primary,
    refreshThreshold: Dp = 76.dp,
    maxPullDistance: Dp = 128.dp,
    indicatorOffset: Dp = 12.dp,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val elevation = KlickTheme.elevation

    val thresholdPx = with(density) { refreshThreshold.toPx().coerceAtLeast(1f) }
    val maxPullPx = with(density) { maxPullDistance.toPx().coerceAtLeast(thresholdPx) }
    val indicatorTopPaddingPx = with(density) { indicatorOffset.toPx().coerceAtLeast(0f) }
    val indicatorSize = 40.dp
    val indicatorOuterPx = with(density) { (indicatorSize + elevation.shadowOffset).toPx() }

    val latestEnabled by rememberUpdatedState(enabled)
    val latestIsRefreshing by rememberUpdatedState(isRefreshing)
    val latestOnRefresh by rememberUpdatedState(onRefresh)

    var rawPullPx by remember { mutableFloatStateOf(0f) }
    val pullOffset = remember { Animatable(if (isRefreshing) thresholdPx else 0f) }

    LaunchedEffect(isRefreshing, thresholdPx) {
        if (isRefreshing) {
            pullOffset.animateTo(
                targetValue = thresholdPx,
                animationSpec = KlickMotion.navPillSlideSpec(),
            )
        } else {
            rawPullPx = 0f
            pullOffset.animateTo(
                targetValue = 0f,
                animationSpec = KlickMotion.surfaceExitSpec(),
            )
        }
    }

    LaunchedEffect(enabled) {
        if (!enabled && !isRefreshing) {
            rawPullPx = 0f
            pullOffset.animateTo(
                targetValue = 0f,
                animationSpec = KlickMotion.surfaceExitSpec(),
            )
        }
    }

    val nestedScrollConnection = remember(thresholdPx, maxPullPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!latestEnabled || latestIsRefreshing) return Offset.Zero
                if (source == NestedScrollSource.UserInput && available.y < 0f && rawPullPx > 0f) {
                    val previousRaw = rawPullPx
                    val nextRaw = (previousRaw + available.y).coerceAtLeast(0f)
                    rawPullPx = nextRaw
                    val nextOffset = calculateKlickPullOffset(nextRaw, thresholdPx, maxPullPx)
                    scope.launch { pullOffset.snapTo(nextOffset) }
                    return Offset(0f, nextRaw - previousRaw)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (!latestEnabled || latestIsRefreshing) return Offset.Zero
                if (source == NestedScrollSource.UserInput && available.y > 0f) {
                    val maxRawPx = maxPullPx * 4f
                    val previousRaw = rawPullPx
                    val nextRaw = (previousRaw + available.y).coerceIn(0f, maxRawPx)
                    rawPullPx = nextRaw
                    val nextOffset = calculateKlickPullOffset(nextRaw, thresholdPx, maxPullPx)
                    scope.launch { pullOffset.snapTo(nextOffset) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!latestEnabled || latestIsRefreshing) return Velocity.Zero
                val currentOffset = calculateKlickPullOffset(rawPullPx, thresholdPx, maxPullPx)
                val shouldTrigger = shouldTriggerKlickPullRefresh(
                    pullOffsetPx = currentOffset,
                    thresholdPx = thresholdPx,
                    enabled = latestEnabled,
                    isRefreshing = latestIsRefreshing,
                )
                rawPullPx = 0f
                if (shouldTrigger) {
                    latestOnRefresh()
                    scope.launch {
                        pullOffset.animateTo(
                            targetValue = thresholdPx,
                            animationSpec = KlickMotion.navPillSlideSpec(),
                        )
                        if (!latestIsRefreshing) {
                            pullOffset.animateTo(
                                targetValue = 0f,
                                animationSpec = KlickMotion.surfaceExitSpec(),
                            )
                        }
                    }
                } else if (pullOffset.value > 0f) {
                    scope.launch {
                        pullOffset.animateTo(
                            targetValue = 0f,
                            animationSpec = KlickMotion.surfaceExitSpec(),
                        )
                    }
                }
                return Velocity.Zero
            }
        }
    }

    val currentOffsetPx = pullOffset.value
    val progress = resolveKlickPullProgress(currentOffsetPx, thresholdPx)
    val isReady = progress >= 1f || isRefreshing
    val indicatorScale by animateFloatAsState(
        targetValue = if (isReady) 1.06f else (0.85f + 0.15f * progress),
        animationSpec = KlickMotion.pressReleaseSpec(),
        label = "klickPullRefreshScale",
    )
    val progressRatio = (currentOffsetPx / thresholdPx).coerceIn(0f, 1.35f)
    val translationY = -indicatorOuterPx + (indicatorTopPaddingPx + indicatorOuterPx) * progressRatio
    val indicatorAlpha = if (isRefreshing) 1f else (progress * 2.2f).coerceIn(0f, 1f)
    val isIndicatorVisible = isRefreshing || currentOffsetPx > 0.5f

    Box(
        modifier = modifier
            .clipToBounds()
            .nestedScroll(nestedScrollConnection),
    ) {
        content()

        if (isIndicatorVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .klickHardShadowOverflow(elevation.shadowOffset)
                    .graphicsLayer {
                        val bodySize = (size.width - elevation.shadowOffset.toPx()).coerceAtLeast(0f)
                        val pivotX = if (size.width > 0f) (bodySize * 0.5f) / size.width else 0.5f
                        val pivotY = if (size.height > 0f) (bodySize * 0.5f) / size.height else 0.5f
                        transformOrigin = TransformOrigin(pivotX, pivotY)
                        this.translationY = translationY
                        this.alpha = indicatorAlpha
                        scaleX = indicatorScale
                        scaleY = indicatorScale
                    }
                    .absolutePadding(
                        right = elevation.shadowOffset,
                        bottom = elevation.shadowOffset,
                    ),
            ) {
                KlickPullRefreshIndicator(
                    isRefreshing = isRefreshing,
                    progress = progress,
                    accent = accent,
                )
            }
        }
    }
}

@Composable
internal fun KlickPullRefreshIndicator(
    isRefreshing: Boolean,
    progress: Float,
    accent: KlickAccent,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    val colors = KlickTheme.colors
    val indicatorColor = accent.resolve(colors)
    val borderWidth = KlickTheme.elevation.borderWidth
    val refreshingLabel = stringResource(R.string.klick_refreshing)
    val pullLabel = stringResource(R.string.klick_pull_to_refresh)

    KlickSurface(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = if (isRefreshing) refreshingLabel else pullLabel
                if (isRefreshing) {
                    liveRegion = LiveRegionMode.Polite
                }
            },
        shape = CircleShape,
        backgroundColor = colors.surfaceElevated,
        contentColor = colors.onSurface,
        borderColor = colors.outlineStrong,
        shadowEnabled = progress > 0.2f || isRefreshing,
        contentPadding = PaddingValues(0.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = isRefreshing,
            transitionSpec = {
                fadeIn(KlickMotion.stateSwitchSpec()) togetherWith fadeOut(KlickMotion.stateSwitchSpec())
            },
            label = "klickPullIndicatorState",
        ) { refreshing ->
            if (refreshing) {
                KlickLoadingIndicator(
                    size = 24.dp,
                    strokeWidth = 3.dp,
                    accent = accent,
                    color = indicatorColor,
                    trackColor = colors.surface,
                    borderColor = colors.outline,
                )
            } else {
                val clamped = progress.coerceIn(0f, 1f)
                Canvas(modifier = Modifier.size(24.dp)) {
                    val strokePx = 3.dp.toPx()
                    val borderPx = borderWidth.toPx().coerceAtMost(strokePx * 0.75f)
                    val inset = strokePx / 2f + borderPx
                    val arcDiameter = (this.size.minDimension - inset * 2f).coerceAtLeast(1f)
                    val topLeft = Offset(
                        (this.size.width - arcDiameter) / 2f,
                        (this.size.height - arcDiameter) / 2f,
                    )
                    val arcSize = Size(arcDiameter, arcDiameter)

                    drawArc(
                        color = colors.outline,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx + borderPx * 2f),
                    )
                    drawArc(
                        color = colors.surface,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx),
                    )
                    drawArc(
                        color = indicatorColor,
                        startAngle = -90f + clamped * 200f,
                        sweepAngle = 24f + 256f * clamped,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Butt),
                    )
                }
            }
        }
    }
}

@Preview(name = "KlickPullRefresh Light", showBackground = true)
@Composable
private fun KlickPullRefreshLightPreview() {
    KlickPullRefreshPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickPullRefresh Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickPullRefreshDarkPreview() {
    KlickPullRefreshPreviewContent(darkTheme = true)
}

@Composable
private fun KlickPullRefreshPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickPullRefresh(
                isRefreshing = true,
                onRefresh = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 60.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items((1..3).toList()) { idx ->
                        KlickListItem(
                            headline = "刷新预览项 #$idx",
                            supportingText = "顶部悬浮指示器复用 KlickLoadingIndicator 机械风视觉",
                        )
                    }
                }
            }
        }
    }
}
