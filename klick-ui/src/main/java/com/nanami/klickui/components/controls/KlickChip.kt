package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    selectedAccent: KlickAccent = KlickAccent.Primary,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val selectedColor = selectedAccent.resolve(colors)

    val targetBackground = when {
        !enabled -> colors.disabledContainer
        selected -> selectedColor
        else -> colors.surface
    }
    val targetContent = when {
        !enabled -> colors.onSurfaceDisabled
        selected -> colors.contentColorFor(selectedColor)
        else -> colors.onSurface
    }
    val targetBorder = when {
        !enabled -> colors.outlineDisabled
        selected -> colors.borderColorFor(selectedColor)
        else -> colors.outline
    }

    val backgroundColor by animateColorAsState(
        targetValue = targetBackground,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickChipBg",
    )
    val contentColor by animateColorAsState(
        targetValue = targetContent,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickChipContent",
    )
    val borderColor by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickChipBorder",
    )

    KlickSurface(
        modifier = modifier.semantics {
            toggleableState = if (selected) ToggleableState.On else ToggleableState.Off
        },
        shape = CircleShape,
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        borderColor = borderColor,
        shadowEnabled = enabled,
        enabled = enabled,
        onClick = onClick,
        role = Role.Checkbox,
        interactionSource = resolvedInteraction,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                KlickIcon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(spacing.gutterXs))
            }
            KlickText(
                text = label,
                style = KlickTextStyle.LabelMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(name = "KlickChip Light", showBackground = true)
@Composable
private fun KlickChipLightPreview() {
    KlickChipPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickChip Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickChipDarkPreview() {
    KlickChipPreviewContent(darkTheme = true)
}

@Composable
private fun KlickChipPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Row(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            KlickChip(
                label = "全部",
                selected = true,
                leadingIcon = KlickIcons.Check,
                onClick = {},
            )
            KlickChip(
                label = "图片与PDF",
                selected = false,
                onClick = {},
            )
            KlickChip(
                label = "已禁用",
                selected = false,
                enabled = false,
                onClick = {},
            )
        }
    }
}
