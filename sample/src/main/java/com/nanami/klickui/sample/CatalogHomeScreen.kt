package com.nanami.klickui.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.sample.demos.DemoList
import com.nanami.klickui.sample.demos.DemoSection
import com.nanami.klickui.sample.demos.SamplePageLayout
import com.nanami.klickui.theme.KlickTheme

@Composable
fun CatalogHomeScreen(
    layout: SamplePageLayout,
    onOpenCategory: (ComponentCategory) -> Unit,
) {
    val fontScale = LocalDensity.current.fontScale
    val featured = ShowcaseCatalog.featuredSurfaces

    DemoList(layout) {
        item(key = "catalog-hero") {
            CatalogSurfaceHeroCard(
                entry = featured,
                onClick = { onOpenCategory(featured.category) },
            )
        }

        item(key = "catalog-explore") {
            DemoSection(title = "探索组件") {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = when {
                        maxWidth < 280.dp || fontScale > 1.4f -> 1
                        maxWidth >= 680.dp -> 3
                        else -> 2
                    }
                    val rows = remember(columns) { ShowcaseCatalog.categories.chunked(columns) }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowEntries ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                rowEntries.forEach { entry ->
                                    CatalogCategoryCard(
                                        entry = entry,
                                        onClick = { onOpenCategory(entry.category) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .heightIn(min = 124.dp),
                                    )
                                }
                                repeat(columns - rowEntries.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogSurfaceHeroCard(
    entry: CatalogCategoryEntry,
    onClick: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val bgColor = entry.accent.resolve(colors)
    val fgColor = colors.contentColorFor(bgColor)
    val badgeBg = fgColor
    val badgeTint = colors.contentColorFor(badgeBg)

    KlickSurface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 160.dp),
        shape = KlickTheme.shapes.large,
        backgroundColor = bgColor,
        contentColor = fgColor,
        borderColor = colors.borderColorFor(bgColor),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = spacing.gutterXl, vertical = 22.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickIconBadge(
                    icon = entry.icon,
                    backgroundColor = badgeBg,
                    iconTint = badgeTint,
                    size = 46.dp,
                    iconSize = 24.dp,
                )
                KlickIcon(
                    imageVector = KlickIcons.ChevronRight,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                KlickText(
                    text = entry.title,
                    style = KlickTextStyle.HeadlineLargeMobile,
                    color = fgColor,
                )
                KlickText(
                    text = entry.subtitle,
                    style = KlickTextStyle.BodyMedium,
                    color = fgColor.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
private fun CatalogCategoryCard(
    entry: CatalogCategoryEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    KlickSurface(
        modifier = modifier,
        shape = KlickTheme.shapes.large,
        onClick = onClick,
        contentPadding = PaddingValues(spacing.gutterLg),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                KlickIconBadge(
                    icon = entry.icon,
                    accent = entry.accent,
                    size = 40.dp,
                    iconSize = 20.dp,
                )
                if (!entry.implemented) {
                    KlickSurface(
                        shape = KlickTheme.shapes.small,
                        backgroundColor = colors.canvas,
                        contentColor = colors.onSurfaceMuted,
                        shadowEnabled = false,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        KlickText(
                            text = "占位",
                            style = KlickTextStyle.LabelSmall,
                            color = colors.onSurfaceMuted,
                            maxLines = 1,
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterXs)) {
                KlickText(
                    text = entry.title,
                    style = KlickTextStyle.TitleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                KlickText(
                    text = entry.subtitle,
                    style = KlickTextStyle.LabelSmall,
                    muted = true,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
