package com.nanami.klickui.components.preferences

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickLabeledSlider
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.lists.LocalKlickGroupedRowContext
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.LocalKlickContentColor
import kotlin.math.roundToInt

internal fun resolveKlickSliderPreferenceValue(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
): Float {
    val minVal = minOf(valueRange.start, valueRange.endInclusive)
    val maxVal = maxOf(valueRange.start, valueRange.endInclusive)
    if (!value.isFinite()) return minVal
    return value.coerceIn(minVal, maxVal)
}

@Composable
fun KlickSliderPreferenceRow(
    title: String,
    icon: ImageVector,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    valueFormatter: (Float) -> String = { "${(it * 100f).roundToInt()}%" },
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val groupedContext = LocalKlickGroupedRowContext.current
    val resolvedValue = resolveKlickSliderPreferenceValue(value = value, valueRange = valueRange)

    val rowBody: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            KlickIconBadge(
                icon = icon,
                accent = accent,
                backgroundColor = if (enabled) accent.resolve(colors) else colors.surface,
                iconTint = if (enabled) {
                    colors.badgeIconColorFor(accent.resolve(colors))
                } else {
                    colors.onSurfaceDisabled
                },
                size = 36.dp,
                iconSize = 20.dp,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
            ) {
                KlickLabeledSlider(
                    label = title,
                    value = resolvedValue,
                    onValueChange = onValueChange,
                    valueRange = valueRange,
                    steps = steps,
                    valueFormatter = valueFormatter,
                    accent = accent,
                    enabled = enabled,
                    onValueChangeFinished = onValueChangeFinished,
                )
                if (!subtitle.isNullOrBlank()) {
                    KlickText(
                        text = subtitle,
                        style = KlickTextStyle.LabelSmall,
                        color = if (enabled) colors.onSurfaceMuted else colors.onSurfaceDisabled,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }

    if (groupedContext != null) {
        val contentColor = if (enabled) {
            colors.contentColorFor(groupedContext.containerColor)
        } else {
            colors.onSurfaceDisabled
        }
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(if (enabled) Color.Transparent else colors.disabledContainer)
                .padding(horizontal = spacing.gutterLg, vertical = spacing.gutterMd),
        ) {
            CompositionLocalProvider(
                LocalKlickContentColor provides contentColor,
                LocalKlickGroupedRowContext provides null,
            ) {
                rowBody()
            }
        }
    } else {
        KlickSurface(
            modifier = modifier.fillMaxWidth(),
            shape = KlickTheme.shapes.medium,
            backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
            contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
            borderColor = if (enabled) colors.outline else colors.outlineDisabled,
            shadowEnabled = enabled,
            enabled = enabled,
            contentPadding = PaddingValues(horizontal = spacing.gutterLg, vertical = spacing.gutterMd),
        ) {
            rowBody()
        }
    }
}

@Preview(name = "KlickSliderPreferenceRow Light", showBackground = true)
@Composable
private fun KlickSliderPreferenceRowLightPreview() {
    KlickSliderPreferenceRowPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSliderPreferenceRow Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSliderPreferenceRowDarkPreview() {
    KlickSliderPreferenceRowPreviewContent(darkTheme = true)
}

@Composable
private fun KlickSliderPreferenceRowPreviewContent(darkTheme: Boolean) {
    var quality by remember { mutableFloatStateOf(0.85f) }
    var radius by remember { mutableFloatStateOf(14f) }

    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickSliderPreferenceRow(
                title = "图片导出质量",
                subtitle = "较高质量会增加本地缓存体积",
                icon = KlickIcons.Compress,
                value = quality,
                onValueChange = { quality = it },
                accent = KlickAccent.Mint,
            )
            KlickSliderPreferenceRow(
                title = "卡片默认圆角",
                icon = KlickIcons.Tune,
                value = radius,
                onValueChange = { radius = it },
                valueRange = 8f..20f,
                steps = 5,
                valueFormatter = { "${it.roundToInt()}dp" },
                accent = KlickAccent.Yellow,
            )
        }
    }
}
