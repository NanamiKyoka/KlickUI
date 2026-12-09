package com.nanami.klickui.sample.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickCheckbox
import com.nanami.klickui.components.controls.KlickChip
import com.nanami.klickui.components.controls.KlickLabeledSlider
import com.nanami.klickui.components.controls.KlickRadioButton
import com.nanami.klickui.components.controls.KlickRangeSlider
import com.nanami.klickui.components.controls.KlickSegmentedControl
import com.nanami.klickui.components.controls.KlickSlider
import com.nanami.klickui.components.controls.KlickStepperInput
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.controls.KlickTextField
import com.nanami.klickui.components.controls.KlickTriStateCheckbox
import com.nanami.klickui.components.controls.KlickTriStateFilterState
import com.nanami.klickui.components.controls.KlickTriStateMark
import com.nanami.klickui.components.controls.KlickUnitInputRow
import com.nanami.klickui.components.controls.nextTriState
import com.nanami.klickui.components.display.KlickFileDropzone
import com.nanami.klickui.components.display.KlickSelectedFile
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormsAndControlsDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    var switchOn by remember { mutableStateOf(true) }
    var switchMint by remember { mutableStateOf(false) }
    var checkExif by remember { mutableStateOf(true) }
    var triSelectAll by remember { mutableStateOf(ToggleableState.Indeterminate) }
    var triFilter by remember { mutableStateOf(KlickTriStateFilterState.Include) }
    var selectedCodec by remember { mutableStateOf("PNG") }
    var selectedChip by remember { mutableStateOf("Foundation") }
    var selectedSegment by remember { mutableStateOf("标准") }

    var labeledValue by remember { mutableFloatStateOf(0.72f) }
    var rawSlider by remember { mutableFloatStateOf(0.4f) }
    var rangeValues by remember { mutableStateOf(20f..75f) }

    var nameInput by remember { mutableStateOf("KlickUI_export") }
    var passwordInput by remember { mutableStateOf("123") }
    var threadCount by remember { mutableIntStateOf(4) }
    var unitValue by remember { mutableStateOf("100") }
    var selectedUnit by remember { mutableStateOf("cm") }
    var selectedFile by remember {
        mutableStateOf<KlickSelectedFile?>(KlickSelectedFile("cover_raw_01.png", "4.8 MB", "PNG"))
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(title = "KlickSwitch · Checkbox · TriState · Radio") {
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
                        KlickText(text = "电光黄 / 薄荷 / 禁用开关", style = KlickTextStyle.TitleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                            KlickSwitch(checked = switchOn, onCheckedChange = { switchOn = it })
                            KlickSwitch(
                                checked = switchMint,
                                onCheckedChange = { switchMint = it },
                                checkedAccent = KlickAccent.Mint,
                            )
                            KlickSwitch(checked = false, onCheckedChange = {}, enabled = false)
                        }
                    }
                    KlickCheckbox(
                        checked = checkExif,
                        onCheckedChange = { checkExif = it },
                        label = "保留 EXIF 拍摄信息",
                        checkedAccent = KlickAccent.Yellow,
                    )
                    KlickTriStateCheckbox(
                        state = triSelectAll,
                        onClick = { triSelectAll = triSelectAll.nextTriState() },
                        label = "标准三态 (${triSelectAll.name})",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    KlickTriStateCheckbox(
                        state = triFilter.toToggleableState(),
                        onClick = { triFilter = triFilter.next() },
                        label = "标签筛选 (${triFilter.name})",
                        subtitle = "包含(✓) / 排除(×) / 未选",
                        checkedAccent = KlickAccent.Mint,
                        indeterminateAccent = KlickAccent.Coral,
                        indeterminateMark = KlickTriStateMark.Cross,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterLg)) {
                        listOf("PNG", "WebP", "JPEG").forEach { codec ->
                            KlickRadioButton(
                                selected = selectedCodec == codec,
                                onClick = { selectedCodec = codec },
                                label = codec,
                                selectedAccent = KlickAccent.Blue,
                            )
                        }
                    }
                }
            }
        }

        DemoSection(title = "KlickChip · KlickSegmentedControl") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    listOf("Foundation", "Controls", "Overlays").forEach { chip ->
                        KlickChip(
                            label = chip,
                            selected = selectedChip == chip,
                            leadingIcon = if (selectedChip == chip) KlickIcons.Check else null,
                            onClick = { selectedChip = chip },
                        )
                    }
                    KlickChip(label = "禁用", selected = false, enabled = false, onClick = {})
                }
                KlickSegmentedControl(
                    options = listOf("紧凑", "标准", "宽松"),
                    selectedOption = selectedSegment,
                    onOptionSelected = {
                        selectedSegment = it
                        onShowToast("切换分段：$it", KlickToastTone.Default)
                    },
                    accent = KlickAccent.Mint,
                )
            }
        }

        DemoSection(title = "KlickSlider · LabeledSlider · RangeSlider") {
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
                    KlickSlider(
                        value = rawSlider,
                        onValueChange = { rawSlider = it },
                        activeTrackColor = colors.accents.blue,
                    )
                    KlickText(
                        text = "区间选择：${rangeValues.start.roundToInt()} – ${rangeValues.endInclusive.roundToInt()}",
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

        DemoSection(title = "KlickTextField · StepperInput · UnitInputRow") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    KlickTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = "任务名称",
                        leadingIcon = {
                            KlickIcon(
                                imageVector = KlickIcons.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                    )
                    KlickTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = "访问密码",
                        isError = passwordInput.length < 6,
                        supportingText = if (passwordInput.length < 6) "至少输入 6 位字符" else "校验通过",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    )
                    KlickStepperInput(
                        value = threadCount,
                        onValueChange = { threadCount = it },
                        valueRange = 1..16,
                        label = "并发线程数",
                        unit = "threads",
                    )
                    KlickUnitInputRow(
                        value = unitValue,
                        onValueChange = { unitValue = it },
                        units = listOf("mm", "cm", "m", "km"),
                        selectedUnit = selectedUnit,
                        onUnitSelected = { selectedUnit = it },
                        label = "尺寸输入",
                        accent = KlickAccent.Blue,
                    )
                }
            }
        }

        DemoSection(title = "KlickFileDropzone 文件导入区") {
            KlickFileDropzone(
                selectedFile = selectedFile,
                onPickFile = {
                    selectedFile = KlickSelectedFile("scan_batch_02.pdf", "12.4 MB", "PDF")
                    onShowToast("已选择文件：scan_batch_02.pdf", KlickToastTone.Success)
                },
                onClearFile = {
                    selectedFile = null
                    onShowToast("已移除文件", KlickToastTone.Default)
                },
            )
        }
    }
}
