package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedVisibility
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickColors
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

enum class KlickBadgeTone {
    Error,
    Primary,
    Success,
    Warning,
    Info,
    Neutral,
}

@Immutable
internal data class KlickBadgeColors(
    val containerColor: Color,
    val contentColor: Color,
    val borderColor: Color,
)

internal fun resolveKlickBadgeColors(
    tone: KlickBadgeTone,
    colors: KlickColors,
): KlickBadgeColors {
    val containerColor = when (tone) {
        KlickBadgeTone.Error -> colors.error
        KlickBadgeTone.Primary -> colors.primary
        KlickBadgeTone.Success -> colors.accents.mint
        KlickBadgeTone.Warning -> colors.accents.yellow
        KlickBadgeTone.Info -> colors.accents.blue
        KlickBadgeTone.Neutral -> colors.surfaceElevated
    }
    return KlickBadgeColors(
        containerColor = containerColor,
        contentColor = colors.contentColorFor(containerColor),
        borderColor = colors.borderColorFor(containerColor),
    )
}

internal fun formatKlickBadgeDisplayCount(
    count: Int,
    maxCount: Int = 99,
): String = formatKlickBadgeCount(count = count, maxCount = maxCount)

internal fun resolveKlickBadgeLabel(
    count: Int?,
    maxCount: Int = 99,
    text: String? = null,
): String? = when {
    !text.isNullOrBlank() -> text.trim()
    count != null -> formatKlickBadgeDisplayCount(count = count, maxCount = maxCount)
    else -> null
}

internal fun calculateKlickBadgePosition(
    contentSize: IntSize,
    badgeSize: IntSize,
    alignment: Alignment,
    layoutDirection: LayoutDirection,
    offsetPx: IntOffset = IntOffset.Zero,
): IntOffset {
    val anchorPoint = alignment.align(
        size = IntSize.Zero,
        space = contentSize,
        layoutDirection = layoutDirection,
    )
    val directedOffsetX = if (layoutDirection == LayoutDirection.Rtl) -offsetPx.x else offsetPx.x
    return IntOffset(
        x = anchorPoint.x - badgeSize.width / 2 + directedOffsetX,
        y = anchorPoint.y - badgeSize.height / 2 + offsetPx.y,
    )
}

@Composable
fun KlickBadge(
    modifier: Modifier = Modifier,
    count: Int? = null,
    maxCount: Int = 99,
    text: String? = null,
    tone: KlickBadgeTone = KlickBadgeTone.Error,
    showBorder: Boolean = true,
) {
    val targetColors = resolveKlickBadgeColors(tone = tone, colors = KlickTheme.colors)
    val containerColor by animateColorAsState(
        targetValue = targetColors.containerColor,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickBadgeContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = targetColors.contentColor,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickBadgeContent",
    )
    val borderColor by animateColorAsState(
        targetValue = targetColors.borderColor,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickBadgeBorder",
    )
    val label = resolveKlickBadgeLabel(count = count, maxCount = maxCount, text = text)
    val borderWidth = if (showBorder) KlickTheme.elevation.borderWidth else 0.dp

    if (label == null) {
        Box(
            modifier = modifier
                .size(if (showBorder) 10.dp else 8.dp)
                .background(color = containerColor, shape = CircleShape)
                .then(
                    if (showBorder) {
                        Modifier.border(width = borderWidth, color = borderColor, shape = CircleShape)
                    } else {
                        Modifier
                    },
                )
                .clip(CircleShape),
        )
    } else {
        val minSize = if (showBorder) 20.dp else 18.dp
        val horizontalPadding = if (label.length <= 1) 4.dp else 6.dp
        val verticalPadding = if (showBorder) 2.dp else 1.dp
        val textStyle = KlickTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 13.sp,
            fontFeatureSettings = "tnum",
        )

        Box(
            modifier = modifier
                .defaultMinSize(minWidth = minSize, minHeight = minSize)
                .background(color = containerColor, shape = CircleShape)
                .then(
                    if (showBorder) {
                        Modifier.border(width = borderWidth, color = borderColor, shape = CircleShape)
                    } else {
                        Modifier
                    },
                )
                .clip(CircleShape)
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = label,
                style = textStyle,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                color = { contentColor },
            )
        }
    }
}

private const val BadgeAnchorLayoutId = "klickBadgeAnchor"
private const val BadgeOverlayLayoutId = "klickBadgeOverlay"

@Composable
fun KlickBadgeBox(
    badge: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    alignment: Alignment = Alignment.TopEnd,
    offset: DpOffset = DpOffset((-2).dp, 2.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    Layout(
        modifier = modifier,
        content = {
            Box(
                modifier = Modifier.layoutId(BadgeAnchorLayoutId),
                contentAlignment = Alignment.Center,
                content = content,
            )
            Box(modifier = Modifier.layoutId(BadgeOverlayLayoutId)) {
                KlickShadowSafeAnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(animationSpec = KlickMotion.stateSwitchSpec()) +
                        scaleIn(animationSpec = KlickMotion.stateSwitchSpec(), initialScale = 0.72f),
                    exit = fadeOut(animationSpec = KlickMotion.stateSwitchSpec()) +
                        scaleOut(animationSpec = KlickMotion.stateSwitchSpec(), targetScale = 0.72f),
                    label = "klickBadgeVisibility",
                ) {
                    badge()
                }
            }
        },
    ) { measurables, constraints ->
        val anchorMeasurable = measurables.first { it.layoutId == BadgeAnchorLayoutId }
        val badgeMeasurable = measurables.first { it.layoutId == BadgeOverlayLayoutId }

        val anchorPlaceable = anchorMeasurable.measure(constraints)
        val badgePlaceable = badgeMeasurable.measure(Constraints())
        val offsetPx = IntOffset(
            x = offset.x.roundToPx(),
            y = offset.y.roundToPx(),
        )
        val badgePosition = calculateKlickBadgePosition(
            contentSize = IntSize(anchorPlaceable.width, anchorPlaceable.height),
            badgeSize = IntSize(badgePlaceable.width, badgePlaceable.height),
            alignment = alignment,
            layoutDirection = layoutDirection,
            offsetPx = offsetPx,
        )

        layout(anchorPlaceable.width, anchorPlaceable.height) {
            anchorPlaceable.place(0, 0)
            if (badgePlaceable.width > 0 && badgePlaceable.height > 0) {
                badgePlaceable.place(badgePosition.x, badgePosition.y)
            }
        }
    }
}

@Preview(name = "KlickBadge Light", showBackground = true)
@Composable
private fun KlickBadgeLightPreview() {
    KlickBadgePreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickBadge Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickBadgeDarkPreview() {
    KlickBadgePreviewContent(darkTheme = true)
}

@Composable
private fun KlickBadgePreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val colors = KlickTheme.colors
        Column(
            modifier = Modifier
                .background(colors.canvas)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickBadge(tone = KlickBadgeTone.Error)
                KlickBadge(tone = KlickBadgeTone.Primary)
                KlickBadge(tone = KlickBadgeTone.Success)
                KlickBadge(tone = KlickBadgeTone.Warning)
                KlickBadge(tone = KlickBadgeTone.Info)
                KlickBadge(tone = KlickBadgeTone.Neutral)
                KlickBadge(tone = KlickBadgeTone.Error, showBorder = false)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickBadge(count = 3, tone = KlickBadgeTone.Error)
                KlickBadge(count = 99, tone = KlickBadgeTone.Primary)
                KlickBadge(count = 128, tone = KlickBadgeTone.Info)
                KlickBadge(text = "NEW", tone = KlickBadgeTone.Warning)
                KlickBadge(text = "VIP", tone = KlickBadgeTone.Success)
                KlickBadge(count = 8, tone = KlickBadgeTone.Neutral, showBorder = false)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickBadgeBox(badge = { KlickBadge(tone = KlickBadgeTone.Error) }) {
                    KlickIconButton(
                        icon = KlickIcons.Inbox,
                        contentDescription = "收件箱",
                        onClick = {},
                    )
                }
                KlickBadgeBox(badge = { KlickBadge(count = 9, tone = KlickBadgeTone.Error) }) {
                    KlickIconButton(
                        icon = KlickIcons.Bookmark,
                        contentDescription = "收藏",
                        backgroundColor = colors.primary,
                        onClick = {},
                    )
                }
                KlickBadgeBox(badge = { KlickBadge(count = 120, tone = KlickBadgeTone.Primary) }) {
                    KlickIconBadge(
                        icon = KlickIcons.Layers,
                        accent = KlickAccent.Mint,
                        bordered = true,
                    )
                }
                KlickBadgeBox(badge = { KlickBadge(text = "NEW", tone = KlickBadgeTone.Warning) }) {
                    KlickIconBadge(
                        icon = KlickIcons.Star,
                        accent = KlickAccent.Blue,
                        bordered = true,
                    )
                }
                KlickBadgeBox(badge = { KlickBadge(tone = KlickBadgeTone.Success) }) {
                    KlickIconButton(
                        icon = KlickIcons.Person,
                        contentDescription = "个人中心",
                        shape = CircleShape,
                        onClick = {},
                    )
                }
            }
        }
    }
}
