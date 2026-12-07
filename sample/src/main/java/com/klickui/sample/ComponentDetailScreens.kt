package com.klickui.sample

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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.klickui.components.KlickAlertDialog
import com.klickui.components.KlickAlertDialogContent
import com.klickui.components.KlickBentoCard
import com.klickui.components.KlickBottomBarItem
import com.klickui.components.KlickBottomDrawer
import com.klickui.components.KlickBottomDrawerContent
import com.klickui.components.KlickButton
import com.klickui.components.KlickButtonVariant
import com.klickui.components.KlickChip
import com.klickui.components.KlickFloatingBottomBar
import com.klickui.components.KlickIconBadge
import com.klickui.components.KlickIconButton
import com.klickui.components.KlickModalDialog
import com.klickui.components.KlickModalDialogContent
import com.klickui.components.KlickSearchBar
import com.klickui.components.KlickSearchSuggestion
import com.klickui.components.KlickSectionHeader
import com.klickui.components.KlickSlider
import com.klickui.components.KlickSurface
import com.klickui.components.KlickSwitch
import com.klickui.components.KlickText
import com.klickui.components.KlickTextField
import com.klickui.components.KlickTextStyle
import com.klickui.components.KlickToastBanner
import com.klickui.components.KlickToastTone
import com.klickui.components.KlickToolGridCard
import com.klickui.components.KlickTopBar
import com.klickui.icons.KlickIcons
import com.klickui.theme.KlickAccent
import com.klickui.theme.KlickTheme
import kotlin.math.roundToInt

@Composable
fun ComponentDetailScreen(
    page: ComponentPage,
    dockVisible: Boolean,
    onToggleDockVisible: () -> Unit,
    onShowToast: (String, KlickToastTone) -> Unit,
) {
    when (page) {
        ComponentPage.Foundation -> FoundationDemo(onShowToast)
        ComponentPage.Controls -> ControlsDemo(onShowToast)
        ComponentPage.CardsAndGrids -> CardsAndGridsDemo(onShowToast)
        ComponentPage.NavigationAndSearch -> NavigationAndSearchDemo(
            dockVisible = dockVisible,
            onToggleDockVisible = onToggleDockVisible,
            onShowToast = onShowToast,
        )
        ComponentPage.OverlaysAndFeedback -> OverlaysAndFeedbackDemo(onShowToast)
    }
}

@Composable
private fun DemoSection(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    val spacing = KlickTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
            KlickSectionHeader(title = title)
            if (!subtitle.isNullOrBlank()) {
                KlickText(text = subtitle, style = KlickTextStyle.LabelSmall, muted = true)
            }
        }
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoundationDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val shapes = KlickTheme.shapes

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickSurface 基础容器",
            subtitle = "支持 10.dp / 14.dp / 18.dp / CircleShape、多巴胺撞色与禁用扁平态",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onShowToast("按压默认 KlickSurface", KlickToastTone.Default) },
                    contentPadding = PaddingValues(spacing.gutterLg),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                        KlickText(text = "可点击表面 (14.dp)", style = KlickTextStyle.TitleMedium)
                        KlickText(
                            text = "按压时硬投影归零并向右下贴合位移",
                            style = KlickTextStyle.BodyMedium,
                            muted = true,
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    KlickSurface(
                        shape = shapes.small,
                        backgroundColor = colors.accentYellow,
                        onClick = { onShowToast("10.dp 小圆角表面", KlickToastTone.Warning) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        KlickText(text = "10.dp 撞色", style = KlickTextStyle.LabelMedium)
                    }
                    KlickSurface(
                        shape = shapes.large,
                        backgroundColor = colors.accentMint,
                        onClick = { onShowToast("18.dp 大圆角表面", KlickToastTone.Success) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        KlickText(text = "18.dp 大圆角", style = KlickTextStyle.LabelMedium)
                    }
                    KlickSurface(
                        shape = CircleShape,
                        backgroundColor = colors.accentElectricPurple,
                        onClick = { onShowToast("CircleShape 胶囊表面", KlickToastTone.Default) },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        KlickText(text = "CircleShape", style = KlickTextStyle.LabelMedium)
                    }
                    KlickSurface(
                        backgroundColor = colors.canvas,
                        contentColor = colors.onSurfaceMuted,
                        shadowEnabled = false,
                        enabled = false,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        KlickText(text = "禁用无投影", style = KlickTextStyle.LabelMedium)
                    }
                }
            }
        }

        DemoSection(
            title = "KlickIconBadge 多巴胺底衬",
            subtitle = "10.dp 圆角方形底衬，深色模式强制 #111111 前景图标",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                ) {
                    val badges = listOf(
                        Triple(KlickAccent.Yellow, KlickIcons.Calculate, "黄"),
                        Triple(KlickAccent.Coral, KlickIcons.Compress, "珊瑚"),
                        Triple(KlickAccent.Mint, KlickIcons.SwapHoriz, "薄荷"),
                        Triple(KlickAccent.Blue, KlickIcons.QrCodeScanner, "宝蓝"),
                        Triple(KlickAccent.Purple, KlickIcons.Timer, "香芋"),
                        Triple(KlickAccent.ElectricPurple, KlickIcons.Straighten, "电光紫"),
                    )
                    badges.forEach { (accent, icon, name) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            KlickIconBadge(icon = icon, accent = accent)
                            KlickText(text = name, style = KlickTextStyle.LabelSmall, muted = true)
                        }
                    }
                }
            }
        }

        DemoSection(
            title = "KlickText 8 级排版比例尺",
            subtitle = "28sp–12sp 无衬线字体规范",
        ) {
            val specimens = listOf(
                Triple(KlickTextStyle.HeadlineLarge, "HeadlineLarge", "28sp / 34sp · Bold"),
                Triple(KlickTextStyle.HeadlineLargeMobile, "HeadlineLargeMobile", "22sp / 28sp · Bold"),
                Triple(KlickTextStyle.HeadlineMedium, "HeadlineMedium", "17sp / 24sp · Bold"),
                Triple(KlickTextStyle.TitleMedium, "TitleMedium", "15sp / 20sp · Bold"),
                Triple(KlickTextStyle.LabelLarge, "LabelLarge", "14sp / 18sp · SemiBold"),
                Triple(KlickTextStyle.LabelMedium, "LabelMedium", "13sp / 17sp · SemiBold"),
                Triple(KlickTextStyle.BodyMedium, "BodyMedium", "14sp / 20sp · Medium"),
                Triple(KlickTextStyle.LabelSmall, "LabelSmall", "12sp / 16sp · Medium"),
            )
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    specimens.forEach { (style, name, spec) ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            KlickText(text = name, style = style)
                            KlickText(text = spec, style = KlickTextStyle.LabelSmall, muted = true)
                        }
                    }
                    KlickText(
                        text = "单行超长截断：KlickUI Soft Neo-Brutalism Design System",
                        style = KlickTextStyle.LabelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        DemoSection(title = "双模式对比视图") {
            DualModeComparisonBlock(
                onAction = { mode -> onShowToast("点击 $mode 预览", KlickToastTone.Default) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ControlsDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    var switchA by remember { mutableStateOf(true) }
    var switchB by remember { mutableStateOf(false) }
    var selectedChip by remember { mutableStateOf("全部") }
    var inputValue by remember { mutableStateOf("1920 × 1080") }
    var errorInput by remember { mutableStateOf("999") }
    var continuousSlider by remember { mutableFloatStateOf(0.65f) }
    var steppedSlider by remember { mutableFloatStateOf(0.5f) }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickButton 全变体与禁用态",
            subtitle = "Primary / Accent / Surface / Destructive · 100ms 物理按压",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    KlickButton(
                        text = "主按钮",
                        variant = KlickButtonVariant.Primary,
                        onClick = { onShowToast("点击主按钮", KlickToastTone.Default) },
                    )
                    KlickButton(
                        text = "快捷操作",
                        variant = KlickButtonVariant.Accent,
                        accent = KlickAccent.Mint,
                        leadingIcon = KlickIcons.Bolt,
                        onClick = { onShowToast("执行快捷操作", KlickToastTone.Success) },
                    )
                    KlickButton(
                        text = "次要操作",
                        variant = KlickButtonVariant.Surface,
                        trailingIcon = KlickIcons.ArrowForward,
                        onClick = { onShowToast("次要按钮", KlickToastTone.Default) },
                    )
                    KlickButton(
                        text = "删除",
                        variant = KlickButtonVariant.Destructive,
                        onClick = { onShowToast("危险操作", KlickToastTone.Error) },
                    )
                    KlickButton(
                        text = "禁用态",
                        enabled = false,
                        onClick = {},
                    )
                }
            }
        }

        DemoSection(
            title = "KlickIconButton 图标按钮",
            subtitle = "10.dp 方形、CircleShape 圆形与无投影禁用态",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    KlickIconButton(
                        icon = KlickIcons.ArrowBack,
                        contentDescription = "返回",
                        onClick = { onShowToast("方形图标按钮", KlickToastTone.Default) },
                    )
                    KlickIconButton(
                        icon = KlickIcons.Bookmark,
                        contentDescription = "收藏",
                        shape = CircleShape,
                        backgroundColor = colors.accentYellow,
                        onClick = { onShowToast("圆形撞色图标按钮", KlickToastTone.Warning) },
                    )
                    KlickIconButton(
                        icon = KlickIcons.Layers,
                        contentDescription = "图层",
                        backgroundColor = colors.accentBlue,
                        onClick = { onShowToast("宝蓝图标按钮", KlickToastTone.Default) },
                    )
                    KlickIconButton(
                        icon = KlickIcons.Tune,
                        contentDescription = "禁用",
                        enabled = false,
                        onClick = {},
                    )
                }
            }
        }

        DemoSection(
            title = "KlickSwitch & KlickChip (80ms 状态切换)",
            subtitle = "硬朗描边风开关与筛选胶囊",
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(text = "电光黄开关", style = KlickTextStyle.TitleMedium)
                        KlickSwitch(
                            checked = switchA,
                            onCheckedChange = { switchA = it },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(text = "薄荷绿开关", style = KlickTextStyle.TitleMedium)
                        KlickSwitch(
                            checked = switchB,
                            onCheckedChange = { switchB = it },
                            checkedAccent = KlickAccent.Mint,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(text = "禁用态开关", style = KlickTextStyle.TitleMedium, muted = true)
                        KlickSwitch(
                            checked = false,
                            onCheckedChange = {},
                            enabled = false,
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        listOf("全部", "图片", "PDF", "设备").forEach { chip ->
                            KlickChip(
                                label = chip,
                                selected = selectedChip == chip,
                                leadingIcon = if (selectedChip == chip) KlickIcons.Check else null,
                                onClick = { selectedChip = chip },
                            )
                        }
                        KlickChip(
                            label = "禁用",
                            selected = false,
                            enabled = false,
                            onClick = {},
                        )
                    }
                }
            }
        }

        DemoSection(
            title = "KlickTextField & KlickSlider",
            subtitle = "聚焦切换描边对比度，禁止模糊外发光",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickTextField(
                    value = inputValue,
                    onValueChange = { inputValue = it },
                    label = "导出尺寸",
                    placeholder = "输入目标分辨率...",
                    supportingText = "聚焦时自动触发机械微沉",
                )
                KlickTextField(
                    value = errorInput,
                    onValueChange = { errorInput = it },
                    label = "压缩率 (%)",
                    isError = true,
                    supportingText = "超出 1–100 有效范围",
                )
                KlickTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = "禁用输入框",
                    enabled = false,
                )

                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(spacing.gutterLg),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                        KlickText(
                            text = "无级刻度滑块 (${(continuousSlider * 100).roundToInt()}%)",
                            style = KlickTextStyle.LabelMedium,
                        )
                        KlickSlider(
                            value = continuousSlider,
                            onValueChange = { continuousSlider = it },
                        )
                        KlickText(
                            text = "分段刻度滑块 (5 档 · ${(steppedSlider * 100).roundToInt()}%)",
                            style = KlickTextStyle.LabelMedium,
                        )
                        KlickSlider(
                            value = steppedSlider,
                            onValueChange = { steppedSlider = it },
                            steps = 3,
                            activeTrackColor = colors.accentMint,
                        )
                        KlickText(
                            text = "禁用滑块",
                            style = KlickTextStyle.LabelMedium,
                            muted = true,
                        )
                        KlickSlider(
                            value = 0.4f,
                            onValueChange = {},
                            enabled = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CardsAndGridsDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val spacing = KlickTheme.spacing

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickSectionHeader + 2×2 不对称 Bento",
            subtitle = "多巴胺撞色大卡片，支持 15sp–17sp Bold 标题",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSectionHeader(title = "高频快捷入口")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                ) {
                    KlickBentoCard(
                        title = "图片压缩",
                        icon = KlickIcons.Compress,
                        accent = KlickAccent.Yellow,
                        titleStyle = KlickTextStyle.HeadlineMedium,
                        onClick = { onShowToast("点击 Bento：图片压缩", KlickToastTone.Warning) },
                        modifier = Modifier.weight(7f),
                    )
                    KlickBentoCard(
                        title = "二维码",
                        icon = KlickIcons.QrCodeScanner,
                        accent = KlickAccent.Mint,
                        onClick = { onShowToast("点击 Bento：二维码", KlickToastTone.Success) },
                        modifier = Modifier.weight(5f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                ) {
                    KlickBentoCard(
                        title = "水平仪",
                        icon = KlickIcons.Straighten,
                        accent = KlickAccent.Coral,
                        onClick = { onShowToast("点击 Bento：水平仪", KlickToastTone.Error) },
                        modifier = Modifier.weight(5f),
                    )
                    KlickBentoCard(
                        title = "格式转换",
                        icon = KlickIcons.SwapHoriz,
                        accent = KlickAccent.ElectricPurple,
                        onClick = { onShowToast("点击 Bento：格式转换", KlickToastTone.Default) },
                        modifier = Modifier.weight(7f),
                    )
                }
            }
        }

        DemoSection(
            title = "KlickToolGridCard (grid-cols-3)",
            subtitle = "2–5 字极简工具名，单行截断，无副标题与角标",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSectionHeader(title = "设备与测量")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                ) {
                    KlickToolGridCard(
                        title = "计算器",
                        icon = KlickIcons.Calculate,
                        accent = KlickAccent.Yellow,
                        onClick = { onShowToast("计算器", KlickToastTone.Default) },
                        modifier = Modifier.weight(1f),
                    )
                    KlickToolGridCard(
                        title = "倒计时",
                        icon = KlickIcons.Timer,
                        accent = KlickAccent.Blue,
                        onClick = { onShowToast("倒计时", KlickToastTone.Default) },
                        modifier = Modifier.weight(1f),
                    )
                    KlickToolGridCard(
                        title = "已禁用",
                        icon = KlickIcons.Tune,
                        accent = KlickAccent.Purple,
                        enabled = false,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun NavigationAndSearchDemo(
    dockVisible: Boolean,
    onToggleDockVisible: () -> Unit,
    onShowToast: (String, KlickToastTone) -> Unit,
) {
    val spacing = KlickTheme.spacing
    var query by remember { mutableStateOf("图片") }
    var previewTab by remember { mutableIntStateOf(0) }
    var showSuggestions by remember { mutableStateOf(true) }

    val allSuggestions = remember {
        listOf(
            KlickSearchSuggestion("图片压缩", "图片与PDF", KlickIcons.Compress),
            KlickSearchSuggestion("格式转换", "图片与PDF", KlickIcons.SwapHoriz),
            KlickSearchSuggestion("二维码生成", "日常效率", KlickIcons.QrCodeScanner),
            KlickSearchSuggestion("水平仪", "设备与测量", KlickIcons.Straighten),
        )
    }
    val filteredSuggestions = remember(query) {
        if (query.isBlank()) {
            emptyList()
        } else {
            allSuggestions.filter { it.title.contains(query.trim(), ignoreCase = true) }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "KlickTopBar 双布局",
            subtitle = "首页大标题 vs 二级工具页返回按钮 + 居中标题",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(spacing.gutterMd),
                ) {
                    KlickTopBar(
                        title = "全能工具箱",
                        actions = {
                            KlickIconButton(
                                icon = KlickIcons.Layers,
                                contentDescription = "视图",
                                onClick = { onShowToast("首页顶栏操作", KlickToastTone.Default) },
                            )
                        },
                    )
                }
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(spacing.gutterMd),
                ) {
                    KlickTopBar(
                        title = "图片压缩",
                        onNavigateBack = { onShowToast("点击返回", KlickToastTone.Default) },
                        actions = {
                            KlickIconButton(
                                icon = KlickIcons.Bookmark,
                                contentDescription = "收藏",
                                onClick = { onShowToast("收藏工具", KlickToastTone.Success) },
                            )
                        },
                    )
                }
            }
        }

        DemoSection(
            title = "KlickSearchBar 标准与联想展开态",
            subtitle = "80ms 联想面板展开过渡与一键清除",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickText(text = "联想展开面板", style = KlickTextStyle.LabelMedium)
                    KlickSwitch(
                        checked = showSuggestions,
                        onCheckedChange = { showSuggestions = it },
                    )
                }
                KlickSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    suggestions = filteredSuggestions,
                    showSuggestions = showSuggestions && filteredSuggestions.isNotEmpty(),
                    onSuggestionClick = { suggestion ->
                        query = suggestion.title
                        onShowToast("选择：${suggestion.title}", KlickToastTone.Success)
                    },
                    onSearch = { term ->
                        onShowToast("搜索：$term", KlickToastTone.Default)
                    },
                )
            }
        }

        DemoSection(
            title = "KlickFloatingBottomBar 悬浮胶囊导航",
            subtitle = "180ms nav-pill-slide · 100ms nav-item-press · 80ms 反色 · 180ms 纯垂直滑入滑出",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickFloatingBottomBar(
                    items = listOf(
                        KlickBottomBarItem("基础", KlickIcons.Widgets),
                        KlickBottomBarItem("卡片", KlickIcons.GridView),
                        KlickBottomBarItem("收藏", KlickIcons.Bookmark),
                        KlickBottomBarItem("我的", KlickIcons.Person),
                    ),
                    selectedIndex = previewTab,
                    onSelect = { previewTab = it },
                )
                KlickButton(
                    text = if (dockVisible) "测试隐藏底部全局导航栏" else "恢复显示底部全局导航栏",
                    variant = KlickButtonVariant.Surface,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onToggleDockVisible,
                )
            }
        }
    }
}

@Composable
private fun OverlaysAndFeedbackDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val spacing = KlickTheme.spacing
    var showModal by remember { mutableStateOf(false) }
    var showAlert by remember { mutableStateOf(false) }
    var showDrawer by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "弹窗与底部抽屉触发",
            subtitle = "modal-enter 200ms / modal-exit 150ms",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickButton(
                    text = "标准弹窗",
                    variant = KlickButtonVariant.Primary,
                    modifier = Modifier.weight(1f),
                    onClick = { showModal = true },
                )
                KlickButton(
                    text = "警示弹窗",
                    variant = KlickButtonVariant.Destructive,
                    modifier = Modifier.weight(1f),
                    onClick = { showAlert = true },
                )
                KlickButton(
                    text = "底部抽屉",
                    variant = KlickButtonVariant.Surface,
                    modifier = Modifier.weight(1f),
                    onClick = { showDrawer = true },
                )
            }
        }

        DemoSection(
            title = "KlickToastBanner 多状态提示",
            subtitle = "硬投影悬浮胶囊提示条",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                    KlickButton(
                        text = "默认",
                        variant = KlickButtonVariant.Surface,
                        onClick = { onShowToast("已复制配置", KlickToastTone.Default) },
                    )
                    KlickButton(
                        text = "成功",
                        variant = KlickButtonVariant.Accent,
                        accent = KlickAccent.Mint,
                        onClick = { onShowToast("图片导出完成", KlickToastTone.Success) },
                    )
                    KlickButton(
                        text = "警告",
                        variant = KlickButtonVariant.Accent,
                        accent = KlickAccent.Yellow,
                        onClick = { onShowToast("剩余空间不足", KlickToastTone.Warning) },
                    )
                    KlickButton(
                        text = "错误",
                        variant = KlickButtonVariant.Destructive,
                        onClick = { onShowToast("导出失败", KlickToastTone.Error) },
                    )
                }
                Box(modifier = Modifier.fillMaxWidth()) {
                    KlickToastBanner(
                        message = "图片导出完成 · 静态预览",
                        visible = true,
                        tone = KlickToastTone.Success,
                    )
                }
            }
        }

        DemoSection(title = "内联静态结构预览") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickModalDialogContent(
                    title = "KlickModalDialog",
                    subtitle = "1.5.dp 描边 + 硬投影",
                    onDismissRequest = { onShowToast("关闭预览", KlickToastTone.Default) },
                    onConfirm = { onShowToast("确认预览", KlickToastTone.Success) },
                ) {
                    KlickText(
                        text = "标准弹窗带右上角关闭按钮与双按钮页脚。",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }

                KlickAlertDialogContent(
                    title = "KlickAlertDialog",
                    onDismissRequest = { onShowToast("保留项目", KlickToastTone.Default) },
                    onConfirm = { onShowToast("已删除项目", KlickToastTone.Error) },
                ) {
                    KlickText(
                        text = "警示弹窗隐藏关闭键并使用珊瑚红破坏性确认按钮。",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }

                KlickBottomDrawerContent(
                    title = "KlickBottomDrawer",
                    subtitle = "顶部圆角 18.dp + 拖拽指示条",
                    onDismissRequest = {},
                ) {
                    KlickText(
                        text = "用于承载工具快捷设置或导出选项。",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }
            }
        }
    }

    KlickModalDialog(
        visible = showModal,
        onDismissRequest = { showModal = false },
        title = "标准确认弹窗",
        subtitle = "modal-enter 200ms · modal-exit 150ms",
        onConfirm = {
            showModal = false
            onShowToast("已确认标准弹窗", KlickToastTone.Success)
        },
    ) {
        KlickText(
            text = "点击外部遮罩、关闭按钮或操作键均触发 150ms 机械退场。",
            style = KlickTextStyle.BodyMedium,
        )
    }

    KlickAlertDialog(
        visible = showAlert,
        onDismissRequest = { showAlert = false },
        title = "清空历史记录？",
        confirmText = "确认清空",
        dismissText = "保留",
        onConfirm = {
            showAlert = false
            onShowToast("已清空记录", KlickToastTone.Error)
        },
    ) {
        KlickText(
            text = "该操作不可撤销，请确认是否继续。",
            style = KlickTextStyle.BodyMedium,
            muted = true,
        )
    }

    KlickBottomDrawer(
        visible = showDrawer,
        onDismissRequest = { showDrawer = false },
        title = "导出选项抽屉",
        subtitle = "向下拖拽超过 96dp 即可关闭",
        footer = {
            KlickButton(
                text = "开始导出",
                variant = KlickButtonVariant.Primary,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    showDrawer = false
                    onShowToast("开始导出任务", KlickToastTone.Success)
                },
            )
        },
    ) {
        KlickText(
            text = "顶部保留 1.5.dp 描边与硬朗指示条，入场 200ms / 退场 150ms。",
            style = KlickTextStyle.BodyMedium,
            muted = true,
        )
    }
}
