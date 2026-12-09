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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickAccentStyle
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.KlickThemeRevealHost
import com.nanami.klickui.theme.KlickThemeSpec
import com.nanami.klickui.theme.rememberKlickThemeRevealState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkTheme by rememberSaveable { mutableStateOf(systemDark) }
            var amoled by rememberSaveable { mutableStateOf(false) }
            var brandPreset by rememberSaveable { mutableStateOf(SampleBrandPreset.KlickYellow) }
            var tintCanvasWithBrand by rememberSaveable { mutableStateOf(false) }
            var accentStyle by rememberSaveable { mutableStateOf(KlickAccentStyle.Standard) }
            var rtlLayout by rememberSaveable { mutableStateOf(false) }
            var navAccent by rememberSaveable { mutableStateOf(KlickAccent.Primary) }
            var themeSpecOverride by rememberSaveable(
                stateSaver = listSaver(
                    save = { spec ->
                        if (spec == null) {
                            emptyList<Int>()
                        } else {
                            listOf(
                                spec.brand.toArgb(),
                                spec.canvasTint?.toArgb() ?: Int.MIN_VALUE,
                                spec.accentStyle.ordinal,
                            )
                        }
                    },
                    restore = { list ->
                        if (list.size < 3) {
                            null
                        } else {
                            KlickThemeSpec(
                                brand = androidx.compose.ui.graphics.Color(list[0]),
                                canvasTint = list[1].takeIf { it != Int.MIN_VALUE }?.let {
                                    androidx.compose.ui.graphics.Color(it)
                                },
                                accentStyle = KlickAccentStyle.entries[list[2]],
                            )
                        }
                    },
                ),
            ) { mutableStateOf<KlickThemeSpec?>(null) }
            val themeRevealState = rememberKlickThemeRevealState()
            val statusBarDark = if (themeRevealState.isRevealing && !themeRevealState.hasRevealReachedTop) {
                !darkTheme
            } else {
                darkTheme
            }
            val themeSpec = themeSpecOverride ?: remember(brandPreset, tintCanvasWithBrand, accentStyle) {
                KlickThemeSpec(
                    brand = brandPreset.brand,
                    canvasTint = if (tintCanvasWithBrand) brandPreset.brand else null,
                    accentStyle = accentStyle,
                )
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
                spec = themeSpec,
                darkTheme = darkTheme,
                amoled = amoled,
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
                            amoled = amoled,
                            onToggleAmoled = { amoled = !amoled },
                            brandPreset = brandPreset,
                            onBrandPresetChange = {
                                brandPreset = it
                                themeSpecOverride = null
                            },
                            tintCanvasWithBrand = tintCanvasWithBrand,
                            onToggleCanvasTint = {
                                tintCanvasWithBrand = !tintCanvasWithBrand
                                themeSpecOverride = null
                            },
                            accentStyle = accentStyle,
                            onAccentStyleChange = {
                                accentStyle = it
                                themeSpecOverride = null
                            },
                            onApplyThemeSpec = { spec ->
                                val matchedPreset = SampleBrandPreset.entries.firstOrNull {
                                    it.brand == spec.brand
                                }
                                if (matchedPreset != null) {
                                    brandPreset = matchedPreset
                                    tintCanvasWithBrand = spec.canvasTint != null
                                    accentStyle = spec.accentStyle
                                    themeSpecOverride = null
                                } else {
                                    tintCanvasWithBrand = spec.canvasTint != null
                                    accentStyle = spec.accentStyle
                                    themeSpecOverride = spec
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
