package com.nanami.klickui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickShapes
import com.nanami.klickui.theme.KlickSpacing
import com.nanami.klickui.theme.klickDarkColors
import com.nanami.klickui.theme.klickDarkElevation
import com.nanami.klickui.theme.klickLightColors
import com.nanami.klickui.theme.klickLightElevation
import com.nanami.klickui.theme.klickTypography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickTokensTest {
    @Test
    fun lightColorsAndContrastMatchDesignSpec() {
        val light = klickLightColors()
        assertFalse(light.isDark)
        assertEquals(Color(0xFFF7F7F5), light.canvas)
        assertEquals(Color(0xFFFFFFFF), light.surface)
        assertEquals(Color(0xFF1E1E1E), light.onSurface)
        assertEquals(Color(0xFF5C5E67), light.onSurfaceMuted)
        assertEquals(Color(0xFF1E1E1E), light.primary)
        assertEquals(Color(0xFFFFFFFF), light.onPrimary)
        assertEquals(Color(0xFF1E1E1E), light.outline)
        assertEquals(Color(0xFF1E1E1E), light.outlineNav)
        assertEquals(Color(0xFF1E1E1E), light.outlineAccent)
        assertEquals(Color(0xFF1E1E1E), light.shadow)
        assertEquals(Color(0xFFFFE14D), KlickAccent.Yellow.resolve(light))
        assertEquals(Color(0xFFFF6B6B), KlickAccent.Coral.resolve(light))
        assertEquals(Color(0xFF2EC4B6), KlickAccent.Mint.resolve(light))
        assertEquals(Color(0xFF3A86FF), KlickAccent.Blue.resolve(light))
        assertEquals(Color(0xFF9B5DE5), KlickAccent.Purple.resolve(light))
        assertEquals(Color(0xFFA855F7), KlickAccent.ElectricPurple.resolve(light))
        assertEquals(Color(0xFF1E1E1E), light.badgeIconColorFor(light.accentYellow))
        assertEquals(Color(0xFFFFFFFF), light.badgeIconColorFor(light.accentCoral))
    }

    @Test
    fun darkColorsAndContrastMatchDesignSpec() {
        val dark = klickDarkColors()
        assertTrue(dark.isDark)
        assertEquals(Color(0xFF141416), dark.canvas)
        assertEquals(Color(0xFF1F1F23), dark.surface)
        assertEquals(Color(0xFFF4F4F6), dark.onSurface)
        assertEquals(Color(0xFF9CA3AF), dark.onSurfaceMuted)
        assertEquals(Color(0xFFF4F4F6), dark.primary)
        assertEquals(Color(0xFF141416), dark.onPrimary)
        assertEquals(Color(0xFF111111), dark.ink)
        assertEquals(Color(0xFF111111), dark.onAccent)
        assertEquals(Color(0xFF38383E), dark.outline)
        assertEquals(Color(0xFF4B4B52), dark.outlineNav)
        assertEquals(Color(0xFF000000), dark.outlineAccent)
        assertEquals(Color(0xFF000000), dark.shadow)
        for (accent in KlickAccent.entries) {
            val resolved = accent.resolve(dark)
            assertTrue(dark.isDopamineAccent(resolved))
            assertEquals(Color(0xFF111111), dark.contentColorFor(resolved))
            assertEquals(Color(0xFF111111), dark.badgeIconColorFor(resolved))
            assertEquals(Color(0xFF000000), dark.borderColorFor(resolved))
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

        val tabSwitchSpec = KlickMotion.tabSwitchSpec<Float>()
        assertEquals(160, tabSwitchSpec.durationMillis)
        assertEquals(KlickMotion.SnappyBrakeEasing, tabSwitchSpec.easing)

        val pageExitSpec = KlickMotion.pageExitSpec<Float>()
        assertEquals(180, pageExitSpec.durationMillis)
        assertEquals(KlickMotion.StandardEasing, pageExitSpec.easing)

        val pageEnterSpec = KlickMotion.pageEnterSpec<Float>()
        assertEquals(240, pageEnterSpec.durationMillis)
        assertEquals(KlickMotion.SnappyBrakeEasing, pageEnterSpec.easing)
    }

    @Test
    fun surfaceAndCanvasKeepOnSurfaceDuringThemeTransition() {
        val light = klickLightColors()
        val dark = klickDarkColors()
        assertEquals(light.onSurface, light.contentColorFor(light.surface))
        assertEquals(light.onSurface, light.contentColorFor(light.canvas))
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
    }
}
