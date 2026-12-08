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
import androidx.compose.ui.node.DelegatableNode

private object KlickNoIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = object : Modifier.Node() {}

    override fun hashCode(): Int = -1

    override fun equals(other: Any?): Boolean = other === this
}

@Composable
private fun animateKlickColors(target: KlickColors): KlickColors {
    val spec = KlickMotion.themeTransitionSpec<androidx.compose.ui.graphics.Color>()
    val canvas by animateColorAsState(target.canvas, spec, label = "klickThemeCanvas")
    val surface by animateColorAsState(target.surface, spec, label = "klickThemeSurface")
    val onSurface by animateColorAsState(target.onSurface, spec, label = "klickThemeOnSurface")
    val onSurfaceMuted by animateColorAsState(target.onSurfaceMuted, spec, label = "klickThemeOnSurfaceMuted")
    val primary by animateColorAsState(target.primary, spec, label = "klickThemePrimary")
    val onPrimary by animateColorAsState(target.onPrimary, spec, label = "klickThemeOnPrimary")
    val ink by animateColorAsState(target.ink, spec, label = "klickThemeInk")
    val onAccent by animateColorAsState(target.onAccent, spec, label = "klickThemeOnAccent")
    val onAccentIcon by animateColorAsState(target.onAccentIcon, spec, label = "klickThemeOnAccentIcon")
    val accentBadgeBackground by animateColorAsState(
        target.accentBadgeBackground,
        spec,
        label = "klickThemeAccentBadgeBackground",
    )
    val outline by animateColorAsState(target.outline, spec, label = "klickThemeOutline")
    val outlineNav by animateColorAsState(target.outlineNav, spec, label = "klickThemeOutlineNav")
    val outlineAccent by animateColorAsState(target.outlineAccent, spec, label = "klickThemeOutlineAccent")
    val shadow by animateColorAsState(target.shadow, spec, label = "klickThemeShadow")
    val scrim by animateColorAsState(target.scrim, spec, label = "klickThemeScrim")
    val accentYellow by animateColorAsState(target.accentYellow, spec, label = "klickThemeAccentYellow")
    val accentCoral by animateColorAsState(target.accentCoral, spec, label = "klickThemeAccentCoral")
    val accentMint by animateColorAsState(target.accentMint, spec, label = "klickThemeAccentMint")
    val accentBlue by animateColorAsState(target.accentBlue, spec, label = "klickThemeAccentBlue")
    val accentPurple by animateColorAsState(target.accentPurple, spec, label = "klickThemeAccentPurple")
    val accentElectricPurple by animateColorAsState(
        target.accentElectricPurple,
        spec,
        label = "klickThemeAccentElectricPurple",
    )

    return KlickColors(
        isDark = target.isDark,
        canvas = canvas,
        surface = surface,
        onSurface = onSurface,
        onSurfaceMuted = onSurfaceMuted,
        primary = primary,
        onPrimary = onPrimary,
        ink = ink,
        onAccent = onAccent,
        onAccentIcon = onAccentIcon,
        accentBadgeBackground = accentBadgeBackground,
        outline = outline,
        outlineNav = outlineNav,
        outlineAccent = outlineAccent,
        shadow = shadow,
        scrim = scrim,
        accentYellow = accentYellow,
        accentCoral = accentCoral,
        accentMint = accentMint,
        accentBlue = accentBlue,
        accentPurple = accentPurple,
        accentElectricPurple = accentElectricPurple,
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
    darkTheme: Boolean = isSystemInDarkTheme(),
    colors: KlickColors = if (darkTheme) klickDarkColors() else klickLightColors(),
    typography: KlickTypography = klickTypography(),
    shapes: KlickShapes = KlickShapes(),
    spacing: KlickSpacing = KlickSpacing(),
    elevation: KlickElevation = if (darkTheme) klickDarkElevation() else klickLightElevation(),
    animateThemeChanges: Boolean = true,
    content: @Composable () -> Unit,
) {
    val resolvedColors = if (animateThemeChanges) animateKlickColors(colors) else colors
    val resolvedElevation = if (animateThemeChanges) animateKlickElevation(elevation) else elevation

    val materialColorScheme = remember(resolvedColors) {
        if (resolvedColors.isDark) {
            darkColorScheme(
                primary = resolvedColors.primary,
                onPrimary = resolvedColors.onPrimary,
                background = resolvedColors.canvas,
                onBackground = resolvedColors.onSurface,
                surface = resolvedColors.surface,
                onSurface = resolvedColors.onSurface,
                onSurfaceVariant = resolvedColors.onSurfaceMuted,
                outline = resolvedColors.outline,
                error = resolvedColors.accentCoral,
                onError = resolvedColors.ink,
            )
        } else {
            lightColorScheme(
                primary = resolvedColors.primary,
                onPrimary = resolvedColors.onPrimary,
                background = resolvedColors.canvas,
                onBackground = resolvedColors.onSurface,
                surface = resolvedColors.surface,
                onSurface = resolvedColors.onSurface,
                onSurfaceVariant = resolvedColors.onSurfaceMuted,
                outline = resolvedColors.outline,
                error = resolvedColors.accentCoral,
                onError = resolvedColors.ink,
            )
        }
    }
    val materialShapes = remember(shapes) { shapes.toMaterialShapes() }
    val materialTypography = remember(typography) { typography.toMaterialTypography() }

    CompositionLocalProvider(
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
