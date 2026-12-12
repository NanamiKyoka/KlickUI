package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectedAccent: KlickAccent = KlickAccent.Primary,
    interactionSource: MutableInteractionSource? = null,
) {
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()

    KlickRadioButtonCircle(
        selected = selected,
        enabled = enabled,
        isFocused = isFocused,
        selectedAccent = selectedAccent,
        modifier = modifier,
        interactionModifier = Modifier.selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            interactionSource = resolvedInteraction,
            indication = null,
            onClick = onClick,
        ),
    )
}

@Composable
private fun KlickRadioButtonCircle(
    selected: Boolean,
    enabled: Boolean,
    isFocused: Boolean,
    selectedAccent: KlickAccent,
    modifier: Modifier = Modifier,
    interactionModifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val accentColor = selectedAccent.resolve(colors)

    val containerColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.disabledContainer
            selected -> accentColor
            else -> colors.surface
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickRadioFill",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickRadioDotScale",
    )
    val targetBorderColor = when {
        !enabled -> colors.outlineDisabled
        isFocused -> colors.outlineFocus
        selected -> colors.borderColorFor(accentColor)
        else -> colors.outline
    }
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickRadioBorder",
    )
    val borderWidth = if (enabled && isFocused) maxOf(elevation.borderWidth, 2.dp) else elevation.borderWidth
    val dotColor = if (enabled) colors.contentColorFor(accentColor) else colors.onSurfaceDisabled
    val shadowOffset = if (enabled) elevation.shadowOffset else 0.dp

    Box(
        modifier = modifier
            .size(22.dp)
            .drawBehind {
                val shadowPx = shadowOffset.toPx()
                if (shadowPx > 0.01f) {
                    val outline = CircleShape.createOutline(size, layoutDirection, this)
                    translate(left = shadowPx, top = shadowPx) {
                        drawOutline(outline = outline, color = colors.shadow)
                    }
                }
            }
            .background(color = containerColor, shape = CircleShape)
            .border(width = borderWidth, color = borderColor, shape = CircleShape)
            .clip(CircleShape)
            .then(interactionModifier),
        contentAlignment = Alignment.Center,
    ) {
        if (dotScale > 0.01f) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .graphicsLayer {
                        scaleX = dotScale
                        scaleY = dotScale
                    }
                    .background(color = dotColor, shape = CircleShape),
            )
        }
    }
}

@Composable
fun KlickRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    selectedAccent: KlickAccent = KlickAccent.Primary,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()

    Row(
        modifier = modifier.selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            interactionSource = resolvedInteraction,
            indication = null,
            onClick = onClick,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KlickRadioButtonCircle(
            selected = selected,
            enabled = enabled,
            isFocused = isFocused,
            selectedAccent = selectedAccent,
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

@Preview(name = "KlickRadioButton Light", showBackground = true)
@Composable
private fun KlickRadioButtonLightPreview() {
    KlickRadioButtonPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickRadioButton Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickRadioButtonDarkPreview() {
    KlickRadioButtonPreviewContent(darkTheme = true)
}

@Composable
private fun KlickRadioButtonPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                KlickRadioButton(selected = false, onClick = {})
                KlickRadioButton(selected = true, onClick = {})
                KlickRadioButton(selected = true, onClick = {}, selectedAccent = KlickAccent.Blue)
                KlickRadioButton(selected = true, onClick = {}, enabled = false)
            }
            KlickRadioButton(
                selected = true,
                onClick = {},
                label = "无损 PNG 输出",
                subtitle = "保留透明通道与像素精度",
            )
        }
    }
}
