package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    shape: Shape = KlickTheme.shapes.small,
    backgroundColor: Color = KlickTheme.colors.surface,
    iconTint: Color = KlickTheme.colors.contentColorFor(backgroundColor),
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val resolvedBackground = if (enabled) backgroundColor else colors.disabledContainer
    val resolvedTint = if (enabled) iconTint else colors.onSurfaceDisabled
    val resolvedBorder = if (enabled) colors.borderColorFor(resolvedBackground) else colors.outlineDisabled

    KlickSurface(
        modifier = modifier.size(size),
        shape = shape,
        backgroundColor = resolvedBackground,
        contentColor = resolvedTint,
        borderColor = resolvedBorder,
        shadowEnabled = enabled,
        enabled = enabled,
        onClick = onClick,
        role = Role.Button,
        interactionSource = resolvedInteraction,
        contentAlignment = Alignment.Center,
    ) {
        KlickIcon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = resolvedTint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Preview(name = "KlickIconButton Light", showBackground = true)
@Composable
private fun KlickIconButtonLightPreview() {
    KlickIconButtonPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickIconButton Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickIconButtonDarkPreview() {
    KlickIconButtonPreviewContent(darkTheme = true)
}

@Composable
private fun KlickIconButtonPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val colors = KlickTheme.colors
        Row(
            modifier = Modifier
                .background(colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickIconButton(
                icon = KlickIcons.ArrowBack,
                contentDescription = "返回",
                onClick = {},
            )
            KlickIconButton(
                icon = KlickIcons.Bookmark,
                contentDescription = "收藏",
                shape = CircleShape,
                backgroundColor = colors.primary,
                onClick = {},
            )
            KlickIconButton(
                icon = KlickIcons.Layers,
                contentDescription = "图层",
                enabled = false,
                onClick = {},
            )
        }
    }
}
