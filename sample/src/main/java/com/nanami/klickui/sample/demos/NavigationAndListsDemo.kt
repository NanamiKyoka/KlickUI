package com.nanami.klickui.sample.demos

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickCheckbox
import com.nanami.klickui.components.controls.KlickFloatingActionButton
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.controls.KlickSegmentedControl
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.display.KlickEmptyState
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedContent
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.lists.KlickGroupedList
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.components.lists.KlickPullRefresh
import com.nanami.klickui.components.lists.KlickVerticalFastScroller
import com.nanami.klickui.components.navigation.KlickBottomActionItem
import com.nanami.klickui.components.navigation.KlickBottomActionMenu
import com.nanami.klickui.components.navigation.KlickBottomBarItem
import com.nanami.klickui.components.navigation.KlickFloatingBottomBar
import com.nanami.klickui.components.navigation.KlickScaffold
import com.nanami.klickui.components.navigation.KlickSearchBar
import com.nanami.klickui.components.navigation.KlickSearchSuggestion
import com.nanami.klickui.components.navigation.KlickTabRow
import com.nanami.klickui.components.navigation.KlickTopBar
import com.nanami.klickui.components.navigation.KlickTopBarMode
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.components.overlays.rememberKlickToastHostState
import com.nanami.klickui.components.preferences.KlickListPreferenceRow
import com.nanami.klickui.components.preferences.KlickSettingRow
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.klickRevealOrigin
import com.nanami.klickui.theme.rememberKlickRevealOriginAnchor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class NavListPane(val label: String) {
    ListAndBatch("列表与批量"),
    GroupedList("分组列表"),
    NavigationAndScaffold("导航与骨架"),
}

private data class ChapterRow(
    val id: Int,
    val group: String,
    val title: String,
    val cached: Boolean = false,
)

private fun buildDemoChapters(): List<ChapterRow> = (1..48).map { index ->
    val group = ('A' + ((index - 1) / 6)).toString()
    ChapterRow(
        id = index,
        group = group,
        title = "$group · 第 ${index.toString().padStart(2, '0')} 话",
        cached = index % 4 == 0,
    )
}

@Composable
fun NavigationAndListsDemo(
    darkTheme: Boolean,
    onToggleTheme: (Offset?) -> Unit,
    onNavigateBack: () -> Unit,
    onShowToast: (String, KlickToastTone) -> Unit,
    onShowActionToast: (String, KlickToastTone, String?, (() -> Unit)?) -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val scope = rememberCoroutineScope()
    val themeOrigin = rememberKlickRevealOriginAnchor()

    var activePane by remember { mutableStateOf(NavListPane.ListAndBatch) }
    var topBarMode by remember { mutableStateOf(KlickTopBarMode.Title) }
    var searchQuery by remember { mutableStateOf("") }
    var chapters by remember { mutableStateOf(buildDemoChapters()) }
    var selectedIds by remember { mutableStateOf(emptySet<Int>()) }
    var isRefreshing by remember { mutableStateOf(false) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var barQuery by remember { mutableStateOf("") }
    var showScaffoldPreview by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val isActionMode = topBarMode == KlickTopBarMode.Action

    BackHandler(enabled = showScaffoldPreview || topBarMode != KlickTopBarMode.Title) {
        if (showScaffoldPreview) {
            showScaffoldPreview = false
        } else {
            if (topBarMode == KlickTopBarMode.Search) searchQuery = ""
            if (topBarMode == KlickTopBarMode.Action) selectedIds = emptySet()
            topBarMode = KlickTopBarMode.Title
        }
    }

    if (showScaffoldPreview) {
        ScaffoldPreviewOverlay(onClose = { showScaffoldPreview = false })
        return
    }

    val visibleChapters = remember(chapters, topBarMode, searchQuery) {
        val trimmed = searchQuery.trim()
        if (topBarMode == KlickTopBarMode.Search && trimmed.isNotEmpty()) {
            chapters.filter { it.title.contains(trimmed, ignoreCase = true) }
        } else {
            chapters
        }
    }

    val batchActions = remember(selectedIds, visibleChapters, chapters) {
        val hasSelection = selectedIds.isNotEmpty()
        listOf(
            KlickBottomActionItem(
                label = "缓存",
                icon = KlickIcons.Download,
                enabled = hasSelection,
                highlighted = hasSelection,
                onClick = {
                    val targets = selectedIds
                    chapters = chapters.map { if (it.id in targets) it.copy(cached = true) else it }
                    selectedIds = emptySet()
                    topBarMode = KlickTopBarMode.Title
                    onShowToast("已缓存 ${targets.size} 项", KlickToastTone.Success)
                },
            ),
            KlickBottomActionItem(
                label = "分享",
                icon = KlickIcons.Share,
                enabled = hasSelection,
                onClick = { onShowToast("已分享 ${selectedIds.size} 项", KlickToastTone.Default) },
            ),
            KlickBottomActionItem(
                label = "全选",
                icon = KlickIcons.SelectAll,
                onClick = { selectedIds = visibleChapters.map { it.id }.toSet() },
            ),
            KlickBottomActionItem(
                label = "反选",
                icon = KlickIcons.Flip,
                onClick = { selectedIds = visibleChapters.map { it.id }.toSet() - selectedIds },
            ),
            KlickBottomActionItem(
                label = "删除",
                icon = KlickIcons.Delete,
                enabled = hasSelection,
                destructive = true,
                onClick = {
                    val snapshot = chapters
                    val removed = selectedIds
                    chapters = chapters.filterNot { it.id in removed }
                    selectedIds = emptySet()
                    topBarMode = KlickTopBarMode.Title
                    onShowActionToast("已移除 ${removed.size} 项", KlickToastTone.Default, "撤销") {
                        chapters = snapshot
                        selectedIds = removed
                        topBarMode = KlickTopBarMode.Action
                    }
                },
            ),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.pageMargin, vertical = spacing.gutterSm),
            ) {
                KlickTopBar(
                    title = "导航与列表",
                    mode = topBarMode,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onCloseSearch = {
                        searchQuery = ""
                        topBarMode = KlickTopBarMode.Title
                    },
                    selectedCount = selectedIds.size,
                    onCloseActionMode = {
                        selectedIds = emptySet()
                        topBarMode = KlickTopBarMode.Title
                    },
                    onNavigateBack = onNavigateBack,
                    titleActions = {
                        KlickIconButton(
                            icon = KlickIcons.Search,
                            contentDescription = "搜索",
                            onClick = {
                                activePane = NavListPane.ListAndBatch
                                topBarMode = KlickTopBarMode.Search
                            },
                        )
                        KlickIconButton(
                            icon = KlickIcons.SelectAll,
                            contentDescription = "多选",
                            onClick = {
                                activePane = NavListPane.ListAndBatch
                                topBarMode = KlickTopBarMode.Action
                            },
                        )
                        KlickIconButton(
                            icon = if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "切换主题",
                            modifier = Modifier.klickRevealOrigin(themeOrigin),
                            onClick = { onToggleTheme(themeOrigin.centerInRoot) },
                        )
                    },
                    searchPlaceholder = "筛选章节或分组 A-H...",
                    searchAutoFocus = false,
                    onSelectAll = { selectedIds = visibleChapters.map { it.id }.toSet() },
                    onInvertSelection = { selectedIds = visibleChapters.map { it.id }.toSet() - selectedIds },
                )
            }

            KlickSegmentedControl(
                options = NavListPane.entries,
                selectedOption = activePane,
                onOptionSelected = { activePane = it },
                optionLabel = { it.label },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.pageMargin)
                    .padding(bottom = spacing.gutterSm),
            )
            KlickDivider(thickness = 1.dp, color = colors.divider)
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            KlickShadowSafeAnimatedContent(
                targetState = activePane,
                transitionSpec = {
                    fadeIn(KlickMotion.tabSwitchSpec()) togetherWith fadeOut(KlickMotion.tabSwitchSpec())
                },
                label = "navListPane",
            ) { pane ->
                when (pane) {
                    NavListPane.ListAndBatch -> {
                        KlickPullRefresh(
                            isRefreshing = isRefreshing,
                            onRefresh = {
                                if (!isRefreshing) {
                                    scope.launch {
                                        isRefreshing = true
                                        delay(900L)
                                        isRefreshing = false
                                        onShowToast("已刷新 ${chapters.size} 项", KlickToastTone.Success)
                                    }
                                }
                            },
                            enabled = !isActionMode,
                            accent = KlickAccent.Yellow,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            if (visibleChapters.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize().padding(spacing.pageMargin),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    KlickEmptyState(
                                        title = "暂无匹配章节",
                                        actionText = "重置数据",
                                        onAction = {
                                            searchQuery = ""
                                            chapters = buildDemoChapters()
                                        },
                                    )
                                }
                            } else {
                                KlickVerticalFastScroller(
                                    listState = listState,
                                    bubbleLabel = { idx -> visibleChapters.getOrNull(idx)?.group },
                                    accent = KlickAccent.Yellow,
                                    contentPadding = PaddingValues(
                                        top = 8.dp,
                                        bottom = if (isActionMode) 96.dp else 12.dp,
                                    ),
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    LazyColumn(
                                        state = listState,
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            start = spacing.pageMargin,
                                            top = spacing.gutterMd,
                                            end = spacing.pageMargin + 10.dp,
                                            bottom = if (isActionMode) 108.dp else 20.dp,
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                    ) {
                                        items(visibleChapters, key = { it.id }) { chapter ->
                                            val isSelected = isActionMode && chapter.id in selectedIds
                                            KlickListItem(
                                                headline = chapter.title,
                                                supportingText = "长按进入多选与底部批量栏",
                                                selected = isSelected,
                                                leading = if (isActionMode) {
                                                    {
                                                        KlickCheckbox(
                                                            checked = isSelected,
                                                            onCheckedChange = {
                                                                selectedIds = if (chapter.id in selectedIds) {
                                                                    selectedIds - chapter.id
                                                                } else {
                                                                    selectedIds + chapter.id
                                                                }
                                                            },
                                                        )
                                                    }
                                                } else null,
                                                trailing = {
                                                    if (chapter.cached) {
                                                        KlickStatusBadge(text = "离线", accent = KlickAccent.Mint)
                                                    }
                                                },
                                                onClick = {
                                                    if (isActionMode) {
                                                        selectedIds = if (chapter.id in selectedIds) {
                                                            selectedIds - chapter.id
                                                        } else {
                                                            selectedIds + chapter.id
                                                        }
                                                    } else {
                                                        onShowToast(chapter.title, KlickToastTone.Default)
                                                    }
                                                },
                                                onLongClick = {
                                                    selectedIds = selectedIds + chapter.id
                                                    topBarMode = KlickTopBarMode.Action
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    NavListPane.GroupedList -> {
                        var autoCache by remember { mutableStateOf(true) }
                        var badgeReminder by remember { mutableStateOf(false) }
                        var exportFormat by remember { mutableStateOf("WebP 高效") }
                        var groupedShowShadow by remember { mutableStateOf(true) }
                        var indentedDivider by remember { mutableStateOf(false) }
                        val quickEntries = remember {
                            listOf(
                                Triple("sync", "云端同步队列", "最近同步：2 分钟前"),
                                Triple("backup", "本地快照管理", "已保存 4 个恢复点"),
                                Triple("diagnostics", "导出诊断报告", "包含主题令牌与帧率摘要"),
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(spacing.pageMargin),
                            verticalArrangement = Arrangement.spacedBy(spacing.section),
                        ) {
                            item {
                                KlickGroupedList(
                                    title = "偏好与状态分组",
                                    footer = "同一分组内可混排开关行、单选偏好行与普通列表行，按压态保持圆角裁切且不裁切投影。",
                                    dividerStartPadding = 64.dp,
                                    showShadow = groupedShowShadow,
                                ) {
                                    item(key = "auto_cache") {
                                        KlickSettingRow(
                                            title = "自动离线缓存",
                                            subtitle = "仅在 Wi-Fi 环境下预加载",
                                            icon = KlickIcons.Download,
                                            accent = KlickAccent.Mint,
                                        ) {
                                            KlickSwitch(
                                                checked = autoCache,
                                                onCheckedChange = {
                                                    autoCache = it
                                                    onShowToast(
                                                        if (it) "已开启自动离线缓存" else "已关闭自动离线缓存",
                                                        KlickToastTone.Default,
                                                    )
                                                },
                                                checkedAccent = KlickAccent.Mint,
                                            )
                                        }
                                    }
                                    item(key = "badge_reminder") {
                                        KlickSettingRow(
                                            title = "消息角标提醒",
                                            subtitle = "有未读更新时在导航角显示计数",
                                            icon = KlickIcons.Inbox,
                                            accent = KlickAccent.Yellow,
                                        ) {
                                            KlickSwitch(
                                                checked = badgeReminder,
                                                onCheckedChange = { badgeReminder = it },
                                                checkedAccent = KlickAccent.Yellow,
                                            )
                                        }
                                    }
                                    item(key = "export_format") {
                                        KlickListPreferenceRow(
                                            title = "默认导出格式",
                                            icon = KlickIcons.Layers,
                                            options = listOf("PNG 无损", "WebP 高效", "JPEG 标准"),
                                            selectedOption = exportFormat,
                                            onOptionSelected = {
                                                exportFormat = it
                                                onShowToast("已切换格式：$it", KlickToastTone.Success)
                                            },
                                            accent = KlickAccent.Blue,
                                        )
                                    }
                                    item(key = "clear_cache") {
                                        KlickListItem(
                                            headline = "清理本地缓存",
                                            supportingText = "当前占用 128 MB",
                                            leading = {
                                                KlickIconBadge(
                                                    icon = KlickIcons.Delete,
                                                    accent = KlickAccent.Coral,
                                                    size = 36.dp,
                                                    iconSize = 20.dp,
                                                )
                                            },
                                            trailing = {
                                                KlickStatusBadge(text = "可清理", accent = KlickAccent.Coral)
                                            },
                                            onClick = { onShowToast("已触发缓存清理", KlickToastTone.Success) },
                                        )
                                    }
                                }
                            }

                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                                    KlickGroupedList(
                                        title = "动态项目（items DSL）",
                                        footer = "通过 items(list) 收集列表项，点击下方按钮可切换阴影与分隔线缩进。",
                                        dividerStartPadding = if (indentedDivider) 16.dp else 0.dp,
                                        dividerEndPadding = if (indentedDivider) 16.dp else 0.dp,
                                        showShadow = groupedShowShadow,
                                    ) {
                                        items(quickEntries, key = { it.first }) { (id, title, subtitle) ->
                                            KlickListItem(
                                                headline = title,
                                                supportingText = subtitle,
                                                trailing = {
                                                    KlickStatusBadge(text = id.uppercase(), accent = KlickAccent.Primary)
                                                },
                                                onClick = { onShowToast("点击：$title", KlickToastTone.Default) },
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                                        KlickButton(
                                            text = if (groupedShowShadow) "关闭硬阴影" else "开启硬阴影",
                                            variant = KlickButtonVariant.Surface,
                                            onClick = { groupedShowShadow = !groupedShowShadow },
                                        )
                                        KlickButton(
                                            text = if (indentedDivider) "通栏分隔线" else "缩进分隔线",
                                            variant = KlickButtonVariant.Accent,
                                            accent = KlickAccent.Yellow,
                                            onClick = { indentedDivider = !indentedDivider },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    NavListPane.NavigationAndScaffold -> {
                        val allSuggestions = remember {
                            listOf(
                                KlickSearchSuggestion("KlickTopBar", "Navigation", KlickIcons.Search),
                                KlickSearchSuggestion("KlickTabRow", "Navigation", KlickIcons.Widgets),
                                KlickSearchSuggestion("KlickScaffold", "Layout", KlickIcons.Layers),
                            )
                        }
                        val suggestions = remember(barQuery) {
                            val t = barQuery.trim()
                            if (t.isEmpty()) emptyList()
                            else allSuggestions.filter { it.title.contains(t, ignoreCase = true) }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(spacing.pageMargin),
                            verticalArrangement = Arrangement.spacedBy(spacing.section),
                        ) {
                            item {
                                DemoSection(title = "KlickTabRow 滑动指示器页签") {
                                    KlickTabRow(
                                        tabs = listOf("全部", "连载中", "已完结", "本地"),
                                        selectedIndex = selectedTab,
                                        onSelect = { selectedTab = it },
                                        accent = KlickAccent.Yellow,
                                    )
                                }
                            }
                            item {
                                DemoSection(title = "KlickSearchBar 独立搜索栏与建议列表") {
                                    KlickSearchBar(
                                        query = barQuery,
                                        onQueryChange = { barQuery = it },
                                        placeholder = "试试输入 Klick...",
                                        suggestions = suggestions,
                                        showSuggestions = suggestions.isNotEmpty(),
                                        onSuggestionClick = { barQuery = it.title },
                                    )
                                }
                            }
                            item {
                                DemoSection(title = "KlickScaffold 页面骨架") {
                                    KlickSurface(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(spacing.gutterLg),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                KlickText(text = "完整页面骨架示例", style = KlickTextStyle.TitleMedium)
                                                KlickText(
                                                    text = "包含 TopBar、悬浮底栏、FAB 自动避让与 ToastHost",
                                                    style = KlickTextStyle.LabelSmall,
                                                    muted = true,
                                                )
                                            }
                                            KlickButton(
                                                text = "打开预览",
                                                variant = KlickButtonVariant.Primary,
                                                onClick = { showScaffoldPreview = true },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            KlickBottomActionMenu(
                items = batchActions,
                visible = activePane == NavListPane.ListAndBatch && isActionMode,
                maxVisibleActions = 4,
                accent = KlickAccent.Primary,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = spacing.pageMargin, vertical = spacing.gutterMd),
            )
        }
    }
}

@Composable
private fun ScaffoldPreviewOverlay(onClose: () -> Unit) {
    val spacing = KlickTheme.spacing
    val toastState = rememberKlickToastHostState()
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) }

    KlickScaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            Box(modifier = Modifier.statusBarsPadding()) {
                KlickTopBar(
                    title = "KlickScaffold",
                    onNavigateBack = onClose,
                )
            }
        },
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                KlickFloatingBottomBar(
                    items = listOf(
                        KlickBottomBarItem("目录", KlickIcons.Widgets),
                        KlickBottomBarItem("文件", KlickIcons.GridView),
                        KlickBottomBarItem("收藏", KlickIcons.Bookmark),
                    ),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                )
            }
        },
        floatingActionButton = {
            KlickFloatingActionButton(
                icon = KlickIcons.Add,
                contentDescription = "新建",
                accent = KlickAccent.Yellow,
                onClick = {
                    scope.launch {
                        toastState.showToast("FAB 自动避让悬浮底栏", KlickToastTone.Success)
                    }
                },
            )
        },
        toastHostState = toastState,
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
            items((1..12).toList()) { idx ->
                KlickListItem(
                    headline = "骨架列表项 #$idx (Tab ${tab + 1})",
                    supportingText = "返回手势或左上角关闭骨架预览",
                    onClick = {},
                )
            }
        }
    }
}
