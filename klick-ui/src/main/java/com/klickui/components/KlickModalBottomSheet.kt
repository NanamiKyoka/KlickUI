package com.klickui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.klickui.icons.KlickIcons
import com.klickui.modifier.klickSurface
import com.klickui.theme.KlickMotion
import com.klickui.theme.KlickTheme
import kotlinx.coroutines.delay

@Composable
fun KlickModalBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    showCloseButton: Boolean = true,
    dismissOnScrimClick: Boolean = true,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var keepDialogAlive by remember { mutableStateOf(visible) }
    var animateContentIn by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            keepDialogAlive = true
            animateContentIn = true
        } else if (keepDialogAlive) {
            animateContentIn = false
            delay(KlickMotion.SurfaceEnterDurationMillis.toLong())
            keepDialogAlive = false
        }
    }

    if (!keepDialogAlive) return

    var dragOffsetY by remember(visible) { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (animateContentIn) KlickTheme.colors.scrim else Color.Transparent)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = dismissOnScrimClick,
                    onClick = onDismissRequest,
                )
                .navigationBarsPadding()
                .padding(KlickTheme.spacing.pageMargin),
            contentAlignment = Alignment.BottomCenter,
        ) {
            AnimatedVisibility(
                visible = animateContentIn,
                enter = fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) +
                    slideInVertically(animationSpec = KlickMotion.surfaceEnterSpec()) { it / 2 },
                exit = fadeOut(animationSpec = KlickMotion.pressSpec()) +
                    slideOutVertically(animationSpec = KlickMotion.pressSpec()) { it / 2 },
            ) {
                KlickModalBottomSheetContent(
                    title = title,
                    subtitle = subtitle,
                    onCloseClick = if (showCloseButton) onDismissRequest else null,
                    footer = footer,
                    modifier = modifier
                        .widthIn(max = 440.dp)
                        .fillMaxWidth()
                        .graphicsLayer { translationY = dragOffsetY }
                        .pointerInput(onDismissRequest) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    if (dragOffsetY > 96.dp.toPx()) {
                                        onDismissRequest()
                                    } else {
                                        dragOffsetY = 0f
                                    }
                                },
                                onDragCancel = { dragOffsetY = 0f },
                                onVerticalDrag = { _, dragAmount ->
                                    dragOffsetY = (dragOffsetY + dragAmount).coerceAtLeast(0f)
                                },
                            )
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    content = content,
                )
            }
        }
    }
}

@Composable
fun KlickModalBottomSheetContent(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    onCloseClick: (() -> Unit)? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    Column(
        modifier = modifier
            .klickSurface(
                shape = KlickTheme.shapes.medium,
                backgroundColor = colors.surface,
                borderColor = colors.outline,
            )
            .padding(spacing.gutterLg),
    ) {
        if (title != null || onCloseClick != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (title != null) {
                        KlickText(
                            text = title,
                            style = KlickTextStyle.HeadlineMedium,
                            color = colors.onSurface,
                        )
                    }
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(spacing.gutterXs))
                        KlickText(
                            text = subtitle,
                            style = KlickTextStyle.LabelSmall,
                            muted = true,
                        )
                    }
                }
                if (onCloseClick != null) {
                    KlickIconButton(
                        icon = KlickIcons.Close,
                        contentDescription = "关闭",
                        onClick = onCloseClick,
                        size = 32.dp,
                        iconSize = 18.dp,
                        backgroundColor = colors.canvas,
                    )
                }
            }
            Spacer(modifier = Modifier.height(spacing.gutterMd))
        }

        content()

        if (footer != null) {
            Spacer(modifier = Modifier.height(spacing.gutterLg))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                content = footer,
            )
        }
    }
}

@Composable
fun KlickDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    dismissText: String? = "取消",
    isDestructive: Boolean = false,
    showCloseButton: Boolean = !isDestructive,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(KlickTheme.colors.scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                )
                .padding(KlickTheme.spacing.pageMargin),
            contentAlignment = Alignment.Center,
        ) {
            KlickDialogContent(
                title = title,
                subtitle = subtitle,
                confirmText = confirmText,
                onConfirm = onConfirm,
                onDismiss = onDismissRequest,
                dismissText = dismissText,
                isDestructive = isDestructive,
                showCloseButton = showCloseButton,
                modifier = modifier
                    .widthIn(max = 384.dp)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                content = content,
            )
        }
    }
}

@Composable
fun KlickDialogContent(
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    dismissText: String? = "取消",
    isDestructive: Boolean = false,
    showCloseButton: Boolean = !isDestructive,
    content: @Composable ColumnScope.() -> Unit,
) {
    KlickModalBottomSheetContent(
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        onCloseClick = if (showCloseButton) onDismiss else null,
        footer = {
            if (!dismissText.isNullOrEmpty()) {
                KlickButton(
                    text = dismissText,
                    onClick = onDismiss,
                    variant = KlickButtonVariant.Surface,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            KlickButton(
                text = confirmText,
                onClick = onConfirm,
                variant = if (isDestructive) KlickButtonVariant.Destructive else KlickButtonVariant.Accent,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            )
        },
        content = content,
    )
}

@Preview(name = "KlickModalBottomSheet Light", showBackground = true)
@Composable
private fun KlickModalBottomSheetLightPreview() {
    KlickModalPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickModalBottomSheet Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickModalBottomSheetDarkPreview() {
    KlickModalPreviewContent(darkTheme = true)
}

@Composable
private fun KlickModalPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val colors = KlickTheme.colors
        val spacing = KlickTheme.spacing
        Column(
            modifier = Modifier
                .background(colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickModalBottomSheetContent(
                title = "最近使用",
                onCloseClick = {},
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    KlickToolCard(
                        title = "计算器",
                        icon = KlickIcons.Calculate,
                        iconContainerColor = colors.accentYellow,
                        iconContentColor = colors.onAccent,
                        badgeSize = 36.dp,
                        iconSize = 20.dp,
                        contentPadding = PaddingValues(spacing.gutterSm),
                        titleStyle = KlickTextStyle.LabelSmall,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                    KlickToolCard(
                        title = "图片压缩",
                        icon = KlickIcons.Compress,
                        iconContainerColor = colors.accentCoral,
                        badgeSize = 36.dp,
                        iconSize = 20.dp,
                        contentPadding = PaddingValues(spacing.gutterSm),
                        titleStyle = KlickTextStyle.LabelSmall,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                    KlickToolCard(
                        title = "水平仪",
                        icon = KlickIcons.Straighten,
                        iconContainerColor = colors.accentBlue,
                        badgeSize = 36.dp,
                        iconSize = 20.dp,
                        contentPadding = PaddingValues(spacing.gutterSm),
                        titleStyle = KlickTextStyle.LabelSmall,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            KlickDialogContent(
                title = "清空最近使用记录？",
                confirmText = "确认清空",
                dismissText = "保留",
                isDestructive = true,
                onConfirm = {},
                onDismiss = {},
            ) {
                KlickText(
                    text = "清空后将无法恢复历史工具快捷入口。",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
        }
    }
}
