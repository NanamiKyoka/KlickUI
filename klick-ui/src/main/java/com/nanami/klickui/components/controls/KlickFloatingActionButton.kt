package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

internal fun resolveKlickExtendedFabHorizontalPadding(expanded: Boolean): Dp =
    if (expanded) 18.dp else 16.dp

@Composable
fun KlickFloatingActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    size: Dp = 56.dp,
    shape: Shape = KlickTheme.shapes.large,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val containerColor = if (enabled) accent.resolve(colors) else colors.disabledContainer
    val contentColor = if (enabled) colors.contentColorFor(containerColor) else colors.onSurfaceDisabled
    val borderColor = if (enabled) colors.borderColorFor(containerColor) else colors.outlineDisabled

    KlickSurface(
        modifier = modifier.size(size),
        shape = shape,
        backgroundColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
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
            tint = contentColor,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
fun KlickFloatingActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    shape: Shape = CircleShape,
    enabled: Boolean = true,
    expanded: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val containerColor = if (enabled) accent.resolve(colors) else colors.disabledContainer
    val contentColor = if (enabled) colors.contentColorFor(containerColor) else colors.onSurfaceDisabled
    val borderColor = if (enabled) colors.borderColorFor(containerColor) else colors.outlineDisabled
    val horizontalPadding by animateDpAsState(
        targetValue = resolveKlickExtendedFabHorizontalPadding(expanded),
        animationSpec = KlickMotion.navPillSlideSpec(),
        label = "klickExtendedFabPadding",
    )

    KlickSurface(
        modifier = modifier
            .defaultMinSize(minWidth = 52.dp)
            .height(52.dp),
        shape = shape,
        backgroundColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
        shadowEnabled = enabled,
        enabled = enabled,
        onClick = onClick,
        role = Role.Button,
        interactionSource = resolvedInteraction,
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            KlickIcon(
                imageVector = icon,
                contentDescription = if (expanded) null else text,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(animationSpec = KlickMotion.stateSwitchSpec()) +
                    expandHorizontally(
                        animationSpec = KlickMotion.navPillSlideSpec(),
                        expandFrom = Alignment.Start,
                    ),
                exit = fadeOut(animationSpec = KlickMotion.stateSwitchSpec()) +
                    shrinkHorizontally(
                        animationSpec = KlickMotion.navPillSlideSpec(),
                        shrinkTowards = Alignment.Start,
                    ),
                label = "klickExtendedFabLabel",
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    KlickText(
                        text = text,
                        style = KlickTextStyle.LabelLarge,
                        color = contentColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview(name = "KlickFloatingActionButton Light", showBackground = true)
@Composable
private fun KlickFloatingActionButtonLightPreview() {
    KlickFloatingActionButtonPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickFloatingActionButton Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickFloatingActionButtonDarkPreview() {
    KlickFloatingActionButtonPreviewContent(darkTheme = true)
}

@Composable
private fun KlickFloatingActionButtonPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Row(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickFloatingActionButton(
                icon = KlickIcons.Add,
                contentDescription = "新建",
                onClick = {},
            )
            KlickFloatingActionButton(
                text = "快速导出",
                icon = KlickIcons.Bolt,
                accent = KlickAccent.Mint,
                expanded = true,
                onClick = {},
            )
            KlickFloatingActionButton(
                text = "快速导出",
                icon = KlickIcons.Bolt,
                accent = KlickAccent.Blue,
                expanded = false,
                onClick = {},
            )
            KlickFloatingActionButton(
                icon = KlickIcons.Add,
                contentDescription = "禁用",
                enabled = false,
                onClick = {},
            )
        }
    }
}
