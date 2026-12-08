package com.nanami.klickui.sample.demos

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.KlickAlertDialog
import com.nanami.klickui.components.KlickAlertDialogContent
import com.nanami.klickui.components.KlickBottomBarItem
import com.nanami.klickui.components.KlickBottomDrawer
import com.nanami.klickui.components.KlickBottomDrawerContent
import com.nanami.klickui.components.KlickButton
import com.nanami.klickui.components.KlickButtonVariant
import com.nanami.klickui.components.KlickFloatingActionButton
import com.nanami.klickui.components.KlickFloatingBottomBar
import com.nanami.klickui.components.KlickIconButton
import com.nanami.klickui.components.KlickListItem
import com.nanami.klickui.components.KlickModalDialog
import com.nanami.klickui.components.KlickModalDialogContent
import com.nanami.klickui.components.KlickNavRailItem
import com.nanami.klickui.components.KlickNavigationRail
import com.nanami.klickui.components.KlickScaffold
import com.nanami.klickui.components.KlickSearchBar
import com.nanami.klickui.components.KlickSearchSuggestion
import com.nanami.klickui.components.KlickSurface
import com.nanami.klickui.components.KlickSwitch
import com.nanami.klickui.components.KlickTabRow
import com.nanami.klickui.components.KlickText
import com.nanami.klickui.components.KlickTextField
import com.nanami.klickui.components.KlickTextStyle
import com.nanami.klickui.components.KlickToastBanner
import com.nanami.klickui.components.KlickToastTone
import com.nanami.klickui.components.KlickTopBar
import com.nanami.klickui.components.rememberKlickToastHostState
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.launch

@Composable
fun NavigationDemo(
    dockVisible: Boolean,
    onToggleDockVisible: () -> Unit,
    onShowToast: (String, KlickToastTone) -> Unit,
) {
    val spacing = KlickTheme.spacing
    var query by remember { mutableStateOf("Dropdown") }
    var previewTab by remember { mutableIntStateOf(0) }
    var railIndex by remember { mutableIntStateOf(0) }
    var pageTabIndex by remember { mutableIntStateOf(0) }
    var showSuggestions by remember { mutableStateOf(true) }
    var scaffoldTab by remember { mutableIntStateOf(0) }
    val scaffoldToastState = rememberKlickToastHostState()
    val scaffoldScope = rememberCoroutineScope()

    val allSuggestions = remember {
        listOf(
            KlickSearchSuggestion("KlickDropdown", "Composite", KlickIcons.KeyboardArrowDown),
            KlickSearchSuggestion("KlickSegmentedControl", "Composite", KlickIcons.Tune),
            KlickSearchSuggestion("KlickStepperInput", "Composite", KlickIcons.Add),
            KlickSearchSuggestion("KlickFloatingBottomBar", "Navigation", KlickIcons.Widgets),
        )
    }
    val filteredSuggestions = remember(query) {
        if (query.isBlank()) {
            emptyList()
        } else {
            allSuggestions.filter { it.title.contains(query.trim(), ignoreCase = true) }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickScaffold 页面骨架（内嵌实时预览）",
            subtitle = "统一 canvas 背景 · 安全区 insets · 托管 topBar / bottomBar / FAB / ToastHost 与底部避让",
        ) {
            KlickSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                shape = KlickTheme.shapes.large,
            ) {
                KlickScaffold(
                    contentWindowInsets = WindowInsets(0),
                    topBar = {
                        KlickTopBar(
                            title = "KlickScaffold",
                            actions = {
                                KlickIconButton(
                                    icon = KlickIcons.MoreVert,
                                    contentDescription = "更多",
                                    onClick = {
                                        scaffoldScope.launch {
                                            scaffoldToastState.showToast(
                                                message = "顶栏触发骨架内 Toast",
                                                tone = KlickToastTone.Default,
                                            )
                                        }
                                    },
                                )
                            },
                        )
                    },
                    bottomBar = {
                        KlickFloatingBottomBar(
                            items = listOf(
                                KlickBottomBarItem("目录", KlickIcons.Widgets),
                                KlickBottomBarItem("文件", KlickIcons.GridView),
                                KlickBottomBarItem("收藏", KlickIcons.Bookmark),
                            ),
                            selectedIndex = scaffoldTab,
                            onSelect = { scaffoldTab = it },
                        )
                    },
                    floatingActionButton = {
                        KlickFloatingActionButton(
                            icon = KlickIcons.Add,
                            contentDescription = "新建",
                            accent = KlickAccent.Yellow,
                            onClick = {
                                scaffoldScope.launch {
                                    scaffoldToastState.showToast(
                                        message = "FAB 已自动避让悬浮底栏",
                                        tone = KlickToastTone.Success,
                                    )
                                }
                            },
                        )
                    },
                    toastHostState = scaffoldToastState,
                ) { innerPadding ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = spacing.pageMargin,
                            top = innerPadding.calculateTopPadding() + spacing.gutterXs,
                            end = spacing.pageMargin,
                            bottom = innerPadding.calculateBottomPadding(),
                        ),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        items((1..6).toList()) { idx ->
                            KlickListItem(
                                headline = "骨架列表项 #$idx (Tab ${scaffoldTab + 1})",
                                supportingText = "底部内边距已自动为悬浮底栏留出避让空间",
                                onClick = {
                                    onShowToast("点击骨架内第 $idx 项", KlickToastTone.Default)
                                },
                            )
                        }
                    }
                }
            }
        }

        DemoSection(
            title = "KlickTopBar 双布局",
            subtitle = "首页大标题 (22sp Bold) vs 二级详情页返回 + 居中标题",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(spacing.gutterMd),
                ) {
                    KlickTopBar(
                        title = "KlickUI",
                        actions = {
                            KlickIconButton(
                                icon = KlickIcons.Layers,
                                contentDescription = "视图",
                                onClick = { onShowToast("首页顶栏操作", KlickToastTone.Default) },
                            )
                        },
                    )
                }
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(spacing.gutterMd),
                ) {
                    KlickTopBar(
                        title = "二级组件页（多按钮）",
                        onNavigateBack = { onShowToast("点击返回", KlickToastTone.Default) },
                        actions = {
                            KlickIconButton(
                                icon = KlickIcons.Bookmark,
                                contentDescription = "收藏",
                                onClick = { onShowToast("收藏组件", KlickToastTone.Success) },
                            )
                            KlickIconButton(
                                icon = KlickIcons.Share,
                                contentDescription = "分享",
                                onClick = { onShowToast("分享组件", KlickToastTone.Default) },
                            )
                        },
                    )
                }
            }
        }

        DemoSection(
            title = "KlickTabRow 页内标签栏",
            subtitle = "180ms 滑块指示条 + 80ms 标签状态切换",
        ) {
            KlickTabRow(
                tabs = listOf("参数设置", "批量队列", "输出日志"),
                selectedIndex = pageTabIndex,
                onSelect = {
                    pageTabIndex = it
                    onShowToast("切换标签：第 ${it + 1} 项", KlickToastTone.Default)
                },
                accent = KlickAccent.Yellow,
            )
        }

        DemoSection(
            title = "KlickSearchBar 标准态与联想展开态",
            subtitle = "80ms 联想面板展开过渡与一键清除",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickText(text = "联想展开面板", style = KlickTextStyle.LabelMedium)
                    KlickSwitch(
                        checked = showSuggestions,
                        onCheckedChange = { showSuggestions = it },
                    )
                }
                KlickSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "搜索组件名称...",
                    suggestions = filteredSuggestions,
                    showSuggestions = showSuggestions && filteredSuggestions.isNotEmpty(),
                    onSuggestionClick = { suggestion ->
                        query = suggestion.title
                        onShowToast("选择：${suggestion.title}", KlickToastTone.Success)
                    },
                    onSearch = { term ->
                        onShowToast("搜索：$term", KlickToastTone.Default)
                    },
                )
            }
        }

        DemoSection(
            title = "KlickFloatingBottomBar 悬浮胶囊导航",
            subtitle = "180ms nav-pill-slide · 100ms nav-item-press · 80ms 反色 · 180ms 显隐",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickFloatingBottomBar(
                    items = listOf(
                        KlickBottomBarItem("目录", KlickIcons.Widgets),
                        KlickBottomBarItem("组合", KlickIcons.GridView),
                        KlickBottomBarItem("令牌", KlickIcons.Layers),
                        KlickBottomBarItem("设置", KlickIcons.Tune),
                    ),
                    selectedIndex = previewTab,
                    onSelect = { previewTab = it },
                )
                KlickButton(
                    text = if (dockVisible) "隐藏底部全局导航栏" else "恢复底部全局导航栏",
                    variant = KlickButtonVariant.Surface,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onToggleDockVisible,
                )
            }
        }

        DemoSection(
            title = "KlickNavigationRail 宽屏侧边悬浮胶囊栏",
            subtitle = "竖向 180ms 胶囊滑动 + 100ms 微缩按压 · 适配平板与横屏布局",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                verticalAlignment = Alignment.Top,
            ) {
                KlickNavigationRail(
                    items = listOf(
                        KlickNavRailItem("目录", KlickIcons.Widgets),
                        KlickNavRailItem("令牌", KlickIcons.Layers),
                        KlickNavRailItem("搜索", KlickIcons.Search),
                        KlickNavRailItem("设置", KlickIcons.Tune),
                    ),
                    selectedIndex = railIndex,
                    onSelect = {
                        railIndex = it
                        onShowToast("侧边导航：索引 $it", KlickToastTone.Default)
                    },
                )
                KlickSurface(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(spacing.gutterLg),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                        KlickText(
                            text = "宽屏内容面板 · 当前选中第 ${railIndex + 1} 项",
                            style = KlickTextStyle.TitleMedium,
                        )
                        KlickText(
                            text = "在平板 / 展开态折叠屏中可切换为 KlickNavigationRail 配合双栏主从内容区。",
                            style = KlickTextStyle.BodyMedium,
                            muted = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OverlaysDemo(
    onShowToast: (String, KlickToastTone) -> Unit,
    onEnqueueToast: (String, KlickToastTone) -> Unit = onShowToast,
) {
    val spacing = KlickTheme.spacing
    var showModal by remember { mutableStateOf(false) }
    var modalConfirmEnabled by remember { mutableStateOf(false) }
    var showAlert by remember { mutableStateOf(false) }
    var showDrawer by remember { mutableStateOf(false) }
    var drawerInput by remember { mutableStateOf("output_v2") }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "弹窗与底部抽屉触发",
            subtitle = "modal-enter 200ms / modal-exit 150ms",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickButton(
                    text = "标准弹窗",
                    variant = KlickButtonVariant.Primary,
                    modifier = Modifier.weight(1f),
                    onClick = { showModal = true },
                )
                KlickButton(
                    text = "警示弹窗",
                    variant = KlickButtonVariant.Destructive,
                    modifier = Modifier.weight(1f),
                    onClick = { showAlert = true },
                )
                KlickButton(
                    text = "底部抽屉",
                    variant = KlickButtonVariant.Surface,
                    modifier = Modifier.weight(1f),
                    onClick = { showDrawer = true },
                )
            }
        }

        DemoSection(
            title = "KlickToastHost 队列托管提示",
            subtitle = "支持 Replace 立即覆盖与 Queue 顺序排队",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                    KlickButton(
                        text = "默认",
                        variant = KlickButtonVariant.Surface,
                        onClick = { onShowToast("默认提示状态", KlickToastTone.Default) },
                    )
                    KlickButton(
                        text = "成功",
                        variant = KlickButtonVariant.Accent,
                        accent = KlickAccent.Mint,
                        onClick = { onShowToast("操作执行成功", KlickToastTone.Success) },
                    )
                    KlickButton(
                        text = "警告",
                        variant = KlickButtonVariant.Accent,
                        accent = KlickAccent.Yellow,
                        onClick = { onShowToast("注意检查参数", KlickToastTone.Warning) },
                    )
                    KlickButton(
                        text = "错误",
                        variant = KlickButtonVariant.Destructive,
                        onClick = { onShowToast("校验未通过", KlickToastTone.Error) },
                    )
                }
                KlickButton(
                    text = "连发两条排队 Toast (Queue)",
                    variant = KlickButtonVariant.Surface,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onEnqueueToast("第 1 条：正在校验参数...", KlickToastTone.Default)
                        onEnqueueToast("第 2 条：排队完成并导出！", KlickToastTone.Success)
                    },
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    KlickToastBanner(
                        message = "KlickToastBanner 静态预览",
                        visible = true,
                        tone = KlickToastTone.Success,
                    )
                }
            }
        }

        DemoSection(title = "内联静态结构预览") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickModalDialogContent(
                    title = "KlickModalDialog",
                    subtitle = "1.5.dp 描边 + 硬投影",
                    onDismissRequest = { onShowToast("关闭预览", KlickToastTone.Default) },
                    onConfirm = { onShowToast("确认预览", KlickToastTone.Success) },
                ) {
                    KlickText(
                        text = "标准弹窗包含关闭按钮与双按钮页脚。",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }

                KlickAlertDialogContent(
                    title = "KlickAlertDialog",
                    onDismissRequest = { onShowToast("保留状态", KlickToastTone.Default) },
                    onConfirm = { onShowToast("确认破坏性操作", KlickToastTone.Error) },
                ) {
                    KlickText(
                        text = "警示弹窗隐藏关闭键并采用珊瑚红确认按钮。",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }

                KlickBottomDrawerContent(
                    title = "KlickBottomDrawer",
                    subtitle = "顶部圆角 18.dp + 拖拽指示条",
                    onDismissRequest = {},
                ) {
                    KlickText(
                        text = "支持手势向下拖拽超过 96dp 自动关闭。",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }
            }
        }
    }

    KlickModalDialog(
        visible = showModal,
        onDismissRequest = { showModal = false },
        title = "标准确认弹窗（滚动与确认开关）",
        subtitle = "modal-enter 200ms · modal-exit 150ms",
        confirmEnabled = modalConfirmEnabled,
        footer = {
            KlickButton(
                text = "详情",
                variant = KlickButtonVariant.Surface,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                onClick = { onShowToast("自定义 footer 第 3 按钮", KlickToastTone.Default) },
            )
            KlickButton(
                text = "取消",
                variant = KlickButtonVariant.Surface,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                onClick = { showModal = false },
            )
            KlickButton(
                text = "确认",
                variant = KlickButtonVariant.Accent,
                accent = KlickAccent.Yellow,
                enabled = modalConfirmEnabled,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                onClick = {
                    showModal = false
                    onShowToast("已确认标准弹窗", KlickToastTone.Success)
                },
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickText(text = "允许确认提交", style = KlickTextStyle.LabelMedium)
                KlickSwitch(
                    checked = modalConfirmEnabled,
                    onCheckedChange = { modalConfirmEnabled = it },
                )
            }
            repeat(8) { idx ->
                KlickText(
                    text = "更新日志第 ${idx + 1} 条：长内容在弹窗内自动滚动，不会将底部自定义操作栏顶出可视区域。",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
        }
    }

    KlickAlertDialog(
        visible = showAlert,
        onDismissRequest = { showAlert = false },
        title = "重置组件演示状态？",
        confirmText = "确认重置",
        dismissText = "保留",
        onConfirm = {
            showAlert = false
            onShowToast("已重置演示状态", KlickToastTone.Error)
        },
    ) {
        KlickText(
            text = "该操作会还原当前页的交互状态。",
            style = KlickTextStyle.BodyMedium,
            muted = true,
        )
    }

    KlickBottomDrawer(
        visible = showDrawer,
        onDismissRequest = { showDrawer = false },
        title = "可滚动与输入抽屉",
        subtitle = "顶部拖拽或下拉到顶关闭 · 支持 imePadding",
        footer = {
            KlickButton(
                text = "完成",
                variant = KlickButtonVariant.Primary,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    showDrawer = false
                    onShowToast("已保存：$drawerInput", KlickToastTone.Success)
                },
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
            KlickTextField(
                value = drawerInput,
                onValueChange = { drawerInput = it },
                label = "输出文件名",
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
            ) {
                items((1..12).toList()) { row ->
                    KlickText(
                        text = "预设参数项 #$row · 列表可自由上下滚动",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }
            }
        }
    }
}

@Preview(name = "NavigationDemo Light", showBackground = true)
@Composable
private fun NavigationDemoLightPreview() {
    KlickTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            NavigationDemo(
                dockVisible = true,
                onToggleDockVisible = {},
                onShowToast = { _, _ -> },
            )
        }
    }
}

@Preview(
    name = "NavigationDemo Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun NavigationDemoDarkPreview() {
    KlickTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            NavigationDemo(
                dockVisible = true,
                onToggleDockVisible = {},
                onShowToast = { _, _ -> },
            )
        }
    }
}
