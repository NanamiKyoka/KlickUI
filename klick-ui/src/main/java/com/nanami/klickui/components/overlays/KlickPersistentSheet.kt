package com.nanami.klickui.components.overlays

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.klickHardShadowOverflow
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

internal fun clampKlickPersistentSheetHeightPx(
    heightPx: Float,
    peekHeightPx: Float,
    expandedHeightPx: Float,
): Float {
    val safePeek = peekHeightPx.coerceAtLeast(0f)
    val safeExpanded = expandedHeightPx.coerceAtLeast(safePeek)
    return heightPx.coerceIn(safePeek, safeExpanded)
}

internal fun calculateKlickPersistentSheetFraction(
    currentHeightPx: Float,
    peekHeightPx: Float,
    expandedHeightPx: Float,
): Float {
    val safePeek = peekHeightPx.coerceAtLeast(0f)
    val safeExpanded = expandedHeightPx.coerceAtLeast(safePeek)
    val span = safeExpanded - safePeek
    if (span <= 0.5f) return if (currentHeightPx >= safeExpanded) 1f else 0f
    return ((currentHeightPx - safePeek) / span).coerceIn(0f, 1f)
}

internal fun resolveKlickPersistentSheetTargetExpanded(
    currentExpanded: Boolean,
    fraction: Float,
    velocityY: Float,
    flingThresholdPxPerSec: Float = 600f,
    expandThreshold: Float = 0.35f,
    collapseThreshold: Float = 0.65f,
): Boolean {
    if (velocityY < -flingThresholdPxPerSec) return true
    if (velocityY > flingThresholdPxPerSec) return false
    val clamped = fraction.coerceIn(0f, 1f)
    return if (currentExpanded) clamped >= collapseThreshold else clamped >= expandThreshold
}

/**
 * 非模态底部常驻展开/收起面板。
 *
 * 不会渲染遮罩或拦截面板上方区域的触摸事件，背后主内容区可保持自由滑动与交互；
 * 支持通过拖拽手柄、顶部区域点击或内嵌滚动联动在折叠高度（[peekHeight]）与展开高度之间切换。
 *
 * @param expanded 控制面板处于展开态还是折叠态。
 * @param onExpandedChange 展开状态变化回调。
 * @param modifier 作用于面板外层的修饰符，通常在 [Box] 中配合 `Modifier.align(Alignment.BottomCenter)` 使用。
 * @param title 面板标题，在折叠态与展开态下均保持可见。
 * @param subtitle 面板副标题，在折叠态与展开态下均保持可见。
 * @param peekHeight 折叠态时的面板高度。
 * @param expandedHeight 展开态固定高度；为 [Dp.Unspecified] 时按内容自然高度展开并受 [maxHeight] 限制。
 * @param maxHeight 展开态最大允许高度。
 * @param maxWidth 面板在宽屏下的最大宽度限制。
 * @param showHandle 是否在面板顶部显示拖拽指示条。
 * @param showToggleIcon 是否在标题行右侧显示展开/收起旋转箭头。
 * @param windowInsets 底部安全区内边距，嵌入带滚动列表的预览盒时可传入 `WindowInsets(0)`。
 * @param peekContent 折叠态标题行右侧的扩展摘要内容。
 * @param footer 展开后展示在内容区底部的固定操作区。
 * @param content 面板展开后的主体内容区。
 */
@Composable
fun KlickPersistentSheet(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    peekHeight: Dp = 80.dp,
    expandedHeight: Dp = Dp.Unspecified,
    maxHeight: Dp = 420.dp,
    maxWidth: Dp = 520.dp,
    showHandle: Boolean = true,
    showToggleIcon: Boolean = true,
    windowInsets: WindowInsets = WindowInsets(0),
    peekContent: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

    val currentExpanded by rememberUpdatedState(expanded)
    val currentOnExpandedChange by rememberUpdatedState(onExpandedChange)

    val peekPx = with(density) { peekHeight.coerceAtLeast(48.dp).toPx() }
    val maxHeightPx = with(density) { maxHeight.coerceAtLeast(peekHeight).toPx() }
    val fixedExpandedPx = if (expandedHeight != Dp.Unspecified) {
        with(density) { expandedHeight.toPx() }.coerceIn(peekPx, maxHeightPx)
    } else {
        Float.NaN
    }

    var measuredExpandedPx by remember(peekPx, maxHeightPx, fixedExpandedPx) {
        mutableFloatStateOf(if (!fixedExpandedPx.isNaN()) fixedExpandedPx else peekPx)
    }
    var isDragging by remember { mutableStateOf(false) }
    val heightAnimatable = remember { Animatable(if (expanded) maxHeightPx else peekPx) }
    var hasInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(expanded, measuredExpandedPx, peekPx) {
        val target = if (expanded) measuredExpandedPx.coerceAtLeast(peekPx) else peekPx
        if (!hasInitialized) {
            heightAnimatable.snapTo(target)
            hasInitialized = true
        } else if (!isDragging) {
            heightAnimatable.animateTo(
                targetValue = target,
                animationSpec = if (expanded) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
            )
        }
    }

    fun settleSheet(velocityY: Float = 0f) {
        isDragging = false
        val targetExpandedPx = measuredExpandedPx.coerceAtLeast(peekPx)
        val fraction = calculateKlickPersistentSheetFraction(
            currentHeightPx = heightAnimatable.value,
            peekHeightPx = peekPx,
            expandedHeightPx = targetExpandedPx,
        )
        val nextExpanded = resolveKlickPersistentSheetTargetExpanded(
            currentExpanded = currentExpanded,
            fraction = fraction,
            velocityY = velocityY,
        )
        val targetPx = if (nextExpanded) targetExpandedPx else peekPx
        if (nextExpanded != currentExpanded) {
            currentOnExpandedChange(nextExpanded)
        }
        coroutineScope.launch {
            heightAnimatable.animateTo(
                targetValue = targetPx,
                animationSpec = if (nextExpanded) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
            )
        }
    }

    val nestedScrollConnection = remember(peekPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val expandedTarget = measuredExpandedPx.coerceAtLeast(peekPx)
                if (source != NestedScrollSource.UserInput || expandedTarget <= peekPx + 1f) {
                    return Offset.Zero
                }
                val deltaY = available.y
                if (deltaY < 0f && heightAnimatable.value < expandedTarget) {
                    isDragging = true
                    val next = clampKlickPersistentSheetHeightPx(
                        heightPx = heightAnimatable.value - deltaY,
                        peekHeightPx = peekPx,
                        expandedHeightPx = expandedTarget,
                    )
                    val used = heightAnimatable.value - next
                    coroutineScope.launch { heightAnimatable.snapTo(next) }
                    return Offset(0f, used)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val expandedTarget = measuredExpandedPx.coerceAtLeast(peekPx)
                if (source != NestedScrollSource.UserInput || expandedTarget <= peekPx + 1f) {
                    return Offset.Zero
                }
                val deltaY = available.y
                if (deltaY > 0f && heightAnimatable.value > peekPx) {
                    isDragging = true
                    val next = clampKlickPersistentSheetHeightPx(
                        heightPx = heightAnimatable.value - deltaY,
                        peekHeightPx = peekPx,
                        expandedHeightPx = expandedTarget,
                    )
                    val used = heightAnimatable.value - next
                    coroutineScope.launch { heightAnimatable.snapTo(next) }
                    return Offset(0f, used)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val expandedTarget = measuredExpandedPx.coerceAtLeast(peekPx)
                if (isDragging && heightAnimatable.value > peekPx && heightAnimatable.value < expandedTarget) {
                    settleSheet(velocityY = available.y)
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (isDragging) {
                    settleSheet(velocityY = available.y)
                }
                return Velocity.Zero
            }
        }
    }

    val headerDragModifier = Modifier.pointerInput(peekPx) {
        detectVerticalDragGestures(
            onDragStart = { isDragging = true },
            onDragEnd = { settleSheet() },
            onDragCancel = { settleSheet() },
            onVerticalDrag = { _, dragAmount ->
                val expandedTarget = measuredExpandedPx.coerceAtLeast(peekPx)
                val next = clampKlickPersistentSheetHeightPx(
                    heightPx = heightAnimatable.value - dragAmount,
                    peekHeightPx = peekPx,
                    expandedHeightPx = expandedTarget,
                )
                coroutineScope.launch { heightAnimatable.snapTo(next) }
            },
        )
    }

    val sheetShape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp,
    )
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(
            durationMillis = KlickMotion.ModalExitDurationMillis,
            easing = KlickMotion.StandardEasing,
        ),
        label = "klickPersistentSheetArrow",
    )

    val revealFraction = calculateKlickPersistentSheetFraction(
        currentHeightPx = heightAnimatable.value,
        peekHeightPx = peekPx,
        expandedHeightPx = measuredExpandedPx,
    )
    val bodyAlpha = (revealFraction * 1.4f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .widthIn(max = maxWidth)
            .fillMaxWidth()
            .clip(sheetShape)
            .nestedScroll(nestedScrollConnection),
    ) {
        Layout(
            content = {
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = sheetShape,
                    backgroundColor = colors.surfaceElevated,
                    borderColor = colors.outlineStrong,
                    shadowEnabled = false,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(windowInsets)
                            .padding(
                                start = spacing.gutterLg,
                                end = spacing.gutterLg,
                                top = spacing.gutterMd,
                                bottom = spacing.gutterLg,
                            ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(headerDragModifier)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Button,
                                    onClick = { onExpandedChange(!expanded) },
                                ),
                        ) {
                            if (showHandle) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .size(width = 40.dp, height = 4.dp)
                                        .clip(CircleShape)
                                        .background(colors.outline),
                                )
                                Spacer(modifier = Modifier.height(spacing.gutterSm))
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                            ) {
                                if (!title.isNullOrBlank() || !subtitle.isNullOrBlank()) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        if (!title.isNullOrBlank()) {
                                            KlickText(
                                                text = title,
                                                style = KlickTextStyle.TitleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        if (!subtitle.isNullOrBlank()) {
                                            KlickText(
                                                text = subtitle,
                                                style = KlickTextStyle.LabelSmall,
                                                muted = true,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }

                                if (peekContent != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                                        content = peekContent,
                                    )
                                }

                                if (showToggleIcon) {
                                    KlickIcon(
                                        imageVector = KlickIcons.KeyboardArrowDown,
                                        contentDescription = stringResource(
                                            if (expanded) R.string.klick_collapse else R.string.klick_expand,
                                        ),
                                        tint = colors.onSurface,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .graphicsLayer { rotationZ = arrowRotation },
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .klickHardShadowOverflow(elevation.shadowOffset)
                                .graphicsLayer { alpha = bodyAlpha }
                                .absolutePadding(
                                    right = elevation.shadowOffset,
                                    bottom = elevation.shadowOffset,
                                ),
                        ) {
                            Spacer(modifier = Modifier.height(spacing.gutterMd))
                            KlickDivider(thickness = 1.dp, color = colors.divider)
                            Spacer(modifier = Modifier.height(spacing.gutterMd))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false),
                                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                content = content,
                            )
                            if (footer != null) {
                                Spacer(modifier = Modifier.height(spacing.gutterLg))
                                footer()
                            }
                        }
                    }
                }
            },
        ) { measurables, constraints ->
            val maxAllowed = maxHeightPx.roundToInt().coerceAtLeast(peekPx.roundToInt())
            val childConstraints = if (!fixedExpandedPx.isNaN()) {
                val fixedPx = fixedExpandedPx.roundToInt()
                constraints.copy(minHeight = fixedPx, maxHeight = fixedPx)
            } else {
                constraints.copy(
                    minHeight = peekPx.roundToInt(),
                    maxHeight = if (constraints.hasBoundedHeight) {
                        minOf(constraints.maxHeight, maxAllowed)
                    } else {
                        maxAllowed
                    },
                )
            }

            val placeables = measurables.map { it.measure(childConstraints) }
            val fullHeight = (placeables.maxOfOrNull { it.height } ?: peekPx.roundToInt())
                .coerceAtLeast(peekPx.roundToInt())
            if (measuredExpandedPx != fullHeight.toFloat()) {
                measuredExpandedPx = fullHeight.toFloat()
            }

            val visibleHeight = clampKlickPersistentSheetHeightPx(
                heightPx = heightAnimatable.value,
                peekHeightPx = peekPx,
                expandedHeightPx = fullHeight.toFloat(),
            ).roundToInt()
            val layoutWidth = placeables.maxOfOrNull { it.width } ?: constraints.minWidth

            layout(layoutWidth, visibleHeight) {
                placeables.forEach { it.placeRelative(0, 0) }
            }
        }
    }
}

@Preview(name = "KlickPersistentSheet Narrow Light", showBackground = true, widthDp = 380, heightDp = 420)
@Composable
private fun KlickPersistentSheetNarrowLightPreview() {
    KlickPersistentSheetPreviewContent(darkTheme = false, expanded = false)
}

@Preview(
    name = "KlickPersistentSheet Narrow Expanded Dark",
    showBackground = true,
    widthDp = 380,
    heightDp = 420,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickPersistentSheetNarrowExpandedDarkPreview() {
    KlickPersistentSheetPreviewContent(darkTheme = true, expanded = true)
}

@Preview(name = "KlickPersistentSheet Tablet Light", showBackground = true, widthDp = 840, heightDp = 480)
@Composable
private fun KlickPersistentSheetTabletLightPreview() {
    KlickPersistentSheetPreviewContent(darkTheme = false, expanded = true)
}

@Preview(
    name = "KlickPersistentSheet Tablet Dark",
    showBackground = true,
    widthDp = 840,
    heightDp = 480,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickPersistentSheetTabletDarkPreview() {
    KlickPersistentSheetPreviewContent(darkTheme = true, expanded = false)
}

@Composable
private fun KlickPersistentSheetPreviewContent(
    darkTheme: Boolean,
    expanded: Boolean,
) {
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(KlickTheme.colors.canvas),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items((1..6).toList()) { index ->
                    KlickListItem(
                        headline = "主阅读内容条目 #$index",
                        supportingText = "常驻面板不遮挡背后列表的滑动与点击",
                        onClick = {},
                    )
                }
            }
            KlickPersistentSheet(
                expanded = expanded,
                onExpandedChange = {},
                title = "阅读进度与批注",
                subtitle = "非模态常驻底栏 · 向上拖拽展开",
                modifier = Modifier.align(Alignment.BottomCenter),
                peekContent = {
                    KlickStatusBadge(text = "42%", accent = KlickAccent.Yellow)
                },
                footer = {
                    KlickButton(
                        text = "添加书签",
                        variant = KlickButtonVariant.Primary,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {},
                    )
                },
            ) {
                KlickText(
                    text = "已同步至第 18 章，背后页面仍可正常上下滚动阅读。",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
        }
    }
}
