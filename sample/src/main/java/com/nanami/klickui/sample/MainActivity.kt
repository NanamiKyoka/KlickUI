package com.nanami.klickui.sample

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.KlickThemeRevealHost
import com.nanami.klickui.theme.rememberKlickThemeRevealState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkTheme by rememberSaveable { mutableStateOf(systemDark) }
            var rtlLayout by rememberSaveable { mutableStateOf(false) }
            var navAccent by rememberSaveable { mutableStateOf(KlickAccent.Yellow) }
            val themeRevealState = rememberKlickThemeRevealState()
            val statusBarDark = if (themeRevealState.isRevealing && !themeRevealState.hasRevealReachedTop) {
                !darkTheme
            } else {
                darkTheme
            }

            LaunchedEffect(statusBarDark, darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (statusBarDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                )
            }

            KlickTheme(
                darkTheme = darkTheme,
                animateThemeChanges = false,
            ) {
                KlickThemeRevealHost(state = themeRevealState) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (rtlLayout) LayoutDirection.Rtl else LayoutDirection.Ltr,
                    ) {
                        KlickShowcaseApp(
                            darkTheme = darkTheme,
                            onToggleTheme = { origin ->
                                themeRevealState.toggleTheme(originInRoot = origin) {
                                    darkTheme = !darkTheme
                                }
                            },
                            navAccent = navAccent,
                            onNavAccentChange = { navAccent = it },
                            rtlLayout = rtlLayout,
                            onToggleRtl = { rtlLayout = !rtlLayout },
                        )
                    }
                }
            }
        }
    }
}
