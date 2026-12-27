package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedContent
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.overlays.KlickDialogActions
import com.nanami.klickui.components.overlays.KlickModalDialog
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

enum class KlickTimePickerDisplayMode {
    Picker,
    Input,
}

@Immutable
internal data class Klick12HourParts(
    val displayHour: Int,
    val period: KlickDayPeriod,
)

internal fun normalizeKlickHour24(hour: Int): Int = hour.coerceIn(0, 23)

internal fun normalizeKlickMinute(minute: Int): Int = minute.coerceIn(0, 59)

internal fun resolveKlickMinuteStep(minuteStep: Int): Int = minuteStep.coerceIn(1, 30)

internal fun buildKlickMinuteOptions(minuteStep: Int): List<Int> {
    val safeStep = resolveKlickMinuteStep(minuteStep)
    return (0..59 step safeStep).toList()
}

internal fun alignKlickMinuteToStep(
    minute: Int,
    minuteStep: Int,
): Int {
    val options = buildKlickMinuteOptions(minuteStep)
    val safeMinute = normalizeKlickMinute(minute)
    val index = resolveKlickWheelNearestIndex(values = options, targetValue = safeMinute)
    return options[index]
}

internal fun toKlick12HourParts(hour24: Int): Klick12HourParts {
    val normalized = normalizeKlickHour24(hour24)
    val period = if (normalized < 12) KlickDayPeriod.Am else KlickDayPeriod.Pm
    val displayHour = when {
        normalized == 0 -> 12
        normalized > 12 -> normalized - 12
        else -> normalized
    }
    return Klick12HourParts(displayHour = displayHour, period = period)
}

internal fun toKlick24Hour(
    displayHour12: Int,
    period: KlickDayPeriod,
): Int {
    val normalized12 = displayHour12.coerceIn(1, 12)
    return when (period) {
        KlickDayPeriod.Am -> if (normalized12 == 12) 0 else normalized12
        KlickDayPeriod.Pm -> if (normalized12 == 12) 12 else normalized12 + 12
    }
}

internal fun formatKlickTimeDisplay(
    hour24: Int,
    minute: Int,
    is24Hour: Boolean,
    amLabel: String = "AM",
    pmLabel: String = "PM",
): String {
    val safeHour = normalizeKlickHour24(hour24)
    val safeMinute = normalizeKlickMinute(minute)
    val minuteText = safeMinute.toString().padStart(2, '0')
    return if (is24Hour) {
        "${safeHour.toString().padStart(2, '0')}:$minuteText"
    } else {
        val parts = toKlick12HourParts(safeHour)
        val periodText = if (parts.period == KlickDayPeriod.Am) amLabel else pmLabel
        "${parts.displayHour.toString().padStart(2, '0')}:$minuteText $periodText"
    }
}

@Composable
fun KlickTimePicker(
    hour: Int,
    minute: Int,
    onTimeChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    is24Hour: Boolean = true,
    minuteStep: Int = 1,
    accent: KlickAccent = KlickAccent.Primary,
    visibleItemCount: Int = 5,
    enabled: Boolean = true,
    shadowEnabled: Boolean = true,
    displayMode: KlickTimePickerDisplayMode? = null,
    onDisplayModeChange: ((KlickTimePickerDisplayMode) -> Unit)? = null,
    showModeToggle: Boolean = true,
) {
    var internalMode by remember { mutableStateOf(KlickTimePickerDisplayMode.Picker) }
    val activeMode = displayMode ?: internalMode
    fun setMode(next: KlickTimePickerDisplayMode) {
        if (onDisplayModeChange != null) {
            onDisplayModeChange(next)
        } else {
            internalMode = next
        }
    }

    KlickTimePickerContent(
        hour = hour,
        minute = minute,
        onTimeChange = onTimeChange,
        displayMode = activeMode,
        onDisplayModeChange = ::setMode,
        showModeToggle = showModeToggle,
        onInputValidityChange = null,
        modifier = modifier,
        is24Hour = is24Hour,
        minuteStep = minuteStep,
        accent = accent,
        visibleItemCount = visibleItemCount,
        enabled = enabled,
        shadowEnabled = shadowEnabled,
    )
}

@Composable
private fun KlickTimePickerContent(
    hour: Int,
    minute: Int,
    onTimeChange: (Int, Int) -> Unit,
    displayMode: KlickTimePickerDisplayMode,
    onDisplayModeChange: (KlickTimePickerDisplayMode) -> Unit,
    showModeToggle: Boolean,
    onInputValidityChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    is24Hour: Boolean = true,
    minuteStep: Int = 1,
    accent: KlickAccent = KlickAccent.Primary,
    visibleItemCount: Int = 5,
    enabled: Boolean = true,
    shadowEnabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val safeHour = normalizeKlickHour24(hour)
    val safeStep = resolveKlickMinuteStep(minuteStep)
    val minuteOptions = remember(safeStep) { buildKlickMinuteOptions(safeStep) }
    val alignedMinute = remember(minute, safeStep) { alignKlickMinuteToStep(minute, safeStep) }
    val amLabel = stringResource(R.string.klick_am)
    val pmLabel = stringResource(R.string.klick_pm)
    val hourLabel = stringResource(R.string.klick_hour)
    val minuteLabel = stringResource(R.string.klick_minute)

    val hour12Parts = remember(safeHour) { toKlick12HourParts(safeHour) }
    val hourOptions = remember(is24Hour) {
        if (is24Hour) (0..23).toList() else (1..12).toList()
    }
    val selectedHourIndex = remember(hourOptions, safeHour, hour12Parts, is24Hour) {
        val target = if (is24Hour) safeHour else hour12Parts.displayHour
        hourOptions.indexOf(target).coerceAtLeast(0)
    }
    val selectedMinuteIndex = remember(minuteOptions, alignedMinute) {
        resolveKlickWheelNearestIndex(values = minuteOptions, targetValue = alignedMinute)
    }

    var inputHourText by remember {
        mutableStateOf(
            (if (is24Hour) safeHour else hour12Parts.displayHour).toString().padStart(2, '0'),
        )
    }
    var inputMinuteText by remember {
        mutableStateOf(alignedMinute.toString().padStart(2, '0'))
    }
    var inputPeriod by remember { mutableStateOf(hour12Parts.period) }
    var hasEditedInput by remember { mutableStateOf(false) }

    LaunchedEffect(displayMode, is24Hour) {
        if (displayMode == KlickTimePickerDisplayMode.Input) {
            val parts = toKlick12HourParts(safeHour)
            inputHourText = (if (is24Hour) safeHour else parts.displayHour).toString().padStart(2, '0')
            inputMinuteText = alignedMinute.toString().padStart(2, '0')
            inputPeriod = parts.period
            hasEditedInput = false
        } else {
            onInputValidityChange?.invoke(true)
        }
    }

    val inputResult = remember(inputHourText, inputMinuteText, is24Hour, inputPeriod, safeStep) {
        parseKlickTimeFields(
            hourText = inputHourText,
            minuteText = inputMinuteText,
            is24Hour = is24Hour,
            period = inputPeriod,
            minuteStep = safeStep,
        )
    }

    LaunchedEffect(displayMode, inputResult.isValid) {
        if (displayMode == KlickTimePickerDisplayMode.Input) {
            onInputValidityChange?.invoke(inputResult.isValid)
        } else {
            onInputValidityChange?.invoke(true)
        }
    }

    val minuteFocusRequester = remember { FocusRequester() }

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.medium,
        backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
        borderColor = if (enabled) colors.outline else colors.outlineDisabled,
        shadowEnabled = shadowEnabled && enabled,
        enabled = enabled,
        contentPadding = PaddingValues(spacing.gutterLg),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = KlickTheme.shapes.small,
                backgroundColor = if (enabled) colors.surfaceSubtle else colors.disabledContainer,
                contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                borderColor = if (enabled) colors.outline else colors.outlineDisabled,
                shadowEnabled = false,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = spacing.gutterMd, vertical = spacing.gutterSm),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    KlickText(
                        text = formatKlickTimeDisplay(
                            hour24 = safeHour,
                            minute = alignedMinute,
                            is24Hour = is24Hour,
                            amLabel = amLabel,
                            pmLabel = pmLabel,
                        ),
                        style = KlickTextStyle.HeadlineLarge,
                        color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                        fontFamily = FontFamily.Monospace,
                        fontFeatureSettings = "tnum",
                        modifier = Modifier.padding(
                            horizontal = if (showModeToggle) 42.dp else 0.dp,
                            vertical = 4.dp,
                        ),
                    )
                    if (showModeToggle) {
                        KlickIconButton(
                            icon = if (displayMode == KlickTimePickerDisplayMode.Input) {
                                KlickIcons.Timer
                            } else {
                                KlickIcons.Edit
                            },
                            contentDescription = stringResource(
                                if (displayMode == KlickTimePickerDisplayMode.Input) {
                                    R.string.klick_time_switch_to_picker
                                } else {
                                    R.string.klick_time_switch_to_input
                                },
                            ),
                            enabled = enabled,
                            size = 34.dp,
                            iconSize = 18.dp,
                            onClick = {
                                onDisplayModeChange(
                                    if (displayMode == KlickTimePickerDisplayMode.Input) {
                                        KlickTimePickerDisplayMode.Picker
                                    } else {
                                        KlickTimePickerDisplayMode.Input
                                    },
                                )
                            },
                            modifier = Modifier.align(Alignment.CenterEnd),
                        )
                    }
                }
            }

            if (!is24Hour) {
                val activePeriod = if (displayMode == KlickTimePickerDisplayMode.Input) {
                    inputPeriod
                } else {
                    hour12Parts.period
                }
                KlickSegmentedControl(
                    options = KlickDayPeriod.entries,
                    selectedOption = activePeriod,
                    onOptionSelected = { period ->
                        if (displayMode == KlickTimePickerDisplayMode.Input) {
                            inputPeriod = period
                            val res = parseKlickTimeFields(
                                hourText = inputHourText,
                                minuteText = inputMinuteText,
                                is24Hour = false,
                                period = period,
                                minuteStep = safeStep,
                            )
                            res.time?.let { onTimeChange(it.hour, it.minute) }
                        } else {
                            val nextHour24 = toKlick24Hour(hour12Parts.displayHour, period)
                            onTimeChange(nextHour24, alignedMinute)
                        }
                    },
                    optionLabel = { period ->
                        if (period == KlickDayPeriod.Am) amLabel else pmLabel
                    },
                    accent = accent,
                    enabled = enabled,
                )
            }

            KlickShadowSafeAnimatedContent(
                targetState = displayMode,
                transitionSpec = {
                    fadeIn(animationSpec = KlickMotion.stateSwitchSpec()) togetherWith
                        fadeOut(animationSpec = KlickMotion.stateSwitchSpec())
                },
                label = "klickTimePickerDisplayMode",
            ) { mode ->
                if (mode == KlickTimePickerDisplayMode.Input) {
                    val showError = hasEditedInput && !inputResult.isValid
                    val hourIsError = showError && (
                        inputResult.error == KlickTimeParseError.InvalidHour ||
                            (inputResult.error == KlickTimeParseError.Empty && inputHourText.isBlank())
                        )
                    val minuteIsError = showError && (
                        inputResult.error == KlickTimeParseError.InvalidMinute ||
                            inputResult.error == KlickTimeParseError.StepMismatch ||
                            (inputResult.error == KlickTimeParseError.Empty && inputMinuteText.isBlank())
                        )
                    val errorMessage = if (showError) {
                        when (inputResult.error) {
                            KlickTimeParseError.InvalidHour -> stringResource(
                                if (is24Hour) R.string.klick_time_error_hour_24 else R.string.klick_time_error_hour_12,
                            )
                            KlickTimeParseError.InvalidMinute -> stringResource(R.string.klick_time_error_minute)
                            KlickTimeParseError.StepMismatch -> stringResource(R.string.klick_time_error_step, safeStep)
                            KlickTimeParseError.Empty -> if (inputHourText.isBlank()) {
                                stringResource(
                                    if (is24Hour) R.string.klick_time_error_hour_24 else R.string.klick_time_error_hour_12,
                                )
                            } else {
                                stringResource(R.string.klick_time_error_minute)
                            }
                            null -> null
                        }
                    } else {
                        null
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            KlickTextField(
                                value = inputHourText,
                                onValueChange = { raw ->
                                    val sanitized = sanitizeKlickTimeFieldInput(raw)
                                    inputHourText = sanitized
                                    hasEditedInput = true
                                    val res = parseKlickTimeFields(
                                        hourText = sanitized,
                                        minuteText = inputMinuteText,
                                        is24Hour = is24Hour,
                                        period = inputPeriod,
                                        minuteStep = safeStep,
                                    )
                                    res.time?.let { onTimeChange(it.hour, it.minute) }
                                    if (sanitized.length == 2 && res.error != KlickTimeParseError.InvalidHour) {
                                        runCatching { minuteFocusRequester.requestFocus() }
                                    }
                                },
                                label = hourLabel,
                                placeholder = if (is24Hour) "00" else "12",
                                isError = hourIsError,
                                enabled = enabled,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next,
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { runCatching { minuteFocusRequester.requestFocus() } },
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            KlickText(
                                text = ":",
                                style = KlickTextStyle.HeadlineLarge,
                                color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(bottom = 8.dp),
                            )
                            KlickTextField(
                                value = inputMinuteText,
                                onValueChange = { raw ->
                                    val sanitized = sanitizeKlickTimeFieldInput(raw)
                                    inputMinuteText = sanitized
                                    hasEditedInput = true
                                    val res = parseKlickTimeFields(
                                        hourText = inputHourText,
                                        minuteText = sanitized,
                                        is24Hour = is24Hour,
                                        period = inputPeriod,
                                        minuteStep = safeStep,
                                    )
                                    res.time?.let { onTimeChange(it.hour, it.minute) }
                                },
                                label = minuteLabel,
                                placeholder = "00",
                                isError = minuteIsError,
                                enabled = enabled,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(minuteFocusRequester),
                            )
                        }
                        if (errorMessage != null) {
                            KlickText(
                                text = errorMessage,
                                style = KlickTextStyle.LabelSmall,
                                color = colors.error,
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                        ) {
                            KlickText(
                                text = hourLabel,
                                style = KlickTextStyle.LabelSmall,
                                muted = true,
                            )
                            key(is24Hour) {
                                KlickWheelPicker(
                                    items = hourOptions,
                                    selectedIndex = selectedHourIndex,
                                    onSelectedIndexChange = { index ->
                                        val picked = hourOptions.getOrNull(index) ?: return@KlickWheelPicker
                                        val nextHour24 = if (is24Hour) {
                                            picked
                                        } else {
                                            toKlick24Hour(picked, hour12Parts.period)
                                        }
                                        onTimeChange(nextHour24, alignedMinute)
                                    },
                                    itemLabel = { value -> value.toString().padStart(2, '0') },
                                    visibleItemCount = visibleItemCount,
                                    accent = accent,
                                    enabled = enabled,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .semantics { contentDescription = hourLabel },
                                )
                            }
                        }

                        KlickText(
                            text = ":",
                            style = KlickTextStyle.HeadlineLarge,
                            color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(top = spacing.gutterLg),
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                        ) {
                            KlickText(
                                text = minuteLabel,
                                style = KlickTextStyle.LabelSmall,
                                muted = true,
                            )
                            key(safeStep) {
                                KlickWheelPicker(
                                    items = minuteOptions,
                                    selectedIndex = selectedMinuteIndex,
                                    onSelectedIndexChange = { index ->
                                        val pickedMinute = minuteOptions.getOrNull(index) ?: return@KlickWheelPicker
                                        onTimeChange(safeHour, pickedMinute)
                                    },
                                    itemLabel = { value -> value.toString().padStart(2, '0') },
                                    visibleItemCount = visibleItemCount,
                                    accent = accent,
                                    enabled = enabled,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .semantics { contentDescription = minuteLabel },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KlickTimePickerDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier,
    initialHour: Int = 9,
    initialMinute: Int = 0,
    title: String? = null,
    is24Hour: Boolean = true,
    minuteStep: Int = 1,
    accent: KlickAccent = KlickAccent.Primary,
    confirmText: String? = null,
    dismissText: String? = null,
    dismissOnClickOutside: Boolean = true,
    initialDisplayMode: KlickTimePickerDisplayMode = KlickTimePickerDisplayMode.Picker,
    showModeToggle: Boolean = true,
) {
    var draftHour by remember { mutableIntStateOf(normalizeKlickHour24(initialHour)) }
    var draftMinute by remember { mutableIntStateOf(alignKlickMinuteToStep(initialMinute, minuteStep)) }
    var displayMode by remember { mutableStateOf(initialDisplayMode) }
    var isInputValid by remember { mutableStateOf(true) }

    LaunchedEffect(visible, initialHour, initialMinute, minuteStep, initialDisplayMode) {
        if (visible) {
            draftHour = normalizeKlickHour24(initialHour)
            draftMinute = alignKlickMinuteToStep(initialMinute, minuteStep)
            displayMode = initialDisplayMode
            isInputValid = true
        }
    }

    val resolvedTitle = title ?: stringResource(R.string.klick_select_time)
    val resolvedConfirm = confirmText ?: stringResource(R.string.klick_confirm)
    val resolvedDismiss = dismissText ?: stringResource(R.string.klick_cancel)

    KlickModalDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = resolvedTitle,
        modifier = modifier,
        dismissOnClickOutside = dismissOnClickOutside,
        maxWidth = 380.dp,
        maxHeight = 600.dp,
        actions = KlickDialogActions(
            confirmText = resolvedConfirm,
            dismissText = resolvedDismiss,
            confirmEnabled = displayMode == KlickTimePickerDisplayMode.Picker || isInputValid,
            confirmAccent = accent,
            onConfirm = {
                onConfirm(draftHour, draftMinute)
                onDismissRequest()
            },
        ),
    ) {
        KlickTimePickerContent(
            hour = draftHour,
            minute = draftMinute,
            onTimeChange = { h, m ->
                draftHour = h
                draftMinute = m
            },
            displayMode = displayMode,
            onDisplayModeChange = { displayMode = it },
            showModeToggle = showModeToggle,
            onInputValidityChange = { isInputValid = it },
            is24Hour = is24Hour,
            minuteStep = minuteStep,
            accent = accent,
            shadowEnabled = false,
        )
    }
}

@Preview(name = "KlickTimePicker Light", showBackground = true)
@Composable
private fun KlickTimePickerLightPreview() {
    KlickTimePickerPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickTimePicker Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickTimePickerDarkPreview() {
    KlickTimePickerPreviewContent(darkTheme = true)
}

@Composable
private fun KlickTimePickerPreviewContent(darkTheme: Boolean) {
    var hour24 by remember { mutableIntStateOf(14) }
    var minute24 by remember { mutableIntStateOf(30) }
    var hour12 by remember { mutableIntStateOf(9) }
    var minute12 by remember { mutableIntStateOf(15) }

    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickTimePicker(
                hour = hour24,
                minute = minute24,
                onTimeChange = { h, m ->
                    hour24 = h
                    minute24 = m
                },
                is24Hour = true,
                minuteStep = 5,
                accent = KlickAccent.Yellow,
            )
            KlickTimePicker(
                hour = hour12,
                minute = minute12,
                onTimeChange = { h, m ->
                    hour12 = h
                    minute12 = m
                },
                is24Hour = false,
                minuteStep = 15,
                accent = KlickAccent.Mint,
            )
        }
    }
}
