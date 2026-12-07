package com.klickui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.klickui.icons.KlickIcons
import com.klickui.theme.KlickAccent
import com.klickui.theme.KlickTheme

enum class KlickButtonVariant {
    Primary,
    Accent,
    Surface,
    Destructive,
}

@Composable
fun KlickButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: KlickButtonVariant = KlickButtonVariant.Primary,
    accent: KlickAccent = KlickAccent.Yellow,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    shape: Shape = KlickTheme.shapes.medium,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val interactive = enabled && !loading

    val containerColor = when {
        !enabled -> colors.canvas
        variant == KlickButtonVariant.Primary && colors.isDark -> colors.accentYellow
        variant == KlickButtonVariant.Primary -> colors.primary
        variant == KlickButtonVariant.Accent -> accent.resolve(colors)
        variant == KlickButtonVariant.Surface -> colors.surface
        variant == KlickButtonVariant.Destructive -> colors.accentCoral
        else -> colors.surface
    }
    val contentColor = when {
        !enabled -> colors.onSurfaceMuted
        else -> colors.contentColorFor(containerColor)
    }
    val borderColor = when {
        !enabled -> colors.outline
        else -> colors.borderColorFor(containerColor)
    }

    KlickSurface(
        modifier = modifier,
        shape = shape,
        backgroundColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
        shadowEnabled = interactive,
        pressed = loading && enabled,
        enabled = interactive,
        onClick = onClick,
        role = Role.Button,
        interactionSource = resolvedInteraction,
        contentPadding = contentPadding,
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (loading) {
                KlickLoadingIndicator(
                    size = 16.dp,
                    strokeWidth = 2.dp,
                    color = contentColor,
                    trackColor = containerColor,
                    borderColor = borderColor,
                )
                Spacer(modifier = Modifier.width(spacing.gutterSm))
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(spacing.gutterSm))
            }
            KlickText(
                text = text,
                style = KlickTextStyle.LabelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!loading && trailingIcon != null) {
                Spacer(modifier = Modifier.width(spacing.gutterSm))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Preview(name = "KlickButton Light", showBackground = true)
@Composable
private fun KlickButtonLightPreview() {
    KlickButtonPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickButton Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickButtonDarkPreview() {
    KlickButtonPreviewContent(darkTheme = true)
}

@Composable
private fun KlickButtonPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KlickButton(
                    text = "主按钮",
                    variant = KlickButtonVariant.Primary,
                    onClick = {},
                )
                KlickButton(
                    text = "快捷操作",
                    variant = KlickButtonVariant.Accent,
                    accent = KlickAccent.Mint,
                    leadingIcon = KlickIcons.Bolt,
                    onClick = {},
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KlickButton(
                    text = "次要操作",
                    variant = KlickButtonVariant.Surface,
                    trailingIcon = KlickIcons.ArrowForward,
                    onClick = {},
                )
                KlickButton(
                    text = "删除",
                    variant = KlickButtonVariant.Destructive,
                    onClick = {},
                )
                KlickButton(
                    text = "禁用态",
                    enabled = false,
                    onClick = {},
                )
            }
        }
    }
}
