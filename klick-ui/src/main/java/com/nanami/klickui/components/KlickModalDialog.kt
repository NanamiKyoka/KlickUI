package com.nanami.klickui.components

import android.content.res.Configuration
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nanami.klickui.R
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.delay

@Composable
internal fun KlickAnimatedModalHost(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    dismissOnClickOutside: Boolean = true,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.(animatingVisible: Boolean) -> Unit,
) {
    var shouldCompose by remember { mutableStateOf(visible) }
    var animatingVisible by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            shouldCompose = true
            withFrameNanos { }
            animatingVisible = true
        } else if (shouldCompose) {
            animatingVisible = false
            delay(KlickMotion.ModalExitDurationMillis.toLong())
            shouldCompose = false
        }
    }

    if (!shouldCompose) return

    val colors = KlickTheme.colors
    val scrimAlpha by animateFloatAsState(
        targetValue = if (animatingVisible) 1f else 0f,
        animationSpec = if (animatingVisible) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickModalScrim",
    )

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = dismissOnClickOutside,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.scrim.copy(alpha = colors.scrim.alpha * scrimAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = dismissOnClickOutside,
                    onClick = onDismissRequest,
                ),
            contentAlignment = contentAlignment,
        ) {
            content(animatingVisible)
        }
    }
}

@Composable
fun KlickModalDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    confirmText: String? = null,
    dismissText: String? = null,
    showDismissButton: Boolean = true,
    confirmEnabled: Boolean = true,
    onConfirm: () -> Unit = onDismissRequest,
    confirmAccent: KlickAccent = KlickAccent.Primary,
    dismissOnClickOutside: Boolean = true,
    footer: (@Composable RowScope.() -> Unit)? = null,
    showCloseButton: Boolean = true,
    showFooter: Boolean = true,
    scrollableContent: Boolean = true,
    maxWidth: Dp = 380.dp,
    maxHeight: Dp = 560.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    KlickAnimatedModalHost(
        visible = visible,
        onDismissRequest = onDismissRequest,
        dismissOnClickOutside = dismissOnClickOutside,
        contentAlignment = Alignment.Center,
    ) { animatingVisible ->
        val elevation = KlickTheme.elevation
        val scale by animateFloatAsState(
            targetValue = if (animatingVisible) 1f else 0.96f,
            animationSpec = if (animatingVisible) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
            label = "klickModalScale",
        )
        val alpha by animateFloatAsState(
            targetValue = if (animatingVisible) 1f else 0f,
            animationSpec = if (animatingVisible) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
            label = "klickModalAlpha",
        )
        val offsetY by animateDpAsState(
            targetValue = if (animatingVisible) 0.dp else 12.dp,
            animationSpec = if (animatingVisible) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
            label = "klickModalOffsetY",
        )

        Box(
            modifier = Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = KlickTheme.spacing.gutterLg, vertical = KlickTheme.spacing.gutterLg)
                .widthIn(max = maxWidth)
                .heightIn(max = maxHeight)
                .fillMaxWidth()
                .klickHardShadowOverflow(elevation.shadowOffset)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                    translationY = offsetY.toPx()
                }
                .absolutePadding(
                    right = elevation.shadowOffset,
                    bottom = elevation.shadowOffset,
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            KlickModalDialogContent(
                title = title,
                subtitle = subtitle,
                onDismissRequest = onDismissRequest,
                confirmText = confirmText,
                dismissText = dismissText,
                showDismissButton = showDismissButton,
                confirmEnabled = confirmEnabled,
                onConfirm = onConfirm,
                confirmAccent = confirmAccent,
                footer = footer,
                showCloseButton = showCloseButton,
                showFooter = showFooter,
                scrollableContent = scrollableContent,
                modifier = modifier,
                content = content,
            )
        }
    }
}

@Composable
fun KlickModalDialogContent(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    confirmText: String? = null,
    dismissText: String? = null,
    showDismissButton: Boolean = true,
    confirmEnabled: Boolean = true,
    onConfirm: () -> Unit = onDismissRequest,
    confirmAccent: KlickAccent = KlickAccent.Primary,
    footer: (@Composable RowScope.() -> Unit)? = null,
    showCloseButton: Boolean = true,
    showFooter: Boolean = true,
    scrollableContent: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedConfirmText = confirmText ?: stringResource(R.string.klick_confirm)
    val resolvedDismissText = dismissText ?: stringResource(R.string.klick_cancel)
    val closeDescription = stringResource(R.string.klick_close)

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.medium,
        backgroundColor = colors.surfaceElevated,
        borderColor = colors.outline,
        contentPadding = PaddingValues(spacing.gutterLg),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            val hasHeader = title.isNotBlank() || showCloseButton
            if (hasHeader) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (title.isNotBlank()) {
                        KlickText(
                            text = title,
                            style = KlickTextStyle.HeadlineMedium,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    if (showCloseButton) {
                        KlickIconButton(
                            icon = KlickIcons.Close,
                            contentDescription = closeDescription,
                            size = 32.dp,
                            iconSize = 18.dp,
                            backgroundColor = colors.surfaceSubtle,
                            onClick = onDismissRequest,
                        )
                    }
                }
            }

            if (!subtitle.isNullOrBlank()) {
                if (hasHeader) {
                    Spacer(modifier = Modifier.height(spacing.gutterXs))
                }
                KlickText(
                    text = subtitle,
                    style = KlickTextStyle.LabelSmall,
                    muted = true,
                )
            }

            if (hasHeader || !subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(spacing.gutterMd))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .then(if (scrollableContent) Modifier.verticalScroll(rememberScrollState()) else Modifier),
                content = content,
            )

            if (showFooter) {
                Spacer(modifier = Modifier.height(spacing.gutterLg))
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
        }
    }
}

@Preview(name = "KlickModalDialog Light", showBackground = true)
@Composable
private fun KlickModalDialogLightPreview() {
    KlickModalDialogPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickModalDialog Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickModalDialogDarkPreview() {
    KlickModalDialogPreviewContent(darkTheme = true)
}

@Composable
private fun KlickModalDialogPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickModalDialogContent(
                title = "标准确认弹窗",
                subtitle = "modal-enter 200ms · modal-exit 150ms",
                onDismissRequest = {},
            ) {
                KlickText(
                    text = "采用 1.5.dp 结构描边与硬投影，拒绝模糊背景与果冻过冲。",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
        }
    }
}
