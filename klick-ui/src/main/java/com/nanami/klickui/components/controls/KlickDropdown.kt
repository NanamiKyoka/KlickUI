package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.overlays.calculateKlickPopupMenuPosition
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

internal fun matchesKlickDropdownQuery(
    label: String,
    query: String,
): Boolean {
    val normalized = query.trim()
    if (normalized.isEmpty()) return true
    return label.contains(normalized, ignoreCase = true)
}

internal fun <T> filterKlickDropdownOptions(
    options: List<T>,
    query: String,
    predicate: (T, String) -> Boolean,
): List<T> {
    if (query.isBlank()) return options
    return options.filter { predicate(it, query) }
}

internal fun <T> resolveKlickDropdownInitialHighlightIndex(
    filteredOptions: List<T>,
    selectedOption: T?,
): Int {
    if (filteredOptions.isEmpty()) return -1
    if (selectedOption != null) {
        val selectedIndex = filteredOptions.indexOf(selectedOption)
        if (selectedIndex >= 0) return selectedIndex
    }
    return 0
}

internal fun stepKlickDropdownHighlightIndex(
    currentIndex: Int,
    itemCount: Int,
    delta: Int,
): Int {
    if (itemCount <= 0) return -1
    if (delta == 0) return currentIndex.coerceIn(0, itemCount - 1)
    if (currentIndex !in 0 until itemCount) {
        return if (delta > 0) 0 else itemCount - 1
    }
    return (currentIndex + delta).mod(itemCount)
}

private class KlickAutoCompletePositionProvider(
    private val density: Density,
    private val shadowOffset: Dp,
    private val verticalGap: Dp = 6.dp,
    private val edgeMargin: Dp = 8.dp,
    private val onPlacementResolved: (Boolean) -> Unit,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val placement = with(density) {
            calculateKlickPopupMenuPosition(
                anchorBounds = anchorBounds,
                windowSize = windowSize,
                layoutDirection = layoutDirection,
                popupContentSize = popupContentSize,
                horizontalAlignment = Alignment.Start,
                shadowOffsetPx = shadowOffset.roundToPx(),
                verticalGapPx = verticalGap.roundToPx(),
                edgeMarginPx = edgeMargin.roundToPx(),
            )
        }
        onPlacementResolved(placement.openedAbove)
        return placement.offset
    }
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

@Composable
fun <T> KlickAutoCompleteDropdown(
    options: List<T>,
    selectedOption: T?,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    query: String? = null,
    onQueryChange: ((String) -> Unit)? = null,
    optionLabel: (T) -> String = { it.toString() },
    optionSupportingText: ((T) -> String?)? = null,
    filterPredicate: (option: T, query: String) -> Boolean = { option, q ->
        matchesKlickDropdownQuery(optionLabel(option), q)
    },
    label: String? = null,
    placeholder: String? = null,
    emptyText: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    clearable: Boolean = true,
    expanded: Boolean? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    maxPopupHeight: Dp = 280.dp,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val density = LocalDensity.current
    val resolvedPlaceholder = placeholder ?: stringResource(R.string.klick_dropdown_search_placeholder)
    val resolvedEmptyText = emptyText ?: stringResource(R.string.klick_dropdown_no_results)
    val clearDesc = stringResource(R.string.klick_clear_search)
    val toggleDesc = stringResource(R.string.klick_dropdown_toggle)

    val isQueryControlled = query != null
    var internalQuery by remember { mutableStateOf(selectedOption?.let(optionLabel).orEmpty()) }
    var isUserFiltering by remember { mutableStateOf(false) }

    LaunchedEffect(selectedOption, isQueryControlled) {
        if (!isQueryControlled && !isUserFiltering) {
            internalQuery = selectedOption?.let(optionLabel).orEmpty()
        }
    }

    val currentQuery = query ?: internalQuery
    fun updateQuery(next: String, filtering: Boolean) {
        if (onQueryChange != null) {
            onQueryChange(next)
        }
        if (!isQueryControlled) {
            internalQuery = next
            isUserFiltering = filtering
        }
    }

    var internalExpanded by remember { mutableStateOf(false) }
    val isExpanded = expanded ?: internalExpanded
    fun setExpanded(value: Boolean) {
        if (!value && !isQueryControlled && isUserFiltering) {
            internalQuery = selectedOption?.let(optionLabel).orEmpty()
            isUserFiltering = false
        }
        if (onExpandedChange != null) {
            onExpandedChange(value)
        } else {
            internalExpanded = value
        }
    }

    val effectiveFilterQuery = if (isQueryControlled || isUserFiltering) currentQuery else ""
    val filteredOptions = remember(options, effectiveFilterQuery, filterPredicate) {
        filterKlickDropdownOptions(
            options = options,
            query = effectiveFilterQuery,
            predicate = filterPredicate,
        )
    }

    var highlightedIndex by remember { mutableIntStateOf(-1) }
    LaunchedEffect(filteredOptions, isExpanded, selectedOption) {
        highlightedIndex = if (isExpanded) {
            resolveKlickDropdownInitialHighlightIndex(
                filteredOptions = filteredOptions,
                selectedOption = selectedOption,
            )
        } else {
            -1
        }
    }

    var shouldShowPopup by remember { mutableStateOf(isExpanded) }
    var animatingOpen by remember { mutableStateOf(false) }
    var openedAbove by remember { mutableStateOf(false) }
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
    val inputInteraction = remember { MutableInteractionSource() }
    val isFocused by inputInteraction.collectIsFocusedAsState()
    val inputFocusRequester = remember { FocusRequester() }

    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(
            durationMillis = KlickMotion.ModalExitDurationMillis,
            easing = KlickMotion.StandardEasing,
        ),
        label = "klickAutoCompleteArrow",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.outlineDisabled
            isExpanded || isFocused -> colors.outlineFocus
            else -> colors.outline
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickAutoCompleteBorder",
    )

    fun commitOption(option: T) {
        onOptionSelected(option)
        val chosenLabel = optionLabel(option)
        if (onQueryChange != null) {
            onQueryChange(chosenLabel)
        }
        if (!isQueryControlled) {
            internalQuery = chosenLabel
            isUserFiltering = false
        }
        if (onExpandedChange != null) {
            onExpandedChange(false)
        } else {
            internalExpanded = false
        }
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
                    .fillMaxWidth()
                    .onSizeChanged { size -> triggerWidthPx = size.width },
                shape = KlickTheme.shapes.medium,
                backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
                contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                borderColor = borderColor,
                shadowEnabled = enabled,
                pressed = (isExpanded || isFocused) && enabled,
                pressTranslation = elevation.searchFocusTranslation,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickIcon(
                        imageVector = KlickIcons.Search,
                        contentDescription = null,
                        tint = if (enabled && (isFocused || isExpanded)) colors.onSurface else colors.onSurfaceMuted,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        BasicTextField(
                            value = currentQuery,
                            onValueChange = { next ->
                                updateQuery(next = next, filtering = true)
                                if (enabled && !isExpanded) {
                                    setExpanded(true)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(inputFocusRequester)
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused && enabled && !isExpanded) {
                                        setExpanded(true)
                                    }
                                }
                                .onPreviewKeyEvent { keyEvent ->
                                    if (!enabled || keyEvent.type != KeyEventType.KeyDown) {
                                        return@onPreviewKeyEvent false
                                    }
                                    when (keyEvent.key) {
                                        Key.DirectionDown -> {
                                            if (!isExpanded) {
                                                setExpanded(true)
                                            } else {
                                                highlightedIndex = stepKlickDropdownHighlightIndex(
                                                    currentIndex = highlightedIndex,
                                                    itemCount = filteredOptions.size,
                                                    delta = +1,
                                                )
                                            }
                                            true
                                        }
                                        Key.DirectionUp -> {
                                            if (!isExpanded) {
                                                setExpanded(true)
                                            } else {
                                                highlightedIndex = stepKlickDropdownHighlightIndex(
                                                    currentIndex = highlightedIndex,
                                                    itemCount = filteredOptions.size,
                                                    delta = -1,
                                                )
                                            }
                                            true
                                        }
                                        Key.Enter, Key.NumPadEnter -> {
                                            if (isExpanded && highlightedIndex in filteredOptions.indices) {
                                                commitOption(filteredOptions[highlightedIndex])
                                                true
                                            } else {
                                                false
                                            }
                                        }
                                        Key.Escape -> {
                                            if (isExpanded) {
                                                setExpanded(false)
                                                true
                                            } else {
                                                false
                                            }
                                        }
                                        else -> false
                                    }
                                },
                            enabled = enabled,
                            singleLine = true,
                            textStyle = KlickTheme.typography.bodyMedium.copy(
                                color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (isExpanded && highlightedIndex in filteredOptions.indices) {
                                        commitOption(filteredOptions[highlightedIndex])
                                    } else {
                                        setExpanded(false)
                                    }
                                },
                            ),
                            interactionSource = inputInteraction,
                            cursorBrush = SolidColor(colors.outlineFocus),
                            decorationBox = { innerTextField ->
                                if (currentQuery.isEmpty() && resolvedPlaceholder.isNotEmpty()) {
                                    KlickText(
                                        text = resolvedPlaceholder,
                                        style = KlickTextStyle.BodyMedium,
                                        color = colors.onSurfaceMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                innerTextField()
                            },
                        )
                    }

                    if (clearable && enabled && currentQuery.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(spacing.gutterXs))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Button,
                                    onClick = {
                                        updateQuery(next = "", filtering = true)
                                        if (!isExpanded) {
                                            setExpanded(true)
                                        }
                                        runCatching { inputFocusRequester.requestFocus() }
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            KlickIcon(
                                imageVector = KlickIcons.Close,
                                contentDescription = clearDesc,
                                tint = colors.onSurfaceMuted,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(spacing.gutterXs))
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = enabled,
                                role = Role.DropdownList,
                                onClick = {
                                    if (isExpanded) {
                                        setExpanded(false)
                                    } else {
                                        setExpanded(true)
                                        runCatching { inputFocusRequester.requestFocus() }
                                    }
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        KlickIcon(
                            imageVector = KlickIcons.KeyboardArrowDown,
                            contentDescription = toggleDesc,
                            tint = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer { rotationZ = arrowRotation },
                        )
                    }
                }
            }

            if (shouldShowPopup) {
                val menuScale by animateFloatAsState(
                    targetValue = if (animatingOpen) 1f else 0.96f,
                    animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
                    label = "klickAutoCompleteScale",
                )
                val menuAlpha by animateFloatAsState(
                    targetValue = if (animatingOpen) 1f else 0f,
                    animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
                    label = "klickAutoCompleteAlpha",
                )
                val closedOffsetY = if (openedAbove) 6.dp else (-6).dp
                val menuOffsetY by animateDpAsState(
                    targetValue = if (animatingOpen) 0.dp else closedOffsetY,
                    animationSpec = if (animatingOpen) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
                    label = "klickAutoCompleteOffsetY",
                )
                val containerWidthPx = LocalWindowInfo.current.containerSize.width
                val windowWidthDp = with(density) {
                    if (containerWidthPx > 0) containerWidthPx.toDp() else 360.dp
                }
                val triggerWidthDp = with(density) { triggerWidthPx.toDp() }
                val availableWidth = (windowWidthDp - elevation.shadowOffset).coerceAtLeast(160.dp)
                val widthSpec = resolveKlickDropdownWidthSpec(
                    compact = false,
                    triggerWidth = triggerWidthDp,
                    availableWidth = availableWidth,
                )
                val positionProvider = remember(density, elevation.shadowOffset) {
                    KlickAutoCompletePositionProvider(
                        density = density,
                        shadowOffset = elevation.shadowOffset,
                        onPlacementResolved = { above ->
                            if (openedAbove != above) {
                                openedAbove = above
                            }
                        },
                    )
                }

                Popup(
                    popupPositionProvider = positionProvider,
                    onDismissRequest = { setExpanded(false) },
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnClickOutside = true,
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                val bodyWidth = (size.width - elevation.shadowOffset.toPx()).coerceAtLeast(0f)
                                val pivotX = if (size.width > 0f) (bodyWidth * 0.5f) / size.width else 0.5f
                                val pivotY = if (openedAbove) 1f else 0f
                                transformOrigin = TransformOrigin(pivotX, pivotY)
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
                                Modifier.widthIn(min = widthSpec.minWidth, max = widthSpec.maxWidth)
                            },
                            shape = KlickTheme.shapes.medium,
                            backgroundColor = colors.surfaceElevated,
                            borderColor = colors.outline,
                            shadowEnabled = true,
                        ) {
                            if (filteredOptions.isEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                                ) {
                                    KlickIcon(
                                        imageVector = KlickIcons.Search,
                                        contentDescription = null,
                                        tint = colors.onSurfaceMuted,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    KlickText(
                                        text = resolvedEmptyText,
                                        style = KlickTextStyle.BodyMedium,
                                        color = colors.onSurfaceMuted,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = maxPopupHeight)
                                        .verticalScroll(rememberScrollState()),
                                ) {
                                    val accentColor = accent.resolve(colors)
                                    filteredOptions.forEachIndexed { index, option ->
                                        val isSelected = option == selectedOption
                                        val isHighlighted = index == highlightedIndex
                                        val targetBg = when {
                                            isSelected -> accentColor
                                            isHighlighted -> colors.surfaceSubtle
                                            else -> colors.surfaceElevated
                                        }
                                        val rowBackground by animateColorAsState(
                                            targetValue = targetBg,
                                            animationSpec = KlickMotion.stateSwitchSpec(),
                                            label = "klickAutoCompleteRowBg",
                                        )
                                        val rowContent by animateColorAsState(
                                            targetValue = if (isSelected) {
                                                colors.contentColorFor(accentColor)
                                            } else {
                                                colors.onSurface
                                            },
                                            animationSpec = KlickMotion.stateSwitchSpec(),
                                            label = "klickAutoCompleteRowFg",
                                        )
                                        val mutedColor = if (isSelected) {
                                            rowContent.copy(alpha = 0.8f)
                                        } else {
                                            colors.onSurfaceMuted
                                        }
                                        val supporting = optionSupportingText?.invoke(option)

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(rowBackground)
                                                .then(
                                                    if (isHighlighted && !isSelected) {
                                                        Modifier.border(width = 2.dp, color = colors.outlineFocus)
                                                    } else {
                                                        Modifier
                                                    },
                                                )
                                                .semantics {
                                                    selected = isSelected
                                                }
                                                .clickable(
                                                    interactionSource = remember(index) { MutableInteractionSource() },
                                                    indication = null,
                                                    onClick = { commitOption(option) },
                                                )
                                                .padding(horizontal = 14.dp, vertical = 11.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                KlickText(
                                                    text = optionLabel(option),
                                                    style = if (isSelected) KlickTextStyle.LabelLarge else KlickTextStyle.BodyMedium,
                                                    color = rowContent,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (!supporting.isNullOrBlank()) {
                                                    KlickText(
                                                        text = supporting,
                                                        style = KlickTextStyle.LabelSmall,
                                                        color = mutedColor,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            }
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
                                        if (index < filteredOptions.lastIndex) {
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
            KlickAutoCompleteDropdown(
                options = listOf("PNG 无损", "WebP 高效", "JPEG 标准", "AVIF 压缩"),
                selectedOption = "WebP 高效",
                onOptionSelected = {},
                label = "可搜索格式",
                accent = KlickAccent.Blue,
            )
        }
    }
}
