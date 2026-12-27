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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

internal fun resolveKlickVerticalSliderFraction(
    positionY: Float,
    totalHeight: Float,
    thumbHalfPx: Float,
): Float {
    val safeHalf = thumbHalfPx.coerceAtLeast(0f)
    val usableHeight = (totalHeight - safeHalf * 2f).coerceAtLeast(1f)
    val raw = 1f - ((positionY - safeHalf) / usableHeight)
    return if (raw.isNaN()) 0f else raw.coerceIn(0f, 1f)
}

@Composable
fun KlickVerticalSlider(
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
    val minVal = minOf(valueRange.start, valueRange.endInclusive)
    val maxVal = maxOf(valueRange.start, valueRange.endInclusive)
    val safeRange = minVal..maxVal
    val coercedValue = value.coerceIn(minVal, maxVal)
    val rangeSpan = (maxVal - minVal).takeIf { it > 0f } ?: 1f
    val fraction = ((coercedValue - minVal) / rangeSpan).coerceIn(0f, 1f)
    val percentText = stringResource(
        R.string.klick_slider_percent,
        formatKlickSliderPercent(coercedValue, safeRange),
    )

    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)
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
        label = "klickVerticalSliderThumbColor",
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
            .width(36.dp)
            .height(180.dp)
            .focusable(enabled = enabled, interactionSource = interactionSource)
            .onKeyEvent { event ->
                if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val target = when (event.key) {
                    Key.DirectionDown, Key.DirectionLeft -> stepKlickSliderValue(coercedValue, safeRange, steps, -1)
                    Key.DirectionUp, Key.DirectionRight -> stepKlickSliderValue(coercedValue, safeRange, steps, 1)
                    Key.PageDown -> stepKlickSliderValue(coercedValue, safeRange, steps, -2)
                    Key.PageUp -> stepKlickSliderValue(coercedValue, safeRange, steps, 2)
                    Key.MoveHome -> minVal
                    Key.MoveEnd -> maxVal
                    else -> null
                } ?: return@onKeyEvent false
                currentOnValueChange(target)
                currentOnValueChangeFinished?.invoke()
                true
            }
            .semantics {
                if (!enabled) disabled()
                stateDescription = percentText
                progressBarRangeInfo = ProgressBarRangeInfo(coercedValue, safeRange, steps)
                if (enabled) {
                    setProgress { target ->
                        val targetFraction = (target - minVal) / rangeSpan
                        currentOnValueChange(snapKlickSliderValue(targetFraction, safeRange, steps))
                        currentOnValueChangeFinished?.invoke()
                        true
                    }
                }
            }
            .pointerInput(enabled, safeRange, steps) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val thumbHalf = 11.dp.toPx()
                    fun updateAt(change: PointerInputChange) {
                        val rawFraction = resolveKlickVerticalSliderFraction(
                            positionY = change.position.y,
                            totalHeight = size.height.toFloat(),
                            thumbHalfPx = thumbHalf,
                        )
                        currentOnValueChange(snapKlickSliderValue(rawFraction, safeRange, steps))
                    }

                    isDragging = true
                    try {
                        down.consume()
                        updateAt(down)

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                break
                            }
                            change.consume()
                            updateAt(change)
                        }
                    } finally {
                        isDragging = false
                    }
                    currentOnValueChangeFinished?.invoke()
                }
            },
    ) {
        val borderPx = elevation.borderWidth.toPx()
        val shadowPx = if (enabled) elevation.shadowOffset.toPx() else 0f
        val thumbSizePx = 22.dp.toPx()
        val thumbRadiusPx = 6.dp.toPx()
        val trackWidthPx = 10.dp.toPx()
        val trackRadiusPx = trackWidthPx / 2f
        val halfThumb = thumbSizePx / 2f
        val trackTop = halfThumb
        val trackHeight = (size.height - thumbSizePx).coerceAtLeast(1f)
        val trackBottom = trackTop + trackHeight
        val trackLeft = (size.width - trackWidthPx) / 2f

        if (shadowPx > 0.01f) {
            drawRoundRect(
                color = colors.shadow,
                topLeft = Offset(trackLeft + shadowPx, trackTop + shadowPx),
                size = Size(trackWidthPx, trackHeight),
                cornerRadius = CornerRadius(trackRadiusPx, trackRadiusPx),
            )
        }

        drawRoundRect(
            color = trackFillColor,
            topLeft = Offset(trackLeft, trackTop),
            size = Size(trackWidthPx, trackHeight),
            cornerRadius = CornerRadius(trackRadiusPx, trackRadiusPx),
        )

        val activeHeight = (trackHeight * fraction).coerceIn(0f, trackHeight)
        if (activeHeight > 0.5f) {
            drawRoundRect(
                color = activeFillColor,
                topLeft = Offset(trackLeft, trackBottom - activeHeight),
                size = Size(trackWidthPx, activeHeight),
                cornerRadius = CornerRadius(trackRadiusPx, trackRadiusPx),
            )
        }

        drawRoundRect(
            color = borderColor,
            topLeft = Offset(trackLeft, trackTop),
            size = Size(trackWidthPx, trackHeight),
            cornerRadius = CornerRadius(trackRadiusPx, trackRadiusPx),
            style = Stroke(width = borderPx),
        )

        if (steps > 0) {
            val segments = steps + 1
            for (index in 1 until segments) {
                val tickY = trackBottom - trackHeight * (index.toFloat() / segments.toFloat())
                drawLine(
                    color = tickColor,
                    start = Offset(trackLeft + 2.dp.toPx(), tickY),
                    end = Offset(trackLeft + trackWidthPx - 2.dp.toPx(), tickY),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }
        }

        val thumbShiftPx = if (enabled && isDragging) shadowPx else 0f
        val thumbShadowPx = if (enabled && !isDragging) shadowPx else 0f
        val thumbLeft = (size.width - thumbSizePx) / 2f + thumbShiftPx
        val thumbTop = trackBottom - activeHeight - halfThumb + thumbShiftPx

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

@Preview(name = "KlickVerticalSlider Light", showBackground = true)
@Composable
private fun KlickVerticalSliderLightPreview() {
    KlickVerticalSliderPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickVerticalSlider Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickVerticalSliderDarkPreview() {
    KlickVerticalSliderPreviewContent(darkTheme = true)
}

@Composable
private fun KlickVerticalSliderPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val colors = KlickTheme.colors
        Row(
            modifier = Modifier
                .background(colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickVerticalSlider(
                value = 0.72f,
                onValueChange = {},
            )
            KlickVerticalSlider(
                value = 0.5f,
                onValueChange = {},
                steps = 3,
                activeTrackColor = colors.accents.mint,
            )
            KlickVerticalSlider(
                value = 0.35f,
                onValueChange = {},
                enabled = false,
            )
        }
    }
}
