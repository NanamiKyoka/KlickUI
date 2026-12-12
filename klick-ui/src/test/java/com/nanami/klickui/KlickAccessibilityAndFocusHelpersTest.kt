package com.nanami.klickui

import com.nanami.klickui.components.controls.formatKlickSliderPercent
import com.nanami.klickui.components.controls.resolveKlickDateCellStateDescription
import com.nanami.klickui.components.controls.resolveKlickWheelKeyIndex
import com.nanami.klickui.components.controls.snapKlickSliderValue
import com.nanami.klickui.components.controls.stepKlickSliderValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KlickAccessibilityAndFocusHelpersTest {
    @Test
    fun sliderSnapStepAndPercentHandleContinuousSteppedAndCustomRanges() {
        assertEquals(0.5f, snapKlickSliderValue(0.48f, 0f..1f, steps = 3), 1e-4f)
        assertEquals(10f, snapKlickSliderValue(-0.2f, 10f..50f, steps = 0), 1e-4f)
        assertEquals(50f, snapKlickSliderValue(1.5f, 10f..50f, steps = 0), 1e-4f)

        assertEquals(35f, stepKlickSliderValue(30f, 10f..110f, steps = 0, stepDelta = 1), 1e-4f)
        assertEquals(20f, stepKlickSliderValue(30f, 10f..110f, steps = 0, stepDelta = -2), 1e-4f)
        assertEquals(50f, stepKlickSliderValue(25f, 0f..100f, steps = 3, stepDelta = 1), 1e-4f)
        assertEquals(0f, stepKlickSliderValue(0f, 0f..100f, steps = 3, stepDelta = -1), 1e-4f)

        assertEquals(0, formatKlickSliderPercent(5f, 10f..50f))
        assertEquals(50, formatKlickSliderPercent(30f, 10f..50f))
        assertEquals(100, formatKlickSliderPercent(80f, 10f..50f))
        assertEquals(0, formatKlickSliderPercent(10f, 10f..10f))
    }

    @Test
    fun wheelKeyIndexClampsBoundsAndReturnsNullAtEdge() {
        assertNull(resolveKlickWheelKeyIndex(currentIndex = 0, itemCount = 0, delta = 1))
        assertNull(resolveKlickWheelKeyIndex(currentIndex = 0, itemCount = 5, delta = -1))
        assertNull(resolveKlickWheelKeyIndex(currentIndex = 4, itemCount = 5, delta = 1))

        assertEquals(1, resolveKlickWheelKeyIndex(currentIndex = 0, itemCount = 5, delta = 1))
        assertEquals(4, resolveKlickWheelKeyIndex(currentIndex = 2, itemCount = 5, delta = 10))
        assertEquals(0, resolveKlickWheelKeyIndex(currentIndex = 2, itemCount = 5, delta = -5))
    }

    @Test
    fun dateCellStateDescriptionFormatsTodaySelectionAndRangeStates() {
        fun resolve(
            isToday: Boolean = false,
            isSelected: Boolean = false,
            isRangeStart: Boolean = false,
            isRangeEnd: Boolean = false,
            isInRange: Boolean = false,
        ): String? = resolveKlickDateCellStateDescription(
            isToday = isToday,
            isSelected = isSelected,
            isRangeStart = isRangeStart,
            isRangeEnd = isRangeEnd,
            isInRange = isInRange,
            todayLabel = "Today",
            selectedLabel = "Selected",
            rangeStartLabel = "Range start",
            rangeEndLabel = "Range end",
            inRangeLabel = "In range",
        )

        assertNull(resolve())
        assertEquals("Today", resolve(isToday = true))
        assertEquals("Selected", resolve(isSelected = true))
        assertEquals("Today, Selected", resolve(isToday = true, isSelected = true))
        assertEquals("Range start", resolve(isSelected = true, isRangeStart = true))
        assertEquals("Range end", resolve(isSelected = true, isRangeEnd = true))
        assertEquals("Selected", resolve(isSelected = true, isRangeStart = true, isRangeEnd = true))
        assertEquals("In range", resolve(isInRange = true))
        assertEquals("Today, In range", resolve(isToday = true, isInRange = true))
    }
}
