package com.nanami.klickui.sample

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.KlickBottomBarItem
import com.nanami.klickui.components.KlickFloatingBottomBar
import com.nanami.klickui.components.KlickIconButton
import com.nanami.klickui.components.KlickToastHost
import com.nanami.klickui.components.KlickToastQueuePolicy
import com.nanami.klickui.components.KlickToastTone
import com.nanami.klickui.components.KlickTopBar
import com.nanami.klickui.components.rememberKlickToastHostState
import com.nanami.klickui.sample.demos.ButtonsDemo
import com.nanami.klickui.sample.demos.CardsAndRowsDemo
import com.nanami.klickui.sample.demos.ControlsDemo
import com.nanami.klickui.sample.demos.DataDisplayDemo
import com.nanami.klickui.sample.demos.InputsDemo
import com.nanami.klickui.sample.demos.MenusDemo
import com.nanami.klickui.sample.demos.NavigationDemo
import com.nanami.klickui.sample.demos.OverlaysDemo
import com.nanami.klickui.sample.demos.ProgressDemo
import com.nanami.klickui.sample.demos.SurfacesDemo
import com.nanami.klickui.sample.demos.TypographyDemo
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.klickRevealOrigin
import com.nanami.klickui.theme.rememberKlickRevealOriginAnchor
import kotlinx.coroutines.launch

@Composable
fun KlickShowcaseApp(
    darkTheme: Boolean,
    onToggleTheme: (Offset?) -> Unit,
    navAccent: KlickAccent,
    onNavAccentChange: (KlickAccent) -> Unit,
    rtlLayout: Boolean,
    onToggleRtl: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    var selectedTab by rememberSaveable { mutableStateOf(ShowcaseTab.Catalog) }
    var activeCategory by rememberSaveable { mutableStateOf<ComponentCategory?>(null) }
    var dockVisible by rememberSaveable { mutableStateOf(true) }

    val toastHostState = rememberKlickToastHostState()
    val toastScope = rememberCoroutineScope()

    val listState = rememberLazyListState()
    val themeButtonOrigin = rememberKlickRevealOriginAnchor()

    LaunchedEffect(selectedTab, activeCategory) {
        dockVisible = true
        listState.scrollToItem(0)
    }

    LaunchedEffect(listState) {
        var prevIndex = listState.firstVisibleItemIndex
        var prevOffset = listState.firstVisibleItemScrollOffset
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            if (index == 0 && offset <= 24) {
                dockVisible = true
            } else if (index > prevIndex || (index == prevIndex && offset > prevOffset + 12)) {
                dockVisible = false
            } else if (index < prevIndex || (index == prevIndex && offset < prevOffset - 12)) {
                dockVisible = true
            }
            prevIndex = index
            prevOffset = offset
        }
    }

    fun showToast(
        message: String,
        tone: KlickToastTone = KlickToastTone.Default,
        policy: KlickToastQueuePolicy = KlickToastQueuePolicy.Replace,
    ) {
        toastScope.launch {
            toastHostState.showToast(
                message = message,
                tone = tone,
                policy = policy,
            )
        }
    }

    BackHandler(enabled = activeCategory != null || selectedTab != ShowcaseTab.Catalog) {
        if (activeCategory != null) {
            activeCategory = null
        } else {
            selectedTab = ShowcaseTab.Catalog
        }
    }

    val navItems = remember {
        ShowcaseTab.entries.map { tab ->
            KlickBottomBarItem(
                label = tab.label,
                icon = tab.icon,
                contentDescription = tab.title,
            )
        }
    }

    val activeTitle = activeCategory?.title ?: selectedTab.title

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = spacing.pageMargin,
                top = spacing.gutterLg,
                end = spacing.pageMargin,
                bottom = 108.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.section),
        ) {
            item(key = "header") {
                KlickTopBar(
                    title = activeTitle,
                    onNavigateBack = if (activeCategory != null) {
                        { activeCategory = null }
                    } else {
                        null
                    },
                    actions = {
                        KlickIconButton(
                            icon = if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = if (darkTheme) "切换浅色模式" else "切换深色模式",
                            modifier = Modifier.klickRevealOrigin(themeButtonOrigin),
                            onClick = { onToggleTheme(themeButtonOrigin.centerInRoot) },
                        )
                    },
                )
            }

            item(key = activeCategory?.name ?: selectedTab.name) {
                val category = activeCategory
                if (category != null) {
                    when (category) {
                        ComponentCategory.Surfaces -> SurfacesDemo(::showToast)
                        ComponentCategory.Buttons -> ButtonsDemo(::showToast)
                        ComponentCategory.Controls -> ControlsDemo(::showToast)
                        ComponentCategory.Inputs -> InputsDemo(::showToast)
                        ComponentCategory.Menus -> MenusDemo(::showToast)
                        ComponentCategory.CardsAndRows -> CardsAndRowsDemo(::showToast)
                        ComponentCategory.Navigation -> NavigationDemo(
                            dockVisible = dockVisible,
                            onToggleDockVisible = { dockVisible = !dockVisible },
                            onShowToast = ::showToast,
                        )
                        ComponentCategory.Overlays -> OverlaysDemo(
                            onShowToast = { msg, tone -> showToast(msg, tone) },
                            onEnqueueToast = { msg, tone ->
                                showToast(msg, tone, KlickToastQueuePolicy.Queue)
                            },
                        )
                        ComponentCategory.Typography -> TypographyDemo()
                        ComponentCategory.Progress -> ProgressDemo(::showToast)
                        ComponentCategory.DataDisplay -> DataDisplayDemo(::showToast)
                    }
                } else {
                    when (selectedTab) {
                        ShowcaseTab.Catalog -> CatalogHomeScreen(
                            onOpenCategory = { activeCategory = it },
                            onShowToast = ::showToast,
                        )

                        ShowcaseTab.Tokens -> TokensScreen()

                        ShowcaseTab.Search -> SearchScreen(
                            onOpenCategory = { activeCategory = it },
                        )

                        ShowcaseTab.Settings -> SettingsScreen(
                            darkTheme = darkTheme,
                            onToggleTheme = onToggleTheme,
                            navAccent = navAccent,
                            onNavAccentChange = onNavAccentChange,
                            rtlLayout = rtlLayout,
                            onToggleRtl = onToggleRtl,
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            KlickToastHost(
                hostState = toastHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp),
            )

            KlickFloatingBottomBar(
                items = navItems,
                selectedIndex = selectedTab.ordinal,
                onSelect = { index ->
                    selectedTab = ShowcaseTab.entries[index]
                    activeCategory = null
                },
                visible = dockVisible,
                activeIndicatorColor = navAccent.resolve(colors),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            )
        }
    }
}
