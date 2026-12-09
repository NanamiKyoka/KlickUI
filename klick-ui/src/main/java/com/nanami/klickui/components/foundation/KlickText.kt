package com.nanami.klickui.components.foundation

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.LocalKlickContentColor

enum class KlickTextStyle {
    HeadlineLarge,
    HeadlineLargeMobile,
    HeadlineMedium,
    TitleMedium,
    LabelLarge,
    LabelMedium,
    BodyMedium,
    LabelSmall,
}

@Composable
fun KlickText(
    text: String,
    modifier: Modifier = Modifier,
    style: KlickTextStyle = KlickTextStyle.BodyMedium,
    color: Color = Color.Unspecified,
    muted: Boolean = false,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    textDecoration: TextDecoration? = null,
    fontFamily: FontFamily? = null,
    fontFeatureSettings: String? = null,
) {
    val resolvedColor = when {
        color != Color.Unspecified -> color
        muted -> KlickTheme.colors.onSurfaceMuted
        else -> LocalKlickContentColor.current
    }
    val baseStyle = style.toTextStyle()
    val resolvedStyle = if (
        fontFamily != null ||
        fontFeatureSettings != null ||
        textAlign != null ||
        textDecoration != null
    ) {
        baseStyle.copy(
            fontFamily = fontFamily ?: baseStyle.fontFamily,
            fontFeatureSettings = fontFeatureSettings ?: baseStyle.fontFeatureSettings,
            textAlign = textAlign ?: baseStyle.textAlign,
            textDecoration = textDecoration ?: baseStyle.textDecoration,
        )
    } else {
        baseStyle
    }
    BasicText(
        text = text,
        modifier = modifier,
        style = resolvedStyle,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        color = { resolvedColor },
    )
}

@Composable
private fun KlickTextStyle.toTextStyle(): TextStyle {
    val typography = KlickTheme.typography
    return when (this) {
        KlickTextStyle.HeadlineLarge -> typography.headlineLarge
        KlickTextStyle.HeadlineLargeMobile -> typography.headlineLargeMobile
        KlickTextStyle.HeadlineMedium -> typography.headlineMedium
        KlickTextStyle.TitleMedium -> typography.titleMedium
        KlickTextStyle.LabelLarge -> typography.labelLarge
        KlickTextStyle.LabelMedium -> typography.labelMedium
        KlickTextStyle.BodyMedium -> typography.bodyMedium
        KlickTextStyle.LabelSmall -> typography.labelSmall
    }
}

@Preview(name = "KlickText Light", showBackground = true)
@Composable
private fun KlickTextLightPreview() {
    KlickTextPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickText Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickTextDarkPreview() {
    KlickTextPreviewContent(darkTheme = true)
}

@Composable
private fun KlickTextPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KlickText(text = "全能工具箱", style = KlickTextStyle.HeadlineLarge)
            KlickText(text = "全能工具箱", style = KlickTextStyle.HeadlineLargeMobile)
            KlickText(text = "日常效率", style = KlickTextStyle.HeadlineMedium)
            KlickText(text = "计算器", style = KlickTextStyle.TitleMedium)
            KlickText(text = "立即使用", style = KlickTextStyle.LabelLarge)
            KlickText(text = "图片压缩", style = KlickTextStyle.LabelMedium)
            KlickText(text = "搜索 100+ 实用工具...", style = KlickTextStyle.BodyMedium, muted = true)
            KlickText(text = "已完成 3 项压缩", style = KlickTextStyle.LabelSmall, muted = true)
        }
    }
}
