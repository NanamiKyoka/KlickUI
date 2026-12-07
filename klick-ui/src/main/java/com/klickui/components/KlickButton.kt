package com.klickui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.klickui.icons.KlickIcons
import com.klickui.modifier.klickSurface
import com.klickui.theme.KlickTheme

enum class KlickButtonVariant {
    Primary,
    Surface,
    Accent,
    Destructive,
}

@Composable
fun KlickButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: KlickButtonVariant = KlickButtonVariant.Primary,
    enabled: Boolean = true,
    shape: Shape = KlickTheme.shapes.medium,
    accentColor: Color = KlickTheme.colors.accentYellow,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val (backgroundColor, contentColor, borderColor) = when (variant) {
        KlickButtonVariant.Primary -> Triple(colors.primary, colors.onPrimary, colors.outline)
        KlickButtonVariant.Surface -> Triple(colors.surface, colors.onSurface, colors.outline)
        KlickButtonVariant.Accent -> Triple(accentColor, colors.onAccent, colors.outlineAccent)
        KlickButtonVariant.Destructive -> Triple(colors.accentCoral, colors.onAccent, colors.outlineAccent)
    }

    Row(
        modifier = modifier
            .klickSurface(
                shape = shape,
                backgroundColor = backgroundColor,
                borderColor = borderColor,
                interactionSource = interactionSource,
                enabled = enabled,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            ProvideTextStyle(value = KlickTheme.typography.labelLarge) {
                content()
            }
        }
    }
}

@Composable
fun KlickButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: KlickButtonVariant = KlickButtonVariant.Primary,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    shape: Shape = KlickTheme.shapes.medium,
    accentColor: Color = KlickTheme.colors.accentYellow,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    KlickButton(
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        enabled = enabled,
        shape = shape,
        accentColor = accentColor,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(KlickTheme.spacing.gutterSm))
        }
        KlickText(
            text = text,
            style = KlickTextStyle.LabelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun KlickIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    shape: Shape = KlickTheme.shapes.small,
    backgroundColor: Color = KlickTheme.colors.surface,
    contentColor: Color = KlickTheme.colors.onSurface,
    borderColor: Color = KlickTheme.colors.outline,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    Box(
        modifier = modifier
            .size(size)
            .klickSurface(
                shape = shape,
                backgroundColor = backgroundColor,
                borderColor = borderColor,
                interactionSource = interactionSource,
                enabled = enabled,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(iconSize),
        )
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickButton(text = "立即使用", onClick = {})
                KlickButton(text = "不可用", onClick = {}, enabled = false)
                KlickIconButton(
                    icon = KlickIcons.History,
                    contentDescription = "最近使用",
                    onClick = {},
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickButton(
                    text = "扫码识别",
                    leadingIcon = KlickIcons.QrCodeScanner,
                    variant = KlickButtonVariant.Surface,
                    onClick = {},
                )
                KlickButton(
                    text = "保存到相册",
                    variant = KlickButtonVariant.Accent,
                    onClick = {},
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickButton(
                    text = "确认清空",
                    variant = KlickButtonVariant.Destructive,
                    onClick = {},
                )
                KlickButton(
                    text = "薄荷绿",
                    variant = KlickButtonVariant.Accent,
                    accentColor = KlickTheme.colors.accentMint,
                    onClick = {},
                )
            }
        }
    }
}
