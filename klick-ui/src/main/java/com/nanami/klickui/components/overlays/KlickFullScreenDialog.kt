package com.nanami.klickui.components.overlays

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.controls.KlickTextField
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.klickShadowSafeVerticalScroll
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.delay

internal fun resolveKlickFullScreenDialogConfirmVisible(
    onConfirm: (() -> Unit)?,
    confirmText: String?,
): Boolean = onConfirm != null && (confirmText == null || confirmText.isNotBlank())

internal fun resolveKlickFullScreenDialogSubtitle(subtitle: String?): String? =
    subtitle?.trim()?.takeIf { it.isNotEmpty() }

internal fun resolveKlickFullScreenDialogContentInsetsSides(hasFooter: Boolean): WindowInsetsSides =
    if (hasFooter) {
        WindowInsetsSides.Horizontal
    } else {
        WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
    }

@Composable
private fun KlickFullScreenDialogSafeBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = enabled, onBack = onBack)
    }
}

@Composable
fun KlickFullScreenDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    confirmEnabled: Boolean = true,
    confirmLoading: Boolean = false,
    confirmAccent: KlickAccent = KlickAccent.Primary,
    confirmVariant: KlickButtonVariant = KlickButtonVariant.Primary,
    closeIcon: ImageVector = KlickIcons.Close,
    closeContentDescription: String? = null,
    closeEnabled: Boolean = true,
    dismissOnBackPress: Boolean = true,
    scrollableContent: Boolean = true,
    containerColor: Color = KlickTheme.colors.canvas,
    headerContainerColor: Color = KlickTheme.colors.surfaceElevated,
    windowInsets: WindowInsets = WindowInsets.systemBars,
    contentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.pageMargin),
    topBarActions: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var shouldCompose by remember { mutableStateOf(visible) }
    var animatingVisible by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            shouldCompose = true
            withFrameNanos { }
            animatingVisible = true
        } else if (shouldCompose) {
            animatingVisible = false
            keyboardController?.hide()
            focusManager.clearFocus(force = true)
            delay(KlickMotion.ModalExitDurationMillis.toLong())
            shouldCompose = false
        }
    }

    DisposableEffect(visible) {
        onDispose {
            if (visible) {
                keyboardController?.hide()
            }
        }
    }

    if (!shouldCompose) return

    fun requestDismiss() {
        keyboardController?.hide()
        focusManager.clearFocus(force = true)
        onDismissRequest()
    }

    val dialogAlpha by animateFloatAsState(
        targetValue = if (animatingVisible) 1f else 0f,
        animationSpec = if (animatingVisible) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickFullScreenDialogAlpha",
    )
    val dialogOffsetY by animateDpAsState(
        targetValue = if (animatingVisible) 0.dp else 24.dp,
        animationSpec = if (animatingVisible) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickFullScreenDialogOffsetY",
    )

    Dialog(
        onDismissRequest = {
            if (dismissOnBackPress) {
                requestDismiss()
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = false,
        ),
    ) {
        KlickFullScreenDialogSafeBackHandler(
            enabled = dismissOnBackPress && visible,
            onBack = ::requestDismiss,
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = dialogAlpha
                    translationY = dialogOffsetY.toPx()
                }
                .onPreviewKeyEvent { keyEvent ->
                    if (dismissOnBackPress &&
                        visible &&
                        keyEvent.type == KeyEventType.KeyDown &&
                        keyEvent.key == Key.Escape
                    ) {
                        requestDismiss()
                        true
                    } else {
                        false
                    }
                },
        ) {
            KlickFullScreenDialogContent(
                title = title,
                subtitle = subtitle,
                onDismissRequest = ::requestDismiss,
                confirmText = confirmText,
                onConfirm = onConfirm,
                confirmEnabled = confirmEnabled,
                confirmLoading = confirmLoading,
                confirmAccent = confirmAccent,
                confirmVariant = confirmVariant,
                closeIcon = closeIcon,
                closeContentDescription = closeContentDescription,
                closeEnabled = closeEnabled,
                scrollableContent = scrollableContent,
                containerColor = containerColor,
                headerContainerColor = headerContainerColor,
                windowInsets = windowInsets,
                contentPadding = contentPadding,
                topBarActions = topBarActions,
                footer = footer,
                modifier = modifier,
                content = content,
            )
        }
    }
}

@Composable
internal fun KlickFullScreenDialogContent(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    confirmEnabled: Boolean = true,
    confirmLoading: Boolean = false,
    confirmAccent: KlickAccent = KlickAccent.Primary,
    confirmVariant: KlickButtonVariant = KlickButtonVariant.Primary,
    closeIcon: ImageVector = KlickIcons.Close,
    closeContentDescription: String? = null,
    closeEnabled: Boolean = true,
    scrollableContent: Boolean = true,
    containerColor: Color = KlickTheme.colors.canvas,
    headerContainerColor: Color = KlickTheme.colors.surfaceElevated,
    windowInsets: WindowInsets = WindowInsets.systemBars,
    contentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.pageMargin),
    topBarActions: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation

    val resolvedSubtitle = resolveKlickFullScreenDialogSubtitle(subtitle)
    val resolvedCloseDescription = closeContentDescription ?: stringResource(R.string.klick_close)
    val showConfirmButton = resolveKlickFullScreenDialogConfirmVisible(
        onConfirm = onConfirm,
        confirmText = confirmText,
    )
    val resolvedConfirmText = confirmText ?: stringResource(R.string.klick_confirm)
    val contentInsetSides = resolveKlickFullScreenDialogContentInsetsSides(hasFooter = footer != null)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(containerColor)
            .imePadding()
            .semantics {
                isTraversalGroup = true
                if (title.isNotBlank()) {
                    paneTitle = title
                }
                if (closeEnabled) {
                    customActions = listOf(
                        CustomAccessibilityAction(label = resolvedCloseDescription) {
                            onDismissRequest()
                            true
                        },
                    )
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerContainerColor),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        windowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    )
                    .padding(
                        start = spacing.pageMargin,
                        end = spacing.pageMargin + elevation.shadowOffset,
                        top = spacing.gutterSm,
                        bottom = spacing.gutterSm + elevation.shadowOffset,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickIconButton(
                    icon = closeIcon,
                    contentDescription = resolvedCloseDescription,
                    enabled = closeEnabled,
                    onClick = onDismissRequest,
                )
                Spacer(modifier = Modifier.width(spacing.gutterMd))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (title.isNotBlank()) {
                        KlickText(
                            text = title,
                            style = KlickTextStyle.HeadlineMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() },
                        )
                    }
                    if (resolvedSubtitle != null) {
                        KlickText(
                            text = resolvedSubtitle,
                            style = KlickTextStyle.LabelSmall,
                            color = colors.onSurfaceMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (topBarActions != null) {
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                        content = topBarActions,
                    )
                }
                if (showConfirmButton && onConfirm != null) {
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    KlickButton(
                        text = resolvedConfirmText,
                        variant = confirmVariant,
                        accent = confirmAccent,
                        enabled = confirmEnabled,
                        loading = confirmLoading,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        onClick = onConfirm,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(elevation.borderWidth)
                    .background(colors.outlineStrong),
            )
        }

        if (scrollableContent) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .klickShadowSafeVerticalScroll(
                        state = rememberScrollState(),
                        shadowOffset = elevation.shadowOffset,
                    )
                    .windowInsetsPadding(windowInsets.only(contentInsetSides))
                    .padding(contentPadding),
                content = content,
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .windowInsetsPadding(windowInsets.only(contentInsetSides))
                    .padding(contentPadding),
                content = content,
            )
        }

        if (footer != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerContainerColor),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(elevation.borderWidth)
                        .background(colors.outlineStrong),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                        )
                        .padding(
                            start = spacing.pageMargin,
                            end = spacing.pageMargin + elevation.shadowOffset,
                            top = spacing.gutterSm,
                            bottom = spacing.gutterSm + elevation.shadowOffset,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    content = footer,
                )
            }
        }
    }
}

@Preview(name = "KlickFullScreenDialog Light", showBackground = true, widthDp = 380, heightDp = 520)
@Composable
private fun KlickFullScreenDialogLightPreview() {
    KlickFullScreenDialogPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickFullScreenDialog Dark",
    showBackground = true,
    widthDp = 380,
    heightDp = 520,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickFullScreenDialogDarkPreview() {
    KlickFullScreenDialogPreviewContent(darkTheme = true)
}

@Composable
private fun KlickFullScreenDialogPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        KlickFullScreenDialogContent(
            title = "新建导出任务",
            subtitle = "校验失败时保持停留，支持嵌套日期与取色弹窗",
            confirmText = "保存",
            confirmVariant = KlickButtonVariant.Accent,
            confirmAccent = KlickAccent.Mint,
            onConfirm = {},
            onDismissRequest = {},
            windowInsets = WindowInsets(0),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(KlickTheme.spacing.gutterMd)) {
                KlickTextField(
                    value = "KlickUI 图标包 v2",
                    onValueChange = {},
                    label = "任务名称",
                )
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        KlickText(text = "硬阴影滚动安全区", style = KlickTextStyle.TitleMedium)
                        KlickText(
                            text = "复用 klickShadowSafeVerticalScroll，或设 scrollableContent = false 放置 LazyColumn。",
                            style = KlickTextStyle.BodyMedium,
                            muted = true,
                        )
                    }
                }
            }
        }
    }
}
