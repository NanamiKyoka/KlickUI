package com.nanami.klickui

import com.nanami.klickui.components.display.KlickBannerTone
import com.nanami.klickui.components.display.resolveKlickBannerColors
import com.nanami.klickui.components.display.resolveKlickBannerIcon
import com.nanami.klickui.components.display.resolveKlickSkeletonColors
import com.nanami.klickui.components.display.resolveKlickSkeletonLastLineFraction
import com.nanami.klickui.components.display.resolveKlickSkeletonLineWidthFraction
import com.nanami.klickui.components.display.resolveKlickSkeletonLines
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.contrastRatio
import com.nanami.klickui.theme.generateKlickColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickBannerAndSkeletonTest {
    @Test
    fun bannerToneColorsMapToThemeTokensWithReadableContrast() {
        val themes = listOf(
            generateKlickColors(darkTheme = false, amoled = false),
            generateKlickColors(darkTheme = true, amoled = false),
            generateKlickColors(darkTheme = true, amoled = true),
        )

        themes.forEach { colors ->
            val expectedAccents = mapOf(
                KlickBannerTone.Info to colors.accents.blue,
                KlickBannerTone.Success to colors.accents.mint,
                KlickBannerTone.Warning to colors.accents.yellow,
                KlickBannerTone.Error to colors.error,
                KlickBannerTone.Neutral to if (colors.isDark) colors.surfaceElevated else colors.surfaceSubtle,
            )

            KlickBannerTone.entries.forEach { tone ->
                val resolved = resolveKlickBannerColors(tone = tone, colors = colors)
                assertEquals(expectedAccents[tone], resolved.accentColor)
                assertNotEquals(resolved.containerColor, resolved.accentColor)
                assertTrue(contrastRatio(resolved.containerColor, resolved.contentColor) >= 4.5f)
                assertTrue(contrastRatio(resolved.accentColor, resolved.onAccentColor) >= 4.5f)
            }
        }
    }

    @Test
    fun bannerIconResolvesSemanticDefaultAndRespectsOverride() {
        assertEquals(KlickIcons.Info, resolveKlickBannerIcon(KlickBannerTone.Info, null))
        assertEquals(KlickIcons.Check, resolveKlickBannerIcon(KlickBannerTone.Success, null))
        assertEquals(KlickIcons.Warning, resolveKlickBannerIcon(KlickBannerTone.Warning, null))
        assertEquals(KlickIcons.Close, resolveKlickBannerIcon(KlickBannerTone.Error, null))
        assertEquals(KlickIcons.Info, resolveKlickBannerIcon(KlickBannerTone.Neutral, null))
        assertEquals(KlickIcons.Bolt, resolveKlickBannerIcon(KlickBannerTone.Warning, KlickIcons.Bolt))
    }

    @Test
    fun skeletonColorsProvideLayeringAcrossLightDarkAndAmoled() {
        val themes = listOf(
            generateKlickColors(darkTheme = false, amoled = false),
            generateKlickColors(darkTheme = true, amoled = false),
            generateKlickColors(darkTheme = true, amoled = true),
        )

        themes.forEach { colors ->
            val skeletonColors = resolveKlickSkeletonColors(colors)
            assertEquals(colors.surfaceSubtle, skeletonColors.baseColor)
            assertEquals(colors.surfaceElevated, skeletonColors.highlightColor)
            assertNotEquals(skeletonColors.baseColor, skeletonColors.highlightColor)
            assertNotEquals(skeletonColors.baseColor, colors.surface)
            assertNotEquals(skeletonColors.baseColor, colors.canvas)
        }
    }

    @Test
    fun skeletonLinesAndWidthFractionClampBoundaries() {
        assertEquals(0, resolveKlickSkeletonLines(-5))
        assertEquals(0, resolveKlickSkeletonLines(0))
        assertEquals(4, resolveKlickSkeletonLines(4))

        assertEquals(0.1f, resolveKlickSkeletonLastLineFraction(-0.5f), 1e-5f)
        assertEquals(0.1f, resolveKlickSkeletonLastLineFraction(0f), 1e-5f)
        assertEquals(0.1f, resolveKlickSkeletonLastLineFraction(0.05f), 1e-5f)
        assertEquals(0.6f, resolveKlickSkeletonLastLineFraction(0.6f), 1e-5f)
        assertEquals(1f, resolveKlickSkeletonLastLineFraction(1f), 1e-5f)
        assertEquals(1f, resolveKlickSkeletonLastLineFraction(1.8f), 1e-5f)
        assertEquals(0.6f, resolveKlickSkeletonLastLineFraction(Float.NaN), 1e-5f)

        assertEquals(0f, resolveKlickSkeletonLineWidthFraction(lineIndex = 0, totalLines = 0, lastLineWidthFraction = 0.6f), 1e-5f)
        assertEquals(0f, resolveKlickSkeletonLineWidthFraction(lineIndex = -1, totalLines = 3, lastLineWidthFraction = 0.6f), 1e-5f)
        assertEquals(0f, resolveKlickSkeletonLineWidthFraction(lineIndex = 3, totalLines = 3, lastLineWidthFraction = 0.6f), 1e-5f)

        assertEquals(0.45f, resolveKlickSkeletonLineWidthFraction(lineIndex = 0, totalLines = 1, lastLineWidthFraction = 0.45f), 1e-5f)
        assertEquals(1f, resolveKlickSkeletonLineWidthFraction(lineIndex = 0, totalLines = 3, lastLineWidthFraction = 0.6f), 1e-5f)
        assertEquals(1f, resolveKlickSkeletonLineWidthFraction(lineIndex = 1, totalLines = 3, lastLineWidthFraction = 0.6f), 1e-5f)
        assertEquals(0.6f, resolveKlickSkeletonLineWidthFraction(lineIndex = 2, totalLines = 3, lastLineWidthFraction = 0.6f), 1e-5f)
        assertEquals(1f, resolveKlickSkeletonLineWidthFraction(lineIndex = 2, totalLines = 3, lastLineWidthFraction = 2.0f), 1e-5f)
        assertEquals(0.1f, resolveKlickSkeletonLineWidthFraction(lineIndex = 2, totalLines = 3, lastLineWidthFraction = -1.0f), 1e-5f)
        assertEquals(0.6f, resolveKlickSkeletonLineWidthFraction(lineIndex = 2, totalLines = 3, lastLineWidthFraction = Float.NaN), 1e-5f)
    }
}
