package com.nanami.klickui.components.lists

import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.rememberKlickPressProgress
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.LocalKlickContentColor

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KlickListItem(
    headline: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    overlineText: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    selected: Boolean = false,
    accent: KlickAccent = KlickAccent.Primary,
    shape: Shape = KlickTheme.shapes.medium,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    shadowEnabled: Boolean = true,
    headlineMaxLines: Int = 1,
    supportingMaxLines: Int = 2,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = KlickTheme.spacing.gutterLg,
        vertical = KlickTheme.spacing.gutterMd,
    ),
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val groupedContext = LocalKlickGroupedRowContext.current
    val baseBg = when {
        !enabled -> colors.disabledContainer
        backgroundColor != null -> backgroundColor
        selected -> accent.resolve(colors)
        groupedContext != null -> Color.Transparent
        else -> colors.surface
    }
    val effectiveBg = if (baseBg == Color.Transparent && groupedContext != null) {
        groupedContext.containerColor
    } else {
        baseBg
    }
    val resolvedContentColor = if (!enabled) {
        colors.onSurfaceDisabled
    } else {
        colors.contentColorFor(effectiveBg)
    }
    val resolvedBorderColor = when {
        !enabled -> colors.outlineDisabled
        borderColor != null -> borderColor
        else -> colors.borderColorFor(effectiveBg)
    }
    val isClickable = onClick != null || onLongClick != null

    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                Box(contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(LocalKlickContentColor provides resolvedContentColor) {
                        leading()
                    }
                }
                Spacer(modifier = Modifier.width(spacing.gutterMd))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (!overlineText.isNullOrBlank()) {
                    KlickText(
                        text = overlineText,
                        style = KlickTextStyle.LabelSmall,
                        color = if (selected && enabled) {
                            resolvedContentColor.copy(alpha = 0.78f)
                        } else {
                            colors.onSurfaceMuted
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                KlickText(
                    text = headline,
                    style = KlickTextStyle.TitleMedium,
                    color = resolvedContentColor,
                    maxLines = headlineMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!supportingText.isNullOrBlank()) {
                    KlickText(
                        text = supportingText,
                        style = KlickTextStyle.LabelSmall,
                        color = if (!enabled) {
                            colors.onSurfaceMuted
                        } else if (selected) {
                            resolvedContentColor.copy(alpha = 0.82f)
                        } else {
                            colors.onSurfaceMuted
                        },
                        maxLines = supportingMaxLines,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (trailing != null) {
                Spacer(modifier = Modifier.width(spacing.gutterMd))
                CompositionLocalProvider(LocalKlickContentColor provides resolvedContentColor) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        content = trailing,
                    )
                }
            }
        }
    }

    if (groupedContext != null) {
        val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
        val pressProgress = rememberKlickPressProgress(
            interactionSource = resolvedInteraction,
            enabled = enabled && isClickable,
        )
        val animatedBg = if (enabled && isClickable) {
            resolveKlickGroupedRowPressedColor(
                baseColor = baseBg,
                groupContainerColor = groupedContext.containerColor,
                colors = colors,
                pressProgress = pressProgress.value,
            )
        } else {
            baseBg
        }
        val clickableModifier = if (isClickable) {
            Modifier.combinedClickable(
                interactionSource = resolvedInteraction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick ?: {},
                onLongClick = onLongClick,
            )
        } else {
            Modifier
        }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(animatedBg)
                .then(clickableModifier)
                .padding(contentPadding),
        ) {
            CompositionLocalProvider(
                LocalKlickContentColor provides resolvedContentColor,
                LocalKlickGroupedRowContext provides null,
            ) {
                rowContent()
            }
        }
    } else {
        KlickSurface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            backgroundColor = baseBg,
            contentColor = resolvedContentColor,
            borderColor = resolvedBorderColor,
            shadowEnabled = shadowEnabled && enabled,
            enabled = enabled,
            onClick = onClick,
            onLongClick = onLongClick,
            role = if (isClickable) Role.Button else null,
            interactionSource = interactionSource,
            contentPadding = contentPadding,
        ) {
            rowContent()
        }
    }
}

@Preview(name = "KlickListItem Light", showBackground = true)
@Composable
private fun KlickListItemLightPreview() {
    KlickListItemPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickListItem Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickListItemDarkPreview() {
    KlickListItemPreviewContent(darkTheme = true)
}

@Composable
private fun KlickListItemPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickListItem(
                headline = "Export Preset",
                supportingText = "PNG lossless · 2x density",
                overlineText = "DEFAULT",
                leading = {
                    KlickIconBadge(
                        icon = KlickIcons.Layers,
                        accent = KlickAccent.Yellow,
                        size = 36.dp,
                        iconSize = 20.dp,
                    )
                },
                trailing = {
                    KlickButton(
                        text = "Edit",
                        variant = KlickButtonVariant.Ghost,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        onClick = {},
                    )
                    KlickIconButton(
                        icon = KlickIcons.MoreVert,
                        contentDescription = "More",
                        size = 34.dp,
                        iconSize = 18.dp,
                        onClick = {},
                    )
                },
                onClick = {},
            )
            KlickListItem(
                headline = "Selected Layer",
                supportingText = "Tap or long-press to reorder",
                selected = true,
                accent = KlickAccent.Mint,
                leading = {
                    KlickIcon(
                        imageVector = KlickIcons.DragHandle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                trailing = {
                    KlickText(text = "48 ms", style = KlickTextStyle.LabelMedium)
                },
                onClick = {},
                onLongClick = {},
            )
            KlickListItem(
                headline = "Disabled Item",
                supportingText = "Flat surface without hard shadow",
                enabled = false,
                leading = {
                    KlickIcon(
                        imageVector = KlickIcons.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
            )
        }
    }
}
