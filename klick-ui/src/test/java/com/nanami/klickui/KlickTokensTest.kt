package com.nanami.klickui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickAccentStyle
import com.nanami.klickui.theme.KlickColorSeed
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickShapes
import com.nanami.klickui.theme.KlickSpacing
import com.nanami.klickui.theme.KlickThemeSpec
import com.nanami.klickui.theme.contrastRatio
import com.nanami.klickui.theme.generateKlickColors
import com.nanami.klickui.theme.klickDarkElevation
import com.nanami.klickui.theme.klickLightElevation
import com.nanami.klickui.theme.klickTypography
import com.nanami.klickui.theme.oklchToColor
import com.nanami.klickui.theme.toOklch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class KlickTokensTest {
    @Test
    fun defaultSpecGeneratesLightDarkAndAmoledHierarchies() {
        val light = KlickThemeSpec.Default.resolveColors(darkTheme = false, amoled = true)
        assertFalse(light.isDark)
        assertFalse(light.isAmoled)
        assertEquals(KlickAccentStyle.Standard, light.accentStyle)
        assertNotEquals(light.canvas, light.surface)
        assertNotEquals(light.surface, light.surfaceSubtle)
        assertEquals(Color.White, light.surface)

        val dark = KlickThemeSpec.Default.resolveColors(darkTheme = true, amoled = false)
        assertTrue(dark.isDark)
        assertFalse(dark.isAmoled)
        assertNotEquals(dark.canvas, dark.surface)
        assertNotEquals(dark.surface, dark.surfaceElevated)
        assertTrue(contrastRatio(dark.onSurface, dark.surface) > 10f)

        val amoled = KlickThemeSpec.Default.resolveColors(darkTheme = true, amoled = true)
        assertTrue(amoled.isDark)
        assertTrue(amoled.isAmoled)
        assertEquals(Color.Black, amoled.canvas)
        assertNotEquals(Color.Black, amoled.surface)
        assertNotEquals(Color.Black, amoled.shadow)
        assertNotEquals(amoled.surface, amoled.surfaceElevated)
    }

    @Test
    fun allSeedsStylesAndModesSatisfyWcagContrastInvariants() {
        val brands = listOf(
            KlickColorSeed.DefaultBrand,
            Color(0xFF3A86FF),
            Color(0xFF2EC4B6),
            Color(0xFFFF6B6B),
            Color(0xFF9B5DE5),
            Color(0xFF0F172A),
            Color(0xFFF8FAFC),
            Color(0xFF1E1E1E),
        )
        val modes = listOf(
            false to false,
            true to false,
            true to true,
        )

        for (brand in brands) {
            for (useTint in listOf(false, true)) {
                for (style in KlickAccentStyle.entries) {
                    val spec = KlickThemeSpec(
                        brand = brand,
                        canvasTint = if (useTint) brand else null,
                        accentStyle = style,
                    )
                    for ((dark, amoled) in modes) {
                        val colors = generateKlickColors(spec = spec, darkTheme = dark, amoled = amoled)
                        val context = "brand=$brand tint=$useTint style=$style dark=$dark amoled=$amoled"

                        listOf(
                            colors.canvas,
                            colors.surface,
                            colors.surfaceSubtle,
                            colors.surfaceElevated,
                        ).forEach { bg ->
                            assertTrue(
                                "onSurface contrast failed ($context)",
                                contrastRatio(colors.onSurface, bg) >= 7.0f,
                            )
                            assertTrue(
                                "onSurfaceMuted contrast failed ($context)",
                                contrastRatio(colors.onSurfaceMuted, bg) >= 4.5f,
                            )
                        }

                        assertTrue(
                            "onPrimary contrast failed ($context)",
                            contrastRatio(colors.onPrimary, colors.primary) >= 4.5f,
                        )
                        assertTrue(
                            "onPrimaryContainer contrast failed ($context)",
                            contrastRatio(colors.onPrimaryContainer, colors.primaryContainer) >= 4.5f,
                        )
                        assertTrue(
                            "onError contrast failed ($context)",
                            contrastRatio(colors.onError, colors.error) >= 4.5f,
                        )
                        assertTrue(
                            "onInverseSurface contrast failed ($context)",
                            contrastRatio(colors.onInverseSurface, colors.inverseSurface) >= 7.0f,
                        )
                        assertTrue(
                            "outlineFocus contrast failed ($context)",
                            contrastRatio(colors.outlineFocus, colors.surface) >= 3.0f,
                        )

                        for (accent in KlickAccent.entries) {
                            val bg = accent.resolve(colors)
                            val fg = colors.contentColorFor(bg)
                            assertTrue(
                                "accent $accent contrast failed ($context)",
                                contrastRatio(bg, fg) >= 4.5f,
                            )
                            assertEquals(fg, colors.badgeIconColorFor(bg))
                        }
                    }
                }
            }
        }
    }

    @Test
    fun accentStylesControlChromaAndMonochromeDistinctness() {
        val standard = KlickThemeSpec(
            brand = Color(0xFF3A86FF),
            canvasTint = Color(0xFF3A86FF),
            accentStyle = KlickAccentStyle.Standard,
        ).resolveColors(darkTheme = false)
        val soft = KlickThemeSpec(
            brand = Color(0xFF3A86FF),
            canvasTint = Color(0xFF3A86FF),
            accentStyle = KlickAccentStyle.Soft,
        ).resolveColors(darkTheme = false)
        val monoLight = KlickThemeSpec(
            brand = Color(0xFF3A86FF),
            canvasTint = Color(0xFF3A86FF),
            accentStyle = KlickAccentStyle.Monochrome,
        ).resolveColors(darkTheme = false)
        val monoDark = KlickThemeSpec(
            brand = Color(0xFF3A86FF),
            accentStyle = KlickAccentStyle.Monochrome,
        ).resolveColors(darkTheme = true)

        val chromaticAccents = listOf(
            KlickAccent.Yellow,
            KlickAccent.Coral,
            KlickAccent.Mint,
            KlickAccent.Blue,
            KlickAccent.Purple,
            KlickAccent.ElectricPurple,
        )

        chromaticAccents.forEach { accent ->
            assertTrue(
                "Soft chroma should be gentler than Standard for $accent",
                accent.resolve(soft).toOklch().c < accent.resolve(standard).toOklch().c,
            )
            assertTrue(
                "Monochrome light chroma should collapse for $accent",
                accent.resolve(monoLight).toOklch().c < 0.005f,
            )
            assertTrue(
                "Monochrome dark chroma should collapse for $accent",
                accent.resolve(monoDark).toOklch().c < 0.005f,
            )
        }

        assertEquals(6, chromaticAccents.map { it.resolve(monoLight) }.toSet().size)
        assertEquals(6, chromaticAccents.map { it.resolve(monoDark) }.toSet().size)
    }

    @Test
    fun canvasTintHarmonizesSurfacesAndAccents() {
        val neutral = KlickThemeSpec(
            brand = Color(0xFF3A86FF),
            canvasTint = null,
            accentStyle = KlickAccentStyle.Standard,
        ).resolveColors(darkTheme = false)
        val tinted = KlickThemeSpec(
            brand = Color(0xFF3A86FF),
            canvasTint = Color(0xFF3A86FF),
            accentStyle = KlickAccentStyle.Standard,
        ).resolveColors(darkTheme = false)

        assertNotEquals(neutral.canvas, tinted.canvas)
        assertNotEquals(neutral.surfaceSubtle, tinted.surfaceSubtle)
        assertNotEquals(neutral.accents.yellow, tinted.accents.yellow)
        assertNotEquals(neutral.accents.mint, tinted.accents.mint)
    }

    @Test
    fun oklchRoundTripPreservesSrgbColors() {
        val samples = listOf(
            Color(0xFFFFE14D),
            Color(0xFF3A86FF),
            Color(0xFF2EC4B6),
            Color(0xFFFF6B6B),
            Color(0xFF9B5DE5),
        )
        samples.forEach { original ->
            val oklch = original.toOklch()
            val roundTrip = oklchToColor(oklch.l, oklch.c, oklch.h)
            assertTrue(abs(original.red - roundTrip.red) < 0.01f)
            assertTrue(abs(original.green - roundTrip.green) < 0.01f)
            assertTrue(abs(original.blue - roundTrip.blue) < 0.01f)
        }
    }

    @Test
    fun typographyScaleMatchesDesignSpec() {
        val type = klickTypography()
        assertEquals(28.sp, type.headlineLarge.fontSize)
        assertEquals(34.sp, type.headlineLarge.lineHeight)
        assertEquals((-0.5).sp, type.headlineLarge.letterSpacing)
        assertEquals(FontWeight.Bold, type.headlineLarge.fontWeight)

        assertEquals(22.sp, type.headlineLargeMobile.fontSize)
        assertEquals(28.sp, type.headlineLargeMobile.lineHeight)
        assertEquals((-0.3).sp, type.headlineLargeMobile.letterSpacing)
        assertEquals(FontWeight.Bold, type.headlineLargeMobile.fontWeight)

        assertEquals(17.sp, type.headlineMedium.fontSize)
        assertEquals(24.sp, type.headlineMedium.lineHeight)
        assertEquals((-0.2).sp, type.headlineMedium.letterSpacing)
        assertEquals(FontWeight.Bold, type.headlineMedium.fontWeight)

        assertEquals(15.sp, type.titleMedium.fontSize)
        assertEquals(20.sp, type.titleMedium.lineHeight)
        assertEquals((-0.1).sp, type.titleMedium.letterSpacing)
        assertEquals(FontWeight.Bold, type.titleMedium.fontWeight)

        assertEquals(14.sp, type.labelLarge.fontSize)
        assertEquals(18.sp, type.labelLarge.lineHeight)
        assertEquals(FontWeight.SemiBold, type.labelLarge.fontWeight)

        assertEquals(13.sp, type.labelMedium.fontSize)
        assertEquals(17.sp, type.labelMedium.lineHeight)
        assertEquals(FontWeight.SemiBold, type.labelMedium.fontWeight)

        assertEquals(14.sp, type.bodyMedium.fontSize)
        assertEquals(20.sp, type.bodyMedium.lineHeight)
        assertEquals(FontWeight.Medium, type.bodyMedium.fontWeight)

        assertEquals(12.sp, type.labelSmall.fontSize)
        assertEquals(16.sp, type.labelSmall.lineHeight)
        assertEquals(FontWeight.Medium, type.labelSmall.fontWeight)
    }

    @Test
    fun shapesSpacingElevationAndMotionMatchDesignSpec() {
        val shapes = KlickShapes()
        assertEquals(RoundedCornerShape(10.dp), shapes.small)
        assertEquals(RoundedCornerShape(14.dp), shapes.medium)
        assertEquals(RoundedCornerShape(18.dp), shapes.large)
        assertEquals(RoundedCornerShape(999.dp), shapes.pill)

        val spacing = KlickSpacing()
        assertEquals(4.dp, spacing.gutterXs)
        assertEquals(8.dp, spacing.gutterSm)
        assertEquals(12.dp, spacing.gutterMd)
        assertEquals(16.dp, spacing.gutterLg)
        assertEquals(24.dp, spacing.gutterXl)
        assertEquals(16.dp, spacing.pageMargin)
        assertEquals(24.dp, spacing.section)

        val lightElevation = klickLightElevation()
        assertEquals(1.5.dp, lightElevation.borderWidth)
        assertEquals(2.dp, lightElevation.shadowOffset)
        assertEquals(2.dp, lightElevation.pressTranslation)
        assertEquals(2.dp, lightElevation.searchFocusTranslation)

        val darkElevation = klickDarkElevation()
        assertEquals(1.5.dp, darkElevation.borderWidth)
        assertEquals(3.dp, darkElevation.shadowOffset)
        assertEquals(3.dp, darkElevation.pressTranslation)
        assertEquals(3.dp, darkElevation.searchFocusTranslation)

        assertEquals(80, KlickMotion.StateSwitchDurationMillis)
        assertEquals(70, KlickMotion.PressPulseDurationMillis)
        assertEquals(100, KlickMotion.PressDownDurationMillis)
        assertEquals(100, KlickMotion.PressReleaseDurationMillis)
        assertEquals(100, KlickMotion.NavItemPressDurationMillis)
        assertEquals(150, KlickMotion.SurfaceExitDurationMillis)
        assertEquals(150, KlickMotion.ModalExitDurationMillis)
        assertEquals(160, KlickMotion.TabSwitchDurationMillis)
        assertEquals(180, KlickMotion.NavPillSlideDurationMillis)
        assertEquals(180, KlickMotion.NavDockSlideDurationMillis)
        assertEquals(180, KlickMotion.PageExitDurationMillis)
        assertEquals(200, KlickMotion.SurfaceEnterDurationMillis)
        assertEquals(200, KlickMotion.ModalEnterDurationMillis)
        assertEquals(220, KlickMotion.ThemeTransitionDurationMillis)
        assertEquals(220, KlickMotion.themeTransitionSpec<Float>().durationMillis)
        assertEquals(240, KlickMotion.PageEnterDurationMillis)
        assertEquals(420, KlickMotion.ThemeRevealDurationMillis)
        assertEquals(420, KlickMotion.themeRevealSpec<Float>().durationMillis)
    }

    @Test
    fun surfaceHierarchyAndDisabledKeepSemanticContentDuringThemeTransition() {
        val light = generateKlickColors(darkTheme = false)
        val dark = generateKlickColors(darkTheme = true)
        assertEquals(light.onSurface, light.contentColorFor(light.surface))
        assertEquals(light.onSurface, light.contentColorFor(light.canvas))
        assertEquals(light.onSurface, light.contentColorFor(light.surfaceSubtle))
        assertEquals(light.onSurface, light.contentColorFor(light.surfaceElevated))
        assertEquals(light.onSurfaceDisabled, light.contentColorFor(light.disabledContainer))
        assertEquals(dark.onSurface, dark.contentColorFor(dark.surface))
        assertEquals(dark.onSurface, dark.contentColorFor(dark.canvas))

        val midTransition = dark.copy(
            isDark = false,
            surface = Color(0xFF28282C),
            canvas = Color(0xFF222225),
            onSurface = Color(0xFF88888E),
        )
        assertEquals(midTransition.onSurface, midTransition.contentColorFor(midTransition.surface))
        assertEquals(midTransition.onSurface, midTransition.contentColorFor(midTransition.canvas))
        assertEquals(midTransition.outline, midTransition.borderColorFor(midTransition.surface))
        assertEquals(midTransition.outlineDisabled, midTransition.borderColorFor(midTransition.disabledContainer))
    }
}
