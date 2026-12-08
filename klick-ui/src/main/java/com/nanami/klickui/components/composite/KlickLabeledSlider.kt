package com.nanami.klickui.components.composite

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.KlickSlider
import com.nanami.klickui.components.KlickSurface
import com.nanami.klickui.components.KlickText
import com.nanami.klickui.components.KlickTextStyle
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import kotlin.math.roundToInt

@Composable
fun KlickLabeledSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    valueFormatter: (Float) -> String = { "${(it * 100f).roundToInt()}%" },
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val badgeBg = if (enabled) accent.resolve(colors) else colors.disabledContainer
    val badgeFg = if (enabled) colors.contentColorFor(badgeBg) else colors.onSurfaceDisabled
    val badgeBorder = if (enabled) colors.borderColorFor(badgeBg) else colors.outlineDisabled

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            KlickText(
                text = label,
                style = KlickTextStyle.LabelLarge,
                color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            KlickSurface(
                shape = KlickTheme.shapes.small,
                backgroundColor = badgeBg,
                contentColor = badgeFg,
                borderColor = badgeBorder,
                shadowEnabled = false,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = valueFormatter(value),
                    style = KlickTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontFeatureSettings = "tnum",
                    ),
                    color = badgeFg,
                    maxLines = 1,
                )
            }
        }

        KlickSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            activeTrackColor = accent.resolve(colors),
            onValueChangeFinished = onValueChangeFinished,
        )
    }
}

@Preview(name = "KlickLabeledSlider Light", showBackground = true)
@Composable
private fun KlickLabeledSliderLightPreview() {
    KlickLabeledSliderPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickLabeledSlider Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickLabeledSliderDarkPreview() {
    KlickLabeledSliderPreviewContent(darkTheme = true)
}

@Composable
private fun KlickLabeledSliderPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickLabeledSlider(
                label = "描边圆角",
                value = 0.7f,
                onValueChange = {},
                valueFormatter = { "${(it * 20).roundToInt()}dp" },
            )
            KlickLabeledSlider(
                label = "档位密度",
                value = 0.5f,
                onValueChange = {},
                steps = 3,
                accent = KlickAccent.Mint,
            )
        }
    }
}
