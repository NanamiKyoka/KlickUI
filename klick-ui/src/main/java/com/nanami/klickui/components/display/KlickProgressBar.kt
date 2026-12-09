package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

fun resolveKlickProgress(progress: Float): Float =
    if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)

fun resolveKlickProgressSegments(segments: Int): Int = segments.coerceAtLeast(0)

@Composable
fun KlickProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    segments: Int = 0,
    height: Dp = 14.dp,
    shadowEnabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val resolvedProgress = resolveKlickProgress(progress)
    val resolvedSegments = resolveKlickProgressSegments(segments)
    val animatedProgress by animateFloatAsState(
        targetValue = resolvedProgress,
        animationSpec = KlickMotion.navPillSlideSpec(),
        label = "klickProgressFill",
    )

    val fillColor = accent.resolve(colors)
    val borderColor = colors.outline

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(resolvedProgress, 0f..1f)
            },
    ) {
        val borderPx = elevation.borderWidth.toPx()
        val shadowPx = if (shadowEnabled) elevation.shadowOffset.toPx() else 0f
        val trackWidth = (size.width - shadowPx).coerceAtLeast(1f)
        val trackHeight = (size.height - shadowPx).coerceAtLeast(1f)
        val radiusPx = trackHeight / 2f

        if (shadowPx > 0.01f) {
            drawRoundRect(
                color = colors.shadow,
                topLeft = Offset(shadowPx, shadowPx),
                size = Size(trackWidth, trackHeight),
                cornerRadius = CornerRadius(radiusPx, radiusPx),
            )
        }

        drawRoundRect(
            color = colors.surface,
            topLeft = Offset.Zero,
            size = Size(trackWidth, trackHeight),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
        )

        val fillWidth = (trackWidth * animatedProgress).coerceIn(0f, trackWidth)
        if (fillWidth > 0.5f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset.Zero,
                size = Size(fillWidth, trackHeight),
                cornerRadius = CornerRadius(radiusPx, radiusPx),
            )
        }

        if (resolvedSegments > 1) {
            for (index in 1 until resolvedSegments) {
                val x = trackWidth * (index.toFloat() / resolvedSegments.toFloat())
                drawLine(
                    color = borderColor,
                    start = Offset(x, borderPx * 0.5f),
                    end = Offset(x, trackHeight - borderPx * 0.5f),
                    strokeWidth = borderPx,
                )
            }
        }

        drawRoundRect(
            color = borderColor,
            topLeft = Offset.Zero,
            size = Size(trackWidth, trackHeight),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = borderPx),
        )
    }
}

@Composable
fun KlickProgressBar(
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    height: Dp = 14.dp,
    shadowEnabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val fillColor = accent.resolve(colors)
    val transition = rememberInfiniteTransition(label = "klickProgressIndeterminate")
    val phase by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "klickProgressSweep",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            },
    ) {
        val borderPx = elevation.borderWidth.toPx()
        val shadowPx = if (shadowEnabled) elevation.shadowOffset.toPx() else 0f
        val trackWidth = (size.width - shadowPx).coerceAtLeast(1f)
        val trackHeight = (size.height - shadowPx).coerceAtLeast(1f)
        val radiusPx = trackHeight / 2f

        if (shadowPx > 0.01f) {
            drawRoundRect(
                color = colors.shadow,
                topLeft = Offset(shadowPx, shadowPx),
                size = Size(trackWidth, trackHeight),
                cornerRadius = CornerRadius(radiusPx, radiusPx),
            )
        }

        drawRoundRect(
            color = colors.surface,
            topLeft = Offset.Zero,
            size = Size(trackWidth, trackHeight),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
        )

        val segmentWidth = trackWidth * 0.35f
        val rawStart = trackWidth * phase
        val clampedStart = rawStart.coerceIn(0f, trackWidth)
        val clampedEnd = (rawStart + segmentWidth).coerceIn(0f, trackWidth)
        val visibleWidth = (clampedEnd - clampedStart).coerceAtLeast(0f)
        if (visibleWidth > 0.5f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(clampedStart, 0f),
                size = Size(visibleWidth, trackHeight),
                cornerRadius = CornerRadius(radiusPx, radiusPx),
            )
        }

        drawRoundRect(
            color = colors.outline,
            topLeft = Offset.Zero,
            size = Size(trackWidth, trackHeight),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = borderPx),
        )
    }
}

@Preview(name = "KlickProgressBar Light", showBackground = true)
@Composable
private fun KlickProgressBarLightPreview() {
    KlickProgressBarPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickProgressBar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickProgressBarDarkPreview() {
    KlickProgressBarPreviewContent(darkTheme = true)
}

@Composable
private fun KlickProgressBarPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickProgressBar(progress = 0.68f, accent = KlickAccent.Yellow)
            KlickProgressBar(progress = 0.5f, accent = KlickAccent.Mint, segments = 4)
            KlickProgressBar(accent = KlickAccent.Blue)
        }
    }
}
