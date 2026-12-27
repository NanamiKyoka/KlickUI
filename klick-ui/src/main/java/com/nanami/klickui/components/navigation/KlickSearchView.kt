package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickChip
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.delay

internal fun normalizeKlickSearchQuery(rawQuery: String): String = rawQuery.trim()

internal fun resolveKlickSearchOverlayEngaged(
    expanded: Boolean,
    overlayComposed: Boolean,
): Boolean = expanded || overlayComposed

internal fun updateKlickSearchHistory(
    history: List<String>,
    newQuery: String,
    maxEntries: Int = 10,
): List<String> {
    val normalized = normalizeKlickSearchQuery(newQuery)
    val safeMax = maxEntries.coerceAtLeast(0)
    if (normalized.isEmpty() || safeMax == 0) {
        return history.take(safeMax)
    }
    val deduped = history.filterNot { it.equals(normalized, ignoreCase = true) }
    return (listOf(normalized) + deduped).take(safeMax)
}

internal fun removeKlickSearchHistoryEntry(
    history: List<String>,
    target: String,
): List<String> = history.filterNot { it.equals(target, ignoreCase = true) }

internal fun filterKlickSearchSuggestions(
    suggestions: List<KlickSearchSuggestion>,
    query: String,
): List<KlickSearchSuggestion> {
    val normalized = normalizeKlickSearchQuery(query)
    if (normalized.isEmpty()) return suggestions
    return suggestions.filter { item ->
        item.title.contains(normalized, ignoreCase = true) ||
            (item.tag?.contains(normalized, ignoreCase = true) == true)
    }
}

@Stable
class KlickSearchViewState(
    initialExpanded: Boolean = false,
    initialQuery: String = "",
) {
    var expanded: Boolean by mutableStateOf(initialExpanded)
        private set

    var query: String by mutableStateOf(initialQuery)
        private set

    fun expand() {
        expanded = true
    }

    fun collapse() {
        expanded = false
    }

    fun updateExpanded(expanded: Boolean) {
        this.expanded = expanded
    }

    fun updateQuery(query: String) {
        this.query = query
    }

    fun clearQuery() {
        query = ""
    }

    companion object {
        val Saver: Saver<KlickSearchViewState, Any> = listSaver(
            save = { listOf(it.expanded, it.query) },
            restore = { saved ->
                KlickSearchViewState(
                    initialExpanded = saved.getOrNull(0) as? Boolean ?: false,
                    initialQuery = saved.getOrNull(1) as? String ?: "",
                )
            },
        )
    }
}

@Composable
fun rememberKlickSearchViewState(
    initialExpanded: Boolean = false,
    initialQuery: String = "",
): KlickSearchViewState = rememberSaveable(saver = KlickSearchViewState.Saver) {
    KlickSearchViewState(
        initialExpanded = initialExpanded,
        initialQuery = initialQuery,
    )
}

@Composable
private fun KlickSearchSafeBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = enabled, onBack = onBack)
    }
}

@Composable
fun KlickSearchView(
    state: KlickSearchViewState,
    modifier: Modifier = Modifier,
    onSearch: (String) -> Unit = {},
    placeholder: String? = null,
    onClear: (() -> Unit)? = null,
    enabled: Boolean = true,
    autoFocus: Boolean = true,
    closeOnBackPress: Boolean = true,
    closeOnSearch: Boolean = false,
    closeDescription: String? = null,
    paneTitle: String? = null,
    containerColor: Color = KlickTheme.colors.canvas,
    headerContainerColor: Color = KlickTheme.colors.surfaceElevated,
    windowInsets: WindowInsets = WindowInsets.systemBars,
    trailingActions: (@Composable RowScope.() -> Unit)? = null,
    headerContent: (@Composable ColumnScope.() -> Unit)? = null,
    anchorContent: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    KlickSearchView(
        query = state.query,
        onQueryChange = state::updateQuery,
        expanded = state.expanded,
        onExpandedChange = state::updateExpanded,
        modifier = modifier,
        onSearch = onSearch,
        placeholder = placeholder,
        onClear = onClear ?: state::clearQuery,
        enabled = enabled,
        autoFocus = autoFocus,
        closeOnBackPress = closeOnBackPress,
        closeOnSearch = closeOnSearch,
        closeDescription = closeDescription,
        paneTitle = paneTitle,
        containerColor = containerColor,
        headerContainerColor = headerContainerColor,
        windowInsets = windowInsets,
        trailingActions = trailingActions,
        headerContent = headerContent,
        anchorContent = anchorContent,
        content = content,
    )
}

@Composable
fun KlickSearchView(
    query: String,
    onQueryChange: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onSearch: (String) -> Unit = {},
    placeholder: String? = null,
    onClear: (() -> Unit)? = null,
    enabled: Boolean = true,
    autoFocus: Boolean = true,
    closeOnBackPress: Boolean = true,
    closeOnSearch: Boolean = false,
    closeDescription: String? = null,
    paneTitle: String? = null,
    containerColor: Color = KlickTheme.colors.canvas,
    headerContainerColor: Color = KlickTheme.colors.surfaceElevated,
    windowInsets: WindowInsets = WindowInsets.systemBars,
    trailingActions: (@Composable RowScope.() -> Unit)? = null,
    headerContent: (@Composable ColumnScope.() -> Unit)? = null,
    anchorContent: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val inputFocusRequester = remember { FocusRequester() }
    val overlayFocusRequester = remember { FocusRequester() }

    var shouldComposeOverlay by remember { mutableStateOf(expanded) }
    var animatingExpanded by remember { mutableStateOf(expanded) }

    LaunchedEffect(expanded) {
        if (expanded) {
            shouldComposeOverlay = true
            withFrameNanos { }
            animatingExpanded = true
        } else if (shouldComposeOverlay) {
            animatingExpanded = false
            keyboardController?.hide()
            focusManager.clearFocus(force = true)
            delay(KlickMotion.ModalExitDurationMillis.toLong())
            shouldComposeOverlay = false
        }
    }

    LaunchedEffect(expanded, autoFocus, enabled) {
        if (expanded) {
            focusManager.clearFocus(force = true)
            withFrameNanos { }
            if (autoFocus && enabled) {
                runCatching { inputFocusRequester.requestFocus() }
                keyboardController?.show()
            } else {
                runCatching { overlayFocusRequester.requestFocus() }
            }
        }
    }

    DisposableEffect(expanded) {
        onDispose {
            if (expanded) {
                keyboardController?.hide()
            }
        }
    }

    fun closeSearch() {
        keyboardController?.hide()
        focusManager.clearFocus(force = true)
        onExpandedChange(false)
    }

    val overlayEngaged = resolveKlickSearchOverlayEngaged(
        expanded = expanded,
        overlayComposed = shouldComposeOverlay,
    )
    if (anchorContent == null && !overlayEngaged) return

    val resolvedCloseDescription = closeDescription ?: stringResource(R.string.klick_close_search)
    val resolvedPaneTitle = paneTitle ?: stringResource(R.string.klick_search_view_pane)

    KlickSearchSafeBackHandler(
        enabled = closeOnBackPress && expanded,
        onBack = ::closeSearch,
    )

    val overlayAlpha by animateFloatAsState(
        targetValue = if (animatingExpanded) 1f else 0f,
        animationSpec = if (animatingExpanded) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickSearchViewAlpha",
    )
    val overlayOffsetY by animateDpAsState(
        targetValue = if (animatingExpanded) 0.dp else 18.dp,
        animationSpec = if (animatingExpanded) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
        label = "klickSearchViewOffsetY",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent { keyEvent ->
                if (closeOnBackPress &&
                    expanded &&
                    keyEvent.type == KeyEventType.KeyDown &&
                    keyEvent.key == Key.Escape
                ) {
                    closeSearch()
                    true
                } else {
                    false
                }
            },
    ) {
        if (anchorContent != null) {
            val backgroundIsolationModifier = if (overlayEngaged) {
                Modifier
                    .focusGroup()
                    .focusProperties {
                        canFocus = false
                        onEnter = { cancelFocusChange() }
                    }
                    .clearAndSetSemantics { hideFromAccessibility() }
            } else {
                Modifier
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(backgroundIsolationModifier),
            ) {
                anchorContent()
            }
        }

        if (shouldComposeOverlay) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = overlayAlpha
                        translationY = overlayOffsetY.toPx()
                    }
                    .background(containerColor)
                    .pointerInput(Unit) {
                        detectTapGestures { }
                    }
                    .focusRequester(overlayFocusRequester)
                    .focusGroup()
                    .focusProperties {
                        onExit = { cancelFocusChange() }
                    }
                    .focusTarget()
                    .semantics {
                        isTraversalGroup = true
                        this.paneTitle = resolvedPaneTitle
                        customActions = listOf(
                            CustomAccessibilityAction(label = resolvedCloseDescription) {
                                closeSearch()
                                true
                            },
                        )
                    }
                    .windowInsetsPadding(
                        windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                    )
                    .imePadding(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerContainerColor),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Top))
                            .padding(
                                start = spacing.pageMargin,
                                end = spacing.pageMargin + elevation.shadowOffset,
                                top = spacing.gutterSm,
                                bottom = spacing.gutterSm + elevation.shadowOffset,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickIconButton(
                            icon = KlickIcons.ArrowBack,
                            contentDescription = resolvedCloseDescription,
                            onClick = ::closeSearch,
                        )
                        Spacer(modifier = Modifier.width(spacing.gutterSm))
                        KlickSearchInputSurface(
                            query = query,
                            onQueryChange = onQueryChange,
                            modifier = Modifier.weight(1f),
                            placeholder = placeholder,
                            onSearch = { submitted ->
                                keyboardController?.hide()
                                onSearch(submitted)
                                if (closeOnSearch) {
                                    closeSearch()
                                }
                            },
                            onClear = onClear,
                            enabled = enabled,
                            contentPadding = PaddingValues(horizontal = spacing.gutterMd, vertical = 8.dp),
                            focusRequester = inputFocusRequester,
                        )
                        if (trailingActions != null) {
                            Spacer(modifier = Modifier.width(spacing.gutterSm))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                                content = trailingActions,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(elevation.borderWidth)
                            .background(colors.outlineStrong),
                    )
                }

                if (headerContent != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surface)
                            .padding(
                                horizontal = spacing.pageMargin,
                                vertical = spacing.gutterMd,
                            ),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        content = headerContent,
                    )
                    KlickDivider(
                        thickness = 1.dp,
                        color = colors.divider,
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    content = content,
                )
            }
        }
    }
}

@Composable
fun KlickSearchSuggestionItem(
    suggestion: KlickSearchSuggestion,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
    removeDescription: String? = null,
    showDivider: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val rowInteraction = remember { MutableInteractionSource() }
    val isFocused by rowInteraction.collectIsFocusedAsState()
    val resolvedRemoveDescription = removeDescription ?: stringResource(R.string.klick_remove_history)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isFocused) {
                        Modifier.border(width = 2.dp, color = colors.outlineFocus)
                    } else {
                        Modifier
                    },
                )
                .clickable(
                    interactionSource = rowInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(horizontal = spacing.pageMargin, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickIcon(
                imageVector = suggestion.icon,
                contentDescription = null,
                tint = colors.onSurfaceMuted,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(spacing.gutterMd))
            KlickText(
                text = suggestion.title,
                style = KlickTextStyle.LabelLarge,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (!suggestion.tag.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(spacing.gutterSm))
                KlickText(
                    text = suggestion.tag,
                    style = KlickTextStyle.LabelSmall,
                    muted = true,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.width(spacing.gutterSm))
            if (onRemove != null) {
                val removeInteraction = remember { MutableInteractionSource() }
                val isRemoveFocused by removeInteraction.collectIsFocusedAsState()
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .then(
                            if (isRemoveFocused) {
                                Modifier.border(2.dp, colors.outlineFocus, CircleShape)
                            } else {
                                Modifier
                            },
                        )
                        .clickable(
                            interactionSource = removeInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = onRemove,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    KlickIcon(
                        imageVector = KlickIcons.Close,
                        contentDescription = resolvedRemoveDescription,
                        tint = colors.onSurfaceMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
            } else {
                KlickIcon(
                    imageVector = KlickIcons.ArrowOutward,
                    contentDescription = null,
                    tint = colors.onSurfaceMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        if (showDivider) {
            KlickDivider(
                thickness = 1.dp,
                color = colors.divider,
            )
        }
    }
}

@Preview(name = "KlickSearchView Light", showBackground = true)
@Composable
private fun KlickSearchViewLightPreview() {
    KlickSearchViewPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSearchView Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSearchViewDarkPreview() {
    KlickSearchViewPreviewContent(darkTheme = true)
}

@Composable
private fun KlickSearchViewPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val suggestions = listOf(
            KlickSearchSuggestion("KlickFloatingToolbar", "Navigation", KlickIcons.Widgets),
            KlickSearchSuggestion("KlickSearchView", "Navigation", KlickIcons.Search),
            KlickSearchSuggestion("KlickSplitButton", "Controls", KlickIcons.Bolt),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp),
        ) {
            KlickSearchView(
                query = "Klick",
                onQueryChange = {},
                expanded = true,
                onExpandedChange = {},
                autoFocus = false,
                windowInsets = WindowInsets(0),
                headerContent = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KlickChip(
                            label = "全部",
                            selected = true,
                            selectedAccent = KlickAccent.Yellow,
                            onClick = {},
                        )
                        KlickChip(
                            label = "导航",
                            selected = false,
                            onClick = {},
                        )
                        KlickChip(
                            label = "控件",
                            selected = false,
                            onClick = {},
                        )
                    }
                },
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = KlickTheme.elevation.shadowOffset),
                ) {
                    itemsIndexed(suggestions) { index, item ->
                        KlickSearchSuggestionItem(
                            suggestion = item,
                            onClick = {},
                            onRemove = if (index == 0) ({}) else null,
                            showDivider = index < suggestions.lastIndex,
                        )
                    }
                }
            }
        }
    }
}
