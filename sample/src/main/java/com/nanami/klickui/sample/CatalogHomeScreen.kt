package com.nanami.klickui.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.KlickButton
import com.nanami.klickui.components.KlickButtonVariant
import com.nanami.klickui.components.KlickChip
import com.nanami.klickui.components.KlickIconBadge
import com.nanami.klickui.components.KlickSectionHeader
import com.nanami.klickui.components.KlickSurface
import com.nanami.klickui.components.KlickSwitch
import com.nanami.klickui.components.KlickText
import com.nanami.klickui.components.KlickTextStyle
import com.nanami.klickui.components.KlickToastTone
import com.nanami.klickui.components.composite.KlickSegmentedControl
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@Composable
fun CatalogHomeScreen(
    onOpenCategory: (ComponentCategory) -> Unit,
    onShowToast: (String, KlickToastTone) -> Unit,
) {
    val spacing = KlickTheme.spacing
    val fontScale = LocalDensity.current.fontScale
    val featured = ShowcaseCatalog.featuredSurfaces

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        KlickText(
            text = "轻新粗野主义 · 物理按压与业务组合组件目录",
            style = KlickTextStyle.BodyMedium,
            muted = true,
        )

        CatalogSurfaceHeroCard(
            entry = featured,
            onClick = { onOpenCategory(featured.category) },
        )

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "探索组件")

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = when {
                    maxWidth < 330.dp || fontScale > 1.35f -> 1
                    maxWidth >= 680.dp -> 3
                    else -> 2
                }
                val rows = remember(columns) { ShowcaseCatalog.categories.chunked(columns) }

                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    rows.forEach { rowEntries ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                        ) {
                            rowEntries.forEach { entry ->
                                CatalogCategoryCard(
                                    entry = entry,
                                    onClick = { onOpenCategory(entry.category) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                )
                            }
                            repeat(columns - rowEntries.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "双模式视觉与动效对比")
            DualModeComparisonBlock(
                onAction = { modeLabel ->
                    onShowToast("已触发 $modeLabel 模式按压反馈", KlickToastTone.Default)
                },
            )
        }
    }
}

@Composable
private fun CatalogSurfaceHeroCard(
    entry: CatalogCategoryEntry,
    onClick: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val bgColor = entry.accent.resolve(colors)
    val fgColor = colors.contentColorFor(bgColor)

    KlickSurface(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = bgColor,
        contentColor = fgColor,
        borderColor = colors.outlineAccent,
        onClick = onClick,
        contentPadding = PaddingValues(spacing.gutterLg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickIconBadge(
                icon = entry.icon,
                backgroundColor = colors.accentBadgeBackground,
                iconTint = colors.onAccentIcon,
                size = 44.dp,
                iconSize = 22.dp,
            )
            Spacer(modifier = Modifier.width(spacing.gutterMd))
            Column(modifier = Modifier.weight(1f)) {
                KlickText(
                    text = entry.title,
                    style = KlickTextStyle.HeadlineMedium,
                    color = fgColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                KlickText(
                    text = entry.subtitle,
                    style = KlickTextStyle.LabelSmall,
                    color = fgColor.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(spacing.gutterSm))
            Icon(
                imageVector = KlickIcons.ChevronRight,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun CatalogCategoryCard(
    entry: CatalogCategoryEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    KlickSurface(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(spacing.gutterLg),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                KlickIconBadge(
                    icon = entry.icon,
                    accent = entry.accent,
                    size = 40.dp,
                    iconSize = 20.dp,
                )
                if (!entry.implemented) {
                    KlickSurface(
                        shape = KlickTheme.shapes.small,
                        backgroundColor = colors.canvas,
                        contentColor = colors.onSurfaceMuted,
                        shadowEnabled = false,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        KlickText(
                            text = "占位",
                            style = KlickTextStyle.LabelSmall,
                            color = colors.onSurfaceMuted,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(spacing.gutterMd))
            KlickText(
                text = entry.title,
                style = KlickTextStyle.TitleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(spacing.gutterXs))
            KlickText(
                text = entry.subtitle,
                style = KlickTextStyle.LabelSmall,
                muted = true,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.canvas, KlickTheme.shapes.large)
            .padding(spacing.gutterMd),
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
