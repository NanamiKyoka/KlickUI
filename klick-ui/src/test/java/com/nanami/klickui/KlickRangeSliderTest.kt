package com.nanami.klickui

import com.nanami.klickui.components.controls.resolveKlickRangeValues
import com.nanami.klickui.components.controls.selectKlickRangeThumb
import com.nanami.klickui.components.controls.snapKlickRangeThumb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickRangeSliderTest {
    @Test
    fun resolveRangeValuesClampsOrdersAndSnaps() {
        val clamped = resolveKlickRangeValues(
            range = -10f..140f,
            valueRange = 0f..100f,
        )
        assertEquals(0f, clamped.start, 1e-4f)
        assertEquals(100f, clamped.endInclusive, 1e-4f)

        val reversedAndStepped = resolveKlickRangeValues(
            range = 73f..27f,
            valueRange = 0f..100f,
            steps = 3,
        )
        assertEquals(25f, reversedAndStepped.start, 1e-4f)
        assertEquals(75f, reversedAndStepped.endInclusive, 1e-4f)
    }

    @Test
    fun selectThumbPrefersClosestAndHandlesOverlappedTieBreak() {
        assertTrue(selectKlickRangeThumb(touchFraction = 0.2f, startFraction = 0.25f, endFraction = 0.75f))
        assertFalse(selectKlickRangeThumb(touchFraction = 0.8f, startFraction = 0.25f, endFraction = 0.75f))
        assertTrue(selectKlickRangeThumb(touchFraction = 0.4f, startFraction = 0.5f, endFraction = 0.5f))
        assertFalse(selectKlickRangeThumb(touchFraction = 0.6f, startFraction = 0.5f, endFraction = 0.5f))
    }

    @Test
    fun snapThumbPreventsCrossingOppositeThumbAndSnapsSteps() {
        val current = 25f..75f
        val movedStartBeyondEnd = snapKlickRangeThumb(
            rawFraction = 0.9f,
            currentRange = current,
            valueRange = 0f..100f,
            steps = 3,
            dragStartThumb = true,
        )
        assertEquals(75f, movedStartBeyondEnd.start, 1e-4f)
        assertEquals(75f, movedStartBeyondEnd.endInclusive, 1e-4f)

        val movedEndBeforeStart = snapKlickRangeThumb(
            rawFraction = 0.1f,
            currentRange = current,
            valueRange = 0f..100f,
            steps = 3,
            dragStartThumb = false,
        )
        assertEquals(25f, movedEndBeforeStart.start, 1e-4f)
        assertEquals(25f, movedEndBeforeStart.endInclusive, 1e-4f)

        val movedStartValid = snapKlickRangeThumb(
            rawFraction = 0.52f,
            currentRange = current,
            valueRange = 0f..100f,
            steps = 3,
            dragStartThumb = true,
        )
        assertEquals(50f, movedStartValid.start, 1e-4f)
        assertEquals(75f, movedStartValid.endInclusive, 1e-4f)
    }
}
