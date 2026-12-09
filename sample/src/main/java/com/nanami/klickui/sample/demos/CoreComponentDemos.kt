package com.nanami.klickui.sample.demos

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickCheckbox
import com.nanami.klickui.components.controls.KlickChip
import com.nanami.klickui.components.controls.KlickFloatingActionButton
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.controls.KlickLabeledSlider
import com.nanami.klickui.components.controls.KlickRadioButton
import com.nanami.klickui.components.controls.KlickRangeSlider
import com.nanami.klickui.components.controls.KlickSegmentedControl
import com.nanami.klickui.components.controls.KlickSlider
import com.nanami.klickui.components.controls.KlickSwapButton
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.controls.KlickTriStateCheckbox
import com.nanami.klickui.components.controls.KlickTriStateFilterState
import com.nanami.klickui.components.controls.KlickTriStateMark
import com.nanami.klickui.components.controls.nextTriState
import com.nanami.klickui.components.controls.toFilterState
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.sample.DualModeComparisonBlock
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SurfacesDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val shapes = KlickTheme.shapes

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickSurface 基础材质与形状",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onShowToast("按压 KlickSurface", KlickToastTone.Default) },
                    contentPadding = PaddingValues(spacing.gutterLg),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                        KlickText(text = "可点击基础表面 (14.dp)", style = KlickTextStyle.TitleMedium)
                        KlickText(
                            text = "按压时硬投影归零并向右下位移（浅色 2dp / 深色 3dp）",
                            style = KlickTextStyle.BodyMedium,
                            muted = true,
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    KlickSurface(
                        shape = shapes.small,
                        backgroundColor = colors.accents.yellow,
                        onClick = { onShowToast("10.dp 撞色表面", KlickToastTone.Warning) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        KlickText(text = "10.dp 撞色", style = KlickTextStyle.LabelMedium)
                    }
                    KlickSurface(
                        shape = shapes.large,
                        backgroundColor = colors.accents.mint,
                        onClick = { onShowToast("18.dp 大圆角表面", KlickToastTone.Success) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        KlickText(text = "18.dp 大圆角", style = KlickTextStyle.LabelMedium)
                    }
                    KlickSurface(
                        shape = CircleShape,
                        backgroundColor = colors.accents.electricPurple,
                        onClick = { onShowToast("CircleShape 胶囊表面", KlickToastTone.Default) },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        KlickText(text = "CircleShape", style = KlickTextStyle.LabelMedium)
                    }
                    KlickSurface(
                        backgroundColor = colors.disabledContainer,
                        contentColor = colors.onSurfaceDisabled,
                        shadowEnabled = false,
                        enabled = false,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        KlickText(text = "禁用无投影", style = KlickTextStyle.LabelMedium)
                    }
                }
            }
        }

        DemoSection(
            title = "KlickIconBadge 多巴胺图标底衬",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                ) {
                    val badges = listOf(
                        Triple(KlickAccent.Yellow, KlickIcons.Widgets, "黄"),
                        Triple(KlickAccent.Coral, KlickIcons.TouchApp, "珊瑚"),
                        Triple(KlickAccent.Mint, KlickIcons.Bolt, "薄荷"),
                        Triple(KlickAccent.Blue, KlickIcons.Layers, "宝蓝"),
                        Triple(KlickAccent.Purple, KlickIcons.Tune, "香芋"),
                        Triple(KlickAccent.ElectricPurple, KlickIcons.GridView, "电光紫"),
                    )
                    badges.forEach { (accent, icon, name) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            KlickIconBadge(icon = icon, accent = accent)
                            KlickText(text = name, style = KlickTextStyle.LabelSmall, muted = true)
                        }
                    }
                }
            }
        }

        DemoSection(title = "双模式对比") {
            DualModeComparisonBlock(
                onAction = { mode -> onShowToast("点击 $mode 预览", KlickToastTone.Default) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ButtonsDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    var isButtonLoading by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickButton 全变体、加载态与禁用态",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(spacing.gutterLg),
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        KlickButton(
                            text = "主按钮",
                            variant = KlickButtonVariant.Primary,
                            onClick = { onShowToast("点击主按钮", KlickToastTone.Default) },
                        )
                        KlickButton(
                            text = "多巴胺强调",
                            variant = KlickButtonVariant.Accent,
                            accent = KlickAccent.Mint,
                            leadingIcon = KlickIcons.Bolt,
                            onClick = { onShowToast("点击多巴胺按钮", KlickToastTone.Success) },
                        )
                        KlickButton(
                            text = "次要操作",
                            variant = KlickButtonVariant.Surface,
                            trailingIcon = KlickIcons.ArrowForward,
                            onClick = { onShowToast("点击次要按钮", KlickToastTone.Default) },
                        )
                        KlickButton(
                            text = "破坏性操作",
                            variant = KlickButtonVariant.Destructive,
                            onClick = { onShowToast("点击破坏性按钮", KlickToastTone.Error) },
                        )
                        KlickButton(
                            text = "Ghost 无描边",
                            variant = KlickButtonVariant.Ghost,
                            onClick = { onShowToast("点击 Ghost 无描边按钮", KlickToastTone.Default) },
                        )
                        KlickButton(
                            text = "Ghost 细描边",
                            variant = KlickButtonVariant.Ghost,
                            borderWidth = 1.dp,
                            leadingIcon = KlickIcons.Edit,
                            onClick = { onShowToast("点击 Ghost 细描边按钮", KlickToastTone.Default) },
                        )
                        KlickButton(
                            text = if (isButtonLoading) "处理中..." else "点我切换加载态",
                            variant = KlickButtonVariant.Accent,
                            accent = KlickAccent.Yellow,
                            loading = isButtonLoading,
                            onClick = {
                                isButtonLoading = true
                                onShowToast("已进入加载态", KlickToastTone.Warning)
                            },
                        )
                        if (isButtonLoading) {
                            KlickButton(
                                text = "重置加载",
                                variant = KlickButtonVariant.Surface,
                                onClick = { isButtonLoading = false },
                            )
                        }
                        KlickButton(
                            text = "禁用态",
                            enabled = false,
                            onClick = {},
                        )
                        KlickButton(
                            text = "Ghost 禁用",
                            variant = KlickButtonVariant.Ghost,
                            borderWidth = 1.dp,
                            enabled = false,
                            onClick = {},
                        )
                    }
                }

                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(spacing.gutterLg),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                        KlickText(text = "高频行内操作区（Ghost 轻量按钮）", style = KlickTextStyle.TitleMedium)
                        KlickText(
                            text = "用于弹窗次操作、卡片底部工具栏等密集按钮区域，避免过多硬投影造成视觉拥挤。",
                            style = KlickTextStyle.BodyMedium,
                            muted = true,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KlickButton(
                                text = "取消",
                                variant = KlickButtonVariant.Ghost,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                onClick = { onShowToast("行内 Ghost：取消", KlickToastTone.Default) },
                            )
                            KlickButton(
                                text = "详情",
                                variant = KlickButtonVariant.Ghost,
                                borderWidth = 1.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                onClick = { onShowToast("行内 Ghost：详情", KlickToastTone.Default) },
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            KlickButton(
                                text = "保存",
                                variant = KlickButtonVariant.Primary,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
                                onClick = { onShowToast("保存更改", KlickToastTone.Success) },
                            )
                        }
                    }
                }
            }
        }

        DemoSection(
            title = "KlickFloatingActionButton 悬浮操作按钮",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    KlickFloatingActionButton(
                        icon = KlickIcons.Add,
                        contentDescription = "新建任务",
                        accent = KlickAccent.Yellow,
                        onClick = { onShowToast("触发标准 FAB", KlickToastTone.Default) },
                    )
                    KlickFloatingActionButton(
                        text = "快速导出",
                        icon = KlickIcons.Bolt,
                        accent = KlickAccent.Mint,
                        onClick = { onShowToast("触发 Extended FAB", KlickToastTone.Success) },
                    )
                    KlickFloatingActionButton(
                        icon = KlickIcons.Add,
                        contentDescription = "禁用 FAB",
                        enabled = false,
                        onClick = {},
                    )
                }
            }
        }

        DemoSection(
            title = "KlickIconButton & KlickSwapButton",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickIconButton(
                        icon = KlickIcons.ArrowBack,
                        contentDescription = "返回",
                        onClick = { onShowToast("方形图标按钮", KlickToastTone.Default) },
                    )
                    KlickIconButton(
                        icon = KlickIcons.Bookmark,
                        contentDescription = "收藏",
                        shape = CircleShape,
                        backgroundColor = colors.primary,
                        onClick = { onShowToast("圆形图标按钮", KlickToastTone.Warning) },
                    )
                    KlickSwapButton(
                        onClick = { onShowToast("互换动画触发", KlickToastTone.Success) },
                    )
                    KlickIconButton(
                        icon = KlickIcons.Tune,
                        contentDescription = "禁用",
                        enabled = false,
                        onClick = {},
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ControlsDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    var switchA by remember { mutableStateOf(true) }
    var switchB by remember { mutableStateOf(false) }
    var selectedSegment by remember { mutableStateOf("标准") }
    var densityMode by remember { mutableStateOf("紧凑") }
    var selectedChip by remember { mutableStateOf("Foundation") }
    var labeledValue by remember { mutableFloatStateOf(0.72f) }
    var steppedValue by remember { mutableFloatStateOf(0.5f) }
    var rawSlider by remember { mutableFloatStateOf(0.4f) }
    var rangeValues by remember { mutableStateOf(20f..75f) }
    var checkExif by remember { mutableStateOf(true) }
    var checkWebp by remember { mutableStateOf(false) }
    var triSelectAll by remember { mutableStateOf(ToggleableState.Indeterminate) }
    var triFilterAction by remember { mutableStateOf(KlickTriStateFilterState.Include) }
    var triFilterSciFi by remember { mutableStateOf(KlickTriStateFilterState.Exclude) }
    var selectedCodec by remember { mutableStateOf("PNG") }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickSegmentedControl 分段滑动控制器",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSegmentedControl(
                    options = listOf("浅色", "标准", "极客"),
                    selectedOption = selectedSegment,
                    onOptionSelected = {
                        selectedSegment = it
                        onShowToast("切换分段：$it", KlickToastTone.Default)
                    },
                )
                KlickSegmentedControl(
                    options = listOf("紧凑", "舒适", "宽松", "极简"),
                    selectedOption = densityMode,
                    onOptionSelected = { densityMode = it },
                    accent = KlickAccent.Mint,
                    shape = KlickTheme.shapes.medium,
                )
                KlickSegmentedControl(
                    options = listOf("已禁用", "不可选"),
                    selectedOption = "已禁用",
                    onOptionSelected = {},
                    enabled = false,
                )
            }
        }

        DemoSection(
            title = "KlickLabeledSlider 带数值铭牌滑块",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    KlickLabeledSlider(
                        label = "圆角半径",
                        value = labeledValue,
                        onValueChange = { labeledValue = it },
                        valueFormatter = { "${(it * 24).roundToInt()}dp" },
                    )
                    KlickLabeledSlider(
                        label = "分段刻度 (5 档)",
                        value = steppedValue,
                        onValueChange = { steppedValue = it },
                        steps = 3,
                        accent = KlickAccent.Mint,
                    )
                    KlickText(text = "基础 KlickSlider（正常 / 禁用）", style = KlickTextStyle.LabelMedium, muted = true)
                    KlickSlider(
                        value = rawSlider,
                        onValueChange = { rawSlider = it },
                        activeTrackColor = colors.accents.blue,
                    )
                    KlickSlider(
                        value = 0.35f,
                        onValueChange = {},
                        enabled = false,
                    )
                    KlickText(
                        text = "KlickRangeSlider 区间选择：${rangeValues.start.roundToInt()} – ${rangeValues.endInclusive.roundToInt()}",
                        style = KlickTextStyle.LabelMedium,
                        muted = true,
                    )
                    KlickRangeSlider(
                        value = rangeValues,
                        onValueChange = { rangeValues = it },
                        valueRange = 0f..100f,
                        steps = 19,
                        activeTrackColor = colors.accents.mint,
                    )
                }
            }
        }

        DemoSection(
            title = "KlickCheckbox & KlickRadioButton",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    KlickCheckbox(
                        checked = checkExif,
                        onCheckedChange = { checkExif = it },
                        label = "保留 EXIF 拍摄信息",
                        subtitle = "保持原始拍摄时间与色彩配置",
                        checkedAccent = KlickAccent.Yellow,
                    )
                    KlickCheckbox(
                        checked = checkWebp,
                        onCheckedChange = { checkWebp = it },
                        label = "启用无损 WebP 压缩",
                        checkedAccent = KlickAccent.Mint,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterLg)) {
                        listOf("PNG", "WebP", "JPEG").forEach { codec ->
                            KlickRadioButton(
                                selected = selectedCodec == codec,
                                onClick = {
                                    selectedCodec = codec
                                    onShowToast("选择格式：$codec", KlickToastTone.Default)
                                },
                                label = codec,
                                selectedAccent = KlickAccent.Blue,
                            )
                        }
                    }
                }
            }
        }

        DemoSection(
            title = "KlickTriStateCheckbox 三态复选与筛选语义",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterLg),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickTriStateCheckbox(
                            state = triSelectAll,
                            onClick = {
                                triSelectAll = triSelectAll.nextTriState()
                            },
                        )
                        KlickText(
                            text = "标准三态 (${triSelectAll.name})",
                            style = KlickTextStyle.LabelMedium,
                            muted = true,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        KlickTriStateCheckbox(
                            state = ToggleableState.Indeterminate,
                            onClick = {},
                            enabled = false,
                        )
                    }
                    KlickTriStateCheckbox(
                        state = triSelectAll,
                        onClick = {
                            triSelectAll = triSelectAll.nextTriState()
                            onShowToast("全选状态：${triSelectAll.name}", KlickToastTone.Default)
                        },
                        label = "章节批量下载",
                        subtitle = "点击在 未选 / 全选 / 部分选中 之间切换",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    KlickTriStateCheckbox(
                        state = triFilterAction.toToggleableState(),
                        onClick = {
                            triFilterAction = triFilterAction.next()
                            val label = when (triFilterAction) {
                                KlickTriStateFilterState.Unselected -> "未选"
                                KlickTriStateFilterState.Include -> "包含"
                                KlickTriStateFilterState.Exclude -> "排除"
                            }
                            onShowToast("热血标签：$label", KlickToastTone.Success)
                        },
                        label = "标签筛选：热血 (${triFilterAction.name})",
                        subtitle = "包含(薄荷✓) / 排除(珊瑚×) / 未选",
                        checkedAccent = KlickAccent.Mint,
                        indeterminateAccent = KlickAccent.Coral,
                        indeterminateMark = KlickTriStateMark.Cross,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    KlickTriStateCheckbox(
                        state = triFilterSciFi.toToggleableState(),
                        onClick = {
                            triFilterSciFi = triFilterSciFi.toToggleableState().nextTriState().toFilterState()
                        },
                        label = "标签筛选：机甲 (${triFilterSciFi.name})",
                        checkedAccent = KlickAccent.Mint,
                        indeterminateAccent = KlickAccent.Coral,
                        indeterminateMark = KlickTriStateMark.Cross,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        DemoSection(
            title = "KlickSwitch & KlickChip (80ms 状态切换)",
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
                        KlickText(text = "电光黄开关", style = KlickTextStyle.TitleMedium)
                        KlickSwitch(checked = switchA, onCheckedChange = { switchA = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(text = "霓虹薄荷开关", style = KlickTextStyle.TitleMedium)
                        KlickSwitch(
                            checked = switchB,
                            onCheckedChange = { switchB = it },
                            checkedAccent = KlickAccent.Mint,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(text = "禁用开关", style = KlickTextStyle.TitleMedium, muted = true)
                        KlickSwitch(checked = false, onCheckedChange = {}, enabled = false)
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        listOf("Foundation", "Controls", "Composite", "Overlays").forEach { chip ->
                            KlickChip(
                                label = chip,
                                selected = selectedChip == chip,
                                leadingIcon = if (selectedChip == chip) KlickIcons.Check else null,
                                onClick = { selectedChip = chip },
                            )
                        }
                        KlickChip(label = "禁用", selected = false, enabled = false, onClick = {})
                    }
                }
            }
        }
    }
}

@Composable
fun TypographyDemo() {
    val spacing = KlickTheme.spacing
    val specimens = listOf(
        Triple(KlickTextStyle.HeadlineLarge, "HeadlineLarge", "28sp / 34sp · Bold · -0.5sp"),
        Triple(KlickTextStyle.HeadlineLargeMobile, "HeadlineLargeMobile", "22sp / 28sp · Bold · -0.3sp"),
        Triple(KlickTextStyle.HeadlineMedium, "HeadlineMedium", "17sp / 24sp · Bold · -0.2sp"),
        Triple(KlickTextStyle.TitleMedium, "TitleMedium", "15sp / 20sp · Bold · -0.1sp"),
        Triple(KlickTextStyle.LabelLarge, "LabelLarge", "14sp / 18sp · SemiBold"),
        Triple(KlickTextStyle.LabelMedium, "LabelMedium", "13sp / 17sp · SemiBold"),
        Triple(KlickTextStyle.BodyMedium, "BodyMedium", "14sp / 20sp · Medium"),
        Triple(KlickTextStyle.LabelSmall, "LabelSmall", "12sp / 16sp · Medium"),
    )

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickText 8 级排版比例尺",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    specimens.forEach { (style, name, spec) ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            KlickText(text = name, style = style)
                            KlickText(text = spec, style = KlickTextStyle.LabelSmall, muted = true)
                        }
                    }
                    KlickText(
                        text = "单行截断示例：KlickUI Soft Neo-Brutalism Design System Specimen",
                        style = KlickTextStyle.LabelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview(name = "ButtonsDemo Light", showBackground = true)
@Composable
private fun ButtonsDemoLightPreview() {
    KlickTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            ButtonsDemo(onShowToast = { _, _ -> })
        }
    }
}

@Preview(
    name = "ButtonsDemo Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun ButtonsDemoDarkPreview() {
    KlickTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            ButtonsDemo(onShowToast = { _, _ -> })
        }
    }
}
