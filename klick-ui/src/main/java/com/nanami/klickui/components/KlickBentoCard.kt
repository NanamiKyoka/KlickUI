package com.nanami.klickui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickBentoCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    backgroundColor: Color = accent.resolve(KlickTheme.colors),
    titleStyle: KlickTextStyle = KlickTextStyle.TitleMedium,
    minHeight: Dp = 104.dp,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val resolvedBg = if (enabled) backgroundColor else colors.disabledContainer
    val resolvedContent = if (enabled) colors.contentColorFor(resolvedBg) else colors.onSurfaceDisabled
    val resolvedBorder = if (enabled) colors.borderColorFor(resolvedBg) else colors.outlineDisabled
    val badgeBg = if (enabled) resolvedContent else colors.surface
    val badgeTint = if (enabled) colors.contentColorFor(badgeBg) else colors.onSurfaceDisabled

    KlickSurface(
        modifier = modifier.defaultMinSize(minHeight = minHeight),
        shape = KlickTheme.shapes.medium,
        backgroundColor = resolvedBg,
        contentColor = resolvedContent,
        borderColor = resolvedBorder,
        shadowEnabled = enabled,
        enabled = enabled,
        onClick = onClick,
        role = Role.Button,
        interactionSource = resolvedInteraction,
        contentPadding = PaddingValues(spacing.gutterLg),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = badgeBg,
                        shape = KlickTheme.shapes.small,
                    )
                    .clip(KlickTheme.shapes.small),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeTint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.height(spacing.gutterSm))
            KlickText(
                text = title,
                style = titleStyle,
                color = resolvedContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(name = "KlickBentoCard Light", showBackground = true)
@Composable
private fun KlickBentoCardLightPreview() {
    KlickBentoCardPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickBentoCard Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickBentoCardDarkPreview() {
    KlickBentoCardPreviewContent(darkTheme = true)
}

@Composable
private fun KlickBentoCardPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KlickBentoCard(
                    title = "计算器",
                    icon = KlickIcons.Calculate,
                    accent = KlickAccent.Yellow,
                    onClick = {},
                    modifier = Modifier.weight(7f),
                )
                KlickBentoCard(
                    title = "二维码",
                    icon = KlickIcons.QrCodeScanner,
                    accent = KlickAccent.Mint,
                    onClick = {},
                    modifier = Modifier.weight(5f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KlickBentoCard(
                    title = "图片压缩",
                    icon = KlickIcons.Compress,
                    accent = KlickAccent.Coral,
                    onClick = {},
                    modifier = Modifier.weight(5f),
                )
                KlickBentoCard(
                    title = "快捷转换",
                    icon = KlickIcons.SwapHoriz,
                    accent = KlickAccent.ElectricPurple,
                    titleStyle = KlickTextStyle.HeadlineMedium,
                    onClick = {},
                    modifier = Modifier.weight(7f),
                )
            }
        }
    }
}
