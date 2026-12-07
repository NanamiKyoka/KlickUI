package com.klickui.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.klickui.components.KlickBentoCard
import com.klickui.components.KlickBottomBarItem
import com.klickui.components.KlickButton
import com.klickui.components.KlickButtonVariant
import com.klickui.components.KlickCard
import com.klickui.components.KlickDialog
import com.klickui.components.KlickFloatingBottomBar
import com.klickui.components.KlickIconButton
import com.klickui.components.KlickModalBottomSheet
import com.klickui.components.KlickSearchBar
import com.klickui.components.KlickText
import com.klickui.components.KlickTextStyle
import com.klickui.components.KlickToast
import com.klickui.components.KlickToolCard
import com.klickui.theme.KlickTheme
import kotlinx.coroutines.delay

@Composable
fun KlickDemoApp(
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showRecentSheet by remember { mutableStateOf(false) }
    var showClearRecentDialog by remember { mutableStateOf(false) }

    val recentToolIds = remember {
        mutableStateListOf<String>().apply { addAll(SampleCatalog.defaultRecentIds) }
    }
    val favoriteToolIds = remember {
        mutableStateListOf<String>().apply { addAll(SampleCatalog.defaultFavoriteIds) }
    }

    var toastMessage by remember { mutableStateOf<String?>(null) }
    var toastSeq by remember { mutableIntStateOf(0) }
    var toastVisible by remember { mutableStateOf(false) }

    LaunchedEffect(toastSeq) {
        if (toastSeq > 0) {
            toastVisible = true
            delay(1800L)
            toastVisible = false
        }
    }

    fun showToast(message: String) {
        toastMessage = message
        toastSeq += 1
    }

    fun launchTool(tool: UtilityTool) {
        recentToolIds.remove(tool.id)
        recentToolIds.add(0, tool.id)
        if (recentToolIds.size > 6) {
            recentToolIds.removeAt(recentToolIds.lastIndex)
        }
        showRecentSheet = false
        showToast("已打开：${tool.name}")
    }

    val navItems = remember {
        listOf(
            KlickBottomBarItem("工具", Icons.Outlined.GridView),
            KlickBottomBarItem("收藏", Icons.Outlined.Bookmark),
            KlickBottomBarItem("最近", Icons.Outlined.History),
            KlickBottomBarItem("我的", Icons.Outlined.Person),
        )
    }

    val headerTitle = when (selectedTab) {
        1 -> "我的收藏"
        3 -> "组件实验室"
        else -> "全能工具箱"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = spacing.pageMargin,
                top = spacing.gutterLg,
                end = spacing.pageMargin,
                bottom = 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.section),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(
                            text = headerTitle,
                            style = KlickTextStyle.HeadlineLargeMobile,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                            KlickIconButton(
                                icon = if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = if (darkTheme) "切换浅色模式" else "切换深色模式",
                                onClick = onToggleTheme,
                            )
                            KlickIconButton(
                                icon = Icons.Outlined.History,
                                contentDescription = "最近使用",
                                onClick = { showRecentSheet = true },
                            )
                        }
                    }

                    if (selectedTab == 0) {
                        val suggestions = remember(searchQuery) {
                            val trimmed = searchQuery.trim()
                            if (trimmed.isEmpty()) {
                                emptyList()
                            } else {
                                SampleCatalog.allTools
                                    .map { it.name }
                                    .filter { it.contains(trimmed, ignoreCase = true) && it != trimmed }
                                    .distinct()
                                    .take(4)
                            }
                        }
                        KlickSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "搜索 100+ 实用工具...",
                            suggestions = suggestions,
                            onSuggestionClick = { searchQuery = it },
                        )
                    }
                }
            }

            when (selectedTab) {
                1 -> {
                    item {
                        FavoritesSection(
                            favoriteIds = favoriteToolIds,
                            onLaunchTool = ::launchTool,
                            onToggleFavorite = { tool ->
                                if (favoriteToolIds.contains(tool.id)) {
                                    favoriteToolIds.remove(tool.id)
                                    showToast("已取消收藏：${tool.name}")
                                } else {
                                    favoriteToolIds.add(tool.id)
                                    showToast("已收藏：${tool.name}")
                                }
                            },
                        )
                    }
                }

                3 -> {
                    item {
                        ComponentGalleryTab(
                            darkTheme = darkTheme,
                            onToggleTheme = onToggleTheme,
                            onOpenRecentSheet = { showRecentSheet = true },
                            onShowToast = ::showToast,
                        )
                    }
                }

                else -> {
                    val trimmedQuery = searchQuery.trim()
                    if (trimmedQuery.isEmpty()) {
                        item {
                            BentoQuickSection(onLaunchTool = ::launchTool)
                        }
                    }

                    val filteredCategories = SampleCatalog.categories.mapNotNull { category ->
                        val matching = if (trimmedQuery.isEmpty()) {
                            category.tools
                        } else {
                            category.tools.filter { it.name.contains(trimmedQuery, ignoreCase = true) }
                        }
                        if (matching.isEmpty()) null else category.copy(tools = matching)
                    }

                    if (filteredCategories.isEmpty()) {
                        item {
                            KlickCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                                ) {
                                    KlickText(
                                        text = "未找到匹配工具",
                                        style = KlickTextStyle.LabelLarge,
                                        textAlign = TextAlign.Center,
                                    )
                                    KlickText(
                                        text = "试试搜索“计算器”或“PDF”",
                                        style = KlickTextStyle.BodyMedium,
                                        muted = true,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    } else {
                        filteredCategories.forEach { category ->
                            item(key = category.title) {
                                ToolCategorySection(
                                    category = category,
                                    onLaunchTool = ::launchTool,
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            KlickToast(
                message = toastMessage,
                visible = toastVisible,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp),
            )

            KlickFloatingBottomBar(
                items = navItems,
                selectedIndex = selectedTab,
                onSelect = { index ->
                    if (index == 2) {
                        showRecentSheet = true
                    } else {
                        selectedTab = index
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            )
        }
    }

    val recentTools = recentToolIds.mapNotNull { id -> SampleCatalog.allTools.find { it.id == id } }
    KlickModalBottomSheet(
        visible = showRecentSheet,
        onDismissRequest = { showRecentSheet = false },
        title = "最近使用",
        footer = if (recentTools.isNotEmpty()) {
            {
                KlickButton(
                    text = "清空记录",
                    variant = KlickButtonVariant.Surface,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    onClick = { showClearRecentDialog = true },
                )
            }
        } else {
            null
        },
    ) {
        if (recentTools.isEmpty()) {
            KlickText(
                text = "暂无最近使用记录，点击任意工具即可添加到此处。",
                style = KlickTextStyle.BodyMedium,
                muted = true,
            )
        } else {
            ToolThreeColumnGrid(
                tools = recentTools.take(3),
                compact = true,
                onLaunchTool = ::launchTool,
            )
        }
    }

    KlickDialog(
        visible = showClearRecentDialog,
        onDismissRequest = { showClearRecentDialog = false },
        title = "清空最近使用记录？",
        confirmText = "确认清空",
        dismissText = "保留",
        isDestructive = true,
        onConfirm = {
            recentToolIds.clear()
            showClearRecentDialog = false
            showRecentSheet = false
            showToast("已清空最近使用记录")
        },
    ) {
        KlickText(
            text = "清空后将无法恢复历史工具快捷入口。",
            style = KlickTextStyle.BodyMedium,
            muted = true,
        )
    }
}

@Composable
private fun BentoQuickSection(
    onLaunchTool: (UtilityTool) -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val bento = SampleCatalog.bentoTools

    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
        KlickText(text = "高频快捷", style = KlickTextStyle.HeadlineMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            KlickBentoCard(
                title = bento[0].name,
                icon = bento[0].icon,
                accentColor = bento[0].tone.resolveColor(colors),
                showArrow = bento[0].showArrow,
                onClick = { onLaunchTool(bento[0]) },
                modifier = Modifier.weight(7f),
            )
            KlickBentoCard(
                title = bento[1].name,
                icon = bento[1].icon,
                accentColor = bento[1].tone.resolveColor(colors),
                showArrow = bento[1].showArrow,
                onClick = { onLaunchTool(bento[1]) },
                modifier = Modifier.weight(5f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            KlickBentoCard(
                title = bento[2].name,
                icon = bento[2].icon,
                accentColor = bento[2].tone.resolveColor(colors),
                showArrow = bento[2].showArrow,
                onClick = { onLaunchTool(bento[2]) },
                modifier = Modifier.weight(5f),
            )
            KlickBentoCard(
                title = bento[3].name,
                icon = bento[3].icon,
                accentColor = bento[3].tone.resolveColor(colors),
                showArrow = bento[3].showArrow,
                onClick = { onLaunchTool(bento[3]) },
                modifier = Modifier.weight(7f),
            )
        }
    }
}

@Composable
private fun ToolCategorySection(
    category: ToolCategory,
    onLaunchTool: (UtilityTool) -> Unit,
) {
    val spacing = KlickTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
        KlickText(text = category.title, style = KlickTextStyle.HeadlineMedium)
        ToolThreeColumnGrid(
            tools = category.tools,
            compact = false,
            onLaunchTool = onLaunchTool,
        )
    }
}

@Composable
private fun ToolThreeColumnGrid(
    tools: List<UtilityTool>,
    compact: Boolean,
    onLaunchTool: (UtilityTool) -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val gap = if (compact) spacing.gutterSm else spacing.gutterMd

    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        tools.chunked(3).forEach { rowTools ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                rowTools.forEach { tool ->
                    KlickToolCard(
                        title = tool.name,
                        icon = tool.icon,
                        iconContainerColor = tool.tone.resolveColor(colors),
                        iconContentColor = if (tool.tone == AccentTone.Yellow) {
                            colors.onAccent
                        } else {
                            colors.onAccentIcon
                        },
                        badgeSize = if (compact) 36.dp else 40.dp,
                        iconSize = if (compact) 20.dp else 22.dp,
                        contentPadding = PaddingValues(gap),
                        titleStyle = if (compact) KlickTextStyle.LabelSmall else KlickTextStyle.LabelMedium,
                        onClick = { onLaunchTool(tool) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(3 - rowTools.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FavoritesSection(
    favoriteIds: List<String>,
    onLaunchTool: (UtilityTool) -> Unit,
    onToggleFavorite: (UtilityTool) -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val favoriteTools = favoriteIds.mapNotNull { id -> SampleCatalog.allTools.find { it.id == id } }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
        KlickText(text = "常用收藏", style = KlickTextStyle.HeadlineMedium)
        if (favoriteTools.isEmpty()) {
            KlickCard(modifier = Modifier.fillMaxWidth()) {
                KlickText(
                    text = "暂无收藏工具，请从下方工具列表中添加。",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
        } else {
            ToolThreeColumnGrid(
                tools = favoriteTools,
                compact = false,
                onLaunchTool = onLaunchTool,
            )
        }

        Spacer(modifier = Modifier.height(spacing.gutterSm))
        KlickText(text = "管理收藏", style = KlickTextStyle.HeadlineMedium)
        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
            SampleCatalog.allTools.take(8).forEach { tool ->
                val isFavorite = favoriteIds.contains(tool.id)
                KlickCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = spacing.gutterMd, vertical = spacing.gutterSm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(text = tool.name, style = KlickTextStyle.LabelLarge)
                        KlickButton(
                            text = if (isFavorite) "已收藏" else "加入收藏",
                            variant = if (isFavorite) KlickButtonVariant.Accent else KlickButtonVariant.Surface,
                            accentColor = colors.accentYellow,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            onClick = { onToggleFavorite(tool) },
                        )
                    }
                }
            }
        }
    }
}
