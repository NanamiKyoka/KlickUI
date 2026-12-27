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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

internal fun resolveKlickCircularProgressSweepAngle(progress: Float): Float =
    resolveKlickProgress(progress) * 360f

@Composable
fun KlickLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    strokeWidth: Dp = 3.dp,
    accent: KlickAccent = KlickAccent.Primary,
    color: Color = accent.resolve(KlickTheme.colors),
    trackColor: Color = KlickTheme.colors.surface,
    borderColor: Color = KlickTheme.colors.outline,
) {
    val borderWidth = KlickTheme.elevation.borderWidth
    val transition = rememberInfiniteTransition(label = "klickLoadingRotation")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "klickLoadingAngle",
    )

    Canvas(
        modifier = modifier
            .size(size)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            },
    ) {
        drawKlickCircularRing(
            strokeWidth = strokeWidth,
            borderWidth = borderWidth,
            color = color,
            trackColor = trackColor,
            borderColor = borderColor,
            startAngle = angle - 90f,
            sweepAngle = 110f,
        )
    }
}

@Composable
fun KlickLoadingIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    strokeWidth: Dp = 4.dp,
    accent: KlickAccent = KlickAccent.Primary,
    color: Color = accent.resolve(KlickTheme.colors),
    trackColor: Color = KlickTheme.colors.surface,
    borderColor: Color = KlickTheme.colors.outline,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    val borderWidth = KlickTheme.elevation.borderWidth
    val resolvedProgress = resolveKlickProgress(progress)
    val animatedProgress by animateFloatAsState(
        targetValue = resolvedProgress,
        animationSpec = KlickMotion.navPillSlideSpec(),
        label = "klickCircularProgressFill",
    )

    Box(
        modifier = modifier
            .size(size)
            .semantics(mergeDescendants = true) {
                progressBarRangeInfo = ProgressBarRangeInfo(resolvedProgress, 0f..1f)
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawKlickCircularRing(
                strokeWidth = strokeWidth,
                borderWidth = borderWidth,
                color = color,
                trackColor = trackColor,
                borderColor = borderColor,
                startAngle = -90f,
                sweepAngle = resolveKlickCircularProgressSweepAngle(animatedProgress),
            )
        }
        if (content != null) {
            content()
        }
    }
}

private fun DrawScope.drawKlickCircularRing(
    strokeWidth: Dp,
    borderWidth: Dp,
    color: Color,
    trackColor: Color,
    borderColor: Color,
    startAngle: Float,
    sweepAngle: Float,
) {
    val strokePx = strokeWidth.toPx().coerceAtLeast(1f)
    val borderPx = borderWidth.toPx().coerceAtMost(strokePx * 0.75f)
    val inset = strokePx / 2f + borderPx
    val arcDiameter = (this.size.minDimension - inset * 2f).coerceAtLeast(1f)
    val topLeft = Offset((this.size.width - arcDiameter) / 2f, (this.size.height - arcDiameter) / 2f)
    val arcSize = Size(arcDiameter, arcDiameter)

    drawArc(
        color = borderColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx + borderPx * 2f),
    )
    drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx),
    )
    if (sweepAngle > 0.01f) {
        drawArc(
            color = color,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Butt),
        )
    }
}

@Preview(name = "KlickLoadingIndicator Light", showBackground = true)
@Composable
private fun KlickLoadingIndicatorLightPreview() {
    KlickLoadingIndicatorPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickLoadingIndicator Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickLoadingIndicatorDarkPreview() {
    KlickLoadingIndicatorPreviewContent(darkTheme = true)
}

@Composable
private fun KlickLoadingIndicatorPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickLoadingIndicator(size = 18.dp, strokeWidth = 2.dp, accent = KlickAccent.Yellow)
                KlickLoadingIndicator(size = 28.dp, strokeWidth = 3.dp, accent = KlickAccent.Mint)
                KlickLoadingIndicator(size = 38.dp, strokeWidth = 4.dp, accent = KlickAccent.Coral)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickLoadingIndicator(
                    progress = 0.35f,
                    size = 40.dp,
                    strokeWidth = 4.dp,
                    accent = KlickAccent.Blue,
                )
                KlickLoadingIndicator(
                    progress = 0.72f,
                    size = 52.dp,
                    strokeWidth = 5.dp,
                    accent = KlickAccent.Yellow,
                ) {
                    KlickText(
                        text = "72%",
                        style = KlickTextStyle.LabelSmall,
                        fontFeatureSettings = "tnum",
                    )
                }
                KlickLoadingIndicator(
                    progress = 1f,
                    size = 48.dp,
                    strokeWidth = 5.dp,
                    accent = KlickAccent.Mint,
                ) {
                    KlickIcon(
                        imageVector = KlickIcons.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
