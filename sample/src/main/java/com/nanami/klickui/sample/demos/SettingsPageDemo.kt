package com.nanami.klickui.sample.demos

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.foundation.KlickSectionHeader
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.components.preferences.KlickEditTextPreferenceRow
import com.nanami.klickui.components.preferences.KlickListPreferenceRow
import com.nanami.klickui.components.preferences.KlickMultiSelectPreferenceRow
import com.nanami.klickui.components.preferences.KlickSettingRow
import com.nanami.klickui.components.preferences.KlickThemePaletteDefaults
import com.nanami.klickui.components.preferences.KlickThemePaletteRow
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.KlickThemeSpec
import com.nanami.klickui.theme.klickRevealOrigin
import com.nanami.klickui.theme.rememberKlickRevealOriginAnchor

private data class ExportFormatOption(
    val id: String,
    val label: String,
    val description: String,
)

private val ExportFormatOptions = listOf(
    ExportFormatOption("png", "PNG 无损", "保留透明通道与像素精度"),
    ExportFormatOption("webp", "WebP 高效", "体积更小，兼顾清晰度与加载速度"),
    ExportFormatOption("avif", "AVIF 高动态", "新一代高压缩率图像编码"),
    ExportFormatOption("jpeg", "JPEG 标准", "通用设备与社交平台兼容性最佳"),
)

private val ExportFlagOptions = listOf(
    "保留 EXIF 参数",
    "嵌入色彩配置文件",
    "自动生成缩略图",
    "导出后定位文件",
)

private val NotificationChannelOptions = listOf(
    "应用内横幅",
    "桌面系统通知",
    "完成提示音",
    "邮件日报摘要",
)

@Composable
fun SettingsPageDemo(
    darkTheme: Boolean,
    onToggleTheme: (Offset?) -> Unit,
    amoled: Boolean,
    onToggleAmoled: () -> Unit,
    onApplyThemeSpec: (KlickThemeSpec) -> Unit,
    onShowToast: (String, KlickToastTone) -> Unit,
) {
    val spacing = KlickTheme.spacing
    val currentSpec = KlickTheme.spec
    val themeSwitchOrigin = rememberKlickRevealOriginAnchor()

    var selectedFormatId by rememberSaveable { mutableStateOf("webp") }
    var selectedExportFlags by remember {
        mutableStateOf(setOf("保留 EXIF 参数", "自动生成缩略图"))
    }
    var selectedChannels by remember {
        mutableStateOf(setOf("应用内横幅", "完成提示音"))
    }
    var filePrefix by rememberSaveable { mutableStateOf("klick_export") }
    var outputQuality by rememberSaveable { mutableStateOf("92") }
    var hapticsEnabled by rememberSaveable { mutableStateOf(true) }
    var autoSyncEnabled by rememberSaveable { mutableStateOf(true) }
    var lockAdvancedPrefs by rememberSaveable { mutableStateOf(false) }

    val selectedFormat = remember(selectedFormatId) {
        ExportFormatOptions.firstOrNull { it.id == selectedFormatId } ?: ExportFormatOptions.first()
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "外观与主题")

            KlickThemePaletteRow(
                title = "主题色板预设",
                presets = KlickThemePaletteDefaults.presets,
                selectedSpec = currentSpec,
                onSpecSelected = { spec ->
                    onApplyThemeSpec(spec)
                    val presetName = KlickThemePaletteDefaults.presets
                        .firstOrNull { it.spec == spec }
                        ?.label ?: "自定义配色"
                    onShowToast("已切换主题色板：$presetName", KlickToastTone.Success)
                },
                accent = KlickAccent.Primary,
            )

            KlickSettingRow(
                title = if (darkTheme) "深色极客模式" else "浅色清爽模式",
                subtitle = if (darkTheme) "3dp 硬投影 · 高对比霓虹点缀" else "2dp 硬投影 · 纸张明快层次",
                icon = if (darkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                accent = KlickAccent.Yellow,
            ) {
                KlickSwitch(
                    checked = darkTheme,
                    onCheckedChange = { onToggleTheme(themeSwitchOrigin.centerInRoot) },
                    modifier = Modifier.klickRevealOrigin(themeSwitchOrigin),
                )
            }

            KlickSettingRow(
                title = "AMOLED 纯黑画布",
                subtitle = if (darkTheme) "使用 #000000 纯黑背景降低功耗" else "仅在深色模式下可用",
                icon = Icons.Outlined.Contrast,
                accent = KlickAccent.Blue,
                enabled = darkTheme,
            ) {
                KlickSwitch(
                    checked = amoled,
                    enabled = darkTheme,
                    onCheckedChange = { onToggleAmoled() },
                    checkedAccent = KlickAccent.Blue,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "导出与交互偏好")

            KlickListPreferenceRow(
                title = "默认导出格式",
                icon = KlickIcons.Layers,
                options = ExportFormatOptions,
                selectedOption = selectedFormat,
                optionLabel = { it.label },
                optionSubtitle = { it.description },
                onOptionSelected = { option ->
                    selectedFormatId = option.id
                    onShowToast("默认格式已切换为 ${option.label}", KlickToastTone.Success)
                },
                accent = KlickAccent.Yellow,
            )

            KlickMultiSelectPreferenceRow(
                title = "导出附带选项",
                icon = KlickIcons.Tune,
                options = ExportFlagOptions,
                selectedOptions = selectedExportFlags,
                onConfirm = { updated ->
                    selectedExportFlags = updated
                    onShowToast("已保存 ${updated.size} 项导出选项", KlickToastTone.Success)
                },
                onDismiss = {
                    onShowToast("已取消修改导出选项", KlickToastTone.Default)
                },
                accent = KlickAccent.Mint,
            )

            KlickMultiSelectPreferenceRow(
                title = "通知提醒通道",
                subtitle = "至少保留一项提醒方式",
                icon = KlickIcons.Info,
                options = NotificationChannelOptions,
                selectedOptions = selectedChannels,
                minSelectedCount = 1,
                summaryFormatter = { selected -> "已启用 ${selected.size} 项" },
                onConfirm = { updated ->
                    selectedChannels = updated
                    onShowToast("已更新提醒通道（${updated.size} 项）", KlickToastTone.Success)
                },
                accent = KlickAccent.Purple,
            )

            KlickEditTextPreferenceRow(
                title = "导出文件名前缀",
                icon = KlickIcons.Description,
                value = filePrefix,
                placeholder = "请输入前缀，如 klick_export",
                inputLabel = "文件名前缀",
                supportingText = "仅支持字母、数字、下划线或短横线",
                trimOnConfirm = true,
                validator = { text ->
                    when {
                        text.isBlank() -> "前缀不能为空"
                        text.length > 24 -> "长度不能超过 24 个字符"
                        !text.all { it.isLetterOrDigit() || it == '_' || it == '-' } ->
                            "仅允许字母、数字、下划线与短横线"
                        else -> null
                    }
                },
                onConfirm = { updated ->
                    filePrefix = updated
                    onShowToast("文件名前缀已更新为 $updated", KlickToastTone.Success)
                },
                onDismiss = {
                    onShowToast("保留原前缀：$filePrefix", KlickToastTone.Default)
                },
                accent = KlickAccent.Blue,
            )

            KlickEditTextPreferenceRow(
                title = "有损压缩画质",
                subtitle = "适用于 WebP / AVIF / JPEG",
                icon = KlickIcons.Compress,
                value = outputQuality,
                placeholder = "1 – 100",
                inputLabel = "画质百分比",
                supportingText = "推荐设置为 80 – 95 之间",
                summaryFormatter = { "$it%" },
                trimOnConfirm = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                validator = { text ->
                    val number = text.toIntOrNull()
                    when {
                        number == null -> "请输入有效的整数"
                        number !in 1..100 -> "请输入 1 到 100 之间的数值"
                        else -> null
                    }
                },
                onConfirm = { updated ->
                    outputQuality = updated
                    onShowToast("输出画质已设为 $updated%", KlickToastTone.Success)
                },
                accent = KlickAccent.Coral,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "体验与控制")

            KlickSettingRow(
                title = "物理按压触感反馈",
                subtitle = "100ms 机械按压同步轻震动",
                icon = KlickIcons.TouchApp,
                accent = KlickAccent.Mint,
            ) {
                KlickSwitch(
                    checked = hapticsEnabled,
                    onCheckedChange = { enabled ->
                        hapticsEnabled = enabled
                        onShowToast(
                            if (enabled) "已开启物理触感反馈" else "已关闭物理触感反馈",
                            KlickToastTone.Default,
                        )
                    },
                    checkedAccent = KlickAccent.Mint,
                )
            }

            KlickSettingRow(
                title = "锁定下方高级设置",
                subtitle = "用于验证所有设置行与色板的禁用态样式一致性",
                icon = KlickIcons.Warning,
                accent = KlickAccent.Coral,
            ) {
                KlickSwitch(
                    checked = lockAdvancedPrefs,
                    onCheckedChange = { lockAdvancedPrefs = it },
                    checkedAccent = KlickAccent.Coral,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(
                title = if (lockAdvancedPrefs) "高级设置（已锁定禁用）" else "高级设置（可交互）",
            )

            val advancedEnabled = !lockAdvancedPrefs

            KlickSettingRow(
                title = "工作区自动云同步",
                subtitle = "变更后自动备份配置",
                icon = KlickIcons.Bolt,
                accent = KlickAccent.Yellow,
                enabled = advancedEnabled,
            ) {
                KlickSwitch(
                    checked = autoSyncEnabled,
                    enabled = advancedEnabled,
                    onCheckedChange = { autoSyncEnabled = it },
                )
            }

            KlickListPreferenceRow(
                title = "默认导出格式（联动校验）",
                icon = KlickIcons.Layers,
                options = ExportFormatOptions,
                selectedOption = selectedFormat,
                optionLabel = { it.label },
                onOptionSelected = { selectedFormatId = it.id },
                accent = KlickAccent.Yellow,
                enabled = advancedEnabled,
            )

            KlickMultiSelectPreferenceRow(
                title = "导出附带选项（联动校验）",
                icon = KlickIcons.Tune,
                options = ExportFlagOptions,
                selectedOptions = selectedExportFlags,
                onConfirm = { selectedExportFlags = it },
                accent = KlickAccent.Mint,
                enabled = advancedEnabled,
            )

            KlickEditTextPreferenceRow(
                title = "导出文件名前缀（联动校验）",
                icon = KlickIcons.Description,
                value = filePrefix,
                onConfirm = { filePrefix = it },
                accent = KlickAccent.Blue,
                enabled = advancedEnabled,
            )

            KlickThemePaletteRow(
                title = "独立主题色板（联动校验）",
                selectedSpec = currentSpec,
                onSpecSelected = onApplyThemeSpec,
                accent = KlickAccent.Purple,
                enabled = advancedEnabled,
            )
        }
    }
}

@Preview(name = "SettingsPageDemo Light", showBackground = true)
@Composable
private fun SettingsPageDemoLightPreview() {
    SettingsPageDemoPreviewContent(darkTheme = false)
}

@Preview(
    name = "SettingsPageDemo Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SettingsPageDemoDarkPreview() {
    SettingsPageDemoPreviewContent(darkTheme = true)
}

@Composable
private fun SettingsPageDemoPreviewContent(darkTheme: Boolean) {
    var spec by remember { mutableStateOf(KlickThemeSpec.Default) }
    var isDark by remember { mutableStateOf(darkTheme) }
    var isAmoled by remember { mutableStateOf(false) }

    KlickTheme(spec = spec, darkTheme = isDark, amoled = isAmoled) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            SettingsPageDemo(
                darkTheme = isDark,
                onToggleTheme = { isDark = !isDark },
                amoled = isAmoled,
                onToggleAmoled = { isAmoled = !isAmoled },
                onApplyThemeSpec = { spec = it },
                onShowToast = { _, _ -> },
            )
        }
    }
}
