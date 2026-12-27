package com.nanami.klickui.components.preferences

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickColorPickerDefaults
import com.nanami.klickui.components.controls.KlickColorPickerDialog
import com.nanami.klickui.components.controls.formatKlickHexColor
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

internal fun resolveKlickColorPreferenceDisplayColor(
    color: Color,
    showAlpha: Boolean,
): Color = if (showAlpha) color else color.copy(alpha = 1f)

internal fun resolveKlickColorPreferenceSummary(
    color: Color,
    showAlpha: Boolean,
    summaryFormatter: ((Color) -> String)? = null,
): String {
    val displayColor = resolveKlickColorPreferenceDisplayColor(color = color, showAlpha = showAlpha)
    val custom = summaryFormatter?.invoke(displayColor)?.takeIf { it.isNotBlank() }
    return custom ?: formatKlickHexColor(color = displayColor, includeAlpha = showAlpha)
}

internal fun shouldAnnounceKlickColorSwatch(
    summary: String,
    hexColor: String,
): Boolean = !summary.contains(hexColor, ignoreCase = true)

@Composable
fun KlickColorPreferenceRow(
    title: String,
    color: Color,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = KlickIcons.Palette,
    subtitle: String? = null,
    showAlpha: Boolean = false,
    presets: List<Color> = KlickColorPickerDefaults.DefaultPresets,
    summaryFormatter: ((Color) -> String)? = null,
    dialogTitle: String = title,
    confirmText: String? = null,
    dismissText: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    var dialogVisible by remember { mutableStateOf(false) }

    LaunchedEffect(enabled) {
        if (!enabled) {
            dialogVisible = false
        }
    }

    val displayColor = resolveKlickColorPreferenceDisplayColor(color = color, showAlpha = showAlpha)
    val hexColor = formatKlickHexColor(color = displayColor, includeAlpha = showAlpha)
    val summary = resolveKlickColorPreferenceSummary(
        color = displayColor,
        showAlpha = showAlpha,
        summaryFormatter = summaryFormatter,
    )
    val hasStaticSubtitle = !subtitle.isNullOrBlank()
    val rowSubtitle = if (hasStaticSubtitle) subtitle else summary
    val swatchDesc = if (shouldAnnounceKlickColorSwatch(summary = summary, hexColor = hexColor)) {
        stringResource(R.string.klick_color_swatch_desc, hexColor)
    } else {
        null
    }

    KlickSettingRow(
        title = title,
        icon = icon,
        modifier = modifier,
        accent = accent,
        subtitle = rowSubtitle,
        onClick = if (enabled) {
            { dialogVisible = true }
        } else {
            null
        },
        enabled = enabled,
        trailing = {
            if (trailing != null) {
                trailing()
            } else {
                val mutedColor = if (enabled) colors.onSurfaceMuted else colors.onSurfaceDisabled
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    if (hasStaticSubtitle) {
                        KlickText(
                            text = summary,
                            style = KlickTextStyle.LabelMedium,
                            color = mutedColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.widthIn(max = 110.dp),
                        )
                    }
                    KlickColorPreferenceSwatch(
                        color = displayColor,
                        showAlpha = showAlpha,
                        enabled = enabled,
                        contentDescription = swatchDesc,
                    )
                    KlickIcon(
                        imageVector = KlickIcons.ChevronRight,
                        contentDescription = null,
                        tint = mutedColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
    )

    KlickColorPickerDialog(
        visible = dialogVisible && enabled,
        onDismissRequest = { dialogVisible = false },
        onConfirm = onColorSelected,
        initialColor = displayColor,
        originalColor = displayColor,
        title = dialogTitle,
        showAlpha = showAlpha,
        presets = presets,
        accent = accent,
        confirmText = confirmText,
        dismissText = dismissText,
    )
}

@Composable
private fun KlickColorPreferenceSwatch(
    color: Color,
    showAlpha: Boolean,
    enabled: Boolean,
    contentDescription: String?,
) {
    val colors = KlickTheme.colors
    val shape = KlickTheme.shapes.small
    val borderWidth = KlickTheme.elevation.borderWidth
    val borderColor = if (enabled) colors.outline else colors.outlineDisabled
    val resolvedFill = if (enabled) color else color.copy(alpha = color.alpha * 0.45f)
    val checkerLight = colors.surface
    val checkerDark = colors.surfaceSubtle

    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(shape)
            .border(width = borderWidth, color = borderColor, shape = shape)
            .then(
                if (!contentDescription.isNullOrBlank()) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            if (showAlpha && resolvedFill.alpha < 0.999f) {
                val cell = size.width / 4f
                for (row in 0 until 4) {
                    for (col in 0 until 4) {
                        drawRect(
                            color = if ((row + col) % 2 == 0) checkerLight else checkerDark,
                            topLeft = Offset(col * cell, row * cell),
                            size = Size(cell, cell),
                        )
                    }
                }
            }
            drawRect(color = resolvedFill)
        }
    }
}

@Preview(name = "KlickColorPreferenceRow Light", showBackground = true)
@Composable
private fun KlickColorPreferenceRowLightPreview() {
    KlickColorPreferenceRowPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickColorPreferenceRow Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickColorPreferenceRowDarkPreview() {
    KlickColorPreferenceRowPreviewContent(darkTheme = true)
}

@Composable
private fun KlickColorPreferenceRowPreviewContent(darkTheme: Boolean) {
    var brandColor by remember { mutableStateOf(Color(0xFF3A86FF)) }
    var overlayTint by remember { mutableStateOf(Color(0x992EC4B6)) }

    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickColorPreferenceRow(
                title = "自定义品牌主色",
                color = brandColor,
                onColorSelected = { brandColor = it },
                accent = KlickAccent.Blue,
            )
            KlickColorPreferenceRow(
                title = "浮层高亮叠色",
                subtitle = "支持 Alpha 透明通道",
                color = overlayTint,
                showAlpha = true,
                onColorSelected = { overlayTint = it },
                accent = KlickAccent.Mint,
            )
        }
    }
}
