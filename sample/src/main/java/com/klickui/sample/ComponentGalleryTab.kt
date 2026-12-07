package com.klickui.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.klickui.components.KlickActionCard
import com.klickui.components.KlickButton
import com.klickui.components.KlickButtonVariant
import com.klickui.components.KlickCard
import com.klickui.components.KlickDialog
import com.klickui.components.KlickIconButton
import com.klickui.components.KlickText
import com.klickui.components.KlickTextStyle
import com.klickui.theme.KlickTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComponentGalleryTab(
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenRecentSheet: () -> Unit,
    onShowToast: (String) -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    var showStandardDialog by remember { mutableStateOf(false) }
    var showAlertDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        KlickCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    KlickText(
                        text = if (darkTheme) "深色极客模式" else "浅色清爽模式",
                        style = KlickTextStyle.TitleMedium,
                    )
                    Spacer(modifier = Modifier.height(spacing.gutterXs))
                    KlickText(
                        text = if (darkTheme) "3dp 纯黑硬投影 + 荧光多巴胺撞色" else "2dp 炭黑硬投影 + 低刺激灰白画布",
                        style = KlickTextStyle.LabelSmall,
                        muted = true,
                    )
                }
                KlickButton(
                    text = if (darkTheme) "切至浅色" else "切至深色",
                    leadingIcon = if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    variant = KlickButtonVariant.Accent,
                    onClick = onToggleTheme,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickText(text = "按钮矩阵", style = KlickTextStyle.HeadlineMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickButton(
                    text = "立即使用",
                    onClick = { onShowToast("点击：Primary 按钮") },
                )
                KlickButton(
                    text = "不可用",
                    enabled = false,
                    onClick = {},
                )
                KlickButton(
                    text = "扫码识别",
                    leadingIcon = Icons.Outlined.QrCodeScanner,
                    variant = KlickButtonVariant.Surface,
                    onClick = { onShowToast("点击：Surface 图标按钮") },
                )
                KlickButton(
                    text = "高亮操作",
                    variant = KlickButtonVariant.Accent,
                    onClick = { onShowToast("点击：Accent 按钮") },
                )
                KlickButton(
                    text = "危险操作",
                    variant = KlickButtonVariant.Destructive,
                    onClick = { showAlertDialog = true },
                )
                KlickIconButton(
                    icon = Icons.Outlined.History,
                    contentDescription = "最近使用",
                    onClick = onOpenRecentSheet,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickText(text = "弹窗与动作卡片", style = KlickTextStyle.HeadlineMedium)
            KlickActionCard(
                title = "最近导出记录",
                subtitle = "已完成 3 项压缩",
                actionLabel = "查看",
                onActionClick = { showStandardDialog = true },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickButton(
                    text = "标准弹窗",
                    variant = KlickButtonVariant.Surface,
                    onClick = { showStandardDialog = true },
                    modifier = Modifier.weight(1f),
                )
                KlickButton(
                    text = "警示弹窗",
                    variant = KlickButtonVariant.Surface,
                    onClick = { showAlertDialog = true },
                    modifier = Modifier.weight(1f),
                )
                KlickButton(
                    text = "底部抽屉",
                    variant = KlickButtonVariant.Surface,
                    onClick = onOpenRecentSheet,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickText(text = "多巴胺色板与排版层级", style = KlickTextStyle.HeadlineMedium)
            KlickCard(modifier = Modifier.fillMaxWidth()) {
                val swatches = listOf(
                    "Yellow" to colors.accentYellow,
                    "Coral" to colors.accentCoral,
                    "Mint" to colors.accentMint,
                    "Blue" to colors.accentBlue,
                    "Purple" to colors.accentPurple,
                    "Electric" to colors.accentElectricPurple,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    swatches.forEach { (label, swatchColor) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(KlickTheme.shapes.small)
                                    .background(swatchColor)
                                    .border(
                                        width = KlickTheme.elevation.borderWidth,
                                        color = colors.outlineAccent,
                                        shape = KlickTheme.shapes.small,
                                    ),
                            )
                            KlickText(
                                text = label,
                                style = KlickTextStyle.LabelSmall,
                                muted = true,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(spacing.gutterLg))
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                    KlickText(text = "Headline Large 28sp Bold", style = KlickTextStyle.HeadlineLarge)
                    KlickText(text = "Headline Mobile 22sp Bold", style = KlickTextStyle.HeadlineLargeMobile)
                    KlickText(text = "Headline Medium 17sp Bold", style = KlickTextStyle.HeadlineMedium)
                    KlickText(text = "Title Medium 15sp Bold", style = KlickTextStyle.TitleMedium)
                    KlickText(text = "Label Large 14sp SemiBold", style = KlickTextStyle.LabelLarge)
                    KlickText(text = "Label Medium 13sp SemiBold", style = KlickTextStyle.LabelMedium)
                    KlickText(text = "Body Medium 14sp Medium", style = KlickTextStyle.BodyMedium, muted = true)
                    KlickText(text = "Label Small 12sp Medium", style = KlickTextStyle.LabelSmall, muted = true)
                }
            }
        }
    }

    KlickDialog(
        visible = showStandardDialog,
        onDismissRequest = { showStandardDialog = false },
        title = "导出压缩图片",
        subtitle = "已自动保留 EXIF 拍摄信息",
        confirmText = "保存到相册",
        dismissText = "取消",
        onConfirm = {
            showStandardDialog = false
            onShowToast("已保存 3 张压缩图片到相册")
        },
    ) {
        KlickText(
            text = "共处理 3 张图片，体积从 12.4 MB 压缩至 1.8 MB。",
            style = KlickTextStyle.BodyMedium,
        )
    }

    KlickDialog(
        visible = showAlertDialog,
        onDismissRequest = { showAlertDialog = false },
        title = "清空最近使用记录？",
        confirmText = "确认清空",
        dismissText = "保留",
        isDestructive = true,
        onConfirm = {
            showAlertDialog = false
            onShowToast("已演示警示确认操作")
        },
    ) {
        KlickText(
            text = "清空后将无法恢复历史工具快捷入口。",
            style = KlickTextStyle.BodyMedium,
            muted = true,
        )
    }
}
