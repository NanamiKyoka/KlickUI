package com.nanami.klickui.components.foundation

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

enum class KlickTwoPanelLayoutMode {
    SingleColumn,
    TwoColumn,
}

internal fun resolveKlickTwoPanelLayoutMode(
    availableWidth: Dp,
    breakpoint: Dp = 600.dp,
): KlickTwoPanelLayoutMode {
    val safeBreakpoint = breakpoint.coerceAtLeast(0.dp)
    return if (availableWidth >= safeBreakpoint) {
        KlickTwoPanelLayoutMode.TwoColumn
    } else {
        KlickTwoPanelLayoutMode.SingleColumn
    }
}

internal fun resolveKlickTwoPanelWeights(primaryWeight: Float): Pair<Float, Float> {
    val clamped = primaryWeight.coerceIn(0.15f, 0.85f)
    return clamped to (1f - clamped)
}

/**
 * 自适应双栏/单栏响应式布局容器。
 *
 * 当容器可用宽度达到 [breakpoint] 时自动切换为左右双栏布局；窄屏下则回退为上下单栏排列。
 *
 * @param primaryContent 主面板内容（宽屏位于起始侧，窄屏位于上方）。
 * @param secondaryContent 次面板内容（宽屏位于末尾侧，窄屏位于下方）。
 * @param modifier 作用于外层容器的修饰符。
 * @param breakpoint 触发双栏切换的最小宽度阈值。
 * @param primaryWeight 宽屏双栏模式下主面板的宽度权重（限制在 `0.15f..0.85f`）。
 * @param horizontalSpacing 宽屏双栏模式下的水平间距。
 * @param verticalSpacing 窄屏单栏模式下的垂直间距。
 * @param showDivider 是否在两栏之间插入 [KlickDivider]。
 * @param matchPanelHeight 宽屏双栏模式下是否强制两栏等高。
 */
@Composable
fun KlickTwoPanelBox(
    primaryContent: @Composable () -> Unit,
    secondaryContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    breakpoint: Dp = 600.dp,
    primaryWeight: Float = 0.5f,
    horizontalSpacing: Dp = KlickTheme.spacing.gutterLg,
    verticalSpacing: Dp = KlickTheme.spacing.gutterMd,
    showDivider: Boolean = false,
    matchPanelHeight: Boolean = false,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val layoutMode = resolveKlickTwoPanelLayoutMode(
            availableWidth = maxWidth,
            breakpoint = breakpoint,
        )
        when (layoutMode) {
            KlickTwoPanelLayoutMode.TwoColumn -> {
                val (firstWeight, secondWeight) = resolveKlickTwoPanelWeights(primaryWeight)
                val rowModifier = Modifier
                    .fillMaxWidth()
                    .then(if (matchPanelHeight || showDivider) Modifier.height(IntrinsicSize.Min) else Modifier)

                Row(
                    modifier = rowModifier,
                    horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(firstWeight)
                            .then(if (matchPanelHeight) Modifier.fillMaxHeight() else Modifier),
                    ) {
                        primaryContent()
                    }
                    if (showDivider) {
                        KlickDivider(
                            orientation = KlickDividerOrientation.Vertical,
                            modifier = Modifier.heightIn(min = 24.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(secondWeight)
                            .then(if (matchPanelHeight) Modifier.fillMaxHeight() else Modifier),
                    ) {
                        secondaryContent()
                    }
                }
            }

            KlickTwoPanelLayoutMode.SingleColumn -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(verticalSpacing),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        primaryContent()
                    }
                    if (showDivider) {
                        KlickDivider(orientation = KlickDividerOrientation.Horizontal)
                    }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        secondaryContent()
                    }
                }
            }
        }
    }
}

@Preview(name = "KlickTwoPanelBox Narrow Light", showBackground = true, widthDp = 380)
@Composable
private fun KlickTwoPanelBoxNarrowLightPreview() {
    KlickTwoPanelBoxPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickTwoPanelBox Narrow Dark",
    showBackground = true,
    widthDp = 380,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickTwoPanelBoxNarrowDarkPreview() {
    KlickTwoPanelBoxPreviewContent(darkTheme = true)
}

@Preview(name = "KlickTwoPanelBox Tablet Light", showBackground = true, widthDp = 840)
@Composable
private fun KlickTwoPanelBoxTabletLightPreview() {
    KlickTwoPanelBoxPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickTwoPanelBox Tablet Dark",
    showBackground = true,
    widthDp = 840,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickTwoPanelBoxTabletDarkPreview() {
    KlickTwoPanelBoxPreviewContent(darkTheme = true)
}

@Composable
private fun KlickTwoPanelBoxPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickTwoPanelBox(
                primaryWeight = 0.45f,
                matchPanelHeight = true,
                primaryContent = {
                    KlickSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(),
                        backgroundColor = KlickTheme.colors.accents.yellow,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            KlickText(text = "主面板 (Primary)", style = KlickTextStyle.TitleMedium)
                            KlickText(
                                text = "宽屏呈左右双栏，窄屏自动回退为上下单栏。",
                                style = KlickTextStyle.BodyMedium,
                            )
                        }
                    }
                },
                secondaryContent = {
                    KlickSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            KlickStatusBadge(text = "DETAIL", accent = KlickAccent.Mint)
                            KlickText(text = "次面板 (Secondary)", style = KlickTextStyle.TitleMedium)
                            KlickText(
                                text = "支持 primaryWeight 比例分配、可选分割线与等高对齐。",
                                style = KlickTextStyle.BodyMedium,
                                muted = true,
                            )
                        }
                    }
                },
            )
        }
    }
}
