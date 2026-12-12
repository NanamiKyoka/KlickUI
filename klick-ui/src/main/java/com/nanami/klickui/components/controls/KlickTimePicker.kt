package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.overlays.KlickDialogActions
import com.nanami.klickui.components.overlays.KlickModalDialog
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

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
                contentPadding = PaddingValues(horizontal = spacing.gutterLg, vertical = spacing.gutterMd),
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
                )
            }

            if (!is24Hour) {
                KlickSegmentedControl(
                    options = KlickDayPeriod.entries,
                    selectedOption = hour12Parts.period,
                    onOptionSelected = { period ->
                        val nextHour24 = toKlick24Hour(hour12Parts.displayHour, period)
                        onTimeChange(nextHour24, alignedMinute)
                    },
                    optionLabel = { period ->
                        if (period == KlickDayPeriod.Am) amLabel else pmLabel
                    },
                    accent = accent,
                    enabled = enabled,
                )
            }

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
) {
    var draftHour by remember { mutableIntStateOf(normalizeKlickHour24(initialHour)) }
    var draftMinute by remember { mutableIntStateOf(alignKlickMinuteToStep(initialMinute, minuteStep)) }

    LaunchedEffect(visible, initialHour, initialMinute, minuteStep) {
        if (visible) {
            draftHour = normalizeKlickHour24(initialHour)
            draftMinute = alignKlickMinuteToStep(initialMinute, minuteStep)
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
            confirmAccent = accent,
            onConfirm = {
                onConfirm(draftHour, draftMinute)
                onDismissRequest()
            },
        ),
    ) {
        KlickTimePicker(
            hour = draftHour,
            minute = draftMinute,
            onTimeChange = { h, m ->
                draftHour = h
                draftMinute = m
            },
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
