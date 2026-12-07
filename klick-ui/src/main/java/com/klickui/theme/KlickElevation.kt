package com.klickui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class KlickElevation(
    val borderWidth: Dp = 1.5.dp,
    val shadowOffset: Dp,
    val pressTranslation: Dp = 2.dp,
    val searchFocusTranslation: Dp,
)

fun klickLightElevation(): KlickElevation = KlickElevation(
    borderWidth = 1.5.dp,
    shadowOffset = 2.dp,
    pressTranslation = 2.dp,
    searchFocusTranslation = 1.dp,
)

fun klickDarkElevation(): KlickElevation = KlickElevation(
    borderWidth = 1.5.dp,
    shadowOffset = 3.dp,
    pressTranslation = 2.dp,
    searchFocusTranslation = 2.dp,
)

val LocalKlickElevation = staticCompositionLocalOf { klickLightElevation() }
