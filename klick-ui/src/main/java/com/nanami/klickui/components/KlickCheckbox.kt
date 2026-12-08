package com.nanami.klickui.components

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedAccent: KlickAccent = KlickAccent.Primary,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val boxShape = RoundedCornerShape(6.dp)
    val accentColor = checkedAccent.resolve(colors)

    val fillColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.disabledContainer
            checked -> accentColor
            else -> colors.surface
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickCheckboxFill",
    )
    val checkProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickCheckboxTick",
    )
    val borderColor = when {
        !enabled -> colors.outlineDisabled
        checked -> colors.borderColorFor(accentColor)
        else -> colors.outline
    }
    val tickColor = if (enabled) colors.contentColorFor(accentColor) else colors.onSurfaceDisabled
    val shadowOffset = if (enabled) elevation.shadowOffset else 0.dp
    val tickPath = remember { Path() }

    Box(
        modifier = modifier
            .size(22.dp)
            .drawBehind {
                val shadowPx = shadowOffset.toPx()
                if (shadowPx > 0.01f) {
                    val outline = boxShape.createOutline(size, layoutDirection, this)
                    translate(left = shadowPx, top = shadowPx) {
                        drawOutline(outline = outline, color = colors.shadow)
                    }
                }
            }
            .background(color = fillColor, shape = boxShape)
            .border(width = elevation.borderWidth, color = borderColor, shape = boxShape)
            .clip(boxShape)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = resolvedInteraction,
                indication = null,
                onValueChange = onCheckedChange,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (checkProgress > 0.01f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val p1 = Offset(w * 0.25f, h * 0.52f)
                val p2 = Offset(w * 0.44f, h * 0.70f)
                val p3 = Offset(w * 0.76f, h * 0.32f)
                val strokePx = 2.2.dp.toPx()

                val firstProgress = (checkProgress / 0.45f).coerceIn(0f, 1f)
                val firstEnd = Offset(
                    x = p1.x + (p2.x - p1.x) * firstProgress,
                    y = p1.y + (p2.y - p1.y) * firstProgress,
                )
                tickPath.reset()
                tickPath.moveTo(p1.x, p1.y)
                tickPath.lineTo(firstEnd.x, firstEnd.y)
                if (checkProgress > 0.45f) {
                    val secondProgress = ((checkProgress - 0.45f) / 0.55f).coerceIn(0f, 1f)
                    tickPath.lineTo(
                        p2.x + (p3.x - p2.x) * secondProgress,
                        p2.y + (p3.y - p2.y) * secondProgress,
                    )
                }
                drawPath(
                    path = tickPath,
                    color = tickColor,
                    style = Stroke(
                        width = strokePx,
                        cap = StrokeCap.Square,
                        join = StrokeJoin.Miter,
                    ),
                )
            }
        }
    }
}

@Composable
fun KlickCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    checkedAccent: KlickAccent = KlickAccent.Primary,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }

    Row(
        modifier = modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Checkbox,
            interactionSource = resolvedInteraction,
            indication = null,
            onValueChange = onCheckedChange,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KlickCheckbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            checkedAccent = checkedAccent,
            interactionSource = resolvedInteraction,
        )
        Spacer(modifier = Modifier.width(spacing.gutterMd))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            KlickText(
                text = label,
                style = KlickTextStyle.BodyMedium,
                color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
            )
            if (!subtitle.isNullOrBlank()) {
                KlickText(
                    text = subtitle,
                    style = KlickTextStyle.LabelSmall,
                    muted = true,
                )
            }
        }
    }
}

@Preview(name = "KlickCheckbox Light", showBackground = true)
@Composable
private fun KlickCheckboxLightPreview() {
    KlickCheckboxPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickCheckbox Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickCheckboxDarkPreview() {
    KlickCheckboxPreviewContent(darkTheme = true)
}

@Composable
private fun KlickCheckboxPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                KlickCheckbox(checked = false, onCheckedChange = {})
                KlickCheckbox(checked = true, onCheckedChange = {})
                KlickCheckbox(checked = true, onCheckedChange = {}, checkedAccent = KlickAccent.Mint)
                KlickCheckbox(checked = true, onCheckedChange = {}, enabled = false)
            }
            KlickCheckbox(
                checked = true,
                onCheckedChange = {},
                label = "保留 EXIF 元数据",
                subtitle = "导出图片时写入拍摄参数",
            )
        }
    }
}
