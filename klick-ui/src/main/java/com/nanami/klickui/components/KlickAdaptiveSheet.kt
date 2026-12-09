package com.nanami.klickui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.theme.KlickAccent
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
 * @param showCloseButton 是否显示右上角关闭按钮。
 * @param closeDescription 关闭按钮的无障碍描述。
 * @param dismissOnClickOutside 点击外部遮罩是否关闭。
 * @param breakpoint 窄屏抽屉与宽屏居中弹窗之间的宽度阈值。
 * @param presentationOverride 可选的强制展示形态，用于测试或局部覆盖自适应策略。
 * @param confirmText 确认按钮文案；传入或设置 [onConfirm] 时显示底部操作区。
 * @param dismissText 取消按钮文案。
 * @param showDismissButton 是否在默认操作区中显示取消按钮。
 * @param confirmEnabled 确认按钮是否可点击。
 * @param onConfirm 确认按钮回调；为 `null` 且未传入 [confirmText] 与 [footer] 时隐藏底部操作区。
 * @param confirmAccent 确认按钮强调色。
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
    showCloseButton: Boolean = true,
    closeDescription: String? = null,
    dismissOnClickOutside: Boolean = true,
    breakpoint: Dp = 600.dp,
    presentationOverride: KlickAdaptiveSheetPresentation? = null,
    confirmText: String? = null,
    dismissText: String? = null,
    showDismissButton: Boolean = true,
    confirmEnabled: Boolean = true,
    onConfirm: (() -> Unit)? = null,
    confirmAccent: KlickAccent = KlickAccent.Primary,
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
    val hasFooter = footer != null || onConfirm != null || confirmText != null

    when (presentation) {
        KlickAdaptiveSheetPresentation.BottomDrawer -> {
            val drawerFooter: (@Composable () -> Unit)? = if (hasFooter) {
                {
                    AdaptiveSheetFooterRow(
                        onDismissRequest = onDismissRequest,
                        confirmText = confirmText,
                        dismissText = dismissText,
                        showDismissButton = showDismissButton,
                        confirmEnabled = confirmEnabled,
                        onConfirm = onConfirm ?: onDismissRequest,
                        confirmAccent = confirmAccent,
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
                closeDescription = closeDescription,
                dismissOnClickOutside = dismissOnClickOutside,
                footer = drawerFooter,
            ) {
                if (scrollableContent) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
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
                confirmText = confirmText,
                dismissText = dismissText,
                showDismissButton = showDismissButton,
                confirmEnabled = confirmEnabled,
                onConfirm = onConfirm ?: onDismissRequest,
                confirmAccent = confirmAccent,
                dismissOnClickOutside = dismissOnClickOutside,
                footer = footer,
                showCloseButton = showCloseButton,
                showFooter = hasFooter,
                scrollableContent = scrollableContent,
                maxWidth = dialogMaxWidth,
                maxHeight = dialogMaxHeight,
                content = content,
            )
        }
    }
}

/**
 * [KlickAdaptiveSheet] 的内联静态内容容器，可根据所在容器可用宽度自动切换为底部抽屉内容或居中弹窗内容。
 */
@Composable
fun KlickAdaptiveSheetContent(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    showCloseButton: Boolean = true,
    closeDescription: String? = null,
    breakpoint: Dp = 600.dp,
    presentationOverride: KlickAdaptiveSheetPresentation? = null,
    confirmText: String? = null,
    dismissText: String? = null,
    showDismissButton: Boolean = true,
    confirmEnabled: Boolean = true,
    onConfirm: (() -> Unit)? = null,
    confirmAccent: KlickAccent = KlickAccent.Primary,
    scrollableContent: Boolean = true,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val hasFooter = footer != null || onConfirm != null || confirmText != null

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val presentation = presentationOverride ?: resolveKlickAdaptiveSheetPresentation(
            width = maxWidth,
            breakpoint = breakpoint,
        )
        when (presentation) {
            KlickAdaptiveSheetPresentation.BottomDrawer -> {
                val drawerFooter: (@Composable () -> Unit)? = if (hasFooter) {
                    {
                        AdaptiveSheetFooterRow(
                            onDismissRequest = onDismissRequest,
                            confirmText = confirmText,
                            dismissText = dismissText,
                            showDismissButton = showDismissButton,
                            confirmEnabled = confirmEnabled,
                            onConfirm = onConfirm ?: onDismissRequest,
                            confirmAccent = confirmAccent,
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
                    closeDescription = closeDescription,
                    footer = drawerFooter,
                ) {
                    if (scrollableContent) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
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
                    confirmText = confirmText,
                    dismissText = dismissText,
                    showDismissButton = showDismissButton,
                    confirmEnabled = confirmEnabled,
                    onConfirm = onConfirm ?: onDismissRequest,
                    confirmAccent = confirmAccent,
                    footer = footer,
                    showCloseButton = showCloseButton,
                    showFooter = hasFooter,
                    scrollableContent = scrollableContent,
                    content = content,
                )
            }
        }
    }
}

@Composable
private fun AdaptiveSheetFooterRow(
    onDismissRequest: () -> Unit,
    confirmText: String?,
    dismissText: String?,
    showDismissButton: Boolean,
    confirmEnabled: Boolean,
    onConfirm: () -> Unit,
    confirmAccent: KlickAccent,
    footer: (@Composable RowScope.() -> Unit)?,
) {
    val spacing = KlickTheme.spacing
    val resolvedConfirmText = confirmText ?: stringResource(R.string.klick_confirm)
    val resolvedDismissText = dismissText ?: stringResource(R.string.klick_cancel)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (footer != null) {
            footer()
        } else {
            if (showDismissButton && resolvedDismissText.isNotBlank()) {
                KlickButton(
                    text = resolvedDismissText,
                    variant = KlickButtonVariant.Surface,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    onClick = onDismissRequest,
                )
            }
            KlickButton(
                text = resolvedConfirmText,
                variant = KlickButtonVariant.Accent,
                accent = confirmAccent,
                enabled = confirmEnabled,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                onClick = onConfirm,
            )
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
                confirmText = "应用配置",
                onConfirm = {},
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
