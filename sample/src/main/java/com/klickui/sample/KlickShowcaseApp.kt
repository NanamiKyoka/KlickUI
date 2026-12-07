package com.klickui.sample

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.klickui.components.KlickBottomBarItem
import com.klickui.components.KlickFloatingBottomBar
import com.klickui.components.KlickIconButton
import com.klickui.components.KlickText
import com.klickui.components.KlickTextStyle
import com.klickui.components.KlickToast
import com.klickui.theme.KlickTheme
import kotlinx.coroutines.delay

@Composable
fun KlickShowcaseApp(
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    navAccent: AccentToken,
    onNavAccentChange: (AccentToken) -> Unit,
    rtlLayout: Boolean,
    onToggleRtl: () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    var selectedTab by rememberSaveable { mutableStateOf(ShowcaseTab.Components) }
    var detailPage by rememberSaveable { mutableStateOf<ComponentPage?>(null) }

    var toastMessage by remember { mutableStateOf<String?>(null) }
    var toastSeq by remember { mutableIntStateOf(0) }
    var toastVisible by remember { mutableStateOf(false) }

    LaunchedEffect(toastSeq) {
        if (toastSeq > 0) {
            toastVisible = true
            delay(1800L)
            toastVisible = false
        }
    }

    fun showToast(message: String) {
        toastMessage = message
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
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = spacing.pageMargin,
                top = spacing.gutterLg,
                end = spacing.pageMargin,
                bottom = 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.section),
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (detailPage != null) {
                            KlickIconButton(
                                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "返回组件目录",
                                onClick = { detailPage = null },
                            )
                        }
                        KlickText(
                            text = activeTitle,
                            style = KlickTextStyle.HeadlineLargeMobile,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    KlickIconButton(
                        icon = if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = if (darkTheme) "切换浅色模式" else "切换深色模式",
                        onClick = onToggleTheme,
                    )
                }
            }

            item(key = detailPage?.name ?: selectedTab.name) {
                val activeDetail = detailPage
                if (activeDetail != null) {
                    ComponentDetailScreen(
                        page = activeDetail,
                        onShowToast = ::showToast,
                    )
                } else {
                    when (selectedTab) {
                        ShowcaseTab.Components -> CatalogHomeScreen(
                            onOpenComponent = { page -> detailPage = page },
                        )

                        ShowcaseTab.Tokens -> TokensScreen()

                        ShowcaseTab.Search -> SearchScreen(
                            onOpenComponent = { page ->
                                selectedTab = ShowcaseTab.Components
                                detailPage = page
                            },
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
            KlickToast(
                message = toastMessage,
                visible = toastVisible,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp),
            )

            KlickFloatingBottomBar(
                items = navItems,
                selectedIndex = selectedTab.ordinal,
                onSelect = { index ->
                    val targetTab = ShowcaseTab.entries[index]
                    if (targetTab == selectedTab) {
                        detailPage = null
                    } else {
                        selectedTab = targetTab
                        detailPage = null
                    }
                },
                activeIndicatorColor = navAccent.resolve(colors),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            )
        }
    }
}
