package com.klickui.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatTextdirectionLToR
import androidx.compose.material.icons.automirrored.outlined.FormatTextdirectionRToL
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.klickui.components.KlickButton
import com.klickui.components.KlickButtonVariant
import com.klickui.components.KlickChip
import com.klickui.components.KlickIconBadge
import com.klickui.components.KlickSearchBar
import com.klickui.components.KlickSearchSuggestion
import com.klickui.components.KlickSectionHeader
import com.klickui.components.KlickSurface
import com.klickui.components.KlickSwitch
import com.klickui.components.KlickText
import com.klickui.components.KlickTextStyle
import com.klickui.components.composite.KlickSettingRow
import com.klickui.icons.KlickIcons
import com.klickui.theme.KlickAccent
import com.klickui.theme.KlickMotion
import com.klickui.theme.KlickTheme
import com.klickui.theme.klickRevealOrigin
import com.klickui.theme.rememberKlickRevealOriginAnchor
import java.util.Locale

@Composable
fun TokensScreen() {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val shapes = KlickTheme.shapes
    val elevation = KlickTheme.elevation

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "语义色板 (${if (colors.isDark) "Dark Geek" else "Light"})")
            val semanticTokens = listOf(
                "canvas" to colors.canvas,
                "surface" to colors.surface,
                "onSurface" to colors.onSurface,
                "onSurfaceMuted" to colors.onSurfaceMuted,
                "primary" to colors.primary,
                "outline" to colors.outline,
                "outlineNav" to colors.outlineNav,
                "outlineAccent" to colors.outlineAccent,
                "shadow" to colors.shadow,
            )
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                    semanticTokens.forEach { (name, color) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(shapes.small)
                                        .background(color)
                                        .border(elevation.borderWidth, colors.outline, shapes.small),
                                )
                                KlickText(text = name, style = KlickTextStyle.LabelLarge)
                            }
                            KlickText(
                                text = color.toHexString(),
                                style = KlickTextStyle.LabelSmall,
                                muted = true,
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "多巴胺撞色板")
            val accentTokens = listOf(
                "accentYellow" to colors.accentYellow,
                "accentCoral" to colors.accentCoral,
                "accentMint" to colors.accentMint,
                "accentBlue" to colors.accentBlue,
                "accentPurple" to colors.accentPurple,
                "accentElectricPurple" to colors.accentElectricPurple,
            )
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                    accentTokens.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        ) {
                            pair.forEach { (name, swatch) ->
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(shapes.small)
                                            .background(swatch)
                                            .border(elevation.borderWidth, colors.outlineAccent, shapes.small),
                                    )
                                    Column {
                                        KlickText(text = name, style = KlickTextStyle.LabelSmall)
                                        KlickText(text = swatch.toHexString(), style = KlickTextStyle.LabelSmall, muted = true)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "圆角令牌 (Shapes)")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                val shapeItems = listOf(
                    "small\n10dp" to shapes.small,
                    "medium\n14dp" to shapes.medium,
                    "large\n18dp" to shapes.large,
                    "pill\n999dp" to shapes.pill,
                )
                shapeItems.forEach { (label, shape) ->
                    KlickSurface(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp),
                        shape = shape,
                        backgroundColor = colors.surface,
                        contentAlignment = Alignment.Center,
                    ) {
                        KlickText(
                            text = label,
                            style = KlickTextStyle.LabelSmall,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "间距比例尺 (Spacing)")
            val spacingItems: List<Pair<String, Dp>> = listOf(
                "gutterXs" to spacing.gutterXs,
                "gutterSm" to spacing.gutterSm,
                "gutterMd" to spacing.gutterMd,
                "gutterLg / pageMargin" to spacing.gutterLg,
                "gutterXl / section" to spacing.gutterXl,
            )
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                    spacingItems.forEach { (name, dpValue) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            KlickText(text = name, style = KlickTextStyle.LabelMedium)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(dpValue * 3)
                                        .height(10.dp)
                                        .clip(shapes.small)
                                        .background(colors.accentMint)
                                        .border(1.dp, colors.outlineAccent, shapes.small),
                                )
                                KlickText(
                                    text = "${dpValue.value.toInt()}dp",
                                    style = KlickTextStyle.LabelSmall,
                                    muted = true,
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "描边、硬投影与动效时长")
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                    KlickText(
                        text = "描边宽度：${elevation.borderWidth.value}dp",
                        style = KlickTextStyle.LabelLarge,
                    )
                    KlickText(
                        text = "硬投影：${elevation.shadowOffset.value.toInt()}dp · 按压贴合位移：${elevation.pressTranslation.value.toInt()}dp",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                    KlickText(
                        text = "state-switch ${KlickMotion.StateSwitchDurationMillis}ms · press ${KlickMotion.PressDownDurationMillis}ms · nav ${KlickMotion.NavPillSlideDurationMillis}ms · modal ${KlickMotion.ModalEnterDurationMillis}/${KlickMotion.ModalExitDurationMillis}ms · reveal ${KlickMotion.ThemeRevealDurationMillis}ms",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    onOpenCategory: (ComponentCategory) -> Unit,
) {
    val spacing = KlickTheme.spacing
    var query by remember { mutableStateOf("") }

    val trimmed = query.trim()
    val filtered = remember(trimmed) {
        if (trimmed.isEmpty()) {
            ShowcaseCatalog.allCategories
        } else {
            ShowcaseCatalog.allCategories.filter { item ->
                item.title.contains(trimmed, ignoreCase = true) ||
                    item.subtitle.contains(trimmed, ignoreCase = true) ||
                    item.keywords.any { it.contains(trimmed, ignoreCase = true) }
            }
        }
    }
    val suggestions = remember(trimmed, filtered) {
        if (trimmed.isEmpty()) {
            emptyList()
        } else {
            filtered.map { item ->
                KlickSearchSuggestion(
                    title = item.title,
                    tag = if (item.implemented) item.category.name else "占位",
                    icon = item.icon,
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        KlickSearchBar(
            query = query,
            onQueryChange = { query = it },
            placeholder = "搜索基础组件、组合组件或分类...",
            suggestions = suggestions,
            showSuggestions = suggestions.isNotEmpty(),
            onSuggestionClick = { suggestion ->
                query = suggestion.title
            },
        )

        if (filtered.isEmpty()) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                ) {
                    KlickText(text = "未找到匹配组件分类", style = KlickTextStyle.LabelLarge)
                    KlickText(
                        text = "试试搜索 “Dropdown”、“Segmented”、“Stepper” 或 “Dropzone”",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                filtered.forEach { item ->
                    KlickSurface(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenCategory(item.category) },
                        contentPadding = PaddingValues(spacing.gutterLg),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KlickIconBadge(icon = item.icon, accent = item.accent)
                            Spacer(modifier = Modifier.width(spacing.gutterMd))
                            Column(modifier = Modifier.weight(1f)) {
                                KlickText(
                                    text = item.title,
                                    style = KlickTextStyle.TitleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                KlickText(
                                    text = item.subtitle,
                                    style = KlickTextStyle.LabelSmall,
                                    muted = true,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onToggleTheme: (Offset?) -> Unit,
    navAccent: KlickAccent,
    onNavAccentChange: (KlickAccent) -> Unit,
    rtlLayout: Boolean,
    onToggleRtl: () -> Unit,
) {
    val spacing = KlickTheme.spacing
    val themeSwitchOrigin = rememberKlickRevealOriginAnchor()

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        KlickSettingRow(
            title = if (darkTheme) "深色极客模式" else "浅色清爽模式",
            subtitle = if (darkTheme) "3dp #000000 硬投影 · 3dp 按压贴合" else "2dp #1E1E1E 硬投影 · 2dp 按压贴合",
            icon = if (darkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
            accent = KlickAccent.Yellow,
        ) {
            KlickSwitch(
                checked = darkTheme,
                onCheckedChange = { onToggleTheme(themeSwitchOrigin.centerInRoot) },
                modifier = Modifier.klickRevealOrigin(themeSwitchOrigin),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "导航胶囊激活色")
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    KlickAccent.entries.forEach { accent ->
                        KlickChip(
                            label = accent.displayLabel(),
                            selected = accent == navAccent,
                            selectedAccent = accent,
                            onClick = { onNavAccentChange(accent) },
                        )
                    }
                }
            }
        }

        KlickSettingRow(
            title = "布局方向 (LTR / RTL)",
            subtitle = if (rtlLayout) "当前：从右到左 (RTL)" else "当前：从左到右 (LTR)",
            icon = if (rtlLayout) {
                Icons.AutoMirrored.Outlined.FormatTextdirectionLToR
            } else {
                Icons.AutoMirrored.Outlined.FormatTextdirectionRToL
            },
            accent = KlickAccent.Mint,
        ) {
            KlickButton(
                text = if (rtlLayout) "切至 LTR" else "切至 RTL",
                variant = KlickButtonVariant.Surface,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                onClick = onToggleRtl,
            )
        }

        KlickSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(spacing.gutterLg),
        ) {
            KlickText(text = "关于 KlickUI", style = KlickTextStyle.TitleMedium)
            Spacer(modifier = Modifier.height(spacing.gutterXs))
            KlickText(
                text = "KlickUI · 轻新粗野主义 Jetpack Compose 组件库与业务组合组件展示目录。",
                style = KlickTextStyle.BodyMedium,
                muted = true,
            )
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
