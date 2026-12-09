package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    backgroundColor: Color = accent.resolve(KlickTheme.colors),
    iconTint: Color = KlickTheme.colors.badgeIconColorFor(backgroundColor),
    contentDescription: String? = null,
    size: Dp = 40.dp,
    iconSize: Dp = 22.dp,
    shape: Shape = KlickTheme.shapes.small,
    bordered: Boolean = false,
) {
    val colors = KlickTheme.colors
    val borderWidth = KlickTheme.elevation.borderWidth

    Box(
        modifier = modifier
            .size(size)
            .background(color = backgroundColor, shape = shape)
            .then(
                if (bordered) {
                    Modifier.border(
                        width = borderWidth,
                        color = colors.borderColorFor(backgroundColor),
                        shape = shape,
                    )
                } else {
                    Modifier
                },
            )
            .clip(shape),
        contentAlignment = Alignment.Center,
    ) {
        KlickIcon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Preview(name = "KlickIconBadge Light", showBackground = true)
@Composable
private fun KlickIconBadgeLightPreview() {
    KlickIconBadgePreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickIconBadge Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickIconBadgeDarkPreview() {
    KlickIconBadgePreviewContent(darkTheme = true)
}

@Composable
private fun KlickIconBadgePreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Row(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            KlickIconBadge(icon = KlickIcons.Calculate, accent = KlickAccent.Yellow)
            KlickIconBadge(icon = KlickIcons.Compress, accent = KlickAccent.Coral)
            KlickIconBadge(icon = KlickIcons.SwapHoriz, accent = KlickAccent.Mint)
            KlickIconBadge(icon = KlickIcons.QrCodeScanner, accent = KlickAccent.Blue)
            KlickIconBadge(icon = KlickIcons.Timer, accent = KlickAccent.Purple)
            KlickIconBadge(icon = KlickIcons.Straighten, accent = KlickAccent.ElectricPurple)
        }
    }
}
