package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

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

    Canvas(modifier = modifier.size(size)) {
        val strokePx = strokeWidth.toPx()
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
        drawArc(
            color = color,
            startAngle = angle - 90f,
            sweepAngle = 110f,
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
        Row(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickLoadingIndicator(size = 18.dp, strokeWidth = 2.dp, accent = KlickAccent.Yellow)
            KlickLoadingIndicator(size = 28.dp, strokeWidth = 3.dp, accent = KlickAccent.Mint)
            KlickLoadingIndicator(size = 38.dp, strokeWidth = 4.dp, accent = KlickAccent.Coral)
        }
    }
}
