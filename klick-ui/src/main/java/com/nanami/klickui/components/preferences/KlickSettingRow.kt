package com.nanami.klickui.components.preferences

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickSettingRow(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    trailing: @Composable () -> Unit = {},
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.medium,
        backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
        borderColor = if (enabled) colors.outline else colors.outlineDisabled,
        shadowEnabled = enabled,
        enabled = enabled,
        onClick = onClick,
        role = if (onClick != null) Role.Button else null,
        contentPadding = PaddingValues(horizontal = spacing.gutterLg, vertical = spacing.gutterMd),
    ) {
        KlickSettingRowHeader(
            title = title,
            icon = icon,
            accent = accent,
            subtitle = subtitle,
            enabled = enabled,
            trailing = trailing,
        )
    }
}

@Composable
internal fun KlickSettingRowHeader(
    title: String,
    icon: ImageVector,
    accent: KlickAccent,
    subtitle: String?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KlickIconBadge(
            icon = icon,
            accent = accent,
            backgroundColor = if (enabled) accent.resolve(colors) else colors.surface,
            iconTint = if (enabled) {
                colors.badgeIconColorFor(accent.resolve(colors))
            } else {
                colors.onSurfaceDisabled
            },
            size = 36.dp,
            iconSize = 20.dp,
        )
        Spacer(modifier = Modifier.width(spacing.gutterMd))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            KlickText(
                text = title,
                style = KlickTextStyle.TitleMedium,
                color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                KlickText(
                    text = subtitle,
                    style = KlickTextStyle.LabelSmall,
                    color = if (enabled) colors.onSurfaceMuted else colors.onSurfaceDisabled,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(spacing.gutterMd))
        Box(contentAlignment = Alignment.CenterEnd) {
            trailing()
        }
    }
}

@Composable
internal fun KlickPreferenceRowTrailing(
    summary: String?,
    showSummaryInTrailing: Boolean,
    enabled: Boolean,
    trailingIcon: ImageVector = KlickIcons.ChevronRight,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val contentColor = if (enabled) colors.onSurfaceMuted else colors.onSurfaceDisabled

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
    ) {
        if (showSummaryInTrailing && !summary.isNullOrBlank()) {
            KlickText(
                text = summary,
                style = KlickTextStyle.LabelMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 140.dp),
            )
        }
        KlickIcon(
            imageVector = trailingIcon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Preview(name = "KlickSettingRow Light", showBackground = true)
@Composable
private fun KlickSettingRowLightPreview() {
    KlickSettingRowPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSettingRow Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSettingRowDarkPreview() {
    KlickSettingRowPreviewContent(darkTheme = true)
}

@Composable
private fun KlickSettingRowPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickSettingRow(
                title = "物理按压触感",
                subtitle = "100ms press-down 机械反馈",
                icon = KlickIcons.TouchApp,
                accent = KlickAccent.Yellow,
            ) {
                KlickSwitch(checked = true, onCheckedChange = {})
            }
            KlickSettingRow(
                title = "布局方向",
                icon = KlickIcons.Tune,
                accent = KlickAccent.Mint,
                onClick = {},
            ) {
                KlickText(text = "LTR", style = KlickTextStyle.LabelMedium, muted = true)
            }
        }
    }
}
