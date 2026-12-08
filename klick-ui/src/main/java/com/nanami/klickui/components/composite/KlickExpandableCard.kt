package com.nanami.klickui.components.composite

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.KlickButton
import com.nanami.klickui.components.KlickButtonVariant
import com.nanami.klickui.components.KlickDivider
import com.nanami.klickui.components.KlickIconBadge
import com.nanami.klickui.components.KlickStatusBadge
import com.nanami.klickui.components.KlickSurface
import com.nanami.klickui.components.KlickText
import com.nanami.klickui.components.KlickTextStyle
import com.nanami.klickui.components.formatKlickBadgeCount
import com.nanami.klickui.components.klickHardShadowOverflow
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

internal fun resolveKlickExpandArrowRotation(expanded: Boolean): Float =
    if (expanded) 180f else 0f

internal fun resolveKlickExpandableBadgeText(
    badgeText: String?,
    count: Int?,
): String? = when {
    !badgeText.isNullOrBlank() -> badgeText.trim()
    count != null && count >= 0 -> formatKlickBadgeCount(count)
    else -> null
}

@Composable
fun KlickExpandableCard(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeText: String? = null,
    count: Int? = null,
    badgeAccent: KlickAccent = KlickAccent.Primary,
    leading: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    shape: Shape = KlickTheme.shapes.medium,
    contentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.gutterLg),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val headerInteractionSource = remember { MutableInteractionSource() }
    val resolvedBadge = resolveKlickExpandableBadgeText(badgeText = badgeText, count = count)
    val arrowRotation by animateFloatAsState(
        targetValue = resolveKlickExpandArrowRotation(expanded),
        animationSpec = tween(
            durationMillis = KlickMotion.ModalExitDurationMillis,
            easing = KlickMotion.StandardEasing,
        ),
        label = "klickExpandableCardArrow",
    )

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
        borderColor = if (enabled) colors.outline else colors.outlineDisabled,
        shadowEnabled = enabled,
        enabled = enabled,
        interactionSource = headerInteractionSource,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = headerInteractionSource,
                        indication = null,
                        enabled = enabled,
                        role = Role.Button,
                        onClick = { onExpandedChange(!expanded) },
                    )
                    .padding(horizontal = spacing.gutterLg, vertical = spacing.gutterMd),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leading != null) {
                    Box(contentAlignment = Alignment.Center) {
                        leading()
                    }
                    Spacer(modifier = Modifier.width(spacing.gutterMd))
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    KlickText(
                        text = title,
                        style = KlickTextStyle.TitleMedium,
                        color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!subtitle.isNullOrBlank()) {
                        KlickText(
                            text = subtitle,
                            style = KlickTextStyle.LabelSmall,
                            color = colors.onSurfaceMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (resolvedBadge != null) {
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    KlickStatusBadge(
                        text = resolvedBadge,
                        accent = badgeAccent,
                    )
                }

                Spacer(modifier = Modifier.width(spacing.gutterSm))
                Icon(
                    imageVector = KlickIcons.KeyboardArrowDown,
                    contentDescription = stringResource(
                        if (expanded) R.string.klick_collapse else R.string.klick_expand,
                    ),
                    tint = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = arrowRotation },
                )
            }

            AnimatedVisibility(
                visible = expanded,
                modifier = Modifier
                    .fillMaxWidth()
                    .klickHardShadowOverflow(elevation.shadowOffset),
                enter = expandVertically(
                    animationSpec = KlickMotion.modalEnterSpec(),
                    expandFrom = Alignment.Top,
                ) + fadeIn(animationSpec = KlickMotion.modalEnterSpec()),
                exit = shrinkVertically(
                    animationSpec = KlickMotion.modalExitSpec(),
                    shrinkTowards = Alignment.Top,
                ) + fadeOut(animationSpec = KlickMotion.modalExitSpec()),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .absolutePadding(
                            right = elevation.shadowOffset,
                            bottom = elevation.shadowOffset,
                        ),
                ) {
                    KlickDivider(
                        thickness = 1.dp,
                        color = colors.divider,
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(contentPadding),
                        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                        content = content,
                    )
                }
            }
        }
    }
}

@Preview(name = "KlickExpandableCard Light", showBackground = true)
@Composable
private fun KlickExpandableCardLightPreview() {
    KlickExpandableCardPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickExpandableCard Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickExpandableCardDarkPreview() {
    KlickExpandableCardPreviewContent(darkTheme = true)
}

@Composable
private fun KlickExpandableCardPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickExpandableCard(
                title = "Advanced Export Options",
                subtitle = "Compression and metadata controls",
                count = 3,
                expanded = true,
                onExpandedChange = {},
                leading = {
                    KlickIconBadge(
                        icon = KlickIcons.Tune,
                        accent = KlickAccent.Mint,
                        size = 36.dp,
                        iconSize = 20.dp,
                    )
                },
            ) {
                KlickText(
                    text = "Inner shadowed controls stay unclipped during expand and collapse.",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KlickButton(
                        text = "Apply",
                        variant = KlickButtonVariant.Primary,
                        onClick = {},
                    )
                    KlickButton(
                        text = "Reset",
                        variant = KlickButtonVariant.Ghost,
                        onClick = {},
                    )
                }
            }
            KlickExpandableCard(
                title = "Batch Queue",
                subtitle = "12 items pending",
                count = 12,
                badgeAccent = KlickAccent.Blue,
                expanded = false,
                onExpandedChange = {},
            ) {}
            KlickExpandableCard(
                title = "Disabled Section",
                badgeText = "LOCKED",
                expanded = false,
                enabled = false,
                onExpandedChange = {},
            ) {}
        }
    }
}
