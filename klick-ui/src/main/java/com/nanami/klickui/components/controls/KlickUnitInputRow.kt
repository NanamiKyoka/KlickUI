package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

@Composable
fun <T> KlickUnitInputRow(
    value: String,
    onValueChange: (String) -> Unit,
    units: List<T>,
    selectedUnit: T,
    onUnitSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    unitLabel: (T) -> String = { it.toString() },
    label: String? = null,
    placeholder: String = "0",
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    readOnly: Boolean = false,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.outlineDisabled
            isFocused -> colors.outlineFocus
            else -> colors.outline
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickUnitInputBorder",
    )
    val textColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled

    Column(
        modifier = modifier.fillMaxWidth(),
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

        KlickSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = KlickTheme.shapes.medium,
            backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
            contentColor = textColor,
            borderColor = borderColor,
            shadowEnabled = enabled,
            pressed = isFocused && enabled,
            pressTranslation = KlickTheme.elevation.searchFocusTranslation,
            enabled = enabled,
            contentPadding = PaddingValues(start = 14.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = enabled,
                        readOnly = readOnly,
                        singleLine = true,
                        textStyle = KlickTheme.typography.titleMedium.copy(
                            color = textColor,
                            fontFamily = FontFamily.Monospace,
                            fontFeatureSettings = "tnum",
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        interactionSource = interactionSource,
                        cursorBrush = SolidColor(colors.outlineFocus),
                        decorationBox = { innerTextField ->
                            if (value.isEmpty()) {
                                KlickText(
                                    text = placeholder,
                                    style = KlickTextStyle.BodyMedium,
                                    color = colors.onSurfaceMuted,
                                    maxLines = 1,
                                )
                            }
                            innerTextField()
                        },
                    )
                }

                Spacer(modifier = Modifier.width(spacing.gutterSm))

                KlickDropdown(
                    options = units,
                    selectedOption = selectedUnit,
                    onOptionSelected = onUnitSelected,
                    optionLabel = unitLabel,
                    accent = accent,
                    compact = true,
                    enabled = enabled,
                )
            }
        }
    }
}

@Composable
fun KlickSwapButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    icon: ImageVector = KlickIcons.SwapHoriz,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val resolvedContentDescription = contentDescription ?: stringResource(R.string.klick_swap_units)
    var swapTurns by remember { mutableIntStateOf(0) }
    val rotation by animateFloatAsState(
        targetValue = swapTurns * 180f,
        animationSpec = tween(
            durationMillis = KlickMotion.ModalExitDurationMillis,
            easing = KlickMotion.StandardEasing,
        ),
        label = "klickSwapRotation",
    )

    val containerColor = if (enabled) accent.resolve(colors) else colors.disabledContainer
    val iconColor = if (enabled) colors.contentColorFor(containerColor) else colors.onSurfaceDisabled
    val borderColor = if (enabled) colors.borderColorFor(containerColor) else colors.outlineDisabled

    KlickSurface(
        modifier = modifier.size(40.dp),
        shape = CircleShape,
        backgroundColor = containerColor,
        contentColor = iconColor,
        borderColor = borderColor,
        shadowEnabled = enabled,
        enabled = enabled,
        onClick = {
            swapTurns += 1
            onClick()
        },
        role = Role.Button,
        contentAlignment = Alignment.Center,
    ) {
        KlickIcon(
            imageVector = icon,
            contentDescription = resolvedContentDescription,
            tint = iconColor,
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer { rotationZ = rotation },
        )
    }
}

@Preview(name = "KlickUnitInputRow Light", showBackground = true)
@Composable
private fun KlickUnitInputRowLightPreview() {
    KlickUnitInputRowPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickUnitInputRow Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickUnitInputRowDarkPreview() {
    KlickUnitInputRowPreviewContent(darkTheme = true)
}

@Composable
private fun KlickUnitInputRowPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            KlickUnitInputRow(
                value = "1440",
                onValueChange = {},
                units = listOf("px", "dp", "pt"),
                selectedUnit = "px",
                onUnitSelected = {},
                label = "输入尺寸",
            )
            KlickSwapButton(onClick = {})
            KlickUnitInputRow(
                value = "480",
                onValueChange = {},
                units = listOf("dp", "px", "pt"),
                selectedUnit = "dp",
                onUnitSelected = {},
                accent = KlickAccent.Mint,
                readOnly = true,
            )
        }
    }
}
