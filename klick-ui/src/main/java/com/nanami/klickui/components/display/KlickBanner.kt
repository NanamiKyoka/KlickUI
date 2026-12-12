package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedVisibility
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickColors
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

enum class KlickBannerTone {
    Info,
    Success,
    Warning,
    Error,
    Neutral,
}

@Immutable
internal data class KlickBannerColors(
    val containerColor: Color,
    val contentColor: Color,
    val mutedContentColor: Color,
    val accentColor: Color,
    val onAccentColor: Color,
    val borderColor: Color,
    val accentBorderColor: Color,
)

internal fun resolveKlickBannerColors(
    tone: KlickBannerTone,
    colors: KlickColors,
): KlickBannerColors {
    val accentColor = when (tone) {
        KlickBannerTone.Info -> colors.accents.blue
        KlickBannerTone.Success -> colors.accents.mint
        KlickBannerTone.Warning -> colors.accents.yellow
        KlickBannerTone.Error -> colors.error
        KlickBannerTone.Neutral -> if (colors.isDark) colors.surfaceElevated else colors.surfaceSubtle
    }
    val containerColor = colors.surface
    return KlickBannerColors(
        containerColor = containerColor,
        contentColor = colors.contentColorFor(containerColor),
        mutedContentColor = colors.onSurfaceMuted,
        accentColor = accentColor,
        onAccentColor = colors.contentColorFor(accentColor),
        borderColor = if (tone == KlickBannerTone.Error) colors.outlineStrong else colors.outline,
        accentBorderColor = colors.borderColorFor(accentColor),
    )
}

internal fun resolveKlickBannerIcon(
    tone: KlickBannerTone,
    icon: ImageVector?,
): ImageVector = icon ?: when (tone) {
    KlickBannerTone.Info -> KlickIcons.Info
    KlickBannerTone.Success -> KlickIcons.Check
    KlickBannerTone.Warning -> KlickIcons.Warning
    KlickBannerTone.Error -> KlickIcons.Close
    KlickBannerTone.Neutral -> KlickIcons.Info
}

@Composable
fun KlickBanner(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    tone: KlickBannerTone = KlickBannerTone.Info,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    visible: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val bannerColors = resolveKlickBannerColors(tone = tone, colors = colors)
    val resolvedIcon = resolveKlickBannerIcon(tone = tone, icon = icon)
    val closeDescription = stringResource(R.string.klick_close)
    val toneDescription = when (tone) {
        KlickBannerTone.Info -> stringResource(R.string.klick_banner_info)
        KlickBannerTone.Success -> stringResource(R.string.klick_banner_success)
        KlickBannerTone.Warning -> stringResource(R.string.klick_banner_warning)
        KlickBannerTone.Error -> stringResource(R.string.klick_banner_error)
        KlickBannerTone.Neutral -> null
    }
    val stripeWidth = 6.dp
    val stripeDividerWidth = elevation.borderWidth

    KlickShadowSafeAnimatedVisibility(
        visible = visible,
        modifier = modifier.fillMaxWidth(),
        enter = expandVertically(
            animationSpec = KlickMotion.surfaceEnterSpec(),
            expandFrom = Alignment.Top,
        ) + fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()),
        exit = shrinkVertically(
            animationSpec = KlickMotion.surfaceExitSpec(),
            shrinkTowards = Alignment.Top,
        ) + fadeOut(animationSpec = KlickMotion.surfaceExitSpec()),
        label = "klickBannerVisibility",
    ) {
        KlickSurface(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (tone == KlickBannerTone.Error || tone == KlickBannerTone.Warning) {
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    } else {
                        Modifier
                    },
                ),
            shape = KlickTheme.shapes.medium,
            backgroundColor = bannerColors.containerColor,
            contentColor = bannerColors.contentColor,
            borderColor = bannerColors.borderColor,
            shadowEnabled = true,
            contentPadding = PaddingValues(0.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        val stripePx = stripeWidth.toPx()
                        val dividerPx = stripeDividerWidth.toPx()
                        val isRtl = layoutDirection == LayoutDirection.Rtl
                        val stripeLeft = if (isRtl) size.width - stripePx else 0f
                        val dividerLeft = if (isRtl) size.width - stripePx - dividerPx else stripePx
                        drawRect(
                            color = bannerColors.accentColor,
                            topLeft = Offset(stripeLeft, 0f),
                            size = Size(stripePx, size.height),
                        )
                        drawRect(
                            color = bannerColors.borderColor,
                            topLeft = Offset(dividerLeft, 0f),
                            size = Size(dividerPx, size.height),
                        )
                    }
                    .padding(start = stripeWidth + stripeDividerWidth)
                    .padding(horizontal = spacing.gutterMd, vertical = spacing.gutterMd),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    KlickIconBadge(
                        icon = resolvedIcon,
                        backgroundColor = bannerColors.accentColor,
                        iconTint = bannerColors.onAccentColor,
                        size = 34.dp,
                        iconSize = 18.dp,
                        shape = KlickTheme.shapes.small,
                        bordered = true,
                        contentDescription = toneDescription,
                    )

                    Spacer(modifier = Modifier.width(spacing.gutterMd))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (!title.isNullOrBlank()) {
                            KlickText(
                                text = title,
                                style = KlickTextStyle.TitleMedium,
                                color = bannerColors.contentColor,
                            )
                        }
                        KlickText(
                            text = message,
                            style = KlickTextStyle.BodyMedium,
                            color = if (!title.isNullOrBlank()) {
                                bannerColors.mutedContentColor
                            } else {
                                bannerColors.contentColor
                            },
                        )
                        if (!actionLabel.isNullOrBlank() && onAction != null) {
                            Spacer(modifier = Modifier.height(spacing.gutterXs))
                            KlickSurface(
                                shape = KlickTheme.shapes.small,
                                backgroundColor = bannerColors.accentColor,
                                contentColor = bannerColors.onAccentColor,
                                borderColor = bannerColors.accentBorderColor,
                                shadowEnabled = true,
                                onClick = onAction,
                                role = Role.Button,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                KlickText(
                                    text = actionLabel,
                                    style = KlickTextStyle.LabelMedium,
                                    color = bannerColors.onAccentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    if (onDismiss != null) {
                        Spacer(modifier = Modifier.width(spacing.gutterSm))
                        KlickSurface(
                            modifier = Modifier.size(28.dp),
                            shape = KlickTheme.shapes.small,
                            backgroundColor = colors.surfaceSubtle,
                            contentColor = colors.onSurface,
                            borderColor = colors.outline,
                            borderWidth = 1.dp,
                            shadowEnabled = false,
                            pressTranslation = 1.dp,
                            onClick = onDismiss,
                            role = Role.Button,
                            contentAlignment = Alignment.Center,
                        ) {
                            KlickIcon(
                                imageVector = KlickIcons.Close,
                                contentDescription = closeDescription,
                                tint = colors.onSurface,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "KlickBanner Light", showBackground = true)
@Composable
private fun KlickBannerLightPreview() {
    KlickBannerPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickBanner Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickBannerDarkPreview() {
    KlickBannerPreviewContent(darkTheme = true)
}

@Composable
private fun KlickBannerPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickBanner(
                title = "同步已就绪",
                message = "所有组件令牌配置已校验通过，可安全导出。",
                tone = KlickBannerTone.Info,
            )
            KlickBanner(
                title = "导出成功",
                message = "已生成 12 张高清资源包并保存至本地目录。",
                tone = KlickBannerTone.Success,
            )
            KlickBanner(
                title = "离线模式",
                message = "当前未连接到工作区服务，部分云端预设暂不可用。",
                tone = KlickBannerTone.Warning,
                actionLabel = "立即重连",
                onAction = {},
                onDismiss = {},
            )
            KlickBanner(
                title = "权限缺失",
                message = "需要授予文件写入权限才能覆盖历史导出记录。",
                tone = KlickBannerTone.Error,
                actionLabel = "去授权",
                onAction = {},
            )
            KlickBanner(
                message = "紧凑型中性提示：不含标题，用于展示精简状态说明。",
                tone = KlickBannerTone.Neutral,
            )
        }
    }
}
