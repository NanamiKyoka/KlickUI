package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

fun resolveStepperValue(
    value: Int,
    delta: Int,
    range: IntRange,
): Int {
    if (range.isEmpty()) return value
    return (value + delta).coerceIn(range.first, range.last)
}

@Composable
fun KlickStepperInput(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: IntRange = 0..100,
    step: Int = 1,
    unit: String? = null,
    label: String? = null,
    enabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val decreaseDescription = stringResource(R.string.klick_decrease)
    val increaseDescription = stringResource(R.string.klick_increase)
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    var rawText by remember { mutableStateOf(value.toString()) }
    LaunchedEffect(value) {
        val parsed = rawText.toIntOrNull()
        if (parsed != value) {
            rawText = value.toString()
        }
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.outlineDisabled
            isFocused -> colors.outlineFocus
            else -> colors.outline
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickStepperBorder",
    )

    val canDecrease = enabled && !valueRange.isEmpty() && value > valueRange.first
    val canIncrease = enabled && !valueRange.isEmpty() && value < valueRange.last
    val textColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled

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

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            KlickIconButton(
                icon = KlickIcons.Remove,
                contentDescription = decreaseDescription,
                enabled = canDecrease,
                onClick = {
                    val next = resolveStepperValue(value, -step, valueRange)
                    rawText = next.toString()
                    onValueChange(next)
                },
            )

            KlickSurface(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                shape = KlickTheme.shapes.small,
                backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
                contentColor = textColor,
                borderColor = borderColor,
                shadowEnabled = enabled,
                pressed = isFocused && enabled,
                pressTranslation = KlickTheme.elevation.searchFocusTranslation,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicTextField(
                            value = rawText,
                            onValueChange = { candidate ->
                                val filtered = candidate.filter { it.isDigit() || it == '-' }
                                rawText = filtered
                                filtered.toIntOrNull()?.let { parsed ->
                                    if (!valueRange.isEmpty()) {
                                        onValueChange(parsed.coerceIn(valueRange.first, valueRange.last))
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .onKeyEvent { event ->
                                    if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                                    val next = when (event.key) {
                                        Key.DirectionUp -> resolveStepperValue(value, step, valueRange)
                                        Key.DirectionDown -> resolveStepperValue(value, -step, valueRange)
                                        else -> return@onKeyEvent false
                                    }
                                    rawText = next.toString()
                                    onValueChange(next)
                                    true
                                }
                                .semantics {
                                    if (!label.isNullOrBlank()) {
                                        contentDescription = label
                                    }
                                    stateDescription = if (!unit.isNullOrBlank()) "$value $unit" else value.toString()
                                },
                            enabled = enabled,
                            singleLine = true,
                            textStyle = KlickTheme.typography.labelLarge.copy(
                                color = textColor,
                                fontFamily = FontFamily.Monospace,
                                fontFeatureSettings = "tnum",
                                textAlign = TextAlign.Center,
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            interactionSource = interactionSource,
                            cursorBrush = SolidColor(colors.outlineFocus),
                        )
                    }
                    if (!unit.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(spacing.gutterXs))
                        KlickText(
                            text = unit,
                            style = KlickTextStyle.LabelSmall,
                            muted = true,
                            maxLines = 1,
                        )
                    }
                }
            }

            KlickIconButton(
                icon = KlickIcons.Add,
                contentDescription = increaseDescription,
                enabled = canIncrease,
                onClick = {
                    val next = resolveStepperValue(value, step, valueRange)
                    rawText = next.toString()
                    onValueChange(next)
                },
            )
        }
    }
}

@Preview(name = "KlickStepperInput Light", showBackground = true)
@Composable
private fun KlickStepperInputLightPreview() {
    KlickStepperInputPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickStepperInput Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickStepperInputDarkPreview() {
    KlickStepperInputPreviewContent(darkTheme = true)
}

@Composable
private fun KlickStepperInputPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickStepperInput(
                value = 80,
                onValueChange = {},
                valueRange = 10..100,
                step = 5,
                unit = "%",
                label = "压缩质量",
            )
            KlickStepperInput(
                value = 0,
                onValueChange = {},
                valueRange = 0..10,
                unit = "dp",
                label = "下限自动禁用态",
            )
        }
    }
}
