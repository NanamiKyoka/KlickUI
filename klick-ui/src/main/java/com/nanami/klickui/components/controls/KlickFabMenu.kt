package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.klickHardShadowOverflow
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.delay

@Immutable
data class KlickFabMenuItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val contentDescription: String? = null,
    val accent: KlickAccent? = null,
    val enabled: Boolean = true,
    val dismissOnClick: Boolean = true,
)

internal fun resolveKlickFabMenuEffectiveExpanded(
    expanded: Boolean,
    enabled: Boolean,
    itemCount: Int,
): Boolean = expanded && enabled && itemCount > 0

internal fun resolveKlickFabMenuOpensUpward(fabAlignment: Alignment): Boolean =
    fabAlignment != Alignment.TopStart &&
        fabAlignment != Alignment.TopCenter &&
        fabAlignment != Alignment.TopEnd

internal fun resolveKlickFabMenuHorizontalAlignment(fabAlignment: Alignment): Alignment.Horizontal =
    when (fabAlignment) {
        Alignment.TopStart, Alignment.CenterStart, Alignment.BottomStart -> Alignment.Start
        Alignment.TopCenter, Alignment.Center, Alignment.BottomCenter -> Alignment.CenterHorizontally
        else -> Alignment.End
    }

internal fun resolveKlickFabMenuIconRotation(
    expanded: Boolean,
    hasDistinctCloseIcon: Boolean,
    rotationDegrees: Float = 45f,
): Float = if (expanded && !hasDistinctCloseIcon) rotationDegrees else 0f

internal fun calculateKlickFabMenuItemDelayMillis(
    index: Int,
    itemCount: Int,
    expanding: Boolean,
    opensUpward: Boolean = true,
    staggerStepMillis: Int = 28,
    maxTotalStaggerMillis: Int = 140,
): Int {
    if (itemCount <= 1 || index !in 0 until itemCount) return 0
    val safeStep = staggerStepMillis.coerceAtLeast(0)
    val safeMaxTotal = maxTotalStaggerMillis.coerceAtLeast(0)
    if (safeStep == 0 || safeMaxTotal == 0) return 0
    val distanceFromFab = if (opensUpward) (itemCount - 1 - index) else index
    val order = if (expanding) distanceFromFab else (itemCount - 1 - distanceFromFab)
    val effectiveStep = minOf(safeStep, safeMaxTotal / (itemCount - 1))
    return (order * effectiveStep).coerceIn(0, safeMaxTotal)
}

internal fun calculateKlickFabMenuExitDurationMillis(
    itemCount: Int,
    baseExitDurationMillis: Int = KlickMotion.ModalExitDurationMillis,
    exitStaggerStepMillis: Int = 14,
    maxTotalExitStaggerMillis: Int = 70,
): Int {
    val safeBase = baseExitDurationMillis.coerceAtLeast(0)
    if (itemCount <= 1) return safeBase
    val maxDelay = calculateKlickFabMenuItemDelayMillis(
        index = itemCount - 1,
        itemCount = itemCount,
        expanding = false,
        opensUpward = true,
        staggerStepMillis = exitStaggerStepMillis,
        maxTotalStaggerMillis = maxTotalExitStaggerMillis,
    )
    return safeBase + maxDelay
}

internal fun resolveKlickFabMenuSafeContentPadding(
    contentPadding: PaddingValues,
    shadowOffset: Dp,
    layoutDirection: LayoutDirection,
): PaddingValues {
    val safeShadow = shadowOffset.coerceAtLeast(0.dp)
    val start = contentPadding.calculateStartPadding(layoutDirection)
    val end = contentPadding.calculateEndPadding(layoutDirection)
    val top = contentPadding.calculateTopPadding()
    val bottom = contentPadding.calculateBottomPadding()
    return PaddingValues(
        start = if (layoutDirection == LayoutDirection.Rtl) maxOf(start, safeShadow) else start,
        top = top,
        end = maxOf(end, safeShadow),
        bottom = maxOf(bottom, safeShadow),
    )
}

@Composable
private fun KlickFabMenuSafeBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = enabled, onBack = onBack)
    }
}

@Composable
fun KlickFabMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    items: List<KlickFabMenuItem>,
    modifier: Modifier = Modifier,
    fabIcon: ImageVector = KlickIcons.Add,
    closeIcon: ImageVector? = null,
    fabText: String? = null,
    fabContentDescription: String? = null,
    closeContentDescription: String? = null,
    fabAccent: KlickAccent = KlickAccent.Primary,
    expandedFabAccent: KlickAccent? = null,
    itemAccent: KlickAccent? = null,
    fabSize: Dp = 56.dp,
    fabShape: Shape = KlickTheme.shapes.large,
    itemShape: Shape = CircleShape,
    fabAlignment: Alignment = Alignment.BottomEnd,
    contentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.pageMargin),
    windowInsets: WindowInsets = WindowInsets(0),
    scrimEnabled: Boolean = true,
    dismissOnScrimClick: Boolean = true,
    dismissOnBackPress: Boolean = true,
    enabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val layoutDirection = LocalLayoutDirection.current

    val effectiveExpanded = resolveKlickFabMenuEffectiveExpanded(
        expanded = expanded,
        enabled = enabled,
        itemCount = items.size,
    )
    val opensUpward = resolveKlickFabMenuOpensUpward(fabAlignment)
    val columnHorizontalAlignment = resolveKlickFabMenuHorizontalAlignment(fabAlignment)
    val safePadding = resolveKlickFabMenuSafeContentPadding(
        contentPadding = contentPadding,
        shadowOffset = elevation.shadowOffset,
        layoutDirection = layoutDirection,
    )

    var shouldComposeMenu by remember { mutableStateOf(effectiveExpanded) }
    var animatingExpanded by remember { mutableStateOf(effectiveExpanded) }

    LaunchedEffect(effectiveExpanded, items.size) {
        if (effectiveExpanded) {
            shouldComposeMenu = true
            withFrameNanos { }
            animatingExpanded = true
        } else if (shouldComposeMenu) {
            animatingExpanded = false
            val exitDuration = calculateKlickFabMenuExitDurationMillis(items.size)
            delay(exitDuration.toLong())
            shouldComposeMenu = false
        }
    }

    KlickFabMenuSafeBackHandler(
        enabled = dismissOnBackPress && effectiveExpanded,
        onBack = { onExpandedChange(false) },
    )

    val scrimAlpha by animateFloatAsState(
        targetValue = if (animatingExpanded && scrimEnabled) 1f else 0f,
        animationSpec = if (animatingExpanded) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickFabMenuScrimAlpha",
    )

    val openDescription = fabContentDescription
        ?: fabText?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.klick_fab_menu_open)
    val closeDescription = closeContentDescription ?: stringResource(R.string.klick_fab_menu_close)
    val expandedStateText = stringResource(R.string.klick_fab_menu_expanded)
    val collapsedStateText = stringResource(R.string.klick_fab_menu_collapsed)
    val menuPaneTitle = stringResource(R.string.klick_fab_menu_pane)

    Box(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent { keyEvent ->
                if (dismissOnBackPress &&
                    effectiveExpanded &&
                    keyEvent.type == KeyEventType.KeyDown &&
                    keyEvent.key == Key.Escape
                ) {
                    onExpandedChange(false)
                    true
                } else {
                    false
                }
            },
    ) {
        if (shouldComposeMenu && scrimEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.scrim.copy(alpha = colors.scrim.alpha * scrimAlpha))
                    .pointerInput(dismissOnScrimClick) {
                        detectTapGestures(
                            onTap = {
                                if (dismissOnScrimClick) {
                                    onExpandedChange(false)
                                }
                            },
                        )
                    }
                    .then(
                        if (dismissOnScrimClick) {
                            Modifier.semantics {
                                contentDescription = closeDescription
                                onClick(label = closeDescription) {
                                    onExpandedChange(false)
                                    true
                                }
                            }
                        } else {
                            Modifier
                        },
                    ),
            )
        }

        Column(
            modifier = Modifier
                .align(fabAlignment)
                .windowInsetsPadding(windowInsets)
                .padding(safePadding)
                .semantics {
                    isTraversalGroup = true
                    if (effectiveExpanded) {
                        paneTitle = menuPaneTitle
                        customActions = listOf(
                            CustomAccessibilityAction(label = closeDescription) {
                                onExpandedChange(false)
                                true
                            },
                        )
                    }
                },
            horizontalAlignment = columnHorizontalAlignment,
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            val menuItemsBlock: @Composable () -> Unit = {
                if (shouldComposeMenu && items.isNotEmpty()) {
                    Column(
                        horizontalAlignment = columnHorizontalAlignment,
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        items.forEachIndexed { index, item ->
                            KlickFabMenuItemRow(
                                item = item,
                                index = index,
                                itemCount = items.size,
                                animatingExpanded = animatingExpanded,
                                opensUpward = opensUpward,
                                defaultItemAccent = itemAccent,
                                shape = itemShape,
                                onDismissRequest = { onExpandedChange(false) },
                            )
                        }
                    }
                }
            }

            val toggleFabBlock: @Composable () -> Unit = {
                KlickFabMenuToggleButton(
                    expanded = effectiveExpanded,
                    enabled = enabled,
                    canExpand = items.isNotEmpty(),
                    fabIcon = fabIcon,
                    closeIcon = closeIcon,
                    fabText = fabText,
                    openDescription = openDescription,
                    closeDescription = closeDescription,
                    expandedStateText = expandedStateText,
                    collapsedStateText = collapsedStateText,
                    fabAccent = fabAccent,
                    expandedFabAccent = expandedFabAccent,
                    fabSize = fabSize,
                    fabShape = fabShape,
                    onClick = {
                        if (items.isNotEmpty()) {
                            onExpandedChange(!effectiveExpanded)
                        }
                    },
                )
            }

            if (opensUpward) {
                menuItemsBlock()
                toggleFabBlock()
            } else {
                toggleFabBlock()
                menuItemsBlock()
            }
        }
    }
}

@Composable
private fun KlickFabMenuItemRow(
    item: KlickFabMenuItem,
    index: Int,
    itemCount: Int,
    animatingExpanded: Boolean,
    opensUpward: Boolean,
    defaultItemAccent: KlickAccent?,
    shape: Shape,
    onDismissRequest: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation

    val delayMillis = calculateKlickFabMenuItemDelayMillis(
        index = index,
        itemCount = itemCount,
        expanding = animatingExpanded,
        opensUpward = opensUpward,
        staggerStepMillis = if (animatingExpanded) 28 else 14,
        maxTotalStaggerMillis = if (animatingExpanded) 140 else 70,
    )
    val durationMillis = if (animatingExpanded) {
        KlickMotion.ModalEnterDurationMillis
    } else {
        KlickMotion.ModalExitDurationMillis
    }
    val easing = if (animatingExpanded) {
        KlickMotion.SnappyBrakeEasing
    } else {
        KlickMotion.StandardEasing
    }

    val itemAlpha by animateFloatAsState(
        targetValue = if (animatingExpanded) 1f else 0f,
        animationSpec = tween(
            durationMillis = durationMillis,
            delayMillis = delayMillis,
            easing = easing,
        ),
        label = "klickFabMenuItemAlpha_$index",
    )
    val itemScale by animateFloatAsState(
        targetValue = if (animatingExpanded) 1f else 0.92f,
        animationSpec = tween(
            durationMillis = durationMillis,
            delayMillis = delayMillis,
            easing = easing,
        ),
        label = "klickFabMenuItemScale_$index",
    )
    val closedOffsetY = if (opensUpward) 14.dp else (-14).dp
    val itemOffsetY by animateDpAsState(
        targetValue = if (animatingExpanded) 0.dp else closedOffsetY,
        animationSpec = tween(
            durationMillis = durationMillis,
            delayMillis = delayMillis,
            easing = easing,
        ),
        label = "klickFabMenuItemOffsetY_$index",
    )

    val resolvedAccent = item.accent ?: defaultItemAccent
    val containerColor = when {
        !item.enabled -> colors.disabledContainer
        resolvedAccent != null -> resolvedAccent.resolve(colors)
        else -> colors.surfaceElevated
    }
    val contentColor = if (item.enabled) {
        colors.contentColorFor(containerColor)
    } else {
        colors.onSurfaceDisabled
    }
    val borderColor = if (item.enabled) {
        colors.borderColorFor(containerColor)
    } else {
        colors.outlineDisabled
    }

    Box(
        modifier = Modifier
            .klickHardShadowOverflow(elevation.shadowOffset)
            .graphicsLayer {
                alpha = itemAlpha
                scaleX = itemScale
                scaleY = itemScale
                translationY = itemOffsetY.toPx()
            }
            .absolutePadding(
                right = elevation.shadowOffset,
                bottom = elevation.shadowOffset,
            ),
    ) {
        KlickSurface(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .then(
                    if (!item.contentDescription.isNullOrBlank()) {
                        Modifier.semantics {
                            contentDescription = item.contentDescription
                        }
                    } else {
                        Modifier
                    },
                ),
            shape = shape,
            backgroundColor = containerColor,
            contentColor = contentColor,
            borderColor = borderColor,
            shadowEnabled = item.enabled,
            enabled = item.enabled,
            onClick = {
                if (!animatingExpanded) return@KlickSurface
                item.onClick()
                if (item.dismissOnClick) {
                    onDismissRequest()
                }
            },
            role = Role.Button,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                KlickIcon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp),
                )
                KlickText(
                    text = item.label,
                    style = KlickTextStyle.LabelLarge,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun KlickFabMenuToggleButton(
    expanded: Boolean,
    enabled: Boolean,
    canExpand: Boolean,
    fabIcon: ImageVector,
    closeIcon: ImageVector?,
    fabText: String?,
    openDescription: String,
    closeDescription: String,
    expandedStateText: String,
    collapsedStateText: String,
    fabAccent: KlickAccent,
    expandedFabAccent: KlickAccent?,
    fabSize: Dp,
    fabShape: Shape,
    onClick: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val interactive = enabled && canExpand
    val hasLabel = !fabText.isNullOrBlank()
    val showLabel = hasLabel && !expanded

    val targetContainer = when {
        !enabled -> colors.disabledContainer
        expanded && expandedFabAccent != null -> expandedFabAccent.resolve(colors)
        expanded -> colors.surfaceElevated
        else -> fabAccent.resolve(colors)
    }
    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickFabMenuToggleBg",
    )
    val contentColor = if (enabled) {
        colors.contentColorFor(targetContainer)
    } else {
        colors.onSurfaceDisabled
    }
    val borderColor = if (enabled) {
        colors.borderColorFor(targetContainer)
    } else {
        colors.outlineDisabled
    }

    val iconRotation by animateFloatAsState(
        targetValue = resolveKlickFabMenuIconRotation(
            expanded = expanded,
            hasDistinctCloseIcon = closeIcon != null,
        ),
        animationSpec = if (expanded) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickFabMenuIconRotation",
    )

    val horizontalPadding by animateDpAsState(
        targetValue = if (showLabel) 18.dp else 0.dp,
        animationSpec = KlickMotion.navPillSlideSpec(),
        label = "klickFabMenuTogglePadding",
    )

    val resolvedContentDescription = if (expanded) closeDescription else openDescription
    val resolvedStateDescription = if (expanded) expandedStateText else collapsedStateText
    val resolvedShape = if (hasLabel && showLabel) CircleShape else fabShape

    KlickSurface(
        modifier = Modifier
            .then(
                if (hasLabel) {
                    Modifier
                        .defaultMinSize(minWidth = fabSize)
                        .height(fabSize)
                } else {
                    Modifier.size(fabSize)
                },
            )
            .semantics {
                contentDescription = resolvedContentDescription
                stateDescription = resolvedStateDescription
            },
        shape = resolvedShape,
        backgroundColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
        shadowEnabled = interactive,
        enabled = interactive,
        onClick = onClick,
        role = Role.Button,
        interactionSource = interactionSource,
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (closeIcon != null) {
                AnimatedContent(
                    targetState = expanded,
                    transitionSpec = {
                        fadeIn(animationSpec = KlickMotion.stateSwitchSpec()) togetherWith
                            fadeOut(animationSpec = KlickMotion.stateSwitchSpec())
                    },
                    label = "klickFabMenuIconSwap",
                ) { isExpanded ->
                    KlickIcon(
                        imageVector = if (isExpanded) closeIcon else fabIcon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
            } else {
                KlickIcon(
                    imageVector = fabIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            rotationZ = iconRotation
                        },
                )
            }
            if (hasLabel) {
                AnimatedVisibility(
                    visible = showLabel,
                    enter = fadeIn(animationSpec = KlickMotion.stateSwitchSpec()) +
                        expandHorizontally(
                            animationSpec = KlickMotion.navPillSlideSpec(),
                            expandFrom = Alignment.Start,
                        ),
                    exit = fadeOut(animationSpec = KlickMotion.stateSwitchSpec()) +
                        shrinkHorizontally(
                            animationSpec = KlickMotion.navPillSlideSpec(),
                            shrinkTowards = Alignment.Start,
                        ),
                    label = "klickFabMenuExtendedLabel",
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(modifier = Modifier.width(spacing.gutterSm))
                        KlickText(
                            text = fabText.orEmpty(),
                            style = KlickTextStyle.LabelLarge,
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "KlickFabMenu Light", showBackground = true)
@Composable
private fun KlickFabMenuLightPreview() {
    KlickFabMenuPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickFabMenu Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickFabMenuDarkPreview() {
    KlickFabMenuPreviewContent(darkTheme = true)
}

@Composable
private fun KlickFabMenuPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(KlickTheme.colors.canvas),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                ) {
                    KlickText(text = "工作区任务列表", style = KlickTextStyle.TitleMedium)
                }
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                ) {
                    KlickText(text = "点击右下角 FAB 展开机械错峰菜单", style = KlickTextStyle.BodyMedium, muted = true)
                }
            }
            KlickFabMenu(
                expanded = true,
                onExpandedChange = {},
                items = listOf(
                    KlickFabMenuItem(
                        label = "导入文件",
                        icon = KlickIcons.UploadFile,
                        accent = KlickAccent.Blue,
                        onClick = {},
                    ),
                    KlickFabMenuItem(
                        label = "扫描二维码",
                        icon = KlickIcons.QrCodeScanner,
                        accent = KlickAccent.Mint,
                        onClick = {},
                    ),
                    KlickFabMenuItem(
                        label = "新建预设",
                        icon = KlickIcons.Edit,
                        onClick = {},
                    ),
                ),
                fabAccent = KlickAccent.Yellow,
            )
        }
    }
}
