package com.nanami.klickui.sample.demos

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.navigation.KlickTopBar
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

@Immutable
data class SamplePageLayout(
    val title: String,
    val contentPadding: PaddingValues,
    val listState: LazyListState,
    val collapseProgress: State<Float>,
)

@Composable
fun SamplePageShell(
    title: String,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
    horizontalPadding: Dp = KlickTheme.spacing.pageMargin,
    bottomInset: Dp = 16.dp,
    maxContentWidth: Dp = Dp.Unspecified,
    content: @Composable (SamplePageLayout) -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val thresholdPx = with(LocalDensity.current) { 56.dp.toPx() }

    val isCollapsed by remember(listState, thresholdPx) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 ||
                listState.firstVisibleItemScrollOffset > thresholdPx
        }
    }
    val collapseProgress = animateFloatAsState(
        targetValue = if (isCollapsed) 1f else 0f,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "sampleHeaderCollapse",
    )

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val resolvedPadding = PaddingValues(
        start = horizontalPadding,
        top = spacing.gutterSm,
        end = horizontalPadding,
        bottom = bottomInset + navBarBottom,
    )

    val widthConstraint = if (maxContentWidth != Dp.Unspecified) {
        Modifier.widthIn(max = maxContentWidth)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .then(widthConstraint)
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = spacing.gutterSm),
            ) {
                KlickTopBar(
                    title = "",
                    onNavigateBack = onNavigateBack,
                    navigationDescription = navigationDescription,
                    actions = actions,
                )
                KlickText(
                    text = title,
                    style = KlickTextStyle.HeadlineMedium,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 52.dp)
                        .graphicsLayer {
                            alpha = collapseProgress.value
                        },
                )
            }
            KlickDivider(
                thickness = 1.dp,
                color = colors.outline.copy(alpha = 0.16f * collapseProgress.value),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .then(widthConstraint)
                .fillMaxWidth(),
        ) {
            content(
                SamplePageLayout(
                    title = title,
                    contentPadding = resolvedPadding,
                    listState = listState,
                    collapseProgress = collapseProgress,
                ),
            )
        }
    }
}

@Composable
fun DemoList(
    layout: SamplePageLayout,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        state = layout.listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = layout.contentPadding,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "sample-large-title") {
            SampleLargeTitle(
                title = layout.title,
                collapseProgress = layout.collapseProgress,
            )
        }
        content()
    }
}

@Composable
private fun SampleLargeTitle(
    title: String,
    collapseProgress: State<Float>,
) {
    KlickText(
        text = title,
        style = KlickTextStyle.HeadlineLarge,
        color = KlickTheme.colors.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val progress = collapseProgress.value.coerceIn(0f, 1f)
                alpha = 1f - progress
                val scale = 1f - 0.04f * progress
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0f, 0.5f)
            }
            .padding(horizontal = 4.dp, vertical = 2.dp),
    )
}

@Composable
fun LazyItemScope.SampleViewportBody(
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(20.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.fillParentMaxHeight())
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}

@Composable
fun DemoSection(
    title: String,
    footer: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = KlickTheme.spacing
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
    ) {
        KlickText(
            text = title,
            style = KlickTextStyle.LabelLarge,
            muted = true,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            content = content,
        )
        if (!footer.isNullOrBlank()) {
            KlickText(
                text = footer,
                style = KlickTextStyle.LabelSmall,
                muted = true,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
fun SampleGroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.large,
        borderWidth = KlickTheme.elevation.borderWidth,
        shadowEnabled = true,
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content,
        )
    }
}

@Composable
fun SampleGroupedRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    icon: ImageVector? = null,
    iconAccent: KlickAccent = KlickAccent.Primary,
    leadingContent: (@Composable () -> Unit)? = null,
    showTopSeparator: Boolean = true,
    showDisclosure: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val hasLeading = leadingContent != null || icon != null
    val separatorInset = if (hasLeading) {
        spacing.gutterLg + 36.dp + spacing.gutterMd
    } else {
        spacing.gutterLg
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (showTopSeparator) {
            KlickDivider(
                thickness = 1.dp,
                color = colors.divider,
                modifier = Modifier.padding(start = separatorInset),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            enabled = enabled,
                            role = Role.Button,
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = spacing.gutterLg, vertical = spacing.gutterMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(modifier = Modifier.width(spacing.gutterMd))
            } else if (icon != null) {
                KlickIconBadge(
                    icon = icon,
                    accent = iconAccent,
                    backgroundColor = if (enabled) iconAccent.resolve(colors) else colors.surface,
                    iconTint = if (enabled) {
                        colors.badgeIconColorFor(iconAccent.resolve(colors))
                    } else {
                        colors.onSurfaceDisabled
                    },
                    size = 36.dp,
                    iconSize = 19.dp,
                )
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
                        muted = true,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (!value.isNullOrBlank() || trailing != null || showDisclosure) {
                Spacer(modifier = Modifier.width(spacing.gutterSm))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                ) {
                    if (!value.isNullOrBlank()) {
                        KlickText(
                            text = value,
                            style = KlickTextStyle.BodyMedium,
                            muted = true,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (trailing != null) {
                        trailing()
                    }
                    if (showDisclosure) {
                        KlickIcon(
                            imageVector = KlickIcons.ChevronRight,
                            contentDescription = null,
                            tint = colors.onSurfaceMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
