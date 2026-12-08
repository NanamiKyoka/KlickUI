package com.nanami.klickui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

enum class KlickToastTone {
    Default,
    Success,
    Warning,
    Error,
}

@Composable
fun KlickToastBanner(
    message: String,
    visible: Boolean,
    modifier: Modifier = Modifier,
    tone: KlickToastTone = KlickToastTone.Default,
    icon: ImageVector? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation

    val backgroundColor = when (tone) {
        KlickToastTone.Default -> if (colors.isDark) colors.surfaceElevated else colors.inverseSurface
        KlickToastTone.Success -> colors.accents.mint
        KlickToastTone.Warning -> colors.accents.yellow
        KlickToastTone.Error -> colors.error
    }
    val contentColor = when (tone) {
        KlickToastTone.Default -> if (colors.isDark) colors.onSurface else colors.onInverseSurface
        else -> colors.contentColorFor(backgroundColor)
    }
    val borderColor = when (tone) {
        KlickToastTone.Default -> colors.outlineStrong
        else -> colors.borderColorFor(backgroundColor)
    }
    val resolvedIcon = icon ?: when (tone) {
        KlickToastTone.Default -> KlickIcons.Info
        KlickToastTone.Success -> KlickIcons.Check
        KlickToastTone.Warning -> KlickIcons.Warning
        KlickToastTone.Error -> KlickIcons.Close
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier.klickHardShadowOverflow(elevation.shadowOffset),
        enter = fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) +
            slideInVertically(animationSpec = KlickMotion.surfaceEnterSpec()) { it / 2 },
        exit = fadeOut(animationSpec = KlickMotion.surfaceExitSpec()) +
            slideOutVertically(animationSpec = KlickMotion.surfaceExitSpec()) { it / 2 },
    ) {
        Box(
            modifier = Modifier.absolutePadding(
                right = elevation.shadowOffset,
                bottom = elevation.shadowOffset,
            ),
        ) {
            KlickSurface(
                shape = CircleShape,
                backgroundColor = backgroundColor,
                contentColor = contentColor,
                borderColor = borderColor,
                contentPadding = PaddingValues(horizontal = spacing.gutterLg, vertical = spacing.gutterSm),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = resolvedIcon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    KlickText(
                        text = message,
                        style = KlickTextStyle.LabelMedium,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview(name = "KlickToastBanner Light", showBackground = true)
@Composable
private fun KlickToastBannerLightPreview() {
    KlickToastBannerPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickToastBanner Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickToastBannerDarkPreview() {
    KlickToastBannerPreviewContent(darkTheme = true)
}

@Composable
private fun KlickToastBannerPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            KlickToastBanner(message = "已复制设计令牌", visible = true, tone = KlickToastTone.Default)
            KlickToastBanner(message = "图片导出成功", visible = true, tone = KlickToastTone.Success)
            KlickToastBanner(message = "存储空间不足", visible = true, tone = KlickToastTone.Warning)
            KlickToastBanner(message = "文件格式不支持", visible = true, tone = KlickToastTone.Error)
        }
    }
}
