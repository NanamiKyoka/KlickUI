package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

enum class KlickOtpInputMode {
    DigitsOnly,
    Alphanumeric,
}

internal const val KlickOtpMinLength = 1
internal const val KlickOtpMaxLength = 12

internal fun resolveKlickOtpLength(length: Int): Int =
    length.coerceIn(KlickOtpMinLength, KlickOtpMaxLength)

internal fun isKlickOtpCharAllowed(
    char: Char,
    mode: KlickOtpInputMode,
    characterFilter: ((Char) -> Boolean)? = null,
): Boolean = when {
    characterFilter != null -> characterFilter(char)
    mode == KlickOtpInputMode.DigitsOnly -> char in '0'..'9'
    mode == KlickOtpInputMode.Alphanumeric ->
        char in '0'..'9' || char in 'a'..'z' || char in 'A'..'Z'
    else -> false
}

internal fun sanitizeKlickOtpInput(
    rawInput: String,
    length: Int,
    mode: KlickOtpInputMode = KlickOtpInputMode.DigitsOnly,
    characterFilter: ((Char) -> Boolean)? = null,
): String {
    val resolvedLength = resolveKlickOtpLength(length)
    if (rawInput.isEmpty()) return ""
    val builder = StringBuilder(minOf(rawInput.length, resolvedLength))
    for (ch in rawInput) {
        if (isKlickOtpCharAllowed(ch, mode, characterFilter)) {
            builder.append(ch)
            if (builder.length == resolvedLength) break
        }
    }
    return builder.toString()
}

internal fun resolveKlickOtpActiveIndex(
    valueLength: Int,
    length: Int,
    isFocused: Boolean,
    enabled: Boolean = true,
): Int {
    if (!enabled || !isFocused) return -1
    val resolvedLength = resolveKlickOtpLength(length)
    return valueLength.coerceIn(0, resolvedLength - 1)
}

internal fun shouldTriggerKlickOtpComplete(
    previousValue: String,
    nextValue: String,
    length: Int,
): Boolean {
    val resolvedLength = resolveKlickOtpLength(length)
    return nextValue.length == resolvedLength && nextValue != previousValue
}

@Composable
fun KlickOtpInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    enabled: Boolean = true,
    isError: Boolean = false,
    masked: Boolean = false,
    inputMode: KlickOtpInputMode = KlickOtpInputMode.DigitsOnly,
    characterFilter: ((Char) -> Boolean)? = null,
    errorText: String? = null,
    helperText: String? = null,
    onComplete: ((String) -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val resolvedLength = resolveKlickOtpLength(length)
    val sanitizedValue = remember(value, resolvedLength, inputMode, characterFilter) {
        sanitizeKlickOtpInput(
            rawInput = value,
            length = resolvedLength,
            mode = inputMode,
            characterFilter = characterFilter,
        )
    }

    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()
    val activeIndex = resolveKlickOtpActiveIndex(
        valueLength = sanitizedValue.length,
        length = resolvedLength,
        isFocused = isFocused,
        enabled = enabled,
    )

    var composingFieldValue by remember { mutableStateOf<TextFieldValue?>(null) }
    var syncCounter by remember { mutableIntStateOf(0) }

    LaunchedEffect(sanitizedValue, enabled) {
        composingFieldValue = null
    }

    val currentFieldValue = remember(sanitizedValue, composingFieldValue, syncCounter) {
        composingFieldValue ?: TextFieldValue(
            text = sanitizedValue,
            selection = TextRange(sanitizedValue.length),
        )
    }

    val supportingMessage = if (isError && !errorText.isNullOrBlank()) errorText else helperText
    val otpLabel = stringResource(
        if (masked) R.string.klick_otp_pin_label else R.string.klick_otp_input_label,
    )
    val progressDescription = stringResource(
        R.string.klick_otp_progress,
        sanitizedValue.length,
        resolvedLength,
    )
    val defaultErrorAnnouncement = stringResource(R.string.klick_otp_error_default)
    val resolvedErrorAnnouncement = if (!errorText.isNullOrBlank()) errorText else defaultErrorAnnouncement

    val keyboardType = when {
        inputMode == KlickOtpInputMode.DigitsOnly && characterFilter == null -> {
            if (masked) KeyboardType.NumberPassword else KeyboardType.Number
        }
        masked -> KeyboardType.Password
        else -> KeyboardType.Ascii
    }

    val hiddenSelectionColors = remember {
        TextSelectionColors(
            handleColor = Color.Transparent,
            backgroundColor = Color.Transparent,
        )
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
    ) {
        BoxWithConstraints {
            val cellGap = if (resolvedLength > 6) 6.dp else spacing.gutterSm
            val shadowReserve = elevation.shadowOffset
            val cellWidth = if (constraints.hasBoundedWidth) {
                val availableWidth = (maxWidth - shadowReserve - cellGap * (resolvedLength - 1))
                    .coerceAtLeast(0.dp)
                val minCellWidth = if (resolvedLength > 6) 26.dp else 36.dp
                (availableWidth / resolvedLength).coerceIn(minCellWidth, 50.dp)
            } else {
                46.dp
            }

            Box {
                Row(
                    modifier = Modifier
                        .padding(end = shadowReserve, bottom = shadowReserve)
                        .clearAndSetSemantics {},
                    horizontalArrangement = Arrangement.spacedBy(cellGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (index in 0 until resolvedLength) {
                        val charText = sanitizedValue.getOrNull(index)?.toString().orEmpty()
                        KlickOtpCell(
                            charText = charText,
                            isActive = index == activeIndex,
                            isError = isError,
                            enabled = enabled,
                            masked = masked,
                            modifier = Modifier
                                .width(cellWidth)
                                .height(52.dp),
                        )
                    }
                }

                CompositionLocalProvider(LocalTextSelectionColors provides hiddenSelectionColors) {
                    BasicTextField(
                        value = currentFieldValue,
                        onValueChange = { incoming ->
                            if (!enabled) return@BasicTextField
                            val allowComposition = incoming.composition != null &&
                                (sanitizedValue.length < resolvedLength || incoming.text.length < sanitizedValue.length)
                            if (allowComposition) {
                                composingFieldValue = incoming
                                return@BasicTextField
                            }

                            composingFieldValue = null
                            val nextSanitized = sanitizeKlickOtpInput(
                                rawInput = incoming.text,
                                length = resolvedLength,
                                mode = inputMode,
                                characterFilter = characterFilter,
                            )

                            if (nextSanitized != sanitizedValue) {
                                val shouldComplete = shouldTriggerKlickOtpComplete(
                                    previousValue = sanitizedValue,
                                    nextValue = nextSanitized,
                                    length = resolvedLength,
                                )
                                onValueChange(nextSanitized)
                                if (shouldComplete) {
                                    onComplete?.invoke(nextSanitized)
                                }
                            } else if (
                                incoming.text != nextSanitized ||
                                incoming.selection != TextRange(nextSanitized.length) ||
                                incoming.composition != null
                            ) {
                                syncCounter++
                            }
                        },
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0f)
                            .semantics {
                                contentDescription = otpLabel
                                stateDescription = progressDescription
                                if (isError) {
                                    error(resolvedErrorAnnouncement)
                                }
                                if (!enabled) {
                                    disabled()
                                }
                            },
                        enabled = enabled,
                        singleLine = true,
                        maxLines = 1,
                        textStyle = TextStyle(
                            color = Color.Transparent,
                            fontSize = 16.sp,
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = keyboardType,
                            imeAction = ImeAction.Done,
                            autoCorrectEnabled = false,
                        ),
                        keyboardActions = KeyboardActions.Default,
                        visualTransformation = if (masked) {
                            PasswordVisualTransformation()
                        } else {
                            VisualTransformation.None
                        },
                        interactionSource = resolvedInteraction,
                        cursorBrush = SolidColor(Color.Transparent),
                    )
                }
            }
        }

        if (!supportingMessage.isNullOrBlank()) {
            KlickText(
                text = supportingMessage,
                style = KlickTextStyle.LabelSmall,
                color = when {
                    !enabled -> colors.onSurfaceDisabled
                    isError -> colors.error
                    else -> colors.onSurfaceMuted
                },
                modifier = if (isError) {
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                } else {
                    Modifier
                },
            )
        }
    }
}

@Composable
private fun KlickOtpCell(
    charText: String,
    isActive: Boolean,
    isError: Boolean,
    enabled: Boolean,
    masked: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val hasChar = charText.isNotEmpty()

    val targetBorderColor = when {
        !enabled -> colors.outlineDisabled
        isError -> colors.error
        isActive -> colors.outlineFocus
        hasChar -> colors.outlineStrong
        else -> colors.outline
    }
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickOtpCellBorder",
    )

    val targetBackgroundColor = when {
        !enabled -> colors.disabledContainer
        isActive -> colors.surfaceElevated
        else -> colors.surface
    }
    val backgroundColor by animateColorAsState(
        targetValue = targetBackgroundColor,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickOtpCellBackground",
    )

    val textColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled
    val borderWidth = if (isActive && enabled) {
        maxOf(elevation.borderWidth, 2.dp)
    } else {
        elevation.borderWidth
    }

    KlickSurface(
        modifier = modifier,
        shape = KlickTheme.shapes.small,
        backgroundColor = backgroundColor,
        contentColor = textColor,
        borderColor = borderColor,
        borderWidth = borderWidth,
        shadowEnabled = isActive && enabled,
        enabled = enabled,
        contentAlignment = Alignment.Center,
    ) {
        when {
            hasChar && masked -> {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(color = textColor, shape = CircleShape),
                )
            }
            hasChar -> {
                KlickText(
                    text = charText,
                    style = KlickTextStyle.HeadlineMedium,
                    color = textColor,
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Monospace,
                    fontFeatureSettings = "tnum",
                    maxLines = 1,
                )
            }
            isActive -> {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(20.dp)
                        .background(
                            color = if (isError) colors.error else colors.outlineFocus,
                            shape = CircleShape,
                        ),
                )
            }
        }
    }
}

@Preview(name = "KlickOtpInput Light", showBackground = true)
@Composable
private fun KlickOtpInputLightPreview() {
    KlickOtpInputPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickOtpInput Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickOtpInputDarkPreview() {
    KlickOtpInputPreviewContent(darkTheme = true)
}

@Composable
private fun KlickOtpInputPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickOtpInput(
                value = "482",
                onValueChange = {},
                length = 6,
                helperText = "请输入 6 位数字验证码",
            )
            KlickOtpInput(
                value = "1904",
                onValueChange = {},
                length = 4,
                masked = true,
                helperText = "4 位安全 PIN 码",
            )
            KlickOtpInput(
                value = "123999",
                onValueChange = {},
                length = 6,
                isError = true,
                errorText = "验证码无效，请重新输入",
            )
            KlickOtpInput(
                value = "95",
                onValueChange = {},
                length = 4,
                enabled = false,
                helperText = "当前已锁定",
            )
        }
    }
}
