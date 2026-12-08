package com.nanami.klickui

import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.composite.KlickSelectedFile
import com.nanami.klickui.components.composite.resolveKlickDropdownPopupOffsetX
import com.nanami.klickui.components.composite.resolveKlickDropdownWidthSpec
import com.nanami.klickui.components.composite.resolveStepperValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickCompositeTest {
    @Test
    fun stepperValueClampsToBoundsAndAppliesStep() {
        assertEquals(85, resolveStepperValue(value = 80, delta = 5, range = 10..100))
        assertEquals(100, resolveStepperValue(value = 98, delta = 5, range = 10..100))
        assertEquals(10, resolveStepperValue(value = 12, delta = -5, range = 10..100))
        assertEquals(42, resolveStepperValue(value = 42, delta = 5, range = IntRange.EMPTY))
    }

    @Test
    fun selectedFileHoldsMetadata() {
        val file = KlickSelectedFile(
            name = "klick_theme.json",
            sizeLabel = "24 KB",
            typeTag = "JSON",
        )
        assertEquals("klick_theme.json", file.name)
        assertEquals("24 KB", file.sizeLabel)
        assertEquals("JSON", file.typeTag)
    }

    @Test
    fun dropdownWidthSpecMatchesWideTriggerInStandardModeAndAdaptsInCompactMode() {
        val wideStandard = resolveKlickDropdownWidthSpec(
            compact = false,
            triggerWidth = 420.dp,
            availableWidth = 600.dp,
        )
        assertTrue(wideStandard.matchTriggerExactly)
        assertEquals(420.dp, wideStandard.minWidth)
        assertEquals(420.dp, wideStandard.maxWidth)

        val clampedStandard = resolveKlickDropdownWidthSpec(
            compact = false,
            triggerWidth = 500.dp,
            availableWidth = 380.dp,
        )
        assertTrue(clampedStandard.matchTriggerExactly)
        assertEquals(380.dp, clampedStandard.minWidth)
        assertEquals(380.dp, clampedStandard.maxWidth)

        val narrowCompact = resolveKlickDropdownWidthSpec(
            compact = true,
            triggerWidth = 64.dp,
            availableWidth = 360.dp,
        )
        assertFalse(narrowCompact.matchTriggerExactly)
        assertEquals(96.dp, narrowCompact.minWidth)
        assertEquals(360.dp, narrowCompact.maxWidth)

        val wideCompact = resolveKlickDropdownWidthSpec(
            compact = true,
            triggerWidth = 140.dp,
            availableWidth = 360.dp,
        )
        assertFalse(wideCompact.matchTriggerExactly)
        assertEquals(140.dp, wideCompact.minWidth)
        assertEquals(360.dp, wideCompact.maxWidth)
    }

    @Test
    fun dropdownPopupOffsetXCompensatesShadowPaddingInRtl() {
        assertEquals(0, resolveKlickDropdownPopupOffsetX(LayoutDirection.Ltr, 8))
        assertEquals(0, resolveKlickDropdownPopupOffsetX(LayoutDirection.Ltr, 0))
        assertEquals(0, resolveKlickDropdownPopupOffsetX(LayoutDirection.Ltr, -4))

        assertEquals(-8, resolveKlickDropdownPopupOffsetX(LayoutDirection.Rtl, 8))
        assertEquals(0, resolveKlickDropdownPopupOffsetX(LayoutDirection.Rtl, 0))
        assertEquals(0, resolveKlickDropdownPopupOffsetX(LayoutDirection.Rtl, -4))

        val anchorRight = 400
        val menuWidth = 220
        val shadowPx = 8
        val offsetX = resolveKlickDropdownPopupOffsetX(LayoutDirection.Rtl, shadowPx)
        val popupLeftInRtl = anchorRight - (menuWidth + shadowPx) + (-offsetX)
        val cardRightEdge = popupLeftInRtl + menuWidth
        assertEquals(anchorRight, cardRightEdge)
    }
}
