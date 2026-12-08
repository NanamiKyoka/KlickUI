package com.nanami.klickui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.node.DelegatableNode

private object KlickNoIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = object : Modifier.Node() {}

    override fun hashCode(): Int = -1

    override fun equals(other: Any?): Boolean = other === this
}

@Composable
private fun animateKlickColors(target: KlickColors): KlickColors {
    val spec = KlickMotion.themeTransitionSpec<Color>()
    val canvas by animateColorAsState(target.canvas, spec, label = "klickThemeCanvas")
    val surface by animateColorAsState(target.surface, spec, label = "klickThemeSurface")
    val surfaceSubtle by animateColorAsState(target.surfaceSubtle, spec, label = "klickThemeSurfaceSubtle")
    val surfaceElevated by animateColorAsState(target.surfaceElevated, spec, label = "klickThemeSurfaceElevated")
    val disabledContainer by animateColorAsState(
        target.disabledContainer,
        spec,
        label = "klickThemeDisabledContainer",
    )
    val onSurface by animateColorAsState(target.onSurface, spec, label = "klickThemeOnSurface")
    val onSurfaceMuted by animateColorAsState(target.onSurfaceMuted, spec, label = "klickThemeOnSurfaceMuted")
    val onSurfaceDisabled by animateColorAsState(
        target.onSurfaceDisabled,
        spec,
        label = "klickThemeOnSurfaceDisabled",
    )
    val primary by animateColorAsState(target.primary, spec, label = "klickThemePrimary")
    val onPrimary by animateColorAsState(target.onPrimary, spec, label = "klickThemeOnPrimary")
    val primaryContainer by animateColorAsState(
        target.primaryContainer,
        spec,
        label = "klickThemePrimaryContainer",
    )
    val onPrimaryContainer by animateColorAsState(
        target.onPrimaryContainer,
        spec,
        label = "klickThemeOnPrimaryContainer",
    )
    val inverseSurface by animateColorAsState(target.inverseSurface, spec, label = "klickThemeInverseSurface")
    val onInverseSurface by animateColorAsState(target.onInverseSurface, spec, label = "klickThemeOnInverseSurface")
    val outline by animateColorAsState(target.outline, spec, label = "klickThemeOutline")
    val outlineStrong by animateColorAsState(target.outlineStrong, spec, label = "klickThemeOutlineStrong")
    val outlineAccent by animateColorAsState(target.outlineAccent, spec, label = "klickThemeOutlineAccent")
    val outlineFocus by animateColorAsState(target.outlineFocus, spec, label = "klickThemeOutlineFocus")
    val outlineDisabled by animateColorAsState(target.outlineDisabled, spec, label = "klickThemeOutlineDisabled")
    val divider by animateColorAsState(target.divider, spec, label = "klickThemeDivider")
    val shadow by animateColorAsState(target.shadow, spec, label = "klickThemeShadow")
    val scrim by animateColorAsState(target.scrim, spec, label = "klickThemeScrim")
    val error by animateColorAsState(target.error, spec, label = "klickThemeError")
    val onError by animateColorAsState(target.onError, spec, label = "klickThemeOnError")
    val accentYellow by animateColorAsState(target.accents.yellow, spec, label = "klickThemeAccentYellow")
    val accentCoral by animateColorAsState(target.accents.coral, spec, label = "klickThemeAccentCoral")
    val accentMint by animateColorAsState(target.accents.mint, spec, label = "klickThemeAccentMint")
    val accentBlue by animateColorAsState(target.accents.blue, spec, label = "klickThemeAccentBlue")
    val accentPurple by animateColorAsState(target.accents.purple, spec, label = "klickThemeAccentPurple")
    val accentElectricPurple by animateColorAsState(
        target.accents.electricPurple,
        spec,
        label = "klickThemeAccentElectricPurple",
    )

    return KlickColors(
        isDark = target.isDark,
        isAmoled = target.isAmoled,
        accentStyle = target.accentStyle,
        canvas = canvas,
        surface = surface,
        surfaceSubtle = surfaceSubtle,
        surfaceElevated = surfaceElevated,
        disabledContainer = disabledContainer,
        onSurface = onSurface,
        onSurfaceMuted = onSurfaceMuted,
        onSurfaceDisabled = onSurfaceDisabled,
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inverseSurface = inverseSurface,
        onInverseSurface = onInverseSurface,
        outline = outline,
        outlineStrong = outlineStrong,
        outlineAccent = outlineAccent,
        outlineFocus = outlineFocus,
        outlineDisabled = outlineDisabled,
        divider = divider,
        shadow = shadow,
        scrim = scrim,
        error = error,
        onError = onError,
        accents = KlickAccentPalette(
            yellow = accentYellow,
            coral = accentCoral,
            mint = accentMint,
            blue = accentBlue,
            purple = accentPurple,
            electricPurple = accentElectricPurple,
        ),
    )
}

@Composable
private fun animateKlickElevation(target: KlickElevation): KlickElevation {
    val spec = KlickMotion.themeTransitionSpec<androidx.compose.ui.unit.Dp>()
    val shadowOffset by animateDpAsState(target.shadowOffset, spec, label = "klickThemeShadowOffset")
    val pressTranslation by animateDpAsState(target.pressTranslation, spec, label = "klickThemePressTranslation")
    val searchFocusTranslation by animateDpAsState(
        target.searchFocusTranslation,
        spec,
        label = "klickThemeSearchFocusTranslation",
    )
    return KlickElevation(
        borderWidth = target.borderWidth,
        shadowOffset = shadowOffset,
        pressTranslation = pressTranslation,
        searchFocusTranslation = searchFocusTranslation,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KlickTheme(
    spec: KlickThemeSpec = KlickThemeSpec.Default,
    darkTheme: Boolean = isSystemInDarkTheme(),
    amoled: Boolean = false,
    typography: KlickTypography = klickTypography(),
    shapes: KlickShapes = KlickShapes(),
    spacing: KlickSpacing = KlickSpacing(),
    elevation: KlickElevation = if (darkTheme) klickDarkElevation() else klickLightElevation(),
    animateThemeChanges: Boolean = true,
    content: @Composable () -> Unit,
) {
    val targetColors = remember(spec, darkTheme, amoled) {
        generateKlickColors(
            spec = spec,
            darkTheme = darkTheme,
            amoled = amoled,
        )
    }
    val resolvedColors = if (animateThemeChanges) animateKlickColors(targetColors) else targetColors
    val resolvedElevation = if (animateThemeChanges) animateKlickElevation(elevation) else elevation

    val materialColorScheme = remember(resolvedColors) {
        if (resolvedColors.isDark) {
            darkColorScheme(
                primary = resolvedColors.primary,
                onPrimary = resolvedColors.onPrimary,
                primaryContainer = resolvedColors.primaryContainer,
                onPrimaryContainer = resolvedColors.onPrimaryContainer,
                background = resolvedColors.canvas,
                onBackground = resolvedColors.onSurface,
                surface = resolvedColors.surface,
                onSurface = resolvedColors.onSurface,
                surfaceVariant = resolvedColors.surfaceSubtle,
                onSurfaceVariant = resolvedColors.onSurfaceMuted,
                inverseSurface = resolvedColors.inverseSurface,
                inverseOnSurface = resolvedColors.onInverseSurface,
                outline = resolvedColors.outline,
                outlineVariant = resolvedColors.divider,
                error = resolvedColors.error,
                onError = resolvedColors.onError,
            )
        } else {
            lightColorScheme(
                primary = resolvedColors.primary,
                onPrimary = resolvedColors.onPrimary,
                primaryContainer = resolvedColors.primaryContainer,
                onPrimaryContainer = resolvedColors.onPrimaryContainer,
                background = resolvedColors.canvas,
                onBackground = resolvedColors.onSurface,
                surface = resolvedColors.surface,
                onSurface = resolvedColors.onSurface,
                surfaceVariant = resolvedColors.surfaceSubtle,
                onSurfaceVariant = resolvedColors.onSurfaceMuted,
                inverseSurface = resolvedColors.inverseSurface,
                inverseOnSurface = resolvedColors.onInverseSurface,
                outline = resolvedColors.outline,
                outlineVariant = resolvedColors.divider,
                error = resolvedColors.error,
                onError = resolvedColors.onError,
            )
        }
    }
    val materialShapes = remember(shapes) { shapes.toMaterialShapes() }
    val materialTypography = remember(typography) { typography.toMaterialTypography() }

    CompositionLocalProvider(
        LocalKlickThemeSpec provides spec,
        LocalKlickColors provides resolvedColors,
        LocalKlickTypography provides typography,
        LocalKlickShapes provides shapes,
        LocalKlickSpacing provides spacing,
        LocalKlickElevation provides resolvedElevation,
        LocalContentColor provides resolvedColors.onSurface,
        LocalIndication provides KlickNoIndication,
        LocalRippleConfiguration provides null,
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            shapes = materialShapes,
            typography = materialTypography,
            content = content,
        )
    }
}

object KlickTheme {
    val spec: KlickThemeSpec
        @Composable
        @ReadOnlyComposable
        get() = LocalKlickThemeSpec.current

    val colors: KlickColors
        @Composable
        @ReadOnlyComposable
        get() = LocalKlickColors.current

    val typography: KlickTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalKlickTypography.current

    val shapes: KlickShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalKlickShapes.current

    val spacing: KlickSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalKlickSpacing.current

    val elevation: KlickElevation
        @Composable
        @ReadOnlyComposable
        get() = LocalKlickElevation.current
}
