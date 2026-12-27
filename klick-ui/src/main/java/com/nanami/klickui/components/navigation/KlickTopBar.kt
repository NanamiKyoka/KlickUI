package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedContent
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.LocalKlickContentColor

enum class KlickTopBarMode {
    Title,
    Search,
    Action,
}

internal fun resolveKlickActionBarSelectedCount(selectedCount: Int): Int =
    selectedCount.coerceAtLeast(0)

internal fun resolveKlickTopBarSubtitle(subtitle: String?): String? =
    subtitle?.trim()?.takeIf { it.isNotEmpty() }

@Composable
private fun KlickTopBarChrome(
    scrolled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val containerColor by animateColorAsState(
        targetValue = if (scrolled) colors.surface else Color.Transparent,
        animationSpec = KlickMotion.tabSwitchSpec(),
        label = "klickTopBarScrolledBg",
    )
    val dividerColor by animateColorAsState(
        targetValue = if (scrolled) colors.outline else Color.Transparent,
        animationSpec = KlickMotion.tabSwitchSpec(),
        label = "klickTopBarScrolledDivider",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = elevation.shadowOffset + 2.dp),
        ) {
            content()
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(elevation.borderWidth)
                .background(dividerColor),
        )
    }
}

@Composable
private fun KlickTopBarTitleBlock(
    title: String,
    subtitle: String?,
    centered: Boolean,
) {
    val colors = KlickTheme.colors
    val resolvedSubtitle = resolveKlickTopBarSubtitle(subtitle)
    val titleStyle = when {
        centered -> KlickTextStyle.HeadlineMedium
        resolvedSubtitle != null -> KlickTextStyle.HeadlineMedium
        else -> KlickTextStyle.HeadlineLargeMobile
    }
    val textAlign = if (centered) TextAlign.Center else null

    Column(
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        KlickText(
            text = title,
            style = titleStyle,
            color = colors.onSurface,
            textAlign = textAlign,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (resolvedSubtitle != null) {
            KlickText(
                text = resolvedSubtitle,
                style = KlickTextStyle.LabelSmall,
                color = colors.onSurfaceMuted,
                textAlign = textAlign,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun KlickTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    subtitle: String? = null,
    scrolled: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    KlickTopBar(
        titleContent = {
            KlickTopBarTitleBlock(
                title = title,
                subtitle = subtitle,
                centered = onNavigateBack != null,
            )
        },
        modifier = modifier,
        onNavigateBack = onNavigateBack,
        navigationDescription = navigationDescription,
        scrolled = scrolled,
        actions = actions,
    )
}

@Composable
fun KlickTopBar(
    titleContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    scrolled: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    KlickTopBarChrome(
        scrolled = scrolled,
        modifier = modifier,
    ) {
        KlickTopBarRow(
            titleContent = titleContent,
            onNavigateBack = onNavigateBack,
            navigationDescription = navigationDescription,
            actions = actions,
        )
    }
}

@Composable
private fun KlickTopBarRow(
    titleContent: @Composable () -> Unit,
    onNavigateBack: (() -> Unit)?,
    navigationDescription: String?,
    actions: @Composable RowScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedNavDescription = navigationDescription ?: stringResource(R.string.klick_navigate_back)

    if (onNavigateBack == null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                CompositionLocalProvider(LocalKlickContentColor provides colors.onSurface) {
                    titleContent()
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                content = actions,
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickIconButton(
                icon = KlickIcons.ArrowBack,
                contentDescription = resolvedNavDescription,
                onClick = onNavigateBack,
            )
            Spacer(modifier = Modifier.width(spacing.gutterSm))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalKlickContentColor provides colors.onSurface) {
                    titleContent()
                }
            }
            Spacer(modifier = Modifier.width(spacing.gutterSm))
            Box(
                modifier = Modifier
                    .widthIn(min = 40.dp)
                    .heightIn(min = 40.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    content = actions,
                )
            }
        }
    }
}

@Composable
fun KlickSearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    onSearch: (String) -> Unit = {},
    onClear: (() -> Unit)? = null,
    closeDescription: String? = null,
    autoFocus: Boolean = true,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val spacing = KlickTheme.spacing
    val resolvedCloseDescription = closeDescription ?: stringResource(R.string.klick_close_search)
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            focusRequester.requestFocus()
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KlickIconButton(
            icon = KlickIcons.ArrowBack,
            contentDescription = resolvedCloseDescription,
            onClick = onCloseSearch,
        )
        Spacer(modifier = Modifier.width(spacing.gutterSm))
        KlickSearchInputSurface(
            query = query,
            onQueryChange = onQueryChange,
            modifier = Modifier.weight(1f),
            placeholder = placeholder,
            onSearch = onSearch,
            onClear = onClear,
            enabled = enabled,
            contentPadding = PaddingValues(horizontal = spacing.gutterMd, vertical = 8.dp),
            focusRequester = focusRequester,
            interactionSource = interactionSource,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            modifier = Modifier.padding(start = spacing.gutterXs),
            content = actions,
        )
    }
}

@Composable
fun KlickActionTopBar(
    selectedCount: Int,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onSelectAll: (() -> Unit)? = null,
    onInvertSelection: (() -> Unit)? = null,
    selectedCountFormatter: ((Int) -> String)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    closeDescription: String? = null,
    selectAllDescription: String? = null,
    invertSelectionDescription: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val safeCount = resolveKlickActionBarSelectedCount(selectedCount)
    val resolvedCountText = selectedCountFormatter?.invoke(safeCount)
        ?: stringResource(R.string.klick_selected_count, safeCount)
    val resolvedCloseDesc = closeDescription ?: stringResource(R.string.klick_exit_selection)
    val resolvedSelectAllDesc = selectAllDescription ?: stringResource(R.string.klick_select_all)
    val resolvedInvertDesc = invertSelectionDescription ?: stringResource(R.string.klick_invert_selection)

    val containerColor = accent.resolve(colors)
    val contentColor = colors.contentColorFor(containerColor)
    val borderColor = colors.borderColorFor(containerColor)

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.medium,
        backgroundColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
        contentPadding = PaddingValues(horizontal = spacing.gutterSm, vertical = spacing.gutterXs),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickIconButton(
                icon = KlickIcons.Close,
                contentDescription = resolvedCloseDesc,
                onClick = onClose,
                size = 36.dp,
                iconSize = 18.dp,
            )
            Spacer(modifier = Modifier.width(spacing.gutterSm))
            KlickText(
                text = resolvedCountText,
                style = KlickTextStyle.HeadlineMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
            ) {
                if (onSelectAll != null) {
                    KlickIconButton(
                        icon = KlickIcons.SelectAll,
                        contentDescription = resolvedSelectAllDesc,
                        onClick = onSelectAll,
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                }
                if (onInvertSelection != null) {
                    KlickIconButton(
                        icon = KlickIcons.Flip,
                        contentDescription = resolvedInvertDesc,
                        onClick = onInvertSelection,
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                }
                actions()
            }
        }
    }
}

@Composable
fun KlickTopBar(
    title: String,
    mode: KlickTopBarMode,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    selectedCount: Int,
    onCloseActionMode: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    subtitle: String? = null,
    scrolled: Boolean = false,
    titleActions: @Composable RowScope.() -> Unit = {},
    searchPlaceholder: String? = null,
    onSearch: (String) -> Unit = {},
    onClearSearch: (() -> Unit)? = null,
    searchAutoFocus: Boolean = true,
    searchActions: @Composable RowScope.() -> Unit = {},
    onSelectAll: (() -> Unit)? = null,
    onInvertSelection: (() -> Unit)? = null,
    selectedCountFormatter: ((Int) -> String)? = null,
    actionAccent: KlickAccent = KlickAccent.Primary,
    actionBarActions: @Composable RowScope.() -> Unit = {},
) {
    KlickTopBar(
        titleContent = {
            KlickTopBarTitleBlock(
                title = title,
                subtitle = subtitle,
                centered = onNavigateBack != null,
            )
        },
        mode = mode,
        searchQuery = searchQuery,
        onSearchQueryChange = onSearchQueryChange,
        onCloseSearch = onCloseSearch,
        selectedCount = selectedCount,
        onCloseActionMode = onCloseActionMode,
        modifier = modifier,
        onNavigateBack = onNavigateBack,
        navigationDescription = navigationDescription,
        scrolled = scrolled,
        titleActions = titleActions,
        searchPlaceholder = searchPlaceholder,
        onSearch = onSearch,
        onClearSearch = onClearSearch,
        searchAutoFocus = searchAutoFocus,
        searchActions = searchActions,
        onSelectAll = onSelectAll,
        onInvertSelection = onInvertSelection,
        selectedCountFormatter = selectedCountFormatter,
        actionAccent = actionAccent,
        actionBarActions = actionBarActions,
    )
}

@Composable
fun KlickTopBar(
    titleContent: @Composable () -> Unit,
    mode: KlickTopBarMode,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    selectedCount: Int,
    onCloseActionMode: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    scrolled: Boolean = false,
    titleActions: @Composable RowScope.() -> Unit = {},
    searchPlaceholder: String? = null,
    onSearch: (String) -> Unit = {},
    onClearSearch: (() -> Unit)? = null,
    searchAutoFocus: Boolean = true,
    searchActions: @Composable RowScope.() -> Unit = {},
    onSelectAll: (() -> Unit)? = null,
    onInvertSelection: (() -> Unit)? = null,
    selectedCountFormatter: ((Int) -> String)? = null,
    actionAccent: KlickAccent = KlickAccent.Primary,
    actionBarActions: @Composable RowScope.() -> Unit = {},
) {
    KlickTopBarChrome(
        scrolled = scrolled,
        modifier = modifier,
    ) {
        KlickShadowSafeAnimatedContent(
            targetState = mode,
            modifier = Modifier.fillMaxWidth(),
            transitionSpec = {
                val enter = fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) +
                    slideInVertically(animationSpec = KlickMotion.surfaceEnterSpec()) { -it / 4 }
                val exit = fadeOut(animationSpec = KlickMotion.surfaceExitSpec()) +
                    slideOutVertically(animationSpec = KlickMotion.surfaceExitSpec()) { -it / 4 }
                (enter togetherWith exit).using(SizeTransform(clip = false))
            },
            label = "klickMultiStateTopBar",
        ) { targetMode ->
            when (targetMode) {
                KlickTopBarMode.Title -> KlickTopBarRow(
                    titleContent = titleContent,
                    onNavigateBack = onNavigateBack,
                    navigationDescription = navigationDescription,
                    actions = titleActions,
                )

                KlickTopBarMode.Search -> KlickSearchTopBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    onCloseSearch = onCloseSearch,
                    placeholder = searchPlaceholder,
                    onSearch = onSearch,
                    onClear = onClearSearch,
                    autoFocus = searchAutoFocus,
                    actions = searchActions,
                )

                KlickTopBarMode.Action -> KlickActionTopBar(
                    selectedCount = selectedCount,
                    onClose = onCloseActionMode,
                    onSelectAll = onSelectAll,
                    onInvertSelection = onInvertSelection,
                    selectedCountFormatter = selectedCountFormatter,
                    accent = actionAccent,
                    actions = actionBarActions,
                )
            }
        }
    }
}

@Preview(name = "KlickTopBar Light", showBackground = true)
@Composable
private fun KlickTopBarLightPreview() {
    KlickTopBarPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickTopBar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickTopBarDarkPreview() {
    KlickTopBarPreviewContent(darkTheme = true)
}

@Composable
private fun KlickTopBarPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickTopBar(
                title = "KlickUI",
                subtitle = "12 个本地工作区",
                scrolled = true,
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.Layers,
                        contentDescription = "组件信息",
                        onClick = {},
                    )
                },
            )
            KlickTopBar(
                title = "图片压缩",
                subtitle = "已加载 8 张素材",
                onNavigateBack = {},
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.Tune,
                        contentDescription = "参数",
                        onClick = {},
                    )
                },
            )
            KlickTopBar(
                titleContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KlickIcon(
                            imageVector = KlickIcons.Widgets,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        KlickText(text = "自定义槽", style = KlickTextStyle.HeadlineMedium)
                        KlickStatusBadge(text = "BETA", accent = KlickAccent.Mint)
                    }
                },
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.MoreVert,
                        contentDescription = "更多",
                        onClick = {},
                    )
                },
            )
            KlickSearchTopBar(
                query = "电锯人",
                onQueryChange = {},
                onCloseSearch = {},
                placeholder = "搜索书架漫画...",
                autoFocus = false,
            )
            KlickActionTopBar(
                selectedCount = 3,
                onClose = {},
                onSelectAll = {},
                onInvertSelection = {},
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.Delete,
                        contentDescription = "删除",
                        onClick = {},
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                },
            )
        }
    }
}

@Preview(name = "KlickSearchTopBar Light", showBackground = true)
@Composable
private fun KlickSearchTopBarLightPreview() {
    KlickTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickSearchTopBar(
                query = "间谍过家家",
                onQueryChange = {},
                onCloseSearch = {},
                placeholder = "搜索漫画、作者...",
                autoFocus = false,
            )
        }
    }
}

@Preview(
    name = "KlickSearchTopBar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSearchTopBarDarkPreview() {
    KlickTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickSearchTopBar(
                query = "",
                onQueryChange = {},
                onCloseSearch = {},
                placeholder = "搜索漫画、作者...",
                autoFocus = false,
            )
        }
    }
}

@Preview(name = "KlickActionTopBar Light", showBackground = true)
@Composable
private fun KlickActionTopBarLightPreview() {
    KlickTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickActionTopBar(
                selectedCount = 5,
                onClose = {},
                onSelectAll = {},
                onInvertSelection = {},
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.Delete,
                        contentDescription = "删除",
                        onClick = {},
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                },
            )
        }
    }
}

@Preview(
    name = "KlickActionTopBar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickActionTopBarDarkPreview() {
    KlickTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickActionTopBar(
                selectedCount = 5,
                onClose = {},
                onSelectAll = {},
                onInvertSelection = {},
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.Delete,
                        contentDescription = "删除",
                        onClick = {},
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                },
            )
        }
    }
}
