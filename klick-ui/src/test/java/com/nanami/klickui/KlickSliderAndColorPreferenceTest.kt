package com.nanami.klickui

import androidx.compose.ui.graphics.Color
import com.nanami.klickui.components.preferences.resolveKlickColorPreferenceDisplayColor
import com.nanami.klickui.components.preferences.resolveKlickColorPreferenceSummary
import com.nanami.klickui.components.preferences.resolveKlickSliderPreferenceValue
import com.nanami.klickui.components.preferences.shouldAnnounceKlickColorSwatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickSliderAndColorPreferenceTest {

    @Test
    fun sliderPreferenceValueClampsOutOfRangeNonFiniteAndReversedRanges() {
        assertEquals(0.5f, resolveKlickSliderPreferenceValue(0.5f, 0f..1f), 0.0001f)
        assertEquals(0f, resolveKlickSliderPreferenceValue(-0.3f, 0f..1f), 0.0001f)
        assertEquals(1f, resolveKlickSliderPreferenceValue(1.8f, 0f..1f), 0.0001f)
        assertEquals(10f, resolveKlickSliderPreferenceValue(Float.NaN, 10f..20f), 0.0001f)
        assertEquals(10f, resolveKlickSliderPreferenceValue(Float.POSITIVE_INFINITY, 10f..20f), 0.0001f)
        assertEquals(15f, resolveKlickSliderPreferenceValue(15f, 20f..10f), 0.0001f)
    }

    @Test
    fun colorPreferenceDisplayAndSummaryNormalizeAlphaAndFallbackCleanly() {
        val translucent = Color(0x803A86FF)

        val opaque = resolveKlickColorPreferenceDisplayColor(translucent, showAlpha = false)
        assertEquals(1f, opaque.alpha, 0.001f)
        assertEquals("#3A86FF", resolveKlickColorPreferenceSummary(translucent, showAlpha = false))

        val preserved = resolveKlickColorPreferenceDisplayColor(translucent, showAlpha = true)
        assertEquals(translucent.alpha, preserved.alpha, 0.001f)
        assertEquals("#803A86FF", resolveKlickColorPreferenceSummary(translucent, showAlpha = true))

        // Custom formatter used when non-blank, falls back to hex when blank
        assertEquals(
            "Cobalt Blue",
            resolveKlickColorPreferenceSummary(translucent, showAlpha = false) { "Cobalt Blue" },
        )
        assertEquals(
            "#3A86FF",
            resolveKlickColorPreferenceSummary(translucent, showAlpha = false) { "   " },
        )

        // Swatch omits redundant TalkBack description when summary already contains the hex value
        assertFalse(shouldAnnounceKlickColorSwatch(summary = "#3A86FF", hexColor = "#3A86FF"))
        assertFalse(shouldAnnounceKlickColorSwatch(summary = "Brand (#3a86ff)", hexColor = "#3A86FF"))
        assertTrue(shouldAnnounceKlickColorSwatch(summary = "Cobalt Blue", hexColor = "#3A86FF"))
    }
}
