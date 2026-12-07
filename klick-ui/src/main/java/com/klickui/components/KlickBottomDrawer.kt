package com.klickui.components

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.klickui.R
import com.klickui.icons.KlickIcons
import com.klickui.theme.KlickMotion
import com.klickui.theme.KlickTheme
import kotlinx.coroutines.launch

@Composable
fun KlickBottomDrawer(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    showCloseButton: Boolean = true,
    closeDescription: String? = null,
    dismissOnClickOutside: Boolean = true,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    KlickAnimatedModalHost(
        visible = visible,
        onDismissRequest = onDismissRequest,
        dismissOnClickOutside = dismissOnClickOutside,
        contentAlignment = Alignment.BottomCenter,
    ) { animatingVisible ->
        val density = LocalDensity.current
        val coroutineScope = rememberCoroutineScope()
        val currentOnDismiss by rememberUpdatedState(onDismissRequest)
        val dismissThresholdPx = with(density) { 96.dp.toPx() }
        val fallbackHiddenOffsetPx = with(density) { 420.dp.toPx() }
        var drawerHeightPx by remember(visible) { mutableIntStateOf(0) }
        val hiddenOffsetPx = if (drawerHeightPx > 0) drawerHeightPx.toFloat() else fallbackHiddenOffsetPx
        val dragOffsetAnimatable = remember(visible) { Animatable(0f) }

        val slideOffsetPx by animateFloatAsState(
            targetValue = if (animatingVisible) 0f else hiddenOffsetPx,
            animationSpec = if (animatingVisible) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
            label = "klickDrawerSlide",
        )

        fun settleDrag() {
            if (dragOffsetAnimatable.value >= dismissThresholdPx) {
                currentOnDismiss()
            } else {
                coroutineScope.launch {
                    dragOffsetAnimatable.animateTo(0f, animationSpec = KlickMotion.modalEnterSpec())
                }
            }
        }

        val nestedScrollConnection = remember(dismissThresholdPx) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    val deltaY = available.y
                    if (deltaY < 0f && dragOffsetAnimatable.value > 0f && source == NestedScrollSource.UserInput) {
                        val next = (dragOffsetAnimatable.value + deltaY).coerceAtLeast(0f)
                        val consumed = next - dragOffsetAnimatable.value
                        coroutineScope.launch { dragOffsetAnimatable.snapTo(next) }
                        return Offset(0f, consumed)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    val deltaY = available.y
                    if (deltaY > 0f && source == NestedScrollSource.UserInput) {
                        val next = (dragOffsetAnimatable.value + deltaY).coerceAtLeast(0f)
                        val used = next - dragOffsetAnimatable.value
                        coroutineScope.launch { dragOffsetAnimatable.snapTo(next) }
                        return Offset(0f, used)
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    if (dragOffsetAnimatable.value > 0f) {
                        if (dragOffsetAnimatable.value >= dismissThresholdPx || available.y > 1200f) {
                            currentOnDismiss()
                        } else {
                            dragOffsetAnimatable.animateTo(0f, animationSpec = KlickMotion.modalEnterSpec())
                        }
                        return available
                    }
                    return Velocity.Zero
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    if (dragOffsetAnimatable.value > 0f) {
                        settleDrag()
                    }
                    return Velocity.Zero
                }
            }
        }

        val headerDragModifier = Modifier.pointerInput(dismissThresholdPx) {
            detectVerticalDragGestures(
                onDragEnd = { settleDrag() },
                onDragCancel = {
                    coroutineScope.launch {
                        dragOffsetAnimatable.animateTo(0f, animationSpec = KlickMotion.modalEnterSpec())
                    }
                },
                onVerticalDrag = { _, dragAmount ->
                    val next = (dragOffsetAnimatable.value + dragAmount).coerceAtLeast(0f)
                    coroutineScope.launch { dragOffsetAnimatable.snapTo(next) }
                },
            )
        }

        Box(
            modifier = Modifier
                .statusBarsPadding()
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .onSizeChanged { drawerHeightPx = it.height }
                .graphicsLayer {
                    translationY = slideOffsetPx + dragOffsetAnimatable.value
                }
                .nestedScroll(nestedScrollConnection)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            KlickBottomDrawerContentInternal(
                title = title,
                subtitle = subtitle,
                showCloseButton = showCloseButton,
                closeDescription = closeDescription,
                onDismissRequest = onDismissRequest,
                footer = footer,
                headerDragModifier = headerDragModifier,
                modifier = modifier
                    .navigationBarsPadding()
                    .imePadding(),
                content = content,
            )
        }
    }
}

@Composable
fun KlickBottomDrawerContent(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    showCloseButton: Boolean = true,
    closeDescription: String? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    KlickBottomDrawerContentInternal(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        showCloseButton = showCloseButton,
        closeDescription = closeDescription,
        footer = footer,
        headerDragModifier = Modifier,
        content = content,
    )
}

@Composable
private fun KlickBottomDrawerContentInternal(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    showCloseButton: Boolean = true,
    closeDescription: String? = null,
    footer: (@Composable () -> Unit)? = null,
    headerDragModifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedCloseDescription = closeDescription ?: stringResource(R.string.klick_close_drawer)
    val drawerShape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp,
    )

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = drawerShape,
        backgroundColor = colors.surface,
        borderColor = colors.outline,
        shadowEnabled = false,
        contentPadding = PaddingValues(
            start = spacing.gutterLg,
            end = spacing.gutterLg,
            top = spacing.gutterMd,
            bottom = spacing.gutterLg,
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(headerDragModifier),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 40.dp, height = 4.dp)
                        .background(color = colors.outline, shape = CircleShape)
                        .clip(CircleShape),
                )
                Spacer(modifier = Modifier.height(spacing.gutterMd))

                if (!title.isNullOrBlank() || showCloseButton) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        if (!title.isNullOrBlank()) {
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
                                contentDescription = resolvedCloseDescription,
                                size = 32.dp,
                                iconSize = 18.dp,
                                backgroundColor = colors.canvas,
                                onClick = onDismissRequest,
                            )
                        }
                    }
                }

                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(spacing.gutterXs))
                    KlickText(
                        text = subtitle,
                        style = KlickTextStyle.LabelSmall,
                        muted = true,
                    )
                }

                Spacer(modifier = Modifier.height(spacing.gutterMd))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                content = content,
            )

            if (footer != null) {
                Spacer(modifier = Modifier.height(spacing.gutterLg))
                footer()
            }
        }
    }
}

@Preview(name = "KlickBottomDrawer Light", showBackground = true)
@Composable
private fun KlickBottomDrawerLightPreview() {
    KlickBottomDrawerPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickBottomDrawer Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickBottomDrawerDarkPreview() {
    KlickBottomDrawerPreviewContent(darkTheme = true)
}

@Composable
private fun KlickBottomDrawerPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(top = 16.dp),
        ) {
            KlickBottomDrawerContent(
                title = "快捷抽屉面板",
                subtitle = "顶部 1.5.dp 描边与硬朗拖拽指示条",
                onDismissRequest = {},
                footer = {
                    KlickButton(
                        text = "完成",
                        variant = KlickButtonVariant.Primary,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {},
                    )
                },
            ) {
                KlickText(
                    text = "支持向下拖拽超过 96dp 关闭，入场 200ms / 退场 150ms。",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
        }
    }
}
