package com.nanami.klickui.components.composite

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.KlickIconBadge
import com.nanami.klickui.components.KlickStatusBadge
import com.nanami.klickui.components.KlickSurface
import com.nanami.klickui.components.KlickText
import com.nanami.klickui.components.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    subtitle: String? = null,
    trendLabel: String? = null,
    trendAccent: KlickAccent = KlickAccent.Mint,
    icon: ImageVector? = null,
    accent: KlickAccent = KlickAccent.Primary,
    onClick: (() -> Unit)? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    KlickSurface(
        modifier = modifier,
        shape = KlickTheme.shapes.medium,
        backgroundColor = colors.surface,
        borderColor = colors.outline,
        shadowEnabled = true,
        onClick = onClick,
        role = if (onClick != null) Role.Button else null,
        contentPadding = PaddingValues(spacing.gutterLg),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (icon != null) {
                        KlickIconBadge(
                            icon = icon,
                            accent = accent,
                            size = 28.dp,
                            iconSize = 16.dp,
                            bordered = true,
                        )
                        Spacer(modifier = Modifier.width(spacing.gutterSm))
                    }
                    KlickText(
                        text = title,
                        style = KlickTextStyle.LabelMedium,
                        muted = true,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!trendLabel.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    KlickStatusBadge(
                        text = trendLabel,
                        accent = trendAccent,
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.gutterSm))

            Row(verticalAlignment = Alignment.Bottom) {
                KlickText(
                    text = value,
                    style = KlickTextStyle.HeadlineLarge,
                    color = colors.onSurface,
                    fontFamily = FontFamily.Monospace,
                    fontFeatureSettings = "tnum",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!unit.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(spacing.gutterXs))
                    KlickText(
                        text = unit,
                        style = KlickTextStyle.LabelMedium,
                        muted = true,
                        modifier = Modifier.padding(bottom = 4.dp),
                        maxLines = 1,
                    )
                }
            }

            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(spacing.gutterXs))
                KlickText(
                    text = subtitle,
                    style = KlickTextStyle.LabelSmall,
                    muted = true,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(name = "KlickStatCard Light", showBackground = true)
@Composable
private fun KlickStatCardLightPreview() {
    KlickStatCardPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickStatCard Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickStatCardDarkPreview() {
    KlickStatCardPreviewContent(darkTheme = true)
}

@Composable
private fun KlickStatCardPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickStatCard(
                title = "已节省体积",
                value = "68.4",
                unit = "%",
                subtitle = "较原始 PNG 均值",
                trendLabel = "+12%",
                trendAccent = KlickAccent.Mint,
                icon = KlickIcons.Compress,
                accent = KlickAccent.Yellow,
                modifier = Modifier.weight(1f),
            )
            KlickStatCard(
                title = "处理耗时",
                value = "142",
                unit = "ms",
                subtitle = "16 张并发完成",
                icon = KlickIcons.Bolt,
                accent = KlickAccent.Blue,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
