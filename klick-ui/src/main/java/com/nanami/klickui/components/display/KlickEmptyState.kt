package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickEmptyState(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    icon: ImageVector = KlickIcons.Inbox,
    accent: KlickAccent = KlickAccent.Primary,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionVariant: KlickButtonVariant = KlickButtonVariant.Primary,
    actionAccent: KlickAccent = accent,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    bordered: Boolean = true,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedTitle = title ?: stringResource(R.string.klick_empty_state_title)

    val innerContent: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    if (bordered) {
                        PaddingValues(0.dp)
                    } else {
                        PaddingValues(horizontal = spacing.gutterLg, vertical = spacing.gutterXl)
                    },
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            KlickIconBadge(
                icon = icon,
                accent = accent,
                size = 56.dp,
                iconSize = 28.dp,
                shape = KlickTheme.shapes.medium,
                bordered = true,
            )
            Spacer(modifier = Modifier.height(spacing.gutterMd))
            KlickText(
                text = resolvedTitle,
                style = KlickTextStyle.HeadlineMedium,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(spacing.gutterXs))
                KlickText(
                    text = subtitle,
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                    textAlign = TextAlign.Center,
                )
            }

            val resolvedActionText = actionText?.takeIf { it.isNotBlank() }
            val resolvedSecondaryText = secondaryActionText?.takeIf { it.isNotBlank() }
            val showPrimary = resolvedActionText != null && onAction != null
            val showSecondary = resolvedSecondaryText != null && onSecondaryAction != null
            if (action != null || showPrimary || showSecondary) {
                Spacer(modifier = Modifier.height(spacing.gutterLg))
                if (action != null) {
                    action()
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showSecondary) {
                            KlickButton(
                                text = resolvedSecondaryText,
                                variant = KlickButtonVariant.Ghost,
                                onClick = onSecondaryAction,
                            )
                        }
                        if (showPrimary) {
                            KlickButton(
                                text = resolvedActionText,
                                variant = actionVariant,
                                accent = actionAccent,
                                onClick = onAction,
                            )
                        }
                    }
                }
            }
        }
    }

    if (bordered) {
        KlickSurface(
            modifier = modifier.fillMaxWidth(),
            shape = KlickTheme.shapes.large,
            backgroundColor = colors.surface,
            borderColor = colors.outline,
            shadowEnabled = true,
            contentPadding = PaddingValues(horizontal = spacing.gutterLg, vertical = spacing.gutterXl),
            contentAlignment = Alignment.Center,
        ) {
            innerContent()
        }
    } else {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            innerContent()
        }
    }
}

@Preview(name = "KlickEmptyState Light", showBackground = true)
@Composable
private fun KlickEmptyStateLightPreview() {
    KlickEmptyStatePreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickEmptyState Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickEmptyStateDarkPreview() {
    KlickEmptyStatePreviewContent(darkTheme = true)
}

@Composable
private fun KlickEmptyStatePreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickEmptyState(
                title = "No matching presets",
                subtitle = "Try adjusting your search filter or create a new preset.",
                accent = KlickAccent.Yellow,
                actionText = "Create Preset",
                onAction = {},
                secondaryActionText = "Reset",
                onSecondaryAction = {},
            )
            KlickEmptyState(
                subtitle = "Drop files here to begin processing.",
                accent = KlickAccent.Mint,
                bordered = false,
            )
        }
    }
}
