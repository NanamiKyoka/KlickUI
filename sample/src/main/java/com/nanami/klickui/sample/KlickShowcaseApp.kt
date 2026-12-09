package com.nanami.klickui.sample

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.navigation.KlickBottomBarItem
import com.nanami.klickui.components.navigation.KlickFloatingBottomBar
import com.nanami.klickui.components.navigation.KlickNavRailItem
import com.nanami.klickui.components.navigation.KlickNavigationRail
import com.nanami.klickui.components.overlays.KlickToastHost
import com.nanami.klickui.components.overlays.KlickToastQueuePolicy
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.components.overlays.rememberKlickToastHostState
import com.nanami.klickui.sample.demos.AdaptiveAndDialogsDemo
import com.nanami.klickui.sample.demos.ButtonsDemo
import com.nanami.klickui.sample.demos.CardsAndRowsDemo
import com.nanami.klickui.sample.demos.ControlsDemo
import com.nanami.klickui.sample.demos.DataDisplayDemo
import com.nanami.klickui.sample.demos.DemoList
import com.nanami.klickui.sample.demos.InputsDemo
import com.nanami.klickui.sample.demos.LongListAndBatchDemo
import com.nanami.klickui.sample.demos.MenusDemo
import com.nanami.klickui.sample.demos.NavigationDemo
import com.nanami.klickui.sample.demos.OverlaysDemo
import com.nanami.klickui.sample.demos.ProgressDemo
import com.nanami.klickui.sample.demos.SamplePageShell
import com.nanami.klickui.sample.demos.SampleViewportBody
import com.nanami.klickui.sample.demos.SettingsPageDemo
import com.nanami.klickui.sample.demos.SurfacesDemo
import com.nanami.klickui.sample.demos.TypographyDemo
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickAccentStyle
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.KlickThemeSpec
import com.nanami.klickui.theme.klickRevealOrigin
import com.nanami.klickui.theme.rememberKlickRevealOriginAnchor
import kotlinx.coroutines.launch

@Immutable
private data class ShowcaseDestination(
    val tab: ShowcaseTab,
    val category: ComponentCategory?,
    val depth: Int,
)

private fun destinationKey(tab: ShowcaseTab, category: ComponentCategory?): String =
    "${tab.name}:${category?.name ?: "ROOT"}"

@Composable
fun KlickShowcaseApp(
    darkTheme: Boolean,
    onToggleTheme: (Offset?) -> Unit,
    amoled: Boolean,
    onToggleAmoled: () -> Unit,
    brandPreset: SampleBrandPreset,
    onBrandPresetChange: (SampleBrandPreset) -> Unit,
    tintCanvasWithBrand: Boolean,
    onToggleCanvasTint: () -> Unit,
    accentStyle: KlickAccentStyle,
    onAccentStyleChange: (KlickAccentStyle) -> Unit,
    onApplyThemeSpec: (KlickThemeSpec) -> Unit,
    navAccent: KlickAccent,
    onNavAccentChange: (KlickAccent) -> Unit,
    rtlLayout: Boolean,
    onToggleRtl: () -> Unit,
) {
    val colors = KlickTheme.colors
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    var selectedTab by rememberSaveable { mutableStateOf(ShowcaseTab.Catalog) }
    val tabStacks = rememberSaveable(
        saver = listSaver(
            save = { map ->
                ShowcaseTab.entries.map { tab ->
                    map[tab].orEmpty().joinToString(",") { it.name }
                }
            },
            restore = { saved ->
                mutableStateMapOf<ShowcaseTab, List<ComponentCategory>>().apply {
                    ShowcaseTab.entries.forEachIndexed { index, tab ->
                        val raw = saved.getOrNull(index).orEmpty()
                        this[tab] = if (raw.isEmpty()) {
                            emptyList()
                        } else {
                            raw.split(",").mapNotNull { name ->
                                ComponentCategory.entries.firstOrNull { it.name == name }
                            }
                        }
                    }
                }
            },
        ),
    ) {
        mutableStateMapOf<ShowcaseTab, List<ComponentCategory>>()
    }
    var dockVisible by rememberSaveable { mutableStateOf(true) }

    val saveableStateHolder = rememberSaveableStateHolder()
    val listStates = remember { mutableStateMapOf<String, LazyListState>() }

    val toastHostState = rememberKlickToastHostState()
    val scope = rememberCoroutineScope()
    val themeButtonOrigin = rememberKlickRevealOriginAnchor()

    val currentStack = tabStacks[selectedTab].orEmpty()
    val activeCategory = currentStack.lastOrNull()
    val currentDestination = ShowcaseDestination(
        tab = selectedTab,
        category = activeCategory,
        depth = currentStack.size,
    )

    fun showToast(
        message: String,
        tone: KlickToastTone = KlickToastTone.Default,
        policy: KlickToastQueuePolicy = KlickToastQueuePolicy.Replace,
    ) {
        scope.launch {
            toastHostState.showToast(
                message = message,
                tone = tone,
                policy = policy,
            )
        }
    }

    fun showActionToast(
        message: String,
        tone: KlickToastTone = KlickToastTone.Default,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
        dismissible: Boolean = !actionLabel.isNullOrBlank() && onAction != null,
        showCountdown: Boolean = !actionLabel.isNullOrBlank() && onAction != null,
    ) {
        scope.launch {
            toastHostState.showToast(
                message = message,
                tone = tone,
                actionLabel = actionLabel,
                onAction = onAction,
                dismissible = dismissible,
                showCountdown = showCountdown,
            )
        }
    }

    fun openCategory(category: ComponentCategory) {
        val stack = tabStacks[selectedTab].orEmpty()
        if (stack.lastOrNull() != category) {
            tabStacks[selectedTab] = stack + category
        }
    }

    fun popCategory() {
        val stack = tabStacks[selectedTab].orEmpty()
        val popped = stack.lastOrNull() ?: return
        val poppedKey = destinationKey(selectedTab, popped)
        tabStacks[selectedTab] = stack.dropLast(1)
        saveableStateHolder.removeState(poppedKey)
        listStates.remove(poppedKey)
    }

    fun selectTab(tab: ShowcaseTab) {
        if (tab != selectedTab) {
            selectedTab = tab
            return
        }
        val stack = tabStacks[tab].orEmpty()
        if (stack.isNotEmpty()) {
            stack.forEach { category ->
                val key = destinationKey(tab, category)
                saveableStateHolder.removeState(key)
                listStates.remove(key)
            }
            tabStacks[tab] = emptyList()
        } else {
            scope.launch {
                listStates[destinationKey(tab, null)]?.animateScrollToItem(0)
            }
        }
    }

    BackHandler(enabled = activeCategory != null || selectedTab != ShowcaseTab.Catalog) {
        if (activeCategory != null) {
            popCategory()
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
    val railItems = remember {
        ShowcaseTab.entries.map { tab ->
            KlickNavRailItem(
                label = tab.label,
                icon = tab.icon,
                contentDescription = tab.title,
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
    ) {
        val isWideScreen = maxWidth >= 680.dp
        val showBottomBar = !isWideScreen && activeCategory == null && dockVisible
        val showNavRail = isWideScreen && activeCategory == null
        val maxContentWidth = if (isWideScreen) 720.dp else Dp.Unspecified
        val pageBottomInset by animateDpAsState(
            targetValue = if (showBottomBar) 96.dp else 16.dp,
            animationSpec = KlickMotion.navDockSlideSpec(),
            label = "pageBottomInset",
        )
        val toastBottomPadding by animateDpAsState(
            targetValue = if (showBottomBar) 96.dp else 20.dp,
            animationSpec = KlickMotion.navDockSlideSpec(),
            label = "toastBottomPadding",
        )

        Row(modifier = Modifier.fillMaxSize()) {
            SampleShadowSafeAnimatedVisibility(
                visible = showNavRail,
                enter = fadeIn(tween(180)) + expandHorizontally(tween(220)),
                exit = fadeOut(tween(140)) + shrinkHorizontally(tween(200)),
                label = "showcaseNavRail",
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(start = 16.dp, top = 16.dp, bottom = 16.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    KlickNavigationRail(
                        items = railItems,
                        selectedIndex = selectedTab.ordinal,
                        onSelect = { index -> selectTab(ShowcaseTab.entries[index]) },
                        activeIndicatorColor = navAccent.resolve(colors),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                SampleShadowSafeAnimatedContent(
                    targetState = currentDestination,
                    contentKey = { "${it.tab.name}:${it.category?.name ?: "ROOT"}:${it.depth}" },
                    transitionSpec = {
                        when {
                            initialState.tab != targetState.tab -> {
                                fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                            }

                            targetState.depth > initialState.depth -> {
                                (slideInHorizontally(tween(240)) { width -> if (isRtl) -width else width } +
                                    fadeIn(tween(180))) togetherWith
                                    (slideOutHorizontally(tween(240)) { width -> (if (isRtl) width else -width) / 4 } +
                                        fadeOut(tween(160)))
                            }

                            else -> {
                                (slideInHorizontally(tween(240)) { width -> (if (isRtl) width else -width) / 4 } +
                                    fadeIn(tween(180))) togetherWith
                                    (slideOutHorizontally(tween(240)) { width -> if (isRtl) -width else width } +
                                        fadeOut(tween(160)))
                            }
                        }
                    },
                    label = "showcaseRouteContent",
                ) { destination ->
                    val routeKey = destinationKey(destination.tab, destination.category)
                    saveableStateHolder.SaveableStateProvider(routeKey) {
                        if (destination.category == ComponentCategory.LongLists) {
                            LongListAndBatchDemo(
                                darkTheme = darkTheme,
                                onToggleTheme = onToggleTheme,
                                onNavigateBack = ::popCategory,
                                onShowToast = ::showToast,
                                onShowActionToast = { msg, tone, actionLabel, onAction ->
                                    showActionToast(
                                        message = msg,
                                        tone = tone,
                                        actionLabel = actionLabel,
                                        onAction = onAction,
                                    )
                                },
                                maxContentWidth = maxContentWidth,
                            )
                        } else {
                            val listState = rememberLazyListState()
                            SideEffect {
                                listStates[routeKey] = listState
                            }
                            val pageTitle = destination.category?.title ?: destination.tab.title

                            SamplePageShell(
                                title = pageTitle,
                                listState = listState,
                                onNavigateBack = if (destination.category != null) {
                                    { popCategory() }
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
                                bottomInset = pageBottomInset,
                                maxContentWidth = maxContentWidth,
                            ) { layout ->
                                val category = destination.category
                                if (category != null) {
                                    DemoList(layout) {
                                        item(key = category.name) {
                                            SampleViewportBody {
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
                                                        onShowActionToast = { msg, tone, actionLabel, onAction ->
                                                            showActionToast(
                                                                message = msg,
                                                                tone = tone,
                                                                actionLabel = actionLabel,
                                                                onAction = onAction,
                                                            )
                                                        },
                                                    )
                                                    ComponentCategory.LongLists -> Unit
                                                    ComponentCategory.Overlays -> OverlaysDemo(
                                                        onShowToast = { msg, tone -> showToast(msg, tone) },
                                                        onEnqueueToast = { msg, tone ->
                                                            showToast(msg, tone, KlickToastQueuePolicy.Queue)
                                                        },
                                                        onShowActionToast = { msg, tone, actionLabel, onAction, dismissible, showCountdown ->
                                                            showActionToast(
                                                                message = msg,
                                                                tone = tone,
                                                                actionLabel = actionLabel,
                                                                onAction = onAction,
                                                                dismissible = dismissible,
                                                                showCountdown = showCountdown,
                                                            )
                                                        },
                                                    )
                                                    ComponentCategory.AdaptiveAndSheets -> AdaptiveAndDialogsDemo(::showToast)
                                                    ComponentCategory.PreferenceSettings -> SettingsPageDemo(
                                                        darkTheme = darkTheme,
                                                        onToggleTheme = onToggleTheme,
                                                        amoled = amoled,
                                                        onToggleAmoled = onToggleAmoled,
                                                        onApplyThemeSpec = onApplyThemeSpec,
                                                        onShowToast = ::showToast,
                                                    )
                                                    ComponentCategory.Typography -> TypographyDemo()
                                                    ComponentCategory.Progress -> ProgressDemo(::showToast)
                                                    ComponentCategory.DataDisplay -> DataDisplayDemo(::showToast)
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    when (destination.tab) {
                                        ShowcaseTab.Catalog -> CatalogHomeScreen(
                                            layout = layout,
                                            onOpenCategory = ::openCategory,
                                        )

                                        ShowcaseTab.Tokens -> TokensScreen(
                                            layout = layout,
                                            onShowToast = ::showToast,
                                        )

                                        ShowcaseTab.Search -> SearchScreen(
                                            layout = layout,
                                            onOpenCategory = ::openCategory,
                                        )

                                        ShowcaseTab.Settings -> SettingsScreen(
                                            layout = layout,
                                            darkTheme = darkTheme,
                                            onToggleTheme = onToggleTheme,
                                            amoled = amoled,
                                            onToggleAmoled = onToggleAmoled,
                                            brandPreset = brandPreset,
                                            onBrandPresetChange = onBrandPresetChange,
                                            tintCanvasWithBrand = tintCanvasWithBrand,
                                            onToggleCanvasTint = onToggleCanvasTint,
                                            accentStyle = accentStyle,
                                            onAccentStyleChange = onAccentStyleChange,
                                            navAccent = navAccent,
                                            onNavAccentChange = onNavAccentChange,
                                            rtlLayout = rtlLayout,
                                            onToggleRtl = onToggleRtl,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .then(if (isWideScreen) Modifier.widthIn(max = 520.dp) else Modifier)
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                ) {
                    KlickToastHost(
                        hostState = toastHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = toastBottomPadding),
                    )

                    if (!isWideScreen) {
                        KlickFloatingBottomBar(
                            items = navItems,
                            selectedIndex = selectedTab.ordinal,
                            onSelect = { index -> selectTab(ShowcaseTab.entries[index]) },
                            visible = showBottomBar,
                            activeIndicatorColor = navAccent.resolve(colors),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
                        )
                    }
                }
            }
        }
    }
}
