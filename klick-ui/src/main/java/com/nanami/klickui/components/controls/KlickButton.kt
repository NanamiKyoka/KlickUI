package com.nanami.klickui.components.controls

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.display.KlickLoadingIndicator
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.rememberKlickPressProgress
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

enum class KlickButtonVariant {
    Primary,
    Accent,
    Surface,
    Destructive,
    Ghost,
}

internal data class KlickButtonStyleSpec(
    val shadowEnabled: Boolean,
    val borderWidth: Dp,
    val pressTranslation: Dp,
)

internal fun resolveKlickButtonStyleSpec(
    variant: KlickButtonVariant,
    interactive: Boolean,
    defaultBorderWidth: Dp,
    defaultPressTranslation: Dp,
    borderWidthOverride: Dp? = null,
): KlickButtonStyleSpec = when (variant) {
    KlickButtonVariant.Ghost -> KlickButtonStyleSpec(
        shadowEnabled = false,
        borderWidth = (borderWidthOverride ?: 0.dp).coerceAtLeast(0.dp),
        pressTranslation = if (interactive) 1.dp else 0.dp,
    )

    else -> KlickButtonStyleSpec(
        shadowEnabled = interactive,
        borderWidth = (borderWidthOverride ?: defaultBorderWidth).coerceAtLeast(0.dp),
        pressTranslation = defaultPressTranslation,
    )
}

@Composable
fun KlickButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: KlickButtonVariant = KlickButtonVariant.Primary,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    shape: Shape = KlickTheme.shapes.medium,
    borderWidth: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val interactive = enabled && !loading
    val styleSpec = resolveKlickButtonStyleSpec(
        variant = variant,
        interactive = interactive,
        defaultBorderWidth = elevation.borderWidth,
        defaultPressTranslation = elevation.pressTranslation,
        borderWidthOverride = borderWidth,
    )

    val containerColor = if (variant == KlickButtonVariant.Ghost) {
        if (!enabled) {
            Color.Transparent
        } else {
            val pressProgress = rememberKlickPressProgress(
                interactionSource = resolvedInteraction,
                pressed = loading && enabled,
                enabled = interactive,
            )
            val pressedTint = colors.onSurface.copy(alpha = if (colors.isDark) 0.12f else 0.08f)
            lerp(Color.Transparent, pressedTint, pressProgress.value)
        }
    } else {
        when {
            !enabled -> colors.disabledContainer
            variant == KlickButtonVariant.Primary -> colors.primary
            variant == KlickButtonVariant.Accent -> accent.resolve(colors)
            variant == KlickButtonVariant.Surface -> colors.surface
            variant == KlickButtonVariant.Destructive -> colors.error
            else -> colors.surface
        }
    }
    val contentColor = when {
        !enabled -> colors.onSurfaceDisabled
        variant == KlickButtonVariant.Ghost -> colors.onSurface
        else -> colors.contentColorFor(containerColor)
    }
    val borderColor = when {
        !enabled -> colors.outlineDisabled
        variant == KlickButtonVariant.Ghost -> colors.outline
        else -> colors.borderColorFor(containerColor)
    }

    KlickSurface(
        modifier = modifier,
        shape = shape,
        backgroundColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
        borderWidth = styleSpec.borderWidth,
        shadowEnabled = styleSpec.shadowEnabled,
        pressTranslation = styleSpec.pressTranslation,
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
                    trackColor = if (variant == KlickButtonVariant.Ghost) colors.surface else containerColor,
                    borderColor = borderColor,
                )
                Spacer(modifier = Modifier.width(spacing.gutterSm))
            } else if (leadingIcon != null) {
                KlickIcon(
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
                KlickIcon(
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
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KlickButton(
                    text = "Ghost",
                    variant = KlickButtonVariant.Ghost,
                    onClick = {},
                )
                KlickButton(
                    text = "Ghost 细描边",
                    variant = KlickButtonVariant.Ghost,
                    borderWidth = 1.dp,
                    leadingIcon = KlickIcons.Edit,
                    onClick = {},
                )
            }
        }
    }
}
