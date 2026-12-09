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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.display.KlickEmptyState
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.sample.demos.DemoList
import com.nanami.klickui.sample.demos.SamplePageLayout
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@Composable
fun CatalogHomeScreen(
    layout: SamplePageLayout,
    searchQuery: String,
    onClearSearch: () -> Unit,
    onOpenCategory: (ComponentCategory) -> Unit,
) {
    val fontScale = LocalDensity.current.fontScale
    val trimmed = searchQuery.trim()
    val filtered = remember(trimmed) {
        if (trimmed.isEmpty()) {
            ShowcaseCatalog.categories
        } else {
            ShowcaseCatalog.categories.filter { entry ->
                entry.title.contains(trimmed, ignoreCase = true) ||
                    entry.subtitle.contains(trimmed, ignoreCase = true) ||
                    entry.keywords.any { it.contains(trimmed, ignoreCase = true) }
            }
        }
    }

    DemoList(layout) {
        if (filtered.isEmpty()) {
            item(key = "catalog-empty") {
                KlickEmptyState(
                    title = "未找到匹配分类",
                    subtitle = "试试搜索 “Button”、“Slider”、“Dialog” 或 “WheelPicker”",
                    icon = KlickIcons.Search,
                    accent = KlickAccent.Primary,
                    actionText = "清空搜索词",
                    onAction = onClearSearch,
                )
            }
        } else {
            item(key = "catalog-grid") {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = when {
                        maxWidth < 280.dp || fontScale > 1.4f -> 1
                        maxWidth >= 680.dp -> 3
                        else -> 2
                    }
                    val rows = remember(filtered, columns) { filtered.chunked(columns) }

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
private fun CatalogCategoryCard(
    entry: CatalogCategoryEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            KlickIconBadge(
                icon = entry.icon,
                accent = entry.accent,
                size = 40.dp,
                iconSize = 20.dp,
            )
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
