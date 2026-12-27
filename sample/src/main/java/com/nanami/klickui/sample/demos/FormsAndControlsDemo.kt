package com.nanami.klickui.sample.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickAutoCompleteDropdown
import com.nanami.klickui.components.controls.KlickCheckbox
import com.nanami.klickui.components.controls.KlickChip
import com.nanami.klickui.components.controls.KlickColorPicker
import com.nanami.klickui.components.controls.KlickColorPickerDialog
import com.nanami.klickui.components.controls.KlickDate
import com.nanami.klickui.components.controls.KlickDatePicker
import com.nanami.klickui.components.controls.KlickDatePickerDialog
import com.nanami.klickui.components.controls.KlickDatePickerDisplayMode
import com.nanami.klickui.components.controls.KlickDateRangePicker
import com.nanami.klickui.components.controls.KlickDateRangePickerDialog
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickLabeledSlider
import com.nanami.klickui.components.controls.KlickMultiSegmentedControl
import com.nanami.klickui.components.controls.KlickOtpInput
import com.nanami.klickui.components.controls.KlickRadioButton
import com.nanami.klickui.components.controls.KlickRangeSlider
import com.nanami.klickui.components.controls.KlickSegmentedControl
import com.nanami.klickui.components.controls.KlickSlider
import com.nanami.klickui.components.controls.KlickStepperInput
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.controls.KlickTextField
import com.nanami.klickui.components.controls.KlickTimePicker
import com.nanami.klickui.components.controls.KlickTimePickerDialog
import com.nanami.klickui.components.controls.KlickTimePickerDisplayMode
import com.nanami.klickui.components.controls.KlickTriStateCheckbox
import com.nanami.klickui.components.controls.KlickTriStateFilterState
import com.nanami.klickui.components.controls.KlickTriStateMark
import com.nanami.klickui.components.controls.KlickUnitInputRow
import com.nanami.klickui.components.controls.KlickVerticalSlider
import com.nanami.klickui.components.controls.formatKlickHexColor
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
    var inputTags by remember { mutableStateOf(listOf("Compose", "Soft-Brutal", "Zero-M3")) }
    var activeInputTags by remember { mutableStateOf(setOf("Compose")) }
    var selectedSegment by remember { mutableStateOf("标准") }
    var multiSelectedFormats by remember { mutableStateOf(setOf("PNG", "WebP")) }
    var multiSegmentShowCheck by remember { mutableStateOf(true) }

    var labeledValue by remember { mutableFloatStateOf(0.72f) }
    var rawSlider by remember { mutableFloatStateOf(0.4f) }
    var rangeValues by remember { mutableStateOf(20f..75f) }
    var verticalGain by remember { mutableFloatStateOf(0.68f) }
    var verticalStepped by remember { mutableFloatStateOf(0.5f) }

    var nameInput by remember { mutableStateOf("KlickUI_export") }
    var passwordInput by remember { mutableStateOf("123") }
    var otpCode by remember { mutableStateOf("482") }
    var otpError by remember { mutableStateOf(false) }
    var pinCode by remember { mutableStateOf("19") }
    var threadCount by remember { mutableIntStateOf(4) }
    var unitValue by remember { mutableStateOf("100") }
    var selectedUnit by remember { mutableStateOf("cm") }
    var selectedFile by remember {
        mutableStateOf<KlickSelectedFile?>(KlickSelectedFile("cover_raw_01.png", "4.8 MB", "PNG"))
    }

    val demoToday = remember { KlickDate.today() }
    var dateMode by remember { mutableStateOf("单日选择") }
    var selectedDate by remember { mutableStateOf<KlickDate?>(demoToday) }
    var rangeStart by remember { mutableStateOf<KlickDate?>(null) }
    var rangeEnd by remember { mutableStateOf<KlickDate?>(null) }
    var showDateDialog by remember { mutableStateOf(false) }
    var showDateRangeDialog by remember { mutableStateOf(false) }
    var dateDialogInitialMode by remember { mutableStateOf(KlickDatePickerDisplayMode.Picker) }

    var is24Hour by remember { mutableStateOf(true) }
    var minuteStep by remember { mutableIntStateOf(5) }
    var pickedHour by remember { mutableIntStateOf(14) }
    var pickedMinute by remember { mutableIntStateOf(30) }
    var showTimeDialog by remember { mutableStateOf(false) }
    var timeDialogInitialMode by remember { mutableStateOf(KlickTimePickerDisplayMode.Picker) }

    var autoCompletePreset by remember { mutableStateOf<String?>("WebP 高效") }

    var pickedColor by remember { mutableStateOf(Color(0xFF3A86FF)) }
    val originalDemoColor = remember { Color(0xFFFFE14D) }
    var showColorAlpha by remember { mutableStateOf(false) }
    var showColorDialog by remember { mutableStateOf(false) }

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

        DemoSection(title = "KlickChip · InputChip · SegmentedControl") {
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
                    KlickChip(
                        label = "排序",
                        selected = false,
                        trailingIcon = KlickIcons.KeyboardArrowDown,
                        onClick = { onShowToast("点击带装饰尾标 Chip", KlickToastTone.Default) },
                    )
                    KlickChip(label = "禁用", selected = false, enabled = false, onClick = {})
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    inputTags.forEach { tag ->
                        val isTagSelected = tag in activeInputTags
                        KlickChip(
                            label = tag,
                            selected = isTagSelected,
                            selectedAccent = KlickAccent.Mint,
                            trailingIcon = KlickIcons.Close,
                            trailingIconContentDescription = "移除 $tag",
                            onTrailingIconClick = {
                                inputTags = inputTags - tag
                                activeInputTags = activeInputTags - tag
                                onShowToast("已移除标签：$tag", KlickToastTone.Default)
                            },
                            onClick = {
                                activeInputTags = if (isTagSelected) activeInputTags - tag else activeInputTags + tag
                            },
                        )
                    }
                    if (inputTags.size < 3) {
                        KlickButton(
                            text = "重置标签",
                            variant = KlickButtonVariant.Surface,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            onClick = {
                                inputTags = listOf("Compose", "Soft-Brutal", "Zero-M3")
                                activeInputTags = setOf("Compose")
                            },
                        )
                    }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickText(
                        text = "多选分段：${multiSelectedFormats.ifEmpty { setOf("未选") }.joinToString(", ")}",
                        style = KlickTextStyle.LabelMedium,
                        muted = true,
                    )
                    KlickChip(
                        label = if (multiSegmentShowCheck) "显示对勾" else "隐藏对勾",
                        selected = multiSegmentShowCheck,
                        selectedAccent = KlickAccent.Yellow,
                        onClick = { multiSegmentShowCheck = !multiSegmentShowCheck },
                    )
                }
                KlickMultiSegmentedControl(
                    options = listOf("JPG", "PNG", "WebP", "AVIF"),
                    selectedOptions = multiSelectedFormats,
                    onToggleOption = { format ->
                        multiSelectedFormats = if (format in multiSelectedFormats) {
                            multiSelectedFormats - format
                        } else {
                            multiSelectedFormats + format
                        }
                    },
                    accent = KlickAccent.Yellow,
                    showCheckIcon = multiSegmentShowCheck,
                )
            }
        }

        DemoSection(title = "KlickSlider · VerticalSlider · RangeSlider") {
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
                    KlickText(
                        text = "KlickVerticalSlider 垂直滑块（纵向拖动隔离外部滚动）",
                        style = KlickTextStyle.LabelMedium,
                        muted = true,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                        ) {
                            KlickVerticalSlider(
                                value = verticalGain,
                                onValueChange = { verticalGain = it },
                                modifier = Modifier.height(156.dp),
                            )
                            KlickText(
                                text = "${(verticalGain * 100f).roundToInt()}%",
                                style = KlickTextStyle.LabelSmall,
                                fontFeatureSettings = "tnum",
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                        ) {
                            KlickVerticalSlider(
                                value = verticalStepped,
                                onValueChange = { verticalStepped = it },
                                steps = 3,
                                activeTrackColor = colors.accents.mint,
                                modifier = Modifier.height(156.dp),
                            )
                            KlickText(
                                text = "步进 ${(verticalStepped * 100f).roundToInt()}%",
                                style = KlickTextStyle.LabelSmall,
                                fontFeatureSettings = "tnum",
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                        ) {
                            KlickVerticalSlider(
                                value = 0.35f,
                                onValueChange = {},
                                enabled = false,
                                modifier = Modifier.height(156.dp),
                            )
                            KlickText(
                                text = "禁用",
                                style = KlickTextStyle.LabelSmall,
                                muted = true,
                            )
                        }
                    }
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

        DemoSection(title = "KlickOtpInput · 验证码与遮罩 PIN") {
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
                        KlickText(text = "6 位数字验证码（支持粘贴与退格）", style = KlickTextStyle.TitleMedium)
                        KlickChip(
                            label = if (otpError) "错误态：开" else "错误态：关",
                            selected = otpError,
                            selectedAccent = KlickAccent.Coral,
                            onClick = { otpError = !otpError },
                        )
                    }
                    KlickOtpInput(
                        value = otpCode,
                        onValueChange = {
                            otpCode = it
                            if (otpError && it.length < 6) {
                                otpError = false
                            }
                        },
                        length = 6,
                        isError = otpError,
                        errorText = "验证码校验失败，请核对后重试",
                        helperText = "输入 6 位数字后自动触发完成回调",
                        onComplete = { code ->
                            if (!otpError) {
                                onShowToast("验证码已填满：$code", KlickToastTone.Success)
                            }
                        },
                    )
                    KlickText(text = "4 位遮罩 PIN 码", style = KlickTextStyle.TitleMedium)
                    KlickOtpInput(
                        value = pinCode,
                        onValueChange = { pinCode = it },
                        length = 4,
                        masked = true,
                        helperText = "已输入 ${pinCode.length} / 4 位",
                        onComplete = { code ->
                            onShowToast("PIN 已输入完成（${code.length} 位）", KlickToastTone.Default)
                        },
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

        DemoSection(title = "KlickAutoCompleteDropdown · 可搜索自动补全下拉") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                    KlickAutoCompleteDropdown(
                        options = listOf(
                            "PNG 无损",
                            "WebP 高效",
                            "JPEG 标准",
                            "AVIF 极限压缩",
                            "HEIF 移动端",
                            "TIFF 印刷归档",
                        ),
                        selectedOption = autoCompletePreset,
                        onOptionSelected = {
                            autoCompletePreset = it
                            onShowToast("已选择格式：$it", KlickToastTone.Success)
                        },
                        optionSupportingText = { preset ->
                            when {
                                preset.startsWith("PNG") -> "适合透明背景与线稿"
                                preset.startsWith("WebP") -> "体积与画质均衡"
                                preset.startsWith("AVIF") -> "更高压缩比"
                                else -> "通用静态图像编码"
                            }
                        },
                        label = "输出编码格式（支持关键字过滤与键盘选择）",
                        accent = KlickAccent.Mint,
                    )
                    KlickText(
                        text = "当前选中：${autoCompletePreset ?: "未选择"}",
                        style = KlickTextStyle.LabelSmall,
                        muted = true,
                    )
                }
            }
        }

        DemoSection(title = "KlickDatePicker · 日期与范围选择器（支持键盘输入切换）") {
            KlickSegmentedControl(
                options = listOf("单日选择", "范围选择"),
                selectedOption = dateMode,
                onOptionSelected = { dateMode = it },
                accent = KlickAccent.Yellow,
            )

            if (dateMode == "单日选择") {
                KlickDatePicker(
                    selectedDate = selectedDate,
                    onDateSelected = {
                        selectedDate = it
                        onShowToast("已选择日期：${it.formatIso()}", KlickToastTone.Default)
                    },
                    accent = KlickAccent.Yellow,
                )
            } else {
                KlickDateRangePicker(
                    startDate = rangeStart,
                    endDate = rangeEnd,
                    onRangeSelected = { start, end ->
                        rangeStart = start
                        rangeEnd = end
                        if (start != null && end != null) {
                            onShowToast("已选择范围：${start.formatIso()} ~ ${end.formatIso()}", KlickToastTone.Success)
                        }
                    },
                    accent = KlickAccent.Mint,
                )
            }

            val dateSummary = if (dateMode == "单日选择") {
                "当前日期：${selectedDate?.formatIso() ?: "未选择"}"
            } else {
                val startText = rangeStart?.formatIso() ?: "未选择"
                val endText = rangeEnd?.formatIso() ?: "未选择"
                "当前范围：$startText ~ $endText"
            }
            KlickText(text = dateSummary, style = KlickTextStyle.LabelMedium, muted = true)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                KlickButton(
                    text = "打开单日弹窗",
                    variant = KlickButtonVariant.Primary,
                    onClick = {
                        dateDialogInitialMode = KlickDatePickerDisplayMode.Picker
                        showDateDialog = true
                    },
                )
                KlickButton(
                    text = "键盘输入弹窗",
                    variant = KlickButtonVariant.Surface,
                    onClick = {
                        dateDialogInitialMode = KlickDatePickerDisplayMode.Input
                        showDateDialog = true
                    },
                )
                KlickButton(
                    text = "打开范围弹窗",
                    variant = KlickButtonVariant.Accent,
                    accent = KlickAccent.Mint,
                    onClick = { showDateRangeDialog = true },
                )
            }
        }

        DemoSection(title = "KlickTimePicker · 滚轮与键盘双模时间选择器") {
            KlickSegmentedControl(
                options = listOf("24 小时制", "12 小时制"),
                selectedOption = if (is24Hour) "24 小时制" else "12 小时制",
                onOptionSelected = { is24Hour = it == "24 小时制" },
                accent = KlickAccent.Blue,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                listOf(1, 5, 15).forEach { step ->
                    KlickChip(
                        label = "$step 分步长",
                        selected = minuteStep == step,
                        selectedAccent = KlickAccent.Blue,
                        onClick = { minuteStep = step },
                    )
                }
            }

            KlickTimePicker(
                hour = pickedHour,
                minute = pickedMinute,
                onTimeChange = { h, m ->
                    pickedHour = h
                    pickedMinute = m
                },
                is24Hour = is24Hour,
                minuteStep = minuteStep,
                accent = KlickAccent.Blue,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                KlickButton(
                    text = "打开时间选择弹窗",
                    variant = KlickButtonVariant.Primary,
                    onClick = {
                        timeDialogInitialMode = KlickTimePickerDisplayMode.Picker
                        showTimeDialog = true
                    },
                )
                KlickButton(
                    text = "键盘时间弹窗",
                    variant = KlickButtonVariant.Surface,
                    onClick = {
                        timeDialogInitialMode = KlickTimePickerDisplayMode.Input
                        showTimeDialog = true
                    },
                )
            }
        }

        DemoSection(title = "KlickColorPicker · 取色器与弹窗") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickSurface(
                            modifier = Modifier.size(32.dp),
                            shape = KlickTheme.shapes.small,
                            backgroundColor = pickedColor,
                            shadowEnabled = false,
                        ) {
                            Box(modifier = Modifier.background(pickedColor))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            KlickText(
                                text = "当前选中：${formatKlickHexColor(pickedColor, includeAlpha = showColorAlpha)}",
                                style = KlickTextStyle.TitleMedium,
                            )
                            KlickText(
                                text = if (showColorAlpha) "已开启透明度通道 (#AARRGGBB)" else "纯色模式 (#RRGGBB)",
                                style = KlickTextStyle.LabelSmall,
                                muted = true,
                            )
                        }
                    }
                    KlickSwitch(
                        checked = showColorAlpha,
                        onCheckedChange = { enabled ->
                            showColorAlpha = enabled
                            if (!enabled) {
                                pickedColor = pickedColor.copy(alpha = 1f)
                            }
                        },
                        checkedAccent = KlickAccent.Mint,
                    )
                }
            }

            KlickColorPicker(
                color = pickedColor,
                onColorChange = { pickedColor = it },
                originalColor = originalDemoColor,
                showAlpha = showColorAlpha,
            )

            KlickButton(
                text = "打开取色弹窗",
                variant = KlickButtonVariant.Primary,
                onClick = { showColorDialog = true },
            )
        }
    }

    KlickDatePickerDialog(
        visible = showDateDialog,
        onDismissRequest = { showDateDialog = false },
        initialSelectedDate = selectedDate,
        initialDisplayMode = dateDialogInitialMode,
        accent = KlickAccent.Yellow,
        onConfirm = { chosen ->
            selectedDate = chosen
            onShowToast("弹窗确认日期：${chosen.formatIso()}", KlickToastTone.Success)
        },
    )

    KlickDateRangePickerDialog(
        visible = showDateRangeDialog,
        onDismissRequest = { showDateRangeDialog = false },
        initialStartDate = rangeStart,
        initialEndDate = rangeEnd,
        accent = KlickAccent.Mint,
        onConfirm = { start, end ->
            rangeStart = start
            rangeEnd = end
            onShowToast("弹窗确认范围：${start.formatIso()} ~ ${end.formatIso()}", KlickToastTone.Success)
        },
    )

    KlickTimePickerDialog(
        visible = showTimeDialog,
        onDismissRequest = { showTimeDialog = false },
        initialHour = pickedHour,
        initialMinute = pickedMinute,
        initialDisplayMode = timeDialogInitialMode,
        is24Hour = is24Hour,
        minuteStep = minuteStep,
        accent = KlickAccent.Blue,
        onConfirm = { h, m ->
            pickedHour = h
            pickedMinute = m
            val hh = h.toString().padStart(2, '0')
            val mm = m.toString().padStart(2, '0')
            onShowToast("弹窗确认时间：$hh:$mm", KlickToastTone.Success)
        },
    )

    KlickColorPickerDialog(
        visible = showColorDialog,
        onDismissRequest = { showColorDialog = false },
        initialColor = pickedColor,
        originalColor = originalDemoColor,
        showAlpha = showColorAlpha,
        accent = KlickAccent.Primary,
        onConfirm = { chosen ->
            pickedColor = chosen
            onShowToast(
                "弹窗确认颜色：${formatKlickHexColor(chosen, includeAlpha = showColorAlpha)}",
                KlickToastTone.Success,
            )
        },
    )
}
