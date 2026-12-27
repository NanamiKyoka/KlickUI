package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickFloatingActionButton
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.components.overlays.KlickToastHost
import com.nanami.klickui.components.overlays.KlickToastHostState
import com.nanami.klickui.components.overlays.rememberKlickToastHostState
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@Immutable
internal data class KlickScaffoldMetrics(
    val contentTopPadding: Dp,
    val contentBottomPadding: Dp,
    val fabBottomOffset: Dp,
    val toastBottomOffset: Dp,
)

internal fun resolveKlickScaffoldMetrics(
    topBarHeight: Dp,
    bottomBarHeight: Dp,
    fabHeight: Dp,
    topInset: Dp,
    bottomInset: Dp,
    gutterMd: Dp,
    gutterLg: Dp,
): KlickScaffoldMetrics {
    val safeTopBar = topBarHeight.coerceAtLeast(0.dp)
    val safeBottomBar = bottomBarHeight.coerceAtLeast(0.dp)
    val safeFab = fabHeight.coerceAtLeast(0.dp)
    val safeTopInset = topInset.coerceAtLeast(0.dp)
    val safeBottomInset = bottomInset.coerceAtLeast(0.dp)
    val safeGutterMd = gutterMd.coerceAtLeast(0.dp)
    val safeGutterLg = gutterLg.coerceAtLeast(0.dp)

    val contentTopPadding = if (safeTopBar > 0.dp) safeTopBar else safeTopInset
    val fabBottomOffset = if (safeBottomBar > 0.dp) {
        safeBottomBar + safeGutterMd
    } else {
        safeBottomInset + safeGutterLg
    }
    val contentBottomPadding = when {
        safeFab > 0.dp -> fabBottomOffset + safeFab + safeGutterLg
        safeBottomBar > 0.dp -> safeBottomBar + safeGutterLg
        else -> safeBottomInset
    }
    val toastBottomOffset = when {
        safeFab > 0.dp -> fabBottomOffset + safeFab + safeGutterMd
        safeBottomBar > 0.dp -> safeBottomBar + safeGutterLg
        else -> safeBottomInset + safeGutterLg
    }

    return KlickScaffoldMetrics(
        contentTopPadding = contentTopPadding,
        contentBottomPadding = contentBottomPadding,
        fabBottomOffset = fabBottomOffset,
        toastBottomOffset = toastBottomOffset,
    )
}

internal fun resolveKlickScaffoldBarHorizontalMargin(
    applyHorizontalMargin: Boolean,
    pageMargin: Dp,
): Dp = if (applyHorizontalMargin) pageMargin.coerceAtLeast(0.dp) else 0.dp

internal fun resolveKlickScaffoldFabX(
    layoutWidth: Int,
    fabWidth: Int,
    leftInsetPx: Int,
    rightInsetPx: Int,
    horizontalMarginPx: Int,
    layoutDirection: LayoutDirection,
): Int {
    val safeWidth = layoutWidth.coerceAtLeast(0)
    val safeFabWidth = fabWidth.coerceAtLeast(0)
    val safeLeftInset = leftInsetPx.coerceAtLeast(0)
    val safeRightInset = rightInsetPx.coerceAtLeast(0)
    val safeMargin = horizontalMarginPx.coerceAtLeast(0)

    return if (layoutDirection == LayoutDirection.Rtl) {
        (safeLeftInset + safeMargin).coerceAtMost((safeWidth - safeFabWidth).coerceAtLeast(0))
    } else {
        (safeWidth - safeRightInset - safeMargin - safeFabWidth).coerceAtLeast(0)
    }
}

private enum class KlickScaffoldSlot {
    TopBar,
    BottomBar,
    Fab,
    Toast,
    Content,
}

@Composable
fun KlickScaffold(
    modifier: Modifier = Modifier,
    containerColor: Color = KlickTheme.colors.canvas,
    contentWindowInsets: WindowInsets = WindowInsets.systemBars,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    floatingActionButton: (@Composable () -> Unit)? = null,
    toastHostState: KlickToastHostState? = null,
    toastHost: @Composable (KlickToastHostState) -> Unit = { KlickToastHost(hostState = it) },
    applyTopBarHorizontalMargin: Boolean = true,
    applyBottomBarHorizontalMargin: Boolean = true,
    content: @Composable (PaddingValues) -> Unit,
) {
    val spacing = KlickTheme.spacing
    val topBarHorizontalMargin = resolveKlickScaffoldBarHorizontalMargin(
        applyHorizontalMargin = applyTopBarHorizontalMargin,
        pageMargin = spacing.pageMargin,
    )
    val bottomBarHorizontalMargin = resolveKlickScaffoldBarHorizontalMargin(
        applyHorizontalMargin = applyBottomBarHorizontalMargin,
        pageMargin = spacing.pageMargin,
    )

    SubcomposeLayout(
        modifier = modifier
            .fillMaxSize()
            .background(containerColor),
    ) { constraints ->
        val layoutWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth
        val layoutHeight = if (constraints.hasBoundedHeight) constraints.maxHeight else constraints.minHeight
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)

        val topBarPlaceables = if (topBar != null) {
            subcompose(KlickScaffoldSlot.TopBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(containerColor)
                        .windowInsetsPadding(
                            contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                        )
                        .padding(horizontal = topBarHorizontalMargin, vertical = spacing.gutterSm),
                ) {
                    topBar()
                }
            }.map { it.measure(looseConstraints) }
        } else {
            emptyList()
        }

        val bottomBarPlaceables = if (bottomBar != null) {
            subcompose(KlickScaffoldSlot.BottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            contentWindowInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                        )
                        .padding(
                            start = bottomBarHorizontalMargin,
                            end = bottomBarHorizontalMargin,
                            bottom = spacing.gutterLg,
                        ),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    bottomBar()
                }
            }.map { it.measure(looseConstraints) }
        } else {
            emptyList()
        }

        val fabPlaceables = if (floatingActionButton != null) {
            subcompose(KlickScaffoldSlot.Fab) {
                Box {
                    floatingActionButton()
                }
            }.map { it.measure(looseConstraints) }
        } else {
            emptyList()
        }

        val toastPlaceables = if (toastHostState != null) {
            subcompose(KlickScaffoldSlot.Toast) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.pageMargin),
                    contentAlignment = Alignment.Center,
                ) {
                    toastHost(toastHostState)
                }
            }.map { it.measure(looseConstraints) }
        } else {
            emptyList()
        }

        val topBarHeightPx = topBarPlaceables.maxOfOrNull { it.height } ?: 0
        val bottomBarHeightPx = bottomBarPlaceables.maxOfOrNull { it.height } ?: 0
        val fabWidthPx = fabPlaceables.maxOfOrNull { it.width } ?: 0
        val fabHeightPx = fabPlaceables.maxOfOrNull { it.height } ?: 0

        val topInsetPx = contentWindowInsets.getTop(this)
        val bottomInsetPx = contentWindowInsets.getBottom(this)
        val leftInsetPx = contentWindowInsets.getLeft(this, layoutDirection)
        val rightInsetPx = contentWindowInsets.getRight(this, layoutDirection)

        val metrics = resolveKlickScaffoldMetrics(
            topBarHeight = topBarHeightPx.toDp(),
            bottomBarHeight = bottomBarHeightPx.toDp(),
            fabHeight = fabHeightPx.toDp(),
            topInset = topInsetPx.toDp(),
            bottomInset = bottomInsetPx.toDp(),
            gutterMd = spacing.gutterMd,
            gutterLg = spacing.gutterLg,
        )

        val startPaddingDp = if (layoutDirection == LayoutDirection.Rtl) rightInsetPx.toDp() else leftInsetPx.toDp()
        val endPaddingDp = if (layoutDirection == LayoutDirection.Rtl) leftInsetPx.toDp() else rightInsetPx.toDp()
        val contentPadding = PaddingValues(
            start = startPaddingDp,
            top = metrics.contentTopPadding,
            end = endPaddingDp,
            bottom = metrics.contentBottomPadding,
        )

        val contentPlaceables = subcompose(KlickScaffoldSlot.Content) {
            content(contentPadding)
        }.map { it.measure(constraints) }

        val fabBottomOffsetPx = metrics.fabBottomOffset.roundToPx()
        val toastBottomOffsetPx = metrics.toastBottomOffset.roundToPx()
        val pageMarginPx = spacing.pageMargin.roundToPx()

        layout(layoutWidth, layoutHeight) {
            contentPlaceables.forEach { it.place(0, 0) }

            topBarPlaceables.forEach { it.place(0, 0) }

            bottomBarPlaceables.forEach { placeable ->
                val y = (layoutHeight - placeable.height).coerceAtLeast(0)
                placeable.place(0, y)
            }

            fabPlaceables.forEach { placeable ->
                val x = resolveKlickScaffoldFabX(
                    layoutWidth = layoutWidth,
                    fabWidth = fabWidthPx,
                    leftInsetPx = leftInsetPx,
                    rightInsetPx = rightInsetPx,
                    horizontalMarginPx = pageMarginPx,
                    layoutDirection = layoutDirection,
                )
                val y = (layoutHeight - fabBottomOffsetPx - placeable.height).coerceAtLeast(0)
                placeable.place(x, y)
            }

            toastPlaceables.forEach { placeable ->
                val x = ((layoutWidth - placeable.width) / 2).coerceAtLeast(0)
                val y = (layoutHeight - toastBottomOffsetPx - placeable.height).coerceAtLeast(0)
                placeable.place(x, y)
            }
        }
    }
}

@Preview(name = "KlickScaffold Light", showBackground = true)
@Composable
private fun KlickScaffoldLightPreview() {
    KlickScaffoldPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickScaffold Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickScaffoldDarkPreview() {
    KlickScaffoldPreviewContent(darkTheme = true)
}

@Composable
private fun KlickScaffoldPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val toastState = rememberKlickToastHostState()
        Box(modifier = Modifier.height(520.dp)) {
            KlickScaffold(
                contentWindowInsets = WindowInsets(0),
                topBar = {
                    KlickTopBar(
                        title = "Workspace",
                        actions = {
                            KlickIconButton(
                                icon = KlickIcons.MoreVert,
                                contentDescription = "More",
                                onClick = {},
                            )
                        },
                    )
                },
                bottomBar = {
                    KlickFloatingBottomBar(
                        items = listOf(
                            KlickBottomBarItem("Home", KlickIcons.Widgets),
                            KlickBottomBarItem("Files", KlickIcons.GridView),
                            KlickBottomBarItem("Saved", KlickIcons.Bookmark),
                        ),
                        selectedIndex = 0,
                        onSelect = {},
                    )
                },
                floatingActionButton = {
                    KlickFloatingActionButton(
                        icon = KlickIcons.Add,
                        contentDescription = "Add",
                        accent = KlickAccent.Yellow,
                        onClick = {},
                    )
                },
                toastHostState = toastState,
            ) { innerPadding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = innerPadding.calculateTopPadding() + 8.dp,
                        end = 16.dp,
                        bottom = innerPadding.calculateBottomPadding(),
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(listOf("Design Tokens", "Popup Menu", "Expandable Card", "List Item")) { item ->
                        KlickListItem(
                            headline = item,
                            supportingText = "Scrollable scaffold body",
                            onClick = {},
                        )
                    }
                }
            }
        }
    }
}
