package com.nanami.klickui.sample.demos

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.KlickButton
import com.nanami.klickui.components.KlickButtonVariant
import com.nanami.klickui.components.KlickDivider
import com.nanami.klickui.components.KlickDividerOrientation
import com.nanami.klickui.components.KlickEmptyState
import com.nanami.klickui.components.KlickLoadingIndicator
import com.nanami.klickui.components.KlickProgressBar
import com.nanami.klickui.components.KlickStatusBadge
import com.nanami.klickui.components.KlickSurface
import com.nanami.klickui.components.KlickText
import com.nanami.klickui.components.KlickTextStyle
import com.nanami.klickui.components.KlickToastTone
import com.nanami.klickui.components.composite.KlickKeyValueRow
import com.nanami.klickui.components.composite.KlickKeyValueTable
import com.nanami.klickui.components.composite.KlickLabeledSlider
import com.nanami.klickui.components.composite.KlickStatCard
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val spacing = KlickTheme.spacing
    var progressValue by remember { mutableFloatStateOf(0.65f) }
    var badgeCount by remember { mutableIntStateOf(12) }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickProgressBar 线形进度条",
            subtitle = "支持确定进度、分段刻度与循环不定态",
        ) {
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
                    KlickProgressBar(
                        progress = progressValue,
                        accent = KlickAccent.Yellow,
                    )
                    KlickProgressBar(
                        progress = progressValue,
                        accent = KlickAccent.Mint,
                        segments = 4,
                    )
                    KlickText(
                        text = "不确定循环加载态",
                        style = KlickTextStyle.LabelSmall,
                        muted = true,
                    )
                    KlickProgressBar(accent = KlickAccent.Blue)
                }
            }
        }

        DemoSection(
            title = "KlickLoadingIndicator 机械风环形加载",
            subtitle = "无模糊光晕，硬朗双层描边旋转弧",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterLg),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickLoadingIndicator(size = 20.dp, strokeWidth = 2.5.dp, accent = KlickAccent.Yellow)
                    KlickLoadingIndicator(size = 28.dp, strokeWidth = 3.dp, accent = KlickAccent.Mint)
                    KlickLoadingIndicator(size = 38.dp, strokeWidth = 4.dp, accent = KlickAccent.Coral)
                    KlickLoadingIndicator(size = 38.dp, strokeWidth = 4.dp, accent = KlickAccent.Blue)
                }
            }
        }

        DemoSection(
            title = "KlickStatusBadge 状态标签与计数徽章",
            subtitle = "高对比度反色标签 · 圆点状态 · 99+ 截断",
        ) {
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
                            onClick = {
                                badgeCount += 1
                                onShowToast("当前计数：$badgeCount", KlickToastTone.Default)
                            },
                        )
                        KlickButton(
                            text = "置为 105",
                            variant = KlickButtonVariant.Accent,
                            accent = KlickAccent.Yellow,
                            onClick = {
                                badgeCount = 105
                                onShowToast("超出 99 自动显示 99+", KlickToastTone.Success)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DataDisplayDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val spacing = KlickTheme.spacing

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickStatCard 高对比度数据指标卡",
            subtitle = "等宽防抖动数字 + 单位 + 趋势状态标签",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickStatCard(
                    title = "压缩节省",
                    value = "68.4",
                    unit = "%",
                    subtitle = "较原始 PNG 体积",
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
                    subtitle = "16 项并行任务",
                    trendLabel = "-18ms",
                    trendAccent = KlickAccent.Blue,
                    icon = KlickIcons.Bolt,
                    accent = KlickAccent.Blue,
                    onClick = { onShowToast("平均耗时：142ms", KlickToastTone.Default) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        DemoSection(
            title = "KlickKeyValueTable 键值参数表",
            subtitle = "统一 KlickDivider 分隔 · 支持单行复制回调",
        ) {
            KlickKeyValueTable(
                title = "输出图像规格",
                rows = listOf(
                    KlickKeyValueRow(
                        key = "分辨率",
                        value = "1920 × 1080 px",
                        onCopy = { onShowToast("已复制分辨率：1920 × 1080 px", KlickToastTone.Success) },
                    ),
                    KlickKeyValueRow(
                        key = "色彩配置文件",
                        value = "sRGB IEC61966-2.1",
                        monospaceValue = false,
                    ),
                    KlickKeyValueRow(
                        key = "输出体积",
                        value = "248 KB",
                        onCopy = { onShowToast("已复制输出体积：248 KB", KlickToastTone.Success) },
                    ),
                    KlickKeyValueRow(
                        key = "SHA-256",
                        value = "9F8E...4C2A",
                        onCopy = { onShowToast("已复制校验摘要", KlickToastTone.Default) },
                    ),
                ),
            )
        }

        DemoSection(
            title = "KlickDivider 硬朗分割线",
            subtitle = "水平与垂直方向统一样式",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    KlickText(text = "默认 1.5.dp 描边水平分割线", style = KlickTextStyle.LabelSmall, muted = true)
                    KlickDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(text = "左侧分栏", style = KlickTextStyle.LabelMedium)
                        KlickDivider(orientation = KlickDividerOrientation.Vertical)
                        KlickText(text = "右侧分栏", style = KlickTextStyle.LabelMedium)
                    }
                }
            }
        }

        DemoSection(
            title = "KlickEmptyState 统一空状态占位",
            subtitle = "居中图标徽章 + 标题 / 副标题 + 可选 Ghost / Primary 操作按钮",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickEmptyState(
                    title = "暂无导出记录",
                    subtitle = "点击下方按钮创建首个导出任务，或重置筛选条件。",
                    accent = KlickAccent.Yellow,
                    actionText = "新建任务",
                    onAction = { onShowToast("创建首个导出任务", KlickToastTone.Success) },
                    secondaryActionText = "重置筛选",
                    onSecondaryAction = { onShowToast("已重置筛选条件", KlickToastTone.Default) },
                )
                KlickEmptyState(
                    title = "无边框画布空态",
                    subtitle = "适用于全屏空列表背景，无外层描边与硬投影。",
                    icon = KlickIcons.UploadFile,
                    accent = KlickAccent.Mint,
                    bordered = false,
                )
            }
        }
    }
}

@Preview(name = "DataDisplayDemo Light", showBackground = true)
@Composable
private fun DataDisplayDemoLightPreview() {
    KlickTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            DataDisplayDemo(onShowToast = { _, _ -> })
        }
    }
}

@Preview(
    name = "DataDisplayDemo Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun DataDisplayDemoDarkPreview() {
    KlickTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            DataDisplayDemo(onShowToast = { _, _ -> })
        }
    }
}
