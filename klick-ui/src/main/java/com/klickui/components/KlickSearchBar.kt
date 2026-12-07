package com.klickui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.klickui.icons.KlickIcons
import com.klickui.modifier.klickSurface
import com.klickui.theme.KlickTheme

@Composable
fun KlickSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "搜索 100+ 实用工具...",
    onSearch: (() -> Unit)? = null,
    showSubmitButton: Boolean = false,
    suggestions: List<String> = emptyList(),
    onSuggestionClick: ((String) -> Unit)? = null,
    enabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    var isFocused by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .klickSurface(
                    shape = KlickTheme.shapes.medium,
                    backgroundColor = colors.surface,
                    borderColor = colors.outline,
                    pressTranslation = elevation.searchFocusTranslation,
                    pressed = isFocused,
                    enabled = enabled,
                )
                .padding(horizontal = spacing.gutterMd, vertical = spacing.gutterSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            Icon(
                imageVector = KlickIcons.Search,
                contentDescription = null,
                tint = colors.onSurfaceMuted,
                modifier = Modifier.size(20.dp),
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    KlickText(
                        text = placeholder,
                        style = KlickTextStyle.BodyMedium,
                        color = colors.onSurfaceMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused },
                    enabled = enabled,
                    singleLine = true,
                    textStyle = KlickTheme.typography.bodyMedium.copy(color = colors.onSurface),
                    cursorBrush = SolidColor(colors.onSurface),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke() }),
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(KlickTheme.shapes.small)
                        .background(colors.canvas)
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            onClick = { onQueryChange("") },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = KlickIcons.Close,
                        contentDescription = "清空搜索",
                        tint = colors.onSurface,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            if (showSubmitButton && onSearch != null) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(KlickTheme.shapes.small)
                        .background(colors.canvas)
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            onClick = onSearch,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = KlickIcons.ArrowForward,
                        contentDescription = "提交搜索",
                        tint = colors.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        if (isFocused && suggestions.isNotEmpty() && onSuggestionClick != null) {
            Spacer(modifier = Modifier.height(spacing.gutterSm))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .klickSurface(
                        shape = KlickTheme.shapes.medium,
                        backgroundColor = colors.surface,
                        borderColor = colors.outline,
                    )
                    .padding(spacing.gutterSm),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
            ) {
                suggestions.forEach { suggestion ->
                    val interactionSource = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(KlickTheme.shapes.small)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Button,
                                onClick = { onSuggestionClick(suggestion) },
                            )
                            .padding(horizontal = spacing.gutterSm, vertical = spacing.gutterXs),
                    ) {
                        KlickText(
                            text = suggestion,
                            style = KlickTextStyle.BodyMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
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
            KlickSearchBar(
                query = "图片压缩",
                onQueryChange = {},
                showSubmitButton = true,
                onSearch = {},
            )
        }
    }
}
