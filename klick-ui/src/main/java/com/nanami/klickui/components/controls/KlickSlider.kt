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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.roundToInt

internal fun snapKlickSliderValue(
    rawFraction: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
): Float {
    val minVal = minOf(valueRange.start, valueRange.endInclusive)
    val maxVal = maxOf(valueRange.start, valueRange.endInclusive)
    val span = (maxVal - minVal).takeIf { it > 0f } ?: return minVal
    val clamped = rawFraction.coerceIn(0f, 1f)
    val steppedFraction = if (steps > 0) {
        val segments = steps + 1
        (clamped * segments).roundToInt().toFloat() / segments.toFloat()
    } else {
        clamped
    }
    return (minVal + steppedFraction * span).coerceIn(minVal, maxVal)
}

internal fun stepKlickSliderValue(
    currentValue: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    stepDelta: Int,
): Float {
    val minVal = minOf(valueRange.start, valueRange.endInclusive)
    val maxVal = maxOf(valueRange.start, valueRange.endInclusive)
    val span = (maxVal - minVal).takeIf { it > 0f } ?: return minVal
    val currentFraction = ((currentValue.coerceIn(minVal, maxVal) - minVal) / span).coerceIn(0f, 1f)
    val increment = if (steps > 0) 1f / (steps + 1).toFloat() else 0.05f
    return snapKlickSliderValue(currentFraction + increment * stepDelta, valueRange, steps)
}

internal fun formatKlickSliderPercent(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
): Int {
    val minVal = minOf(valueRange.start, valueRange.endInclusive)
    val maxVal = maxOf(valueRange.start, valueRange.endInclusive)
    val span = (maxVal - minVal).takeIf { it > 0f } ?: return 0
    val fraction = ((value.coerceIn(minVal, maxVal) - minVal) / span).coerceIn(0f, 1f)
    return (fraction * 100f).roundToInt().coerceIn(0, 100)
}

@Composable
fun KlickSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    activeTrackColor: Color = KlickTheme.colors.primary,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val coercedValue = value.coerceIn(valueRange.start, valueRange.endInclusive)
    val rangeSpan = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val fraction = ((coercedValue - valueRange.start) / rangeSpan).coerceIn(0f, 1f)
    val percentText = stringResource(
        R.string.klick_slider_percent,
        formatKlickSliderPercent(coercedValue, valueRange),
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    var isDragging by remember { mutableStateOf(false) }
    val thumbFillColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.disabledContainer
            isDragging -> activeTrackColor
            else -> colors.surface
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickSliderThumbColor",
    )

    val borderColor = if (enabled) colors.outline else colors.outlineDisabled
    val thumbBorderColor = when {
        !enabled -> colors.outlineDisabled
        isFocused -> colors.outlineFocus
        else -> colors.outline
    }
    val trackFillColor = if (enabled) colors.surface else colors.disabledContainer
    val activeFillColor = if (enabled) activeTrackColor else colors.onSurfaceDisabled.copy(alpha = 0.45f)
    val tickColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .focusable(enabled = enabled, interactionSource = interactionSource)
            .onKeyEvent { event ->
                if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val target = when (event.key) {
                    Key.DirectionLeft, Key.DirectionDown -> stepKlickSliderValue(coercedValue, valueRange, steps, -1)
                    Key.DirectionRight, Key.DirectionUp -> stepKlickSliderValue(coercedValue, valueRange, steps, 1)
                    Key.PageDown -> stepKlickSliderValue(coercedValue, valueRange, steps, -2)
                    Key.PageUp -> stepKlickSliderValue(coercedValue, valueRange, steps, 2)
                    Key.MoveHome -> minOf(valueRange.start, valueRange.endInclusive)
                    Key.MoveEnd -> maxOf(valueRange.start, valueRange.endInclusive)
                    else -> null
                } ?: return@onKeyEvent false
                onValueChange(target)
                onValueChangeFinished?.invoke()
                true
            }
            .semantics {
                if (!enabled) disabled()
                stateDescription = percentText
                progressBarRangeInfo = ProgressBarRangeInfo(coercedValue, valueRange, steps)
                if (enabled) {
                    setProgress { target ->
                        val targetFraction = (target - valueRange.start) / rangeSpan
                        onValueChange(snapKlickSliderValue(targetFraction, valueRange, steps))
                        onValueChangeFinished?.invoke()
                        true
                    }
                }
            }
            .pointerInput(enabled, valueRange, steps) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val thumbHalf = 11.dp.toPx()
                    val usableWidth = (size.width - thumbHalf * 2f).coerceAtLeast(1f)
                    fun updateAt(change: PointerInputChange) {
                        val raw = (change.position.x - thumbHalf) / usableWidth
                        onValueChange(snapKlickSliderValue(raw, valueRange, steps))
                    }

                    isDragging = true
                    down.consume()
                    updateAt(down)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) {
                            break
                        }
                        change.consume()
                        updateAt(change)
                    }
                    isDragging = false
                    onValueChangeFinished?.invoke()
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

        val activeWidth = (trackWidth * fraction).coerceIn(0f, trackWidth)
        if (activeWidth > 0.5f) {
            drawRoundRect(
                color = activeFillColor,
                topLeft = Offset(trackLeft, trackTop),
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

        val thumbShiftPx = if (enabled && isDragging) shadowPx else 0f
        val thumbShadowPx = if (enabled && !isDragging) shadowPx else 0f
        val thumbLeft = trackLeft + activeWidth - halfThumb + thumbShiftPx
        val thumbTop = (size.height - thumbSizePx) / 2f + thumbShiftPx

        if (thumbShadowPx > 0.01f) {
            drawRoundRect(
                color = colors.shadow,
                topLeft = Offset(thumbLeft + thumbShadowPx, thumbTop + thumbShadowPx),
                size = Size(thumbSizePx, thumbSizePx),
                cornerRadius = CornerRadius(thumbRadiusPx, thumbRadiusPx),
            )
        }

        drawRoundRect(
            color = thumbFillColor,
            topLeft = Offset(thumbLeft, thumbTop),
            size = Size(thumbSizePx, thumbSizePx),
            cornerRadius = CornerRadius(thumbRadiusPx, thumbRadiusPx),
        )

        drawRoundRect(
            color = thumbBorderColor,
            topLeft = Offset(thumbLeft, thumbTop),
            size = Size(thumbSizePx, thumbSizePx),
            cornerRadius = CornerRadius(thumbRadiusPx, thumbRadiusPx),
            style = Stroke(width = if (enabled && isFocused) maxOf(borderPx, 2.5.dp.toPx()) else borderPx),
        )
    }
}

@Preview(name = "KlickSlider Light", showBackground = true)
@Composable
private fun KlickSliderLightPreview() {
    KlickSliderPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSlider Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSliderDarkPreview() {
    KlickSliderPreviewContent(darkTheme = true)
}

@Composable
private fun KlickSliderPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val colors = KlickTheme.colors
        Column(
            modifier = Modifier
                .background(colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickSlider(
                value = 0.65f,
                onValueChange = {},
            )
            KlickSlider(
                value = 0.5f,
                onValueChange = {},
                steps = 3,
                activeTrackColor = colors.accents.mint,
            )
            KlickSlider(
                value = 0.4f,
                onValueChange = {},
                enabled = false,
            )
        }
    }
}
