package com.nanami.klickui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class KlickSpacing(
    val gutterXs: Dp = 4.dp,
    val gutterSm: Dp = 8.dp,
    val gutterMd: Dp = 12.dp,
    val gutterLg: Dp = 16.dp,
    val gutterXl: Dp = 24.dp,
    val pageMargin: Dp = 16.dp,
    val section: Dp = 24.dp,
)

val LocalKlickSpacing = staticCompositionLocalOf { KlickSpacing() }
