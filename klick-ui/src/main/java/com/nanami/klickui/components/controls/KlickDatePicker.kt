package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedContent
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.rememberKlickPressProgress
import com.nanami.klickui.components.overlays.KlickModalDialog
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

enum class KlickDatePickerDisplayMode {
    Picker,
    Input,
}

@Composable
private fun resolveKlickDateParseErrorText(error: KlickDateParseError?): String? = when (error) {
    null -> null
    KlickDateParseError.Empty,
    KlickDateParseError.InvalidFormat,
    -> stringResource(R.string.klick_date_error_format)
    KlickDateParseError.InvalidYear -> stringResource(R.string.klick_date_error_year)
    KlickDateParseError.InvalidMonth -> stringResource(R.string.klick_date_error_month)
    KlickDateParseError.InvalidDay -> stringResource(R.string.klick_date_error_day)
    KlickDateParseError.OutOfRange -> stringResource(R.string.klick_date_error_out_of_range)
}

internal fun resolveKlickDateCellStateDescription(
    isToday: Boolean,
    isSelected: Boolean,
    isRangeStart: Boolean,
    isRangeEnd: Boolean,
    isInRange: Boolean,
    todayLabel: String,
    selectedLabel: String,
    rangeStartLabel: String,
    rangeEndLabel: String,
    inRangeLabel: String,
): String? {
    val parts = buildList {
        if (isToday) add(todayLabel)
        when {
            isRangeStart && isRangeEnd -> add(selectedLabel)
            isRangeStart -> add(rangeStartLabel)
            isRangeEnd -> add(rangeEndLabel)
            isInRange -> add(inRangeLabel)
            isSelected -> add(selectedLabel)
        }
    }
    return parts.takeIf { it.isNotEmpty() }?.joinToString(separator = ", ")
}

@Composable
fun KlickDatePicker(
    selectedDate: KlickDate?,
    onDateSelected: (KlickDate) -> Unit,
    modifier: Modifier = Modifier,
    initialYearMonth: KlickYearMonth = selectedDate?.yearMonth ?: KlickYearMonth.current(),
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
    firstDayOfWeek: KlickDayOfWeek = KlickDayOfWeek.Monday,
    accent: KlickAccent = KlickAccent.Primary,
    today: KlickDate = KlickDate.today(),
    shadowEnabled: Boolean = true,
    displayMode: KlickDatePickerDisplayMode? = null,
    onDisplayModeChange: ((KlickDatePickerDisplayMode) -> Unit)? = null,
    showModeToggle: Boolean = true,
) {
    var displayedMonth by remember(initialYearMonth) {
        mutableStateOf(clampKlickYearMonth(initialYearMonth, minDate, maxDate))
    }
    var internalMode by remember { mutableStateOf(KlickDatePickerDisplayMode.Picker) }
    val activeMode = displayMode ?: internalMode
    fun setMode(next: KlickDatePickerDisplayMode) {
        if (onDisplayModeChange != null) {
            onDisplayModeChange(next)
        } else {
            internalMode = next
        }
    }

    KlickDatePickerContainer(
        displayedMonth = displayedMonth,
        onDisplayedMonthChange = { displayedMonth = it },
        selectedDate = selectedDate,
        onDateSelected = onDateSelected,
        displayMode = activeMode,
        onDisplayModeChange = ::setMode,
        showModeToggle = showModeToggle,
        onInputValidityChange = null,
        modifier = modifier,
        minDate = minDate,
        maxDate = maxDate,
        firstDayOfWeek = firstDayOfWeek,
        accent = accent,
        today = today,
        shadowEnabled = shadowEnabled,
    )
}

@Composable
private fun KlickDatePickerContainer(
    displayedMonth: KlickYearMonth,
    onDisplayedMonthChange: (KlickYearMonth) -> Unit,
    selectedDate: KlickDate?,
    onDateSelected: (KlickDate) -> Unit,
    displayMode: KlickDatePickerDisplayMode,
    onDisplayModeChange: (KlickDatePickerDisplayMode) -> Unit,
    showModeToggle: Boolean,
    onInputValidityChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
    firstDayOfWeek: KlickDayOfWeek = KlickDayOfWeek.Monday,
    accent: KlickAccent = KlickAccent.Primary,
    today: KlickDate = KlickDate.today(),
    shadowEnabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    var inputText by remember { mutableStateOf(selectedDate?.formatIso().orEmpty()) }
    var hasEditedInput by remember { mutableStateOf(false) }

    LaunchedEffect(displayMode) {
        if (displayMode == KlickDatePickerDisplayMode.Input) {
            inputText = selectedDate?.formatIso().orEmpty()
            hasEditedInput = false
        } else {
            onInputValidityChange?.invoke(true)
        }
    }

    LaunchedEffect(selectedDate) {
        val currentParsed = parseKlickDateInput(inputText, minDate, maxDate)
        if (selectedDate != null && currentParsed.date != selectedDate) {
            inputText = selectedDate.formatIso()
            hasEditedInput = false
        }
    }

    val parsed = remember(inputText, minDate, maxDate) {
        parseKlickDateInput(inputText, minDate, maxDate)
    }

    LaunchedEffect(displayMode, parsed.isValid) {
        if (displayMode == KlickDatePickerDisplayMode.Input) {
            onInputValidityChange?.invoke(parsed.isValid)
        } else {
            onInputValidityChange?.invoke(true)
        }
    }

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.medium,
        backgroundColor = colors.surface,
        borderColor = colors.outline,
        shadowEnabled = shadowEnabled,
        contentPadding = PaddingValues(spacing.gutterMd),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            if (showModeToggle) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val headerText = when {
                        displayMode == KlickDatePickerDisplayMode.Input -> stringResource(R.string.klick_date_input_label)
                        selectedDate != null -> selectedDate.formatIso()
                        else -> stringResource(R.string.klick_select_date)
                    }
                    KlickText(
                        text = headerText,
                        style = KlickTextStyle.TitleMedium,
                        color = if (selectedDate != null || displayMode == KlickDatePickerDisplayMode.Input) {
                            colors.onSurface
                        } else {
                            colors.onSurfaceMuted
                        },
                        fontFamily = if (displayMode == KlickDatePickerDisplayMode.Picker && selectedDate != null) {
                            FontFamily.Monospace
                        } else {
                            null
                        },
                        fontFeatureSettings = "tnum",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    KlickIconButton(
                        icon = if (displayMode == KlickDatePickerDisplayMode.Input) {
                            KlickIcons.GridView
                        } else {
                            KlickIcons.Edit
                        },
                        contentDescription = stringResource(
                            if (displayMode == KlickDatePickerDisplayMode.Input) {
                                R.string.klick_date_switch_to_picker
                            } else {
                                R.string.klick_date_switch_to_input
                            },
                        ),
                        size = 34.dp,
                        iconSize = 18.dp,
                        onClick = {
                            onDisplayModeChange(
                                if (displayMode == KlickDatePickerDisplayMode.Input) {
                                    KlickDatePickerDisplayMode.Picker
                                } else {
                                    KlickDatePickerDisplayMode.Input
                                },
                            )
                        },
                    )
                }
            }

            KlickShadowSafeAnimatedContent(
                targetState = displayMode,
                transitionSpec = {
                    fadeIn(animationSpec = KlickMotion.stateSwitchSpec()) togetherWith
                        fadeOut(animationSpec = KlickMotion.stateSwitchSpec())
                },
                label = "klickDatePickerDisplayMode",
            ) { mode ->
                if (mode == KlickDatePickerDisplayMode.Input) {
                    val showError = (hasEditedInput || inputText.isNotEmpty()) && !parsed.isValid
                    val errorText = if (showError) resolveKlickDateParseErrorText(parsed.error) else null
                    val rangeHint = remember(minDate, maxDate) {
                        when {
                            minDate != null && maxDate != null -> "${minDate.formatIso()} ~ ${maxDate.formatIso()}"
                            minDate != null -> ">= ${minDate.formatIso()}"
                            maxDate != null -> "<= ${maxDate.formatIso()}"
                            else -> null
                        }
                    }
                    KlickTextField(
                        value = inputText,
                        onValueChange = { raw ->
                            val sanitized = sanitizeKlickDateTextInput(raw)
                            inputText = sanitized
                            hasEditedInput = true
                            val result = parseKlickDateInput(sanitized, minDate, maxDate)
                            val validDate = result.date
                            if (validDate != null) {
                                onDisplayedMonthChange(
                                    clampKlickYearMonth(validDate.yearMonth, minDate, maxDate),
                                )
                                onDateSelected(validDate)
                            }
                        },
                        placeholder = stringResource(R.string.klick_date_input_placeholder),
                        supportingText = errorText ?: rangeHint,
                        isError = showError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            imeAction = ImeAction.Done,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    KlickCalendarPanelBody(
                        displayedMonth = displayedMonth,
                        onDisplayedMonthChange = onDisplayedMonthChange,
                        selectedDate = selectedDate,
                        rangeStart = null,
                        rangeEnd = null,
                        onDateClick = onDateSelected,
                        minDate = minDate,
                        maxDate = maxDate,
                        firstDayOfWeek = firstDayOfWeek,
                        accent = accent,
                        today = today,
                    )
                }
            }
        }
    }
}

@Composable
fun KlickDateRangePicker(
    startDate: KlickDate?,
    endDate: KlickDate?,
    onRangeSelected: (start: KlickDate?, end: KlickDate?) -> Unit,
    modifier: Modifier = Modifier,
    initialYearMonth: KlickYearMonth = startDate?.yearMonth ?: KlickYearMonth.current(),
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
    firstDayOfWeek: KlickDayOfWeek = KlickDayOfWeek.Monday,
    swapIfBeforeStart: Boolean = false,
    accent: KlickAccent = KlickAccent.Primary,
    today: KlickDate = KlickDate.today(),
    shadowEnabled: Boolean = true,
    displayMode: KlickDatePickerDisplayMode? = null,
    onDisplayModeChange: ((KlickDatePickerDisplayMode) -> Unit)? = null,
    showModeToggle: Boolean = true,
) {
    var displayedMonth by remember(initialYearMonth) {
        mutableStateOf(clampKlickYearMonth(initialYearMonth, minDate, maxDate))
    }
    var internalMode by remember { mutableStateOf(KlickDatePickerDisplayMode.Picker) }
    val activeMode = displayMode ?: internalMode
    fun setMode(next: KlickDatePickerDisplayMode) {
        if (onDisplayModeChange != null) {
            onDisplayModeChange(next)
        } else {
            internalMode = next
        }
    }

    KlickDateRangePickerContainer(
        displayedMonth = displayedMonth,
        onDisplayedMonthChange = { displayedMonth = it },
        startDate = startDate,
        endDate = endDate,
        onRangeSelected = onRangeSelected,
        displayMode = activeMode,
        onDisplayModeChange = ::setMode,
        showModeToggle = showModeToggle,
        onInputValidityChange = null,
        modifier = modifier,
        minDate = minDate,
        maxDate = maxDate,
        firstDayOfWeek = firstDayOfWeek,
        swapIfBeforeStart = swapIfBeforeStart,
        accent = accent,
        today = today,
        shadowEnabled = shadowEnabled,
    )
}

@Composable
private fun KlickDateRangePickerContainer(
    displayedMonth: KlickYearMonth,
    onDisplayedMonthChange: (KlickYearMonth) -> Unit,
    startDate: KlickDate?,
    endDate: KlickDate?,
    onRangeSelected: (start: KlickDate?, end: KlickDate?) -> Unit,
    displayMode: KlickDatePickerDisplayMode,
    onDisplayModeChange: (KlickDatePickerDisplayMode) -> Unit,
    showModeToggle: Boolean,
    onInputValidityChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
    firstDayOfWeek: KlickDayOfWeek = KlickDayOfWeek.Monday,
    swapIfBeforeStart: Boolean = false,
    accent: KlickAccent = KlickAccent.Primary,
    today: KlickDate = KlickDate.today(),
    shadowEnabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    var startText by remember { mutableStateOf(startDate?.formatIso().orEmpty()) }
    var endText by remember { mutableStateOf(endDate?.formatIso().orEmpty()) }
    var editedStart by remember { mutableStateOf(false) }
    var editedEnd by remember { mutableStateOf(false) }

    LaunchedEffect(displayMode) {
        if (displayMode == KlickDatePickerDisplayMode.Input) {
            startText = startDate?.formatIso().orEmpty()
            endText = endDate?.formatIso().orEmpty()
            editedStart = false
            editedEnd = false
        } else {
            onInputValidityChange?.invoke(true)
        }
    }

    LaunchedEffect(startDate, endDate) {
        if (startDate == null && endDate == null) {
            startText = ""
            endText = ""
            editedStart = false
            editedEnd = false
        }
    }

    val rangeParsed = remember(startText, endText, minDate, maxDate) {
        parseKlickDateRangeInput(startText, endText, minDate, maxDate)
    }

    LaunchedEffect(displayMode, rangeParsed.isValid) {
        if (displayMode == KlickDatePickerDisplayMode.Input) {
            onInputValidityChange?.invoke(rangeParsed.isValid)
        } else {
            onInputValidityChange?.invoke(true)
        }
    }

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.medium,
        backgroundColor = colors.surface,
        borderColor = colors.outline,
        shadowEnabled = shadowEnabled,
        contentPadding = PaddingValues(spacing.gutterMd),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            if (showModeToggle) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val summaryText = when {
                        displayMode == KlickDatePickerDisplayMode.Input -> stringResource(R.string.klick_select_date_range)
                        startDate != null && endDate != null -> "${startDate.formatIso()} ~ ${endDate.formatIso()}"
                        startDate != null -> "${startDate.formatIso()} ~ ..."
                        else -> stringResource(R.string.klick_select_date_range)
                    }
                    KlickText(
                        text = summaryText,
                        style = KlickTextStyle.TitleMedium,
                        color = if (startDate != null || displayMode == KlickDatePickerDisplayMode.Input) {
                            colors.onSurface
                        } else {
                            colors.onSurfaceMuted
                        },
                        fontFamily = if (displayMode == KlickDatePickerDisplayMode.Picker && startDate != null) {
                            FontFamily.Monospace
                        } else {
                            null
                        },
                        fontFeatureSettings = "tnum",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    KlickIconButton(
                        icon = if (displayMode == KlickDatePickerDisplayMode.Input) {
                            KlickIcons.GridView
                        } else {
                            KlickIcons.Edit
                        },
                        contentDescription = stringResource(
                            if (displayMode == KlickDatePickerDisplayMode.Input) {
                                R.string.klick_date_switch_to_picker
                            } else {
                                R.string.klick_date_switch_to_input
                            },
                        ),
                        size = 34.dp,
                        iconSize = 18.dp,
                        onClick = {
                            onDisplayModeChange(
                                if (displayMode == KlickDatePickerDisplayMode.Input) {
                                    KlickDatePickerDisplayMode.Picker
                                } else {
                                    KlickDatePickerDisplayMode.Input
                                },
                            )
                        },
                    )
                }
            }

            KlickShadowSafeAnimatedContent(
                targetState = displayMode,
                transitionSpec = {
                    fadeIn(animationSpec = KlickMotion.stateSwitchSpec()) togetherWith
                        fadeOut(animationSpec = KlickMotion.stateSwitchSpec())
                },
                label = "klickDateRangeDisplayMode",
            ) { mode ->
                if (mode == KlickDatePickerDisplayMode.Input) {
                    val showStartError = (editedStart || startText.isNotEmpty()) && rangeParsed.startError != null
                    val showEndError = (editedEnd || endText.isNotEmpty()) &&
                        (rangeParsed.endError != null || rangeParsed.orderError)
                    val startErrorText = if (showStartError) {
                        resolveKlickDateParseErrorText(rangeParsed.startError)
                    } else {
                        null
                    }
                    val endErrorText = when {
                        !showEndError -> null
                        rangeParsed.endError != null -> resolveKlickDateParseErrorText(rangeParsed.endError)
                        rangeParsed.orderError -> stringResource(R.string.klick_date_error_range_order)
                        else -> null
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    ) {
                        KlickTextField(
                            value = startText,
                            onValueChange = { raw ->
                                val sanitized = sanitizeKlickDateTextInput(raw)
                                startText = sanitized
                                editedStart = true
                                val res = parseKlickDateRangeInput(sanitized, endText, minDate, maxDate)
                                if (res.isValid) {
                                    val s = res.start!!
                                    onDisplayedMonthChange(clampKlickYearMonth(s.yearMonth, minDate, maxDate))
                                    onRangeSelected(s, res.end)
                                }
                            },
                            label = stringResource(R.string.klick_date_input_start_label),
                            placeholder = stringResource(R.string.klick_date_input_placeholder),
                            supportingText = startErrorText,
                            isError = showStartError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Ascii,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        KlickTextField(
                            value = endText,
                            onValueChange = { raw ->
                                val sanitized = sanitizeKlickDateTextInput(raw)
                                endText = sanitized
                                editedEnd = true
                                val res = parseKlickDateRangeInput(startText, sanitized, minDate, maxDate)
                                if (res.isValid) {
                                    onRangeSelected(res.start, res.end)
                                }
                            },
                            label = stringResource(R.string.klick_date_input_end_label),
                            placeholder = stringResource(R.string.klick_date_input_placeholder),
                            supportingText = endErrorText,
                            isError = showEndError,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Ascii,
                                imeAction = ImeAction.Done,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    KlickCalendarPanelBody(
                        displayedMonth = displayedMonth,
                        onDisplayedMonthChange = onDisplayedMonthChange,
                        selectedDate = null,
                        rangeStart = startDate,
                        rangeEnd = endDate,
                        onDateClick = { clicked ->
                            val updated = resolveKlickDateRangeSelection(
                                currentStart = startDate,
                                currentEnd = endDate,
                                clickedDate = clicked,
                                swapIfBeforeStart = swapIfBeforeStart,
                            )
                            onRangeSelected(updated.start, updated.end)
                        },
                        minDate = minDate,
                        maxDate = maxDate,
                        firstDayOfWeek = firstDayOfWeek,
                        accent = accent,
                        today = today,
                    )
                }
            }
        }
    }
}

@Composable
fun KlickDatePickerDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: (KlickDate) -> Unit,
    modifier: Modifier = Modifier,
    initialSelectedDate: KlickDate? = null,
    title: String? = null,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
    firstDayOfWeek: KlickDayOfWeek = KlickDayOfWeek.Monday,
    accent: KlickAccent = KlickAccent.Primary,
    today: KlickDate = KlickDate.today(),
    confirmText: String? = null,
    dismissText: String? = null,
    showTodayButton: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    initialDisplayMode: KlickDatePickerDisplayMode = KlickDatePickerDisplayMode.Picker,
    showModeToggle: Boolean = true,
) {
    var draftDate by remember { mutableStateOf(initialSelectedDate) }
    var displayMode by remember { mutableStateOf(initialDisplayMode) }
    var isInputValid by remember { mutableStateOf(true) }
    var displayedMonth by remember {
        mutableStateOf(
            clampKlickYearMonth(
                initialSelectedDate?.yearMonth ?: today.yearMonth,
                minDate,
                maxDate,
            ),
        )
    }

    LaunchedEffect(visible, initialSelectedDate, today, minDate, maxDate, initialDisplayMode) {
        if (visible) {
            draftDate = initialSelectedDate
            displayMode = initialDisplayMode
            isInputValid = initialDisplayMode == KlickDatePickerDisplayMode.Picker ||
                (initialSelectedDate != null && isKlickDateEnabled(initialSelectedDate, minDate, maxDate))
            displayedMonth = clampKlickYearMonth(
                initialSelectedDate?.yearMonth ?: today.yearMonth,
                minDate,
                maxDate,
            )
        }
    }

    val resolvedTitle = title ?: stringResource(R.string.klick_select_date)
    val resolvedConfirm = confirmText ?: stringResource(R.string.klick_confirm)
    val resolvedDismiss = dismissText ?: stringResource(R.string.klick_cancel)
    val todayLabel = stringResource(R.string.klick_today)
    val todayEnabled = isKlickDateEnabled(today, minDate, maxDate)
    val confirmEnabled = (displayMode == KlickDatePickerDisplayMode.Picker || isInputValid) &&
        draftDate?.let { isKlickDateEnabled(it, minDate, maxDate) } == true

    KlickModalDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = resolvedTitle,
        subtitle = draftDate?.formatIso(),
        modifier = modifier,
        dismissOnClickOutside = dismissOnClickOutside,
        maxWidth = 400.dp,
        maxHeight = 620.dp,
        footer = {
            if (showTodayButton) {
                KlickButton(
                    text = todayLabel,
                    variant = KlickButtonVariant.Ghost,
                    enabled = todayEnabled,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    onClick = {
                        draftDate = today
                        isInputValid = true
                        displayedMonth = clampKlickYearMonth(today.yearMonth, minDate, maxDate)
                    },
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            KlickButton(
                text = resolvedDismiss,
                variant = KlickButtonVariant.Surface,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                onClick = onDismissRequest,
            )
            KlickButton(
                text = resolvedConfirm,
                variant = KlickButtonVariant.Accent,
                accent = accent,
                enabled = confirmEnabled,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                onClick = {
                    val chosen = draftDate ?: return@KlickButton
                    onConfirm(chosen)
                    onDismissRequest()
                },
            )
        },
    ) {
        KlickDatePickerContainer(
            displayedMonth = displayedMonth,
            onDisplayedMonthChange = { displayedMonth = it },
            selectedDate = draftDate,
            onDateSelected = { draftDate = it },
            displayMode = displayMode,
            onDisplayModeChange = { displayMode = it },
            showModeToggle = showModeToggle,
            onInputValidityChange = { isInputValid = it },
            minDate = minDate,
            maxDate = maxDate,
            firstDayOfWeek = firstDayOfWeek,
            accent = accent,
            today = today,
            shadowEnabled = false,
        )
    }
}

@Composable
fun KlickDateRangePickerDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: (start: KlickDate, end: KlickDate) -> Unit,
    modifier: Modifier = Modifier,
    initialStartDate: KlickDate? = null,
    initialEndDate: KlickDate? = null,
    title: String? = null,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
    firstDayOfWeek: KlickDayOfWeek = KlickDayOfWeek.Monday,
    swapIfBeforeStart: Boolean = false,
    accent: KlickAccent = KlickAccent.Primary,
    today: KlickDate = KlickDate.today(),
    confirmText: String? = null,
    dismissText: String? = null,
    dismissOnClickOutside: Boolean = true,
    initialDisplayMode: KlickDatePickerDisplayMode = KlickDatePickerDisplayMode.Picker,
    showModeToggle: Boolean = true,
) {
    var draftStart by remember { mutableStateOf(initialStartDate) }
    var draftEnd by remember { mutableStateOf(initialEndDate) }
    var displayMode by remember { mutableStateOf(initialDisplayMode) }
    var isInputValid by remember { mutableStateOf(true) }
    var displayedMonth by remember {
        mutableStateOf(
            clampKlickYearMonth(
                initialStartDate?.yearMonth ?: today.yearMonth,
                minDate,
                maxDate,
            ),
        )
    }

    LaunchedEffect(visible, initialStartDate, initialEndDate, today, minDate, maxDate, initialDisplayMode) {
        if (visible) {
            val normalized = normalizeKlickDateRange(initialStartDate, initialEndDate)
            draftStart = normalized.start
            draftEnd = normalized.end
            displayMode = initialDisplayMode
            isInputValid = initialDisplayMode == KlickDatePickerDisplayMode.Picker ||
                (normalized.start != null && normalized.end != null)
            displayedMonth = clampKlickYearMonth(
                normalized.start?.yearMonth ?: today.yearMonth,
                minDate,
                maxDate,
            )
        }
    }

    val resolvedTitle = title ?: stringResource(R.string.klick_select_date_range)
    val resolvedConfirm = confirmText ?: stringResource(R.string.klick_confirm)
    val resolvedDismiss = dismissText ?: stringResource(R.string.klick_cancel)
    val clearLabel = stringResource(R.string.klick_clear)
    val subtitleText = when {
        draftStart != null && draftEnd != null -> "${draftStart?.formatIso()} ~ ${draftEnd?.formatIso()}"
        draftStart != null -> "${draftStart?.formatIso()} ~ ..."
        else -> null
    }
    val canConfirm = (displayMode == KlickDatePickerDisplayMode.Picker || isInputValid) &&
        draftStart != null &&
        draftEnd != null

    KlickModalDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = resolvedTitle,
        subtitle = subtitleText,
        modifier = modifier,
        dismissOnClickOutside = dismissOnClickOutside,
        maxWidth = 400.dp,
        maxHeight = 620.dp,
        footer = {
            KlickButton(
                text = clearLabel,
                variant = KlickButtonVariant.Ghost,
                enabled = draftStart != null || draftEnd != null,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                onClick = {
                    draftStart = null
                    draftEnd = null
                },
            )
            Spacer(modifier = Modifier.weight(1f))
            KlickButton(
                text = resolvedDismiss,
                variant = KlickButtonVariant.Surface,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                onClick = onDismissRequest,
            )
            KlickButton(
                text = resolvedConfirm,
                variant = KlickButtonVariant.Accent,
                accent = accent,
                enabled = canConfirm,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                onClick = {
                    val start = draftStart ?: return@KlickButton
                    val end = draftEnd ?: return@KlickButton
                    onConfirm(start, end)
                    onDismissRequest()
                },
            )
        },
    ) {
        KlickDateRangePickerContainer(
            displayedMonth = displayedMonth,
            onDisplayedMonthChange = { displayedMonth = it },
            startDate = draftStart,
            endDate = draftEnd,
            onRangeSelected = { s, e ->
                draftStart = s
                draftEnd = e
            },
            displayMode = displayMode,
            onDisplayModeChange = { displayMode = it },
            showModeToggle = showModeToggle,
            onInputValidityChange = { isInputValid = it },
            minDate = minDate,
            maxDate = maxDate,
            firstDayOfWeek = firstDayOfWeek,
            swapIfBeforeStart = swapIfBeforeStart,
            accent = accent,
            today = today,
            shadowEnabled = false,
        )
    }
}

@Composable
private fun KlickCalendarPanelBody(
    displayedMonth: KlickYearMonth,
    onDisplayedMonthChange: (KlickYearMonth) -> Unit,
    selectedDate: KlickDate?,
    rangeStart: KlickDate?,
    rangeEnd: KlickDate?,
    onDateClick: (KlickDate) -> Unit,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
    firstDayOfWeek: KlickDayOfWeek = KlickDayOfWeek.Monday,
    accent: KlickAccent = KlickAccent.Primary,
    today: KlickDate = KlickDate.today(),
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val accentColor = accent.resolve(colors)
    val rangeBandColor = accentColor.copy(alpha = if (colors.isDark) 0.24f else 0.22f)

    var isYearPickerVisible by remember { mutableStateOf(false) }

    val prevMonth = displayedMonth.minusMonths(1)
    val nextMonth = displayedMonth.plusMonths(1)
    val canPrev = canNavigateKlickMonth(prevMonth, minDate, maxDate)
    val canNext = canNavigateKlickMonth(nextMonth, minDate, maxDate)

    val yearArrowRotation by animateFloatAsState(
        targetValue = if (isYearPickerVisible) 180f else 0f,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickCalendarYearArrow",
    )

    val orderedWeekdays = remember(firstDayOfWeek) {
        KlickDayOfWeek.orderedFrom(firstDayOfWeek)
    }
    val cells = remember(
        displayedMonth,
        firstDayOfWeek,
        today,
        selectedDate,
        rangeStart,
        rangeEnd,
        minDate,
        maxDate,
    ) {
        buildKlickCalendarMonthGrid(
            yearMonth = displayedMonth,
            firstDayOfWeek = firstDayOfWeek,
            today = today,
            selectedDate = selectedDate,
            rangeStart = rangeStart,
            rangeEnd = rangeEnd,
            minDate = minDate,
            maxDate = maxDate,
        )
    }
    val normalizedRange = remember(rangeStart, rangeEnd) {
        normalizeKlickDateRange(rangeStart, rangeEnd)
    }
    val hasMultiDayRange = normalizedRange.start != null &&
        normalizedRange.end != null &&
        normalizedRange.start != normalizedRange.end

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
    ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                KlickIconButton(
                    icon = KlickIcons.ChevronRight,
                    contentDescription = stringResource(R.string.klick_previous_month),
                    enabled = !isYearPickerVisible && canPrev,
                    size = 34.dp,
                    iconSize = 18.dp,
                    onClick = { onDisplayedMonthChange(prevMonth) },
                    modifier = Modifier.graphicsLayer {
                        rotationZ = if (isRtl) 0f else 180f
                    },
                )

                val selectorBg = if (isYearPickerVisible) accentColor else colors.surfaceSubtle
                val selectorContent = colors.contentColorFor(selectorBg)
                val yearPickerStateDesc = stringResource(
                    if (isYearPickerVisible) {
                        R.string.klick_year_picker_expanded
                    } else {
                        R.string.klick_year_picker_collapsed
                    },
                )
                KlickSurface(
                    modifier = Modifier.semantics { stateDescription = yearPickerStateDesc },
                    shape = KlickTheme.shapes.small,
                    backgroundColor = selectorBg,
                    contentColor = selectorContent,
                    borderColor = colors.borderColorFor(selectorBg),
                    shadowEnabled = true,
                    onClick = { isYearPickerVisible = !isYearPickerVisible },
                    role = Role.Button,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        KlickText(
                            text = stringResource(
                                R.string.klick_year_month_format,
                                displayedMonth.year,
                                displayedMonth.month,
                            ),
                            style = KlickTextStyle.TitleMedium,
                            color = selectorContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        KlickIcon(
                            imageVector = KlickIcons.KeyboardArrowDown,
                            contentDescription = null,
                            tint = selectorContent,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer { rotationZ = yearArrowRotation },
                        )
                    }
                }

                KlickIconButton(
                    icon = KlickIcons.ChevronRight,
                    contentDescription = stringResource(R.string.klick_next_month),
                    enabled = !isYearPickerVisible && canNext,
                    size = 34.dp,
                    iconSize = 18.dp,
                    onClick = { onDisplayedMonthChange(nextMonth) },
                    modifier = Modifier.graphicsLayer {
                        rotationZ = if (isRtl) 180f else 0f
                    },
                )
            }

            KlickShadowSafeAnimatedContent(
                targetState = isYearPickerVisible,
                transitionSpec = {
                    fadeIn(animationSpec = KlickMotion.stateSwitchSpec()) togetherWith
                        fadeOut(animationSpec = KlickMotion.stateSwitchSpec())
                },
                label = "klickCalendarBodyMode",
            ) { showYears ->
                if (showYears) {
                    val yearRange = remember(displayedMonth.year, minDate, maxDate) {
                        resolveKlickYearGridRange(
                            anchorYear = displayedMonth.year,
                            minDate = minDate,
                            maxDate = maxDate,
                        )
                    }
                    val years = remember(yearRange) { yearRange.toList() }
                    val selectedYearIndex = years.indexOf(displayedMonth.year).coerceAtLeast(0)
                    val gridState = rememberLazyGridState(
                        initialFirstVisibleItemIndex = (selectedYearIndex - 3).coerceAtLeast(0),
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        state = gridState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(288.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(
                            end = elevation.shadowOffset,
                            bottom = elevation.shadowOffset,
                        ),
                    ) {
                        items(years, key = { it }) { year ->
                            val isSelectedYear = year == displayedMonth.year
                            val bg = if (isSelectedYear) accentColor else colors.surfaceSubtle
                            val fg = colors.contentColorFor(bg)
                            KlickSurface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics { selected = isSelectedYear },
                                shape = KlickTheme.shapes.small,
                                backgroundColor = bg,
                                contentColor = fg,
                                borderColor = colors.borderColorFor(bg),
                                shadowEnabled = isSelectedYear,
                                onClick = {
                                    onDisplayedMonthChange(
                                        clampKlickYearMonth(
                                            targetMonth = KlickYearMonth(year, displayedMonth.month),
                                            minDate = minDate,
                                            maxDate = maxDate,
                                        ),
                                    )
                                    isYearPickerVisible = false
                                },
                                role = Role.Button,
                                contentPadding = PaddingValues(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                KlickText(
                                    text = year.toString(),
                                    style = KlickTextStyle.LabelLarge,
                                    color = fg,
                                    fontFamily = FontFamily.Monospace,
                                    fontFeatureSettings = "tnum",
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            orderedWeekdays.forEach { dayOfWeek ->
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    KlickText(
                                        text = stringResource(dayOfWeek.shortLabelRes()),
                                        style = KlickTextStyle.LabelSmall,
                                        color = colors.onSurfaceMuted,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }

                        for (rowIndex in 0 until 6) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                for (colIndex in 0 until 7) {
                                    val cell = cells[rowIndex * 7 + colIndex]
                                    KlickCalendarDayCell(
                                        cell = cell,
                                        accentColor = accentColor,
                                        rangeBandColor = rangeBandColor,
                                        hasMultiDayRange = hasMultiDayRange,
                                        onClick = {
                                            onDateClick(cell.date)
                                            if (!cell.isCurrentMonth) {
                                                onDisplayedMonthChange(cell.date.yearMonth)
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp),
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
private fun KlickCalendarDayCell(
    cell: KlickCalendarCell,
    accentColor: Color,
    rangeBandColor: Color,
    hasMultiDayRange: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val pressProgress = rememberKlickPressProgress(
        interactionSource = interactionSource,
        enabled = cell.isEnabled && !cell.isSelected,
    )

    val dayText = cell.date.dayOfMonth.toString()
    val dateDescription = cell.date.formatIso()
    val cellStateDescription = resolveKlickDateCellStateDescription(
        isToday = cell.isToday,
        isSelected = cell.isSelected,
        isRangeStart = cell.isRangeStart,
        isRangeEnd = cell.isRangeEnd,
        isInRange = cell.isInRange,
        todayLabel = stringResource(R.string.klick_today),
        selectedLabel = stringResource(R.string.klick_selected),
        rangeStartLabel = stringResource(R.string.klick_range_start),
        rangeEndLabel = stringResource(R.string.klick_range_end),
        inRangeLabel = stringResource(R.string.klick_range_in_range),
    )
    val cellSemanticsModifier = Modifier.semantics {
        contentDescription = dateDescription
        selected = cell.isSelected
        if (cellStateDescription != null) {
            stateDescription = cellStateDescription
        }
        if (!cell.isEnabled) {
            disabled()
        }
    }

    Box(
        modifier = modifier.drawBehind {
            if (!hasMultiDayRange) return@drawBehind
            val bandHeight = 32.dp.toPx().coerceAtMost(size.height)
            val bandTop = (size.height - bandHeight) * 0.5f
            val isRtl = layoutDirection == LayoutDirection.Rtl
            when {
                cell.isInRange -> drawRect(
                    color = rangeBandColor,
                    topLeft = Offset(0f, bandTop),
                    size = Size(size.width, bandHeight),
                )

                cell.isRangeStart && !cell.isRangeEnd -> {
                    val left = if (isRtl) 0f else size.width * 0.5f
                    drawRect(
                        color = rangeBandColor,
                        topLeft = Offset(left, bandTop),
                        size = Size(size.width * 0.5f, bandHeight),
                    )
                }

                cell.isRangeEnd && !cell.isRangeStart -> {
                    val left = if (isRtl) size.width * 0.5f else 0f
                    drawRect(
                        color = rangeBandColor,
                        topLeft = Offset(left, bandTop),
                        size = Size(size.width * 0.5f, bandHeight),
                    )
                }
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        if (cell.isSelected) {
            val selectedContentColor = if (cell.isEnabled) {
                colors.contentColorFor(accentColor)
            } else {
                colors.onSurfaceDisabled
            }
            KlickSurface(
                modifier = Modifier
                    .size(36.dp)
                    .then(cellSemanticsModifier),
                shape = KlickTheme.shapes.small,
                backgroundColor = if (cell.isEnabled) accentColor else colors.disabledContainer,
                contentColor = selectedContentColor,
                borderColor = if (cell.isEnabled) colors.borderColorFor(accentColor) else colors.outlineDisabled,
                shadowEnabled = cell.isEnabled,
                enabled = cell.isEnabled,
                onClick = if (cell.isEnabled) onClick else null,
                role = Role.Button,
                contentAlignment = Alignment.Center,
            ) {
                KlickText(
                    text = dayText,
                    style = KlickTextStyle.LabelMedium,
                    color = selectedContentColor,
                    fontFamily = FontFamily.Monospace,
                    fontFeatureSettings = "tnum",
                )
            }
        } else {
            val baseBg = when {
                !cell.isEnabled -> Color.Transparent
                cell.isToday && cell.isCurrentMonth -> colors.surfaceSubtle
                else -> Color.Transparent
            }
            val pressedTint = if (pressProgress.value > 0f && cell.isEnabled) {
                colors.surfaceSubtle.copy(alpha = pressProgress.value)
            } else {
                Color.Transparent
            }
            val dayBg = if (pressedTint.alpha > 0f && baseBg == Color.Transparent) pressedTint else baseBg
            val textColor = when {
                !cell.isEnabled -> colors.onSurfaceDisabled
                !cell.isCurrentMonth -> colors.onSurfaceMuted.copy(alpha = 0.65f)
                else -> colors.onSurface
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color = dayBg, shape = KlickTheme.shapes.small)
                    .then(
                        when {
                            cell.isEnabled && isFocused -> Modifier.border(
                                width = maxOf(elevation.borderWidth, 2.dp),
                                color = colors.outlineFocus,
                                shape = KlickTheme.shapes.small,
                            )
                            cell.isToday -> Modifier.border(
                                width = elevation.borderWidth,
                                color = if (cell.isEnabled) colors.outlineFocus else colors.outlineDisabled,
                                shape = KlickTheme.shapes.small,
                            )
                            else -> Modifier
                        },
                    )
                    .clip(KlickTheme.shapes.small)
                    .then(cellSemanticsModifier)
                    .then(
                        if (cell.isEnabled) {
                            Modifier.clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Button,
                                onClick = onClick,
                            )
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    KlickText(
                        text = dayText,
                        style = KlickTextStyle.LabelMedium,
                        color = textColor,
                        fontFamily = FontFamily.Monospace,
                        fontFeatureSettings = "tnum",
                    )
                }
            }
        }
    }
}

private fun KlickDayOfWeek.shortLabelRes(): Int = when (this) {
    KlickDayOfWeek.Monday -> R.string.klick_weekday_mon_short
    KlickDayOfWeek.Tuesday -> R.string.klick_weekday_tue_short
    KlickDayOfWeek.Wednesday -> R.string.klick_weekday_wed_short
    KlickDayOfWeek.Thursday -> R.string.klick_weekday_thu_short
    KlickDayOfWeek.Friday -> R.string.klick_weekday_fri_short
    KlickDayOfWeek.Saturday -> R.string.klick_weekday_sat_short
    KlickDayOfWeek.Sunday -> R.string.klick_weekday_sun_short
}

@Preview(name = "KlickDatePicker Light", showBackground = true)
@Composable
private fun KlickDatePickerLightPreview() {
    KlickDatePickerPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickDatePicker Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickDatePickerDarkPreview() {
    KlickDatePickerPreviewContent(darkTheme = true)
}

@Composable
private fun KlickDatePickerPreviewContent(darkTheme: Boolean) {
    val anchorToday = KlickDate(2026, 12, 12)
    var selectedDate by remember { mutableStateOf(KlickDate(2026, 12, 18)) }
    var rangeStart by remember { mutableStateOf<KlickDate?>(KlickDate(2026, 12, 8)) }
    var rangeEnd by remember { mutableStateOf<KlickDate?>(KlickDate(2026, 12, 15)) }

    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickDatePicker(
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it },
                initialYearMonth = KlickYearMonth(2026, 12),
                today = anchorToday,
                accent = KlickAccent.Yellow,
            )
            KlickDateRangePicker(
                startDate = rangeStart,
                endDate = rangeEnd,
                onRangeSelected = { start, end ->
                    rangeStart = start
                    rangeEnd = end
                },
                initialYearMonth = KlickYearMonth(2026, 12),
                today = anchorToday,
                accent = KlickAccent.Mint,
            )
        }
    }
}
