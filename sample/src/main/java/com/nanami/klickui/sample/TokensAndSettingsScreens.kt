package com.nanami.klickui.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.KlickButton
import com.nanami.klickui.components.KlickButtonVariant
import com.nanami.klickui.components.KlickChip
import com.nanami.klickui.components.KlickDivider
import com.nanami.klickui.components.KlickEmptyState
import com.nanami.klickui.components.KlickSearchBar
import com.nanami.klickui.components.KlickSearchSuggestion
import com.nanami.klickui.components.KlickSurface
import com.nanami.klickui.components.KlickSwitch
import com.nanami.klickui.components.KlickText
import com.nanami.klickui.components.KlickTextStyle
import com.nanami.klickui.components.KlickToastTone
import com.nanami.klickui.components.composite.KlickSegmentedControl
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.sample.demos.DemoList
import com.nanami.klickui.sample.demos.DemoSection
import com.nanami.klickui.sample.demos.SampleGroupedCard
import com.nanami.klickui.sample.demos.SampleGroupedRow
import com.nanami.klickui.sample.demos.SamplePageLayout
import com.nanami.klickui.sample.demos.SampleViewportBody
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.klickRevealOrigin
import com.nanami.klickui.theme.rememberKlickRevealOriginAnchor
import java.util.Locale

@Composable
fun TokensScreen(
    layout: SamplePageLayout,
    onShowToast: (String, KlickToastTone) -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val shapes = KlickTheme.shapes
    val elevation = KlickTheme.elevation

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
    val accentTokens = listOf(
        "accentYellow" to colors.accentYellow,
        "accentCoral" to colors.accentCoral,
        "accentMint" to colors.accentMint,
        "accentBlue" to colors.accentBlue,
        "accentPurple" to colors.accentPurple,
        "accentElectricPurple" to colors.accentElectricPurple,
    )
    val spacingItems: List<Pair<String, Dp>> = listOf(
        "gutterXs" to spacing.gutterXs,
        "gutterSm" to spacing.gutterSm,
        "gutterMd" to spacing.gutterMd,
        "gutterLg / pageMargin" to spacing.gutterLg,
        "gutterXl / section" to spacing.gutterXl,
    )

    DemoList(layout) {
        item(key = "tokens-dual-mode") {
            DemoSection(
                title = "双模式视觉对比",
                footer = "Light 2dp #1E1E1E 硬投影 · Dark Geek 3dp #000000 硬投影",
            ) {
                DualModeComparisonBlock(
                    onAction = { modeLabel ->
                        onShowToast("已触发 $modeLabel 模式按压反馈", KlickToastTone.Default)
                    },
                )
            }
        }

        item(key = "tokens-semantic-colors") {
            DemoSection(title = "语义色板 (${if (colors.isDark) "Dark Geek" else "Light"})") {
                SampleGroupedCard {
                    semanticTokens.forEachIndexed { index, (name, color) ->
                        SampleGroupedRow(
                            title = name,
                            value = color.toHexString(),
                            showTopSeparator = index > 0,
                            leadingContent = {
                                TokenColorSwatch(
                                    color = color,
                                    borderColor = colors.outline,
                                )
                            },
                        )
                    }
                }
            }
        }

        item(key = "tokens-accent-colors") {
            DemoSection(title = "多巴胺撞色板") {
                SampleGroupedCard {
                    accentTokens.forEachIndexed { index, (name, swatch) ->
                        SampleGroupedRow(
                            title = name,
                            value = swatch.toHexString(),
                            showTopSeparator = index > 0,
                            leadingContent = {
                                TokenColorSwatch(
                                    color = swatch,
                                    borderColor = colors.outlineAccent,
                                )
                            },
                        )
                    }
                }
            }
        }

        item(key = "tokens-shapes-elevation") {
            DemoSection(title = "圆角与硬投影规格") {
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

                SampleGroupedCard {
                    SampleGroupedRow(
                        title = "描边宽度",
                        value = "${elevation.borderWidth.value}dp",
                        showTopSeparator = false,
                    )
                    SampleGroupedRow(
                        title = "硬投影偏移",
                        value = "${elevation.shadowOffset.value.toInt()}dp",
                    )
                    SampleGroupedRow(
                        title = "按压贴合位移",
                        value = "${elevation.pressTranslation.value.toInt()}dp",
                    )
                }
            }
        }

        item(key = "tokens-spacing") {
            DemoSection(title = "间距比例尺") {
                SampleGroupedCard {
                    spacingItems.forEachIndexed { index, (name, dpValue) ->
                        SampleGroupedRow(
                            title = name,
                            value = "${dpValue.value.toInt()}dp",
                            showTopSeparator = index > 0,
                            trailing = {
                                Box(
                                    modifier = Modifier
                                        .width(dpValue * 2.5f)
                                        .height(10.dp)
                                        .clip(shapes.small)
                                        .background(colors.accentMint)
                                        .border(1.dp, colors.outlineAccent, shapes.small),
                                )
                            },
                        )
                    }
                }
            }
        }

        item(key = "tokens-motion") {
            DemoSection(title = "动效时长基准") {
                SampleGroupedCard {
                    SampleGroupedRow(
                        title = "状态切换 (stateSwitch)",
                        value = "${KlickMotion.StateSwitchDurationMillis}ms",
                        showTopSeparator = false,
                    )
                    SampleGroupedRow(
                        title = "物理按压 (pressDown)",
                        value = "${KlickMotion.PressDownDurationMillis}ms",
                    )
                    SampleGroupedRow(
                        title = "导航胶囊滑动 (navPillSlide)",
                        value = "${KlickMotion.NavPillSlideDurationMillis}ms",
                    )
                    SampleGroupedRow(
                        title = "Tab 切换 (tabSwitch)",
                        value = "${KlickMotion.TabSwitchDurationMillis}ms",
                    )
                    SampleGroupedRow(
                        title = "页面转场 (pageEnter / pageExit)",
                        value = "${KlickMotion.PageEnterDurationMillis} / ${KlickMotion.PageExitDurationMillis}ms",
                    )
                    SampleGroupedRow(
                        title = "弹窗进出 (modal)",
                        value = "${KlickMotion.ModalEnterDurationMillis} / ${KlickMotion.ModalExitDurationMillis}ms",
                    )
                    SampleGroupedRow(
                        title = "主题揭幕 (themeReveal)",
                        value = "${KlickMotion.ThemeRevealDurationMillis}ms",
                    )
                }
            }
        }
    }
}

@Composable
private fun TokenColorSwatch(
    color: Color,
    borderColor: Color,
) {
    val shapes = KlickTheme.shapes
    val elevation = KlickTheme.elevation
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(shapes.small)
            .background(color)
            .border(elevation.borderWidth, borderColor, shapes.small),
    )
}

@Composable
fun SearchScreen(
    layout: SamplePageLayout,
    onOpenCategory: (ComponentCategory) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }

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
                    tag = item.category.name,
                    icon = item.icon,
                )
            }
        }
    }

    DemoList(layout) {
        item(key = "search-body") {
            SampleViewportBody(verticalArrangement = Arrangement.spacedBy(20.dp)) {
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
                    KlickEmptyState(
                        title = "未找到匹配组件分类",
                        subtitle = "试试搜索 “PopupMenu”、“ExpandableCard”、“ListItem” 或 “Scaffold”",
                        icon = KlickIcons.Search,
                        accent = KlickAccent.Yellow,
                        actionText = "清空搜索词",
                        onAction = { query = "" },
                    )
                } else {
                    DemoSection(
                        title = if (trimmed.isEmpty()) "全部分类" else "匹配结果 (${filtered.size})",
                    ) {
                        SampleGroupedCard {
                            filtered.forEachIndexed { index, item ->
                                SampleGroupedRow(
                                    title = item.title,
                                    subtitle = item.subtitle,
                                    icon = item.icon,
                                    iconAccent = item.accent,
                                    showTopSeparator = index > 0,
                                    showDisclosure = true,
                                    onClick = { onOpenCategory(item.category) },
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
    layout: SamplePageLayout,
    darkTheme: Boolean,
    onToggleTheme: (Offset?) -> Unit,
    navAccent: KlickAccent,
    onNavAccentChange: (KlickAccent) -> Unit,
    rtlLayout: Boolean,
    onToggleRtl: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val themeSwitchOrigin = rememberKlickRevealOriginAnchor()

    DemoList(layout) {
        item(key = "settings-body") {
            SampleViewportBody(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                DemoSection(title = "外观") {
                    SampleGroupedCard {
                        SampleGroupedRow(
                            title = if (darkTheme) "深色极客模式" else "浅色清爽模式",
                            subtitle = if (darkTheme) "3dp #000000 硬投影 · 3dp 按压贴合" else "2dp #1E1E1E 硬投影 · 2dp 按压贴合",
                            icon = if (darkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                            iconAccent = KlickAccent.Yellow,
                            showTopSeparator = false,
                            trailing = {
                                KlickSwitch(
                                    checked = darkTheme,
                                    onCheckedChange = { onToggleTheme(themeSwitchOrigin.centerInRoot) },
                                    modifier = Modifier.klickRevealOrigin(themeSwitchOrigin),
                                )
                            },
                        )

                        KlickDivider(
                            thickness = 1.dp,
                            color = colors.outline.copy(alpha = 0.2f),
                            modifier = Modifier.padding(start = spacing.gutterLg),
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.gutterLg, vertical = spacing.gutterMd),
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                KlickText(
                                    text = "导航胶囊激活色",
                                    style = KlickTextStyle.TitleMedium,
                                )
                                KlickText(
                                    text = navAccent.displayLabel(),
                                    style = KlickTextStyle.LabelSmall,
                                    muted = true,
                                )
                            }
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
                }

                DemoSection(title = "布局") {
                    SampleGroupedCard {
                        SampleGroupedRow(
                            title = "从右到左布局 (RTL)",
                            subtitle = if (rtlLayout) "当前：从右到左 (RTL)" else "当前：从左到右 (LTR)",
                            icon = if (rtlLayout) {
                                Icons.AutoMirrored.Outlined.FormatTextdirectionLToR
                            } else {
                                Icons.AutoMirrored.Outlined.FormatTextdirectionRToL
                            },
                            iconAccent = KlickAccent.Mint,
                            showTopSeparator = false,
                            trailing = {
                                KlickSwitch(
                                    checked = rtlLayout,
                                    onCheckedChange = { onToggleRtl() },
                                )
                            },
                        )
                    }
                }

                DemoSection(
                    title = "关于",
                    footer = "KlickUI · 轻新粗野主义 Jetpack Compose 组件库",
                ) {
                    SampleGroupedCard {
                        SampleGroupedRow(
                            title = "组件库名称",
                            value = "KlickUI",
                            showTopSeparator = false,
                        )
                        SampleGroupedRow(
                            title = "当前版本",
                            value = "0.1.0",
                        )
                        SampleGroupedRow(
                            title = "设计体系",
                            value = "Soft Neo-Brutalism",
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DualModeComparisonBlock(
    onAction: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KlickTheme(darkTheme = false) {
            DualModeSpecimenPanel(
                label = "Light Mode · 2dp #1E1E1E 硬投影",
                onAction = { onAction("Light") },
            )
        }
        KlickTheme(darkTheme = true) {
            DualModeSpecimenPanel(
                label = "Dark Geek Mode · 3dp #000000 硬投影",
                onAction = { onAction("Dark Geek") },
            )
        }
    }
}

@Composable
private fun DualModeSpecimenPanel(
    label: String,
    onAction: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    KlickSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.large,
        backgroundColor = colors.canvas,
        shadowEnabled = false,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(spacing.gutterMd),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            KlickText(
                text = label,
                style = KlickTextStyle.LabelMedium,
                color = colors.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickButton(
                    text = "主按钮",
                    variant = KlickButtonVariant.Primary,
                    onClick = onAction,
                )
                KlickButton(
                    text = "禁用",
                    enabled = false,
                    onClick = {},
                )
                KlickChip(
                    label = "选中",
                    selected = true,
                    leadingIcon = KlickIcons.Check,
                    onClick = onAction,
                )
                KlickSwitch(
                    checked = true,
                    onCheckedChange = { onAction() },
                )
            }
            KlickSegmentedControl(
                options = listOf("标准", "紧凑", "高亮"),
                selectedOption = "高亮",
                onOptionSelected = { onAction() },
                accent = KlickAccent.Mint,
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
