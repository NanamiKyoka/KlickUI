package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class KlickRangeThumb {
    None,
    Start,
    End,
}

fun resolveKlickRangeValues(
    range: ClosedFloatingPointRange<Float>,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
): ClosedFloatingPointRange<Float> {
    val minVal = minOf(valueRange.start, valueRange.endInclusive)
    val maxVal = maxOf(valueRange.start, valueRange.endInclusive)
    val span = maxVal - minVal
    if (span <= 0f) return minVal..minVal

    fun normalizeAndSnap(raw: Float): Float {
        val clamped = raw.coerceIn(minVal, maxVal)
        val fraction = (clamped - minVal) / span
        val snappedFraction = if (steps > 0) {
            val segments = steps + 1
            (fraction * segments).roundToInt().toFloat() / segments.toFloat()
        } else {
            fraction
        }
        return minVal + snappedFraction * span
    }

    val rawStart = minOf(range.start, range.endInclusive)
    val rawEnd = maxOf(range.start, range.endInclusive)
    val snappedStart = normalizeAndSnap(rawStart)
    val snappedEnd = normalizeAndSnap(rawEnd)
    return minOf(snappedStart, snappedEnd)..maxOf(snappedStart, snappedEnd)
}

fun selectKlickRangeThumb(
    touchFraction: Float,
    startFraction: Float,
    endFraction: Float,
): Boolean {
    val distStart = abs(touchFraction - startFraction)
    val distEnd = abs(touchFraction - endFraction)
    return if (distStart == distEnd) {
        touchFraction <= startFraction
    } else {
        distStart < distEnd
    }
}

fun snapKlickRangeThumb(
    rawFraction: Float,
    currentRange: ClosedFloatingPointRange<Float>,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    dragStartThumb: Boolean,
): ClosedFloatingPointRange<Float> {
    val minVal = minOf(valueRange.start, valueRange.endInclusive)
    val maxVal = maxOf(valueRange.start, valueRange.endInclusive)
    val span = maxVal - minVal
    if (span <= 0f) return minVal..minVal

    val clampedFraction = rawFraction.coerceIn(0f, 1f)
    val steppedFraction = if (steps > 0) {
        val segments = steps + 1
        (clampedFraction * segments).roundToInt().toFloat() / segments.toFloat()
    } else {
        clampedFraction
    }
    val candidateValue = minVal + steppedFraction * span
    val resolvedCurrent = resolveKlickRangeValues(currentRange, valueRange, steps)

    return if (dragStartThumb) {
        candidateValue.coerceAtMost(resolvedCurrent.endInclusive)..resolvedCurrent.endInclusive
    } else {
        resolvedCurrent.start..candidateValue.coerceAtLeast(resolvedCurrent.start)
    }
}

@Composable
fun KlickRangeSlider(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    activeTrackColor: Color = KlickTheme.colors.primary,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val density = LocalDensity.current
    val resolvedRange = resolveKlickRangeValues(value, valueRange, steps)
    val minVal = minOf(valueRange.start, valueRange.endInclusive)
    val maxVal = maxOf(valueRange.start, valueRange.endInclusive)
    val span = (maxVal - minVal).takeIf { it > 0f } ?: 1f
    val startFraction = ((resolvedRange.start - minVal) / span).coerceIn(0f, 1f)
    val endFraction = ((resolvedRange.endInclusive - minVal) / span).coerceIn(0f, 1f)

    val startInteraction = remember { MutableInteractionSource() }
    val endInteraction = remember { MutableInteractionSource() }
    val isStartFocused by startInteraction.collectIsFocusedAsState()
    val isEndFocused by endInteraction.collectIsFocusedAsState()
    var sliderWidthPx by remember { mutableIntStateOf(0) }
    var activeThumb by remember { mutableStateOf(KlickRangeThumb.None) }
    val currentRange by rememberUpdatedState(resolvedRange)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val currentStartFraction by rememberUpdatedState(startFraction)
    val currentEndFraction by rememberUpdatedState(endFraction)

    val rangeStartLabel = stringResource(R.string.klick_range_start)
    val rangeEndLabel = stringResource(R.string.klick_range_end)
    val startPercentText = stringResource(
        R.string.klick_slider_percent,
        formatKlickSliderPercent(resolvedRange.start, valueRange),
    )
    val endPercentText = stringResource(
        R.string.klick_slider_percent,
        formatKlickSliderPercent(resolvedRange.endInclusive, valueRange),
    )

    val startThumbColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.disabledContainer
            activeThumb == KlickRangeThumb.Start -> activeTrackColor
            else -> colors.surface
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickRangeStartThumbColor",
    )
    val endThumbColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.disabledContainer
            activeThumb == KlickRangeThumb.End -> activeTrackColor
            else -> colors.surface
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickRangeEndThumbColor",
    )

    val borderColor = if (enabled) colors.outline else colors.outlineDisabled
    val trackFillColor = if (enabled) colors.surface else colors.disabledContainer
    val activeFillColor = if (enabled) activeTrackColor else colors.onSurfaceDisabled.copy(alpha = 0.45f)
    val tickColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .onSizeChanged { sliderWidthPx = it.width },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(enabled, valueRange, steps) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val thumbHalf = 11.dp.toPx()
                    val usableWidth = (size.width - thumbHalf * 2f).coerceAtLeast(1f)
                    val initialRaw = ((down.position.x - thumbHalf) / usableWidth).coerceIn(0f, 1f)
                    val dragStart = selectKlickRangeThumb(
                        touchFraction = initialRaw,
                        startFraction = currentStartFraction,
                        endFraction = currentEndFraction,
                    )
                    activeThumb = if (dragStart) KlickRangeThumb.Start else KlickRangeThumb.End

                    fun updateAt(change: PointerInputChange) {
                        val raw = (change.position.x - thumbHalf) / usableWidth
                        val nextRange = snapKlickRangeThumb(
                            rawFraction = raw,
                            currentRange = currentRange,
                            valueRange = valueRange,
                            steps = steps,
                            dragStartThumb = dragStart,
                        )
                        currentOnValueChange(nextRange)
                    }

                    down.consume()
                    updateAt(down)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) break
                        change.consume()
                        updateAt(change)
                    }
                    activeThumb = KlickRangeThumb.None
                    currentOnFinished?.invoke()
                }
            },
    ) {
        val borderPx = elevation.borderWidth.toPx()
        val shadowPx = if (enabled) elevation.shadowOffset.toPx() else 0f
        val thumbSizePx = 22.dp.toPx()
        val thumbRadiusPx = 6.dp.toPx()
        val trackHeightPx = 10.dp.toPx()
        val trackRadiusPx = trackHeightPx / 2f
        val halfThumb = thumbSizePx / 2f
        val trackLeft = halfThumb
        val trackWidth = (size.width - thumbSizePx).coerceAtLeast(1f)
        val trackTop = (size.height - trackHeightPx) / 2f

        if (shadowPx > 0.01f) {
            drawRoundRect(
                color = colors.shadow,
                topLeft = Offset(trackLeft + shadowPx, trackTop + shadowPx),
                size = Size(trackWidth, trackHeightPx),
                cornerRadius = CornerRadius(trackRadiusPx, trackRadiusPx),
            )
        }

        drawRoundRect(
            color = trackFillColor,
            topLeft = Offset(trackLeft, trackTop),
            size = Size(trackWidth, trackHeightPx),
            cornerRadius = CornerRadius(trackRadiusPx, trackRadiusPx),
        )

        val activeStartX = trackLeft + trackWidth * startFraction
        val activeEndX = trackLeft + trackWidth * endFraction
        val activeWidth = (activeEndX - activeStartX).coerceAtLeast(0f)
        if (activeWidth > 0.5f) {
            drawRoundRect(
                color = activeFillColor,
                topLeft = Offset(activeStartX, trackTop),
                size = Size(activeWidth, trackHeightPx),
                cornerRadius = CornerRadius(trackRadiusPx, trackRadiusPx),
            )
        }

        drawRoundRect(
            color = borderColor,
            topLeft = Offset(trackLeft, trackTop),
            size = Size(trackWidth, trackHeightPx),
            cornerRadius = CornerRadius(trackRadiusPx, trackRadiusPx),
            style = Stroke(width = borderPx),
        )

        if (steps > 0) {
            val segments = steps + 1
            for (index in 1 until segments) {
                val tickX = trackLeft + trackWidth * (index.toFloat() / segments.toFloat())
                drawLine(
                    color = tickColor,
                    start = Offset(tickX, trackTop + 2.dp.toPx()),
                    end = Offset(tickX, trackTop + trackHeightPx - 2.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }
        }

        fun drawThumb(fractionValue: Float, fillColor: Color, dragging: Boolean, focused: Boolean) {
            val shiftPx = if (enabled && dragging) shadowPx else 0f
            val thumbShadowPx = if (enabled && !dragging) shadowPx else 0f
            val left = trackLeft + trackWidth * fractionValue - halfThumb + shiftPx
            val top = (size.height - thumbSizePx) / 2f + shiftPx

            if (thumbShadowPx > 0.01f) {
                drawRoundRect(
                    color = colors.shadow,
                    topLeft = Offset(left + thumbShadowPx, top + thumbShadowPx),
                    size = Size(thumbSizePx, thumbSizePx),
                    cornerRadius = CornerRadius(thumbRadiusPx, thumbRadiusPx),
                )
            }
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(left, top),
                size = Size(thumbSizePx, thumbSizePx),
                cornerRadius = CornerRadius(thumbRadiusPx, thumbRadiusPx),
            )
            drawRoundRect(
                color = if (enabled && focused) colors.outlineFocus else borderColor,
                topLeft = Offset(left, top),
                size = Size(thumbSizePx, thumbSizePx),
                cornerRadius = CornerRadius(thumbRadiusPx, thumbRadiusPx),
                style = Stroke(width = if (enabled && focused) maxOf(borderPx, 2.5.dp.toPx()) else borderPx),
            )
        }

        if (activeThumb == KlickRangeThumb.Start || isStartFocused) {
            drawThumb(endFraction, endThumbColor, false, isEndFocused)
            drawThumb(startFraction, startThumbColor, activeThumb == KlickRangeThumb.Start, isStartFocused)
        } else {
            drawThumb(startFraction, startThumbColor, false, isStartFocused)
            drawThumb(endFraction, endThumbColor, activeThumb == KlickRangeThumb.End, isEndFocused)
        }
    }

        val thumbHalfPx = with(density) { 11.dp.toPx() }
        val focusBoxHalfPx = with(density) { 14.dp.toPx() }
        val usableWidthPx = (sliderWidthPx - thumbHalfPx * 2f).coerceAtLeast(0f)

        fun handleThumbKey(dragStart: Boolean, event: androidx.compose.ui.input.key.KeyEvent): Boolean {
            if (!enabled || event.type != KeyEventType.KeyDown) return false
            val currentFrac = if (dragStart) startFraction else endFraction
            val currentVal = if (dragStart) resolvedRange.start else resolvedRange.endInclusive
            val steppedVal = when (event.key) {
                Key.DirectionLeft, Key.DirectionDown -> stepKlickSliderValue(currentVal, valueRange, steps, -1)
                Key.DirectionRight, Key.DirectionUp -> stepKlickSliderValue(currentVal, valueRange, steps, 1)
                Key.PageDown -> stepKlickSliderValue(currentVal, valueRange, steps, -2)
                Key.PageUp -> stepKlickSliderValue(currentVal, valueRange, steps, 2)
                Key.MoveHome -> if (dragStart) minVal else resolvedRange.start
                Key.MoveEnd -> if (dragStart) resolvedRange.endInclusive else maxVal
                else -> return false
            }
            val nextFrac = ((steppedVal - minVal) / span).coerceIn(0f, 1f)
            if (nextFrac == currentFrac && steppedVal == currentVal) return true
            val nextRange = snapKlickRangeThumb(
                rawFraction = nextFrac,
                currentRange = resolvedRange,
                valueRange = valueRange,
                steps = steps,
                dragStartThumb = dragStart,
            )
            onValueChange(nextRange)
            onValueChangeFinished?.invoke()
            return true
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset {
                    val centerX = thumbHalfPx + usableWidthPx * startFraction
                    IntOffset((centerX - focusBoxHalfPx).roundToInt(), 0)
                }
                .size(28.dp)
                .focusable(enabled = enabled, interactionSource = startInteraction)
                .onKeyEvent { handleThumbKey(dragStart = true, event = it) }
                .semantics {
                    if (!enabled) disabled()
                    contentDescription = rangeStartLabel
                    stateDescription = startPercentText
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = resolvedRange.start,
                        range = minVal..resolvedRange.endInclusive,
                        steps = steps,
                    )
                    if (enabled) {
                        setProgress { target ->
                            val targetFrac = (target.coerceIn(minVal, resolvedRange.endInclusive) - minVal) / span
                            onValueChange(
                                snapKlickRangeThumb(
                                    rawFraction = targetFrac,
                                    currentRange = resolvedRange,
                                    valueRange = valueRange,
                                    steps = steps,
                                    dragStartThumb = true,
                                ),
                            )
                            onValueChangeFinished?.invoke()
                            true
                        }
                    }
                },
        )

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset {
                    val centerX = thumbHalfPx + usableWidthPx * endFraction
                    IntOffset((centerX - focusBoxHalfPx).roundToInt(), 0)
                }
                .size(28.dp)
                .focusable(enabled = enabled, interactionSource = endInteraction)
                .onKeyEvent { handleThumbKey(dragStart = false, event = it) }
                .semantics {
                    if (!enabled) disabled()
                    contentDescription = rangeEndLabel
                    stateDescription = endPercentText
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = resolvedRange.endInclusive,
                        range = resolvedRange.start..maxVal,
                        steps = steps,
                    )
                    if (enabled) {
                        setProgress { target ->
                            val targetFrac = (target.coerceIn(resolvedRange.start, maxVal) - minVal) / span
                            onValueChange(
                                snapKlickRangeThumb(
                                    rawFraction = targetFrac,
                                    currentRange = resolvedRange,
                                    valueRange = valueRange,
                                    steps = steps,
                                    dragStartThumb = false,
                                ),
                            )
                            onValueChangeFinished?.invoke()
                            true
                        }
                    }
                },
        )
    }
}

@Preview(name = "KlickRangeSlider Light", showBackground = true)
@Composable
private fun KlickRangeSliderLightPreview() {
    KlickRangeSliderPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickRangeSlider Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickRangeSliderDarkPreview() {
    KlickRangeSliderPreviewContent(darkTheme = true)
}

@Composable
private fun KlickRangeSliderPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val colors = KlickTheme.colors
        Column(
            modifier = Modifier
                .background(colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickRangeSlider(
                value = 0.2f..0.75f,
                onValueChange = {},
            )
            KlickRangeSlider(
                value = 25f..75f,
                onValueChange = {},
                valueRange = 0f..100f,
                steps = 3,
                activeTrackColor = colors.accents.mint,
            )
            KlickRangeSlider(
                value = 0.3f..0.6f,
                onValueChange = {},
                enabled = false,
            )
        }
    }
}
