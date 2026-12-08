package com.klickui.sample.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.klickui.components.KlickBentoCard
import com.klickui.components.KlickSectionHeader
import com.klickui.components.KlickStatusBadge
import com.klickui.components.KlickSurface
import com.klickui.components.KlickSwitch
import com.klickui.components.KlickText
import com.klickui.components.KlickTextField
import com.klickui.components.KlickTextStyle
import com.klickui.components.KlickToastTone
import com.klickui.components.KlickToolGridCard
import com.klickui.components.composite.KlickDropdown
import com.klickui.components.composite.KlickFileDropzone
import com.klickui.components.composite.KlickResultCard
import com.klickui.components.composite.KlickSelectedFile
import com.klickui.components.composite.KlickSettingRow
import com.klickui.components.composite.KlickStepperInput
import com.klickui.components.composite.KlickSwapButton
import com.klickui.components.composite.KlickUnitInputRow
import com.klickui.icons.KlickIcons
import com.klickui.theme.KlickAccent
import com.klickui.theme.KlickTheme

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

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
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

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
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
