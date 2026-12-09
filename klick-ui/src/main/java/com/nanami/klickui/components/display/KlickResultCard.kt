package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickResultCard(
    title: String,
    modifier: Modifier = Modifier,
    onCopy: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onExport: (() -> Unit)? = null,
    contentBackgroundColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val copyDescription = stringResource(R.string.klick_copy)
    val shareDescription = stringResource(R.string.klick_share)
    val exportDescription = stringResource(R.string.klick_export)
    val resolvedBodyBg = contentBackgroundColor ?: colors.surfaceSubtle

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.medium,
        backgroundColor = colors.surface,
        borderColor = colors.outline,
        contentPadding = PaddingValues(spacing.gutterLg),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                KlickText(
                    text = title,
                    style = KlickTextStyle.TitleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onCopy != null) {
                        KlickIconButton(
                            icon = KlickIcons.ContentCopy,
                            contentDescription = copyDescription,
                            size = 34.dp,
                            iconSize = 18.dp,
                            backgroundColor = colors.surface,
                            onClick = onCopy,
                        )
                    }
                    if (onShare != null) {
                        KlickIconButton(
                            icon = KlickIcons.Share,
                            contentDescription = shareDescription,
                            size = 34.dp,
                            iconSize = 18.dp,
                            backgroundColor = colors.surface,
                            onClick = onShare,
                        )
                    }
                    if (onExport != null) {
                        KlickIconButton(
                            icon = KlickIcons.Download,
                            contentDescription = exportDescription,
                            size = 34.dp,
                            iconSize = 18.dp,
                            backgroundColor = colors.primary,
                            onClick = onExport,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.gutterMd))

            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = KlickTheme.shapes.small,
                backgroundColor = resolvedBodyBg,
                contentColor = colors.contentColorFor(resolvedBodyBg),
                borderColor = colors.borderColorFor(resolvedBodyBg),
                shadowEnabled = false,
                contentPadding = PaddingValues(spacing.gutterMd),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                    content = content,
                )
            }
        }
    }
}

@Preview(name = "KlickResultCard Light", showBackground = true)
@Composable
private fun KlickResultCardLightPreview() {
    KlickResultCardPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickResultCard Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickResultCardDarkPreview() {
    KlickResultCardPreviewContent(darkTheme = true)
}

@Composable
private fun KlickResultCardPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickResultCard(
                title = "输出令牌摘要",
                onCopy = {},
                onShare = {},
                onExport = {},
            ) {
                KlickText(text = "borderWidth: 1.5.dp", style = KlickTextStyle.LabelLarge)
                KlickText(
                    text = "shadowOffset: 2.dp (Light) / 3.dp (Dark)",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
        }
    }
}
