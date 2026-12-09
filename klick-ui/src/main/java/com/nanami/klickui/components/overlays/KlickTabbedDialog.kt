package com.nanami.klickui.components.overlays

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.klickHardShadowOverflow
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.components.navigation.KlickTabRow
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.flow.distinctUntilChanged

internal fun resolveKlickTabbedDialogPageIndex(
    selectedIndex: Int,
    tabCount: Int,
): Int {
    if (tabCount <= 0) return 0
    return selectedIndex.coerceIn(0, tabCount - 1)
}

/**
 * 内置 [KlickTabRow] 与 [HorizontalPager] 的多页签弹窗容器，默认结合 [KlickAdaptiveSheet] 自动适配窄屏与平板。
 *
 * 适用于筛选面板、阅读器显示设置、批量导出选项等多分类配置场景；支持点击页签与左右滑动双向同步。
 *
 * @param visible 控制弹窗显示与隐藏。
 * @param onDismissRequest 关闭弹窗回调。
 * @param title 弹窗标题。
 * @param tabs 页签标题列表；为空时不显示内容。
 * @param selectedTabIndex 当前受控选中的页签索引。
 * @param onTabSelected 页签切换回调（点击页签或滑动翻页时触发）。
 * @param modifier 作用于面板容器的修饰符。
 * @param subtitle 弹窗副标题，可为空。
 * @param accent 页签指示条与确认按钮的强调色。
 * @param pagerHeight 分页区固定高度；传入 [Dp.Unspecified] 时随当前页自适应。
 * @param userScrollEnabled 是否允许横向手势滑动切换页签。
 * @param showCloseButton 是否显示关闭按钮。
 * @param dismissOnClickOutside 点击外部遮罩是否关闭。
 * @param adaptiveBreakpoint 窄屏底部抽屉与宽屏居中弹窗的切换宽度阈值。
 * @param presentationOverride 可选的强制弹窗形态覆盖。
 * @param actions 底部确认/取消按钮配置；与 [footer] 均为 `null` 时隐藏底部按钮栏。
 * @param dialogMaxWidth 宽屏居中弹窗模式下的最大宽度。
 * @param dialogMaxHeight 宽屏居中弹窗模式下的最大高度。
 * @param footer 自定义底部操作栏。
 * @param pageContent 按页签索引渲染的页面内容。
 */
@Composable
fun KlickTabbedDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    pagerHeight: Dp = 260.dp,
    userScrollEnabled: Boolean = true,
    showCloseButton: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    adaptiveBreakpoint: Dp = 600.dp,
    presentationOverride: KlickAdaptiveSheetPresentation? = null,
    actions: KlickDialogActions? = null,
    dialogMaxWidth: Dp = 480.dp,
    dialogMaxHeight: Dp = 620.dp,
    footer: (@Composable RowScope.() -> Unit)? = null,
    pageContent: @Composable (page: Int) -> Unit,
) {
    if (tabs.isEmpty()) return

    KlickAdaptiveSheet(
        visible = visible,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        actions = actions?.let {
            if (it.confirmAccent == KlickAccent.Primary && accent != KlickAccent.Primary) {
                it.copy(confirmAccent = accent)
            } else {
                it
            }
        },
        showCloseButton = showCloseButton,
        dismissOnClickOutside = dismissOnClickOutside,
        breakpoint = adaptiveBreakpoint,
        presentationOverride = presentationOverride,
        scrollableContent = false,
        dialogMaxWidth = dialogMaxWidth,
        dialogMaxHeight = dialogMaxHeight,
        footer = footer,
    ) {
        KlickTabbedDialogBody(
            tabs = tabs,
            selectedTabIndex = selectedTabIndex,
            onTabSelected = onTabSelected,
            accent = accent,
            pagerHeight = pagerHeight,
            userScrollEnabled = userScrollEnabled,
            pageContent = pageContent,
        )
    }
}

@Composable
internal fun KlickTabbedDialogContent(
    title: String,
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    pagerHeight: Dp = 220.dp,
    userScrollEnabled: Boolean = true,
    showCloseButton: Boolean = true,
    adaptiveBreakpoint: Dp = 600.dp,
    presentationOverride: KlickAdaptiveSheetPresentation? = null,
    actions: KlickDialogActions? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    pageContent: @Composable (page: Int) -> Unit,
) {
    if (tabs.isEmpty()) return

    KlickAdaptiveSheetContent(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        actions = actions?.let {
            if (it.confirmAccent == KlickAccent.Primary && accent != KlickAccent.Primary) {
                it.copy(confirmAccent = accent)
            } else {
                it
            }
        },
        showCloseButton = showCloseButton,
        breakpoint = adaptiveBreakpoint,
        presentationOverride = presentationOverride,
        scrollableContent = false,
        footer = footer,
    ) {
        KlickTabbedDialogBody(
            tabs = tabs,
            selectedTabIndex = selectedTabIndex,
            onTabSelected = onTabSelected,
            accent = accent,
            pagerHeight = pagerHeight,
            userScrollEnabled = userScrollEnabled,
            pageContent = pageContent,
        )
    }
}

@Composable
private fun KlickTabbedDialogBody(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    accent: KlickAccent,
    pagerHeight: Dp,
    userScrollEnabled: Boolean,
    pageContent: @Composable (page: Int) -> Unit,
) {
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val resolvedIndex = resolveKlickTabbedDialogPageIndex(selectedTabIndex, tabs.size)
    val currentSelectedIndex by rememberUpdatedState(resolvedIndex)
    val currentOnTabSelected by rememberUpdatedState(onTabSelected)
    val pagerState = rememberPagerState(
        initialPage = resolvedIndex,
        pageCount = { tabs.size },
    )

    LaunchedEffect(resolvedIndex) {
        if (pagerState.currentPage != resolvedIndex) {
            pagerState.animateScrollToPage(
                page = resolvedIndex,
                animationSpec = KlickMotion.tabSwitchSpec(),
            )
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                if (!pagerState.isScrollInProgress && settled != currentSelectedIndex) {
                    currentOnTabSelected(settled)
                }
            }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        KlickTabRow(
            tabs = tabs,
            selectedIndex = resolvedIndex,
            onSelect = onTabSelected,
            accent = accent,
        )
        Spacer(modifier = Modifier.height(spacing.gutterMd))
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = userScrollEnabled,
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (pagerHeight != Dp.Unspecified) Modifier.height(pagerHeight) else Modifier)
                .klickHardShadowOverflow(elevation.shadowOffset),
        ) { page ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (pagerHeight != Dp.Unspecified) Modifier.fillMaxHeight() else Modifier)
                    .verticalScroll(rememberScrollState())
                    .absolutePadding(
                        right = elevation.shadowOffset,
                        bottom = elevation.shadowOffset,
                    ),
            ) {
                pageContent(page)
            }
        }
    }
}

@Preview(name = "KlickTabbedDialog Narrow Light", showBackground = true, widthDp = 380)
@Composable
private fun KlickTabbedDialogNarrowLightPreview() {
    KlickTabbedDialogPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickTabbedDialog Narrow Dark",
    showBackground = true,
    widthDp = 380,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickTabbedDialogNarrowDarkPreview() {
    KlickTabbedDialogPreviewContent(darkTheme = true)
}

@Preview(name = "KlickTabbedDialog Tablet Light", showBackground = true, widthDp = 840)
@Composable
private fun KlickTabbedDialogTabletLightPreview() {
    KlickTabbedDialogPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickTabbedDialog Tablet Dark",
    showBackground = true,
    widthDp = 840,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickTabbedDialogTabletDarkPreview() {
    KlickTabbedDialogPreviewContent(darkTheme = true)
}

@Composable
private fun KlickTabbedDialogPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            KlickTabbedDialogContent(
                title = "阅读与筛选设置",
                subtitle = "支持点击页签与横向滑动切换",
                tabs = listOf("显示", "筛选", "排序"),
                selectedTabIndex = 0,
                onTabSelected = {},
                onDismissRequest = {},
                actions = KlickDialogActions(confirmText = "应用"),
                pagerHeight = 160.dp,
                accent = KlickAccent.Mint,
            ) { page ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    when (page) {
                        0 -> {
                            KlickListItem(
                                headline = "双页跨页拼接",
                                supportingText = "宽屏模式下优先开启",
                                onClick = {},
                            )
                            KlickListItem(
                                headline = "硬件加速渲染",
                                supportingText = "平滑缩放与翻页动效",
                                onClick = {},
                            )
                        }

                        1 -> {
                            KlickText(
                                text = "按标签、完结状态与本地缓存筛选作品。",
                                style = KlickTextStyle.BodyMedium,
                                muted = true,
                            )
                        }

                        else -> {
                            KlickText(
                                text = "支持按最近阅读、更新日期与标题排序。",
                                style = KlickTextStyle.BodyMedium,
                                muted = true,
                            )
                        }
                    }
                }
            }
        }
    }
}
