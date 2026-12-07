package com.klickui.sample.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.klickui.components.KlickAlertDialog
import com.klickui.components.KlickAlertDialogContent
import com.klickui.components.KlickBottomBarItem
import com.klickui.components.KlickBottomDrawer
import com.klickui.components.KlickBottomDrawerContent
import com.klickui.components.KlickButton
import com.klickui.components.KlickButtonVariant
import com.klickui.components.KlickFloatingBottomBar
import com.klickui.components.KlickIconBadge
import com.klickui.components.KlickIconButton
import com.klickui.components.KlickModalDialog
import com.klickui.components.KlickModalDialogContent
import com.klickui.components.KlickSearchBar
import com.klickui.components.KlickSearchSuggestion
import com.klickui.components.KlickSurface
import com.klickui.components.KlickSwitch
import com.klickui.components.KlickText
import com.klickui.components.KlickTextStyle
import com.klickui.components.KlickToastBanner
import com.klickui.components.KlickToastTone
import com.klickui.components.KlickTopBar
import com.klickui.icons.KlickIcons
import com.klickui.sample.CatalogCategoryEntry
import com.klickui.theme.KlickAccent
import com.klickui.theme.KlickTheme

@Composable
fun NavigationDemo(
    dockVisible: Boolean,
    onToggleDockVisible: () -> Unit,
    onShowToast: (String, KlickToastTone) -> Unit,
) {
    val spacing = KlickTheme.spacing
    var query by remember { mutableStateOf("Dropdown") }
    var previewTab by remember { mutableIntStateOf(0) }
    var showSuggestions by remember { mutableStateOf(true) }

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
                        title = "二级组件页",
                        onNavigateBack = { onShowToast("点击返回", KlickToastTone.Default) },
                        actions = {
                            KlickIconButton(
                                icon = KlickIcons.Bookmark,
                                contentDescription = "收藏",
                                onClick = { onShowToast("收藏组件", KlickToastTone.Success) },
                            )
                        },
                    )
                }
            }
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
    }
}

@Composable
fun OverlaysDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val spacing = KlickTheme.spacing
    var showModal by remember { mutableStateOf(false) }
    var showAlert by remember { mutableStateOf(false) }
    var showDrawer by remember { mutableStateOf(false) }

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
            title = "KlickToastBanner 多状态提示",
            subtitle = "硬投影悬浮胶囊提示条",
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
        title = "标准确认弹窗",
        subtitle = "modal-enter 200ms · modal-exit 150ms",
        onConfirm = {
            showModal = false
            onShowToast("已确认标准弹窗", KlickToastTone.Success)
        },
    ) {
        KlickText(
            text = "点击外部遮罩、关闭按钮或操作键均触发 150ms 机械退场。",
            style = KlickTextStyle.BodyMedium,
        )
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
        title = "组件参数抽屉",
        subtitle = "向下拖拽超过 96dp 即可关闭",
        footer = {
            KlickButton(
                text = "完成",
                variant = KlickButtonVariant.Primary,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    showDrawer = false
                    onShowToast("已收起抽屉", KlickToastTone.Success)
                },
            )
        },
    ) {
        KlickText(
            text = "顶部保留 1.5.dp 描边与硬朗指示条，入场 200ms / 退场 150ms。",
            style = KlickTextStyle.BodyMedium,
            muted = true,
        )
    }
}

@Composable
fun PlannedCategoryDemo(entry: CatalogCategoryEntry) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        KlickSurface(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = entry.accent.resolve(colors),
            borderColor = colors.outlineAccent,
            contentPadding = PaddingValues(spacing.gutterLg),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KlickIconBadge(
                    icon = entry.icon,
                    backgroundColor = colors.accentBadgeBackground,
                    iconTint = colors.onAccentIcon,
                )
                Spacer(modifier = Modifier.width(spacing.gutterMd))
                Column(modifier = Modifier.weight(1f)) {
                    KlickText(
                        text = "${entry.title} · 架构占位",
                        style = KlickTextStyle.HeadlineMedium,
                        color = colors.contentColorFor(entry.accent.resolve(colors)),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    KlickText(
                        text = "该分类已在组件目录预留扩展入口，后续按同一套 Token 规范交付。",
                        style = KlickTextStyle.LabelSmall,
                        color = colors.contentColorFor(entry.accent.resolve(colors)).copy(alpha = 0.85f),
                    )
                }
            }
        }

        DemoSection(
            title = "计划接入组件",
            subtitle = "复用 KlickSurface、KlickIconBadge 与 KlickMotion",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                entry.plannedComponents.forEach { spec ->
                    KlickSurface(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = colors.surface,
                        shadowEnabled = false,
                        contentPadding = PaddingValues(spacing.gutterLg),
                    ) {
                        KlickText(text = spec, style = KlickTextStyle.BodyMedium)
                    }
                }
            }
        }
    }
}
