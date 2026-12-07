package com.klickui.components

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.klickui.theme.KlickMotion
import com.klickui.theme.KlickTheme

@Immutable
data class KlickPressMetrics(
    val translation: Dp,
    val shadowOffset: Dp,
)

fun resolveKlickPressMetrics(
    pressProgress: Float,
    shadowOffset: Dp,
    pressTranslation: Dp,
    enabled: Boolean = true,
    shadowEnabled: Boolean = true,
): KlickPressMetrics {
    if (!enabled) {
        return KlickPressMetrics(
            translation = 0.dp,
            shadowOffset = 0.dp,
        )
    }
    val clamped = pressProgress.coerceIn(0f, 1f)
    val resolvedShadow = if (shadowEnabled) shadowOffset * (1f - clamped) else 0.dp
    return KlickPressMetrics(
        translation = pressTranslation * clamped,
        shadowOffset = resolvedShadow,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KlickSurface(
    modifier: Modifier = Modifier,
    shape: Shape = KlickTheme.shapes.medium,
    backgroundColor: Color = KlickTheme.colors.surface,
    contentColor: Color = KlickTheme.colors.contentColorFor(backgroundColor),
    borderColor: Color = KlickTheme.colors.borderColorFor(backgroundColor),
    borderWidth: Dp = KlickTheme.elevation.borderWidth,
    shadowEnabled: Boolean = true,
    shadowColor: Color = KlickTheme.colors.shadow,
    shadowOffset: Dp = KlickTheme.elevation.shadowOffset,
    pressTranslation: Dp = KlickTheme.elevation.pressTranslation,
    pressed: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    role: Role? = null,
    interactionSource: MutableInteractionSource? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isInteractionPressed by resolvedInteraction.collectIsPressedAsState()
    val isDepressed = enabled && (pressed || isInteractionPressed)
    val pressProgress by animateFloatAsState(
        targetValue = if (isDepressed) 1f else 0f,
        animationSpec = KlickMotion.pressSpec(isDepressed),
        label = "klickSurfacePress",
    )

    val metrics = resolveKlickPressMetrics(
        pressProgress = pressProgress,
        shadowOffset = shadowOffset,
        pressTranslation = pressTranslation,
        enabled = enabled,
        shadowEnabled = shadowEnabled,
    )

    val clickableModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = resolvedInteraction,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = onClick ?: {},
            onLongClick = onLongClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                clip = false
                val translationPx = metrics.translation.toPx()
                translationX = translationPx
                translationY = translationPx
            }
            .drawBehind {
                val shadowPx = metrics.shadowOffset.toPx()
                if (shadowPx > 0.01f && shadowColor.alpha > 0f) {
                    val outline = shape.createOutline(size, layoutDirection, this)
                    translate(left = shadowPx, top = shadowPx) {
                        drawOutline(outline = outline, color = shadowColor)
                    }
                }
            }
            .background(color = backgroundColor, shape = shape)
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.border(width = borderWidth, color = borderColor, shape = shape)
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .then(clickableModifier)
            .padding(contentPadding),
        contentAlignment = contentAlignment,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

@Preview(name = "KlickSurface Light", showBackground = true)
@Composable
private fun KlickSurfaceLightPreview() {
    KlickSurfacePreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSurface Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSurfaceDarkPreview() {
    KlickSurfacePreviewContent(darkTheme = true)
}

@Composable
private fun KlickSurfacePreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val colors = KlickTheme.colors
        Column(
            modifier = Modifier
                .background(colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
            ) {
                KlickText(text = "默认卡片容器 (14.dp)", style = KlickTextStyle.TitleMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KlickSurface(
                    shape = KlickTheme.shapes.small,
                    backgroundColor = colors.accentYellow,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    KlickText(text = "10.dp 撞色", style = KlickTextStyle.LabelMedium)
                }
                KlickSurface(
                    shape = CircleShape,
                    backgroundColor = colors.accentMint,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    KlickText(text = "CircleShape", style = KlickTextStyle.LabelMedium)
                }
            }
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = colors.canvas,
                contentColor = colors.onSurfaceMuted,
                shadowEnabled = false,
                enabled = false,
                contentPadding = PaddingValues(14.dp),
            ) {
                KlickText(text = "扁平无投影禁用容器", style = KlickTextStyle.BodyMedium)
            }
        }
    }
}
