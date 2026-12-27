package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.rememberKlickPressProgress
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

internal fun isKlickChipTrailingActionInteractive(
    enabled: Boolean,
    hasTrailingIcon: Boolean,
    hasTrailingClick: Boolean,
): Boolean = enabled && hasTrailingIcon && hasTrailingClick

internal fun resolveKlickChipEndPadding(
    hasTrailingIcon: Boolean,
    hasTrailingClick: Boolean,
): Dp = when {
    hasTrailingIcon && hasTrailingClick -> 8.dp
    hasTrailingIcon -> 12.dp
    else -> 14.dp
}

@Composable
fun KlickChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    selectedAccent: KlickAccent = KlickAccent.Primary,
    trailingIcon: ImageVector? = null,
    trailingIconContentDescription: String? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val selectedColor = selectedAccent.resolve(colors)
    val hasTrailingIcon = trailingIcon != null
    val hasTrailingClick = onTrailingIconClick != null
    val trailingInteractive = isKlickChipTrailingActionInteractive(
        enabled = enabled,
        hasTrailingIcon = hasTrailingIcon,
        hasTrailingClick = hasTrailingClick,
    )
    val endPadding = resolveKlickChipEndPadding(
        hasTrailingIcon = hasTrailingIcon,
        hasTrailingClick = hasTrailingClick,
    )
    val resolvedTrailingDescription = trailingIconContentDescription
        ?: if (hasTrailingClick) {
            if (trailingIcon == KlickIcons.Close) {
                stringResource(R.string.klick_close)
            } else {
                stringResource(R.string.klick_chip_trailing_action)
            }
        } else {
            null
        }

    val targetBackground = when {
        !enabled -> colors.disabledContainer
        selected -> selectedColor
        else -> colors.surface
    }
    val targetContent = when {
        !enabled -> colors.onSurfaceDisabled
        selected -> colors.contentColorFor(selectedColor)
        else -> colors.onSurface
    }
    val targetBorder = when {
        !enabled -> colors.outlineDisabled
        selected -> colors.borderColorFor(selectedColor)
        else -> colors.outline
    }

    val backgroundColor by animateColorAsState(
        targetValue = targetBackground,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickChipBg",
    )
    val contentColor by animateColorAsState(
        targetValue = targetContent,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickChipContent",
    )
    val borderColor by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickChipBorder",
    )

    KlickSurface(
        modifier = modifier.semantics {
            toggleableState = if (selected) ToggleableState.On else ToggleableState.Off
        },
        shape = CircleShape,
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        borderColor = borderColor,
        shadowEnabled = enabled,
        enabled = enabled,
        onClick = onClick,
        role = Role.Checkbox,
        interactionSource = resolvedInteraction,
        contentPadding = PaddingValues(start = 14.dp, top = 8.dp, end = endPadding, bottom = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                KlickIcon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(spacing.gutterXs))
            }
            KlickText(
                text = label,
                style = KlickTextStyle.LabelMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(spacing.gutterXs))
                if (onTrailingIconClick != null) {
                    val trailingInteraction = remember { MutableInteractionSource() }
                    val trailingFocused by trailingInteraction.collectIsFocusedAsState()
                    val trailingPress = rememberKlickPressProgress(
                        interactionSource = trailingInteraction,
                        enabled = trailingInteractive,
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer {
                                val scale = 1f - 0.08f * trailingPress.value
                                scaleX = scale
                                scaleY = scale
                            }
                            .then(
                                if (trailingInteractive && trailingFocused) {
                                    Modifier.border(
                                        width = 1.5.dp,
                                        color = colors.outlineFocus,
                                        shape = CircleShape,
                                    )
                                } else {
                                    Modifier
                                },
                            )
                            .semantics {
                                if (resolvedTrailingDescription != null) {
                                    contentDescription = resolvedTrailingDescription
                                }
                            }
                            .clickable(
                                interactionSource = trailingInteraction,
                                indication = null,
                                enabled = trailingInteractive,
                                role = Role.Button,
                                onClick = onTrailingIconClick,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        KlickIcon(
                            imageVector = trailingIcon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                } else {
                    KlickIcon(
                        imageVector = trailingIcon,
                        contentDescription = resolvedTrailingDescription,
                        tint = contentColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Preview(name = "KlickChip Light", showBackground = true)
@Composable
private fun KlickChipLightPreview() {
    KlickChipPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickChip Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickChipDarkPreview() {
    KlickChipPreviewContent(darkTheme = true)
}

@Composable
private fun KlickChipPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Row(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            KlickChip(
                label = "全部",
                selected = true,
                leadingIcon = KlickIcons.Check,
                onClick = {},
            )
            KlickChip(
                label = "Compose",
                selected = true,
                selectedAccent = KlickAccent.Mint,
                trailingIcon = KlickIcons.Close,
                trailingIconContentDescription = "移除标签",
                onTrailingIconClick = {},
                onClick = {},
            )
            KlickChip(
                label = "排序",
                selected = false,
                trailingIcon = KlickIcons.KeyboardArrowDown,
                onClick = {},
            )
        }
    }
}
