package com.nanami.klickui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

enum class KlickAccent {
    Yellow,
    Coral,
    Mint,
    Blue,
    Purple,
    ElectricPurple,
    ;

    fun resolve(colors: KlickColors): Color = when (this) {
        Yellow -> colors.accentYellow
        Coral -> colors.accentCoral
        Mint -> colors.accentMint
        Blue -> colors.accentBlue
        Purple -> colors.accentPurple
        ElectricPurple -> colors.accentElectricPurple
    }
}

@Immutable
data class KlickColors(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val primary: Color,
    val onPrimary: Color,
    val ink: Color,
    val onAccent: Color,
    val onAccentIcon: Color,
    val accentBadgeBackground: Color,
    val outline: Color,
    val outlineNav: Color,
    val outlineAccent: Color,
    val shadow: Color,
    val scrim: Color,
    val accentYellow: Color,
    val accentCoral: Color,
    val accentMint: Color,
    val accentBlue: Color,
    val accentPurple: Color,
    val accentElectricPurple: Color,
) {
    fun isDopamineAccent(color: Color): Boolean =
        color == accentYellow ||
            color == accentCoral ||
            color == accentMint ||
            color == accentBlue ||
            color == accentPurple ||
            color == accentElectricPurple

    fun badgeIconColorFor(accentColor: Color): Color = when {
        isDark -> ink
        accentColor == accentYellow -> ink
        accentColor.luminance() >= 0.65f -> ink
        else -> onAccentIcon
    }

    fun contentColorFor(backgroundColor: Color): Color = when {
        isDark && isDopamineAccent(backgroundColor) -> ink
        backgroundColor == primary -> onPrimary
        backgroundColor == surface || backgroundColor == canvas -> onSurface
        backgroundColor == accentYellow || backgroundColor == accentMint || backgroundColor == accentCoral -> ink
        backgroundColor == accentBlue || backgroundColor == accentPurple || backgroundColor == accentElectricPurple -> onAccentIcon
        backgroundColor.luminance() < 0.25f -> Color.White
        else -> onSurface
    }

    fun borderColorFor(backgroundColor: Color): Color =
        if (isDopamineAccent(backgroundColor)) outlineAccent else outline
}

fun klickLightColors(): KlickColors = KlickColors(
    isDark = false,
    canvas = Color(0xFFF7F7F5),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1E1E1E),
    onSurfaceMuted = Color(0xFF5C5E67),
    primary = Color(0xFF1E1E1E),
    onPrimary = Color(0xFFFFFFFF),
    ink = Color(0xFF1E1E1E),
    onAccent = Color(0xFF1E1E1E),
    onAccentIcon = Color(0xFFFFFFFF),
    accentBadgeBackground = Color(0xFF1E1E1E),
    outline = Color(0xFF1E1E1E),
    outlineNav = Color(0xFF1E1E1E),
    outlineAccent = Color(0xFF1E1E1E),
    shadow = Color(0xFF1E1E1E),
    scrim = Color(0xFF1E1E1E).copy(alpha = 0.40f),
    accentYellow = Color(0xFFFFE14D),
    accentCoral = Color(0xFFFF6B6B),
    accentMint = Color(0xFF2EC4B6),
    accentBlue = Color(0xFF3A86FF),
    accentPurple = Color(0xFF9B5DE5),
    accentElectricPurple = Color(0xFFA855F7),
)

fun klickDarkColors(): KlickColors = KlickColors(
    isDark = true,
    canvas = Color(0xFF141416),
    surface = Color(0xFF1F1F23),
    onSurface = Color(0xFFF4F4F6),
    onSurfaceMuted = Color(0xFF9CA3AF),
    primary = Color(0xFFF4F4F6),
    onPrimary = Color(0xFF141416),
    ink = Color(0xFF111111),
    onAccent = Color(0xFF111111),
    onAccentIcon = Color(0xFFFFFFFF),
    accentBadgeBackground = Color(0xFF111111),
    outline = Color(0xFF38383E),
    outlineNav = Color(0xFF4B4B52),
    outlineAccent = Color(0xFF000000),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF141416).copy(alpha = 0.80f),
    accentYellow = Color(0xFFFFE14D),
    accentCoral = Color(0xFFFF6B6B),
    accentMint = Color(0xFF2EC4B6),
    accentBlue = Color(0xFF3A86FF),
    accentPurple = Color(0xFF9B5DE5),
    accentElectricPurple = Color(0xFFA855F7),
)

val LocalKlickColors = compositionLocalOf { klickLightColors() }
