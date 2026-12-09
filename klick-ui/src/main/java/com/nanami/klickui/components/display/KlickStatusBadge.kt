package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

fun formatKlickBadgeCount(count: Int, maxCount: Int = 99): String {
    val safeMax = maxCount.coerceAtLeast(1)
    return when {
        count <= 0 -> "0"
        count > safeMax -> "$safeMax+"
        else -> count.toString()
    }
}

@Composable
fun KlickStatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    accent: KlickAccent? = null,
    backgroundColor: Color? = null,
    leadingIcon: ImageVector? = null,
    showDot: Boolean = false,
    shadowEnabled: Boolean = false,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedBg = backgroundColor ?: accent?.resolve(colors) ?: colors.surface
    val contentColor = colors.contentColorFor(resolvedBg)
    val borderColor = colors.borderColorFor(resolvedBg)

    KlickSurface(
        modifier = modifier,
        shape = KlickTheme.shapes.small,
        backgroundColor = resolvedBg,
        contentColor = contentColor,
        borderColor = borderColor,
        shadowEnabled = shadowEnabled,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(color = contentColor, shape = CircleShape)
                        .border(width = 1.dp, color = borderColor, shape = CircleShape),
                )
                Spacer(modifier = Modifier.width(spacing.gutterXs))
            }
            if (leadingIcon != null) {
                KlickIcon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.width(spacing.gutterXs))
            }
            KlickText(
                text = text,
                style = KlickTextStyle.LabelSmall,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun KlickStatusBadge(
    count: Int,
    modifier: Modifier = Modifier,
    maxCount: Int = 99,
    accent: KlickAccent = KlickAccent.Coral,
    shadowEnabled: Boolean = false,
) {
    val colors = KlickTheme.colors
    val resolvedBg = accent.resolve(colors)
    val contentColor = colors.contentColorFor(resolvedBg)
    val borderColor = colors.borderColorFor(resolvedBg)

    KlickSurface(
        modifier = modifier,
        shape = CircleShape,
        backgroundColor = resolvedBg,
        contentColor = contentColor,
        borderColor = borderColor,
        shadowEnabled = shadowEnabled,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        KlickText(
            text = formatKlickBadgeCount(count, maxCount),
            style = KlickTextStyle.LabelSmall,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            fontFamily = FontFamily.Monospace,
        )
    }
}

@Preview(name = "KlickStatusBadge Light", showBackground = true)
@Composable
private fun KlickStatusBadgeLightPreview() {
    KlickStatusBadgePreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickStatusBadge Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickStatusBadgeDarkPreview() {
    KlickStatusBadgePreviewContent(darkTheme = true)
}

@Composable
private fun KlickStatusBadgePreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Row(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickStatusBadge(text = "JSON", accent = KlickAccent.Mint)
            KlickStatusBadge(text = "运行中", accent = KlickAccent.Yellow, showDot = true)
            KlickStatusBadge(text = "推荐", accent = KlickAccent.Blue, leadingIcon = KlickIcons.Star)
            KlickStatusBadge(count = 8)
            KlickStatusBadge(count = 128, accent = KlickAccent.Purple)
        }
    }
}
