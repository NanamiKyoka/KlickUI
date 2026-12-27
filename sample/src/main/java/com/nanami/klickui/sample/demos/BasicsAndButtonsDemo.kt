package com.nanami.klickui.sample.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickFloatingActionButton
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.controls.KlickSplitButton
import com.nanami.klickui.components.controls.KlickSwapButton
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.overlays.KlickPopupMenuEntry
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BasicsAndButtonsDemo(onShowToast: (String, KlickToastTone) -> Unit) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val shapes = KlickTheme.shapes
    var isLoading by remember { mutableStateOf(false) }
    var fabExpanded by remember { mutableStateOf(true) }
    var splitMode by remember { mutableStateOf("立即发布") }
    var splitLoading by remember { mutableStateOf(false) }
    var splitPrimaryEnabled by remember { mutableStateOf(true) }
    var splitMenuEnabled by remember { mutableStateOf(true) }
    var customMenuOpen by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(title = "KlickSurface 基础材质与形状") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onShowToast("按压 KlickSurface", KlickToastTone.Default) },
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                    KlickText(text = "可点击基础表面 (14.dp)", style = KlickTextStyle.TitleMedium)
                    KlickText(
                        text = "按压时硬投影归零并向右下位移（浅色 2dp / 深色 3dp）",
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
                    backgroundColor = colors.accents.yellow,
                    onClick = { onShowToast("10.dp 撞色表面", KlickToastTone.Warning) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    KlickText(text = "10.dp 撞色", style = KlickTextStyle.LabelMedium)
                }
                KlickSurface(
                    shape = shapes.large,
                    backgroundColor = colors.accents.mint,
                    onClick = { onShowToast("18.dp 大圆角表面", KlickToastTone.Success) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    KlickText(text = "18.dp 大圆角", style = KlickTextStyle.LabelMedium)
                }
                KlickSurface(
                    shape = CircleShape,
                    backgroundColor = colors.accents.electricPurple,
                    onClick = { onShowToast("CircleShape 胶囊表面", KlickToastTone.Default) },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    KlickText(text = "CircleShape", style = KlickTextStyle.LabelMedium)
                }
                KlickSurface(
                    backgroundColor = colors.disabledContainer,
                    contentColor = colors.onSurfaceDisabled,
                    shadowEnabled = false,
                    enabled = false,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    KlickText(text = "禁用无投影", style = KlickTextStyle.LabelMedium)
                }
            }
        }

        DemoSection(title = "KlickButton 变体、加载态与禁用态") {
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
                        text = "强调色",
                        variant = KlickButtonVariant.Accent,
                        accent = KlickAccent.Mint,
                        leadingIcon = KlickIcons.Bolt,
                        onClick = { onShowToast("点击强调按钮", KlickToastTone.Success) },
                    )
                    KlickButton(
                        text = "次要",
                        variant = KlickButtonVariant.Surface,
                        trailingIcon = KlickIcons.ArrowForward,
                        onClick = { onShowToast("点击次要按钮", KlickToastTone.Default) },
                    )
                    KlickButton(
                        text = "破坏性",
                        variant = KlickButtonVariant.Destructive,
                        onClick = { onShowToast("点击破坏性按钮", KlickToastTone.Error) },
                    )
                    KlickButton(
                        text = "Ghost",
                        variant = KlickButtonVariant.Ghost,
                        onClick = { onShowToast("点击 Ghost", KlickToastTone.Default) },
                    )
                    KlickButton(
                        text = "Ghost 描边",
                        variant = KlickButtonVariant.Ghost,
                        borderWidth = 1.dp,
                        leadingIcon = KlickIcons.Edit,
                        onClick = { onShowToast("点击 Ghost 描边", KlickToastTone.Default) },
                    )
                    KlickButton(
                        text = if (isLoading) "加载中..." else "切换加载态",
                        variant = KlickButtonVariant.Accent,
                        accent = KlickAccent.Yellow,
                        loading = isLoading,
                        onClick = { isLoading = !isLoading },
                    )
                    KlickButton(text = "禁用态", enabled = false, onClick = {})
                }
            }
        }

        DemoSection(title = "KlickSplitButton 分裂式下拉主按钮") {
            val publishMenu = remember(splitMode) {
                listOf(
                    KlickPopupMenuEntry.SectionHeader("发布方式"),
                    KlickPopupMenuEntry.Item(
                        label = "立即发布",
                        icon = KlickIcons.Bolt,
                        selected = splitMode == "立即发布",
                        onClick = {
                            splitMode = "立即发布"
                            onShowToast("默认动作已切换为：立即发布", KlickToastTone.Success)
                        },
                    ),
                    KlickPopupMenuEntry.Item(
                        label = "保存为草稿",
                        icon = KlickIcons.Edit,
                        selected = splitMode == "保存为草稿",
                        onClick = {
                            splitMode = "保存为草稿"
                            onShowToast("默认动作已切换为：保存为草稿", KlickToastTone.Default)
                        },
                    ),
                    KlickPopupMenuEntry.Item(
                        label = "定时发布",
                        icon = KlickIcons.Timer,
                        selected = splitMode == "定时发布",
                        trailingText = "09:00",
                        onClick = {
                            splitMode = "定时发布"
                            onShowToast("默认动作已切换为：定时发布", KlickToastTone.Default)
                        },
                    ),
                    KlickPopupMenuEntry.Divider,
                    KlickPopupMenuEntry.Item(
                        label = "丢弃草稿",
                        icon = KlickIcons.Delete,
                        destructive = true,
                        onClick = { onShowToast("触发菜单项：丢弃草稿", KlickToastTone.Error) },
                    ),
                )
            }
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        KlickSplitButton(
                            text = splitMode,
                            leadingIcon = KlickIcons.Bolt,
                            variant = KlickButtonVariant.Primary,
                            onPrimaryClick = { onShowToast("执行主操作：$splitMode", KlickToastTone.Success) },
                            menuEntries = publishMenu,
                        )
                        KlickSplitButton(
                            text = "导出资源",
                            leadingIcon = KlickIcons.Download,
                            variant = KlickButtonVariant.Accent,
                            accent = KlickAccent.Mint,
                            onPrimaryClick = { onShowToast("执行默认导出 (PNG)", KlickToastTone.Success) },
                            menuEntries = listOf(
                                KlickPopupMenuEntry.Item("导出 PNG", { onShowToast("导出 PNG", KlickToastTone.Default) }, KlickIcons.Image),
                                KlickPopupMenuEntry.Item("导出压缩包", { onShowToast("导出压缩包", KlickToastTone.Default) }, KlickIcons.Compress),
                            ),
                        )
                        KlickSplitButton(
                            text = "自定义菜单",
                            variant = KlickButtonVariant.Surface,
                            menuExpanded = customMenuOpen,
                            onPrimaryClick = { onShowToast("点击自定义分裂按钮主区", KlickToastTone.Default) },
                            onMenuClick = {
                                customMenuOpen = !customMenuOpen
                                onShowToast(
                                    if (customMenuOpen) "展开自定义菜单回调" else "收起自定义菜单回调",
                                    KlickToastTone.Default,
                                )
                            },
                        )
                        KlickSplitButton(
                            text = "清理缓存",
                            variant = KlickButtonVariant.Destructive,
                            onPrimaryClick = { onShowToast("清理全部缓存", KlickToastTone.Error) },
                            menuEntries = listOf(
                                KlickPopupMenuEntry.Item("仅清理图片缓存", { onShowToast("清理图片缓存", KlickToastTone.Warning) }),
                                KlickPopupMenuEntry.Item("重置索引", { onShowToast("重置索引", KlickToastTone.Error) }, destructive = true),
                            ),
                        )
                        KlickSplitButton(
                            text = "Ghost",
                            variant = KlickButtonVariant.Ghost,
                            onPrimaryClick = { onShowToast("点击 Ghost 主操作", KlickToastTone.Default) },
                            menuEntries = listOf(
                                KlickPopupMenuEntry.Item("复制链接", { onShowToast("已复制链接", KlickToastTone.Default) }, KlickIcons.ContentCopy),
                                KlickPopupMenuEntry.Item("分享", { onShowToast("分享内容", KlickToastTone.Default) }, KlickIcons.Share),
                            ),
                        )
                    }
                    KlickSplitButton(
                        text = if (splitLoading) "正在提交..." else "全宽受控态（可独立禁用左右两半）",
                        variant = KlickButtonVariant.Accent,
                        accent = KlickAccent.Yellow,
                        loading = splitLoading,
                        primaryEnabled = splitPrimaryEnabled,
                        menuEnabled = splitMenuEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        onPrimaryClick = { onShowToast("点击全宽分裂主按钮", KlickToastTone.Success) },
                        menuEntries = publishMenu,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        KlickButton(
                            text = if (splitLoading) "停止加载" else "切换加载态",
                            variant = KlickButtonVariant.Surface,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            onClick = { splitLoading = !splitLoading },
                        )
                        KlickButton(
                            text = if (splitPrimaryEnabled) "禁用左半区" else "启用左半区",
                            variant = KlickButtonVariant.Surface,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            onClick = { splitPrimaryEnabled = !splitPrimaryEnabled },
                        )
                        KlickButton(
                            text = if (splitMenuEnabled) "禁用右半区" else "启用右半区",
                            variant = KlickButtonVariant.Surface,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            onClick = { splitMenuEnabled = !splitMenuEnabled },
                        )
                    }
                }
            }
        }

        DemoSection(title = "KlickIconButton · KlickSwapButton · FAB") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    KlickIconButton(
                        icon = KlickIcons.ArrowBack,
                        contentDescription = "返回",
                        onClick = { onShowToast("方形图标按钮", KlickToastTone.Default) },
                    )
                    KlickIconButton(
                        icon = KlickIcons.Bookmark,
                        contentDescription = "收藏",
                        shape = CircleShape,
                        backgroundColor = colors.primary,
                        onClick = { onShowToast("圆形图标按钮", KlickToastTone.Warning) },
                    )
                    KlickSwapButton(onClick = { onShowToast("触发互换动画", KlickToastTone.Success) })
                    KlickIconButton(
                        icon = KlickIcons.Tune,
                        contentDescription = "禁用",
                        enabled = false,
                        onClick = {},
                    )
                    KlickFloatingActionButton(
                        icon = KlickIcons.Add,
                        contentDescription = "新建",
                        accent = KlickAccent.Yellow,
                        onClick = { onShowToast("标准 FAB", KlickToastTone.Default) },
                    )
                    KlickFloatingActionButton(
                        text = "快速导出",
                        icon = KlickIcons.Bolt,
                        accent = KlickAccent.Mint,
                        expanded = fabExpanded,
                        onClick = {
                            onShowToast(
                                if (fabExpanded) "Extended FAB（展开态）" else "Extended FAB（折叠态）",
                                KlickToastTone.Success,
                            )
                        },
                    )
                    KlickButton(
                        text = if (fabExpanded) "折叠 FAB" else "展开 FAB",
                        variant = KlickButtonVariant.Surface,
                        onClick = { fabExpanded = !fabExpanded },
                    )
                }
            }
        }

        DemoSection(title = "KlickIconBadge 多巴胺图标徽章") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    listOf(
                        KlickAccent.Yellow to KlickIcons.Widgets,
                        KlickAccent.Coral to KlickIcons.TouchApp,
                        KlickAccent.Mint to KlickIcons.Bolt,
                        KlickAccent.Blue to KlickIcons.Layers,
                        KlickAccent.Purple to KlickIcons.Tune,
                        KlickAccent.ElectricPurple to KlickIcons.GridView,
                    ).forEach { (accent, icon) ->
                        KlickIconBadge(icon = icon, accent = accent)
                    }
                }
            }
        }

        DemoSection(title = "KlickIcons 内置高频矢量图标") {
            val featuredIcons = listOf(
                "Menu" to KlickIcons.Menu,
                "Home" to KlickIcons.Home,
                "Settings" to KlickIcons.Settings,
                "Person" to KlickIcons.Person,
                "Refresh" to KlickIcons.Refresh,
                "Visibility" to KlickIcons.Visibility,
                "VisibilityOff" to KlickIcons.VisibilityOff,
                "FilterList" to KlickIcons.FilterList,
                "Sort" to KlickIcons.Sort,
                "Folder" to KlickIcons.Folder,
                "Image" to KlickIcons.Image,
            )
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    featuredIcons.forEach { (name, icon) ->
                        KlickSurface(
                            shape = shapes.small,
                            backgroundColor = colors.surfaceSubtle,
                            shadowEnabled = false,
                            onClick = { onShowToast("KlickIcons.$name", KlickToastTone.Default) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                KlickIcon(
                                    imageVector = icon,
                                    contentDescription = name,
                                    modifier = Modifier.size(18.dp),
                                )
                                KlickText(text = name, style = KlickTextStyle.LabelSmall)
                            }
                        }
                    }
                }
            }
        }

        DemoSection(title = "KlickText 8 级排版比例尺") {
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
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                    specimens.forEach { (style, name, meta) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KlickText(
                                text = name,
                                style = style,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            KlickText(text = meta, style = KlickTextStyle.LabelSmall, muted = true)
                        }
                    }
                }
            }
        }
    }
}
