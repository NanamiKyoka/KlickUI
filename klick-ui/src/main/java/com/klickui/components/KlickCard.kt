package com.klickui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.klickui.icons.KlickIcons
import com.klickui.modifier.klickSurface
import com.klickui.theme.KlickTheme

@Composable
fun KlickCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    shape: Shape = KlickTheme.shapes.medium,
    backgroundColor: Color = KlickTheme.colors.surface,
    contentColor: Color = KlickTheme.colors.onSurface,
    borderColor: Color = KlickTheme.colors.outline,
    contentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.gutterLg),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .klickSurface(
                shape = shape,
                backgroundColor = backgroundColor,
                borderColor = borderColor,
                interactionSource = if (onClick != null) interactionSource else null,
                enabled = enabled,
            )
            .then(clickableModifier)
            .padding(contentPadding),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

@Composable
fun KlickBentoCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showArrow: Boolean = false,
    enabled: Boolean = true,
    minHeight: Dp = 112.dp,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val colors = KlickTheme.colors
    KlickCard(
        modifier = modifier.heightIn(min = minHeight),
        onClick = onClick,
        enabled = enabled,
        backgroundColor = accentColor,
        contentColor = colors.onAccent,
        borderColor = colors.outlineAccent,
        contentPadding = PaddingValues(KlickTheme.spacing.gutterLg),
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight - KlickTheme.spacing.gutterLg * 2),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(KlickTheme.shapes.small)
                        .background(colors.accentBadgeBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.onAccentIcon,
                        modifier = Modifier.size(22.dp),
                    )
                }
                if (showArrow) {
                    Icon(
                        imageVector = KlickIcons.ArrowOutward,
                        contentDescription = null,
                        tint = colors.onAccent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(KlickTheme.spacing.gutterMd))
            KlickText(
                text = title,
                style = KlickTextStyle.TitleMedium,
                color = colors.onAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun KlickToolCard(
    title: String,
    icon: ImageVector,
    iconContainerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContentColor: Color = KlickTheme.colors.onAccentIcon,
    badgeSize: Dp = 40.dp,
    iconSize: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.gutterMd),
    titleStyle: KlickTextStyle = KlickTextStyle.LabelMedium,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val colors = KlickTheme.colors
    KlickCard(
        modifier = modifier,
        onClick = onClick,
        enabled = enabled,
        backgroundColor = colors.surface,
        contentColor = colors.onSurface,
        borderColor = colors.outline,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(badgeSize)
                    .clip(KlickTheme.shapes.small)
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconContentColor,
                    modifier = Modifier.size(iconSize),
                )
            }
            Spacer(modifier = Modifier.height(KlickTheme.spacing.gutterSm))
            KlickText(
                text = title,
                style = titleStyle,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun KlickActionCard(
    title: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onCardClick: (() -> Unit)? = null,
) {
    KlickCard(
        modifier = modifier,
        onClick = onCardClick,
    ) {
        KlickText(
            text = title,
            style = KlickTextStyle.TitleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(KlickTheme.spacing.gutterXs))
            KlickText(
                text = subtitle,
                style = KlickTextStyle.LabelSmall,
                muted = true,
            )
        }
        Spacer(modifier = Modifier.height(KlickTheme.spacing.gutterMd))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            KlickText(
                text = actionLabel,
                style = KlickTextStyle.LabelMedium,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clip(KlickTheme.shapes.small)
                    .clickable(role = Role.Button, onClick = onActionClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}

@Preview(name = "KlickCard Light", showBackground = true)
@Composable
private fun KlickCardLightPreview() {
    KlickCardPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickCard Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickCardDarkPreview() {
    KlickCardPreviewContent(darkTheme = true)
}

@Composable
private fun KlickCardPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val colors = KlickTheme.colors
        val spacing = KlickTheme.spacing
        Column(
            modifier = Modifier
                .background(colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickBentoCard(
                    title = "计算器",
                    icon = KlickIcons.Calculate,
                    accentColor = colors.accentYellow,
                    showArrow = true,
                    onClick = {},
                    modifier = Modifier.weight(7f),
                )
                KlickBentoCard(
                    title = "二维码扫描",
                    icon = KlickIcons.QrCodeScanner,
                    accentColor = colors.accentMint,
                    onClick = {},
                    modifier = Modifier.weight(5f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickBentoCard(
                    title = "图片压缩",
                    icon = KlickIcons.Compress,
                    accentColor = colors.accentCoral,
                    onClick = {},
                    modifier = Modifier.weight(5f),
                )
                KlickBentoCard(
                    title = "单位换算",
                    icon = KlickIcons.SwapHoriz,
                    accentColor = if (colors.isDark) colors.accentElectricPurple else colors.accentBlue,
                    showArrow = true,
                    onClick = {},
                    modifier = Modifier.weight(7f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickToolCard(
                    title = "番茄专注",
                    icon = KlickIcons.Timer,
                    iconContainerColor = colors.accentCoral,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                KlickToolCard(
                    title = "直尺测量",
                    icon = KlickIcons.Straighten,
                    iconContainerColor = colors.accentMint,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                KlickToolCard(
                    title = "汇率换算",
                    icon = KlickIcons.SwapHoriz,
                    iconContainerColor = colors.accentBlue,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
            }
            KlickActionCard(
                title = "最近导出记录",
                subtitle = "已完成 3 项压缩",
                actionLabel = "查看",
                onActionClick = {},
                modifier = Modifier.width(260.dp),
            )
        }
    }
}
