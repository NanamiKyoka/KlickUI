package com.nanami.klickui.sample.demos

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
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
import com.nanami.klickui.components.KlickBentoCard
import com.nanami.klickui.components.KlickButton
import com.nanami.klickui.components.KlickButtonVariant
import com.nanami.klickui.components.KlickIconBadge
import com.nanami.klickui.components.KlickIconButton
import com.nanami.klickui.components.KlickListItem
import com.nanami.klickui.components.KlickSectionHeader
import com.nanami.klickui.components.KlickStatusBadge
import com.nanami.klickui.components.KlickSurface
import com.nanami.klickui.components.KlickSwitch
import com.nanami.klickui.components.KlickText
import com.nanami.klickui.components.KlickTextField
import com.nanami.klickui.components.KlickTextStyle
import com.nanami.klickui.components.KlickToastTone
import com.nanami.klickui.components.KlickToolGridCard
import com.nanami.klickui.components.composite.KlickDropdown
import com.nanami.klickui.components.composite.KlickExpandableCard
import com.nanami.klickui.components.composite.KlickFileDropzone
import com.nanami.klickui.components.composite.KlickPopupMenu
import com.nanami.klickui.components.composite.KlickPopupMenuContent
import com.nanami.klickui.components.composite.KlickPopupMenuEntry
import com.nanami.klickui.components.composite.KlickPopupMenuGroup
import com.nanami.klickui.components.composite.KlickResultCard
import com.nanami.klickui.components.composite.KlickSelectedFile
import com.nanami.klickui.components.composite.KlickSettingRow
import com.nanami.klickui.components.composite.KlickStepperInput
import com.nanami.klickui.components.composite.KlickSwapButton
import com.nanami.klickui.components.composite.KlickUnitInputRow
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@Composable
fun InputsDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val spacing = KlickTheme.spacing

    var fieldText by remember { mutableStateOf("1920 × 1080") }
    var errorFieldText by remember { mutableStateOf("999") }
    var stepperValue by remember { mutableIntStateOf(80) }
    var sourceValue by remember { mutableStateOf("1080") }
    var sourceUnit by remember { mutableStateOf("px") }
    var targetValue by remember { mutableStateOf("360") }
    var targetUnit by remember { mutableStateOf("dp") }
    var selectedFile by remember {
        mutableStateOf<KlickSelectedFile?>(
            KlickSelectedFile(
                name = "klick_design_tokens.json",
                sizeLabel = "64 KB",
                typeTag = "JSON",
            ),
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickStepperInput 数值步进输入框",
            subtitle = "左右 100ms 物理按压按钮 + 等宽数字输入 + 边界自动禁用",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickStepperInput(
                    value = stepperValue,
                    onValueChange = { stepperValue = it },
                    valueRange = 0..100,
                    step = 10,
                    unit = "%",
                    label = "采样精度",
                )
                KlickStepperInput(
                    value = 0,
                    onValueChange = {},
                    valueRange = 0..10,
                    unit = "dp",
                    label = "边界禁用演示 (0..10)",
                )
            }
        }

        DemoSection(
            title = "KlickUnitInputRow & KlickSwapButton",
            subtitle = "数字输入区 + 内嵌紧凑型 KlickDropdown + 双向互换旋转按钮",
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val units = listOf("px", "dp", "pt", "rem")
                KlickUnitInputRow(
                    value = sourceValue,
                    onValueChange = { sourceValue = it },
                    units = units,
                    selectedUnit = sourceUnit,
                    onUnitSelected = { sourceUnit = it },
                    label = "源数值",
                    accent = KlickAccent.Yellow,
                )
                KlickSwapButton(
                    onClick = {
                        val tempVal = sourceValue
                        val tempUnit = sourceUnit
                        sourceValue = targetValue
                        sourceUnit = targetUnit
                        targetValue = tempVal
                        targetUnit = tempUnit
                        onShowToast("已互换单位 ($sourceUnit ↔ $targetUnit)", KlickToastTone.Default)
                    },
                )
                KlickUnitInputRow(
                    value = targetValue,
                    onValueChange = { targetValue = it },
                    units = units,
                    selectedUnit = targetUnit,
                    onUnitSelected = { targetUnit = it },
                    label = "目标数值",
                    accent = KlickAccent.Mint,
                )
            }
        }

        DemoSection(
            title = "KlickFileDropzone 文件导入交互卡片",
            subtitle = "虚线/实线空态与已选实体卡片无缝切换",
        ) {
            KlickFileDropzone(
                selectedFile = selectedFile,
                onPickFile = {
                    selectedFile = KlickSelectedFile(
                        name = "klick_components_spec.json",
                        sizeLabel = "128 KB",
                        typeTag = "JSON",
                    )
                    onShowToast("已导入示例文件", KlickToastTone.Success)
                },
                onClearFile = {
                    selectedFile = null
                    onShowToast("已清除所选文件", KlickToastTone.Default)
                },
            )
        }

        DemoSection(
            title = "KlickTextField 基础输入框",
            subtitle = "默认、错误态与禁用态 · 80ms 描边切换",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickTextField(
                    value = fieldText,
                    onValueChange = { fieldText = it },
                    label = "画布尺寸",
                    placeholder = "请输入宽高...",
                )
                KlickTextField(
                    value = errorFieldText,
                    onValueChange = { errorFieldText = it },
                    label = "质量参数",
                    isError = true,
                    supportingText = "请输入 1–100 范围内的整数",
                )
                KlickTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = "禁用输入框",
                    enabled = false,
                )
            }
        }
    }
}

@Composable
fun MenusDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val spacing = KlickTheme.spacing
    var format by remember { mutableStateOf("JSON Tokens") }
    var themeMode by remember { mutableStateOf("双模式自适应") }
    var compactUnit by remember { mutableStateOf("dp") }
    var compactAdaptive by remember { mutableStateOf("自动") }
    val longPresets = remember { (1..12).map { "预设模板 #$it (${it * 10}%)" } }
    var selectedPreset by remember { mutableStateOf(longPresets[2]) }
    var showLeftMenu by remember { mutableStateOf(false) }
    var showRightMenu by remember { mutableStateOf(false) }
    var showScrollableMenu by remember { mutableStateOf(false) }

    val popupGroups = remember(onShowToast) {
        listOf(
            KlickPopupMenuGroup(
                title = "快捷操作",
                items = listOf(
                    KlickPopupMenuEntry.Item(
                        label = "编辑预设",
                        icon = KlickIcons.Edit,
                        highlighted = true,
                        onClick = { onShowToast("点击：编辑预设", KlickToastTone.Default) },
                    ),
                    KlickPopupMenuEntry.Item(
                        label = "复制配置",
                        icon = KlickIcons.ContentCopy,
                        supportingText = "生成副本至当前工作区",
                        onClick = { onShowToast("已复制配置", KlickToastTone.Success) },
                    ),
                    KlickPopupMenuEntry.Item(
                        label = "导出归档（禁用）",
                        icon = KlickIcons.Download,
                        enabled = false,
                        onClick = {},
                    ),
                ),
            ),
            KlickPopupMenuGroup(
                title = "危险操作",
                items = listOf(
                    KlickPopupMenuEntry.Item(
                        label = "删除预设",
                        icon = KlickIcons.Delete,
                        destructive = true,
                        onClick = { onShowToast("触发危险操作：删除预设", KlickToastTone.Error) },
                    ),
                ),
            ),
        )
    }
    val scrollableEntries = remember(onShowToast) {
        buildList {
            add(KlickPopupMenuEntry.SectionHeader("限高滚动分组"))
            (1..10).forEach { idx ->
                add(
                    KlickPopupMenuEntry.Item(
                        label = "工作区方案 #$idx",
                        icon = if (idx == 2) KlickIcons.Star else KlickIcons.Layers,
                        highlighted = idx == 2,
                        onClick = { onShowToast("选择：工作区方案 #$idx", KlickToastTone.Default) },
                    ),
                )
            }
            add(KlickPopupMenuEntry.Divider)
            add(
                KlickPopupMenuEntry.Item(
                    label = "清空历史记录",
                    icon = KlickIcons.Delete,
                    destructive = true,
                    onClick = { onShowToast("已清空历史记录", KlickToastTone.Error) },
                ),
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickPopupMenu 锚定弹出操作菜单",
            subtitle = "分组标题 · 图标 · 高亮 / 危险色 · 禁用态 · 分割线 · maxHeight 滚动与 RTL 校正",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(spacing.gutterLg),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box {
                            KlickIconButton(
                                icon = KlickIcons.MoreVert,
                                contentDescription = "左侧锚定菜单",
                                onClick = { showLeftMenu = true },
                            )
                            KlickPopupMenu(
                                expanded = showLeftMenu,
                                onDismissRequest = { showLeftMenu = false },
                                groups = popupGroups,
                                horizontalAlignment = Alignment.Start,
                            )
                        }

                        Box {
                            KlickButton(
                                text = "限高滚动菜单",
                                variant = KlickButtonVariant.Surface,
                                trailingIcon = KlickIcons.KeyboardArrowDown,
                                onClick = { showScrollableMenu = true },
                            )
                            KlickPopupMenu(
                                expanded = showScrollableMenu,
                                onDismissRequest = { showScrollableMenu = false },
                                entries = scrollableEntries,
                                maxHeight = 220.dp,
                                accent = KlickAccent.Mint,
                            )
                        }

                        Box {
                            KlickIconButton(
                                icon = KlickIcons.MoreVert,
                                contentDescription = "右对齐菜单",
                                backgroundColor = KlickTheme.colors.accentYellow,
                                onClick = { showRightMenu = true },
                            )
                            KlickPopupMenu(
                                expanded = showRightMenu,
                                onDismissRequest = { showRightMenu = false },
                                groups = popupGroups,
                                horizontalAlignment = Alignment.End,
                            )
                        }
                    }
                }

                KlickPopupMenuContent(
                    entries = remember(popupGroups) {
                        buildList {
                            popupGroups.forEachIndexed { index, group ->
                                if (!group.title.isNullOrBlank()) {
                                    add(KlickPopupMenuEntry.SectionHeader(group.title!!))
                                }
                                addAll(group.items)
                                if (index < popupGroups.lastIndex) {
                                    add(KlickPopupMenuEntry.Divider)
                                }
                            }
                        }
                    },
                    onDismissRequest = {},
                )
            }
        }

        DemoSection(
            title = "KlickDropdown 硬朗下拉选择器",
            subtitle = "150ms 箭头旋转 · 200ms/150ms 浮层进出场 · 80ms 选中反色",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickDropdown(
                    options = listOf("JSON Tokens", "Compose Theme", "CSS Variables", "XML Resources"),
                    selectedOption = format,
                    onOptionSelected = {
                        format = it
                        onShowToast("已选择：$it", KlickToastTone.Success)
                    },
                    label = "导出格式（电光黄高亮）",
                    accent = KlickAccent.Yellow,
                )

                KlickDropdown(
                    options = listOf("双模式自适应", "强制浅色模式", "强制深色极客模式"),
                    selectedOption = themeMode,
                    onOptionSelected = {
                        themeMode = it
                        onShowToast("已切换：$it", KlickToastTone.Default)
                    },
                    label = "主题策略（霓虹薄荷高亮）",
                    accent = KlickAccent.Mint,
                )

                KlickDropdown(
                    options = longPresets,
                    selectedOption = selectedPreset,
                    onOptionSelected = {
                        selectedPreset = it
                        onShowToast("已选择：$it", KlickToastTone.Default)
                    },
                    label = "长列表限高滚动菜单 (maxHeight = 280.dp)",
                    accent = KlickAccent.Blue,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    KlickDropdown(
                        options = listOf("px", "dp", "sp"),
                        selectedOption = compactUnit,
                        onOptionSelected = { compactUnit = it },
                        label = "紧凑短选项",
                        compact = true,
                        accent = KlickAccent.Coral,
                    )
                    KlickDropdown(
                        options = listOf("自动", "超长紧凑选项自适应宽度测试"),
                        selectedOption = compactAdaptive,
                        onOptionSelected = { compactAdaptive = it },
                        label = "紧凑长选项",
                        compact = true,
                        accent = KlickAccent.Purple,
                    )
                    KlickDropdown(
                        options = listOf("已锁定预设"),
                        selectedOption = "已锁定预设",
                        onOptionSelected = {},
                        label = "禁用态",
                        enabled = false,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
fun CardsAndRowsDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val spacing = KlickTheme.spacing
    var hapticsEnabled by remember { mutableStateOf(true) }
    var highContrastEnabled by remember { mutableStateOf(true) }
    var exportExpanded by remember { mutableStateOf(true) }
    var queueExpanded by remember { mutableStateOf(false) }
    var listLayerSelected by remember { mutableStateOf(true) }
    var autoBackupEnabled by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickExpandableCard 可折叠卡片容器",
            subtitle = "受控展开态 · 计数标签 · klickHardShadowOverflow 防止内部硬投影裁切",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickExpandableCard(
                    title = "高级导出管线",
                    subtitle = "展开内部含硬投影控件，首帧不裁切且宽度对齐",
                    count = 3,
                    badgeAccent = KlickAccent.Mint,
                    expanded = exportExpanded,
                    onExpandedChange = { exportExpanded = it },
                    leading = {
                        KlickIconBadge(
                            icon = KlickIcons.Tune,
                            accent = KlickAccent.Mint,
                            size = 36.dp,
                            iconSize = 20.dp,
                        )
                    },
                ) {
                    KlickText(
                        text = "内部支持任意表单、开关与带硬投影按钮组合。",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                        KlickButton(
                            text = "立即执行",
                            variant = KlickButtonVariant.Primary,
                            onClick = { onShowToast("执行高级导出", KlickToastTone.Success) },
                        )
                        KlickButton(
                            text = "收起面板",
                            variant = KlickButtonVariant.Ghost,
                            borderWidth = 1.dp,
                            onClick = { exportExpanded = false },
                        )
                    }
                }

                KlickExpandableCard(
                    title = "待处理队列",
                    subtitle = "点击展开查看详情",
                    count = 128,
                    badgeAccent = KlickAccent.Blue,
                    expanded = queueExpanded,
                    onExpandedChange = { queueExpanded = it },
                ) {
                    KlickText(
                        text = "当前队列共 128 项任务（徽章自动截断为 99+）。",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }

                KlickExpandableCard(
                    title = "已锁定配置",
                    badgeText = "LOCKED",
                    expanded = false,
                    enabled = false,
                    onExpandedChange = {},
                ) {}
            }
        }

        DemoSection(
            title = "KlickListItem 通用列表行",
            subtitle = "支持自定义 leading / trailing 插槽、多按钮组合、开关、点击与长按",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickListItem(
                    overlineText = "PRESET · 01",
                    headline = "高对比度导出配置",
                    supportingText = "支持多操作按钮组合与 Ghost 轻量操作",
                    leading = {
                        KlickIconBadge(
                            icon = KlickIcons.Layers,
                            accent = KlickAccent.Yellow,
                            size = 36.dp,
                            iconSize = 20.dp,
                        )
                    },
                    trailing = {
                        KlickButton(
                            text = "编辑",
                            variant = KlickButtonVariant.Ghost,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            onClick = { onShowToast("编辑高对比度配置", KlickToastTone.Default) },
                        )
                        KlickIconButton(
                            icon = KlickIcons.ContentCopy,
                            contentDescription = "复制",
                            size = 34.dp,
                            iconSize = 18.dp,
                            onClick = { onShowToast("已复制列表项", KlickToastTone.Success) },
                        )
                    },
                    onClick = { onShowToast("点击列表行", KlickToastTone.Default) },
                    onLongClick = { onShowToast("长按：置顶列表项", KlickToastTone.Warning) },
                )

                KlickListItem(
                    headline = "可拖拽与选中列表行",
                    supportingText = "点击切换选中态，长按触发排序反馈",
                    selected = listLayerSelected,
                    accent = KlickAccent.Mint,
                    leading = {
                        Icon(
                            imageVector = KlickIcons.DragHandle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    trailing = {
                        KlickSwitch(
                            checked = autoBackupEnabled,
                            onCheckedChange = { autoBackupEnabled = it },
                            checkedAccent = KlickAccent.Yellow,
                        )
                    },
                    onClick = { listLayerSelected = !listLayerSelected },
                    onLongClick = { onShowToast("长按触发拖拽排序", KlickToastTone.Default) },
                )

                KlickListItem(
                    headline = "禁用列表行",
                    supportingText = "无硬投影扁平状态",
                    enabled = false,
                    leading = {
                        Icon(
                            imageVector = KlickIcons.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    trailing = {
                        KlickText(text = "只读", style = KlickTextStyle.LabelSmall, muted = true)
                    },
                )
            }
        }

        DemoSection(
            title = "KlickResultCard 结果输出卡片",
            subtitle = "顶部复制 / 分享 / 导出按钮组 + 高对比度槽位",
        ) {
            KlickResultCard(
                title = "组件 Token 输出摘要",
                onCopy = { onShowToast("已复制 Token 到剪贴板", KlickToastTone.Success) },
                onShare = { onShowToast("触发分享面板", KlickToastTone.Default) },
                onExport = { onShowToast("已导出配置文件", KlickToastTone.Warning) },
            ) {
                KlickText(text = "outline: 1.5.dp (#1E1E1E / #38383E)", style = KlickTextStyle.LabelLarge)
                KlickText(
                    text = "hardShadow: 2.dp (Light) / 3.dp (Dark)",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
        }

        DemoSection(
            title = "KlickSettingRow 设置项行",
            subtitle = "左侧 KlickIconBadge + 标题 + 右侧通用插槽",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSettingRow(
                    title = "物理按压触感",
                    subtitle = "100ms press-down / press-release",
                    icon = KlickIcons.TouchApp,
                    accent = KlickAccent.Yellow,
                ) {
                    KlickSwitch(
                        checked = hapticsEnabled,
                        onCheckedChange = { hapticsEnabled = it },
                    )
                }
                KlickSettingRow(
                    title = "深色高对比度反色",
                    subtitle = "多巴胺高亮色块强制 #111111",
                    icon = KlickIcons.Bolt,
                    accent = KlickAccent.Mint,
                ) {
                    KlickSwitch(
                        checked = highContrastEnabled,
                        onCheckedChange = { highContrastEnabled = it },
                        checkedAccent = KlickAccent.Mint,
                    )
                }
                KlickSettingRow(
                    title = "动效时长基准",
                    icon = KlickIcons.Tune,
                    accent = KlickAccent.Blue,
                    onClick = { onShowToast("点击设置行", KlickToastTone.Default) },
                ) {
                    KlickText(text = "80–200ms", style = KlickTextStyle.LabelMedium, muted = true)
                }
            }
        }

        DemoSection(
            title = "KlickSectionHeader · KlickBentoCard · KlickToolGridCard",
            subtitle = "不对称 Bento 布局与 3 列网格卡片规范展示",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSectionHeader(title = "Bento 撞色网格")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                ) {
                    KlickBentoCard(
                        title = "核心容器",
                        icon = KlickIcons.Widgets,
                        accent = KlickAccent.Yellow,
                        titleStyle = KlickTextStyle.HeadlineMedium,
                        onClick = { onShowToast("点击 Bento：核心容器", KlickToastTone.Warning) },
                        modifier = Modifier.weight(7f),
                    )
                    KlickBentoCard(
                        title = "物理按压",
                        icon = KlickIcons.TouchApp,
                        accent = KlickAccent.Mint,
                        onClick = { onShowToast("点击 Bento：物理按压", KlickToastTone.Success) },
                        modifier = Modifier.weight(5f),
                    )
                }

                KlickSectionHeader(title = "3 列紧凑网格卡片（支持长按与角标）")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                ) {
                    KlickToolGridCard(
                        title = "描边规范",
                        icon = KlickIcons.Layers,
                        accent = KlickAccent.Coral,
                        onClick = { onShowToast("描边规范", KlickToastTone.Default) },
                        onLongClick = { onShowToast("长按：置顶描边规范", KlickToastTone.Warning) },
                        badge = {
                            KlickStatusBadge(text = "HOT", accent = KlickAccent.Yellow)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    KlickToolGridCard(
                        title = "动效曲线",
                        icon = KlickIcons.Bolt,
                        accent = KlickAccent.Blue,
                        onClick = { onShowToast("动效曲线", KlickToastTone.Default) },
                        onLongClick = { onShowToast("长按：查看动效曲线", KlickToastTone.Success) },
                        modifier = Modifier.weight(1f),
                    )
                    KlickToolGridCard(
                        title = "禁用态",
                        icon = KlickIcons.Tune,
                        accent = KlickAccent.Purple,
                        enabled = false,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Preview(name = "MenusDemo Light", showBackground = true)
@Composable
private fun MenusDemoLightPreview() {
    KlickTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            MenusDemo(onShowToast = { _, _ -> })
        }
    }
}

@Preview(
    name = "MenusDemo Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun MenusDemoDarkPreview() {
    KlickTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            MenusDemo(onShowToast = { _, _ -> })
        }
    }
}

@Preview(name = "CardsAndRowsDemo Light", showBackground = true)
@Composable
private fun CardsAndRowsDemoLightPreview() {
    KlickTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            CardsAndRowsDemo(onShowToast = { _, _ -> })
        }
    }
}

@Preview(
    name = "CardsAndRowsDemo Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun CardsAndRowsDemoDarkPreview() {
    KlickTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            CardsAndRowsDemo(onShowToast = { _, _ -> })
        }
    }
}
