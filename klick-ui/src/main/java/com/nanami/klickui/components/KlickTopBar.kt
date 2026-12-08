package com.nanami.klickui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickTheme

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
        }
    }
}
