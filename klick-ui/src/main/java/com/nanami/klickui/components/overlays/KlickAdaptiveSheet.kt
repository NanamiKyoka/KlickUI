package com.nanami.klickui.components.overlays

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.klickShadowSafeVerticalScroll
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.theme.KlickTheme

enum class KlickWindowWidthSizeClass {
    Compact,
    Medium,
    Expanded,
}

enum class KlickAdaptiveSheetPresentation {
    BottomDrawer,
    ModalDialog,
}

internal fun resolveKlickWindowWidthSizeClass(
    width: Dp,
    mediumBreakpoint: Dp = 600.dp,
    expandedBreakpoint: Dp = 840.dp,
): KlickWindowWidthSizeClass {
    val safeMedium = mediumBreakpoint.coerceAtLeast(0.dp)
    val safeExpanded = expandedBreakpoint.coerceAtLeast(safeMedium)
    return when {
        width < safeMedium -> KlickWindowWidthSizeClass.Compact
        width < safeExpanded -> KlickWindowWidthSizeClass.Medium
        else -> KlickWindowWidthSizeClass.Expanded
    }
}

internal fun resolveKlickAdaptiveSheetPresentation(
    width: Dp,
    breakpoint: Dp = 600.dp,
): KlickAdaptiveSheetPresentation =
    if (resolveKlickWindowWidthSizeClass(width, mediumBreakpoint = breakpoint) == KlickWindowWidthSizeClass.Compact) {
        KlickAdaptiveSheetPresentation.BottomDrawer
    } else {
        KlickAdaptiveSheetPresentation.ModalDialog
    }

@Composable
fun rememberKlickWindowWidthSizeClass(
    mediumBreakpoint: Dp = 600.dp,
    expandedBreakpoint: Dp = 840.dp,
): KlickWindowWidthSizeClass {
    val windowWidthDp = currentKlickWindowWidthDp()
    return resolveKlickWindowWidthSizeClass(
        width = windowWidthDp,
        mediumBreakpoint = mediumBreakpoint,
        expandedBreakpoint = expandedBreakpoint,
    )
}

@Composable
internal fun currentKlickWindowWidthDp(): Dp {
    val density = LocalDensity.current
    val containerWidthPx = LocalWindowInfo.current.containerSize.width
    return with(density) {
        if (containerWidthPx > 0) containerWidthPx.toDp() else 360.dp
    }
}

/**
 * 根据窗口宽度自动切换形态的自适应弹窗容器。
 *
 * 在窄屏（Compact，默认 `< 600.dp`）下复用 [KlickBottomDrawer] 以底部抽屉形式呈现；
 * 在宽屏/平板（Medium / Expanded，默认 `>= 600.dp`）下复用 [KlickModalDialog] 以居中弹窗形式呈现。
 *
 * @param visible 控制面板显示与隐藏。
 * @param onDismissRequest 点击遮罩、关闭按钮或拖拽收起时的回调。
 * @param modifier 作用于面板容器的修饰符。
 * @param title 面板标题，可为空。
 * @param subtitle 面板副标题，可为空。
 * @param actions 底部确认/取消按钮配置；与 [footer] 均为 `null` 时隐藏底部操作区。
 * @param showCloseButton 是否显示右上角关闭按钮。
 * @param dismissOnClickOutside 点击外部遮罩是否关闭。
 * @param breakpoint 窄屏抽屉与宽屏居中弹窗之间的宽度阈值。
 * @param presentationOverride 可选的强制展示形态，用于测试或局部覆盖自适应策略。
 * @param scrollableContent 是否为内容区域自动启用垂直滚动。
 * @param dialogMaxWidth 宽屏居中弹窗模式下的最大宽度。
 * @param dialogMaxHeight 宽屏居中弹窗模式下的最大高度。
 * @param footer 自定义底部操作栏。
 * @param content 面板主体内容。
 */
@Composable
fun KlickAdaptiveSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    actions: KlickDialogActions? = null,
    showCloseButton: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    breakpoint: Dp = 600.dp,
    presentationOverride: KlickAdaptiveSheetPresentation? = null,
    scrollableContent: Boolean = true,
    dialogMaxWidth: Dp = 460.dp,
    dialogMaxHeight: Dp = 600.dp,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val windowWidthDp = currentKlickWindowWidthDp()
    val presentation = presentationOverride ?: resolveKlickAdaptiveSheetPresentation(
        width = windowWidthDp,
        breakpoint = breakpoint,
    )
    val hasFooter = footer != null || actions != null

    when (presentation) {
        KlickAdaptiveSheetPresentation.BottomDrawer -> {
            val drawerFooter: (@Composable () -> Unit)? = if (hasFooter) {
                {
                    KlickDialogFooterRow(
                        onDismissRequest = onDismissRequest,
                        actions = actions,
                        footer = footer,
                    )
                }
            } else {
                null
            }
            KlickBottomDrawer(
                visible = visible,
                onDismissRequest = onDismissRequest,
                modifier = modifier,
                title = title,
                subtitle = subtitle,
                showCloseButton = showCloseButton,
                dismissOnClickOutside = dismissOnClickOutside,
                footer = drawerFooter,
            ) {
                if (scrollableContent) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .klickShadowSafeVerticalScroll(
                                state = rememberScrollState(),
                                shadowOffset = KlickTheme.elevation.shadowOffset,
                            ),
                        content = content,
                    )
                } else {
                    content()
                }
            }
        }

        KlickAdaptiveSheetPresentation.ModalDialog -> {
            KlickModalDialog(
                visible = visible,
                onDismissRequest = onDismissRequest,
                title = title.orEmpty(),
                modifier = modifier,
                subtitle = subtitle,
                actions = actions,
                dismissOnClickOutside = dismissOnClickOutside,
                showCloseButton = showCloseButton,
                scrollableContent = scrollableContent,
                maxWidth = dialogMaxWidth,
                maxHeight = dialogMaxHeight,
                footer = footer,
                content = content,
            )
        }
    }
}

@Composable
internal fun KlickAdaptiveSheetContent(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    actions: KlickDialogActions? = null,
    showCloseButton: Boolean = true,
    breakpoint: Dp = 600.dp,
    presentationOverride: KlickAdaptiveSheetPresentation? = null,
    scrollableContent: Boolean = true,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val hasFooter = footer != null || actions != null

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val presentation = presentationOverride ?: resolveKlickAdaptiveSheetPresentation(
            width = maxWidth,
            breakpoint = breakpoint,
        )
        when (presentation) {
            KlickAdaptiveSheetPresentation.BottomDrawer -> {
                val drawerFooter: (@Composable () -> Unit)? = if (hasFooter) {
                    {
                        KlickDialogFooterRow(
                            onDismissRequest = onDismissRequest,
                            actions = actions,
                            footer = footer,
                        )
                    }
                } else {
                    null
                }
                KlickBottomDrawerContent(
                    onDismissRequest = onDismissRequest,
                    title = title,
                    subtitle = subtitle,
                    showCloseButton = showCloseButton,
                    footer = drawerFooter,
                ) {
                    if (scrollableContent) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .klickShadowSafeVerticalScroll(
                                    state = rememberScrollState(),
                                    shadowOffset = KlickTheme.elevation.shadowOffset,
                                ),
                            content = content,
                        )
                    } else {
                        content()
                    }
                }
            }

            KlickAdaptiveSheetPresentation.ModalDialog -> {
                KlickModalDialogContent(
                    title = title.orEmpty(),
                    onDismissRequest = onDismissRequest,
                    subtitle = subtitle,
                    actions = actions,
                    footer = footer,
                    showCloseButton = showCloseButton,
                    scrollableContent = scrollableContent,
                    content = content,
                )
            }
        }
    }
}

@Preview(name = "KlickAdaptiveSheet Narrow Light", showBackground = true, widthDp = 380)
@Composable
private fun KlickAdaptiveSheetNarrowLightPreview() {
    KlickAdaptiveSheetPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickAdaptiveSheet Narrow Dark",
    showBackground = true,
    widthDp = 380,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickAdaptiveSheetNarrowDarkPreview() {
    KlickAdaptiveSheetPreviewContent(darkTheme = true)
}

@Preview(name = "KlickAdaptiveSheet Tablet Light", showBackground = true, widthDp = 840)
@Composable
private fun KlickAdaptiveSheetTabletLightPreview() {
    KlickAdaptiveSheetPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickAdaptiveSheet Tablet Dark",
    showBackground = true,
    widthDp = 840,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickAdaptiveSheetTabletDarkPreview() {
    KlickAdaptiveSheetPreviewContent(darkTheme = true)
}

@Composable
private fun KlickAdaptiveSheetPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            KlickAdaptiveSheetContent(
                title = "导出参数配置",
                subtitle = "窄屏自动切换底部抽屉 · 宽屏自动切换居中弹窗",
                actions = KlickDialogActions(confirmText = "应用配置"),
                onDismissRequest = {},
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KlickText(
                        text = "当前容器根据断点自动选择 KlickBottomDrawer 或 KlickModalDialog。",
                        style = KlickTextStyle.BodyMedium,
                        muted = true,
                    )
                    KlickListItem(
                        headline = "高对比度硬描边",
                        supportingText = "1.5.dp 实线边框与硬投影反馈",
                        onClick = {},
                    )
                }
            }
        }
    }
}
