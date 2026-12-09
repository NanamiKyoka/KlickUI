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
import com.nanami.klickui.components.KlickCheckbox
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
import com.nanami.klickui.components.KlickTopBarMode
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
    onShowActionToast: (String, KlickToastTone, String?, (() -> Unit)?) -> Unit = { msg, tone, _, _ ->
        onShowToast(msg, tone)
    },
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

    var topBarMode by remember { mutableStateOf(KlickTopBarMode.Title) }
    var topBarSearchQuery by remember { mutableStateOf("") }
    val sampleShelfTitles = remember { listOf("葬送的芙莉莲", "迷宫饭", "电锯人", "间谍过家家") }
    var selectedShelfItems by remember { mutableStateOf(setOf("葬送的芙莉莲", "电锯人")) }
    val visibleShelfTitles = remember(topBarMode, topBarSearchQuery) {
        if (topBarMode == KlickTopBarMode.Search && topBarSearchQuery.isNotBlank()) {
            sampleShelfTitles.filter { it.contains(topBarSearchQuery.trim(), ignoreCase = true) }
        } else {
            sampleShelfTitles
        }
    }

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
            title = "多状态顶栏切换 (Title / Search / ActionMode)",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterMd),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    KlickTopBar(
                        title = "漫画书架",
                        mode = topBarMode,
                        searchQuery = topBarSearchQuery,
                        onSearchQueryChange = { topBarSearchQuery = it },
                        onCloseSearch = {
                            topBarSearchQuery = ""
                            topBarMode = KlickTopBarMode.Title
                        },
                        selectedCount = selectedShelfItems.size,
                        onCloseActionMode = {
                            topBarMode = KlickTopBarMode.Title
                        },
                        titleActions = {
                            KlickIconButton(
                                icon = KlickIcons.Search,
                                contentDescription = "进入搜索态",
                                onClick = { topBarMode = KlickTopBarMode.Search },
                            )
                            KlickIconButton(
                                icon = KlickIcons.SelectAll,
                                contentDescription = "进入多选态",
                                onClick = { topBarMode = KlickTopBarMode.Action },
                            )
                        },
                        searchPlaceholder = "筛选书架作品...",
                        searchAutoFocus = false,
                        onSearch = { term ->
                            onShowToast("检索书架：$term", KlickToastTone.Default)
                        },
                        onSelectAll = {
                            selectedShelfItems = sampleShelfTitles.toSet()
                        },
                        onInvertSelection = {
                            selectedShelfItems = sampleShelfTitles.toSet() - selectedShelfItems
                        },
                        actionBarActions = {
                            KlickIconButton(
                                icon = KlickIcons.Delete,
                                contentDescription = "移除所选",
                                onClick = {
                                    val previousSelection = selectedShelfItems
                                    val removedCount = previousSelection.size
                                    selectedShelfItems = emptySet()
                                    topBarMode = KlickTopBarMode.Title
                                    if (removedCount > 0) {
                                        onShowActionToast(
                                            "已移除 $removedCount 部作品",
                                            KlickToastTone.Default,
                                            "撤销",
                                        ) {
                                            selectedShelfItems = previousSelection
                                            topBarMode = KlickTopBarMode.Action
                                        }
                                    }
                                },
                                size = 36.dp,
                                iconSize = 18.dp,
                            )
                        },
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                        listOf(
                            KlickTopBarMode.Title to "常规态",
                            KlickTopBarMode.Search to "搜索态",
                            KlickTopBarMode.Action to "多选态",
                        ).forEach { (modeOption, label) ->
                            KlickButton(
                                text = label,
                                variant = if (topBarMode == modeOption) {
                                    KlickButtonVariant.Primary
                                } else {
                                    KlickButtonVariant.Surface
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                onClick = { topBarMode = modeOption },
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                        visibleShelfTitles.forEach { title ->
                            val isSelected = title in selectedShelfItems
                            KlickListItem(
                                headline = title,
                                supportingText = when (topBarMode) {
                                    KlickTopBarMode.Action -> if (isSelected) "已选中 · 点击取消" else "未选中 · 点击选择"
                                    KlickTopBarMode.Search -> "搜索匹配项"
                                    KlickTopBarMode.Title -> "长按或点击右上角进入多选"
                                },
                                selected = topBarMode == KlickTopBarMode.Action && isSelected,
                                leading = if (topBarMode == KlickTopBarMode.Action) {
                                    {
                                        KlickCheckbox(
                                            checked = isSelected,
                                            onCheckedChange = { checked ->
                                                selectedShelfItems = if (checked) {
                                                    selectedShelfItems + title
                                                } else {
                                                    selectedShelfItems - title
                                                }
                                            },
                                        )
                                    }
                                } else {
                                    null
                                },
                                onClick = {
                                    if (topBarMode == KlickTopBarMode.Action) {
                                        selectedShelfItems = if (isSelected) {
                                            selectedShelfItems - title
                                        } else {
                                            selectedShelfItems + title
                                        }
                                    } else {
                                        onShowToast("打开《$title》", KlickToastTone.Default)
                                    }
                                },
                                onLongClick = {
                                    selectedShelfItems = selectedShelfItems + title
                                    topBarMode = KlickTopBarMode.Action
                                },
                            )
                        }
                    }
                }
            }
        }

        DemoSection(
            title = "KlickTopBar 双布局",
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
    onShowActionToast: (
        message: String,
        tone: KlickToastTone,
        actionLabel: String?,
        onAction: (() -> Unit)?,
        dismissible: Boolean,
        showCountdown: Boolean,
    ) -> Unit = { msg, tone, _, _, _, _ -> onShowToast(msg, tone) },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    KlickButton(
                        text = "撤销操作 (Undo)",
                        variant = KlickButtonVariant.Primary,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onShowActionToast(
                                "已从书架移除《电锯人》",
                                KlickToastTone.Default,
                                "撤销",
                                { onShowToast("已撤销移除", KlickToastTone.Success) },
                                true,
                                true,
                            )
                        },
                    )
                    KlickButton(
                        text = "错误重试 (Retry)",
                        variant = KlickButtonVariant.Destructive,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onShowActionToast(
                                "第 142 话加载失败",
                                KlickToastTone.Error,
                                "重试",
                                { onShowToast("正在重新拉取章节...", KlickToastTone.Warning) },
                                true,
                                true,
                            )
                        },
                    )
                }
                KlickButton(
                    text = "可手动关闭 Toast (无操作按钮)",
                    variant = KlickButtonVariant.Surface,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onShowActionToast(
                            "书源索引后台更新中，可随时手动关闭",
                            KlickToastTone.Default,
                            null,
                            null,
                            true,
                            true,
                        )
                    },
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    KlickToastBanner(
                        message = "KlickToastBanner 静态预览",
                        visible = true,
                        tone = KlickToastTone.Success,
                    )
                    KlickToastBanner(
                        message = "已归档 3 本漫画",
                        visible = true,
                        tone = KlickToastTone.Default,
                        actionLabel = "撤销",
                        onAction = {},
                        onDismiss = {},
                        remainingProgress = 0.65f,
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
