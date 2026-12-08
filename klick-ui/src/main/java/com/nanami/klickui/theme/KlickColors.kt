package com.nanami.klickui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

enum class KlickAccentStyle {
    Standard,
    Soft,
    Monochrome,
}

@Immutable
data class KlickColorSeed(
    val brand: Color = DefaultBrand,
    val canvasTint: Color? = null,
    val accentStyle: KlickAccentStyle = KlickAccentStyle.Standard,
) {
    companion object {
        val DefaultBrand = Color(0xFFFFE14D)
        val Default = KlickColorSeed()
    }
}

@Immutable
data class KlickThemeSpec(
    val seed: KlickColorSeed = KlickColorSeed.Default,
) {
    constructor(
        brand: Color = KlickColorSeed.DefaultBrand,
        canvasTint: Color? = null,
        accentStyle: KlickAccentStyle = KlickAccentStyle.Standard,
    ) : this(
        seed = KlickColorSeed(
            brand = brand,
            canvasTint = canvasTint,
            accentStyle = accentStyle,
        ),
    )

    val brand: Color get() = seed.brand
    val canvasTint: Color? get() = seed.canvasTint
    val accentStyle: KlickAccentStyle get() = seed.accentStyle

    fun resolveColors(
        darkTheme: Boolean = false,
        amoled: Boolean = false,
    ): KlickColors = generateKlickColors(
        spec = this,
        darkTheme = darkTheme,
        amoled = amoled,
    )

    companion object {
        val Default = KlickThemeSpec()
    }
}

enum class KlickAccent {
    Primary,
    Yellow,
    Coral,
    Mint,
    Blue,
    Purple,
    ElectricPurple,
    ;

    fun resolve(colors: KlickColors): Color = colors.accent(this)
}

@Immutable
data class KlickAccentPalette(
    val yellow: Color,
    val coral: Color,
    val mint: Color,
    val blue: Color,
    val purple: Color,
    val electricPurple: Color,
)

@Immutable
data class KlickColors(
    val isDark: Boolean,
    val isAmoled: Boolean,
    val accentStyle: KlickAccentStyle,
    val canvas: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val surfaceElevated: Color,
    val disabledContainer: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val onSurfaceDisabled: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val inverseSurface: Color,
    val onInverseSurface: Color,
    val outline: Color,
    val outlineStrong: Color,
    val outlineAccent: Color,
    val outlineFocus: Color,
    val outlineDisabled: Color,
    val divider: Color,
    val shadow: Color,
    val scrim: Color,
    val error: Color,
    val onError: Color,
    val accents: KlickAccentPalette,
) {
    fun accent(accent: KlickAccent): Color = when (accent) {
        KlickAccent.Primary -> primary
        KlickAccent.Yellow -> accents.yellow
        KlickAccent.Coral -> accents.coral
        KlickAccent.Mint -> accents.mint
        KlickAccent.Blue -> accents.blue
        KlickAccent.Purple -> accents.purple
        KlickAccent.ElectricPurple -> accents.electricPurple
    }

    fun isAccentColor(color: Color): Boolean =
        color == primary ||
            color == error ||
            color == accents.yellow ||
            color == accents.coral ||
            color == accents.mint ||
            color == accents.blue ||
            color == accents.purple ||
            color == accents.electricPurple

    fun contentColorFor(backgroundColor: Color): Color = when (backgroundColor) {
        primary -> onPrimary
        primaryContainer -> onPrimaryContainer
        error -> onError
        inverseSurface -> onInverseSurface
        surface, surfaceSubtle, surfaceElevated, canvas -> onSurface
        disabledContainer -> onSurfaceDisabled
        else -> {
            val darkCandidate = if (isDark) onInverseSurface else onSurface
            val lightCandidate = if (isDark) onSurface else Color.White
            bestContrastForeground(
                background = backgroundColor,
                darkCandidate = darkCandidate,
                lightCandidate = lightCandidate,
            )
        }
    }

    fun badgeIconColorFor(backgroundColor: Color): Color = contentColorFor(backgroundColor)

    fun borderColorFor(backgroundColor: Color): Color = when {
        backgroundColor == surface ||
            backgroundColor == surfaceSubtle ||
            backgroundColor == surfaceElevated ||
            backgroundColor == canvas -> outline
        backgroundColor == disabledContainer -> outlineDisabled
        isDark && backgroundColor.luminance() > 0.16f -> outlineAccent
        isAccentColor(backgroundColor) && !isDark -> outlineAccent
        else -> outline
    }
}

fun generateKlickColors(
    spec: KlickThemeSpec = KlickThemeSpec.Default,
    darkTheme: Boolean = false,
    amoled: Boolean = false,
): KlickColors = generateKlickColorsInternal(
    spec = spec,
    darkTheme = darkTheme,
    amoled = amoled,
)

val LocalKlickColors = compositionLocalOf { generateKlickColors() }
val LocalKlickThemeSpec = compositionLocalOf { KlickThemeSpec.Default }
