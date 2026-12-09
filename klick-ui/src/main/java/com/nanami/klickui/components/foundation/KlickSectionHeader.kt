package com.nanami.klickui.components.foundation

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        KlickText(
            text = title,
            style = KlickTextStyle.HeadlineMedium,
            color = KlickTheme.colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trailingContent != null) {
            trailingContent()
        }
    }
}

@Preview(name = "KlickSectionHeader Light", showBackground = true)
@Composable
private fun KlickSectionHeaderLightPreview() {
    KlickSectionHeaderPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSectionHeader Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSectionHeaderDarkPreview() {
    KlickSectionHeaderPreviewContent(darkTheme = true)
}

@Composable
private fun KlickSectionHeaderPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickSectionHeader(title = "日常效率")
        }
    }
}
