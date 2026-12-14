package com.nanami.klickui

import androidx.compose.ui.graphics.Color
import com.nanami.klickui.components.controls.KlickHsvColor
import com.nanami.klickui.components.controls.clampKlickHsv
import com.nanami.klickui.components.controls.colorToHsv
import com.nanami.klickui.components.controls.colorsMatchQuantized
import com.nanami.klickui.components.controls.formatKlickHexColor
import com.nanami.klickui.components.controls.hsvToColor
import com.nanami.klickui.components.controls.klickColorContrastForeground
import com.nanami.klickui.components.controls.parseKlickHexColor
import com.nanami.klickui.components.controls.resolveKlickColorWithAlpha
import com.nanami.klickui.components.controls.sanitizeKlickHexInput
import com.nanami.klickui.components.controls.syncKlickHsvFromColor
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickColorPickerTest {
    @Test
    fun hsvAndRgbRoundTripPreservesColorsWithinPrecision() {
        val samples = listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFFFFFF),
            Color(0xFF000000),
            Color(0xFF808080),
            Color(0xFFFFE14D),
            Color(0xFF3A86FF),
            Color(0xFF2EC4B6),
            Color(0xFF9B5DE5),
            Color(0xFF7F3D19),
            Color(0x80EC4899),
        )

        for (expected in samples) {
            val hsv = colorToHsv(expected)
            val roundTrip = hsv.toColor()
            assertEquals(expected.red, roundTrip.red, 0.004f)
            assertEquals(expected.green, roundTrip.green, 0.004f)
            assertEquals(expected.blue, roundTrip.blue, 0.004f)
            assertEquals(expected.alpha, roundTrip.alpha, 0.004f)
            assertTrue(colorsMatchQuantized(expected, roundTrip, includeAlpha = true))
        }

        val hueZero = hsvToColor(0f, 1f, 1f)
        val hueMax = hsvToColor(360f, 1f, 1f)
        assertEquals(hueZero.red, hueMax.red, 0.0001f)
        assertEquals(hueZero.green, hueMax.green, 0.0001f)
        assertEquals(hueZero.blue, hueMax.blue, 0.0001f)
    }

    @Test
    fun hsvClampingGuardsOutOfRangeAndNonFiniteInputs() {
        val negativeClamped = clampKlickHsv(-45f, -0.5f, -1f, -0.2f)
        assertEquals(0f, negativeClamped.hue, 0.0001f)
        assertEquals(0f, negativeClamped.saturation, 0.0001f)
        assertEquals(0f, negativeClamped.value, 0.0001f)
        assertEquals(0f, negativeClamped.alpha, 0.0001f)

        val highClamped = clampKlickHsv(420f, 1.8f, 2.5f, 1.4f)
        assertEquals(360f, highClamped.hue, 0.0001f)
        assertEquals(1f, highClamped.saturation, 0.0001f)
        assertEquals(1f, highClamped.value, 0.0001f)
        assertEquals(1f, highClamped.alpha, 0.0001f)

        val nonFiniteClamped = clampKlickHsv(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NaN)
        assertEquals(0f, nonFiniteClamped.hue, 0.0001f)
        assertEquals(0f, nonFiniteClamped.saturation, 0.0001f)
        assertEquals(0f, nonFiniteClamped.value, 0.0001f)
        assertEquals(1f, nonFiniteClamped.alpha, 0.0001f)

        val color = hsvToColor(400f, 2f, 2f, -1f)
        assertTrue(color.red in 0f..1f)
        assertTrue(color.green in 0f..1f)
        assertTrue(color.blue in 0f..1f)
        assertEquals(0f, color.alpha, 0.0001f)
    }

    @Test
    fun hexParsingAndFormattingSupportsSixAndEightDigitsAndRejectsInvalid() {
        val withHash = parseKlickHexColor("#FFE14D")
        assertNotNull(withHash)
        assertEquals("#FFE14D", formatKlickHexColor(withHash!!, includeAlpha = false))
        assertEquals("#FFFFE14D", formatKlickHexColor(withHash, includeAlpha = true))

        val withoutHash = parseKlickHexColor("  3a86ff  ")
        assertNotNull(withoutHash)
        assertEquals("#3A86FF", formatKlickHexColor(withoutHash!!, includeAlpha = false))

        val withAlphaHash = parseKlickHexColor("#80FF6B6B", allowAlpha = true)
        assertNotNull(withAlphaHash)
        assertEquals("#80FF6B6B", formatKlickHexColor(withAlphaHash!!, includeAlpha = true))
        assertTrue(abs(withAlphaHash.alpha - (128f / 255f)) < 0.002f)

        val withAlphaNoHash = parseKlickHexColor("4010b981", allowAlpha = true)
        assertNotNull(withAlphaNoHash)
        assertEquals("#4010B981", formatKlickHexColor(withAlphaNoHash!!, includeAlpha = true))

        val invalidInputs = listOf(
            "",
            "#",
            "#FFF",
            "#12345",
            "#1234567",
            "#123456789",
            "#GGGGGG",
            "#12ZZ34",
            "hello",
        )
        for (invalid in invalidInputs) {
            assertNull("Expected null for '$invalid'", parseKlickHexColor(invalid, allowAlpha = true))
        }
    }

    @Test
    fun alphaToggleControlsHexParsingSanitizingAndColorResolution() {
        val translucent = Color(0x803A86FF)

        assertNull(parseKlickHexColor("#803A86FF", allowAlpha = false))
        assertNotNull(parseKlickHexColor("#3A86FF", allowAlpha = false))
        assertNotNull(parseKlickHexColor("#803A86FF", allowAlpha = true))

        val resolvedNoAlpha = resolveKlickColorWithAlpha(translucent, showAlpha = false)
        assertEquals(1f, resolvedNoAlpha.alpha, 0.0001f)
        assertEquals("#3A86FF", formatKlickHexColor(resolvedNoAlpha, includeAlpha = false))

        val resolvedWithAlpha = resolveKlickColorWithAlpha(translucent, showAlpha = true)
        assertEquals(translucent.alpha, resolvedWithAlpha.alpha, 0.0001f)
        assertEquals("#803A86FF", formatKlickHexColor(resolvedWithAlpha, includeAlpha = true))

        assertEquals("#803A86", sanitizeKlickHexInput("#803a86ff", allowAlpha = false))
        assertEquals("#803A86FF", sanitizeKlickHexInput("#803a86ff", allowAlpha = true))
        assertEquals("3A86FF", sanitizeKlickHexInput("3a-86g!ff12", allowAlpha = false))

        val existingHsv = KlickHsvColor(hue = 215f, saturation = 0.7f, value = 0.9f, alpha = 0.5f)
        val syncedWhiteNoAlpha = syncKlickHsvFromColor(existingHsv, Color(0x80FFFFFF), showAlpha = false)
        assertEquals(215f, syncedWhiteNoAlpha.hue, 0.001f)
        assertEquals(0f, syncedWhiteNoAlpha.saturation, 0.001f)
        assertEquals(1f, syncedWhiteNoAlpha.value, 0.001f)
        assertEquals(1f, syncedWhiteNoAlpha.alpha, 0.001f)

        assertFalse(colorsMatchQuantized(Color(0x803A86FF), Color(0xFF3A86FF), includeAlpha = true))
        assertTrue(colorsMatchQuantized(Color(0x803A86FF), Color(0xFF3A86FF), includeAlpha = false))
    }

    @Test
    fun contrastForegroundAdaptsToOpaqueAndTranslucentSwatches() {
        val darkInk = Color(0xFF141414)
        val lightInk = Color.White

        assertEquals(
            darkInk,
            klickColorContrastForeground(
                color = Color(0xFFFFE14D),
                backdrop = Color.White,
                darkCandidate = darkInk,
                lightCandidate = lightInk,
            ),
        )
        assertEquals(
            lightInk,
            klickColorContrastForeground(
                color = Color(0xFF141414),
                backdrop = Color.White,
                darkCandidate = darkInk,
                lightCandidate = lightInk,
            ),
        )
        assertEquals(
            darkInk,
            klickColorContrastForeground(
                color = Color(0x0D000000),
                backdrop = Color.White,
                darkCandidate = darkInk,
                lightCandidate = lightInk,
            ),
        )
    }
}
