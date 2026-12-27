package com.nanami.klickui

import com.nanami.klickui.components.controls.resolveKlickMultiSegmentedSelection
import com.nanami.klickui.components.controls.resolveKlickVerticalSliderFraction
import com.nanami.klickui.components.controls.toggleKlickSegmentedOption
import com.nanami.klickui.components.preferences.resolveKlickThemePaletteLabel
import org.junit.Assert.assertEquals
import org.junit.Test

class KlickBatchThreeControlsAndLocalizationTest {
    @Test
    fun verticalSliderFractionMapsBottomToZeroAndTopToOneWithClamping() {
        assertEquals(1f, resolveKlickVerticalSliderFraction(positionY = 10f, totalHeight = 220f, thumbHalfPx = 10f), 1e-4f)
        assertEquals(0f, resolveKlickVerticalSliderFraction(positionY = 210f, totalHeight = 220f, thumbHalfPx = 10f), 1e-4f)
        assertEquals(0.5f, resolveKlickVerticalSliderFraction(positionY = 110f, totalHeight = 220f, thumbHalfPx = 10f), 1e-4f)
        assertEquals(1f, resolveKlickVerticalSliderFraction(positionY = -40f, totalHeight = 220f, thumbHalfPx = 10f), 1e-4f)
        assertEquals(0f, resolveKlickVerticalSliderFraction(positionY = 300f, totalHeight = 220f, thumbHalfPx = 10f), 1e-4f)
        assertEquals(0f, resolveKlickVerticalSliderFraction(positionY = Float.NaN, totalHeight = 220f, thumbHalfPx = 10f), 1e-4f)
    }

    @Test
    fun multiSegmentedControlHelpersToggleAndFilterSelectionInOptionOrder() {
        val options = listOf("JPG", "PNG", "WebP")
        val resolved = resolveKlickMultiSegmentedSelection(
            options = options,
            selectedOptions = setOf("WebP", "AVIF", "JPG"),
        )
        assertEquals(listOf("JPG", "WebP"), resolved.toList())

        val added = toggleKlickSegmentedOption(resolved, "PNG")
        assertEquals(setOf("JPG", "PNG", "WebP"), added)

        val removed = toggleKlickSegmentedOption(added, "JPG")
        assertEquals(setOf("PNG", "WebP"), removed)
    }

    @Test
    fun themePaletteLabelPrefersLocalizedResourceAndFallsBackCleanly() {
        assertEquals("电光黄", resolveKlickThemePaletteLabel("Electric Yellow", "电光黄"))
        assertEquals("Electric Yellow", resolveKlickThemePaletteLabel("Electric Yellow", null))
        assertEquals("Electric Yellow", resolveKlickThemePaletteLabel("Electric Yellow", "   "))
    }
}
