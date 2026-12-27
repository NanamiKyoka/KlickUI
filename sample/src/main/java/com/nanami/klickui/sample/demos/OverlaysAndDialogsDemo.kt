package com.nanami.klickui.sample.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickChip
import com.nanami.klickui.components.controls.KlickColorPickerDialog
import com.nanami.klickui.components.controls.KlickDate
import com.nanami.klickui.components.controls.KlickDatePickerDialog
import com.nanami.klickui.components.controls.KlickDropdown
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.controls.KlickTextField
import com.nanami.klickui.components.controls.formatKlickHexColor
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.components.overlays.KlickAdaptiveSheet
import com.nanami.klickui.components.overlays.KlickAdaptiveSheetPresentation
import com.nanami.klickui.components.overlays.KlickAlertDialog
import com.nanami.klickui.components.overlays.KlickBottomDrawer
import com.nanami.klickui.components.overlays.KlickDialogActions
import com.nanami.klickui.components.overlays.KlickFullScreenDialog
import com.nanami.klickui.components.overlays.KlickModalDialog
import com.nanami.klickui.components.overlays.KlickPersistentSheet
import com.nanami.klickui.components.overlays.KlickPopover
import com.nanami.klickui.components.overlays.KlickPopupMenu
import com.nanami.klickui.components.overlays.KlickPopupMenuEntry
import com.nanami.klickui.components.overlays.KlickPopupMenuGroup
import com.nanami.klickui.components.overlays.KlickTabbedDialog
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.components.overlays.KlickTooltipBox
import com.nanami.klickui.components.overlays.KlickTooltipPlacement
import com.nanami.klickui.components.overlays.KlickTooltipTone
import com.nanami.klickui.components.overlays.rememberKlickTooltipState
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OverlaysAndDialogsDemo(
    onShowToast: (String, KlickToastTone) -> Unit,
    onEnqueueToast: (String, KlickToastTone) -> Unit,
    onShowActionToast: (
        message: String,
        tone: KlickToastTone,
        actionLabel: String?,
        onAction: (() -> Unit)?,
        dismissible: Boolean,
        showCountdown: Boolean,
    ) -> Unit,
) {
    val spacing = KlickTheme.spacing

    var showModal by remember { mutableStateOf(false) }
    var modalConfirmEnabled by remember { mutableStateOf(true) }
    var showAlert by remember { mutableStateOf(false) }
    var showDrawer by remember { mutableStateOf(false) }
    var drawerInput by remember { mutableStateOf("output_v2") }
    var showFullScreenForm by remember { mutableStateOf(false) }
    var showFullScreenLazyList by remember { mutableStateOf(false) }
    var fullScreenTaskTitle by remember { mutableStateOf("KlickUI 组件发布清单") }
    var fullScreenTaskNote by remember { mutableStateOf("验证全屏表单、软键盘顶起与二次弹取色/日期弹窗。") }
    var fullScreenTitleError by remember { mutableStateOf(false) }
    var fullScreenDueDate by remember { mutableStateOf(KlickDate.today()) }
    var fullScreenTagColor by remember { mutableStateOf(Color(0xFF2EC4B6)) }
    var fullScreenPriority by remember { mutableStateOf(true) }
    var showNestedDatePicker by remember { mutableStateOf(false) }
    var showNestedColorPicker by remember { mutableStateOf(false) }

    var showAdaptiveSheet by remember { mutableStateOf(false) }
    var adaptiveOverride by remember { mutableStateOf<KlickAdaptiveSheetPresentation?>(null) }
    var adaptiveHighContrast by remember { mutableStateOf(true) }

    var showTabbedDialog by remember { mutableStateOf(false) }
    var dialogTabIndex by remember { mutableIntStateOf(0) }
    var filterStatus by remember { mutableStateOf("全部") }

    var persistentExpanded by remember { mutableStateOf(false) }
    var syncProgress by remember { mutableStateOf(true) }

    var dropdownSelected by remember { mutableStateOf("WebP 高效") }
    var menuExpanded by remember { mutableStateOf(false) }
    var cascadeMenuExpanded by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableStateOf("1.0x") }
    var exportFormat by remember { mutableStateOf("PNG") }

    val controlledTooltipState = rememberKlickTooltipState()
    var showFilterPopover by remember { mutableStateOf(false) }
    var popoverFormat by remember { mutableStateOf("WebP") }
    var popoverKeepExif by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        DemoSection(title = "ModalDialog · AlertDialog · BottomDrawer") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                KlickButton(
                    text = "标准弹窗",
                    variant = KlickButtonVariant.Primary,
                    onClick = { showModal = true },
                )
                KlickButton(
                    text = "警示弹窗",
                    variant = KlickButtonVariant.Destructive,
                    onClick = { showAlert = true },
                )
                KlickButton(
                    text = "底部抽屉",
                    variant = KlickButtonVariant.Surface,
                    onClick = { showDrawer = true },
                )
                KlickButton(
                    text = "全屏表单弹窗",
                    variant = KlickButtonVariant.Accent,
                    accent = KlickAccent.Yellow,
                    onClick = {
                        fullScreenTitleError = false
                        showFullScreenForm = true
                    },
                )
                KlickButton(
                    text = "全屏列表 (LazyColumn)",
                    variant = KlickButtonVariant.Surface,
                    onClick = { showFullScreenLazyList = true },
                )
            }
        }

        DemoSection(title = "AdaptiveSheet · TabbedDialog") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                KlickButton(
                    text = "自适应弹窗",
                    variant = KlickButtonVariant.Primary,
                    onClick = {
                        adaptiveOverride = null
                        showAdaptiveSheet = true
                    },
                )
                KlickButton(
                    text = "强制抽屉",
                    variant = KlickButtonVariant.Surface,
                    onClick = {
                        adaptiveOverride = KlickAdaptiveSheetPresentation.BottomDrawer
                        showAdaptiveSheet = true
                    },
                )
                KlickButton(
                    text = "强制弹窗",
                    variant = KlickButtonVariant.Accent,
                    accent = KlickAccent.Mint,
                    onClick = {
                        adaptiveOverride = KlickAdaptiveSheetPresentation.ModalDialog
                        showAdaptiveSheet = true
                    },
                )
                KlickButton(
                    text = "多页签弹窗",
                    variant = KlickButtonVariant.Accent,
                    accent = KlickAccent.Yellow,
                    onClick = { showTabbedDialog = true },
                )
            }
        }

        DemoSection(title = "KlickPersistentSheet 常驻底部面板") {
            KlickSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                shape = KlickTheme.shapes.large,
                contentPadding = PaddingValues(0.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = spacing.gutterMd,
                            top = spacing.gutterMd,
                            end = spacing.gutterMd,
                            bottom = 88.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        items((1..8).toList()) { row ->
                            KlickListItem(
                                headline = "第 $row 话 · 主列表自由滚动",
                                onClick = { onShowToast("点击第 $row 话", KlickToastTone.Default) },
                            )
                        }
                    }

                    KlickPersistentSheet(
                        expanded = persistentExpanded,
                        onExpandedChange = { persistentExpanded = it },
                        title = "阅读控制台",
                        subtitle = if (persistentExpanded) "向下拖拽或点击折叠" else "向上拖拽或点击展开",
                        peekHeight = 72.dp,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        peekContent = {
                            KlickStatusBadge(
                                text = if (persistentExpanded) "展开" else "常驻",
                                accent = KlickAccent.Mint,
                            )
                        },
                        footer = {
                            KlickButton(
                                text = "收起面板",
                                variant = KlickButtonVariant.Surface,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { persistentExpanded = false },
                            )
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KlickText(text = "自动同步进度", style = KlickTextStyle.LabelMedium)
                            KlickSwitch(
                                checked = syncProgress,
                                onCheckedChange = { syncProgress = it },
                                checkedAccent = KlickAccent.Mint,
                            )
                        }
                    }
                }
            }
        }

        DemoSection(title = "KlickDropdown · KlickPopupMenu") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickDropdown(
                        options = listOf("PNG 无损", "WebP 高效", "JPEG 标准"),
                        selectedOption = dropdownSelected,
                        onOptionSelected = { dropdownSelected = it },
                        modifier = Modifier.weight(1f),
                    )
                    Box {
                        KlickIconButton(
                            icon = KlickIcons.MoreVert,
                            contentDescription = "更多菜单",
                            onClick = { menuExpanded = true },
                        )
                        KlickPopupMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            groups = listOf(
                                KlickPopupMenuGroup(
                                    title = "倍速（selected 勾选态）",
                                    items = listOf("0.75x", "1.0x", "1.5x").map { speed ->
                                        KlickPopupMenuEntry.Item(
                                            label = when (speed) {
                                                "0.75x" -> "慢速"
                                                "1.0x" -> "标准"
                                                else -> "快速"
                                            },
                                            selected = playbackSpeed == speed,
                                            trailingText = speed,
                                            onClick = {
                                                playbackSpeed = speed
                                                onShowToast("已切换倍速：$speed", KlickToastTone.Success)
                                            },
                                        )
                                    },
                                ),
                                KlickPopupMenuGroup(
                                    title = "操作（highlighted 与尾随快捷键）",
                                    items = listOf(
                                        KlickPopupMenuEntry.Item(
                                            label = "编辑",
                                            icon = KlickIcons.Edit,
                                            highlighted = true,
                                            trailingText = "Ctrl+E",
                                            onClick = { onShowToast("编辑", KlickToastTone.Default) },
                                        ),
                                        KlickPopupMenuEntry.Item(
                                            label = "分享",
                                            icon = KlickIcons.Share,
                                            trailingText = "Ctrl+S",
                                            onClick = { onShowToast("分享", KlickToastTone.Success) },
                                        ),
                                    ),
                                ),
                                KlickPopupMenuGroup(
                                    items = listOf(
                                        KlickPopupMenuEntry.Item(
                                            label = "删除",
                                            icon = KlickIcons.Delete,
                                            destructive = true,
                                            onClick = { onShowToast("删除", KlickToastTone.Error) },
                                        ),
                                    ),
                                ),
                            ),
                        )
                    }
                    Box {
                        KlickButton(
                            text = "级联菜单",
                            variant = KlickButtonVariant.Surface,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            onClick = { cascadeMenuExpanded = true },
                        )
                        KlickPopupMenu(
                            expanded = cascadeMenuExpanded,
                            onDismissRequest = { cascadeMenuExpanded = false },
                            entries = listOf(
                                KlickPopupMenuEntry.SectionHeader("工作区动作"),
                                KlickPopupMenuEntry.Item(
                                    label = "复制路径",
                                    icon = KlickIcons.ContentCopy,
                                    trailingText = "Ctrl+C",
                                    onClick = { onShowToast("已复制路径", KlickToastTone.Default) },
                                ),
                                KlickPopupMenuEntry.Submenu(
                                    label = "导出格式",
                                    icon = KlickIcons.Share,
                                    trailingText = exportFormat,
                                    entries = listOf(
                                        KlickPopupMenuEntry.Item(
                                            label = "PNG 无损",
                                            selected = exportFormat == "PNG",
                                            onClick = {
                                                exportFormat = "PNG"
                                                onShowToast("导出格式：PNG", KlickToastTone.Success)
                                            },
                                        ),
                                        KlickPopupMenuEntry.Item(
                                            label = "WebP 高效",
                                            selected = exportFormat == "WebP",
                                            onClick = {
                                                exportFormat = "WebP"
                                                onShowToast("导出格式：WebP", KlickToastTone.Success)
                                            },
                                        ),
                                        KlickPopupMenuEntry.Divider,
                                        KlickPopupMenuEntry.Submenu(
                                            label = "高级编码",
                                            icon = KlickIcons.Tune,
                                            entries = listOf(
                                                KlickPopupMenuEntry.Item(
                                                    label = "AVIF 10-bit",
                                                    selected = exportFormat == "AVIF",
                                                    onClick = {
                                                        exportFormat = "AVIF"
                                                        onShowToast("导出格式：AVIF 10-bit", KlickToastTone.Success)
                                                    },
                                                ),
                                                KlickPopupMenuEntry.Item(
                                                    label = "JPEG XL",
                                                    selected = exportFormat == "JXL",
                                                    onClick = {
                                                        exportFormat = "JXL"
                                                        onShowToast("导出格式：JPEG XL", KlickToastTone.Success)
                                                    },
                                                ),
                                            ),
                                        ),
                                    ),
                                ),
                                KlickPopupMenuEntry.Divider,
                                KlickPopupMenuEntry.Item(
                                    label = "清空缓存",
                                    icon = KlickIcons.Delete,
                                    destructive = true,
                                    onClick = { onShowToast("已清空缓存", KlickToastTone.Error) },
                                ),
                            ),
                        )
                    }
                }
            }
        }

        DemoSection(title = "KlickTooltipBox · KlickPopover") {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterLg),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    KlickText(
                        text = "长按或悬停图标显示提示气泡，也支持受控显隐与富内容锚点弹层",
                        style = KlickTextStyle.LabelSmall,
                        muted = true,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        KlickTooltipBox(
                            text = "长按/悬停触发 · 默认表面色气泡",
                            placement = KlickTooltipPlacement.Auto,
                            tone = KlickTooltipTone.Surface,
                        ) {
                            KlickIconButton(
                                icon = KlickIcons.ContentCopy,
                                contentDescription = "复制配置",
                                onClick = { onShowToast("已复制配置", KlickToastTone.Success) },
                            )
                        }

                        KlickTooltipBox(
                            text = "高对比度反转气泡，靠近边界自动翻转避让",
                            placement = KlickTooltipPlacement.Bottom,
                            tone = KlickTooltipTone.Inverse,
                        ) {
                            KlickIconButton(
                                icon = KlickIcons.Bookmark,
                                contentDescription = "收藏预设",
                                onClick = { onShowToast("已收藏预设", KlickToastTone.Default) },
                            )
                        }

                        KlickTooltipBox(
                            tooltip = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    KlickText(text = "受控提示气泡", style = KlickTextStyle.LabelMedium)
                                    KlickText(
                                        text = "支持自定义内容槽位、点击外部或按 Escape 关闭",
                                        style = KlickTextStyle.LabelSmall,
                                    )
                                }
                            },
                            state = controlledTooltipState,
                            placement = KlickTooltipPlacement.Top,
                            tone = KlickTooltipTone.Inverse,
                        ) {
                            KlickButton(
                                text = if (controlledTooltipState.isVisible) "关闭提示" else "受控提示",
                                variant = KlickButtonVariant.Surface,
                                onClick = {
                                    if (controlledTooltipState.isVisible) {
                                        controlledTooltipState.dismiss()
                                    } else {
                                        controlledTooltipState.show()
                                    }
                                },
                            )
                        }

                        Box {
                            KlickButton(
                                text = "富内容弹层",
                                variant = KlickButtonVariant.Accent,
                                accent = KlickAccent.Yellow,
                                onClick = { showFilterPopover = true },
                            )
                            KlickPopover(
                                visible = showFilterPopover,
                                onDismissRequest = { showFilterPopover = false },
                                placement = KlickTooltipPlacement.Bottom,
                                contentPadding = PaddingValues(spacing.gutterMd),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                                    KlickText(text = "导出快捷筛选", style = KlickTextStyle.LabelLarge)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                                        verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                                    ) {
                                        listOf("PNG", "WebP", "AVIF").forEach { format ->
                                            KlickChip(
                                                label = format,
                                                selected = popoverFormat == format,
                                                selectedAccent = KlickAccent.Mint,
                                                onClick = { popoverFormat = format },
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        KlickText(text = "保留 EXIF", style = KlickTextStyle.LabelMedium)
                                        KlickSwitch(
                                            checked = popoverKeepExif,
                                            onCheckedChange = { popoverKeepExif = it },
                                            checkedAccent = KlickAccent.Mint,
                                        )
                                    }
                                    KlickButton(
                                        text = "应用设置",
                                        variant = KlickButtonVariant.Primary,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = {
                                            showFilterPopover = false
                                            val exifState = if (popoverKeepExif) "保留" else "移除"
                                            onShowToast(
                                                "已应用：$popoverFormat · EXIF $exifState",
                                                KlickToastTone.Success,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        DemoSection(title = "KlickToastBanner 反馈与撤销") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                KlickButton(
                    text = "成功",
                    variant = KlickButtonVariant.Accent,
                    accent = KlickAccent.Mint,
                    onClick = { onShowToast("操作执行成功", KlickToastTone.Success) },
                )
                KlickButton(
                    text = "排队两条",
                    variant = KlickButtonVariant.Surface,
                    onClick = {
                        onEnqueueToast("第 1 条：校验参数中...", KlickToastTone.Default)
                        onEnqueueToast("第 2 条：导出完成", KlickToastTone.Success)
                    },
                )
                KlickButton(
                    text = "撤销倒计时",
                    variant = KlickButtonVariant.Primary,
                    onClick = {
                        onShowActionToast(
                            "已归档 3 个项目",
                            KlickToastTone.Default,
                            "撤销",
                            { onShowToast("已撤销归档", KlickToastTone.Success) },
                            true,
                            true,
                        )
                    },
                )
                KlickButton(
                    text = "错误重试",
                    variant = KlickButtonVariant.Destructive,
                    onClick = {
                        onShowActionToast(
                            "同步失败",
                            KlickToastTone.Error,
                            "重试",
                            { onShowToast("正在重试...", KlickToastTone.Warning) },
                            true,
                            true,
                        )
                    },
                )
            }
        }
    }

    KlickModalDialog(
        visible = showModal,
        onDismissRequest = { showModal = false },
        title = "标准确认弹窗",
        subtitle = "支持滚动内容与开关控制确认",
        actions = KlickDialogActions(
            confirmText = "确认",
            confirmEnabled = modalConfirmEnabled,
            confirmAccent = KlickAccent.Yellow,
            onConfirm = {
                showModal = false
                onShowToast("已确认标准弹窗", KlickToastTone.Success)
            },
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickText(text = "允许确认提交", style = KlickTextStyle.LabelMedium)
                KlickSwitch(checked = modalConfirmEnabled, onCheckedChange = { modalConfirmEnabled = it })
            }
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterMd),
            ) {
                KlickText(
                    text = "底部硬阴影卡片：验证弹窗滚动区不裁切底边与右侧投影",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
            KlickButton(
                text = "底部测试动作按钮",
                variant = KlickButtonVariant.Accent,
                accent = KlickAccent.Mint,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onShowToast("触发弹窗内底部按钮", KlickToastTone.Default) },
            )
        }
    }

    KlickAlertDialog(
        visible = showAlert,
        onDismissRequest = { showAlert = false },
        title = "重置当前演示状态？",
        confirmText = "确认重置",
        dismissText = "保留",
        onConfirm = {
            showAlert = false
            onShowToast("已重置状态", KlickToastTone.Error)
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            KlickText(text = "高风险操作使用珊瑚红破坏性确认按钮。", style = KlickTextStyle.BodyMedium, muted = true)
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterMd),
            ) {
                KlickText(
                    text = "警示弹窗底部硬阴影容器：确认底边硬阴影完整保留。",
                    style = KlickTextStyle.LabelMedium,
                )
            }
        }
    }

    KlickBottomDrawer(
        visible = showDrawer,
        onDismissRequest = { showDrawer = false },
        title = "导出配置抽屉",
        subtitle = "向下拖拽超过 96dp 自动关闭",
        footer = {
            KlickButton(
                text = "保存",
                variant = KlickButtonVariant.Primary,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    showDrawer = false
                    onShowToast("已保存：$drawerInput", KlickToastTone.Success)
                },
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
            KlickTextField(value = drawerInput, onValueChange = { drawerInput = it }, label = "文件名")
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 140.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
            ) {
                items((1..6).toList()) { idx ->
                    KlickText(text = "抽屉列表项 #$idx", style = KlickTextStyle.BodyMedium, muted = true)
                }
            }
            KlickButton(
                text = "恢复默认文件名",
                variant = KlickButtonVariant.Surface,
                modifier = Modifier.fillMaxWidth(),
                onClick = { drawerInput = "output_v2" },
            )
        }
    }

    KlickAdaptiveSheet(
        visible = showAdaptiveSheet,
        onDismissRequest = { showAdaptiveSheet = false },
        title = "自适应工作区设置",
        subtitle = "窄屏底部抽屉 ↔ 宽屏居中弹窗",
        presentationOverride = adaptiveOverride,
        actions = KlickDialogActions(
            confirmText = "保存配置",
            confirmAccent = KlickAccent.Yellow,
            onConfirm = {
                showAdaptiveSheet = false
                onShowToast("已保存自适应面板", KlickToastTone.Success)
            },
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickText(text = "高对比度硬描边", style = KlickTextStyle.LabelLarge)
                KlickSwitch(
                    checked = adaptiveHighContrast,
                    onCheckedChange = { adaptiveHighContrast = it },
                    checkedAccent = KlickAccent.Yellow,
                )
            }
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterMd),
            ) {
                KlickText(
                    text = "自适应容器底部卡片：抽屉与弹窗模式下硬阴影均不被裁切。",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
            KlickButton(
                text = "检验底部按钮硬阴影",
                variant = KlickButtonVariant.Surface,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onShowToast("自适应内容按钮可用", KlickToastTone.Default) },
            )
        }
    }

    KlickTabbedDialog(
        visible = showTabbedDialog,
        onDismissRequest = { showTabbedDialog = false },
        title = "多页签弹窗",
        subtitle = "支持点击页签与横向滑动切换",
        tabs = listOf("显示", "筛选"),
        selectedTabIndex = dialogTabIndex,
        onTabSelected = { dialogTabIndex = it },
        accent = KlickAccent.Mint,
        actions = KlickDialogActions(
            confirmText = "应用",
            onConfirm = {
                showTabbedDialog = false
                onShowToast("已应用筛选：$filterStatus", KlickToastTone.Success)
            },
        ),
    ) { page ->
        when (page) {
            0 -> Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                KlickText(text = "根据屏幕宽度自动切换抽屉与弹窗形态。", style = KlickTextStyle.BodyMedium, muted = true)
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(spacing.gutterMd),
                ) {
                    KlickText(
                        text = "页签分页区卡片：右侧与底部硬阴影均保留安全空间。",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                }
                KlickButton(
                    text = "重置显示偏好",
                    variant = KlickButtonVariant.Surface,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onShowToast("已重置显示偏好", KlickToastTone.Default) },
                )
            }

            else -> Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    listOf("全部", "连载中", "已完结").forEach { tag ->
                        KlickChip(
                            label = tag,
                            selected = filterStatus == tag,
                            selectedAccent = KlickAccent.Mint,
                            onClick = { filterStatus = tag },
                        )
                    }
                }
                KlickButton(
                    text = "恢复默认筛选",
                    variant = KlickButtonVariant.Surface,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { filterStatus = "全部" },
                )
            }
        }
    }

    KlickFullScreenDialog(
        visible = showFullScreenForm,
        onDismissRequest = { showFullScreenForm = false },
        title = "编辑发布任务",
        subtitle = "手动关闭契约 · 支持输入法与二次日期/取色弹窗",
        confirmText = "保存",
        confirmVariant = KlickButtonVariant.Accent,
        confirmAccent = KlickAccent.Mint,
        onConfirm = {
            if (fullScreenTaskTitle.isBlank()) {
                fullScreenTitleError = true
            } else {
                fullScreenTitleError = false
                showFullScreenForm = false
                onShowToast(
                    "已保存：$fullScreenTaskTitle（截止 ${fullScreenDueDate.formatIso()}）",
                    KlickToastTone.Success,
                )
            }
        },
        footer = {
            KlickButton(
                text = "清空标题测试校验",
                variant = KlickButtonVariant.Surface,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                onClick = {
                    fullScreenTaskTitle = ""
                    fullScreenTitleError = false
                },
            )
            KlickButton(
                text = "恢复示例",
                variant = KlickButtonVariant.Surface,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                onClick = {
                    fullScreenTaskTitle = "KlickUI 组件发布清单"
                    fullScreenTitleError = false
                },
            )
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            KlickTextField(
                value = fullScreenTaskTitle,
                onValueChange = {
                    fullScreenTaskTitle = it
                    if (fullScreenTitleError && it.isNotBlank()) {
                        fullScreenTitleError = false
                    }
                },
                label = "任务名称（必填）",
                placeholder = "留空后点击右上角保存可验证停留校验",
                isError = fullScreenTitleError,
                supportingText = if (fullScreenTitleError) "任务名称不能为空，保存后不会误关闭弹窗" else "输入完整标题后点击右上角保存",
                modifier = Modifier.fillMaxWidth(),
            )
            KlickTextField(
                value = fullScreenTaskNote,
                onValueChange = { fullScreenTaskNote = it },
                label = "详细说明",
                singleLine = false,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(spacing.gutterMd),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            KlickText(text = "截止日期", style = KlickTextStyle.LabelLarge)
                            KlickText(
                                text = fullScreenDueDate.formatIso(),
                                style = KlickTextStyle.LabelSmall,
                                muted = true,
                            )
                        }
                        KlickButton(
                            text = "选择日期",
                            variant = KlickButtonVariant.Surface,
                            leadingIcon = KlickIcons.Timer,
                            onClick = { showNestedDatePicker = true },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(fullScreenTagColor, CircleShape)
                                    .border(
                                        width = KlickTheme.elevation.borderWidth,
                                        color = KlickTheme.colors.outline,
                                        shape = CircleShape,
                                    ),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                KlickText(text = "标签强调色", style = KlickTextStyle.LabelLarge)
                                KlickText(
                                    text = formatKlickHexColor(fullScreenTagColor),
                                    style = KlickTextStyle.LabelSmall,
                                    muted = true,
                                )
                            }
                        }
                        KlickButton(
                            text = "打开取色器",
                            variant = KlickButtonVariant.Surface,
                            leadingIcon = KlickIcons.Palette,
                            onClick = { showNestedColorPicker = true },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickText(text = "高优先级提醒", style = KlickTextStyle.LabelLarge)
                        KlickSwitch(
                            checked = fullScreenPriority,
                            onCheckedChange = { fullScreenPriority = it },
                            checkedAccent = KlickAccent.Mint,
                        )
                    }
                }
            }
        }
    }

    KlickDatePickerDialog(
        visible = showNestedDatePicker,
        onDismissRequest = { showNestedDatePicker = false },
        initialSelectedDate = fullScreenDueDate,
        accent = KlickAccent.Yellow,
        onConfirm = { chosen -> fullScreenDueDate = chosen },
    )

    KlickColorPickerDialog(
        visible = showNestedColorPicker,
        onDismissRequest = { showNestedColorPicker = false },
        initialColor = fullScreenTagColor,
        showAlpha = false,
        accent = KlickAccent.Mint,
        onConfirm = { chosen -> fullScreenTagColor = chosen },
    )

    KlickFullScreenDialog(
        visible = showFullScreenLazyList,
        onDismissRequest = { showFullScreenLazyList = false },
        title = "全屏 LazyColumn 容器",
        subtitle = "scrollableContent = false · 避免嵌套滚动崩溃",
        confirmText = "完成",
        onConfirm = { showFullScreenLazyList = false },
        scrollableContent = false,
        contentPadding = PaddingValues(0.dp),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = spacing.pageMargin,
                top = spacing.gutterMd,
                end = spacing.pageMargin + KlickTheme.elevation.shadowOffset,
                bottom = spacing.gutterMd + KlickTheme.elevation.shadowOffset,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            items((1..18).toList()) { idx ->
                KlickListItem(
                    headline = "批次配置项 #$idx",
                    supportingText = "关闭 scrollableContent 后可安全承载长列表",
                    onClick = { onShowToast("选中配置项 #$idx", KlickToastTone.Default) },
                )
            }
        }
    }
}
