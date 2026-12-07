package com.klickui.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.klickui.components.KlickCard
import com.klickui.components.KlickText
import com.klickui.components.KlickTextStyle
import com.klickui.icons.KlickIcons
import com.klickui.theme.KlickTheme

@Composable
fun CatalogHomeScreen(
    onOpenComponent: (ComponentPage) -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val featured = ShowcaseCatalog.featuredSurface
    val rows = ShowcaseCatalog.items.chunked(2)

    Column(verticalArrangement = Arrangement.spacedBy(spacing.section)) {
        KlickText(
            text = "轻新粗野主义 · 物理按压触感组件库",
            style = KlickTextStyle.BodyMedium,
            muted = true,
        )

        KlickCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = featured.accent.resolve(colors),
            contentColor = colors.onAccent,
            borderColor = colors.outlineAccent,
            onClick = { onOpenComponent(featured.page) },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(KlickTheme.shapes.small)
                        .background(colors.accentBadgeBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = featured.icon,
                        contentDescription = null,
                        tint = colors.onAccentIcon,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Icon(
                    imageVector = KlickIcons.ArrowOutward,
                    contentDescription = null,
                    tint = colors.onAccent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.height(spacing.gutterMd))
            KlickText(
                text = featured.title,
                style = KlickTextStyle.HeadlineMedium,
                color = colors.onAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(spacing.gutterXs))
            KlickText(
                text = featured.subtitle,
                style = KlickTextStyle.LabelSmall,
                color = colors.onAccent.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            KlickText(
                text = "探索组件",
                style = KlickTextStyle.HeadlineMedium,
            )
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                    ) {
                        rowItems.forEach { item ->
                            CatalogComponentTile(
                                item = item,
                                onClick = { onOpenComponent(item.page) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CatalogComponentTile(
    item: ComponentCatalogItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val badgeColor = item.accent.resolve(colors)
    val iconTint = if (item.accent == AccentToken.Yellow) colors.onAccent else colors.onAccentIcon

    KlickCard(
        modifier = modifier,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(KlickTheme.shapes.small)
                .background(badgeColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.height(spacing.gutterMd))
        KlickText(
            text = item.title,
            style = KlickTextStyle.TitleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(spacing.gutterXs))
        KlickText(
            text = item.subtitle,
            style = KlickTextStyle.LabelSmall,
            muted = true,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
