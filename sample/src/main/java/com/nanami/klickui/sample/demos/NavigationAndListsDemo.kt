package com.nanami.klickui.sample.demos

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickCheckbox
import com.nanami.klickui.components.controls.KlickChip
import com.nanami.klickui.components.controls.KlickFloatingActionButton
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.controls.KlickSegmentedControl
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.display.KlickBadgeTone
import com.nanami.klickui.components.display.KlickEmptyState
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedContent
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.lists.KlickGroupedList
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.components.lists.KlickPullRefresh
import com.nanami.klickui.components.lists.KlickReorderDragHandle
import com.nanami.klickui.components.lists.KlickReorderDragMode
import com.nanami.klickui.components.lists.KlickReorderableList
import com.nanami.klickui.components.lists.KlickSwipeAction
import com.nanami.klickui.components.lists.KlickSwipeActionItem
import com.nanami.klickui.components.lists.KlickSwipeActionState
import com.nanami.klickui.components.lists.KlickVerticalFastScroller
import com.nanami.klickui.components.lists.klickReordered
import com.nanami.klickui.components.lists.rememberKlickSwipeActionState
import com.nanami.klickui.components.navigation.KlickBottomActionItem
import com.nanami.klickui.components.navigation.KlickBottomActionMenu
import com.nanami.klickui.components.navigation.KlickBottomBarItem
import com.nanami.klickui.components.navigation.KlickDockedToolbar
import com.nanami.klickui.components.navigation.KlickDrawerSide
import com.nanami.klickui.components.navigation.KlickFloatingBottomBar
import com.nanami.klickui.components.navigation.KlickFloatingToolbar
import com.nanami.klickui.components.navigation.KlickNavBadge
import com.nanami.klickui.components.navigation.KlickNavRailItem
import com.nanami.klickui.components.navigation.KlickNavigationDrawer
import com.nanami.klickui.components.navigation.KlickNavigationDrawerItem
import com.nanami.klickui.components.navigation.KlickNavigationRail
import com.nanami.klickui.components.navigation.KlickPermanentNavigationDrawer
import com.nanami.klickui.components.navigation.KlickScaffold
import com.nanami.klickui.components.navigation.KlickScrollableTabRow
import com.nanami.klickui.components.navigation.KlickSearchBar
import com.nanami.klickui.components.navigation.KlickSearchSuggestion
import com.nanami.klickui.components.navigation.KlickSearchSuggestionItem
import com.nanami.klickui.components.navigation.KlickSearchView
import com.nanami.klickui.components.navigation.KlickTabRow
import com.nanami.klickui.components.navigation.KlickToolbarAction
import com.nanami.klickui.components.navigation.KlickToolbarOrientation
import com.nanami.klickui.components.navigation.KlickTopBar
import com.nanami.klickui.components.navigation.KlickTopBarMode
import com.nanami.klickui.components.navigation.KlickTopBarSize
import com.nanami.klickui.components.navigation.rememberKlickEnterAlwaysTopBarScrollBehavior
import com.nanami.klickui.components.navigation.rememberKlickExitUntilCollapsedTopBarScrollBehavior
import com.nanami.klickui.components.navigation.rememberKlickNavigationDrawerState
import com.nanami.klickui.components.navigation.rememberKlickPinnedTopBarScrollBehavior
import com.nanami.klickui.components.navigation.rememberKlickSearchViewState
import com.nanami.klickui.components.navigation.rememberKlickToolbarNestedScrollConnection
import com.nanami.klickui.components.navigation.rememberKlickToolbarScrollState
import com.nanami.klickui.components.navigation.rememberKlickTopBarState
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
    ListAndBatch("批量"),
    SwipeActions("侧滑"),
    Reorderable("排序"),
    GroupedList("分组"),
    NavigationAndScaffold("导航"),
}

private data class ReorderDemoTask(
    val id: Int,
    val title: String,
    val subtitle: String,
    val tag: String,
    val accent: KlickAccent,
)

private fun buildReorderDemoTasks(): List<ReorderDemoTask> = listOf(
    ReorderDemoTask(1, "置顶工作流 · 构建前检查", "可开启下方开关锁定首项，禁止其他项跨过 #1", "核心", KlickAccent.Yellow),
    ReorderDemoTask(2, "抓手直接拖拽排序", "按住左侧抓手图标即可直接拖动，不与列表滚动冲突", "交互", KlickAccent.Mint),
    ReorderDemoTask(3, "长按整项触发拖拽", "默认同时支持长按整张卡片，触发触觉反馈并抬升硬阴影", "手势", KlickAccent.Blue),
    ReorderDemoTask(4, "异高列表防抖动交换", "较长说明卡片与标准单行卡片交换时仍保持稳定，不发生乒乓抖动与跳屏", "算法", KlickAccent.Coral),
    ReorderDemoTask(5, "边缘自动平滑滚动", "拖动到列表顶部或底部边缘区域时按二次速度曲线平滑滚动", "滚动", KlickAccent.Purple),
    ReorderDemoTask(6, "无障碍上移 / 下移操作", "TalkBack 自定义动作与键盘抓手快捷键均可完成重排", "无障碍", KlickAccent.ElectricPurple),
    ReorderDemoTask(7, "导出 PNG 无损资源", "批量任务项 #7", "任务", KlickAccent.Mint),
    ReorderDemoTask(8, "生成 2x 高清缩略图", "批量任务项 #8", "任务", KlickAccent.Blue),
    ReorderDemoTask(9, "校验主题 OKLCH 对比度", "批量任务项 #9", "任务", KlickAccent.Yellow),
    ReorderDemoTask(10, "运行 Compose 稳定性报告", "批量任务项 #10", "任务", KlickAccent.Purple),
    ReorderDemoTask(11, "同步 AI 组件 API 文档", "批量任务项 #11", "文档", KlickAccent.Coral),
    ReorderDemoTask(12, "打包本地 Staging AAR", "批量任务项 #12", "发布", KlickAccent.Mint),
)

private data class SwipeDemoItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val pinned: Boolean = false,
    val starred: Boolean = false,
    val supportsStartSwipe: Boolean = true,
)

private fun buildSwipeDemoItems(): List<SwipeDemoItem> = listOf(
    SwipeDemoItem(1, "KlickSwipeActionItem 手势冲突隔离", "右滑置顶/收藏，左滑归档/删除", pinned = true),
    SwipeDemoItem(2, "列表互斥展开控制", "展开任意一项时自动收起其余已展开项", starred = true),
    SwipeDemoItem(3, "无障碍 customActions 适配", "支持屏幕阅读器与键盘方向键/Escape 操作"),
    SwipeDemoItem(4, "Soft Neo-Brutalism 硬阴影保护", "操作按钮与前景卡片均保留 1.5dp 描边与硬阴影"),
    SwipeDemoItem(5, "仅支持左滑操作示例", "未配置 startActions 时向右滑动自动锁定", supportsStartSwipe = false),
    SwipeDemoItem(6, "与 LazyColumn 纵向滚动共存", "轻微斜向滑动优先响应列表纵向滚动"),
    SwipeDemoItem(7, "支持撤销的归档与删除", "点击归档或删除后可通过 Toast 撤销恢复"),
    SwipeDemoItem(8, "点击重置或展开前景交互", "展开后点击前景区会自动收起而非触发正文点击"),
)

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

@OptIn(ExperimentalLayoutApi::class)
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

    val searchViewState = rememberKlickSearchViewState()
    var searchHistory by remember {
        mutableStateOf(listOf("KlickFloatingToolbar", "KlickSplitButton", "KlickSearchView"))
    }
    var searchScope by remember { mutableStateOf("全部") }
    val searchDirectory = remember {
        listOf(
            KlickSearchSuggestion("KlickFloatingToolbar", "导航", KlickIcons.Widgets),
            KlickSearchSuggestion("KlickDockedToolbar", "导航", KlickIcons.Layers),
            KlickSearchSuggestion("KlickSearchView", "导航", KlickIcons.Search),
            KlickSearchSuggestion("KlickSearchBar", "导航", KlickIcons.Search),
            KlickSearchSuggestion("KlickSplitButton", "控件", KlickIcons.Bolt),
            KlickSearchSuggestion("KlickNavigationDrawer", "导航", KlickIcons.Menu),
            KlickSearchSuggestion("KlickPopupMenu", "浮层", KlickIcons.MoreVert),
            KlickSearchSuggestion("KlickAdaptiveSheet", "浮层", KlickIcons.Tune),
        )
    }

    val listState = rememberLazyListState()
    val isActionMode = topBarMode == KlickTopBarMode.Action

    BackHandler(enabled = !searchViewState.expanded && (showScaffoldPreview || topBarMode != KlickTopBarMode.Title)) {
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

    val filteredSearchResults = remember(searchDirectory, searchViewState.query, searchScope) {
        val q = searchViewState.query.trim()
        searchDirectory.filter { item ->
            val scopeOk = searchScope == "全部" || item.tag == searchScope
            val queryOk = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                (item.tag?.contains(q, ignoreCase = true) == true)
            scopeOk && queryOk
        }
    }

    KlickSearchView(
        state = searchViewState,
        placeholder = "搜索组件、导航或控件...",
        onSearch = { submitted ->
            val clean = submitted.trim()
            if (clean.isNotEmpty()) {
                searchHistory = (listOf(clean) + searchHistory.filterNot { it.equals(clean, ignoreCase = true) }).take(8)
                onShowToast("已提交搜索：$clean", KlickToastTone.Success)
            }
        },
        headerContent = {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                listOf("全部", "导航", "控件", "浮层").forEach { scopeTag ->
                    KlickChip(
                        label = scopeTag,
                        selected = searchScope == scopeTag,
                        selectedAccent = KlickAccent.Yellow,
                        onClick = { searchScope = scopeTag },
                    )
                }
            }
            if (searchViewState.query.isBlank() && searchHistory.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickText(text = "最近搜索", style = KlickTextStyle.LabelSmall, muted = true)
                    KlickButton(
                        text = "清空历史",
                        variant = KlickButtonVariant.Ghost,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        onClick = { searchHistory = emptyList() },
                    )
                }
            }
        },
        anchorContent = {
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

                    NavListPane.SwipeActions -> {
                        var swipeItems by remember { mutableStateOf(buildSwipeDemoItems()) }
                        val rowStates = remember { mutableStateMapOf<Int, KlickSwipeActionState>() }
                        var activeSwipeItemId by remember { mutableStateOf<Int?>(null) }

                        Column(modifier = Modifier.fillMaxSize()) {
                            if (swipeItems.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(spacing.pageMargin),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    KlickEmptyState(
                                        title = "演示项已全部处理",
                                        actionText = "重置演示项",
                                        onAction = { swipeItems = buildSwipeDemoItems() },
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(spacing.pageMargin),
                                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                ) {
                                    item(key = "swipe_header") {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = spacing.gutterXs),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                KlickText(text = "侧滑操作列表", style = KlickTextStyle.TitleMedium)
                                                KlickText(
                                                    text = "展开一项会自动收起其他项，点击列表项可查看交互反馈",
                                                    style = KlickTextStyle.LabelSmall,
                                                    muted = true,
                                                )
                                            }
                                            KlickButton(
                                                text = "重置列表",
                                                variant = KlickButtonVariant.Surface,
                                                onClick = {
                                                    scope.launch {
                                                        rowStates.values.forEach { it.close() }
                                                        swipeItems = buildSwipeDemoItems()
                                                        onShowToast("已重置侧滑演示列表", KlickToastTone.Default)
                                                    }
                                                },
                                            )
                                        }
                                    }

                                    items(swipeItems, key = { it.id }) { item ->
                                        val swipeState = rememberKlickSwipeActionState()
                                        DisposableEffect(item.id, swipeState) {
                                            rowStates[item.id] = swipeState
                                            onDispose {
                                                if (rowStates[item.id] === swipeState) {
                                                    rowStates.remove(item.id)
                                                }
                                                if (activeSwipeItemId == item.id) {
                                                    activeSwipeItemId = null
                                                }
                                            }
                                        }
                                        LaunchedEffect(swipeState.isOpen) {
                                            if (swipeState.isOpen) {
                                                val prevId = activeSwipeItemId
                                                activeSwipeItemId = item.id
                                                if (prevId != null && prevId != item.id) {
                                                    rowStates[prevId]?.close()
                                                }
                                            } else if (activeSwipeItemId == item.id) {
                                                activeSwipeItemId = null
                                            }
                                        }

                                        val startActions = remember(item.id, item.pinned, item.starred, item.supportsStartSwipe, colors) {
                                            if (!item.supportsStartSwipe) {
                                                emptyList()
                                            } else {
                                                listOf(
                                                    KlickSwipeAction(
                                                        label = if (item.pinned) "取消置顶" else "置顶",
                                                        icon = KlickIcons.Bolt,
                                                        containerColor = colors.accents.yellow,
                                                        contentColor = colors.contentColorFor(colors.accents.yellow),
                                                        onClick = {
                                                            val nextPinned = !item.pinned
                                                            swipeItems = swipeItems
                                                                .map { if (it.id == item.id) it.copy(pinned = nextPinned) else it }
                                                                .sortedByDescending { it.pinned }
                                                            onShowToast(
                                                                if (nextPinned) "已置顶：${item.title}" else "已取消置顶：${item.title}",
                                                                KlickToastTone.Default,
                                                            )
                                                        },
                                                    ),
                                                    KlickSwipeAction(
                                                        label = if (item.starred) "取消收藏" else "收藏",
                                                        icon = KlickIcons.Star,
                                                        containerColor = colors.accents.mint,
                                                        contentColor = colors.contentColorFor(colors.accents.mint),
                                                        onClick = {
                                                            val nextStarred = !item.starred
                                                            swipeItems = swipeItems.map {
                                                                if (it.id == item.id) it.copy(starred = nextStarred) else it
                                                            }
                                                            onShowToast(
                                                                if (nextStarred) "已收藏：${item.title}" else "已取消收藏：${item.title}",
                                                                KlickToastTone.Success,
                                                            )
                                                        },
                                                    ),
                                                )
                                            }
                                        }

                                        val endActions = remember(item.id, colors) {
                                            listOf(
                                                KlickSwipeAction(
                                                    label = "归档",
                                                    icon = KlickIcons.Inbox,
                                                    containerColor = colors.accents.blue,
                                                    contentColor = colors.contentColorFor(colors.accents.blue),
                                                    onClick = {
                                                        val snapshot = swipeItems
                                                        swipeItems = swipeItems.filterNot { it.id == item.id }
                                                        onShowActionToast("已归档：${item.title}", KlickToastTone.Default, "撤销") {
                                                            swipeItems = snapshot
                                                        }
                                                    },
                                                ),
                                                KlickSwipeAction(
                                                    label = "删除",
                                                    icon = KlickIcons.Delete,
                                                    containerColor = colors.error,
                                                    contentColor = colors.onError,
                                                    onClick = {
                                                        val snapshot = swipeItems
                                                        swipeItems = swipeItems.filterNot { it.id == item.id }
                                                        onShowActionToast("已删除：${item.title}", KlickToastTone.Error, "撤销") {
                                                            swipeItems = snapshot
                                                        }
                                                    },
                                                ),
                                            )
                                        }

                                        KlickSwipeActionItem(
                                            state = swipeState,
                                            startActions = startActions,
                                            endActions = endActions,
                                        ) {
                                            KlickListItem(
                                                headline = item.title,
                                                supportingText = item.subtitle,
                                                selected = item.pinned,
                                                accent = KlickAccent.Yellow,
                                                trailing = {
                                                    if (item.pinned) {
                                                        KlickStatusBadge(text = "置顶", accent = KlickAccent.Yellow)
                                                    }
                                                    if (item.starred) {
                                                        KlickStatusBadge(text = "收藏", accent = KlickAccent.Mint)
                                                    }
                                                },
                                                onClick = {
                                                    onShowToast("点击前景：${item.title}", KlickToastTone.Default)
                                                },
                                            )
                                        }
                                    }

                                    item(key = "swipe_footer_reset") {
                                        KlickListItem(
                                            headline = "恢复全部演示项",
                                            supportingText = "点击此项重置列表状态并收起所有侧滑操作",
                                            leading = {
                                                KlickIconBadge(
                                                    icon = KlickIcons.History,
                                                    accent = KlickAccent.Blue,
                                                    size = 36.dp,
                                                    iconSize = 20.dp,
                                                )
                                            },
                                            onClick = {
                                                scope.launch {
                                                    rowStates.values.forEach { it.close() }
                                                    swipeItems = buildSwipeDemoItems()
                                                    onShowToast("已恢复全部演示项", KlickToastTone.Success)
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    NavListPane.Reorderable -> {
                        var tasks by remember { mutableStateOf(buildReorderDemoTasks()) }
                        var dragMode by remember { mutableStateOf(KlickReorderDragMode.HandleAndLongPress) }
                        var lockFirstItem by remember { mutableStateOf(false) }

                        Column(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = spacing.pageMargin, vertical = spacing.gutterSm),
                                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                            ) {
                                KlickSegmentedControl(
                                    options = KlickReorderDragMode.entries,
                                    selectedOption = dragMode,
                                    onOptionSelected = { dragMode = it },
                                    optionLabel = { mode ->
                                        when (mode) {
                                            KlickReorderDragMode.HandleAndLongPress -> "抓手 + 长按"
                                            KlickReorderDragMode.HandleOnly -> "仅抓手"
                                            KlickReorderDragMode.LongPressItem -> "仅长按"
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        KlickSwitch(
                                            checked = lockFirstItem,
                                            onCheckedChange = { lockFirstItem = it },
                                            checkedAccent = KlickAccent.Yellow,
                                        )
                                        KlickText(
                                            text = "锁定 #1 首项",
                                            style = KlickTextStyle.LabelMedium,
                                        )
                                    }
                                    KlickButton(
                                        text = "重置顺序",
                                        variant = KlickButtonVariant.Surface,
                                        leadingIcon = KlickIcons.Refresh,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        onClick = {
                                            tasks = buildReorderDemoTasks()
                                            onShowToast("已重置排序列表", KlickToastTone.Default)
                                        },
                                    )
                                }
                            }

                            KlickReorderableList(
                                items = tasks,
                                key = { it.id },
                                onMove = { from, to -> tasks = tasks.klickReordered(from, to) },
                                canDragOver = if (lockFirstItem) {
                                    { from, to -> from != 0 && to != 0 }
                                } else {
                                    null
                                },
                                itemEnabled = { index, _ -> !lockFirstItem || index != 0 },
                                dragMode = dragMode,
                                dragAccent = KlickAccent.Yellow,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(
                                    start = spacing.pageMargin,
                                    end = spacing.pageMargin,
                                    top = spacing.gutterXs,
                                    bottom = spacing.gutterLg,
                                ),
                            ) { index, task ->
                                val isLocked = lockFirstItem && index == 0
                                KlickListItem(
                                    headline = task.title,
                                    supportingText = task.subtitle,
                                    supportingMaxLines = 3,
                                    selected = isDragging,
                                    accent = task.accent,
                                    leading = if (dragMode != KlickReorderDragMode.LongPressItem) {
                                        {
                                            KlickReorderDragHandle(
                                                enabled = !isLocked,
                                                accent = task.accent,
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    trailing = {
                                        KlickStatusBadge(
                                            text = if (isLocked) "锁定" else "#${index + 1}",
                                            accent = if (isLocked) KlickAccent.Coral else task.accent,
                                        )
                                    },
                                    onClick = {
                                        onShowToast("点击 #${index + 1}：${task.title}", KlickToastTone.Default)
                                    },
                                )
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
                        var scrollableTabIndex by remember { mutableIntStateOf(1) }
                        var customScrollableTabIndex by remember { mutableIntStateOf(0) }
                        var demoTopBarScrolled by remember { mutableStateOf(false) }
                        var navBadgeCount by remember { mutableIntStateOf(6) }
                        var navBadgeShowDot by remember { mutableStateOf(true) }
                        var demoBottomBarTab by remember { mutableIntStateOf(0) }
                        var demoRailTab by remember { mutableIntStateOf(1) }

                        val allSuggestions = remember {
                            listOf(
                                KlickSearchSuggestion("KlickTopBar", "Navigation", KlickIcons.Search),
                                KlickSearchSuggestion("KlickTabRow", "Navigation", KlickIcons.Widgets),
                                KlickSearchSuggestion("KlickScrollableTabRow", "Navigation", KlickIcons.Layers),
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
                                DemoSection(title = "KlickTabRow · KlickScrollableTabRow") {
                                    KlickTabRow(
                                        tabs = listOf("全部", "连载中", "已完结", "本地"),
                                        selectedIndex = selectedTab,
                                        onSelect = { selectedTab = it },
                                        accent = KlickAccent.Yellow,
                                    )
                                    KlickScrollableTabRow(
                                        tabs = listOf("全部", "未读", "设计系统", "导航栏", "反馈浮层", "无障碍", "已归档"),
                                        badgeCounts = listOf(24, navBadgeCount, null, 8, null, null, 0),
                                        selectedIndex = scrollableTabIndex,
                                        onSelect = { scrollableTabIndex = it },
                                        accent = KlickAccent.Mint,
                                    )
                                    KlickScrollableTabRow(
                                        items = listOf(
                                            "概览" to KlickIcons.Widgets,
                                            "图层" to KlickIcons.Layers,
                                            "收藏" to KlickIcons.Bookmark,
                                            "筛选" to KlickIcons.Tune,
                                            "历史" to KlickIcons.History,
                                        ),
                                        selectedIndex = customScrollableTabIndex,
                                        onSelect = { customScrollableTabIndex = it },
                                        accent = KlickAccent.Blue,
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
                            item {
                                DemoSection(title = "KlickTopBar 副标题 · 滚动联动 · 自定义标题槽") {
                                    KlickSurface(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(spacing.gutterLg),
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                                            KlickTopBar(
                                                title = "媒体库",
                                                subtitle = if (demoTopBarScrolled) "已离开顶部 · 显示底部分割线" else "位于顶部 · 透明无缝衔接",
                                                scrolled = demoTopBarScrolled,
                                                actions = {
                                                    KlickChip(
                                                        label = if (demoTopBarScrolled) "已滚动" else "顶部",
                                                        selected = demoTopBarScrolled,
                                                        selectedAccent = KlickAccent.Mint,
                                                        onClick = { demoTopBarScrolled = !demoTopBarScrolled },
                                                    )
                                                },
                                            )
                                            KlickTopBar(
                                                titleContent = {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    ) {
                                                        KlickIcon(
                                                            imageVector = KlickIcons.Widgets,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(20.dp),
                                                        )
                                                        KlickText(text = "自定义标题槽", style = KlickTextStyle.HeadlineMedium)
                                                        KlickStatusBadge(text = "M3", accent = KlickAccent.Yellow)
                                                    }
                                                },
                                                scrolled = demoTopBarScrolled,
                                                actions = {
                                                    KlickIconButton(
                                                        icon = KlickIcons.MoreVert,
                                                        contentDescription = "更多",
                                                        onClick = { onShowToast("点击自定义顶栏动作", KlickToastTone.Default) },
                                                    )
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                DemoSection(title = "可折叠大标题顶栏（Medium / Large + ScrollBehavior）") {
                                    var collapsingSize by remember { mutableStateOf(KlickTopBarSize.Large) }
                                    var behaviorLabel by remember { mutableStateOf("ExitUntilCollapsed") }
                                    val topBarState = rememberKlickTopBarState()
                                    val pinnedBehavior = rememberKlickPinnedTopBarScrollBehavior(state = topBarState)
                                    val enterAlwaysBehavior = rememberKlickEnterAlwaysTopBarScrollBehavior(state = topBarState)
                                    val exitUntilBehavior = rememberKlickExitUntilCollapsedTopBarScrollBehavior(state = topBarState)
                                    val activeBehavior = when (behaviorLabel) {
                                        "Pinned" -> pinnedBehavior
                                        "EnterAlways" -> enterAlwaysBehavior
                                        else -> exitUntilBehavior
                                    }

                                    KlickSurface(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(spacing.gutterLg),
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                                            KlickSegmentedControl(
                                                options = listOf(KlickTopBarSize.Medium, KlickTopBarSize.Large),
                                                selectedOption = collapsingSize,
                                                onOptionSelected = {
                                                    collapsingSize = it
                                                    topBarState.heightOffset = 0f
                                                },
                                                optionLabel = { if (it == KlickTopBarSize.Medium) "Medium" else "Large" },
                                                accent = KlickAccent.Blue,
                                            )
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                                                verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                                            ) {
                                                listOf("ExitUntilCollapsed", "EnterAlways", "Pinned").forEach { mode ->
                                                    KlickChip(
                                                        label = mode,
                                                        selected = behaviorLabel == mode,
                                                        selectedAccent = KlickAccent.Mint,
                                                        onClick = {
                                                            behaviorLabel = mode
                                                            topBarState.heightOffset = 0f
                                                            topBarState.contentOffset = 0f
                                                        },
                                                    )
                                                }
                                            }
                                            KlickSurface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(260.dp)
                                                    .nestedScroll(activeBehavior.nestedScrollConnection),
                                                backgroundColor = colors.canvas,
                                                shadowEnabled = false,
                                            ) {
                                                Column(modifier = Modifier.fillMaxSize()) {
                                                    KlickTopBar(
                                                        title = if (collapsingSize == KlickTopBarSize.Large) "Large 折叠标题" else "Medium 折叠标题",
                                                        size = collapsingSize,
                                                        subtitle = "折叠进度 ${(topBarState.collapsedFraction * 100).toInt()}%",
                                                        onNavigateBack = { onShowToast("点击折叠顶栏返回", KlickToastTone.Default) },
                                                        scrollBehavior = activeBehavior,
                                                        actions = {
                                                            KlickIconButton(
                                                                icon = KlickIcons.Search,
                                                                contentDescription = "搜索",
                                                                onClick = { onShowToast("点击折叠顶栏搜索", KlickToastTone.Default) },
                                                            )
                                                        },
                                                        modifier = Modifier.padding(horizontal = spacing.gutterSm),
                                                    )
                                                    LazyColumn(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .fillMaxWidth(),
                                                        contentPadding = PaddingValues(
                                                            start = spacing.gutterMd,
                                                            top = spacing.gutterSm,
                                                            end = spacing.gutterMd + KlickTheme.elevation.shadowOffset,
                                                            bottom = spacing.gutterMd + KlickTheme.elevation.shadowOffset,
                                                        ),
                                                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                                    ) {
                                                        items(12, key = { "collapse_row_$it" }) { idx ->
                                                            KlickListItem(
                                                                headline = "滚动列表项 #${idx + 1}",
                                                                supportingText = "上下拖动查看顶栏高度与字号机械吸附",
                                                                onClick = {},
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                DemoSection(title = "KlickNavBadge 导航角标（底栏与侧栏）") {
                                    KlickSurface(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(spacing.gutterLg),
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                                            KlickFloatingBottomBar(
                                                items = listOf(
                                                    KlickBottomBarItem("首页", KlickIcons.Widgets),
                                                    KlickBottomBarItem(
                                                        "消息",
                                                        KlickIcons.Inbox,
                                                        badge = KlickNavBadge.Count(navBadgeCount),
                                                    ),
                                                    KlickBottomBarItem(
                                                        "收藏",
                                                        KlickIcons.Bookmark,
                                                        badge = if (navBadgeShowDot) {
                                                            KlickNavBadge.Dot(tone = KlickBadgeTone.Primary)
                                                        } else {
                                                            KlickNavBadge.None
                                                        },
                                                    ),
                                                ),
                                                selectedIndex = demoBottomBarTab,
                                                onSelect = { demoBottomBarTab = it },
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                var railExpanded by remember { mutableStateOf(false) }
                                                KlickNavigationRail(
                                                    items = listOf(
                                                        KlickNavRailItem("首页", KlickIcons.Home),
                                                        KlickNavRailItem(
                                                            "通知",
                                                            KlickIcons.Inbox,
                                                            badge = KlickNavBadge.Count(navBadgeCount),
                                                        ),
                                                        KlickNavRailItem(
                                                            "发现",
                                                            KlickIcons.Star,
                                                            badge = if (navBadgeShowDot) {
                                                                KlickNavBadge.Dot(tone = KlickBadgeTone.Success)
                                                            } else {
                                                                KlickNavBadge.None
                                                            },
                                                        ),
                                                    ),
                                                    selectedIndex = demoRailTab,
                                                    onSelect = { demoRailTab = it },
                                                    expanded = railExpanded,
                                                    onExpandedChange = { railExpanded = it },
                                                    expandedWidth = 176.dp,
                                                )
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                                ) {
                                                    KlickText(
                                                        text = "当前计数：$navBadgeCount（<= 0 自动隐藏）",
                                                        style = KlickTextStyle.LabelMedium,
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                                                        KlickButton(
                                                            text = "+1",
                                                            variant = KlickButtonVariant.Surface,
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                            onClick = { navBadgeCount += 1 },
                                                        )
                                                        KlickButton(
                                                            text = "108",
                                                            variant = KlickButtonVariant.Accent,
                                                            accent = KlickAccent.Yellow,
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                            onClick = { navBadgeCount = 108 },
                                                        )
                                                        KlickButton(
                                                            text = "归零",
                                                            variant = KlickButtonVariant.Surface,
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                            onClick = { navBadgeCount = 0 },
                                                        )
                                                    }
                                                    KlickChip(
                                                        label = if (navBadgeShowDot) "红点角标：开" else "红点角标：关",
                                                        selected = navBadgeShowDot,
                                                        selectedAccent = KlickAccent.Mint,
                                                        onClick = { navBadgeShowDot = !navBadgeShowDot },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                var toolbarVertical by remember { mutableStateOf(false) }
                                var toolbarVibrant by remember { mutableStateOf(false) }
                                var toolbarBookmarked by remember { mutableStateOf(true) }
                                var toolbarFilterOn by remember { mutableStateOf(true) }
                                val toolbarScrollState = rememberKlickToolbarScrollState(initialExpanded = true)
                                val toolbarNestedScroll = rememberKlickToolbarNestedScrollConnection(toolbarScrollState)
                                val toolbarActions = remember(toolbarBookmarked, toolbarFilterOn) {
                                    listOf(
                                        KlickToolbarAction(
                                            icon = KlickIcons.Edit,
                                            contentDescription = "编辑",
                                            onClick = { onShowToast("工具栏：编辑", KlickToastTone.Default) },
                                        ),
                                        KlickToolbarAction(
                                            icon = KlickIcons.Bookmark,
                                            contentDescription = "收藏",
                                            selected = toolbarBookmarked,
                                            onClick = { toolbarBookmarked = !toolbarBookmarked },
                                        ),
                                        KlickToolbarAction(
                                            icon = KlickIcons.FilterList,
                                            contentDescription = "筛选",
                                            selected = toolbarFilterOn,
                                            onClick = { toolbarFilterOn = !toolbarFilterOn },
                                        ),
                                        KlickToolbarAction(
                                            icon = KlickIcons.Share,
                                            contentDescription = "分享",
                                            onClick = { onShowToast("工具栏：分享", KlickToastTone.Default) },
                                        ),
                                        KlickToolbarAction(
                                            icon = KlickIcons.Download,
                                            contentDescription = "导出副本",
                                            supportingText = "折叠在溢出菜单中",
                                            onClick = { onShowToast("溢出菜单：导出副本", KlickToastTone.Success) },
                                        ),
                                        KlickToolbarAction(
                                            icon = KlickIcons.Delete,
                                            contentDescription = "删除",
                                            destructive = true,
                                            onClick = { onShowToast("溢出菜单：删除", KlickToastTone.Error) },
                                        ),
                                    )
                                }

                                DemoSection(title = "KlickFloatingToolbar · KlickDockedToolbar 通用工具栏") {
                                    KlickSurface(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(spacing.gutterLg),
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                            ) {
                                                KlickChip(
                                                    label = if (toolbarVertical) "纵向排布" else "横向排布",
                                                    selected = toolbarVertical,
                                                    selectedAccent = KlickAccent.Blue,
                                                    onClick = { toolbarVertical = !toolbarVertical },
                                                )
                                                KlickChip(
                                                    label = if (toolbarVibrant) "Vibrant 强调色" else "Surface 标准",
                                                    selected = toolbarVibrant,
                                                    selectedAccent = KlickAccent.Mint,
                                                    onClick = { toolbarVibrant = !toolbarVibrant },
                                                )
                                                KlickChip(
                                                    label = if (toolbarScrollState.expanded) "胶囊已展开" else "已折叠至 FAB",
                                                    selected = !toolbarScrollState.expanded,
                                                    selectedAccent = KlickAccent.Yellow,
                                                    onClick = { toolbarScrollState.toggle() },
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(220.dp)
                                                    .background(colors.canvas, KlickTheme.shapes.small)
                                                    .nestedScroll(toolbarNestedScroll),
                                            ) {
                                                LazyColumn(
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentPadding = PaddingValues(
                                                        start = spacing.gutterMd,
                                                        top = spacing.gutterSm,
                                                        end = spacing.gutterMd,
                                                        bottom = 84.dp,
                                                    ),
                                                    verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                                                ) {
                                                    items(10) { idx ->
                                                        KlickListItem(
                                                            headline = "文档段落 #${idx + 1}",
                                                            supportingText = "上下滑动列表触发悬浮工具栏随滚动折叠/展开",
                                                            onClick = {},
                                                        )
                                                    }
                                                }
                                                KlickFloatingToolbar(
                                                    actions = toolbarActions,
                                                    expanded = toolbarScrollState.expanded,
                                                    orientation = if (toolbarVertical) {
                                                        KlickToolbarOrientation.Vertical
                                                    } else {
                                                        KlickToolbarOrientation.Horizontal
                                                    },
                                                    vibrant = toolbarVibrant,
                                                    accent = KlickAccent.Mint,
                                                    maxVisibleActions = if (toolbarVertical) 3 else 4,
                                                    modifier = Modifier
                                                        .align(
                                                            if (toolbarVertical) Alignment.CenterEnd else Alignment.BottomCenter,
                                                        )
                                                        .padding(spacing.gutterSm),
                                                    floatingActionButton = {
                                                        KlickFloatingActionButton(
                                                            icon = KlickIcons.Add,
                                                            contentDescription = "新建",
                                                            accent = KlickAccent.Yellow,
                                                            size = 48.dp,
                                                            onClick = {
                                                                if (!toolbarScrollState.expanded) {
                                                                    toolbarScrollState.expand()
                                                                }
                                                                onShowToast("点击工具栏附带 FAB", KlickToastTone.Success)
                                                            },
                                                        )
                                                    },
                                                )
                                            }
                                            KlickText(
                                                text = "KlickDockedToolbar（全宽底部停靠 · 居中主动作 + 溢出菜单）",
                                                style = KlickTextStyle.LabelSmall,
                                                muted = true,
                                            )
                                            KlickDockedToolbar(
                                                actions = toolbarActions,
                                                maxVisibleActions = 4,
                                                windowInsets = WindowInsets(0),
                                                primaryAction = {
                                                    KlickButton(
                                                        text = "新建",
                                                        leadingIcon = KlickIcons.Add,
                                                        variant = KlickButtonVariant.Accent,
                                                        accent = KlickAccent.Yellow,
                                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                                        onClick = { onShowToast("点击停靠工具栏主操作", KlickToastTone.Success) },
                                                    )
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                DemoSection(title = "KlickSearchView 全屏展开态搜索视图") {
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
                                                KlickText(
                                                    text = "全屏独立浮层搜索（含历史与筛选槽位）",
                                                    style = KlickTextStyle.TitleMedium,
                                                )
                                                KlickText(
                                                    text = "展开时自动隔离底层焦点与 TalkBack 子树，支持 BackHandler 返回关闭与 LazyColumn 结果流",
                                                    style = KlickTextStyle.LabelSmall,
                                                    muted = true,
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(spacing.gutterSm))
                                            KlickButton(
                                                text = "展开搜索",
                                                leadingIcon = KlickIcons.Search,
                                                variant = KlickButtonVariant.Primary,
                                                onClick = { searchViewState.expand() },
                                            )
                                        }
                                    }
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
                                DemoSection(title = "KlickNavigationDrawer 双侧侧边抽屉与骨架协同") {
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
                                                KlickText(text = "双侧抽屉 + KlickScaffold 全屏演示", style = KlickTextStyle.TitleMedium)
                                                KlickText(
                                                    text = "验证底栏与 FAB 共存底部安全区、滚动联动顶栏与全宽水平边距开关",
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
                            item {
                                DemoSection(title = "KlickPermanentNavigationDrawer 宽屏常驻侧边栏") {
                                    var permanentSide by remember { mutableStateOf(KlickDrawerSide.Start) }
                                    var permanentVisible by remember { mutableStateOf(true) }
                                    var permanentSelected by remember { mutableIntStateOf(0) }
                                    val permanentItems = listOf(
                                        "概览" to KlickIcons.Home,
                                        "文件" to KlickIcons.Folder,
                                        "设置" to KlickIcons.Settings,
                                    )
                                    KlickSurface(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(spacing.gutterLg),
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                KlickSegmentedControl(
                                                    options = listOf(KlickDrawerSide.Start, KlickDrawerSide.End),
                                                    selectedOption = permanentSide,
                                                    onOptionSelected = { permanentSide = it },
                                                    optionLabel = { if (it == KlickDrawerSide.Start) "左侧常驻" else "右侧面板" },
                                                    accent = KlickAccent.Blue,
                                                )
                                                KlickChip(
                                                    label = if (permanentVisible) "隐藏侧栏" else "显示侧栏",
                                                    selected = permanentVisible,
                                                    selectedAccent = KlickAccent.Yellow,
                                                    onClick = { permanentVisible = !permanentVisible },
                                                )
                                            }
                                            KlickSurface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(210.dp),
                                                backgroundColor = colors.canvas,
                                                shadowEnabled = false,
                                            ) {
                                                KlickPermanentNavigationDrawer(
                                                    side = permanentSide,
                                                    visible = permanentVisible,
                                                    drawerWidth = 148.dp,
                                                    maxDrawerWidthFraction = 0.5f,
                                                    minContentWidth = 120.dp,
                                                    shadowEnabled = true,
                                                    drawerWindowInsets = WindowInsets(0),
                                                    drawerContentPadding = PaddingValues(spacing.gutterSm),
                                                    drawerContent = {
                                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            permanentItems.forEachIndexed { idx, (title, icon) ->
                                                                KlickNavigationDrawerItem(
                                                                    label = title,
                                                                    icon = icon,
                                                                    selected = permanentSelected == idx,
                                                                    accent = KlickAccent.Yellow,
                                                                    onClick = { permanentSelected = idx },
                                                                )
                                                            }
                                                        }
                                                    },
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(spacing.gutterMd),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        KlickText(
                                                            text = "当前分区：${permanentItems[permanentSelected].first}",
                                                            style = KlickTextStyle.TitleMedium,
                                                        )
                                                    }
                                                }
                                            }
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
        },
    ) {
        if (searchViewState.query.isBlank() && searchHistory.isNotEmpty() && searchScope == "全部") {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = KlickTheme.elevation.shadowOffset + spacing.gutterLg),
            ) {
                itemsIndexed(searchHistory, key = { _, term -> "history:$term" }) { index, term ->
                    KlickSearchSuggestionItem(
                        suggestion = KlickSearchSuggestion(
                            title = term,
                            tag = "历史",
                            icon = KlickIcons.History,
                        ),
                        onClick = { searchViewState.updateQuery(term) },
                        onRemove = {
                            searchHistory = searchHistory.filterNot { it == term }
                        },
                        showDivider = index < searchHistory.lastIndex,
                    )
                }
            }
        } else if (filteredSearchResults.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(spacing.pageMargin),
                contentAlignment = Alignment.Center,
            ) {
                KlickEmptyState(
                    title = "未找到匹配组件",
                    subtitle = "尝试切换筛选分组或更换关键词",
                    icon = KlickIcons.Search,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = KlickTheme.elevation.shadowOffset + spacing.gutterLg),
            ) {
                itemsIndexed(filteredSearchResults, key = { _, item -> item.title }) { index, item ->
                    KlickSearchSuggestionItem(
                        suggestion = item,
                        onClick = {
                            searchViewState.updateQuery(item.title)
                            searchHistory = (listOf(item.title) + searchHistory.filterNot {
                                it.equals(item.title, ignoreCase = true)
                            }).take(8)
                            searchViewState.collapse()
                            onShowToast("已选中搜索结果：${item.title}", KlickToastTone.Success)
                        },
                        showDivider = index < filteredSearchResults.lastIndex,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScaffoldPreviewOverlay(onClose: () -> Unit) {
    val spacing = KlickTheme.spacing
    val toastState = rememberKlickToastHostState()
    val drawerState = rememberKlickNavigationDrawerState()
    val scaffoldListState = rememberLazyListState()
    val topBarScrolled by remember { derivedStateOf { scaffoldListState.canScrollBackward } }
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) }
    var activeFolder by remember { mutableStateOf("全部作品") }
    var onlyCached by remember { mutableStateOf(false) }
    var applyBarHorizontalMargin by remember { mutableStateOf(true) }

    val folders = remember {
        listOf(
            Triple("全部作品", KlickIcons.Home, "48 项"),
            Triple("本地收藏", KlickIcons.Folder, "12 项"),
            Triple("图集相册", KlickIcons.Image, "19 项"),
            Triple("偏好设置", KlickIcons.Settings, null),
        )
    }

    KlickNavigationDrawer(
        state = drawerState,
        startDrawerContent = {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickText(text = "主目录抽屉", style = KlickTextStyle.HeadlineMedium)
                    KlickIconButton(
                        icon = KlickIcons.Close,
                        contentDescription = "关闭抽屉",
                        size = 32.dp,
                        iconSize = 18.dp,
                        onClick = { scope.launch { drawerState.close() } },
                    )
                }
                KlickDivider()
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                    folders.forEach { (name, icon, badgeText) ->
                        KlickNavigationDrawerItem(
                            label = name,
                            icon = icon,
                            selected = activeFolder == name,
                            accent = KlickAccent.Yellow,
                            badge = badgeText?.let { text ->
                                { KlickStatusBadge(text = text, accent = KlickAccent.Mint) }
                            },
                            onClick = {
                                activeFolder = name
                                scope.launch {
                                    drawerState.close()
                                    toastState.showToast("已切换到：$name", KlickToastTone.Default)
                                }
                            },
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                KlickButton(
                    text = "退出全屏预览",
                    variant = KlickButtonVariant.Surface,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onClose,
                )
            }
        },
        endDrawerContent = {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickText(text = "筛选面板 (End)", style = KlickTextStyle.HeadlineMedium)
                    KlickIconButton(
                        icon = KlickIcons.Close,
                        contentDescription = "关闭筛选",
                        size = 32.dp,
                        iconSize = 18.dp,
                        onClick = { scope.launch { drawerState.close() } },
                    )
                }
                KlickDivider()
                KlickSettingRow(
                    title = "仅看已缓存",
                    subtitle = if (onlyCached) "已过滤未缓存项" else "显示全部条目",
                    icon = KlickIcons.FilterList,
                    accent = KlickAccent.Mint,
                ) {
                    KlickSwitch(
                        checked = onlyCached,
                        onCheckedChange = { onlyCached = it },
                        checkedAccent = KlickAccent.Mint,
                    )
                }
                KlickSettingRow(
                    title = "顶栏/底栏水平边距",
                    subtitle = if (applyBarHorizontalMargin) "默认应用 pageMargin" else "全宽贴边模式",
                    icon = KlickIcons.Tune,
                    accent = KlickAccent.Yellow,
                ) {
                    KlickSwitch(
                        checked = applyBarHorizontalMargin,
                        onCheckedChange = { applyBarHorizontalMargin = it },
                        checkedAccent = KlickAccent.Yellow,
                    )
                }
                KlickButton(
                    text = "切换至 Start 抽屉",
                    variant = KlickButtonVariant.Accent,
                    accent = KlickAccent.Blue,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { scope.launch { drawerState.open(KlickDrawerSide.Start) } },
                )
            }
        },
    ) {
        KlickScaffold(
            contentWindowInsets = WindowInsets(0),
            applyTopBarHorizontalMargin = applyBarHorizontalMargin,
            applyBottomBarHorizontalMargin = applyBarHorizontalMargin,
            topBar = {
                Box(modifier = Modifier.statusBarsPadding()) {
                    KlickTopBar(
                        title = activeFolder,
                        subtitle = if (topBarScrolled) "列表已滚动" else "下拉或浏览全部条目",
                        scrolled = topBarScrolled,
                        onNavigateBack = onClose,
                        actions = {
                            KlickIconButton(
                                icon = KlickIcons.Menu,
                                contentDescription = "打开主目录抽屉",
                                onClick = { scope.launch { drawerState.toggle(KlickDrawerSide.Start) } },
                            )
                            KlickIconButton(
                                icon = KlickIcons.FilterList,
                                contentDescription = "打开右侧筛选抽屉",
                                onClick = { scope.launch { drawerState.toggle(KlickDrawerSide.End) } },
                            )
                        },
                    )
                }
            },
            bottomBar = {
                Box(modifier = Modifier.navigationBarsPadding()) {
                    KlickFloatingBottomBar(
                        items = listOf(
                            KlickBottomBarItem("目录", KlickIcons.Widgets),
                            KlickBottomBarItem("文件", KlickIcons.Folder, badge = KlickNavBadge.Count(4)),
                            KlickBottomBarItem("收藏", KlickIcons.Bookmark, badge = KlickNavBadge.Dot()),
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
                            toastState.showToast("Toast 自动避让底栏与 FAB", KlickToastTone.Success)
                        }
                    },
                )
            },
            toastHostState = toastState,
        ) { innerPadding ->
            val itemsToShow = remember(onlyCached) {
                (1..12).filter { !onlyCached || it % 2 == 0 }
            }
            LazyColumn(
                state = scaffoldListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = spacing.pageMargin,
                    top = innerPadding.calculateTopPadding() + spacing.gutterXs,
                    end = spacing.pageMargin,
                    bottom = innerPadding.calculateBottomPadding(),
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                items(itemsToShow) { idx ->
                    KlickListItem(
                        headline = "$activeFolder · 条目 #$idx (Tab ${tab + 1})",
                        supportingText = "左/右边缘向内滑动可拉出双侧抽屉，返回键优先关闭抽屉",
                        onClick = {},
                    )
                }
            }
        }
    }
}
