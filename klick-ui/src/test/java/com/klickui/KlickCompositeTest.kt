package com.klickui

import com.klickui.components.composite.KlickSelectedFile
import com.klickui.components.composite.resolveStepperValue
import org.junit.Assert.assertEquals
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
}
