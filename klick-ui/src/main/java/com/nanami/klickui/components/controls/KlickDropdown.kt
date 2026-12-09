package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.delay

internal data class KlickDropdownWidthSpec(
    val minWidth: Dp,
    val maxWidth: Dp,
    val matchTriggerExactly: Boolean,
)

internal fun resolveKlickDropdownWidthSpec(
    compact: Boolean,
    triggerWidth: Dp,
    availableWidth: Dp,
    compactMinFloor: Dp = 96.dp,
): KlickDropdownWidthSpec {
    val boundedAvailable = availableWidth.coerceAtLeast(compactMinFloor)
    return if (!compact && triggerWidth > 0.dp) {
        val exactWidth = triggerWidth.coerceAtMost(boundedAvailable)
        KlickDropdownWidthSpec(
            minWidth = exactWidth,
            maxWidth = exactWidth,
            matchTriggerExactly = true,
        )
    } else {
        val minWidth = triggerWidth.coerceAtLeast(compactMinFloor).coerceAtMost(boundedAvailable)
        KlickDropdownWidthSpec(
            minWidth = minWidth,
            maxWidth = boundedAvailable,
            matchTriggerExactly = false,
        )
    }
}

internal fun resolveKlickDropdownPopupOffsetX(
    layoutDirection: LayoutDirection,
    shadowOffsetPx: Int,
): Int {
    val safeShadowPx = shadowOffsetPx.coerceAtLeast(0)
    return if (layoutDirection == LayoutDirection.Rtl) -safeShadowPx else 0
}

@Composable
fun <T> KlickDropdown(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionLabel: (T) -> String = { it.toString() },
    label: String? = null,
    placeholder: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    compact: Boolean = false,
    enabled: Boolean = true,
    expanded: Boolean? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val resolvedPlaceholder = placeholder ?: stringResource(R.string.klick_select_placeholder)

    var internalExpanded by remember { mutableStateOf(false) }
    val isExpanded = expanded ?: internalExpanded
    fun setExpanded(value: Boolean) {
        if (onExpandedChange != null) {
            onExpandedChange(value)
        } else {
            internalExpanded = value
        }
    }

    var shouldShowPopup by remember { mutableStateOf(isExpanded) }
    var animatingOpen by remember { mutableStateOf(false) }
    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            shouldShowPopup = true
            withFrameNanos { }
            animatingOpen = true
        } else if (shouldShowPopup) {
            animatingOpen = false
            delay(KlickMotion.ModalExitDurationMillis.toLong())
            shouldShowPopup = false
        }
    }

    var triggerWidthPx by remember { mutableIntStateOf(0) }
    var triggerHeightPx by remember { mutableIntStateOf(0) }

    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(
            durationMillis = KlickMotion.ModalExitDurationMillis,
            easing = KlickMotion.StandardEasing,
        ),
        label = "klickDropdownArrow",
    )
    val triggerBorderColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.outlineDisabled
            isExpanded -> colors.outlineFocus
            else -> colors.outline
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickDropdownBorder",
    )

    val triggerShape = if (compact) KlickTheme.shapes.small else KlickTheme.shapes.medium
    val triggerPadding = if (compact) {
        PaddingValues(horizontal = 10.dp, vertical = 7.dp)
    } else {
        PaddingValues(horizontal = 14.dp, vertical = 11.dp)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
    ) {
        if (!label.isNullOrBlank()) {
            KlickText(
                text = label,
                style = KlickTextStyle.LabelMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Box {
            KlickSurface(
                modifier = Modifier
                    .then(if (compact) Modifier else Modifier.fillMaxWidth())
                    .onSizeChanged { size ->
                        triggerWidthPx = size.width
                        triggerHeightPx = size.height
                    },
                shape = triggerShape,
                backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
                contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                borderColor = triggerBorderColor,
                shadowEnabled = enabled,
                pressed = isExpanded && enabled,
                pressTranslation = if (compact) 1.dp else elevation.pressTranslation,
                enabled = enabled,
                onClick = { setExpanded(!isExpanded) },
                role = Role.DropdownList,
                contentPadding = triggerPadding,
            ) {
                Row(
                    modifier = if (compact) Modifier else Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val selectedText = if (options.contains(selectedOption)) {
                        optionLabel(selectedOption)
                    } else {
                        resolvedPlaceholder
                    }
                    KlickText(
                        text = selectedText,
                        style = if (compact) KlickTextStyle.LabelMedium else KlickTextStyle.BodyMedium,
                        color = if (!enabled) colors.onSurfaceDisabled else colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (compact) Modifier else Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(if (compact) spacing.gutterXs else spacing.gutterSm))
                    KlickIcon(
                        imageVector = KlickIcons.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = arrowRotation },
                    )
                }
            }

            if (shouldShowPopup && options.isNotEmpty()) {
                val verticalGapPx = with(density) { 6.dp.roundToPx() }
                val menuScale by animateFloatAsState(
                    targetValue = if (animatingOpen) 1f else 0.96f,
                    animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
                    label = "klickDropdownScale",
                )
                val menuAlpha by animateFloatAsState(
                    targetValue = if (animatingOpen) 1f else 0f,
                    animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
                    label = "klickDropdownAlpha",
                )
                val menuOffsetY by animateDpAsState(
                    targetValue = if (animatingOpen) 0.dp else (-6).dp,
                    animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
                    label = "klickDropdownOffsetY",
                )
                val containerWidthPx = LocalWindowInfo.current.containerSize.width
                val windowWidthDp = with(density) {
                    if (containerWidthPx > 0) containerWidthPx.toDp() else 360.dp
                }
                val triggerWidthDp = with(density) { triggerWidthPx.toDp() }
                val availableWidth = if (compact) {
                    (windowWidthDp - spacing.pageMargin * 2 - elevation.shadowOffset).coerceAtLeast(160.dp)
                } else {
                    (windowWidthDp - elevation.shadowOffset).coerceAtLeast(160.dp)
                }
                val widthSpec = resolveKlickDropdownWidthSpec(
                    compact = compact,
                    triggerWidth = triggerWidthDp,
                    availableWidth = availableWidth,
                )
                val shadowOffsetPx = with(density) { elevation.shadowOffset.roundToPx() }
                val popupOffsetX = resolveKlickDropdownPopupOffsetX(
                    layoutDirection = layoutDirection,
                    shadowOffsetPx = shadowOffsetPx,
                )

                Popup(
                    alignment = Alignment.TopStart,
                    offset = IntOffset(popupOffsetX, triggerHeightPx + verticalGapPx),
                    onDismissRequest = { setExpanded(false) },
                    properties = PopupProperties(focusable = true),
                ) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                val bodyWidth = (size.width - elevation.shadowOffset.toPx()).coerceAtLeast(0f)
                                val pivotX = if (size.width > 0f) (bodyWidth * 0.5f) / size.width else 0.5f
                                transformOrigin = TransformOrigin(pivotX, 0f)
                                scaleX = menuScale
                                scaleY = menuScale
                                alpha = menuAlpha
                                translationY = menuOffsetY.toPx()
                            }
                            .absolutePadding(
                                right = elevation.shadowOffset,
                                bottom = elevation.shadowOffset,
                            ),
                    ) {
                        KlickSurface(
                            modifier = if (widthSpec.matchTriggerExactly) {
                                Modifier.width(widthSpec.minWidth)
                            } else {
                                Modifier
                            },
                            shape = KlickTheme.shapes.medium,
                            backgroundColor = colors.surfaceElevated,
                            borderColor = colors.outline,
                            shadowEnabled = true,
                        ) {
                            Column(
                                modifier = if (widthSpec.matchTriggerExactly) {
                                    Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 280.dp)
                                        .verticalScroll(rememberScrollState())
                                } else {
                                    Modifier
                                        .widthIn(min = widthSpec.minWidth, max = widthSpec.maxWidth)
                                        .width(IntrinsicSize.Max)
                                        .heightIn(max = 280.dp)
                                        .verticalScroll(rememberScrollState())
                                },
                            ) {
                                options.forEachIndexed { index, option ->
                                    val isSelected = option == selectedOption
                                    val accentColor = accent.resolve(colors)
                                    val rowBackground by animateColorAsState(
                                        targetValue = if (isSelected) accentColor else colors.surfaceElevated,
                                        animationSpec = KlickMotion.stateSwitchSpec(),
                                        label = "klickDropdownRowBg",
                                    )
                                    val rowContent by animateColorAsState(
                                        targetValue = if (isSelected) {
                                            colors.contentColorFor(accentColor)
                                        } else {
                                            colors.onSurface
                                        },
                                        animationSpec = KlickMotion.stateSwitchSpec(),
                                        label = "klickDropdownRowFg",
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(rowBackground)
                                            .clickable(
                                                interactionSource = remember(index) { MutableInteractionSource() },
                                                indication = null,
                                                onClick = {
                                                    onOptionSelected(option)
                                                    setExpanded(false)
                                                },
                                            )
                                            .padding(horizontal = 14.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        KlickText(
                                            text = optionLabel(option),
                                            style = if (isSelected) KlickTextStyle.LabelLarge else KlickTextStyle.BodyMedium,
                                            color = rowContent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (isSelected) {
                                            Spacer(modifier = Modifier.width(spacing.gutterSm))
                                            KlickIcon(
                                                imageVector = KlickIcons.Check,
                                                contentDescription = null,
                                                tint = rowContent,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                    if (index < options.lastIndex) {
                                        KlickDivider(
                                            thickness = 1.dp,
                                            color = colors.divider,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "KlickDropdown Light", showBackground = true)
@Composable
private fun KlickDropdownLightPreview() {
    KlickDropdownPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickDropdown Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickDropdownDarkPreview() {
    KlickDropdownPreviewContent(darkTheme = true)
}

@Composable
private fun KlickDropdownPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickDropdown(
                options = listOf("PNG 无损", "WebP 高效", "JPEG 标准"),
                selectedOption = "PNG 无损",
                onOptionSelected = {},
                label = "导出格式",
            )
            KlickDropdown(
                options = listOf("px", "dp", "rem"),
                selectedOption = "dp",
                onOptionSelected = {},
                compact = true,
                accent = KlickAccent.Mint,
            )
        }
    }
}
