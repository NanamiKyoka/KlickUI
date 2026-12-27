package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedVisibility
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

@Immutable
data class KlickSearchSuggestion(
    val title: String,
    val tag: String? = null,
    val icon: ImageVector = KlickIcons.History,
)

@Composable
fun KlickSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    suggestions: List<KlickSearchSuggestion> = emptyList(),
    showSuggestions: Boolean = false,
    onSuggestionClick: (KlickSearchSuggestion) -> Unit = {},
    onSearch: (String) -> Unit = {},
    onClear: (() -> Unit)? = null,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val spacing = KlickTheme.spacing
    val colors = KlickTheme.colors
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
    ) {
        KlickSearchInputSurface(
            query = query,
            onQueryChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder,
            onSearch = onSearch,
            onClear = onClear,
            enabled = enabled,
            interactionSource = resolvedInteraction,
        )

        KlickShadowSafeAnimatedVisibility(
            visible = showSuggestions && suggestions.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
            enter = expandVertically(
                animationSpec = KlickMotion.stateSwitchSpec(),
                expandFrom = Alignment.Top,
            ),
            exit = shrinkVertically(
                animationSpec = KlickMotion.stateSwitchSpec(),
                shrinkTowards = Alignment.Top,
            ),
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = KlickTheme.shapes.medium,
                backgroundColor = colors.surfaceElevated,
                borderColor = colors.outline,
            ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        suggestions.forEachIndexed { index, suggestion ->
                            KlickSearchSuggestionRow(
                                suggestion = suggestion,
                                index = index,
                                showDivider = index < suggestions.lastIndex,
                                onClick = { onSuggestionClick(suggestion) },
                            )
                        }
                    }
            }
        }
    }
}

@Composable
private fun KlickSearchSuggestionRow(
    suggestion: KlickSearchSuggestion,
    index: Int,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val interactionSource = remember(index) { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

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
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = spacing.gutterMd, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KlickIcon(
            imageVector = suggestion.icon,
            contentDescription = null,
            tint = colors.onSurfaceMuted,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(spacing.gutterSm))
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
        Spacer(modifier = Modifier.width(spacing.gutterXs))
        KlickIcon(
            imageVector = KlickIcons.ArrowOutward,
            contentDescription = null,
            tint = colors.onSurfaceMuted,
            modifier = Modifier.size(16.dp),
        )
    }
    if (showDivider) {
        KlickDivider(
            thickness = 1.dp,
            color = colors.divider,
        )
    }
}

@Composable
internal fun KlickSearchInputSurface(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    onSearch: (String) -> Unit = {},
    onClear: (() -> Unit)? = null,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = KlickTheme.spacing.gutterMd,
        vertical = 10.dp,
    ),
    focusRequester: FocusRequester? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val resolvedPlaceholder = placeholder ?: stringResource(R.string.klick_search_placeholder)
    val clearDescription = stringResource(R.string.klick_clear_search)
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()

    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.outlineDisabled
            isFocused -> colors.outlineFocus
            else -> colors.outline
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickSearchBarBorder",
    )

    KlickSurface(
        modifier = modifier,
        shape = KlickTheme.shapes.medium,
        backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
        borderColor = borderColor,
        shadowEnabled = enabled,
        pressed = isFocused && enabled,
        pressTranslation = elevation.searchFocusTranslation,
        enabled = enabled,
        contentPadding = contentPadding,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KlickIcon(
                imageVector = KlickIcons.Search,
                contentDescription = null,
                tint = if (isFocused && enabled) colors.onSurface else colors.onSurfaceMuted,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(spacing.gutterSm))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (focusRequester != null) {
                                Modifier.focusRequester(focusRequester)
                            } else {
                                Modifier
                            },
                        ),
                    enabled = enabled,
                    singleLine = true,
                    textStyle = KlickTheme.typography.bodyMedium.copy(
                        color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                    interactionSource = resolvedInteraction,
                    cursorBrush = SolidColor(colors.outlineFocus),
                    decorationBox = { innerTextField ->
                        if (query.isEmpty()) {
                            KlickText(
                                text = resolvedPlaceholder,
                                style = KlickTextStyle.BodyMedium,
                                color = colors.onSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    },
                )
            }
            if (query.isNotEmpty() && enabled) {
                Spacer(modifier = Modifier.width(spacing.gutterSm))
                val clearInteraction = remember { MutableInteractionSource() }
                val isClearFocused by clearInteraction.collectIsFocusedAsState()
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .then(
                            if (isClearFocused) {
                                Modifier.border(2.dp, colors.outlineFocus, CircleShape)
                            } else {
                                Modifier
                            },
                        )
                        .clickable(
                            interactionSource = clearInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = {
                                onClear?.invoke() ?: onQueryChange("")
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    KlickIcon(
                        imageVector = KlickIcons.Close,
                        contentDescription = clearDescription,
                        tint = colors.onSurfaceMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Preview(name = "KlickSearchBar Light", showBackground = true)
@Composable
private fun KlickSearchBarLightPreview() {
    KlickSearchBarPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSearchBar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSearchBarDarkPreview() {
    KlickSearchBarPreviewContent(darkTheme = true)
}

@Composable
private fun KlickSearchBarPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickSearchBar(
                query = "",
                onQueryChange = {},
            )
            Spacer(modifier = Modifier.height(4.dp))
            KlickSearchBar(
                query = "图片",
                onQueryChange = {},
                showSuggestions = true,
                suggestions = listOf(
                    KlickSearchSuggestion("图片压缩", "图片与PDF", KlickIcons.Compress),
                    KlickSearchSuggestion("格式转换", "图片与PDF", KlickIcons.SwapHoriz),
                ),
            )
        }
    }
}
