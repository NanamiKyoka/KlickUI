package com.nanami.klickui.sample.demos

import android.content.res.Configuration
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickCheckbox
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.controls.KlickSegmentedControl
import com.nanami.klickui.components.display.KlickEmptyState
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.components.lists.KlickPullRefresh
import com.nanami.klickui.components.lists.KlickVerticalFastScroller
import com.nanami.klickui.components.navigation.KlickBottomActionItem
import com.nanami.klickui.components.navigation.KlickBottomActionMenu
import com.nanami.klickui.components.navigation.KlickTopBar
import com.nanami.klickui.components.navigation.KlickTopBarMode
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.sample.SampleShadowSafeAnimatedContent
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.klickRevealOrigin
import com.nanami.klickui.theme.rememberKlickRevealOriginAnchor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Immutable
private data class LongListChapterItem(
    val id: Int,
    val group: String,
    val title: String,
    val subtitle: String,
    val starred: Boolean = false,
    val cached: Boolean = false,
)

private enum class LongListLayoutMode(val label: String) {
    List("列表"),
    Grid("网格"),
}

private fun buildSampleChapters(): List<LongListChapterItem> {
    val groups = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J")
    val titles = listOf(
        "旅途的序章",
        "北境之风",
        "星尘遗迹",
        "林间营火",
        "古老契约",
        "钟塔回响",
    )
    return buildList {
        var index = 1
        groups.forEach { group ->
            titles.forEachIndexed { offset, title ->
                add(
                    LongListChapterItem(
                        id = index,
                        group = group,
                        title = "$group-${offset + 1} · 第 ${index.toString().padStart(2, '0')} 话 $title",
                        subtitle = "分组 $group · ${18 + (index % 15)} 页 · ${if (index % 4 == 0) "已缓存" else "在线章节"}",
                        starred = index % 7 == 0,
                        cached = index % 4 == 0,
                    ),
                )
                index += 1
            }
        }
    }
}

@Composable
fun LongListAndBatchDemo(
    darkTheme: Boolean,
    onToggleTheme: (Offset?) -> Unit,
    onNavigateBack: () -> Unit,
    onShowToast: (String, KlickToastTone) -> Unit,
    onShowActionToast: (String, KlickToastTone, String?, (() -> Unit)?) -> Unit,
    maxContentWidth: Dp = Dp.Unspecified,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val scope = rememberCoroutineScope()
    val themeOrigin = rememberKlickRevealOriginAnchor()

    var chapters by remember { mutableStateOf(buildSampleChapters()) }
    var topBarMode by remember { mutableStateOf(KlickTopBarMode.Title) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf(emptySet<Int>()) }
    var layoutMode by remember { mutableStateOf(LongListLayoutMode.List) }
    var isRefreshing by remember { mutableStateOf(false) }
    var syncCount by remember { mutableIntStateOf(1) }

    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()

    val isActionMode = topBarMode == KlickTopBarMode.Action
    BackHandler(enabled = topBarMode != KlickTopBarMode.Title) {
        if (topBarMode == KlickTopBarMode.Search) {
            searchQuery = ""
        } else if (topBarMode == KlickTopBarMode.Action) {
            selectedIds = emptySet()
        }
        topBarMode = KlickTopBarMode.Title
    }
    val visibleChapters = remember(chapters, topBarMode, searchQuery) {
        val trimmed = searchQuery.trim()
        if (topBarMode == KlickTopBarMode.Search && trimmed.isNotEmpty()) {
            chapters.filter {
                it.title.contains(trimmed, ignoreCase = true) ||
                    it.group.contains(trimmed, ignoreCase = true)
            }
        } else {
            chapters
        }
    }

    val widthConstraint = if (maxContentWidth != Dp.Unspecified) {
        Modifier.widthIn(max = maxContentWidth)
    } else {
        Modifier
    }

    fun triggerRefresh() {
        if (isRefreshing) return
        scope.launch {
            isRefreshing = true
            delay(1100L)
            syncCount += 1
            chapters = chapters.mapIndexed { idx, item ->
                if (idx == 0) {
                    item.copy(subtitle = "分组 ${item.group} · 刚刚同步 (第 $syncCount 次)")
                } else {
                    item
                }
            }
            isRefreshing = false
            onShowToast("已刷新 ${chapters.size} 个章节 · 第 $syncCount 次同步", KlickToastTone.Success)
        }
    }

    fun enterActionMode(initialId: Int? = null) {
        if (initialId != null) {
            selectedIds = selectedIds + initialId
        }
        topBarMode = KlickTopBarMode.Action
    }

    fun toggleSelection(id: Int) {
        selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
    }

    val batchActions = remember(selectedIds, visibleChapters, chapters) {
        val hasSelection = selectedIds.isNotEmpty()
        listOf(
            KlickBottomActionItem(
                label = "标星",
                icon = KlickIcons.Star,
                enabled = hasSelection,
                highlighted = hasSelection,
                onClick = {
                    val targets = selectedIds
                    chapters = chapters.map { if (it.id in targets) it.copy(starred = !it.starred) else it }
                    onShowToast("已切换 ${targets.size} 项标星状态", KlickToastTone.Success)
                },
            ),
            KlickBottomActionItem(
                label = "缓存",
                icon = KlickIcons.Download,
                enabled = hasSelection,
                onClick = {
                    val targets = selectedIds
                    chapters = chapters.map { if (it.id in targets) it.copy(cached = true) else it }
                    selectedIds = emptySet()
                    topBarMode = KlickTopBarMode.Title
                    onShowToast("已缓存 ${targets.size} 个章节", KlickToastTone.Success)
                },
            ),
            KlickBottomActionItem(
                label = "分享",
                icon = KlickIcons.Share,
                enabled = selectedIds.size in 1..10,
                onClick = {
                    onShowToast("已生成 ${selectedIds.size} 个章节分享链接", KlickToastTone.Default)
                },
            ),
            KlickBottomActionItem(
                label = "全选",
                icon = KlickIcons.SelectAll,
                supportingText = "选中当前列表全部可见项",
                onClick = {
                    selectedIds = visibleChapters.map { it.id }.toSet()
                },
            ),
            KlickBottomActionItem(
                label = "反选",
                icon = KlickIcons.Flip,
                supportingText = "翻转当前选中状态",
                onClick = {
                    val visibleSet = visibleChapters.map { it.id }.toSet()
                    selectedIds = visibleSet - selectedIds
                },
            ),
            KlickBottomActionItem(
                label = "删除",
                icon = KlickIcons.Delete,
                enabled = hasSelection,
                destructive = true,
                supportingText = "移出队列并支持通过 Toast 撤销",
                onClick = {
                    val snapshot = chapters
                    val removed = selectedIds
                    chapters = chapters.filterNot { it.id in removed }
                    selectedIds = emptySet()
                    topBarMode = KlickTopBarMode.Title
                    onShowActionToast(
                        "已移除 ${removed.size} 个章节",
                        KlickToastTone.Default,
                        "撤销",
                    ) {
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
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .then(widthConstraint)
                    .fillMaxWidth()
                    .padding(horizontal = spacing.pageMargin, vertical = spacing.gutterSm),
            ) {
                KlickTopBar(
                    title = "长列表与批量",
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
                            contentDescription = "搜索章节",
                            onClick = { topBarMode = KlickTopBarMode.Search },
                        )
                        KlickIconButton(
                            icon = KlickIcons.SelectAll,
                            contentDescription = "进入多选模式",
                            onClick = { enterActionMode() },
                        )
                        KlickIconButton(
                            icon = if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = if (darkTheme) "切换浅色模式" else "切换深色模式",
                            modifier = Modifier.klickRevealOrigin(themeOrigin),
                            onClick = { onToggleTheme(themeOrigin.centerInRoot) },
                        )
                    },
                    searchPlaceholder = "筛选章节标题或分组 A-J...",
                    searchAutoFocus = false,
                    onSelectAll = {
                        selectedIds = visibleChapters.map { it.id }.toSet()
                    },
                    onInvertSelection = {
                        val visibleSet = visibleChapters.map { it.id }.toSet()
                        selectedIds = visibleSet - selectedIds
                    },
                )
            }

            Column(
                modifier = Modifier
                    .then(widthConstraint)
                    .fillMaxWidth()
                    .padding(horizontal = spacing.pageMargin)
                    .padding(bottom = spacing.gutterSm),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickSegmentedControl(
                        options = LongListLayoutMode.entries,
                        selectedOption = layoutMode,
                        onOptionSelected = { layoutMode = it },
                        optionLabel = { it.label },
                        modifier = Modifier.weight(1f),
                    )
                    KlickStatusBadge(
                        text = if (isRefreshing) "同步中" else "${visibleChapters.size} 项",
                        accent = if (isRefreshing) KlickAccent.Mint else KlickAccent.Yellow,
                        showDot = isRefreshing,
                    )
                }
                KlickText(
                    text = "下拉触发刷新 · 拖动右侧滑块按首字母定位 · 长按条目进入多选与底部批量栏",
                    style = KlickTextStyle.LabelSmall,
                    muted = true,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            KlickDivider(thickness = 1.dp, color = colors.divider)
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .then(widthConstraint)
                .fillMaxWidth(),
        ) {
            val listBottomPadding = if (isActionMode) 108.dp else 20.dp
            val scrollerBottomPadding = if (isActionMode) 96.dp else 12.dp

            KlickPullRefresh(
                isRefreshing = isRefreshing,
                onRefresh = ::triggerRefresh,
                enabled = !isActionMode,
                accent = KlickAccent.Yellow,
                modifier = Modifier.fillMaxSize(),
            ) {
                if (visibleChapters.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(spacing.pageMargin),
                        contentAlignment = Alignment.Center,
                    ) {
                        KlickEmptyState(
                            title = "暂无匹配章节",
                            subtitle = "可清空筛选条件或重置演示列表数据",
                            icon = KlickIcons.Inbox,
                            actionText = "重置数据",
                            onAction = {
                                searchQuery = ""
                                chapters = buildSampleChapters()
                            },
                        )
                    }
                } else {
                    SampleShadowSafeAnimatedContent(
                        targetState = layoutMode,
                        transitionSpec = {
                            fadeIn(KlickMotion.tabSwitchSpec()) togetherWith fadeOut(KlickMotion.tabSwitchSpec())
                        },
                        label = "longListLayoutMode",
                    ) { mode ->
                        when (mode) {
                            LongListLayoutMode.List -> {
                                KlickVerticalFastScroller(
                                    listState = listState,
                                    bubbleLabel = { idx ->
                                        visibleChapters.getOrNull(idx)?.let { "${it.group} · #${it.id}" }
                                    },
                                    accent = KlickAccent.Yellow,
                                    contentPadding = PaddingValues(top = 8.dp, bottom = scrollerBottomPadding),
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    LazyColumn(
                                        state = listState,
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            start = spacing.pageMargin,
                                            top = spacing.gutterMd,
                                            end = spacing.pageMargin + 10.dp,
                                            bottom = listBottomPadding,
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                    ) {
                                        items(
                                            items = visibleChapters,
                                            key = { it.id },
                                        ) { chapter ->
                                            val isSelected = isActionMode && chapter.id in selectedIds
                                            KlickListItem(
                                                headline = chapter.title,
                                                supportingText = chapter.subtitle,
                                                selected = isSelected,
                                                leading = if (isActionMode) {
                                                    {
                                                        KlickCheckbox(
                                                            checked = isSelected,
                                                            onCheckedChange = { toggleSelection(chapter.id) },
                                                        )
                                                    }
                                                } else {
                                                    null
                                                },
                                                trailing = {
                                                    if (chapter.starred) {
                                                        KlickStatusBadge(
                                                            text = "星标",
                                                            accent = KlickAccent.Yellow,
                                                        )
                                                    }
                                                    if (chapter.cached) {
                                                        KlickStatusBadge(
                                                            text = "离线",
                                                            accent = KlickAccent.Mint,
                                                        )
                                                    }
                                                },
                                                onClick = {
                                                    if (isActionMode) {
                                                        toggleSelection(chapter.id)
                                                    } else {
                                                        onShowToast("阅读：${chapter.title}", KlickToastTone.Default)
                                                    }
                                                },
                                                onLongClick = {
                                                    enterActionMode(chapter.id)
                                                },
                                            )
                                        }
                                    }
                                }
                            }

                            LongListLayoutMode.Grid -> {
                                KlickVerticalFastScroller(
                                    gridState = gridState,
                                    bubbleLabel = { idx ->
                                        visibleChapters.getOrNull(idx)?.let { "${it.group} · #${it.id}" }
                                    },
                                    accent = KlickAccent.Mint,
                                    contentPadding = PaddingValues(top = 8.dp, bottom = scrollerBottomPadding),
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        state = gridState,
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            start = spacing.pageMargin,
                                            top = spacing.gutterMd,
                                            end = spacing.pageMargin + 10.dp,
                                            bottom = listBottomPadding,
                                        ),
                                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                    ) {
                                        items(
                                            items = visibleChapters,
                                            key = { it.id },
                                        ) { chapter ->
                                            val isSelected = isActionMode && chapter.id in selectedIds
                                            val cardBg = if (isSelected) colors.primary else colors.surface
                                            val cardFg = colors.contentColorFor(cardBg)
                                            KlickSurface(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = KlickTheme.shapes.medium,
                                                backgroundColor = cardBg,
                                                contentColor = cardFg,
                                                borderColor = colors.borderColorFor(cardBg),
                                                onClick = {
                                                    if (isActionMode) {
                                                        toggleSelection(chapter.id)
                                                    } else {
                                                        onShowToast("阅读：${chapter.title}", KlickToastTone.Default)
                                                    }
                                                },
                                                onLongClick = {
                                                    enterActionMode(chapter.id)
                                                },
                                                contentPadding = PaddingValues(spacing.gutterMd),
                                            ) {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        KlickStatusBadge(
                                                            text = "组 ${chapter.group}",
                                                            accent = if (chapter.cached) KlickAccent.Mint else KlickAccent.Blue,
                                                        )
                                                        if (isActionMode) {
                                                            KlickCheckbox(
                                                                checked = isSelected,
                                                                onCheckedChange = { toggleSelection(chapter.id) },
                                                            )
                                                        } else if (chapter.starred) {
                                                            KlickStatusBadge(
                                                                text = "★",
                                                                accent = KlickAccent.Yellow,
                                                            )
                                                        }
                                                    }
                                                    KlickText(
                                                        text = chapter.title,
                                                        style = KlickTextStyle.TitleMedium,
                                                        color = cardFg,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    KlickText(
                                                        text = chapter.subtitle,
                                                        style = KlickTextStyle.LabelSmall,
                                                        color = if (isSelected) {
                                                            cardFg.copy(alpha = 0.8f)
                                                        } else {
                                                            colors.onSurfaceMuted
                                                        },
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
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

            KlickBottomActionMenu(
                items = batchActions,
                visible = isActionMode,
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

@Preview(name = "LongListAndBatchDemo Light", showBackground = true)
@Composable
private fun LongListAndBatchDemoLightPreview() {
    KlickTheme(darkTheme = false) {
        LongListAndBatchDemo(
            darkTheme = false,
            onToggleTheme = {},
            onNavigateBack = {},
            onShowToast = { _, _ -> },
            onShowActionToast = { _, _, _, _ -> },
        )
    }
}

@Preview(
    name = "LongListAndBatchDemo Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun LongListAndBatchDemoDarkPreview() {
    KlickTheme(darkTheme = true) {
        LongListAndBatchDemo(
            darkTheme = true,
            onToggleTheme = {},
            onNavigateBack = {},
            onShowToast = { _, _ -> },
            onShowActionToast = { _, _, _, _ -> },
        )
    }
}
