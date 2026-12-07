package com.klickui.sample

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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.klickui.components.KlickBottomBarItem
import com.klickui.components.KlickFloatingBottomBar
import com.klickui.components.KlickIconButton
import com.klickui.components.KlickToastBanner
import com.klickui.components.KlickToastTone
import com.klickui.components.KlickTopBar
import com.klickui.theme.KlickAccent
import com.klickui.theme.KlickTheme
import kotlinx.coroutines.delay

@Composable
fun KlickShowcaseApp(
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    navAccent: KlickAccent,
    onNavAccentChange: (KlickAccent) -> Unit,
    rtlLayout: Boolean,
    onToggleRtl: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    var selectedTab by rememberSaveable { mutableStateOf(ShowcaseTab.Components) }
    var detailPage by rememberSaveable { mutableStateOf<ComponentPage?>(null) }
    var dockVisible by rememberSaveable { mutableStateOf(true) }

    var toastMessage by remember { mutableStateOf("") }
    var toastTone by remember { mutableStateOf(KlickToastTone.Default) }
    var toastSeq by remember { mutableIntStateOf(0) }
    var toastVisible by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    LaunchedEffect(toastSeq) {
        if (toastSeq > 0) {
            toastVisible = true
            delay(1800L)
            toastVisible = false
        }
    }

    LaunchedEffect(selectedTab, detailPage) {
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

    fun showToast(message: String, tone: KlickToastTone = KlickToastTone.Default) {
        toastMessage = message
        toastTone = tone
        toastSeq += 1
    }

    BackHandler(enabled = detailPage != null || selectedTab != ShowcaseTab.Components) {
        if (detailPage != null) {
            detailPage = null
        } else {
            selectedTab = ShowcaseTab.Components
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

    val activeTitle = detailPage?.title ?: selectedTab.title

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 460.dp)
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
                    onNavigateBack = if (detailPage != null) {
                        { detailPage = null }
                    } else {
                        null
                    },
                    actions = {
                        KlickIconButton(
                            icon = if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = if (darkTheme) "切换浅色模式" else "切换深色模式",
                            onClick = onToggleTheme,
                        )
                    },
                )
            }

            item(key = detailPage?.name ?: selectedTab.name) {
                val activeDetail = detailPage
                if (activeDetail != null) {
                    ComponentDetailScreen(
                        page = activeDetail,
                        dockVisible = dockVisible,
                        onToggleDockVisible = { dockVisible = !dockVisible },
                        onShowToast = ::showToast,
                    )
                } else {
                    when (selectedTab) {
                        ShowcaseTab.Components -> CatalogHomeScreen(
                            onOpenComponent = { page -> detailPage = page },
                            onShowToast = ::showToast,
                        )

                        ShowcaseTab.Tokens -> TokensScreen()

                        ShowcaseTab.Search -> SearchScreen(
                            onOpenComponent = { page -> detailPage = page },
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
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            KlickToastBanner(
                message = toastMessage,
                visible = toastVisible,
                tone = toastTone,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp),
            )

            KlickFloatingBottomBar(
                items = navItems,
                selectedIndex = selectedTab.ordinal,
                onSelect = { index ->
                    val targetTab = ShowcaseTab.entries[index]
                    selectedTab = targetTab
                    detailPage = null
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
