package com.nanami.klickui.sample.demos

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickChip
import com.nanami.klickui.components.controls.KlickSegmentedControl
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.controls.KlickWheelPicker
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.KlickTwoPanelBox
import com.nanami.klickui.components.lists.KlickCollapsibleBox
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.components.navigation.KlickTabRow
import com.nanami.klickui.components.overlays.KlickAdaptiveSheet
import com.nanami.klickui.components.overlays.KlickAdaptiveSheetPresentation
import com.nanami.klickui.components.overlays.KlickDialogActions
import com.nanami.klickui.components.overlays.KlickPersistentSheet
import com.nanami.klickui.components.overlays.KlickTabbedDialog
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.components.overlays.KlickWindowWidthSizeClass
import com.nanami.klickui.components.overlays.rememberKlickWindowWidthSizeClass
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdaptiveAndDialogsDemo(
    onShowToast: (String, KlickToastTone) -> Unit,
) {
    val spacing = KlickTheme.spacing
    val sizeClass = rememberKlickWindowWidthSizeClass()

    var showAdaptiveSheet by remember { mutableStateOf(false) }
    var adaptiveOverride by remember { mutableStateOf<KlickAdaptiveSheetPresentation?>(null) }
    var adaptiveHighContrast by remember { mutableStateOf(true) }
    var adaptiveAdvancedExpanded by remember { mutableStateOf(true) }

    var showTabbedDialog by remember { mutableStateOf(false) }
    var dialogTabIndex by remember { mutableIntStateOf(0) }
    var inlineTabIndex by remember { mutableIntStateOf(0) }
    var dualPageEnabled by remember { mutableStateOf(true) }
    var filterStatus by remember { mutableStateOf("连载中") }
    var autoSleepMinutes by remember { mutableIntStateOf(30) }

    var persistentExpanded by remember { mutableStateOf(false) }
    var syncBookmarkEnabled by remember { mutableStateOf(true) }

    val wheelFormats = remember { listOf("JPG 80%", "PNG 无损", "WebP 90%", "AVIF 85%", "HEIF 88%") }
    var selectedFormatIndex by remember { mutableIntStateOf(2) }
    var selectedIntervalMinutes by remember { mutableIntStateOf(25) }

    val twoPanelModeOptions = remember { listOf("跟随宽度", "单栏预览", "双栏预览") }
    var twoPanelPreviewMode by remember { mutableStateOf(twoPanelModeOptions[0]) }
    var showPanelDivider by remember { mutableStateOf(false) }

    var collapsibleFilterOpen by remember { mutableStateOf(true) }
    var collapsibleNetworkOpen by remember { mutableStateOf(false) }
    var collapsibleCacheOpen by remember { mutableStateOf(false) }
    var onlyWifiPrefetch by remember { mutableStateOf(true) }

    val sizeClassLabel = when (sizeClass) {
        KlickWindowWidthSizeClass.Compact -> "Compact (< 600dp · 底部抽屉)"
        KlickWindowWidthSizeClass.Medium -> "Medium (600–839dp · 居中弹窗)"
        KlickWindowWidthSizeClass.Expanded -> "Expanded (>= 840dp · 居中弹窗)"
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickAdaptiveSheet 自适应弹窗 / 抽屉",
        ) {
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
                        KlickText(text = "当前窗口尺寸类", style = KlickTextStyle.LabelMedium, muted = true)
                        KlickStatusBadge(
                            text = sizeClassLabel,
                            accent = if (sizeClass == KlickWindowWidthSizeClass.Compact) {
                                KlickAccent.Yellow
                            } else {
                                KlickAccent.Mint
                            },
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        KlickButton(
                            text = "按屏宽自适应",
                            variant = KlickButtonVariant.Primary,
                            onClick = {
                                adaptiveOverride = null
                                showAdaptiveSheet = true
                            },
                        )
                        KlickButton(
                            text = "抽屉形态预览",
                            variant = KlickButtonVariant.Surface,
                            onClick = {
                                adaptiveOverride = KlickAdaptiveSheetPresentation.BottomDrawer
                                showAdaptiveSheet = true
                            },
                        )
                        KlickButton(
                            text = "弹窗形态预览",
                            variant = KlickButtonVariant.Accent,
                            accent = KlickAccent.Mint,
                            onClick = {
                                adaptiveOverride = KlickAdaptiveSheetPresentation.ModalDialog
                                showAdaptiveSheet = true
                            },
                        )
                    }
                }
            }
        }

        DemoSection(
            title = "KlickTabbedDialog 多页签设置弹窗",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickButton(
                    text = "打开多页签筛选 / 显示弹窗",
                    variant = KlickButtonVariant.Primary,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { showTabbedDialog = true },
                )

                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(spacing.gutterLg),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                    ) {
                        KlickTabRow(
                            tabs = listOf("显示", "筛选", "定时"),
                            selectedIndex = inlineTabIndex,
                            onSelect = { inlineTabIndex = it },
                            accent = KlickAccent.Yellow,
                        )
                        when (inlineTabIndex) {
                            0 -> {
                                KlickText(
                                    text = "支持横竖屏排版、双页拼接与硬朗高对比度渲染。",
                                    style = KlickTextStyle.BodyMedium,
                                    muted = true,
                                )
                                KlickListItem(
                                    headline = "高对比度边界",
                                    supportingText = "1.5.dp 实线描边增强层次感",
                                    onClick = {},
                                )
                            }

                            1 -> {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                ) {
                                    listOf("全部", "连载中", "已完结", "本地缓存").forEach { tag ->
                                        KlickChip(
                                            label = tag,
                                            selected = filterStatus == tag,
                                            selectedAccent = KlickAccent.Mint,
                                            onClick = { filterStatus = tag },
                                        )
                                    }
                                }
                            }

                            else -> {
                                KlickText(
                                    text = "当前自动休眠定时：$autoSleepMinutes 分钟（点击上方按钮体验完整滚轮交互）。",
                                    style = KlickTextStyle.BodyMedium,
                                    muted = true,
                                )
                            }
                        }
                    }
                }
            }
        }

        DemoSection(
            title = "KlickPersistentSheet 非模态常驻底部面板",
        ) {
            KlickSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                shape = KlickTheme.shapes.large,
                contentPadding = PaddingValues(0.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = spacing.gutterMd,
                            top = spacing.gutterMd,
                            end = spacing.gutterMd,
                            bottom = 96.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        items((1..10).toList()) { chapter ->
                            KlickListItem(
                                headline = "第 $chapter 话 · 背后主列表可自由滚动",
                                supportingText = "点击任意条目均可响应，不会被常驻面板遮挡",
                                onClick = {
                                    onShowToast("点击主内容：第 $chapter 话", KlickToastTone.Default)
                                },
                            )
                        }
                    }

                    KlickPersistentSheet(
                        expanded = persistentExpanded,
                        onExpandedChange = { persistentExpanded = it },
                        title = "阅读控制台",
                        subtitle = if (persistentExpanded) "向下拖拽或点击折叠" else "向上拖拽或点击展开",
                        peekHeight = 76.dp,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        peekContent = {
                            KlickStatusBadge(
                                text = if (persistentExpanded) "已展开" else "常驻",
                                accent = KlickAccent.Mint,
                            )
                        },
                        footer = {
                            KlickButton(
                                text = "收起面板",
                                variant = KlickButtonVariant.Surface,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { persistentExpanded = false },
                            )
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KlickText(text = "自动同步阅读进度", style = KlickTextStyle.LabelMedium)
                            KlickSwitch(
                                checked = syncBookmarkEnabled,
                                onCheckedChange = { syncBookmarkEnabled = it },
                                checkedAccent = KlickAccent.Mint,
                            )
                        }
                        KlickText(
                            text = "折叠态保留 ${76}dp 高度，上方主内容区域始终保持可滑动与可点击状态。",
                            style = KlickTextStyle.BodyMedium,
                            muted = true,
                        )
                    }
                }
            }
        }

        DemoSection(
            title = "KlickWheelPicker 垂直滚轮选择器",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            KlickText(text = "导出格式（列表）", style = KlickTextStyle.LabelMedium, muted = true)
                            KlickWheelPicker(
                                items = wheelFormats,
                                selectedIndex = selectedFormatIndex,
                                onSelectedIndexChange = { selectedFormatIndex = it },
                                accent = KlickAccent.Yellow,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            KlickText(text = "定时休眠（数值）", style = KlickTextStyle.LabelMedium, muted = true)
                            KlickWheelPicker(
                                valueRange = 5..60,
                                step = 5,
                                selectedValue = selectedIntervalMinutes,
                                onValueChange = { selectedIntervalMinutes = it },
                                valueLabel = { "$it 分钟" },
                                accent = KlickAccent.Mint,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(
                            text = "当前：${wheelFormats[selectedFormatIndex]} · $selectedIntervalMinutes 分钟",
                            style = KlickTextStyle.LabelLarge,
                            modifier = Modifier.weight(1f),
                        )
                        KlickButton(
                            text = "重置默认",
                            variant = KlickButtonVariant.Surface,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            onClick = {
                                selectedFormatIndex = 2
                                selectedIntervalMinutes = 25
                                onShowToast("已滚动还原默认滚轮值", KlickToastTone.Success)
                            },
                        )
                    }
                }
            }
        }

        DemoSection(
            title = "KlickTwoPanelBox 响应式双栏容器",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSegmentedControl(
                    options = twoPanelModeOptions,
                    selectedOption = twoPanelPreviewMode,
                    onOptionSelected = { twoPanelPreviewMode = it },
                    accent = KlickAccent.Blue,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickText(text = "显示栏间分割线 (KlickDivider)", style = KlickTextStyle.LabelMedium)
                    KlickSwitch(
                        checked = showPanelDivider,
                        onCheckedChange = { showPanelDivider = it },
                        checkedAccent = KlickAccent.Blue,
                    )
                }

                val activeBreakpoint = when (twoPanelPreviewMode) {
                    "单栏预览" -> 9999.dp
                    "双栏预览" -> 0.dp
                    else -> 560.dp
                }

                KlickTwoPanelBox(
                    breakpoint = activeBreakpoint,
                    primaryWeight = 0.45f,
                    showDivider = showPanelDivider,
                    matchPanelHeight = true,
                    primaryContent = {
                        KlickSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(),
                            backgroundColor = KlickTheme.colors.accents.yellow,
                            contentPadding = PaddingValues(spacing.gutterLg),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                                KlickIconBadge(
                                    icon = KlickIcons.Widgets,
                                    accent = KlickAccent.Primary,
                                    size = 36.dp,
                                    iconSize = 20.dp,
                                )
                                KlickText(text = "主控栏 (45%)", style = KlickTextStyle.TitleMedium)
                                KlickText(
                                    text = "宽屏自动并排，窄屏堆叠于上方。",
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
                            contentPadding = PaddingValues(spacing.gutterLg),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                                KlickStatusBadge(text = "DETAIL", accent = KlickAccent.Mint)
                                KlickText(text = "详情内容栏 (55%)", style = KlickTextStyle.TitleMedium)
                                KlickText(
                                    text = "支持 matchPanelHeight 等高对齐与权重比例配置，适配平板与折叠屏展开态。",
                                    style = KlickTextStyle.BodyMedium,
                                    muted = true,
                                )
                            }
                        }
                    },
                )
            }
        }

        DemoSection(
            title = "KlickCollapsibleBox 轻量级无边框折叠区",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = spacing.gutterLg, vertical = spacing.gutterSm),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    KlickCollapsibleBox(
                        title = "内容筛选维度",
                        subtitle = "无独立卡片外框，直接嵌入面板中",
                        expanded = collapsibleFilterOpen,
                        onExpandedChange = { collapsibleFilterOpen = it },
                        showDivider = true,
                        leading = {
                            KlickIcon(
                                imageVector = KlickIcons.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        trailing = {
                            KlickStatusBadge(text = filterStatus, accent = KlickAccent.Mint)
                        },
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        ) {
                            listOf("全部", "连载中", "已完结", "本地缓存").forEach { tag ->
                                KlickChip(
                                    label = tag,
                                    selected = filterStatus == tag,
                                    selectedAccent = KlickAccent.Mint,
                                    onClick = { filterStatus = tag },
                                )
                            }
                        }
                    }

                    KlickCollapsibleBox(
                        title = "网络预加载策略",
                        expanded = collapsibleNetworkOpen,
                        onExpandedChange = { collapsibleNetworkOpen = it },
                        showDivider = true,
                        leading = {
                            KlickIcon(
                                imageVector = KlickIcons.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        trailing = {
                            KlickText(
                                text = if (onlyWifiPrefetch) "仅 Wi-Fi" else "全网络",
                                style = KlickTextStyle.LabelSmall,
                                muted = true,
                            )
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KlickText(text = "仅在 Wi-Fi 环境预加载后续章节", style = KlickTextStyle.BodyMedium)
                            KlickSwitch(
                                checked = onlyWifiPrefetch,
                                onCheckedChange = { onlyWifiPrefetch = it },
                            )
                        }
                    }

                    KlickCollapsibleBox(
                        title = "本地缓存清理",
                        expanded = collapsibleCacheOpen,
                        onExpandedChange = { collapsibleCacheOpen = it },
                        leading = {
                            KlickIcon(
                                imageVector = KlickIcons.Layers,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        trailing = {
                            KlickText(text = "128 MB", style = KlickTextStyle.LabelSmall, muted = true)
                        },
                    ) {
                        KlickButton(
                            text = "清理临时缩略图缓存",
                            variant = KlickButtonVariant.Destructive,
                            onClick = {
                                collapsibleCacheOpen = false
                                onShowToast("已清理 128 MB 缓存", KlickToastTone.Success)
                            },
                        )
                    }
                }
            }
        }
    }

    KlickAdaptiveSheet(
        visible = showAdaptiveSheet,
        onDismissRequest = { showAdaptiveSheet = false },
        title = "自适应工作区设置",
        subtitle = "窄屏底部抽屉 ↔ 平板居中弹窗",
        presentationOverride = adaptiveOverride,
        actions = KlickDialogActions(
            confirmText = "保存配置",
            confirmAccent = KlickAccent.Yellow,
            onConfirm = {
                showAdaptiveSheet = false
                onShowToast("已保存自适应面板配置", KlickToastTone.Success)
            },
        ),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickText(text = "高对比度硬描边", style = KlickTextStyle.LabelLarge)
                KlickSwitch(
                    checked = adaptiveHighContrast,
                    onCheckedChange = { adaptiveHighContrast = it },
                    checkedAccent = KlickAccent.Yellow,
                )
            }
            KlickCollapsibleBox(
                title = "更多面板参数",
                expanded = adaptiveAdvancedExpanded,
                onExpandedChange = { adaptiveAdvancedExpanded = it },
                showDivider = true,
            ) {
                KlickText(
                    text = "KlickAdaptiveSheet 内部可直接嵌套 KlickCollapsibleBox 与表单控件。",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
        }
    }

    KlickTabbedDialog(
        visible = showTabbedDialog,
        onDismissRequest = { showTabbedDialog = false },
        title = "显示与筛选设置",
        subtitle = "支持页签点击与左右滑动切换",
        tabs = listOf("显示", "筛选", "定时"),
        selectedTabIndex = dialogTabIndex,
        onTabSelected = { dialogTabIndex = it },
        accent = KlickAccent.Mint,
        actions = KlickDialogActions(
            confirmText = "应用设置",
            onConfirm = {
                showTabbedDialog = false
                onShowToast("已应用设置（筛选：$filterStatus · 定时：${autoSleepMinutes}m）", KlickToastTone.Success)
            },
        ),
    ) { page ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            when (page) {
                0 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(text = "平板双页跨页拼接", style = KlickTextStyle.LabelLarge)
                        KlickSwitch(
                            checked = dualPageEnabled,
                            onCheckedChange = { dualPageEnabled = it },
                            checkedAccent = KlickAccent.Mint,
                        )
                    }
                    KlickCollapsibleBox(
                        title = "排版细项",
                        expanded = true,
                        onExpandedChange = {},
                        showDivider = true,
                    ) {
                        KlickText(
                            text = "根据屏幕宽度自动切换单栏或双栏内容布局。",
                            style = KlickTextStyle.BodyMedium,
                            muted = true,
                        )
                    }
                }

                1 -> {
                    KlickText(text = "作品连载状态", style = KlickTextStyle.LabelMedium, muted = true)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        listOf("全部", "连载中", "已完结", "本地缓存").forEach { tag ->
                            KlickChip(
                                label = tag,
                                selected = filterStatus == tag,
                                selectedAccent = KlickAccent.Mint,
                                onClick = { filterStatus = tag },
                            )
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        KlickText(text = "阅读定时休眠时长", style = KlickTextStyle.LabelMedium, muted = true)
                        KlickWheelPicker(
                            valueRange = 10..90,
                            step = 10,
                            selectedValue = autoSleepMinutes,
                            onValueChange = { autoSleepMinutes = it },
                            valueLabel = { "$it 分钟" },
                            visibleItemCount = 3,
                            accent = KlickAccent.Mint,
                            modifier = Modifier.fillMaxWidth(0.7f),
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "AdaptiveAndDialogsDemo Narrow Light", showBackground = true, widthDp = 380)
@Composable
private fun AdaptiveAndDialogsDemoNarrowLightPreview() {
    KlickTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            AdaptiveAndDialogsDemo(onShowToast = { _, _ -> })
        }
    }
}

@Preview(
    name = "AdaptiveAndDialogsDemo Tablet Dark",
    showBackground = true,
    widthDp = 840,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun AdaptiveAndDialogsDemoTabletDarkPreview() {
    KlickTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            AdaptiveAndDialogsDemo(onShowToast = { _, _ -> })
        }
    }
}
