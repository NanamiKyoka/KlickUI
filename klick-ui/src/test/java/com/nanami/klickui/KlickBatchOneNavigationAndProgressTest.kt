package com.nanami.klickui

import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.display.KlickBadgeTone
import com.nanami.klickui.components.display.resolveKlickCircularProgressSweepAngle
import com.nanami.klickui.components.navigation.KlickNavBadge
import com.nanami.klickui.components.navigation.calculateKlickScrollableTabTargetScroll
import com.nanami.klickui.components.navigation.resolveKlickNavBadgeEndReserve
import com.nanami.klickui.components.navigation.resolveKlickNavBadgeSpec
import com.nanami.klickui.components.navigation.resolveKlickScrollableTabBadgeCount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickBatchOneNavigationAndProgressTest {
    @Test
    fun navBadgeSpecHandlesNoneDotAndCountVisibilityBoundaries() {
        val none = resolveKlickNavBadgeSpec(KlickNavBadge.None)
        assertFalse(none.visible)
        assertNull(none.count)
        assertEquals(0.dp, resolveKlickNavBadgeEndReserve(none))

        val dot = resolveKlickNavBadgeSpec(KlickNavBadge.Dot(tone = KlickBadgeTone.Primary))
        assertTrue(dot.visible)
        assertNull(dot.count)
        assertEquals(KlickBadgeTone.Primary, dot.tone)
        assertEquals(4.dp, resolveKlickNavBadgeEndReserve(dot))

        val zeroCount = resolveKlickNavBadgeSpec(KlickNavBadge.Count(count = 0))
        assertFalse(zeroCount.visible)
        assertNull(zeroCount.count)
        assertEquals(0.dp, resolveKlickNavBadgeEndReserve(zeroCount))

        val negativeCount = resolveKlickNavBadgeSpec(KlickNavBadge.Count(count = -5))
        assertFalse(negativeCount.visible)
        assertNull(negativeCount.count)

        val singleDigit = resolveKlickNavBadgeSpec(KlickNavBadge.Count(count = 7))
        assertTrue(singleDigit.visible)
        assertEquals(7, singleDigit.count)
        assertEquals(10.dp, resolveKlickNavBadgeEndReserve(singleDigit))

        val doubleDigit = resolveKlickNavBadgeSpec(KlickNavBadge.Count(count = 42, maxCount = 99))
        assertTrue(doubleDigit.visible)
        assertEquals(42, doubleDigit.count)
        assertEquals(13.dp, resolveKlickNavBadgeEndReserve(doubleDigit))

        val overflow = resolveKlickNavBadgeSpec(KlickNavBadge.Count(count = 150, maxCount = 99))
        assertTrue(overflow.visible)
        assertEquals(150, overflow.count)
        assertEquals(17.dp, resolveKlickNavBadgeEndReserve(overflow))

        val coercedMax = resolveKlickNavBadgeSpec(KlickNavBadge.Count(count = 3, maxCount = 0))
        assertEquals(1, coercedMax.maxCount)
    }

    @Test
    fun scrollableTabTargetScrollCentersSelectedTabInLtrAndRtl() {
        assertEquals(
            0,
            calculateKlickScrollableTabTargetScroll(
                tabStartPx = 0f,
                tabWidthPx = 100f,
                viewportWidthPx = 400,
                maxScrollPx = 600,
                contentWidthPx = 1000,
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            350,
            calculateKlickScrollableTabTargetScroll(
                tabStartPx = 500f,
                tabWidthPx = 100f,
                viewportWidthPx = 400,
                maxScrollPx = 600,
                contentWidthPx = 1000,
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            600,
            calculateKlickScrollableTabTargetScroll(
                tabStartPx = 900f,
                tabWidthPx = 100f,
                viewportWidthPx = 400,
                maxScrollPx = 600,
                contentWidthPx = 1000,
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            0,
            calculateKlickScrollableTabTargetScroll(
                tabStartPx = 900f,
                tabWidthPx = 100f,
                viewportWidthPx = 400,
                maxScrollPx = 600,
                contentWidthPx = 1000,
                layoutDirection = LayoutDirection.Rtl,
            ),
        )
        assertEquals(
            600,
            calculateKlickScrollableTabTargetScroll(
                tabStartPx = 0f,
                tabWidthPx = 100f,
                viewportWidthPx = 400,
                maxScrollPx = 600,
                contentWidthPx = 1000,
                layoutDirection = LayoutDirection.Rtl,
            ),
        )
        assertEquals(
            250,
            calculateKlickScrollableTabTargetScroll(
                tabStartPx = 500f,
                tabWidthPx = 100f,
                viewportWidthPx = 400,
                maxScrollPx = 600,
                contentWidthPx = 1000,
                layoutDirection = LayoutDirection.Rtl,
            ),
        )
        assertEquals(
            0,
            calculateKlickScrollableTabTargetScroll(
                tabStartPx = 200f,
                tabWidthPx = 100f,
                viewportWidthPx = 400,
                maxScrollPx = 0,
            ),
        )
    }

    @Test
    fun scrollableTabBadgeCountFiltersNullAndNonPositiveValues() {
        val counts = listOf(12, 0, -3, null, 99)
        assertEquals(12, resolveKlickScrollableTabBadgeCount(counts, 0))
        assertNull(resolveKlickScrollableTabBadgeCount(counts, 1))
        assertNull(resolveKlickScrollableTabBadgeCount(counts, 2))
        assertNull(resolveKlickScrollableTabBadgeCount(counts, 3))
        assertEquals(99, resolveKlickScrollableTabBadgeCount(counts, 4))
        assertNull(resolveKlickScrollableTabBadgeCount(counts, 5))
    }

    @Test
    fun circularProgressSweepAngleClampsRangeAndHandlesNaN() {
        assertEquals(0f, resolveKlickCircularProgressSweepAngle(-0.5f), 1e-4f)
        assertEquals(0f, resolveKlickCircularProgressSweepAngle(Float.NaN), 1e-4f)
        assertEquals(0f, resolveKlickCircularProgressSweepAngle(0f), 1e-4f)
        assertEquals(90f, resolveKlickCircularProgressSweepAngle(0.25f), 1e-4f)
        assertEquals(180f, resolveKlickCircularProgressSweepAngle(0.5f), 1e-4f)
        assertEquals(360f, resolveKlickCircularProgressSweepAngle(1f), 1e-4f)
        assertEquals(360f, resolveKlickCircularProgressSweepAngle(1.6f), 1e-4f)
    }
}
