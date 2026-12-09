package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.SizeTransform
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedContent
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

enum class KlickTopBarMode {
    Title,
    Search,
    Action,
}

internal fun resolveKlickActionBarSelectedCount(selectedCount: Int): Int =
    selectedCount.coerceAtLeast(0)

@Composable
fun KlickTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedNavDescription = navigationDescription ?: stringResource(R.string.klick_navigate_back)

    if (onNavigateBack == null) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            KlickText(
                text = title,
                style = KlickTextStyle.HeadlineLargeMobile,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                content = actions,
            )
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickIconButton(
                icon = KlickIcons.ArrowBack,
                contentDescription = resolvedNavDescription,
                onClick = onNavigateBack,
            )
            Spacer(modifier = Modifier.width(spacing.gutterSm))
            KlickText(
                text = title,
                style = KlickTextStyle.HeadlineMedium,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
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
    KlickShadowSafeAnimatedContent(
        targetState = mode,
        modifier = modifier.fillMaxWidth(),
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
            KlickTopBarMode.Title -> KlickTopBar(
                title = title,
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
                onNavigateBack = {},
                actions = {
                    KlickIconButton(
                        icon = KlickIcons.Tune,
                        contentDescription = "参数",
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
