package com.nanami.klickui.components.preferences

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.klickHardShadowOverflow
import com.nanami.klickui.components.lists.LocalKlickGroupedRowContext
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickAccentStyle
import com.nanami.klickui.theme.KlickColorSeed
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.KlickThemeSpec
import com.nanami.klickui.theme.LocalKlickContentColor

/**
 * 主题色板预设条目，封装预设标识、显示名称与对应的 [KlickThemeSpec] 配方。
 */
@Immutable
data class KlickThemePalettePreset(
    val id: String,
    val label: String,
    val spec: KlickThemeSpec,
    @param:StringRes val labelRes: Int? = null,
) {
    constructor(
        id: String,
        label: String,
        brand: Color,
        canvasTint: Color? = null,
        accentStyle: KlickAccentStyle = KlickAccentStyle.Standard,
        @StringRes labelRes: Int? = null,
    ) : this(
        id = id,
        label = label,
        spec = KlickThemeSpec(
            brand = brand,
            canvasTint = canvasTint,
            accentStyle = accentStyle,
        ),
        labelRes = labelRes,
    )
}

internal fun resolveKlickThemePaletteLabel(
    fallbackLabel: String,
    localizedLabel: String?,
): String = localizedLabel?.takeIf { it.isNotBlank() } ?: fallbackLabel

@Composable
fun KlickThemePalettePreset.resolvedLabel(): String =
    resolveKlickThemePaletteLabel(
        fallbackLabel = label,
        localizedLabel = labelRes?.let { stringResource(it) },
    )

/**
 * 内置主题色板预设集合，直接对接 [KlickThemeSpec] 与色彩生成引擎。
 */
@Immutable
object KlickThemePaletteDefaults {
    val presets: List<KlickThemePalettePreset> = listOf(
        KlickThemePalettePreset(
            id = "klick_yellow",
            label = "Electric Yellow",
            spec = KlickThemeSpec.Default,
            labelRes = R.string.klick_palette_klick_yellow,
        ),
        KlickThemePalettePreset(
            id = "cobalt_blue",
            label = "Cobalt Blue",
            brand = Color(0xFF3A86FF),
            canvasTint = Color(0xFF3A86FF),
            labelRes = R.string.klick_palette_cobalt_blue,
        ),
        KlickThemePalettePreset(
            id = "neon_mint",
            label = "Neon Mint",
            brand = Color(0xFF2EC4B6),
            canvasTint = Color(0xFF2EC4B6),
            labelRes = R.string.klick_palette_neon_mint,
        ),
        KlickThemePalettePreset(
            id = "coral_pop",
            label = "Coral Pop",
            brand = Color(0xFFFF6B6B),
            canvasTint = Color(0xFFFF6B6B),
            labelRes = R.string.klick_palette_coral_pop,
        ),
        KlickThemePalettePreset(
            id = "electric_violet",
            label = "Electric Violet",
            brand = Color(0xFF9B5DE5),
            canvasTint = Color(0xFF9B5DE5),
            labelRes = R.string.klick_palette_electric_violet,
        ),
        KlickThemePalettePreset(
            id = "soft_sage",
            label = "Soft Sage",
            brand = Color(0xFF52B788),
            canvasTint = Color(0xFF52B788),
            accentStyle = KlickAccentStyle.Soft,
            labelRes = R.string.klick_palette_soft_sage,
        ),
        KlickThemePalettePreset(
            id = "ink_mono",
            label = "Ink Mono",
            brand = Color(0xFF1E1E1E),
            accentStyle = KlickAccentStyle.Monochrome,
            labelRes = R.string.klick_palette_ink_mono,
        ),
    )

    @Composable
    fun localizedPresets(): List<KlickThemePalettePreset> = presets.map { preset ->
        val resolved = preset.resolvedLabel()
        if (resolved == preset.label) preset else preset.copy(label = resolved)
    }
}

internal fun resolveKlickSelectedPaletteIndex(
    presets: List<KlickThemePalettePreset>,
    selectedSpec: KlickThemeSpec,
): Int {
    val exactIndex = presets.indexOfFirst { it.spec == selectedSpec }
    if (exactIndex >= 0) return exactIndex
    return presets.indexOfFirst {
        it.spec.brand == selectedSpec.brand && it.spec.accentStyle == selectedSpec.accentStyle
    }.takeIf { it >= 0 } ?: presets.indexOfFirst { it.spec.brand == selectedSpec.brand }
}

internal fun resolveKlickSelectedPaletteIndexById(
    presets: List<KlickThemePalettePreset>,
    selectedPresetId: String,
): Int = presets.indexOfFirst { it.id == selectedPresetId }

/**
 * 主题色板选择行组件（直接绑定 [KlickThemeSpec]）。
 *
 * 顶部保持与 [KlickSettingRow] 一致的图标徽章、标题、副标题与禁用态视觉，下方通过横向滚动展示多个
 * 主题预设卡片，每张卡片实时调用 `KlickColorEngine` 派生并预览主色、容器色与强调色，附带选中对勾标记。
 *
 * @param title 设置项标题。
 * @param onSpecSelected 点击某张色板卡片后的回调，返回对应的 [KlickThemeSpec]。
 * @param modifier 作用于外层容器的修饰符。
 * @param presets 主题色板预设列表，默认使用 [KlickThemePaletteDefaults.presets]。
 * @param selectedSpec 当前选中的主题配方，默认直接读取 [KlickTheme.spec]。
 * @param icon 左侧图标，默认使用 [KlickIcons.Palette]。
 * @param subtitle 设置项固定描述文案；为 `null` 时自动展示当前选中色板名称。
 * @param accent 顶部图标徽章的强调色。
 * @param darkTheme 预设卡片预览所用的明暗模式，默认跟随当前 [KlickTheme]。
 * @param amoled 预设卡片预览所用的 AMOLED 模式，默认跟随当前 [KlickTheme]。
 * @param enabled 是否启用交互与正常态视觉。
 * @param trailing 可选自定义右侧尾标。
 */
@Composable
fun KlickThemePaletteRow(
    title: String,
    onSpecSelected: (KlickThemeSpec) -> Unit,
    modifier: Modifier = Modifier,
    presets: List<KlickThemePalettePreset> = KlickThemePaletteDefaults.presets,
    selectedSpec: KlickThemeSpec = KlickTheme.spec,
    icon: ImageVector = KlickIcons.Palette,
    subtitle: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    darkTheme: Boolean = KlickTheme.colors.isDark,
    amoled: Boolean = KlickTheme.colors.isAmoled,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val selectedIndex = resolveKlickSelectedPaletteIndex(presets, selectedSpec)
    KlickThemePaletteRowContent(
        title = title,
        presets = presets,
        selectedIndex = selectedIndex,
        onPresetClick = { preset -> onSpecSelected(preset.spec) },
        modifier = modifier,
        icon = icon,
        subtitle = subtitle,
        accent = accent,
        darkTheme = darkTheme,
        amoled = amoled,
        enabled = enabled,
        trailing = trailing,
    )
}

/**
 * 主题色板选择行组件（按预设 ID 绑定）。
 *
 * 适用于外部直接维护预设 ID 或枚举映射的场景，同样基于 `KlickColorEngine` 实时渲染各预设的主色、
 * 容器色与强调色预览卡片。
 *
 * @param title 设置项标题。
 * @param presets 主题色板预设列表。
 * @param selectedPresetId 当前选中的预设 ID。
 * @param onPresetSelected 点击色板卡片后的回调，返回对应的 [KlickThemePalettePreset]。
 * @param modifier 作用于外层容器的修饰符。
 * @param icon 左侧图标，默认使用 [KlickIcons.Palette]。
 * @param subtitle 设置项固定描述文案；为 `null` 时自动展示当前选中色板名称。
 * @param accent 顶部图标徽章的强调色。
 * @param darkTheme 预设卡片预览所用的明暗模式，默认跟随当前 [KlickTheme]。
 * @param amoled 预设卡片预览所用的 AMOLED 模式，默认跟随当前 [KlickTheme]。
 * @param enabled 是否启用交互与正常态视觉。
 * @param trailing 可选自定义右侧尾标。
 */
@Composable
fun KlickThemePaletteRow(
    title: String,
    presets: List<KlickThemePalettePreset>,
    selectedPresetId: String,
    onPresetSelected: (KlickThemePalettePreset) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = KlickIcons.Palette,
    subtitle: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    darkTheme: Boolean = KlickTheme.colors.isDark,
    amoled: Boolean = KlickTheme.colors.isAmoled,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val selectedIndex = resolveKlickSelectedPaletteIndexById(presets, selectedPresetId)
    KlickThemePaletteRowContent(
        title = title,
        presets = presets,
        selectedIndex = selectedIndex,
        onPresetClick = onPresetSelected,
        modifier = modifier,
        icon = icon,
        subtitle = subtitle,
        accent = accent,
        darkTheme = darkTheme,
        amoled = amoled,
        enabled = enabled,
        trailing = trailing,
    )
}

@Composable
private fun KlickThemePaletteRowContent(
    title: String,
    presets: List<KlickThemePalettePreset>,
    selectedIndex: Int,
    onPresetClick: (KlickThemePalettePreset) -> Unit,
    modifier: Modifier,
    icon: ImageVector,
    subtitle: String?,
    accent: KlickAccent,
    darkTheme: Boolean,
    amoled: Boolean,
    enabled: Boolean,
    trailing: (@Composable () -> Unit)?,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation

    val selectedLabel = presets.getOrNull(selectedIndex)?.resolvedLabel()
    val hasStaticSubtitle = !subtitle.isNullOrBlank()
    val headerSubtitle = if (hasStaticSubtitle) subtitle else selectedLabel
    val groupedContext = LocalKlickGroupedRowContext.current

    val body: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth()) {
            KlickSettingRowHeader(
                title = title,
                icon = icon,
                accent = accent,
                subtitle = headerSubtitle,
                enabled = enabled,
                contentColor = if (enabled) {
                    if (groupedContext != null) colors.contentColorFor(groupedContext.containerColor) else colors.onSurface
                } else {
                    colors.onSurfaceDisabled
                },
                modifier = Modifier.padding(horizontal = spacing.gutterLg, vertical = spacing.gutterMd),
                trailing = {
                    if (trailing != null) {
                        trailing()
                    } else if (hasStaticSubtitle && !selectedLabel.isNullOrBlank()) {
                        KlickText(
                            text = selectedLabel,
                            style = KlickTextStyle.LabelMedium,
                            color = if (enabled) colors.onSurfaceMuted else colors.onSurfaceDisabled,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
            )

            if (presets.isNotEmpty()) {
                KlickDivider(
                    thickness = 1.dp,
                    color = colors.divider,
                    modifier = Modifier.padding(horizontal = spacing.gutterLg),
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .klickHardShadowOverflow(elevation.shadowOffset),
                    contentPadding = PaddingValues(
                        start = spacing.gutterLg,
                        end = spacing.gutterLg,
                        top = spacing.gutterMd,
                        bottom = spacing.gutterLg,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                ) {
                    itemsIndexed(
                        items = presets,
                        key = { _, item -> item.id },
                    ) { index, preset ->
                        KlickThemePaletteCard(
                            preset = preset,
                            selected = index == selectedIndex,
                            darkTheme = darkTheme,
                            amoled = amoled,
                            enabled = enabled,
                            onClick = { onPresetClick(preset) },
                        )
                    }
                }
            }
        }
    }

    if (groupedContext != null) {
        val contentColor = if (enabled) {
            colors.contentColorFor(groupedContext.containerColor)
        } else {
            colors.onSurfaceDisabled
        }
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(if (enabled) Color.Transparent else colors.disabledContainer),
        ) {
            CompositionLocalProvider(
                LocalKlickContentColor provides contentColor,
                LocalKlickGroupedRowContext provides null,
            ) {
                body()
            }
        }
    } else {
        KlickSurface(
            modifier = modifier.fillMaxWidth(),
            shape = KlickTheme.shapes.medium,
            backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
            contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
            borderColor = if (enabled) colors.outline else colors.outlineDisabled,
            shadowEnabled = enabled,
            enabled = enabled,
            contentPadding = PaddingValues(0.dp),
        ) {
            body()
        }
    }
}

@Composable
private fun KlickThemePaletteCard(
    preset: KlickThemePalettePreset,
    selected: Boolean,
    darkTheme: Boolean,
    amoled: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val hostColors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val previewColors = remember(preset.spec, darkTheme, amoled) {
        preset.spec.resolveColors(darkTheme = darkTheme, amoled = amoled)
    }

    val cardBg = if (enabled) previewColors.surface else hostColors.disabledContainer
    val cardBorder = when {
        !enabled -> hostColors.outlineDisabled
        selected -> previewColors.outlineFocus
        else -> previewColors.outline
    }
    val swatchBorder = if (enabled) previewColors.outline else hostColors.outlineDisabled
    val primaryFill = if (enabled) previewColors.primary else previewColors.primary.copy(alpha = 0.45f)
    val containerFill = if (enabled) {
        previewColors.primaryContainer
    } else {
        previewColors.primaryContainer.copy(alpha = 0.45f)
    }
    val accentDots = listOf(
        previewColors.accents.coral,
        previewColors.accents.mint,
        previewColors.accents.blue,
    )

    KlickSurface(
        modifier = Modifier
            .width(114.dp)
            .semantics { this.selected = selected },
        shape = KlickTheme.shapes.small,
        backgroundColor = cardBg,
        contentColor = if (enabled) previewColors.onSurface else hostColors.onSurfaceDisabled,
        borderColor = cardBorder,
        borderWidth = if (selected && enabled) 2.dp else elevation.borderWidth,
        shadowEnabled = enabled,
        enabled = enabled,
        onClick = onClick,
        role = Role.RadioButton,
        contentPadding = PaddingValues(10.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .border(1.dp, swatchBorder, RoundedCornerShape(7.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .background(primaryFill),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .background(containerFill),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    accentDots.forEach { dotColor ->
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(if (enabled) dotColor else dotColor.copy(alpha = 0.45f))
                                .border(1.dp, swatchBorder, CircleShape),
                        )
                    }
                }

                AnimatedVisibility(
                    visible = selected,
                    enter = fadeIn(KlickMotion.stateSwitchSpec()) + scaleIn(
                        animationSpec = KlickMotion.stateSwitchSpec(),
                        initialScale = 0.7f,
                    ),
                    exit = fadeOut(KlickMotion.stateSwitchSpec()) + scaleOut(
                        animationSpec = KlickMotion.stateSwitchSpec(),
                        targetScale = 0.7f,
                    ),
                ) {
                    val badgeBg = if (enabled) previewColors.primary else hostColors.surface
                    val badgeFg = if (enabled) previewColors.onPrimary else hostColors.onSurfaceDisabled
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(badgeBg)
                            .border(1.dp, swatchBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        KlickIcon(
                            imageVector = KlickIcons.Check,
                            contentDescription = stringResource(R.string.klick_selected),
                            tint = badgeFg,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }

            KlickText(
                text = preset.resolvedLabel(),
                style = KlickTextStyle.LabelMedium,
                color = if (enabled) previewColors.onSurface else hostColors.onSurfaceDisabled,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(name = "KlickThemePaletteRow Light", showBackground = true)
@Composable
private fun KlickThemePaletteRowLightPreview() {
    KlickThemePaletteRowPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickThemePaletteRow Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickThemePaletteRowDarkPreview() {
    KlickThemePaletteRowPreviewContent(darkTheme = true)
}

@Composable
private fun KlickThemePaletteRowPreviewContent(darkTheme: Boolean) {
    var activeSpec by remember {
        mutableStateOf(
            KlickThemeSpec(
                brand = KlickColorSeed.DefaultBrand,
            ),
        )
    }

    KlickTheme(spec = activeSpec, darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickThemePaletteRow(
                title = "主题色板预设",
                selectedSpec = activeSpec,
                onSpecSelected = { activeSpec = it },
                accent = KlickAccent.Primary,
            )
            KlickThemePaletteRow(
                title = "锁定配色（禁用态）",
                subtitle = "企业主题下不可修改",
                selectedSpec = activeSpec,
                onSpecSelected = {},
                accent = KlickAccent.Mint,
                enabled = false,
            )
        }
    }
}
