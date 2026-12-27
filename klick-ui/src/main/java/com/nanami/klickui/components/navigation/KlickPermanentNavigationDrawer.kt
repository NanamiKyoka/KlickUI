package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.LocalKlickContentColor

internal fun resolveKlickPermanentDrawerWidthDp(
    containerWidthDp: Dp,
    desiredWidth: Dp,
    maxWidthFraction: Float,
    minContentWidth: Dp,
): Dp {
    val safeDesired = desiredWidth.coerceAtLeast(0.dp)
    if (containerWidthDp <= 0.dp) return safeDesired
    val safeFraction = maxWidthFraction.coerceIn(0.1f, 0.9f)
    val fractionCap = containerWidthDp * safeFraction
    val contentReserveCap = (containerWidthDp - minContentWidth.coerceAtLeast(0.dp)).coerceAtLeast(0.dp)
    return minOf(safeDesired, fractionCap, contentReserveCap).coerceAtLeast(0.dp)
}

internal fun resolveKlickPermanentDrawerInnerEdgeOnRight(
    side: KlickDrawerSide,
    layoutDirection: LayoutDirection,
): Boolean = (side == KlickDrawerSide.Start && layoutDirection == LayoutDirection.Ltr) ||
    (side == KlickDrawerSide.End && layoutDirection == LayoutDirection.Rtl)

internal fun resolveKlickPermanentDrawerSlideOffsetPx(
    currentWidthPx: Float,
    targetWidthPx: Float,
    side: KlickDrawerSide,
    layoutDirection: LayoutDirection,
): Float {
    val hiddenPx = (targetWidthPx - currentWidthPx).coerceAtLeast(0f)
    if (hiddenPx <= 0.01f) return 0f
    val innerEdgeOnRight = resolveKlickPermanentDrawerInnerEdgeOnRight(side, layoutDirection)
    return if (innerEdgeOnRight) -hiddenPx else hiddenPx
}

@Composable
fun KlickPermanentNavigationDrawer(
    drawerContent: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    side: KlickDrawerSide = KlickDrawerSide.Start,
    visible: Boolean = true,
    drawerWidth: Dp = 280.dp,
    maxDrawerWidthFraction: Float = 0.45f,
    minContentWidth: Dp = 240.dp,
    drawerContainerColor: Color = KlickTheme.colors.surfaceElevated,
    drawerBorderColor: Color = KlickTheme.colors.outline,
    shadowEnabled: Boolean = false,
    drawerWindowInsets: WindowInsets = WindowInsets.systemBars,
    drawerContentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.gutterLg),
    drawerPaneTitle: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val resolvedPaneTitle = drawerPaneTitle ?: stringResource(
        when (side) {
            KlickDrawerSide.Start -> R.string.klick_start_drawer
            KlickDrawerSide.End -> R.string.klick_end_drawer
        },
    )
    val sideWindowInsets = when (side) {
        KlickDrawerSide.Start -> drawerWindowInsets.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start)
        KlickDrawerSide.End -> drawerWindowInsets.only(WindowInsetsSides.Vertical + WindowInsetsSides.End)
    }
    val innerEdgeOnRight = resolveKlickPermanentDrawerInnerEdgeOnRight(side, layoutDirection)
    val panelContentColor = colors.contentColorFor(drawerContainerColor)
    val shadowColor = colors.shadow

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val resolvedWidth = resolveKlickPermanentDrawerWidthDp(
            containerWidthDp = maxWidth,
            desiredWidth = drawerWidth,
            maxWidthFraction = maxDrawerWidthFraction,
            minContentWidth = minContentWidth,
        )
        val animatedWidth by animateDpAsState(
            targetValue = if (visible) resolvedWidth else 0.dp,
            animationSpec = KlickMotion.navDockSlideSpec(),
            label = "klickPermanentDrawerWidth",
        )
        val isAnimatingWidth = animatedWidth < resolvedWidth - 0.5.dp
        val currentWidthPx = with(density) { animatedWidth.toPx() }
        val targetWidthPx = with(density) { resolvedWidth.toPx() }
        val slideOffsetPx = resolveKlickPermanentDrawerSlideOffsetPx(
            currentWidthPx = currentWidthPx,
            targetWidthPx = targetWidthPx,
            side = side,
            layoutDirection = layoutDirection,
        )

        val drawerPanel: @Composable () -> Unit = {
            if (animatedWidth > 0.5.dp && resolvedWidth > 0.5.dp) {
                Box(
                    modifier = Modifier
                        .width(animatedWidth)
                        .fillMaxHeight()
                        .zIndex(if (shadowEnabled) 1f else 0f)
                        .then(if (isAnimatingWidth) Modifier.clipToBounds() else Modifier),
                ) {
                    Box(
                        modifier = Modifier
                            .width(resolvedWidth)
                            .fillMaxHeight()
                            .graphicsLayer {
                                clip = false
                                translationX = slideOffsetPx
                            }
                            .drawBehind {
                                if (shadowEnabled && !isAnimatingWidth) {
                                    val shadowPx = elevation.shadowOffset.toPx()
                                    val left = if (innerEdgeOnRight) size.width else -shadowPx
                                    drawRect(
                                        color = shadowColor,
                                        topLeft = Offset(left, 0f),
                                        size = Size(shadowPx, size.height),
                                    )
                                }
                            }
                            .background(drawerContainerColor)
                            .drawWithContent {
                                drawContent()
                                val strokePx = elevation.borderWidth.toPx()
                                val x = if (innerEdgeOnRight) size.width - strokePx else 0f
                                drawRect(
                                    color = drawerBorderColor,
                                    topLeft = Offset(x, 0f),
                                    size = Size(strokePx, size.height),
                                )
                            }
                            .semantics {
                                isTraversalGroup = true
                                paneTitle = resolvedPaneTitle
                            },
                    ) {
                        CompositionLocalProvider(LocalKlickContentColor provides panelContentColor) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(sideWindowInsets)
                                    .padding(drawerContentPadding),
                                content = drawerContent,
                            )
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxSize()) {
            if (side == KlickDrawerSide.Start) {
                drawerPanel()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    content()
                }
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    content()
                }
                drawerPanel()
            }
        }
    }
}

@Preview(name = "KlickPermanentNavigationDrawer Light", showBackground = true, widthDp = 720, heightDp = 420)
@Composable
private fun KlickPermanentNavigationDrawerLightPreview() {
    KlickPermanentNavigationDrawerPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickPermanentNavigationDrawer Dark",
    showBackground = true,
    widthDp = 720,
    heightDp = 420,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickPermanentNavigationDrawerDarkPreview() {
    KlickPermanentNavigationDrawerPreviewContent(darkTheme = true)
}

@Composable
private fun KlickPermanentNavigationDrawerPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(KlickTheme.colors.canvas),
        ) {
            KlickPermanentNavigationDrawer(
                drawerWidth = 220.dp,
                drawerWindowInsets = WindowInsets(0),
                shadowEnabled = true,
                drawerContent = {
                    KlickText(text = "工作区", style = KlickTextStyle.HeadlineMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    KlickDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KlickNavigationDrawerItem(
                            label = "首页概览",
                            icon = KlickIcons.Home,
                            selected = true,
                            accent = KlickAccent.Yellow,
                            onClick = {},
                        )
                        KlickNavigationDrawerItem(
                            label = "本地文件夹",
                            icon = KlickIcons.Folder,
                            selected = false,
                            onClick = {},
                        )
                        KlickNavigationDrawerItem(
                            label = "偏好设置",
                            icon = KlickIcons.Settings,
                            selected = false,
                            onClick = {},
                        )
                    }
                },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    KlickText(
                        text = "宽屏主内容区（常驻侧栏不遮挡交互）",
                        style = KlickTextStyle.TitleMedium,
                    )
                }
            }
        }
    }
}
