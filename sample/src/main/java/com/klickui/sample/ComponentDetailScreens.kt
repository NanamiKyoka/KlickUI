package com.klickui.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartButton
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.klickui.components.KlickActionCard
import com.klickui.components.KlickBentoCard
import com.klickui.components.KlickBottomBarItem
import com.klickui.components.KlickButton
import com.klickui.components.KlickButtonVariant
import com.klickui.components.KlickCard
import com.klickui.components.KlickDialog
import com.klickui.components.KlickDialogContent
import com.klickui.components.KlickFloatingBottomBar
import com.klickui.components.KlickIconButton
import com.klickui.components.KlickModalBottomSheet
import com.klickui.components.KlickModalBottomSheetContent
import com.klickui.components.KlickSearchBar
import com.klickui.components.KlickText
import com.klickui.components.KlickTextStyle
import com.klickui.components.KlickToast
import com.klickui.components.KlickToolCard
import com.klickui.modifier.klickSurface
import com.klickui.theme.KlickTheme

@Composable
fun ComponentDetailScreen(
    page: ComponentPage,
    onShowToast: (String) -> Unit,
) {
    when (page) {
        ComponentPage.Surface -> SurfaceDemo(onShowToast)
        ComponentPage.Buttons -> ButtonsDemo(onShowToast)
        ComponentPage.Cards -> CardsDemo(onShowToast)
        ComponentPage.SearchBar -> SearchBarDemo(onShowToast)
        ComponentPage.BottomBar -> BottomBarDemo(onShowToast)
        ComponentPage.SheetsAndDialogs -> SheetsAndDialogsDemo(onShowToast)
        ComponentPage.Typography -> TypographyDemo()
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
            KlickText(text = title, style = KlickTextStyle.HeadlineMedium)
            if (!subtitle.isNullOrBlank()) {
                KlickText(text = subtitle, style = KlickTextStyle.LabelSmall, muted = true)
            }
        }
        content()
    }
}

private enum class SurfaceShapeOption(val label: String) {
    Small("Small 10dp"),
    Medium("Medium 14dp"),
    Large("Large 18dp"),
    Pill("Pill 999dp"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurfaceDemo(onShowToast: (String) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val shapes = KlickTheme.shapes
    val elevation = KlickTheme.elevation

    var selectedShape by remember { mutableStateOf(SurfaceShapeOption.Medium) }
    var selectedAccent by remember { mutableStateOf(AccentToken.Yellow) }
    var forcePressed by remember { mutableStateOf(false) }

    val resolvedShape = when (selectedShape) {
        SurfaceShapeOption.Small -> shapes.small
        SurfaceShapeOption.Medium -> shapes.medium
        SurfaceShapeOption.Large -> shapes.large
        SurfaceShapeOption.Pill -> shapes.pill
    }
    val resolvedColor = selectedAccent.resolve(colors)
    val playgroundInteraction = remember { MutableInteractionSource() }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "交互体验区",
            subtitle = "长按或点击下方表面，观察 100ms ease-out 位移与硬投影归零",
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .klickSurface(
                        shape = resolvedShape,
                        backgroundColor = resolvedColor,
                        borderColor = colors.outlineAccent,
                        pressed = forcePressed,
                        interactionSource = playgroundInteraction,
                    )
                    .clickable(
                        interactionSource = playgroundInteraction,
                        indication = null,
                        role = Role.Button,
                        onClick = { onShowToast("KlickSurface 触发物理按压回弹") },
                    )
                    .padding(spacing.gutterLg),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    KlickText(
                        text = if (forcePressed) "已按压 (Pressed)" else "按住我体验物理按压",
                        style = KlickTextStyle.TitleMedium,
                        color = colors.onAccent,
                    )
                    Spacer(modifier = Modifier.height(spacing.gutterXs))
                    KlickText(
                        text = "描边 ${elevation.borderWidth.value}dp · 静止投影 ${elevation.shadowOffset.value.toInt()}dp · 按压位移 ${elevation.pressTranslation.value.toInt()}dp",
                        style = KlickTextStyle.LabelSmall,
                        color = colors.onAccent.copy(alpha = 0.8f),
                    )
                }
            }
        }

        DemoSection(title = "形状与撞色参数") {
            KlickCard(modifier = Modifier.fillMaxWidth()) {
                KlickText(text = "圆角令牌", style = KlickTextStyle.LabelLarge)
                Spacer(modifier = Modifier.height(spacing.gutterSm))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    SurfaceShapeOption.entries.forEach { option ->
                        KlickButton(
                            text = option.label,
                            variant = if (option == selectedShape) KlickButtonVariant.Accent else KlickButtonVariant.Surface,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            onClick = { selectedShape = option },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(spacing.gutterLg))
                KlickText(text = "表面底色", style = KlickTextStyle.LabelLarge)
                Spacer(modifier = Modifier.height(spacing.gutterSm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    AccentToken.entries.forEach { token ->
                        val isSelected = token == selectedAccent
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(shapes.small)
                                .background(token.resolve(colors))
                                .border(
                                    width = if (isSelected) 2.5.dp else elevation.borderWidth,
                                    color = if (isSelected) colors.primary else colors.outlineAccent,
                                    shape = shapes.small,
                                )
                                .clickable(role = Role.Button, onClick = { selectedAccent = token }),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                androidx.compose.material3.Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = token.label,
                                    tint = colors.onAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(spacing.gutterLg))
                KlickButton(
                    text = if (forcePressed) "恢复静止态 (Resting)" else "锁定按压态 (Pressed)",
                    variant = KlickButtonVariant.Primary,
                    onClick = { forcePressed = !forcePressed },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        DemoSection(title = "静止态与按压态对比") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp)
                        .klickSurface(
                            backgroundColor = colors.surface,
                            borderColor = colors.outline,
                            pressed = false,
                        )
                        .padding(spacing.gutterMd),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        KlickText(text = "Resting", style = KlickTextStyle.TitleMedium)
                        KlickText(
                            text = "投影 ${elevation.shadowOffset.value.toInt()}dp",
                            style = KlickTextStyle.LabelSmall,
                            muted = true,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp)
                        .klickSurface(
                            backgroundColor = colors.surface,
                            borderColor = colors.outline,
                            pressed = true,
                        )
                        .padding(spacing.gutterMd),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        KlickText(text = "Pressed", style = KlickTextStyle.TitleMedium)
                        KlickText(
                            text = "投影 0dp · (+2,+2)",
                            style = KlickTextStyle.LabelSmall,
                            muted = true,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ButtonsDemo(onShowToast: (String) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    var tapCount by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "主按钮与禁用态",
            subtitle = "对应 button-primary 与 button-primary-disabled 规范",
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickButton(
                    text = "主要操作 (${tapCount})",
                    onClick = {
                        tapCount += 1
                        onShowToast("点击主按钮 #$tapCount")
                    },
                )
                KlickButton(
                    text = "禁用状态",
                    enabled = false,
                    onClick = {},
                )
            }
        }

        DemoSection(
            title = "表面、撞色与警示变体",
            subtitle = "Surface / Accent / Destructive 语义色板变体",
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickButton(
                    text = "带前置图标",
                    leadingIcon = Icons.Outlined.Bolt,
                    variant = KlickButtonVariant.Surface,
                    onClick = { onShowToast("点击：Surface 带图标按钮") },
                )
                KlickButton(
                    text = "电光黄强调",
                    variant = KlickButtonVariant.Accent,
                    accentColor = colors.accentYellow,
                    onClick = { onShowToast("点击：电光黄按钮") },
                )
                KlickButton(
                    text = "霓虹薄荷",
                    variant = KlickButtonVariant.Accent,
                    accentColor = colors.accentMint,
                    onClick = { onShowToast("点击：霓虹薄荷按钮") },
                )
                KlickButton(
                    text = "宝蓝强调",
                    variant = KlickButtonVariant.Accent,
                    accentColor = colors.accentBlue,
                    onClick = { onShowToast("点击：宝蓝按钮") },
                )
                KlickButton(
                    text = "电光紫",
                    variant = KlickButtonVariant.Accent,
                    accentColor = colors.accentElectricPurple,
                    onClick = { onShowToast("点击：电光紫按钮") },
                )
                KlickButton(
                    text = "危险操作",
                    variant = KlickButtonVariant.Destructive,
                    onClick = { onShowToast("点击：危险操作按钮") },
                )
            }
        }

        DemoSection(
            title = "图标按钮 (KlickIconButton)",
            subtitle = "10dp 圆角方形容器，支持 40dp 标准与 32dp 紧凑尺寸",
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickIconButton(
                    icon = Icons.Outlined.History,
                    contentDescription = "历史记录图标按钮",
                    onClick = { onShowToast("点击：40dp 图标按钮") },
                )
                KlickIconButton(
                    icon = Icons.Outlined.Palette,
                    contentDescription = "撞色图标按钮",
                    backgroundColor = colors.accentYellow,
                    contentColor = colors.onAccent,
                    borderColor = colors.outlineAccent,
                    onClick = { onShowToast("点击：撞色图标按钮") },
                )
                KlickIconButton(
                    icon = Icons.Outlined.Settings,
                    contentDescription = "紧凑图标按钮",
                    size = 32.dp,
                    iconSize = 18.dp,
                    backgroundColor = colors.canvas,
                    onClick = { onShowToast("点击：32dp 紧凑图标按钮") },
                )
                KlickIconButton(
                    icon = Icons.Outlined.TouchApp,
                    contentDescription = "禁用图标按钮",
                    enabled = false,
                    onClick = {},
                )
            }
        }
    }
}

@Composable
private fun CardsDemo(onShowToast: (String) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "Bento 不对称撞色便当卡",
            subtitle = "7:5 与 5:7 双行网格，配 10dp 圆角深色图标底衬与可选箭头",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                ) {
                    KlickBentoCard(
                        title = "物理按压材质",
                        icon = Icons.Outlined.TouchApp,
                        accentColor = colors.accentYellow,
                        showArrow = true,
                        onClick = { onShowToast("点击 Bento 卡：物理按压材质") },
                        modifier = Modifier.weight(7f),
                    )
                    KlickBentoCard(
                        title = "霓虹薄荷",
                        icon = Icons.Outlined.Layers,
                        accentColor = colors.accentMint,
                        onClick = { onShowToast("点击 Bento 卡：霓虹薄荷") },
                        modifier = Modifier.weight(5f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                ) {
                    KlickBentoCard(
                        title = "珊瑚红",
                        icon = Icons.Outlined.SmartButton,
                        accentColor = colors.accentCoral,
                        onClick = { onShowToast("点击 Bento 卡：珊瑚红") },
                        modifier = Modifier.weight(5f),
                    )
                    KlickBentoCard(
                        title = "高亮扩展入口",
                        icon = Icons.Outlined.Dashboard,
                        accentColor = if (colors.isDark) colors.accentElectricPurple else colors.accentBlue,
                        showArrow = true,
                        onClick = { onShowToast("点击 Bento 卡：高亮扩展入口") },
                        modifier = Modifier.weight(7f),
                    )
                }
            }
        }

        DemoSection(
            title = "3 列矩阵交互卡 (KlickToolCard)",
            subtitle = "40dp 多巴胺圆角图标底衬 + 居中单行 LabelMedium 标题",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickToolCard(
                    title = "按钮规范",
                    icon = Icons.Outlined.SmartButton,
                    iconContainerColor = colors.accentCoral,
                    onClick = { onShowToast("点击矩阵卡：按钮规范") },
                    modifier = Modifier.weight(1f),
                )
                KlickToolCard(
                    title = "色板令牌",
                    icon = Icons.Outlined.Palette,
                    iconContainerColor = colors.accentBlue,
                    onClick = { onShowToast("点击矩阵卡：色板令牌") },
                    modifier = Modifier.weight(1f),
                )
                KlickToolCard(
                    title = "排版系统",
                    icon = Icons.Outlined.TextFields,
                    iconContainerColor = colors.accentMint,
                    onClick = { onShowToast("点击矩阵卡：排版系统") },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        DemoSection(
            title = "动作卡片与静态容器",
            subtitle = "KlickActionCard 与无点击态的静态 KlickCard",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                KlickActionCard(
                    title = "组件版本快照",
                    subtitle = "KlickUI v0.1.0 · Light & Dark 双主题就绪",
                    actionLabel = "查看详情",
                    onActionClick = { onShowToast("触发 KlickActionCard 底部动作") },
                    modifier = Modifier.fillMaxWidth(),
                )
                KlickCard(modifier = Modifier.fillMaxWidth()) {
                    KlickText(text = "静态容器 (Static KlickCard)", style = KlickTextStyle.TitleMedium)
                    Spacer(modifier = Modifier.height(spacing.gutterXs))
                    KlickText(
                        text = "未传入 onClick 时保持静止 1.5dp 描边与硬投影，不响应按压位移。",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchBarDemo(onShowToast: (String) -> Unit) {
    val spacing = KlickTheme.spacing
    var standardQuery by remember { mutableStateOf("") }
    var submitQuery by remember { mutableStateOf("KlickCard") }
    var suggestionQuery by remember { mutableStateOf("") }

    val allNames = remember { ShowcaseCatalog.allSearchable.map { it.title } }
    val matchingSuggestions = remember(suggestionQuery) {
        val q = suggestionQuery.trim()
        if (q.isEmpty()) allNames.take(3)
        else allNames.filter { it.contains(q, ignoreCase = true) && it != q }.take(4)
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "标准搜索框",
            subtitle = "聚焦时自动触发微沉位移动画，输入后显示清空按钮",
        ) {
            KlickSearchBar(
                query = standardQuery,
                onQueryChange = { standardQuery = it },
                placeholder = "输入关键词试试...",
            )
        }

        DemoSection(
            title = "带提交按钮变体",
            subtitle = "showSubmitButton = true，支持键盘搜索与右侧提交按钮",
        ) {
            KlickSearchBar(
                query = submitQuery,
                onQueryChange = { submitQuery = it },
                showSubmitButton = true,
                onSearch = { onShowToast("提交搜索：$submitQuery") },
            )
        }

        DemoSection(
            title = "带建议下拉列表",
            subtitle = "点击输入框获取焦点后展示 Neo-Brutalist 建议面板",
        ) {
            KlickSearchBar(
                query = suggestionQuery,
                onQueryChange = { suggestionQuery = it },
                placeholder = "聚焦以展开组件建议...",
                suggestions = matchingSuggestions,
                onSuggestionClick = { picked ->
                    suggestionQuery = picked
                    onShowToast("已选择建议：$picked")
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BottomBarDemo(onShowToast: (String) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    var selected4Tab by remember { mutableIntStateOf(0) }
    var selected3Tab by remember { mutableIntStateOf(1) }
    var activeAccent by remember { mutableStateOf(AccentToken.Yellow) }

    val items4 = remember {
        listOf(
            KlickBottomBarItem("组件", Icons.Outlined.GridView),
            KlickBottomBarItem("收藏", Icons.Outlined.Bookmark),
            KlickBottomBarItem("历史", Icons.Outlined.History),
            KlickBottomBarItem("设置", Icons.Outlined.Person),
        )
    }
    val items3 = remember {
        listOf(
            KlickBottomBarItem("概览", Icons.Outlined.Dashboard),
            KlickBottomBarItem("令牌", Icons.Outlined.Layers),
            KlickBottomBarItem("搜索", Icons.Outlined.Search),
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "标准 4 Tab 悬浮胶囊",
            subtitle = "64dp 胶囊高度 · outlineNav 1.5dp 描边 · 当前选中：${items4[selected4Tab].label}",
        ) {
            KlickFloatingBottomBar(
                items = items4,
                selectedIndex = selected4Tab,
                onSelect = { index ->
                    selected4Tab = index
                    onShowToast("切换 4-Tab 到：${items4[index].label}")
                },
                activeIndicatorColor = activeAccent.resolve(colors),
            )
        }

        DemoSection(
            title = "胶囊激活态撞色切换",
            subtitle = "支持自定义 activeIndicatorColor 适配不同品牌强调色",
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                listOf(
                    AccentToken.Yellow,
                    AccentToken.Mint,
                    AccentToken.Coral,
                    AccentToken.Blue,
                    AccentToken.ElectricPurple,
                ).forEach { token ->
                    KlickButton(
                        text = token.label,
                        variant = if (token == activeAccent) KlickButtonVariant.Accent else KlickButtonVariant.Surface,
                        accentColor = token.resolve(colors),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        onClick = { activeAccent = token },
                    )
                }
            }
        }

        DemoSection(
            title = "3 Tab 紧凑排列示例",
            subtitle = "等分权重自适应不同数量的导航项",
        ) {
            KlickFloatingBottomBar(
                items = items3,
                selectedIndex = selected3Tab,
                onSelect = { selected3Tab = it },
                activeIndicatorColor = activeAccent.resolve(colors),
            )
        }
    }
}

@Composable
private fun SheetsAndDialogsDemo(onShowToast: (String) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    var showSheet by remember { mutableStateOf(false) }
    var showStandardDialog by remember { mutableStateOf(false) }
    var showAlertDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "交互触发器",
            subtitle = "点击按钮预览全屏遮罩、200ms 进场动画与手势下拉关闭",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                KlickButton(
                    text = "底部抽屉",
                    variant = KlickButtonVariant.Accent,
                    onClick = { showSheet = true },
                    modifier = Modifier.weight(1f),
                )
                KlickButton(
                    text = "标准弹窗",
                    variant = KlickButtonVariant.Surface,
                    onClick = { showStandardDialog = true },
                    modifier = Modifier.weight(1f),
                )
                KlickButton(
                    text = "警示弹窗",
                    variant = KlickButtonVariant.Destructive,
                    onClick = { showAlertDialog = true },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        DemoSection(
            title = "内联抽屉容器预览",
            subtitle = "KlickModalBottomSheetContent 可直接复用为内联展示面板",
        ) {
            KlickModalBottomSheetContent(
                title = "最近预览组件",
                subtitle = "支持标题、副标题、关闭按钮与自定义页脚",
                onCloseClick = { onShowToast("点击内联抽屉关闭按钮") },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    KlickToolCard(
                        title = "Button",
                        icon = Icons.Outlined.SmartButton,
                        iconContainerColor = colors.accentYellow,
                        iconContentColor = colors.onAccent,
                        badgeSize = 36.dp,
                        iconSize = 20.dp,
                        contentPadding = PaddingValues(spacing.gutterSm),
                        titleStyle = KlickTextStyle.LabelSmall,
                        onClick = { onShowToast("点击：Button") },
                        modifier = Modifier.weight(1f),
                    )
                    KlickToolCard(
                        title = "Card",
                        icon = Icons.Outlined.Dashboard,
                        iconContainerColor = colors.accentCoral,
                        badgeSize = 36.dp,
                        iconSize = 20.dp,
                        contentPadding = PaddingValues(spacing.gutterSm),
                        titleStyle = KlickTextStyle.LabelSmall,
                        onClick = { onShowToast("点击：Card") },
                        modifier = Modifier.weight(1f),
                    )
                    KlickToolCard(
                        title = "Text",
                        icon = Icons.Outlined.TextFields,
                        iconContainerColor = colors.accentBlue,
                        badgeSize = 36.dp,
                        iconSize = 20.dp,
                        contentPadding = PaddingValues(spacing.gutterSm),
                        titleStyle = KlickTextStyle.LabelSmall,
                        onClick = { onShowToast("点击：Text") },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        DemoSection(
            title = "内联弹窗内容预览 (KlickDialogContent)",
        ) {
            KlickDialogContent(
                title = "确认应用主题令牌？",
                subtitle = "将同步更新所有组件语义色板",
                confirmText = "立即应用",
                dismissText = "取消",
                onConfirm = { onShowToast("点击内联弹窗：立即应用") },
                onDismiss = { onShowToast("点击内联弹窗：取消") },
            ) {
                KlickText(
                    text = "KlickDialogContent 复用同一套 Neo-Brutalist 描边与硬投影语言。",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
        }

        DemoSection(
            title = "轻量反馈胶囊 (KlickToast)",
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart,
            ) {
                KlickToast(
                    message = "KlickToast 常驻静态预览",
                    visible = true,
                )
            }
        }
    }

    KlickModalBottomSheet(
        visible = showSheet,
        onDismissRequest = { showSheet = false },
        title = "KlickModalBottomSheet",
        subtitle = "向下拖拽超过 96dp 或点击遮罩即可关闭",
        footer = {
            KlickButton(
                text = "关闭抽屉",
                variant = KlickButtonVariant.Accent,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                onClick = { showSheet = false },
            )
        },
    ) {
        KlickText(
            text = "底部抽屉容器自动适配导航栏安全区，保留 16dp 外边距与完整硬偏移投影。",
            style = KlickTextStyle.BodyMedium,
        )
    }

    KlickDialog(
        visible = showStandardDialog,
        onDismissRequest = { showStandardDialog = false },
        title = "标准确认弹窗",
        subtitle = "modal-standard 规范",
        confirmText = "确认",
        dismissText = "取消",
        onConfirm = {
            showStandardDialog = false
            onShowToast("已确认标准弹窗")
        },
    ) {
        KlickText(
            text = "适用于常规操作确认与信息反馈，主操作采用强调色按钮。",
            style = KlickTextStyle.BodyMedium,
        )
    }

    KlickDialog(
        visible = showAlertDialog,
        onDismissRequest = { showAlertDialog = false },
        title = "警示确认弹窗",
        confirmText = "确认执行",
        dismissText = "取消",
        isDestructive = true,
        onConfirm = {
            showAlertDialog = false
            onShowToast("已执行警示确认")
        },
    ) {
        KlickText(
            text = "警示变体采用珊瑚红破坏性确认按钮，并默认隐藏右上角关闭图标以引导明确决策。",
            style = KlickTextStyle.BodyMedium,
            muted = true,
        )
    }
}

@Composable
private fun TypographyDemo() {
    val spacing = KlickTheme.spacing
    val specimens = listOf(
        Triple(KlickTextStyle.HeadlineLarge, "HeadlineLarge", "28sp / 34sp · Bold 700 · -0.5sp"),
        Triple(KlickTextStyle.HeadlineLargeMobile, "HeadlineLargeMobile", "22sp / 28sp · Bold 700 · -0.3sp"),
        Triple(KlickTextStyle.HeadlineMedium, "HeadlineMedium", "17sp / 24sp · Bold 700 · -0.2sp"),
        Triple(KlickTextStyle.TitleMedium, "TitleMedium", "15sp / 20sp · Bold 700 · -0.1sp"),
        Triple(KlickTextStyle.LabelLarge, "LabelLarge", "14sp / 18sp · SemiBold 600 · 0sp"),
        Triple(KlickTextStyle.LabelMedium, "LabelMedium", "13sp / 17sp · SemiBold 600 · 0sp"),
        Triple(KlickTextStyle.BodyMedium, "BodyMedium", "14sp / 20sp · Medium 500 · 0sp"),
        Triple(KlickTextStyle.LabelSmall, "LabelSmall", "12sp / 16sp · Medium 500 · 0sp"),
    )

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(
            title = "8 级排版比例尺",
            subtitle = "严格对应 klickui_design_system.md 字体字号与行高规范",
        ) {
            KlickCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    specimens.forEach { (style, name, spec) ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            KlickText(text = name, style = style)
                            KlickText(text = spec, style = KlickTextStyle.LabelSmall, muted = true)
                        }
                    }
                }
            }
        }

        DemoSection(
            title = "语义前景色与截断",
            subtitle = "默认 onSurface vs muted = true (onSurfaceMuted) 以及单行省略处理",
        ) {
            KlickCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                    KlickText(text = "主文本颜色 (onSurface)", style = KlickTextStyle.TitleMedium)
                    KlickText(text = "次要说明文本 (muted = true)", style = KlickTextStyle.BodyMedium, muted = true)
                    KlickText(
                        text = "单行超长标题截断展示：KlickUI Soft Neo-Brutalism Design System Specimen",
                        style = KlickTextStyle.LabelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
