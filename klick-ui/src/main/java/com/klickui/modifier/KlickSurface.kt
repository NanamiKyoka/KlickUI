package com.klickui.modifier

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.klickui.theme.KlickMotion
import com.klickui.theme.KlickTheme

@Immutable
data class KlickSurfaceMetrics(
    val translation: Dp,
    val shadowOffset: Dp,
)

fun resolveKlickSurfaceMetrics(
    pressProgress: Float,
    shadowOffset: Dp,
    pressTranslation: Dp,
): KlickSurfaceMetrics {
    val clamped = pressProgress.coerceIn(0f, 1f)
    return KlickSurfaceMetrics(
        translation = pressTranslation * clamped,
        shadowOffset = shadowOffset * (1f - clamped),
    )
}

fun Modifier.klickSurface(
    shape: Shape? = null,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = Dp.Unspecified,
    shadowColor: Color? = null,
    shadowOffset: Dp = Dp.Unspecified,
    pressTranslation: Dp = Dp.Unspecified,
    pressed: Boolean = false,
    interactionSource: InteractionSource? = null,
    enabled: Boolean = true,
): Modifier = composed {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val resolvedShape = shape ?: KlickTheme.shapes.medium
    val resolvedBackground = backgroundColor ?: colors.surface
    val resolvedBorderColor = borderColor ?: colors.outline
    val resolvedBorderWidth = if (borderWidth == Dp.Unspecified) elevation.borderWidth else borderWidth
    val resolvedShadowColor = shadowColor ?: colors.shadow
    val resolvedShadowOffset = if (shadowOffset == Dp.Unspecified) elevation.shadowOffset else shadowOffset
    val resolvedPressTranslation = if (pressTranslation == Dp.Unspecified) elevation.pressTranslation else pressTranslation

    val isInteractionPressed = interactionSource?.collectIsPressedAsState()?.value == true
    val isDepressed = enabled && (pressed || isInteractionPressed)
    val pressProgress by animateFloatAsState(
        targetValue = if (isDepressed) 1f else 0f,
        animationSpec = KlickMotion.pressSpec(),
        label = "klickSurfacePress",
    )

    val metrics = resolveKlickSurfaceMetrics(
        pressProgress = pressProgress,
        shadowOffset = resolvedShadowOffset,
        pressTranslation = resolvedPressTranslation,
    )

    this
        .graphicsLayer {
            alpha = if (enabled) 1f else 0.45f
            clip = false
            val translationPx = metrics.translation.toPx()
            translationX = translationPx
            translationY = translationPx
        }
        .drawBehind {
            val shadowPx = metrics.shadowOffset.toPx()
            if (shadowPx > 0.01f && resolvedShadowColor.alpha > 0f) {
                val outline = resolvedShape.createOutline(size, layoutDirection, this)
                translate(left = shadowPx, top = shadowPx) {
                    drawOutline(outline = outline, color = resolvedShadowColor)
                }
            }
        }
        .background(color = resolvedBackground, shape = resolvedShape)
        .border(width = resolvedBorderWidth, color = resolvedBorderColor, shape = resolvedShape)
        .clip(resolvedShape)
}
