package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickSwitch(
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
    val isFocused by resolvedInteraction.collectIsFocusedAsState()

    val targetTrackColor = when {
        !enabled -> colors.disabledContainer
        checked -> checkedAccent.resolve(colors)
        else -> colors.surface
    }
    val trackColor by animateColorAsState(
        targetValue = targetTrackColor,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickSwitchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickSwitchThumbOffset",
    )
    val targetBorderColor = when {
        !enabled -> colors.outlineDisabled
        isFocused -> colors.outlineFocus
        checked -> colors.borderColorFor(targetTrackColor)
        else -> colors.outline
    }
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickSwitchBorder",
    )
    val borderWidth = if (enabled && isFocused) maxOf(elevation.borderWidth, 2.dp) else elevation.borderWidth
    val thumbColor = when {
        !enabled -> colors.onSurfaceDisabled
        checked -> colors.contentColorFor(targetTrackColor)
        else -> colors.onSurface
    }
    val thumbBorderColor = borderColor
    val shadowOffset = if (enabled) elevation.shadowOffset else 0.dp

    Box(
        modifier = modifier
            .size(width = 52.dp, height = 30.dp)
            .drawBehind {
                val shadowPx = shadowOffset.toPx()
                if (shadowPx > 0.01f) {
                    val outline = CircleShape.createOutline(size, layoutDirection, this)
                    translate(left = shadowPx, top = shadowPx) {
                        drawOutline(outline = outline, color = colors.shadow)
                    }
                }
            }
            .background(color = trackColor, shape = CircleShape)
            .border(width = borderWidth, color = borderColor, shape = CircleShape)
            .clip(CircleShape)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = resolvedInteraction,
                indication = null,
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .background(color = thumbColor, shape = CircleShape)
                .border(width = elevation.borderWidth, color = thumbBorderColor, shape = CircleShape),
        )
    }
}

@Preview(name = "KlickSwitch Light", showBackground = true)
@Composable
private fun KlickSwitchLightPreview() {
    KlickSwitchPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSwitch Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSwitchDarkPreview() {
    KlickSwitchPreviewContent(darkTheme = true)
}

@Composable
private fun KlickSwitchPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Row(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickSwitch(checked = false, onCheckedChange = {})
            KlickSwitch(checked = true, onCheckedChange = {})
            KlickSwitch(checked = true, onCheckedChange = {}, checkedAccent = KlickAccent.Mint)
            KlickSwitch(checked = false, onCheckedChange = {}, enabled = false)
        }
    }
}
