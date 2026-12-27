package com.nanami.klickui.sample.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickSegmentedControl
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.controls.KlickWheelPicker
import com.nanami.klickui.components.display.KlickCarousel
import com.nanami.klickui.components.display.KlickCarouselStyle
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.display.KlickToolGridCard
import com.nanami.klickui.components.display.rememberKlickCarouselState
import com.nanami.klickui.components.foundation.KlickBentoCard
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.KlickTwoPanelBox
import com.nanami.klickui.components.lists.KlickCollapsibleBox
import com.nanami.klickui.components.lists.KlickExpandableCard
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun LayoutAndCardsDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val spacing = KlickTheme.spacing

    var selectedRow by remember { mutableStateOf(true) }
    var rowSwitch by remember { mutableStateOf(true) }
    var expandableOpen by remember { mutableStateOf(true) }
    var collapsibleOpen by remember { mutableStateOf(false) }
    var twoPanelMode by remember { mutableStateOf("自动") }
    var wheelFormatIndex by remember { mutableIntStateOf(1) }
    var wheelMinutes by remember { mutableIntStateOf(20) }
    var carouselStyle by remember { mutableStateOf(KlickCarouselStyle.Hero) }
    var carouselWideRatio by remember { mutableStateOf(true) }
    val carouselState = rememberKlickCarouselState()
    val scope = rememberCoroutineScope()

    val wheelFormats = remember { listOf("PNG", "WebP", "AVIF", "JPEG") }
    val carouselCards = remember {
        listOf(
            Triple("电光黄主题引擎", "实时生成高对比度亮暗与 AMOLED 令牌", KlickAccent.Yellow to KlickIcons.Palette),
            Triple("机械硬阴影容器", "底部与尾部自动预留 shadowOffset 安全区", KlickAccent.Mint to KlickIcons.Layers),
            Triple("吸附横滑浏览", "基于 LazyRow + rememberSnapFlingBehavior", KlickAccent.Blue to KlickIcons.Widgets),
            Triple("高速批处理管线", "多图压缩与无损导出状态一眼掌握", KlickAccent.Coral to KlickIcons.Compress),
            Triple("克制机械动效", "零过冲弹簧，固定曲线即时到位", KlickAccent.ElectricPurple to KlickIcons.Bolt),
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(title = "KlickBentoCard · KlickToolGridCard") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickBentoCard(
                    title = "核心容器",
                    icon = KlickIcons.Widgets,
                    accent = KlickAccent.Yellow,
                    titleStyle = KlickTextStyle.HeadlineMedium,
                    onClick = { onShowToast("Bento：核心容器", KlickToastTone.Warning) },
                    modifier = Modifier.weight(7f),
                )
                KlickBentoCard(
                    title = "物理按压",
                    icon = KlickIcons.TouchApp,
                    accent = KlickAccent.Mint,
                    onClick = { onShowToast("Bento：物理按压", KlickToastTone.Success) },
                    modifier = Modifier.weight(5f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickToolGridCard(
                    title = "描边规范",
                    icon = KlickIcons.Layers,
                    accent = KlickAccent.Coral,
                    badge = { KlickStatusBadge(text = "HOT", accent = KlickAccent.Yellow) },
                    onClick = { onShowToast("点击 ToolGridCard", KlickToastTone.Default) },
                    onLongClick = { onShowToast("长按置顶", KlickToastTone.Warning) },
                    modifier = Modifier.weight(1f),
                )
                KlickToolGridCard(
                    title = "动效曲线",
                    icon = KlickIcons.Bolt,
                    accent = KlickAccent.Blue,
                    onClick = { onShowToast("点击动效曲线", KlickToastTone.Default) },
                    modifier = Modifier.weight(1f),
                )
                KlickToolGridCard(
                    title = "禁用态",
                    icon = KlickIcons.Tune,
                    accent = KlickAccent.Purple,
                    enabled = false,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
            }
        }

        DemoSection(title = "KlickCarousel 轮播横滑容器（Hero / Multi-browse）") {
            KlickSegmentedControl(
                options = listOf(
                    KlickCarouselStyle.Hero,
                    KlickCarouselStyle.MultiBrowse,
                    KlickCarouselStyle.Uncontained,
                ),
                selectedOption = carouselStyle,
                onOptionSelected = { carouselStyle = it },
                optionLabel = { style ->
                    when (style) {
                        KlickCarouselStyle.Hero -> "Hero"
                        KlickCarouselStyle.MultiBrowse -> "Multi-browse"
                        KlickCarouselStyle.Uncontained -> "Uncontained"
                    }
                },
                accent = KlickAccent.Yellow,
            )
            KlickCarousel(
                items = carouselCards,
                state = carouselState,
                style = carouselStyle,
                key = { index, _ -> index },
                itemAspectRatio = if (carouselWideRatio) 16f / 10f else 4f / 3f,
                contentPadding = PaddingValues(horizontal = 0.dp),
                indicatorAccent = KlickAccent.Yellow,
            ) { (title, subtitle, visual), info ->
                val (accent, icon) = visual
                val bg = accent.resolve(KlickTheme.colors)
                val fg = KlickTheme.colors.contentColorFor(bg)
                val border = KlickTheme.colors.borderColorFor(bg)
                KlickSurface(
                    modifier = Modifier.fillMaxSize(),
                    shape = KlickTheme.shapes.large,
                    backgroundColor = bg,
                    contentColor = fg,
                    borderColor = border,
                    onClick = { onShowToast("点击轮播卡片 #${info.index + 1}：$title", KlickToastTone.Default) },
                    contentPadding = PaddingValues(spacing.gutterLg),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KlickIcon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(22.dp),
                            )
                            KlickStatusBadge(
                                text = "焦点 ${(info.focalProgress * 100).roundToInt()}%",
                                backgroundColor = KlickTheme.colors.surface,
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                            KlickText(text = title, style = KlickTextStyle.HeadlineMedium, color = fg)
                            KlickText(text = subtitle, style = KlickTextStyle.BodyMedium, color = fg)
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickText(
                    text = "当前第 ${carouselState.currentIndex + 1} / ${carouselCards.size} 张",
                    style = KlickTextStyle.LabelMedium,
                    muted = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                    KlickButton(
                        text = if (carouselWideRatio) "比例 16:10" else "比例 4:3",
                        variant = KlickButtonVariant.Surface,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        onClick = { carouselWideRatio = !carouselWideRatio },
                    )
                    KlickButton(
                        text = "下一张",
                        variant = KlickButtonVariant.Accent,
                        accent = KlickAccent.Mint,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        onClick = {
                            val next = (carouselState.currentIndex + 1) % carouselCards.size
                            scope.launch { carouselState.animateScrollToItem(next) }
                        },
                    )
                }
            }
        }

        DemoSection(title = "KlickListItem 列表行（普通 / 选中 / 禁用）") {
            KlickListItem(
                overlineText = "PRESET · 01",
                headline = "可点击选中列表行",
                supportingText = "点击切换选中状态，长按触发快捷反馈",
                selected = selectedRow,
                accent = KlickAccent.Mint,
                leading = {
                    KlickIconBadge(icon = KlickIcons.Layers, accent = KlickAccent.Yellow, size = 36.dp, iconSize = 20.dp)
                },
                trailing = {
                    KlickSwitch(checked = rowSwitch, onCheckedChange = { rowSwitch = it })
                },
                onClick = { selectedRow = !selectedRow },
                onLongClick = { onShowToast("长按列表行", KlickToastTone.Default) },
            )
            KlickListItem(
                headline = "禁用列表行",
                supportingText = "无硬投影扁平态",
                enabled = false,
                leading = { KlickIcon(imageVector = KlickIcons.Tune, contentDescription = null, modifier = Modifier.size(20.dp)) },
            )
        }

        DemoSection(title = "KlickExpandableCard · KlickCollapsibleBox") {
            KlickExpandableCard(
                title = "高级导出管线",
                subtitle = "展开内部支持硬投影按钮与表单",
                count = 3,
                badgeAccent = KlickAccent.Mint,
                expanded = expandableOpen,
                onExpandedChange = { expandableOpen = it },
            ) {
                KlickText(text = "容器过渡期间内部按钮硬投影全程可见不被裁切。", style = KlickTextStyle.BodyMedium, muted = true)
                KlickButton(
                    text = "立即执行",
                    variant = KlickButtonVariant.Primary,
                    onClick = { onShowToast("执行高级导出", KlickToastTone.Success) },
                )
            }
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = spacing.gutterLg, vertical = spacing.gutterSm),
            ) {
                KlickCollapsibleBox(
                    title = "无边框折叠分组",
                    subtitle = "直接嵌入现有卡片容器",
                    expanded = collapsibleOpen,
                    onExpandedChange = { collapsibleOpen = it },
                ) {
                    KlickText(text = "可嵌套任意轻量设置项与提示说明。", style = KlickTextStyle.BodyMedium, muted = true)
                }
            }
        }

        DemoSection(title = "KlickTwoPanelBox 响应式双栏容器") {
            KlickSegmentedControl(
                options = listOf("自动", "单栏", "双栏"),
                selectedOption = twoPanelMode,
                onOptionSelected = { twoPanelMode = it },
                accent = KlickAccent.Blue,
            )
            val breakpoint = when (twoPanelMode) {
                "单栏" -> 9999.dp
                "双栏" -> 0.dp
                else -> 560.dp
            }
            KlickTwoPanelBox(
                breakpoint = breakpoint,
                primaryWeight = 0.45f,
                showDivider = true,
                matchPanelHeight = true,
                primaryContent = {
                    KlickSurface(
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                        backgroundColor = KlickTheme.colors.accents.yellow,
                        contentPadding = PaddingValues(spacing.gutterLg),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                            KlickText(text = "主控栏 (45%)", style = KlickTextStyle.TitleMedium)
                            KlickText(text = "宽屏并排，窄屏上下堆叠。", style = KlickTextStyle.BodyMedium)
                        }
                    }
                },
                secondaryContent = {
                    KlickSurface(
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                        contentPadding = PaddingValues(spacing.gutterLg),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                            KlickStatusBadge(text = "DETAIL", accent = KlickAccent.Mint)
                            KlickText(text = "详情栏 (55%)", style = KlickTextStyle.TitleMedium)
                        }
                    }
                },
            )
        }

        DemoSection(title = "KlickWheelPicker 垂直滚轮选择器") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                    ) {
                        KlickWheelPicker(
                            items = wheelFormats,
                            selectedIndex = wheelFormatIndex,
                            onSelectedIndexChange = { wheelFormatIndex = it },
                            accent = KlickAccent.Yellow,
                            modifier = Modifier.weight(1f),
                        )
                        KlickWheelPicker(
                            valueRange = 5..60,
                            step = 5,
                            selectedValue = wheelMinutes,
                            onValueChange = { wheelMinutes = it },
                            valueLabel = { "$it 分钟" },
                            accent = KlickAccent.Mint,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(
                            text = "已选：${wheelFormats[wheelFormatIndex]} · $wheelMinutes 分钟",
                            style = KlickTextStyle.LabelLarge,
                        )
                        KlickButton(
                            text = "重置",
                            variant = KlickButtonVariant.Surface,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            onClick = {
                                wheelFormatIndex = 1
                                wheelMinutes = 20
                            },
                        )
                    }
                }
            }
        }
    }
}
