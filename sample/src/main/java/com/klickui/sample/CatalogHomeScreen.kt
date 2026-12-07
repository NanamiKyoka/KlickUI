package com.klickui.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.klickui.components.KlickBentoCard
import com.klickui.components.KlickButton
import com.klickui.components.KlickButtonVariant
import com.klickui.components.KlickChip
import com.klickui.components.KlickIconBadge
import com.klickui.components.KlickSectionHeader
import com.klickui.components.KlickSurface
import com.klickui.components.KlickSwitch
import com.klickui.components.KlickText
import com.klickui.components.KlickTextStyle
import com.klickui.components.KlickToastTone
import com.klickui.components.KlickToolGridCard
import com.klickui.icons.KlickIcons
import com.klickui.theme.KlickAccent
import com.klickui.theme.KlickTheme

@Composable
fun CatalogHomeScreen(
    onOpenComponent: (ComponentPage) -> Unit,
    onShowToast: (String, KlickToastTone) -> Unit,
) {
    val spacing = KlickTheme.spacing
    val bentoGroups = ShowcaseCatalog.bentoGroups
    val overlayGroup = ShowcaseCatalog.overlayGroup

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        KlickText(
            text = "轻新粗野主义 · 零水波纹 · 机械按压组件体系",
            style = KlickTextStyle.BodyMedium,
            muted = true,
        )

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "核心组件分组")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickBentoCard(
                    title = bentoGroups[0].title,
                    icon = bentoGroups[0].icon,
                    accent = bentoGroups[0].accent,
                    onClick = { onOpenComponent(bentoGroups[0].page) },
                    modifier = Modifier.weight(7f),
                )
                KlickBentoCard(
                    title = bentoGroups[1].title,
                    icon = bentoGroups[1].icon,
                    accent = bentoGroups[1].accent,
                    onClick = { onOpenComponent(bentoGroups[1].page) },
                    modifier = Modifier.weight(5f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickBentoCard(
                    title = bentoGroups[2].title,
                    icon = bentoGroups[2].icon,
                    accent = bentoGroups[2].accent,
                    onClick = { onOpenComponent(bentoGroups[2].page) },
                    modifier = Modifier.weight(5f),
                )
                KlickBentoCard(
                    title = bentoGroups[3].title,
                    icon = bentoGroups[3].icon,
                    accent = bentoGroups[3].accent,
                    onClick = { onOpenComponent(bentoGroups[3].page) },
                    modifier = Modifier.weight(7f),
                )
            }

            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpenComponent(overlayGroup.page) },
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickIconBadge(
                        icon = overlayGroup.icon,
                        accent = overlayGroup.accent,
                    )
                    Spacer(modifier = Modifier.width(spacing.gutterMd))
                    Column(modifier = Modifier.weight(1f)) {
                        KlickText(
                            text = overlayGroup.title,
                            style = KlickTextStyle.TitleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        KlickText(
                            text = overlayGroup.subtitle,
                            style = KlickTextStyle.LabelSmall,
                            muted = true,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "3 列工具矩阵 (KlickToolGridCard)")
            ShowcaseCatalog.toolSpecimens.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                ) {
                    rowItems.forEach { tool ->
                        KlickToolGridCard(
                            title = tool.title,
                            icon = tool.icon,
                            accent = tool.accent,
                            onClick = {
                                onShowToast("打开工具：${tool.title}", KlickToastTone.Success)
                                onOpenComponent(tool.targetPage)
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickSectionHeader(title = "浅色 / 深色极客双模式同屏对比")
            DualModeComparisonBlock(
                onAction = { modeLabel ->
                    onShowToast("已体验 $modeLabel 模式按压反馈", KlickToastTone.Default)
                },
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
                label = "筛选",
                selected = true,
                leadingIcon = KlickIcons.Check,
                onClick = onAction,
            )
            KlickSwitch(
                checked = true,
                onCheckedChange = { onAction() },
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            KlickBentoCard(
                title = "Bento 撞色",
                icon = KlickIcons.Bolt,
                accent = KlickAccent.Yellow,
                onClick = onAction,
                minHeight = 88.dp,
                modifier = Modifier.weight(1.2f),
            )
            KlickToolGridCard(
                title = "图片压缩",
                icon = KlickIcons.Compress,
                accent = KlickAccent.Mint,
                onClick = onAction,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
