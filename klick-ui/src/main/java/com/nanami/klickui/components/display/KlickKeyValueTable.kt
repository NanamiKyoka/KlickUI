package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickTheme

@Immutable
data class KlickKeyValueRow(
    val key: String,
    val value: String,
    val monospaceValue: Boolean = true,
    val onCopy: (() -> Unit)? = null,
)

@Composable
fun KlickKeyValueTable(
    rows: List<KlickKeyValueRow>,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    if (rows.isEmpty() && title.isNullOrBlank()) return

    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val copyDescription = stringResource(R.string.klick_copy)

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.medium,
        backgroundColor = colors.surface,
        borderColor = colors.outline,
        shadowEnabled = true,
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (!title.isNullOrBlank()) {
                KlickText(
                    text = title,
                    style = KlickTextStyle.TitleMedium,
                    color = colors.onSurface,
                    modifier = Modifier.padding(horizontal = spacing.gutterLg, vertical = spacing.gutterMd),
                )
                if (rows.isNotEmpty()) {
                    KlickDivider()
                }
            }

            rows.forEachIndexed { index, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.gutterLg, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    KlickText(
                        text = row.key,
                        style = KlickTextStyle.LabelMedium,
                        muted = true,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(0.42f),
                    )
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    Row(
                        modifier = Modifier.weight(0.58f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                    ) {
                        KlickText(
                            text = row.value,
                            style = KlickTextStyle.BodyMedium,
                            color = colors.onSurface,
                            fontFamily = if (row.monospaceValue) FontFamily.Monospace else FontFamily.SansSerif,
                            fontFeatureSettings = if (row.monospaceValue) "tnum" else null,
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (row.onCopy != null) {
                            Spacer(modifier = Modifier.width(spacing.gutterSm))
                            KlickIconButton(
                                icon = KlickIcons.ContentCopy,
                                contentDescription = copyDescription,
                                size = 30.dp,
                                iconSize = 15.dp,
                                backgroundColor = colors.surfaceSubtle,
                                onClick = row.onCopy,
                            )
                        }
                    }
                }
                if (index < rows.lastIndex) {
                    KlickDivider(
                        thickness = 1.dp,
                        color = colors.divider,
                    )
                }
            }
        }
    }
}

@Preview(name = "KlickKeyValueTable Light", showBackground = true)
@Composable
private fun KlickKeyValueTableLightPreview() {
    KlickKeyValueTablePreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickKeyValueTable Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickKeyValueTableDarkPreview() {
    KlickKeyValueTablePreviewContent(darkTheme = true)
}

@Composable
private fun KlickKeyValueTablePreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickKeyValueTable(
                title = "图像导出参数",
                rows = listOf(
                    KlickKeyValueRow("分辨率", "1920 × 1080 px", onCopy = {}),
                    KlickKeyValueRow("色彩空间", "sRGB IEC61966-2.1", monospaceValue = false),
                    KlickKeyValueRow("压缩比率", "72% -> 248 KB", onCopy = {}),
                ),
            )
        }
    }
}
