package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.theme.KlickColors
import com.nanami.klickui.theme.KlickTheme

@Immutable
internal data class KlickSkeletonColors(
    val baseColor: Color,
    val highlightColor: Color,
    val borderColor: Color,
)

internal fun resolveKlickSkeletonColors(colors: KlickColors): KlickSkeletonColors = KlickSkeletonColors(
    baseColor = colors.surfaceSubtle,
    highlightColor = colors.surfaceElevated,
    borderColor = colors.outline,
)

internal fun resolveKlickSkeletonLines(lines: Int): Int = lines.coerceAtLeast(0)

internal fun resolveKlickSkeletonLastLineFraction(fraction: Float): Float =
    if (fraction.isNaN()) 0.6f else fraction.coerceIn(0.1f, 1f)

internal fun resolveKlickSkeletonLineWidthFraction(
    lineIndex: Int,
    totalLines: Int,
    lastLineWidthFraction: Float,
): Float {
    if (totalLines <= 0 || lineIndex < 0 || lineIndex >= totalLines) return 0f
    return if (lineIndex == totalLines - 1) {
        resolveKlickSkeletonLastLineFraction(lastLineWidthFraction)
    } else {
        1f
    }
}

@Composable
fun KlickSkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = KlickTheme.shapes.small,
    showBorder: Boolean = true,
    animated: Boolean = true,
    borderWidth: Dp = KlickTheme.elevation.borderWidth,
) {
    val skeletonColors = resolveKlickSkeletonColors(KlickTheme.colors)
    val sweepModifier = if (animated) {
        val transition = rememberInfiniteTransition(label = "klickSkeletonSweep")
        val sweepPhase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "klickSkeletonPhase",
        )
        val sweepPath = remember { Path() }
        Modifier.drawBehind {
            if (size.width <= 0f || size.height <= 0f) return@drawBehind
            val slant = (size.height * 0.35f).coerceAtMost(size.width * 0.4f)
            val bandWidth = (size.width * 0.28f).coerceIn(18.dp.toPx(), 72.dp.toPx())
            val effectivePhase = if (layoutDirection == LayoutDirection.Rtl) 1f - sweepPhase else sweepPhase
            val startX = -bandWidth - slant
            val endX = size.width + slant
            val leftTopX = startX + (endX - startX) * effectivePhase.coerceIn(0f, 1f)
            sweepPath.reset()
            sweepPath.moveTo(leftTopX, 0f)
            sweepPath.lineTo(leftTopX + bandWidth, 0f)
            sweepPath.lineTo(leftTopX + bandWidth - slant, size.height)
            sweepPath.lineTo(leftTopX - slant, size.height)
            sweepPath.close()
            drawPath(path = sweepPath, color = skeletonColors.highlightColor)
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .background(color = skeletonColors.baseColor, shape = shape)
            .then(
                if (showBorder && borderWidth > 0.dp) {
                    Modifier.border(width = borderWidth, color = skeletonColors.borderColor, shape = shape)
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .then(sweepModifier),
    )
}

@Composable
fun KlickSkeletonText(
    lines: Int = 3,
    modifier: Modifier = Modifier,
    lastLineWidthFraction: Float = 0.6f,
    lineHeight: Dp = 14.dp,
    lineSpacing: Dp = 8.dp,
    showBorder: Boolean = true,
    animated: Boolean = true,
) {
    val safeLines = resolveKlickSkeletonLines(lines)
    if (safeLines == 0) return

    val safeLineHeight = lineHeight.coerceAtLeast(4.dp)
    val safeSpacing = lineSpacing.coerceAtLeast(0.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(safeSpacing),
    ) {
        for (index in 0 until safeLines) {
            val widthFraction = resolveKlickSkeletonLineWidthFraction(
                lineIndex = index,
                totalLines = safeLines,
                lastLineWidthFraction = lastLineWidthFraction,
            )
            KlickSkeletonBox(
                modifier = Modifier
                    .fillMaxWidth(widthFraction)
                    .height(safeLineHeight),
                shape = RoundedCornerShape(6.dp),
                showBorder = showBorder,
                animated = animated,
                borderWidth = 1.dp,
            )
        }
    }
}

@Composable
fun KlickSkeletonCircle(
    size: Dp,
    modifier: Modifier = Modifier,
    showBorder: Boolean = true,
    animated: Boolean = true,
) {
    KlickSkeletonBox(
        modifier = modifier.size(size.coerceAtLeast(0.dp)),
        shape = CircleShape,
        showBorder = showBorder,
        animated = animated,
    )
}

@Composable
fun KlickSkeletonCard(
    modifier: Modifier = Modifier,
    showMedia: Boolean = false,
    lines: Int = 3,
    animated: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val safeLines = resolveKlickSkeletonLines(lines)

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.medium,
        backgroundColor = colors.surface,
        borderColor = colors.outline,
        shadowEnabled = true,
        contentPadding = PaddingValues(spacing.gutterLg),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            if (showMedia) {
                KlickSkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp),
                    shape = KlickTheme.shapes.small,
                    showBorder = true,
                    animated = animated,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickSkeletonCircle(
                    size = 40.dp,
                    showBorder = true,
                    animated = animated,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    KlickSkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth(0.52f)
                            .height(16.dp),
                        shape = RoundedCornerShape(6.dp),
                        showBorder = true,
                        animated = animated,
                        borderWidth = 1.dp,
                    )
                    KlickSkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth(0.34f)
                            .height(12.dp),
                        shape = RoundedCornerShape(6.dp),
                        showBorder = true,
                        animated = animated,
                        borderWidth = 1.dp,
                    )
                }
            }

            if (safeLines > 0) {
                KlickSkeletonText(
                    lines = safeLines,
                    lastLineWidthFraction = 0.65f,
                    showBorder = true,
                    animated = animated,
                )
            }
        }
    }
}

@Preview(name = "KlickSkeleton Light", showBackground = true)
@Composable
private fun KlickSkeletonLightPreview() {
    KlickSkeletonPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSkeleton Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSkeletonDarkPreview() {
    KlickSkeletonPreviewContent(darkTheme = true)
}

@Composable
private fun KlickSkeletonPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickSkeletonCircle(size = 44.dp, animated = true)
                KlickSkeletonText(lines = 2, lastLineWidthFraction = 0.55f, animated = true)
            }
            KlickSkeletonBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                animated = false,
            )
            KlickSkeletonCard(showMedia = true, lines = 3, animated = true)
        }
    }
}
