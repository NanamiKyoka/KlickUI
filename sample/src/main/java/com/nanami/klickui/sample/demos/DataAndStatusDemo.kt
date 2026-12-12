package com.nanami.klickui.sample.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.controls.KlickLabeledSlider
import com.nanami.klickui.components.display.KlickBadge
import com.nanami.klickui.components.display.KlickBadgeBox
import com.nanami.klickui.components.display.KlickBadgeTone
import com.nanami.klickui.components.display.KlickEmptyState
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.display.KlickKeyValueRow
import com.nanami.klickui.components.display.KlickKeyValueTable
import com.nanami.klickui.components.display.KlickLoadingIndicator
import com.nanami.klickui.components.display.KlickProgressBar
import com.nanami.klickui.components.display.KlickResultCard
import com.nanami.klickui.components.display.KlickStatCard
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickDividerOrientation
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
fun DataAndStatusDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    var progressValue by remember { mutableFloatStateOf(0.65f) }
    var badgeCount by remember { mutableIntStateOf(12) }
    var unreadCount by remember { mutableIntStateOf(5) }
    var badgeVisible by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(title = "KlickProgressBar · KlickLoadingIndicator") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    KlickLabeledSlider(
                        label = "调节进度",
                        value = progressValue,
                        onValueChange = { progressValue = it },
                        valueFormatter = { "${(it * 100).roundToInt()}%" },
                        accent = KlickAccent.Blue,
                    )
                    KlickProgressBar(progress = progressValue, accent = KlickAccent.Yellow)
                    KlickProgressBar(progress = progressValue, accent = KlickAccent.Mint, segments = 4)
                    KlickProgressBar(accent = KlickAccent.Blue)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterLg),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickLoadingIndicator(size = 20.dp, strokeWidth = 2.5.dp, accent = KlickAccent.Yellow)
                        KlickLoadingIndicator(size = 28.dp, strokeWidth = 3.dp, accent = KlickAccent.Mint)
                        KlickLoadingIndicator(size = 36.dp, strokeWidth = 4.dp, accent = KlickAccent.Coral)
                    }
                }
            }
        }

        DemoSection(title = "KlickStatusBadge 状态与计数徽章") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        KlickStatusBadge(text = "进行中", accent = KlickAccent.Yellow, showDot = true)
                        KlickStatusBadge(text = "已完成", accent = KlickAccent.Mint)
                        KlickStatusBadge(text = "精选", accent = KlickAccent.Blue, leadingIcon = KlickIcons.Star)
                        KlickStatusBadge(text = "异常", accent = KlickAccent.Coral)
                        KlickStatusBadge(count = badgeCount, accent = KlickAccent.Purple)
                        KlickStatusBadge(count = 128, accent = KlickAccent.Coral)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                        KlickButton(
                            text = "计数 +1",
                            variant = KlickButtonVariant.Surface,
                            onClick = { badgeCount += 1 },
                        )
                        KlickButton(
                            text = "置为 105",
                            variant = KlickButtonVariant.Accent,
                            accent = KlickAccent.Yellow,
                            onClick = { badgeCount = 105 },
                        )
                    }
                }
            }
        }

        DemoSection(title = "KlickBadge · KlickBadgeBox 角标与红点") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        KlickBadge(tone = KlickBadgeTone.Error)
                        KlickBadge(tone = KlickBadgeTone.Primary)
                        KlickBadge(tone = KlickBadgeTone.Success)
                        KlickBadge(tone = KlickBadgeTone.Warning)
                        KlickBadge(tone = KlickBadgeTone.Info)
                        KlickBadge(tone = KlickBadgeTone.Neutral)
                        KlickBadge(count = unreadCount, tone = KlickBadgeTone.Error)
                        KlickBadge(count = 99, tone = KlickBadgeTone.Primary)
                        KlickBadge(count = 128, tone = KlickBadgeTone.Info)
                        KlickBadge(text = "NEW", tone = KlickBadgeTone.Warning)
                        KlickBadge(text = "VIP", tone = KlickBadgeTone.Success)
                        KlickBadge(count = 8, tone = KlickBadgeTone.Neutral, showBorder = false)
                    }
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterLg),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickBadgeBox(
                            visible = badgeVisible,
                            badge = { KlickBadge(tone = KlickBadgeTone.Error) },
                        ) {
                            KlickIconButton(
                                icon = KlickIcons.Inbox,
                                contentDescription = "收件箱",
                                onClick = { onShowToast("未读通知：红点提醒", KlickToastTone.Default) },
                            )
                        }
                        KlickBadgeBox(
                            visible = badgeVisible,
                            badge = { KlickBadge(count = unreadCount, tone = KlickBadgeTone.Error) },
                        ) {
                            KlickIconButton(
                                icon = KlickIcons.Bookmark,
                                contentDescription = "收藏",
                                backgroundColor = colors.primary,
                                onClick = { onShowToast("当前角标计数：$unreadCount", KlickToastTone.Default) },
                            )
                        }
                        KlickBadgeBox(
                            visible = badgeVisible,
                            badge = { KlickBadge(count = 128, tone = KlickBadgeTone.Primary) },
                        ) {
                            KlickIconBadge(
                                icon = KlickIcons.Layers,
                                accent = KlickAccent.Mint,
                                bordered = true,
                            )
                        }
                        KlickBadgeBox(
                            visible = badgeVisible,
                            badge = { KlickBadge(text = "NEW", tone = KlickBadgeTone.Warning) },
                        ) {
                            KlickIconBadge(
                                icon = KlickIcons.Star,
                                accent = KlickAccent.Blue,
                                bordered = true,
                            )
                        }
                        KlickBadgeBox(
                            visible = badgeVisible,
                            badge = { KlickBadge(tone = KlickBadgeTone.Success) },
                        ) {
                            KlickIconButton(
                                icon = KlickIcons.Person,
                                contentDescription = "个人",
                                shape = CircleShape,
                                onClick = { onShowToast("圆形按钮角标", KlickToastTone.Success) },
                            )
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        KlickButton(
                            text = "+1",
                            variant = KlickButtonVariant.Surface,
                            onClick = { unreadCount += 1 },
                        )
                        KlickButton(
                            text = "置为 99",
                            variant = KlickButtonVariant.Surface,
                            onClick = { unreadCount = 99 },
                        )
                        KlickButton(
                            text = "置为 108",
                            variant = KlickButtonVariant.Accent,
                            accent = KlickAccent.Yellow,
                            onClick = { unreadCount = 108 },
                        )
                        KlickButton(
                            text = "归零",
                            variant = KlickButtonVariant.Surface,
                            onClick = { unreadCount = 0 },
                        )
                        KlickButton(
                            text = if (badgeVisible) "隐藏角标" else "显示角标",
                            variant = KlickButtonVariant.Primary,
                            onClick = { badgeVisible = !badgeVisible },
                        )
                    }
                }
            }
        }

        DemoSection(title = "KlickStatCard · KlickKeyValueTable · KlickResultCard") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickStatCard(
                    title = "压缩节省",
                    value = "68.4",
                    unit = "%",
                    subtitle = "较原始 PNG",
                    trendLabel = "+12%",
                    trendAccent = KlickAccent.Mint,
                    icon = KlickIcons.Compress,
                    accent = KlickAccent.Yellow,
                    onClick = { onShowToast("压缩节省：68.4%", KlickToastTone.Success) },
                    modifier = Modifier.weight(1f),
                )
                KlickStatCard(
                    title = "平均耗时",
                    value = "142",
                    unit = "ms",
                    subtitle = "16 项并行",
                    trendLabel = "-18ms",
                    trendAccent = KlickAccent.Blue,
                    icon = KlickIcons.Bolt,
                    accent = KlickAccent.Blue,
                    onClick = { onShowToast("平均耗时：142ms", KlickToastTone.Default) },
                    modifier = Modifier.weight(1f),
                )
            }

            KlickKeyValueTable(
                title = "输出图像规格",
                rows = listOf(
                    KlickKeyValueRow(
                        key = "分辨率",
                        value = "1920 × 1080 px",
                        onCopy = { onShowToast("已复制分辨率", KlickToastTone.Success) },
                    ),
                    KlickKeyValueRow(key = "色彩配置", value = "sRGB IEC61966-2.1", monospaceValue = false),
                    KlickKeyValueRow(
                        key = "输出体积",
                        value = "248 KB",
                        onCopy = { onShowToast("已复制体积", KlickToastTone.Success) },
                    ),
                ),
            )

            KlickResultCard(
                title = "组件 Token 输出摘要",
                onCopy = { onShowToast("已复制 Token", KlickToastTone.Success) },
                onShare = { onShowToast("触发分享", KlickToastTone.Default) },
                onExport = { onShowToast("已导出配置", KlickToastTone.Warning) },
            ) {
                KlickText(text = "outline: 1.5.dp · hardShadow: 2.dp / 3.dp", style = KlickTextStyle.BodyMedium, muted = true)
            }
        }

        DemoSection(title = "KlickDivider · KlickEmptyState") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    KlickDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(text = "左侧分栏", style = KlickTextStyle.LabelMedium)
                        KlickDivider(orientation = KlickDividerOrientation.Vertical)
                        KlickText(text = "右侧分栏", style = KlickTextStyle.LabelMedium)
                    }
                }
            }
            KlickEmptyState(
                title = "暂无导出记录",
                subtitle = "点击下方按钮创建首个导出任务，或重置筛选条件。",
                accent = KlickAccent.Yellow,
                actionText = "新建任务",
                onAction = { onShowToast("创建任务", KlickToastTone.Success) },
                secondaryActionText = "重置筛选",
                onSecondaryAction = { onShowToast("已重置筛选", KlickToastTone.Default) },
            )
        }
    }
}
