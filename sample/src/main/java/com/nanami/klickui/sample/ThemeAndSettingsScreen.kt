package com.nanami.klickui.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatTextdirectionLToR
import androidx.compose.material.icons.automirrored.outlined.FormatTextdirectionRToL
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickSectionHeader
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.lists.KlickCollapsibleBox
import com.nanami.klickui.components.lists.KlickGroupedList
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.components.preferences.KlickColorPreferenceRow
import com.nanami.klickui.components.preferences.KlickEditTextPreferenceRow
import com.nanami.klickui.components.preferences.KlickListPreferenceRow
import com.nanami.klickui.components.preferences.KlickMultiSelectPreferenceRow
import com.nanami.klickui.components.preferences.KlickSettingRow
import com.nanami.klickui.components.preferences.KlickSliderPreferenceRow
import com.nanami.klickui.components.preferences.KlickThemePaletteDefaults
import com.nanami.klickui.components.preferences.KlickThemePaletteRow
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.sample.demos.DemoList
import com.nanami.klickui.sample.demos.SamplePageLayout
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickAccentStyle
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.KlickThemeSpec
import com.nanami.klickui.theme.klickRevealOrigin
import com.nanami.klickui.theme.rememberKlickRevealOriginAnchor
import java.util.Locale
import kotlin.math.roundToInt

private val ExportFlagOptions = listOf(
    "保留 EXIF 参数",
    "嵌入色彩配置文件",
    "自动生成缩略图",
)

@Composable
fun ThemeAndSettingsScreen(
    layout: SamplePageLayout,
    darkTheme: Boolean,
    onToggleTheme: (Offset?) -> Unit,
    amoled: Boolean,
    onToggleAmoled: () -> Unit,
    tintCanvasWithBrand: Boolean,
    onToggleCanvasTint: () -> Unit,
    accentStyle: KlickAccentStyle,
    onAccentStyleChange: (KlickAccentStyle) -> Unit,
    onApplyThemeSpec: (KlickThemeSpec) -> Unit,
    navAccent: KlickAccent,
    onNavAccentChange: (KlickAccent) -> Unit,
    rtlLayout: Boolean,
    onToggleRtl: () -> Unit,
    onShowToast: (String, KlickToastTone) -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val currentSpec = KlickTheme.spec
    val themeSwitchOrigin = rememberKlickRevealOriginAnchor()

    var selectedFlags by remember { mutableStateOf(setOf("保留 EXIF 参数", "自动生成缩略图")) }
    var filePrefix by rememberSaveable { mutableStateOf("klick_export") }
    var exportQuality by rememberSaveable { mutableFloatStateOf(0.85f) }
    var cacheLimitMb by rememberSaveable { mutableFloatStateOf(256f) }
    var customTintColor by remember { mutableStateOf(Color(0xFF3A86FF)) }
    var watermarkTint by remember { mutableStateOf(Color(0x99FF6B6B)) }
    var tokensExpanded by rememberSaveable { mutableStateOf(false) }

    val semanticSwatches = listOf(
        "canvas" to colors.canvas,
        "surface" to colors.surface,
        "surfaceElevated" to colors.surfaceElevated,
        "primary" to colors.primary,
        "outline" to colors.outline,
        "error" to colors.error,
    )

    DemoList(layout) {
        item(key = "theme-appearance") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSectionHeader(title = "主题与外观")

                val palettePresets = KlickThemePaletteDefaults.localizedPresets()
                KlickThemePaletteRow(
                    title = "主题色板预设",
                    presets = palettePresets,
                    selectedSpec = currentSpec,
                    onSpecSelected = { spec ->
                        onApplyThemeSpec(spec)
                        val label = palettePresets
                            .firstOrNull { it.spec == spec }?.label ?: "自定义"
                        onShowToast("已切换色板：$label", KlickToastTone.Success)
                    },
                    accent = KlickAccent.Primary,
                )

                KlickSettingRow(
                    title = if (darkTheme) "深色极客模式" else "浅色清爽模式",
                    subtitle = if (darkTheme) "3dp 硬投影 · 3dp 按压贴合" else "2dp 硬投影 · 2dp 按压贴合",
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
                    subtitle = if (darkTheme) "使用 #000000 纯黑背景" else "仅在深色模式下生效",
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

                KlickSettingRow(
                    title = "画布随主色协调",
                    subtitle = if (tintCanvasWithBrand) "底色吸收主色温度" else "纯净中性画布",
                    icon = KlickIcons.Palette,
                    accent = KlickAccent.Purple,
                ) {
                    KlickSwitch(
                        checked = tintCanvasWithBrand,
                        onCheckedChange = { onToggleCanvasTint() },
                        checkedAccent = KlickAccent.Purple,
                    )
                }

                KlickListPreferenceRow(
                    title = "强调色风格",
                    icon = KlickIcons.Tune,
                    options = KlickAccentStyle.entries,
                    selectedOption = accentStyle,
                    optionLabel = { it.displayLabel() },
                    onOptionSelected = { style ->
                        onAccentStyleChange(style)
                        onShowToast("强调色风格：${style.displayLabel()}", KlickToastTone.Success)
                    },
                    accent = KlickAccent.Mint,
                )

                KlickListPreferenceRow(
                    title = "导航胶囊激活色",
                    icon = KlickIcons.Star,
                    options = KlickAccent.entries,
                    selectedOption = navAccent,
                    optionLabel = { it.displayLabel() },
                    onOptionSelected = { accent ->
                        onNavAccentChange(accent)
                        onShowToast("导航高亮：${accent.displayLabel()}", KlickToastTone.Default)
                    },
                    accent = navAccent,
                )
            }
        }

        item(key = "preference-controls") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSectionHeader(title = "设置组件与布局")

                KlickMultiSelectPreferenceRow(
                    title = "导出附带选项",
                    icon = KlickIcons.SelectAll,
                    options = ExportFlagOptions,
                    selectedOptions = selectedFlags,
                    onConfirm = { updated ->
                        selectedFlags = updated
                        onShowToast("已保存 ${updated.size} 项设置", KlickToastTone.Success)
                    },
                    accent = KlickAccent.Mint,
                )

                KlickEditTextPreferenceRow(
                    title = "导出文件名前缀",
                    icon = KlickIcons.Description,
                    value = filePrefix,
                    placeholder = "例如 klick_export",
                    inputLabel = "文件名前缀",
                    supportingText = "支持字母、数字、下划线或短横线",
                    trimOnConfirm = true,
                    validator = { text ->
                        when {
                            text.isBlank() -> "前缀不能为空"
                            !text.all { it.isLetterOrDigit() || it == '_' || it == '-' } -> "仅允许字母、数字、_ 或 -"
                            else -> null
                        }
                    },
                    onConfirm = { updated ->
                        filePrefix = updated
                        onShowToast("前缀已更新为 $updated", KlickToastTone.Success)
                    },
                    accent = KlickAccent.Blue,
                )

                KlickSettingRow(
                    title = "从右到左布局 (RTL)",
                    subtitle = if (rtlLayout) "当前：RTL" else "当前：LTR",
                    icon = if (rtlLayout) {
                        Icons.AutoMirrored.Outlined.FormatTextdirectionLToR
                    } else {
                        Icons.AutoMirrored.Outlined.FormatTextdirectionRToL
                    },
                    accent = KlickAccent.Mint,
                ) {
                    KlickSwitch(
                        checked = rtlLayout,
                        onCheckedChange = { onToggleRtl() },
                        checkedAccent = KlickAccent.Mint,
                    )
                }

                KlickGroupedList(
                    title = "滑块与取色偏好行（分组内嵌适配）",
                    dividerStartPadding = 64.dp,
                ) {
                    item(key = "pref_export_quality") {
                        KlickSliderPreferenceRow(
                            title = "图片导出质量",
                            subtitle = "行内直接拖动调节，复用 KlickLabeledSlider",
                            icon = KlickIcons.Compress,
                            value = exportQuality,
                            onValueChange = { exportQuality = it },
                            onValueChangeFinished = {
                                onShowToast("导出质量：${(exportQuality * 100f).roundToInt()}%", KlickToastTone.Default)
                            },
                            accent = KlickAccent.Mint,
                        )
                    }
                    item(key = "pref_cache_limit") {
                        KlickSliderPreferenceRow(
                            title = "缓存上限",
                            icon = KlickIcons.Folder,
                            value = cacheLimitMb,
                            onValueChange = { cacheLimitMb = it },
                            valueRange = 64f..512f,
                            steps = 6,
                            valueFormatter = { "${it.roundToInt()} MB" },
                            accent = KlickAccent.Yellow,
                        )
                    }
                    item(key = "pref_custom_brand") {
                        KlickColorPreferenceRow(
                            title = "自定义强调色",
                            color = customTintColor,
                            onColorSelected = { picked ->
                                customTintColor = picked
                                onShowToast("已选取颜色：${picked.toHexString()}", KlickToastTone.Success)
                            },
                            accent = KlickAccent.Blue,
                        )
                    }
                    item(key = "pref_watermark_tint") {
                        KlickColorPreferenceRow(
                            title = "水印叠色（含透明度）",
                            subtitle = "点击打开取色弹窗",
                            icon = KlickIcons.Image,
                            color = watermarkTint,
                            showAlpha = true,
                            onColorSelected = { picked ->
                                watermarkTint = picked
                                onShowToast("水印色更新：${picked.toHexString()}", KlickToastTone.Success)
                            },
                            accent = KlickAccent.Coral,
                        )
                    }
                }
            }
        }

        item(key = "semantic-tokens-summary") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = spacing.gutterLg, vertical = spacing.gutterSm),
            ) {
                KlickCollapsibleBox(
                    title = "核心语义色板与投影规格",
                    subtitle = "描边 ${elevation.borderWidth.value}dp · 硬投影 ${elevation.shadowOffset.value.toInt()}dp",
                    expanded = tokensExpanded,
                    onExpandedChange = { tokensExpanded = it },
                ) {
                    semanticSwatches.forEach { (name, color) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(KlickTheme.shapes.small)
                                        .background(color)
                                        .border(1.dp, colors.outline, KlickTheme.shapes.small),
                                )
                                KlickText(text = name, style = KlickTextStyle.LabelMedium)
                            }
                            KlickText(text = color.toHexString(), style = KlickTextStyle.LabelSmall, muted = true)
                        }
                    }
                    KlickDivider(thickness = 1.dp, color = colors.divider)
                    KlickText(
                        text = "圆角：small 10dp / medium 14dp / large 18dp · 按压贴合 ${elevation.pressTranslation.value.toInt()}dp",
                        style = KlickTextStyle.LabelSmall,
                        muted = true,
                    )
                }
            }
        }
    }
}

private fun Color.toHexString(): String {
    val argb = toArgb()
    val alpha = (argb ushr 24) and 0xFF
    return if (alpha == 0xFF) {
        String.format(Locale.US, "#%06X", argb and 0xFFFFFF)
    } else {
        String.format(Locale.US, "#%08X", argb)
    }
}
