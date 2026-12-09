package com.nanami.klickui

import com.nanami.klickui.components.display.formatKlickBadgeCount
import com.nanami.klickui.components.display.resolveKlickProgress
import com.nanami.klickui.components.display.resolveKlickProgressSegments
import org.junit.Assert.assertEquals
import org.junit.Test

class KlickProgressAndBadgeTest {
    @Test
    fun progressValueClampsAndHandlesNaN() {
        assertEquals(0f, resolveKlickProgress(-0.3f), 1e-5f)
        assertEquals(0f, resolveKlickProgress(Float.NaN), 1e-5f)
        assertEquals(0.45f, resolveKlickProgress(0.45f), 1e-5f)
        assertEquals(1f, resolveKlickProgress(1.8f), 1e-5f)
    }

    @Test
    fun progressSegmentsCoerceToNonNegative() {
        assertEquals(0, resolveKlickProgressSegments(-4))
        assertEquals(0, resolveKlickProgressSegments(0))
        assertEquals(4, resolveKlickProgressSegments(4))
    }

    @Test
    fun badgeCountFormatsZeroNormalBoundaryAndOverflow() {
        assertEquals("0", formatKlickBadgeCount(-5))
        assertEquals("0", formatKlickBadgeCount(0))
        assertEquals("7", formatKlickBadgeCount(7))
        assertEquals("99", formatKlickBadgeCount(99))
        assertEquals("99+", formatKlickBadgeCount(100))
        assertEquals("9+", formatKlickBadgeCount(15, maxCount = 9))
    }
}
