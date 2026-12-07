package com.klickui.theme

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.node.DelegatableNode

private object KlickNoIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = object : Modifier.Node() {}

    override fun hashCode(): Int = -1

    override fun equals(other: Any?): Boolean = other === this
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
    content: @Composable () -> Unit,
) {
    val materialColorScheme = remember(colors) {
        if (colors.isDark) {
            darkColorScheme(
                primary = colors.primary,
                onPrimary = colors.onPrimary,
                background = colors.canvas,
                onBackground = colors.onSurface,
                surface = colors.surface,
                onSurface = colors.onSurface,
                onSurfaceVariant = colors.onSurfaceMuted,
                outline = colors.outline,
                error = colors.accentCoral,
                onError = colors.ink,
            )
        } else {
            lightColorScheme(
                primary = colors.primary,
                onPrimary = colors.onPrimary,
                background = colors.canvas,
                onBackground = colors.onSurface,
                surface = colors.surface,
                onSurface = colors.onSurface,
                onSurfaceVariant = colors.onSurfaceMuted,
                outline = colors.outline,
                error = colors.accentCoral,
                onError = colors.ink,
            )
        }
    }
    val materialShapes = remember(shapes) { shapes.toMaterialShapes() }
    val materialTypography = remember(typography) { typography.toMaterialTypography() }

    CompositionLocalProvider(
        LocalKlickColors provides colors,
        LocalKlickTypography provides typography,
        LocalKlickShapes provides shapes,
        LocalKlickSpacing provides spacing,
        LocalKlickElevation provides elevation,
        LocalContentColor provides colors.onSurface,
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
