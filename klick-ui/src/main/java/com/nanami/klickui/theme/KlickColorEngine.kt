package com.nanami.klickui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

internal data class Oklch(
    val l: Float,
    val c: Float,
    val h: Float,
)

private const val RadToDeg = 180f / PI.toFloat()
private const val DegToRad = PI.toFloat() / 180f

internal fun Color.toOklch(): Oklch {
    val r = srgbToLinear(red)
    val g = srgbToLinear(green)
    val b = srgbToLinear(blue)

    val lCone = cbrt((0.4122214708f * r + 0.5363325363f * g + 0.0514459929f * b).toDouble()).toFloat()
    val mCone = cbrt((0.2119034982f * r + 0.6806995451f * g + 0.1073969566f * b).toDouble()).toFloat()
    val sCone = cbrt((0.0883024619f * r + 0.2817188376f * g + 0.6299787005f * b).toDouble()).toFloat()

    val l = 0.2104542553f * lCone + 0.7936177850f * mCone - 0.0040720468f * sCone
    val a = 1.9779984951f * lCone - 2.4285922050f * mCone + 0.4505937099f * sCone
    val bLab = 0.0259040371f * lCone + 0.7827717662f * mCone - 0.8086757660f * sCone

    val c = kotlin.math.hypot(a.toDouble(), bLab.toDouble()).toFloat()
    val hRaw = atan2(bLab.toDouble(), a.toDouble()).toFloat() * RadToDeg
    val h = ((hRaw % 360f) + 360f) % 360f
    return Oklch(l = l, c = c, h = h)
}

internal fun oklchToColor(l: Float, c: Float, h: Float, alpha: Float = 1f): Color {
    if (l <= 0f) return Color.Black.copy(alpha = alpha)
    if (l >= 1f) return Color.White.copy(alpha = alpha)
    if (c <= 0.0001f) {
        val gray = linearToSrgb(oklabToLinearRgb(l, 0f, 0f).first)
        return Color(red = gray, green = gray, blue = gray, alpha = alpha)
    }

    val rad = h * DegToRad
    val cosH = cos(rad)
    val sinH = sin(rad)

    val direct = oklabToLinearRgb(l, c * cosH, c * sinH)
    if (isInSrgbGamut(direct)) {
        return linearRgbToColor(direct, alpha)
    }

    var low = 0f
    var high = c
    var best = oklabToLinearRgb(l, 0f, 0f)
    repeat(18) {
        val mid = (low + high) * 0.5f
        val candidate = oklabToLinearRgb(l, mid * cosH, mid * sinH)
        if (isInSrgbGamut(candidate)) {
            low = mid
            best = candidate
        } else {
            high = mid
        }
    }
    return linearRgbToColor(best, alpha)
}

internal fun contrastRatio(first: Color, second: Color): Float {
    val l1 = first.luminance()
    val l2 = second.luminance()
    return (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
}

internal fun bestContrastForeground(
    background: Color,
    darkCandidate: Color,
    lightCandidate: Color,
): Color = if (contrastRatio(background, darkCandidate) >= contrastRatio(background, lightCandidate)) {
    darkCandidate
} else {
    lightCandidate
}

private fun srgbToLinear(channel: Float): Float =
    if (channel <= 0.04045f) channel / 12.92f else ((channel + 0.055f) / 1.055f).pow(2.4f)

private fun linearToSrgb(channel: Float): Float {
    val clamped = channel.coerceIn(0f, 1f)
    return if (clamped <= 0.0031308f) {
        clamped * 12.92f
    } else {
        1.055f * clamped.pow(1f / 2.4f) - 0.055f
    }
}

private fun oklabToLinearRgb(l: Float, a: Float, bLab: Float): Triple<Float, Float, Float> {
    val lCone = l + 0.3963377774f * a + 0.2158037573f * bLab
    val mCone = l - 0.1055613458f * a - 0.0638541728f * bLab
    val sCone = l - 0.0894841775f * a - 1.2914855480f * bLab

    val l3 = lCone * lCone * lCone
    val m3 = mCone * mCone * mCone
    val s3 = sCone * sCone * sCone

    val r = +4.0767416621f * l3 - 3.3077115913f * m3 + 0.2309699292f * s3
    val g = -1.2684380046f * l3 + 2.6097574011f * m3 - 0.3413193965f * s3
    val b = -0.0041960863f * l3 - 0.7034186147f * m3 + 1.7076147010f * s3
    return Triple(r, g, b)
}

private fun isInSrgbGamut(rgb: Triple<Float, Float, Float>): Boolean {
    val eps = 0.0005f
    return rgb.first in -eps..(1f + eps) &&
        rgb.second in -eps..(1f + eps) &&
        rgb.third in -eps..(1f + eps)
}

private fun linearRgbToColor(rgb: Triple<Float, Float, Float>, alpha: Float): Color = Color(
    red = linearToSrgb(rgb.first),
    green = linearToSrgb(rgb.second),
    blue = linearToSrgb(rgb.third),
    alpha = alpha,
)

internal fun generateKlickColorsInternal(
    spec: KlickThemeSpec,
    darkTheme: Boolean,
    amoled: Boolean,
): KlickColors {
    val isAmoled = darkTheme && amoled
    val seed = spec.seed
    val brandOklch = seed.brand.toOklch()
    val rawTint = seed.canvasTint?.toOklch()?.takeIf { it.c > 0.01f }
    val surfaceHue = rawTint?.h ?: if (darkTheme) 270f else 105f
    val tintScale = if (rawTint != null) (rawTint.c / 0.16f).coerceIn(0.35f, 1.15f) else 0f

    fun surfaceChroma(baseNeutral: Float, tintedPeak: Float): Float =
        if (rawTint != null) tintedPeak * tintScale else baseNeutral

    val canvas: Color
    val surface: Color
    val surfaceSubtle: Color
    val surfaceElevated: Color
    val disabledContainer: Color
    val onSurface: Color
    val onSurfaceMuted: Color
    val onSurfaceDisabled: Color
    val inverseSurface: Color
    val onInverseSurface: Color
    val outline: Color
    val outlineStrong: Color
    val outlineAccent: Color
    val outlineDisabled: Color
    val divider: Color
    val shadow: Color
    val scrim: Color
    val darkInkCandidate: Color
    val lightInkCandidate: Color

    if (!darkTheme) {
        canvas = oklchToColor(l = 0.974f, c = surfaceChroma(0.003f, 0.015f), h = surfaceHue)
        surface = if (rawTint != null) {
            oklchToColor(l = 0.993f, c = surfaceChroma(0f, 0.006f), h = surfaceHue)
        } else {
            Color.White
        }
        surfaceSubtle = oklchToColor(l = 0.946f, c = surfaceChroma(0.004f, 0.020f), h = surfaceHue)
        surfaceElevated = if (rawTint != null) {
            oklchToColor(l = 0.997f, c = surfaceChroma(0f, 0.004f), h = surfaceHue)
        } else {
            Color.White
        }
        disabledContainer = oklchToColor(l = 0.934f, c = surfaceChroma(0.003f, 0.009f), h = surfaceHue)

        onSurface = oklchToColor(l = 0.235f, c = surfaceChroma(0f, 0.014f), h = surfaceHue)
        onSurfaceMuted = ensureTextContrast(
            initial = oklchToColor(l = 0.482f, c = surfaceChroma(0.012f, 0.018f), h = surfaceHue),
            backgrounds = listOf(surface, canvas, surfaceSubtle),
            targetRatio = 4.8f,
            lighten = false,
        )
        onSurfaceDisabled = oklchToColor(l = 0.650f, c = surfaceChroma(0.006f, 0.010f), h = surfaceHue)

        inverseSurface = onSurface
        onInverseSurface = surface

        outline = oklchToColor(l = 0.235f, c = surfaceChroma(0f, 0.015f), h = surfaceHue)
        outlineStrong = oklchToColor(l = 0.195f, c = surfaceChroma(0f, 0.016f), h = surfaceHue)
        outlineAccent = outline
        outlineDisabled = oklchToColor(l = 0.720f, c = surfaceChroma(0.004f, 0.010f), h = surfaceHue)
        divider = outline.copy(alpha = 0.20f)
        shadow = outline
        scrim = shadow.copy(alpha = 0.40f)
        darkInkCandidate = onSurface
        lightInkCandidate = Color.White
    } else if (!isAmoled) {
        canvas = oklchToColor(l = 0.192f, c = surfaceChroma(0.005f, 0.017f), h = surfaceHue)
        surface = oklchToColor(l = 0.242f, c = surfaceChroma(0.007f, 0.019f), h = surfaceHue)
        surfaceSubtle = oklchToColor(l = 0.214f, c = surfaceChroma(0.006f, 0.018f), h = surfaceHue)
        surfaceElevated = oklchToColor(l = 0.284f, c = surfaceChroma(0.009f, 0.022f), h = surfaceHue)
        disabledContainer = oklchToColor(l = 0.174f, c = surfaceChroma(0.004f, 0.008f), h = surfaceHue)

        onSurface = oklchToColor(l = 0.966f, c = surfaceChroma(0.003f, 0.009f), h = surfaceHue)
        onSurfaceMuted = ensureTextContrast(
            initial = oklchToColor(l = 0.715f, c = surfaceChroma(0.015f, 0.016f), h = surfaceHue),
            backgrounds = listOf(surfaceElevated, surface, canvas),
            targetRatio = 4.8f,
            lighten = true,
        )
        onSurfaceDisabled = oklchToColor(l = 0.480f, c = surfaceChroma(0.006f, 0.009f), h = surfaceHue)

        inverseSurface = onSurface
        onInverseSurface = canvas

        outline = oklchToColor(l = 0.344f, c = surfaceChroma(0.010f, 0.022f), h = surfaceHue)
        outlineStrong = oklchToColor(l = 0.422f, c = surfaceChroma(0.012f, 0.026f), h = surfaceHue)
        outlineAccent = Color.Black
        outlineDisabled = oklchToColor(l = 0.275f, c = surfaceChroma(0.006f, 0.011f), h = surfaceHue)
        divider = onSurface.copy(alpha = 0.14f)
        shadow = Color.Black
        scrim = canvas.copy(alpha = 0.80f)
        darkInkCandidate = oklchToColor(l = 0.175f, c = surfaceChroma(0f, 0.010f), h = surfaceHue)
        lightInkCandidate = onSurface
    } else {
        canvas = Color.Black
        surface = oklchToColor(l = 0.168f, c = surfaceChroma(0.006f, 0.015f), h = surfaceHue)
        surfaceSubtle = oklchToColor(l = 0.130f, c = surfaceChroma(0.004f, 0.011f), h = surfaceHue)
        surfaceElevated = oklchToColor(l = 0.220f, c = surfaceChroma(0.008f, 0.019f), h = surfaceHue)
        disabledContainer = oklchToColor(l = 0.105f, c = surfaceChroma(0.003f, 0.007f), h = surfaceHue)

        onSurface = oklchToColor(l = 0.968f, c = surfaceChroma(0.002f, 0.008f), h = surfaceHue)
        onSurfaceMuted = ensureTextContrast(
            initial = oklchToColor(l = 0.708f, c = surfaceChroma(0.012f, 0.015f), h = surfaceHue),
            backgrounds = listOf(surfaceElevated, surface, canvas),
            targetRatio = 4.8f,
            lighten = true,
        )
        onSurfaceDisabled = oklchToColor(l = 0.455f, c = surfaceChroma(0.005f, 0.008f), h = surfaceHue)

        inverseSurface = onSurface
        onInverseSurface = Color.Black

        outline = oklchToColor(l = 0.320f, c = surfaceChroma(0.010f, 0.020f), h = surfaceHue)
        outlineStrong = oklchToColor(l = 0.415f, c = surfaceChroma(0.012f, 0.024f), h = surfaceHue)
        outlineAccent = Color.Black
        outlineDisabled = oklchToColor(l = 0.245f, c = surfaceChroma(0.006f, 0.010f), h = surfaceHue)
        divider = onSurface.copy(alpha = 0.15f)
        shadow = oklchToColor(l = 0.225f, c = surfaceChroma(0.006f, 0.014f), h = surfaceHue)
        scrim = Color.Black.copy(alpha = 0.85f)
        darkInkCandidate = oklchToColor(l = 0.160f, c = surfaceChroma(0f, 0.008f), h = surfaceHue)
        lightInkCandidate = onSurface
    }

    val (primary, onPrimary) = derivePrimary(
        brandOklch = brandOklch,
        tintOklch = rawTint,
        surfaceHue = surfaceHue,
        accentStyle = seed.accentStyle,
        darkTheme = darkTheme,
        isAmoled = isAmoled,
        canvas = canvas,
        surface = surface,
        darkInk = darkInkCandidate,
        lightInk = lightInkCandidate,
    )

    val (primaryContainer, onPrimaryContainer) = derivePrimaryContainer(
        primary = primary,
        accentStyle = seed.accentStyle,
        darkTheme = darkTheme,
        isAmoled = isAmoled,
        surfaceHue = surfaceHue,
        surface = surface,
        darkInk = darkInkCandidate,
        lightInk = lightInkCandidate,
    )

    val outlineFocus = deriveFocusOutline(
        primary = primary,
        onSurface = onSurface,
        surface = surface,
        accentStyle = seed.accentStyle,
        darkTheme = darkTheme,
    )

    val accents = deriveAccentPalette(
        tintOklch = rawTint,
        brandOklch = brandOklch,
        surfaceHue = surfaceHue,
        accentStyle = seed.accentStyle,
        darkTheme = darkTheme,
        isAmoled = isAmoled,
        surface = surface,
        canvas = canvas,
        darkInk = darkInkCandidate,
        lightInk = lightInkCandidate,
    )

    val (error, onError) = deriveErrorPair(
        tintOklch = rawTint,
        surfaceHue = surfaceHue,
        accentStyle = seed.accentStyle,
        darkTheme = darkTheme,
        isAmoled = isAmoled,
        surface = surface,
        darkInk = darkInkCandidate,
        lightInk = lightInkCandidate,
    )

    return KlickColors(
        isDark = darkTheme,
        isAmoled = isAmoled,
        accentStyle = seed.accentStyle,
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
        accents = accents,
    )
}

private fun derivePrimary(
    brandOklch: Oklch,
    tintOklch: Oklch?,
    surfaceHue: Float,
    accentStyle: KlickAccentStyle,
    darkTheme: Boolean,
    isAmoled: Boolean,
    canvas: Color,
    surface: Color,
    darkInk: Color,
    lightInk: Color,
): Pair<Color, Color> {
    val isAchromatic = brandOklch.c < 0.025f
    if (accentStyle == KlickAccentStyle.Monochrome || isAchromatic) {
        val monoL = if (!darkTheme) 0.235f else if (isAmoled) 0.945f else 0.935f
        val monoC = if (tintOklch != null) 0.010f else 0f
        val primary = oklchToColor(l = monoL, c = monoC, h = surfaceHue)
        val onPrimary = bestContrastForeground(primary, darkInk, lightInk)
        return primary to onPrimary
    }

    val targetHue = harmonizeHue(
        hue = brandOklch.h,
        targetHue = tintOklch?.h,
        weight = if (accentStyle == KlickAccentStyle.Soft) 0.14f else 0.06f,
        maxShift = 14f,
    )
    val targetChroma = when (accentStyle) {
        KlickAccentStyle.Standard -> brandOklch.c.coerceIn(0.09f, 0.22f)
        KlickAccentStyle.Soft -> (brandOklch.c * 0.58f).coerceIn(0.055f, 0.115f)
        KlickAccentStyle.Monochrome -> 0f
    }
    val targetL = when {
        !darkTheme && accentStyle == KlickAccentStyle.Standard -> brandOklch.l.coerceIn(0.46f, 0.91f)
        !darkTheme && accentStyle == KlickAccentStyle.Soft -> brandOklch.l.coerceIn(0.70f, 0.88f)
        isAmoled && accentStyle == KlickAccentStyle.Standard -> brandOklch.l.coerceIn(0.66f, 0.88f)
        isAmoled && accentStyle == KlickAccentStyle.Soft -> brandOklch.l.coerceIn(0.64f, 0.80f)
        accentStyle == KlickAccentStyle.Standard -> brandOklch.l.coerceIn(0.68f, 0.90f)
        else -> brandOklch.l.coerceIn(0.65f, 0.82f)
    }

    val rawPrimary = oklchToColor(l = targetL, c = targetChroma, h = targetHue)
    val separated = ensureBackgroundSeparation(
        candidate = rawPrimary,
        backgrounds = listOf(surface, canvas),
        darkTheme = darkTheme,
        minDistance = 0.12f,
    )
    return ensureReadableFill(separated, darkInk, lightInk, minRatio = 4.5f)
}

private fun derivePrimaryContainer(
    primary: Color,
    accentStyle: KlickAccentStyle,
    darkTheme: Boolean,
    isAmoled: Boolean,
    surfaceHue: Float,
    surface: Color,
    darkInk: Color,
    lightInk: Color,
): Pair<Color, Color> {
    val p = primary.toOklch()
    val container = if (accentStyle == KlickAccentStyle.Monochrome || p.c < 0.02f) {
        val l = if (!darkTheme) 0.905f else if (isAmoled) 0.220f else 0.285f
        oklchToColor(l = l, c = 0.005f, h = surfaceHue)
    } else {
        val l = if (!darkTheme) 0.920f else if (isAmoled) 0.235f else 0.295f
        val c = if (!darkTheme) min(p.c * 0.36f, 0.055f) else min(p.c * 0.42f, 0.068f)
        oklchToColor(l = l, c = c, h = p.h)
    }
    val separated = ensureBackgroundSeparation(
        candidate = container,
        backgrounds = listOf(surface),
        darkTheme = darkTheme,
        minDistance = 0.06f,
    )
    return ensureReadableFill(separated, darkInk, lightInk, minRatio = 4.5f)
}

private fun deriveFocusOutline(
    primary: Color,
    onSurface: Color,
    surface: Color,
    accentStyle: KlickAccentStyle,
    darkTheme: Boolean,
): Color {
    if (accentStyle == KlickAccentStyle.Monochrome) return onSurface
    val p = primary.toOklch()
    if (p.c < 0.025f) return onSurface
    if (contrastRatio(primary, surface) >= 3.4f) return primary

    // Light yellow/mint brands on white surface lack stroke contrast; step lightness until crisp.
    var l = p.l
    var candidate = primary
    val step = if (darkTheme) 0.03f else -0.04f
    repeat(14) {
        l = (l + step).coerceIn(0.22f, 0.92f)
        candidate = oklchToColor(l = l, c = p.c.coerceAtMost(0.16f), h = p.h)
        if (contrastRatio(candidate, surface) >= 3.6f) {
            return candidate
        }
    }
    return onSurface
}

private data class AccentRecipe(
    val hue: Float,
    val lightL: Float,
    val lightC: Float,
    val darkL: Float,
    val darkC: Float,
    val monoLightL: Float,
    val monoDarkL: Float,
)

private val YellowRecipe = AccentRecipe(
    hue = 96.4f,
    lightL = 0.902f,
    lightC = 0.175f,
    darkL = 0.900f,
    darkC = 0.175f,
    monoLightL = 0.240f,
    monoDarkL = 0.925f,
)
private val CoralRecipe = AccentRecipe(
    hue = 22.5f,
    lightL = 0.695f,
    lightC = 0.178f,
    darkL = 0.725f,
    darkC = 0.172f,
    monoLightL = 0.355f,
    monoDarkL = 0.790f,
)
private val MintRecipe = AccentRecipe(
    hue = 177.0f,
    lightL = 0.755f,
    lightC = 0.125f,
    darkL = 0.775f,
    darkC = 0.128f,
    monoLightL = 0.855f,
    monoDarkL = 0.655f,
)
private val BlueRecipe = AccentRecipe(
    hue = 258.0f,
    lightL = 0.560f,
    lightC = 0.195f,
    darkL = 0.720f,
    darkC = 0.155f,
    monoLightL = 0.480f,
    monoDarkL = 0.525f,
)
private val PurpleRecipe = AccentRecipe(
    hue = 297.0f,
    lightL = 0.545f,
    lightC = 0.185f,
    darkL = 0.720f,
    darkC = 0.155f,
    monoLightL = 0.690f,
    monoDarkL = 0.395f,
)
private val ElectricPurpleRecipe = AccentRecipe(
    hue = 307.5f,
    lightL = 0.555f,
    lightC = 0.215f,
    darkL = 0.735f,
    darkC = 0.175f,
    monoLightL = 0.300f,
    monoDarkL = 0.855f,
)

private fun deriveAccentPalette(
    tintOklch: Oklch?,
    brandOklch: Oklch,
    surfaceHue: Float,
    accentStyle: KlickAccentStyle,
    darkTheme: Boolean,
    isAmoled: Boolean,
    surface: Color,
    canvas: Color,
    darkInk: Color,
    lightInk: Color,
): KlickAccentPalette {
    val harmonyAnchorHue = tintOklch?.h ?: brandOklch.h.takeIf { brandOklch.c > 0.03f }

    fun resolveRecipe(recipe: AccentRecipe): Color {
        if (accentStyle == KlickAccentStyle.Monochrome) {
            val l = if (!darkTheme) recipe.monoLightL else recipe.monoDarkL
            val adjustedL = if (isAmoled) (l - 0.02f).coerceIn(0.32f, 0.92f) else l
            val monoColor = oklchToColor(l = adjustedL, c = 0f, h = surfaceHue)
            return ensureReadableFill(monoColor, darkInk, lightInk, minRatio = 4.5f).first
        }

        val harmonyWeight = when {
            tintOklch != null && accentStyle == KlickAccentStyle.Soft -> 0.20f
            tintOklch != null -> 0.12f
            harmonyAnchorHue != null && accentStyle == KlickAccentStyle.Soft -> 0.12f
            else -> 0f
        }
        val harmonizedHue = harmonizeHue(
            hue = recipe.hue,
            targetHue = harmonyAnchorHue,
            weight = harmonyWeight,
            maxShift = if (accentStyle == KlickAccentStyle.Soft) 24f else 16f,
        )

        val baseL = if (!darkTheme) recipe.lightL else recipe.darkL
        val baseC = if (!darkTheme) recipe.lightC else recipe.darkC

        val styledL = when (accentStyle) {
            KlickAccentStyle.Standard -> if (isAmoled) (baseL - 0.025f).coerceIn(0.66f, 0.88f) else baseL
            KlickAccentStyle.Soft -> if (!darkTheme) {
                lerpFloat(baseL, 0.84f, 0.45f).coerceIn(0.74f, 0.89f)
            } else if (isAmoled) {
                lerpFloat(baseL, 0.72f, 0.35f).coerceIn(0.62f, 0.80f)
            } else {
                lerpFloat(baseL, 0.75f, 0.35f).coerceIn(0.66f, 0.82f)
            }
            KlickAccentStyle.Monochrome -> baseL
        }

        val styledC = when (accentStyle) {
            KlickAccentStyle.Standard -> if (isAmoled) baseC * 0.92f else baseC
            KlickAccentStyle.Soft -> baseC * (if (!darkTheme) 0.52f else 0.56f)
            KlickAccentStyle.Monochrome -> 0f
        }

        val candidate = oklchToColor(l = styledL, c = styledC, h = harmonizedHue)
        val separated = ensureBackgroundSeparation(
            candidate = candidate,
            backgrounds = listOf(surface, canvas),
            darkTheme = darkTheme,
            minDistance = 0.11f,
        )
        return ensureReadableFill(separated, darkInk, lightInk, minRatio = 4.5f).first
    }

    return KlickAccentPalette(
        yellow = resolveRecipe(YellowRecipe),
        coral = resolveRecipe(CoralRecipe),
        mint = resolveRecipe(MintRecipe),
        blue = resolveRecipe(BlueRecipe),
        purple = resolveRecipe(PurpleRecipe),
        electricPurple = resolveRecipe(ElectricPurpleRecipe),
    )
}

private fun deriveErrorPair(
    tintOklch: Oklch?,
    surfaceHue: Float,
    accentStyle: KlickAccentStyle,
    darkTheme: Boolean,
    isAmoled: Boolean,
    surface: Color,
    darkInk: Color,
    lightInk: Color,
): Pair<Color, Color> {
    if (accentStyle == KlickAccentStyle.Monochrome) {
        val monoL = if (!darkTheme) 0.28f else if (isAmoled) 0.86f else 0.88f
        val error = oklchToColor(l = monoL, c = 0f, h = surfaceHue)
        return ensureReadableFill(error, darkInk, lightInk, minRatio = 4.5f)
    }

    val hue = harmonizeHue(
        hue = 24f,
        targetHue = tintOklch?.h,
        weight = if (accentStyle == KlickAccentStyle.Soft) 0.14f else 0.08f,
        maxShift = 12f,
    )
    val l = when {
        !darkTheme && accentStyle == KlickAccentStyle.Soft -> 0.74f
        !darkTheme -> 0.63f
        isAmoled && accentStyle == KlickAccentStyle.Soft -> 0.68f
        isAmoled -> 0.69f
        accentStyle == KlickAccentStyle.Soft -> 0.71f
        else -> 0.71f
    }
    val c = when (accentStyle) {
        KlickAccentStyle.Standard -> if (isAmoled) 0.172f else 0.184f
        KlickAccentStyle.Soft -> 0.112f
        KlickAccentStyle.Monochrome -> 0f
    }
    val candidate = ensureBackgroundSeparation(
        candidate = oklchToColor(l = l, c = c, h = hue),
        backgrounds = listOf(surface),
        darkTheme = darkTheme,
        minDistance = 0.12f,
    )
    return ensureReadableFill(candidate, darkInk, lightInk, minRatio = 4.5f)
}

private fun harmonizeHue(
    hue: Float,
    targetHue: Float?,
    weight: Float,
    maxShift: Float,
): Float {
    if (targetHue == null || weight <= 0f) return hue
    val delta = (((targetHue - hue) + 540f) % 360f) - 180f
    val shift = (delta * weight).coerceIn(-maxShift, maxShift)
    return ((hue + shift) + 360f) % 360f
}

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

private fun ensureTextContrast(
    initial: Color,
    backgrounds: List<Color>,
    targetRatio: Float,
    lighten: Boolean,
): Color {
    var oklch = initial.toOklch()
    var current = initial
    val step = if (lighten) 0.025f else -0.025f
    repeat(16) {
        if (backgrounds.all { bg -> contrastRatio(current, bg) >= targetRatio }) {
            return current
        }
        val nextL = (oklch.l + step).coerceIn(0.15f, 0.96f)
        oklch = oklch.copy(l = nextL)
        current = oklchToColor(l = oklch.l, c = oklch.c, h = oklch.h)
    }
    return current
}

private fun ensureBackgroundSeparation(
    candidate: Color,
    backgrounds: List<Color>,
    darkTheme: Boolean,
    minDistance: Float,
): Color {
    var oklch = candidate.toOklch()
    var current = candidate
    val bgOklch = backgrounds.map { it.toOklch() }
    val step = if (darkTheme) 0.03f else -0.03f
    repeat(10) {
        if (bgOklch.all { bg -> oklabDistance(oklch, bg) >= minDistance }) {
            return current
        }
        val nextL = (oklch.l + step).coerceIn(0.20f, 0.95f)
        oklch = oklch.copy(l = nextL)
        current = oklchToColor(l = oklch.l, c = oklch.c, h = oklch.h)
    }
    return current
}

private fun oklabDistance(first: Oklch, second: Oklch): Float {
    val rad1 = first.h * DegToRad
    val rad2 = second.h * DegToRad
    val dl = first.l - second.l
    val da = first.c * cos(rad1) - second.c * cos(rad2)
    val db = first.c * sin(rad1) - second.c * sin(rad2)
    return kotlin.math.sqrt((dl * dl + da * da + db * db).toDouble()).toFloat()
}

private fun ensureReadableFill(
    fill: Color,
    darkInk: Color,
    lightInk: Color,
    minRatio: Float,
): Pair<Color, Color> {
    var current = fill
    var oklch = fill.toOklch()
    var fg = bestContrastForeground(current, darkInk, lightInk)
    if (contrastRatio(current, fg) >= minRatio) {
        return current to fg
    }

    val moveDark = contrastRatio(current, lightInk) >= contrastRatio(current, darkInk)
    val step = if (moveDark) -0.025f else 0.025f
    repeat(16) {
        val nextL = (oklch.l + step).coerceIn(0.20f, 0.94f)
        oklch = oklch.copy(l = nextL)
        current = oklchToColor(l = oklch.l, c = oklch.c, h = oklch.h)
        fg = bestContrastForeground(current, darkInk, lightInk)
        if (contrastRatio(current, fg) >= minRatio) {
            return current to fg
        }
    }
    return current to fg
}
