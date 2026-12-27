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
import androidx.compose.foundation.layout.size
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
import com.nanami.klickui.components.display.KlickAvatar
import com.nanami.klickui.components.display.KlickAvatarGroup
import com.nanami.klickui.components.display.KlickAvatarItem
import com.nanami.klickui.components.display.KlickAvatarShape
import com.nanami.klickui.components.display.KlickAvatarSize
import com.nanami.klickui.components.display.KlickBadge
import com.nanami.klickui.components.display.KlickBadgeBox
import com.nanami.klickui.components.display.KlickBadgeTone
import com.nanami.klickui.components.display.KlickBanner
import com.nanami.klickui.components.display.KlickBannerTone
import com.nanami.klickui.components.display.KlickEmptyState
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.display.KlickKeyValueRow
import com.nanami.klickui.components.display.KlickKeyValueTable
import com.nanami.klickui.components.display.KlickLoadingIndicator
import com.nanami.klickui.components.display.KlickProgressBar
import com.nanami.klickui.components.display.KlickResultCard
import com.nanami.klickui.components.display.KlickSkeletonBox
import com.nanami.klickui.components.display.KlickSkeletonCard
import com.nanami.klickui.components.display.KlickSkeletonCircle
import com.nanami.klickui.components.display.KlickSkeletonText
import com.nanami.klickui.components.display.KlickStatCard
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickDividerOrientation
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
fun DataAndStatusDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    var progressValue by remember { mutableFloatStateOf(0.65f) }
    var badgeCount by remember { mutableIntStateOf(12) }
    var unreadCount by remember { mutableIntStateOf(5) }
    var badgeVisible by remember { mutableStateOf(true) }
    var warningBannerVisible by remember { mutableStateOf(true) }
    var skeletonAnimated by remember { mutableStateOf(true) }
    var skeletonShowMedia by remember { mutableStateOf(true) }
    var avatarMaxVisible by remember { mutableIntStateOf(4) }
    var avatarShape by remember { mutableStateOf(KlickAvatarShape.Circle) }
    val avatarMembers = remember {
        listOf(
            KlickAvatarItem("1", "Nanami Kyoka"),
            KlickAvatarItem("2", "七海"),
            KlickAvatarItem("3", "Alice Chen"),
            KlickAvatarItem("4", "Bob Lin"),
            KlickAvatarItem("5", "Carol Wu"),
            KlickAvatarItem("6", "David Park"),
            KlickAvatarItem("7", null),
        )
    }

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
                    KlickText(
                        text = "确定进度环形指示器（支持中心内容插槽）",
                        style = KlickTextStyle.LabelSmall,
                        muted = true,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterLg),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickLoadingIndicator(
                            progress = progressValue,
                            size = 40.dp,
                            strokeWidth = 4.dp,
                            accent = KlickAccent.Blue,
                        )
                        KlickLoadingIndicator(
                            progress = progressValue,
                            size = 54.dp,
                            strokeWidth = 5.dp,
                            accent = KlickAccent.Yellow,
                        ) {
                            KlickText(
                                text = "${(progressValue * 100).roundToInt()}%",
                                style = KlickTextStyle.LabelSmall,
                                fontFeatureSettings = "tnum",
                            )
                        }
                        KlickLoadingIndicator(
                            progress = progressValue,
                            size = 48.dp,
                            strokeWidth = 5.dp,
                            accent = KlickAccent.Mint,
                        ) {
                            KlickIcon(
                                imageVector = if (progressValue >= 0.995f) KlickIcons.Check else KlickIcons.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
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

        DemoSection(title = "KlickBanner 页面内联提示横幅") {
            KlickBanner(
                title = "同步已就绪",
                message = "所有组件令牌配置已校验通过，可安全导出。",
                tone = KlickBannerTone.Info,
            )
            KlickBanner(
                title = "导出成功",
                message = "已生成 12 张高清资源包并保存至本地目录。",
                tone = KlickBannerTone.Success,
            )
            KlickBanner(
                title = "离线模式",
                message = "当前未连接到工作区服务，部分云端预设暂不可用。",
                tone = KlickBannerTone.Warning,
                actionLabel = "立即重连",
                onAction = { onShowToast("正在重新连接工作区...", KlickToastTone.Warning) },
                onDismiss = { warningBannerVisible = false },
                visible = warningBannerVisible,
            )
            KlickBanner(
                title = "权限缺失",
                message = "需要授予文件写入权限才能覆盖历史导出记录。",
                tone = KlickBannerTone.Error,
                actionLabel = "去授权",
                onAction = { onShowToast("已发起存储权限申请", KlickToastTone.Error) },
            )
            KlickBanner(
                message = "紧凑型中性提示：不含标题，适用于页面内常驻说明。",
                tone = KlickBannerTone.Neutral,
            )
            if (!warningBannerVisible) {
                KlickButton(
                    text = "恢复可关闭警告横幅",
                    variant = KlickButtonVariant.Surface,
                    onClick = { warningBannerVisible = true },
                )
            }
        }

        DemoSection(title = "KlickSkeleton 骨架屏占位") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                KlickButton(
                    text = if (skeletonAnimated) "切换为静态模式" else "开启动画扫描",
                    variant = KlickButtonVariant.Primary,
                    onClick = { skeletonAnimated = !skeletonAnimated },
                )
                KlickButton(
                    text = if (skeletonShowMedia) "隐藏卡片媒体块" else "显示卡片媒体块",
                    variant = KlickButtonVariant.Surface,
                    onClick = { skeletonShowMedia = !skeletonShowMedia },
                )
            }
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickSkeletonCircle(
                            size = 44.dp,
                            animated = skeletonAnimated,
                        )
                        KlickSkeletonText(
                            lines = 2,
                            lastLineWidthFraction = 0.55f,
                            animated = skeletonAnimated,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    KlickSkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp),
                        animated = skeletonAnimated,
                    )
                }
            }
            KlickSkeletonCard(
                showMedia = skeletonShowMedia,
                lines = 3,
                animated = skeletonAnimated,
            )
        }

        DemoSection(title = "KlickAvatar · KlickAvatarGroup 头像与堆叠头像组") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        KlickAvatar(
                            name = "Nanami",
                            size = KlickAvatarSize.ExtraSmall,
                            avatarShape = avatarShape,
                        )
                        KlickAvatar(
                            name = "Alice Chen",
                            size = KlickAvatarSize.Small,
                            avatarShape = avatarShape,
                        )
                        KlickAvatar(
                            name = "七海",
                            size = KlickAvatarSize.Medium,
                            avatarShape = avatarShape,
                            badge = { KlickBadge(tone = KlickBadgeTone.Success) },
                            onClick = { onShowToast("点击头像：七海", KlickToastTone.Success) },
                        )
                        KlickAvatar(
                            name = "Bob Lin",
                            size = KlickAvatarSize.Large,
                            avatarShape = avatarShape,
                            shadowEnabled = true,
                            onClick = { onShowToast("点击带硬阴影头像：Bob Lin", KlickToastTone.Default) },
                        )
                        KlickAvatar(
                            size = KlickAvatarSize.ExtraLarge,
                            avatarShape = avatarShape,
                            accent = KlickAccent.Purple,
                        )
                    }

                    KlickDivider(thickness = 1.dp, color = colors.divider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickAvatarGroup(
                            avatars = avatarMembers,
                            maxVisible = avatarMaxVisible,
                            size = KlickAvatarSize.Medium,
                            avatarShape = avatarShape,
                            ringColor = colors.surface,
                            onOverflowClick = {
                                onShowToast("另有 ${avatarMembers.size - avatarMaxVisible} 位成员", KlickToastTone.Default)
                            },
                        )
                        KlickText(
                            text = "最多展示 $avatarMaxVisible 位",
                            style = KlickTextStyle.LabelSmall,
                            muted = true,
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        KlickButton(
                            text = if (avatarShape == KlickAvatarShape.Circle) "切换圆角方形" else "切换圆形",
                            variant = KlickButtonVariant.Surface,
                            onClick = {
                                avatarShape = if (avatarShape == KlickAvatarShape.Circle) {
                                    KlickAvatarShape.RoundedSquare
                                } else {
                                    KlickAvatarShape.Circle
                                }
                            },
                        )
                        KlickButton(
                            text = "上限：${avatarMaxVisible} → ${if (avatarMaxVisible >= 5) 3 else avatarMaxVisible + 1}",
                            variant = KlickButtonVariant.Accent,
                            accent = KlickAccent.Yellow,
                            onClick = {
                                avatarMaxVisible = if (avatarMaxVisible >= 5) 3 else avatarMaxVisible + 1
                            },
                        )
                    }
                }
            }
        }
    }
}
