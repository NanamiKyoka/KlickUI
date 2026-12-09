package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickToolGridCard(
    title: String,
    icon: ImageVector,
    accent: KlickAccent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    badge: (@Composable () -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }

    KlickSurface(
        modifier = modifier,
        shape = KlickTheme.shapes.medium,
        backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
        borderColor = if (enabled) colors.outline else colors.outlineDisabled,
        shadowEnabled = enabled,
        enabled = enabled,
        onClick = onClick,
        onLongClick = onLongClick,
        role = Role.Button,
        interactionSource = resolvedInteraction,
        contentPadding = PaddingValues(spacing.gutterMd),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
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
                    size = 40.dp,
                    iconSize = 22.dp,
                )
                Spacer(modifier = Modifier.height(spacing.gutterSm))
                KlickText(
                    text = title,
                    style = KlickTextStyle.LabelMedium,
                    color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (badge != null) {
                Box(modifier = Modifier.align(Alignment.TopEnd)) {
                    badge()
                }
            }
        }
    }
}

@Preview(name = "KlickToolGridCard Light", showBackground = true)
@Composable
private fun KlickToolGridCardLightPreview() {
    KlickToolGridCardPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickToolGridCard Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickToolGridCardDarkPreview() {
    KlickToolGridCardPreviewContent(darkTheme = true)
}

@Composable
private fun KlickToolGridCardPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickToolGridCard(
                title = "图片压缩",
                icon = KlickIcons.Compress,
                accent = KlickAccent.Coral,
                onClick = {},
                modifier = Modifier.weight(1f),
            )
            KlickToolGridCard(
                title = "格式转换",
                icon = KlickIcons.SwapHoriz,
                accent = KlickAccent.Blue,
                onClick = {},
                modifier = Modifier.weight(1f),
            )
            KlickToolGridCard(
                title = "水平仪",
                icon = KlickIcons.Straighten,
                accent = KlickAccent.Purple,
                onClick = {},
                modifier = Modifier.weight(1f),
            )
        }
    }
}
