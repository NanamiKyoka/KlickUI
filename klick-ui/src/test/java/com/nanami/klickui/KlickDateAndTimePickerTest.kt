package com.nanami.klickui

import com.nanami.klickui.components.controls.KlickDate
import com.nanami.klickui.components.controls.KlickDateRange
import com.nanami.klickui.components.controls.KlickDayOfWeek
import com.nanami.klickui.components.controls.KlickDayPeriod
import com.nanami.klickui.components.controls.KlickTime
import com.nanami.klickui.components.controls.KlickYearMonth
import com.nanami.klickui.components.controls.alignKlickMinuteToStep
import com.nanami.klickui.components.controls.buildKlickCalendarMonthGrid
import com.nanami.klickui.components.controls.buildKlickMinuteOptions
import com.nanami.klickui.components.controls.canNavigateKlickMonth
import com.nanami.klickui.components.controls.formatKlickTimeDisplay
import com.nanami.klickui.components.controls.isKlickLeapYear
import com.nanami.klickui.components.controls.klickDaysInMonth
import com.nanami.klickui.components.controls.normalizeKlickDateRange
import com.nanami.klickui.components.controls.resolveKlickDateRangeSelection
import com.nanami.klickui.components.controls.resolveKlickMinuteStep
import com.nanami.klickui.components.controls.toKlick12HourParts
import com.nanami.klickui.components.controls.toKlick24Hour
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickDateAndTimePickerTest {
    @Test
    fun leapYearAndDaysInMonthHandleRegularCenturyAndQuadricentennialYears() {
        assertTrue(isKlickLeapYear(2024))
        assertFalse(isKlickLeapYear(2025))
        assertFalse(isKlickLeapYear(1900))
        assertTrue(isKlickLeapYear(2000))

        assertEquals(29, klickDaysInMonth(2024, 2))
        assertEquals(28, klickDaysInMonth(2025, 2))
        assertEquals(28, klickDaysInMonth(1900, 2))
        assertEquals(29, klickDaysInMonth(2000, 2))
        assertEquals(31, klickDaysInMonth(2026, 12))
        assertEquals(30, klickDaysInMonth(2026, 4))

        val invalidResult = runCatching { KlickDate(2025, 2, 29) }
        assertTrue(invalidResult.isFailure)
    }

    @Test
    fun yearMonthCrossYearNavigationWorksForwardAndBackward() {
        val dec2025 = KlickYearMonth(2025, 12)
        assertEquals(KlickYearMonth(2026, 1), dec2025.plusMonths(1))
        assertEquals(KlickYearMonth(2027, 2), dec2025.plusMonths(14))

        val jan2026 = KlickYearMonth(2026, 1)
        assertEquals(KlickYearMonth(2025, 12), jan2026.minusMonths(1))
        assertEquals(KlickYearMonth(2024, 11), jan2026.minusMonths(14))
    }

    @Test
    fun calendarGridBuilds42CellsForLeapAndCommonFebruaryAndDifferentFirstDayOfWeek() {
        val feb2024Monday = buildKlickCalendarMonthGrid(
            yearMonth = KlickYearMonth(2024, 2),
            firstDayOfWeek = KlickDayOfWeek.Monday,
            today = KlickDate(2024, 2, 15),
        )
        assertEquals(42, feb2024Monday.size)
        assertEquals(KlickDate(2024, 1, 29), feb2024Monday.first().date)
        assertFalse(feb2024Monday.first().isCurrentMonth)
        assertEquals(3, feb2024Monday.takeWhile { !it.isCurrentMonth }.size)
        assertEquals(29, feb2024Monday.count { it.isCurrentMonth })
        assertEquals(KlickDate(2024, 3, 10), feb2024Monday.last().date)

        val feb2024Sunday = buildKlickCalendarMonthGrid(
            yearMonth = KlickYearMonth(2024, 2),
            firstDayOfWeek = KlickDayOfWeek.Sunday,
            today = KlickDate(2024, 2, 15),
        )
        assertEquals(42, feb2024Sunday.size)
        assertEquals(KlickDate(2024, 1, 28), feb2024Sunday.first().date)
        assertEquals(4, feb2024Sunday.takeWhile { !it.isCurrentMonth }.size)
        assertEquals(KlickDate(2024, 3, 9), feb2024Sunday.last().date)

        val feb2025Monday = buildKlickCalendarMonthGrid(
            yearMonth = KlickYearMonth(2025, 2),
            firstDayOfWeek = KlickDayOfWeek.Monday,
            today = KlickDate(2025, 2, 10),
        )
        assertEquals(42, feb2025Monday.size)
        assertEquals(5, feb2025Monday.takeWhile { !it.isCurrentMonth }.size)
        assertEquals(28, feb2025Monday.count { it.isCurrentMonth })
        assertEquals(KlickDate(2025, 3, 9), feb2025Monday.last().date)

        val jan2026 = buildKlickCalendarMonthGrid(
            yearMonth = KlickYearMonth(2026, 1),
            firstDayOfWeek = KlickDayOfWeek.Monday,
            today = KlickDate(2026, 1, 1),
        )
        assertEquals(KlickDate(2025, 12, 29), jan2026.first().date)
        assertEquals(KlickDate(2025, 12, 31), jan2026[2].date)
        assertEquals(KlickDate(2026, 1, 1), jan2026[3].date)
        assertTrue(jan2026[3].isToday)

        val dec2026 = buildKlickCalendarMonthGrid(
            yearMonth = KlickYearMonth(2026, 12),
            firstDayOfWeek = KlickDayOfWeek.Monday,
            today = KlickDate(2026, 12, 12),
        )
        assertEquals(KlickDate(2026, 11, 30), dec2026.first().date)
        assertEquals(KlickDate(2027, 1, 10), dec2026.last().date)
    }

    @Test
    fun calendarGridAppliesMinMaxDateConstraintsAndMonthNavigationBounds() {
        val minDate = KlickDate(2026, 12, 5)
        val maxDate = KlickDate(2026, 12, 20)
        val cells = buildKlickCalendarMonthGrid(
            yearMonth = KlickYearMonth(2026, 12),
            firstDayOfWeek = KlickDayOfWeek.Monday,
            today = KlickDate(2026, 12, 12),
            selectedDate = KlickDate(2026, 12, 10),
            minDate = minDate,
            maxDate = maxDate,
        )

        val day4 = cells.first { it.date == KlickDate(2026, 12, 4) }
        val day5 = cells.first { it.date == KlickDate(2026, 12, 5) }
        val day10 = cells.first { it.date == KlickDate(2026, 12, 10) }
        val day20 = cells.first { it.date == KlickDate(2026, 12, 20) }
        val day21 = cells.first { it.date == KlickDate(2026, 12, 21) }

        assertFalse(day4.isEnabled)
        assertTrue(day5.isEnabled)
        assertTrue(day10.isSelected)
        assertTrue(day20.isEnabled)
        assertFalse(day21.isEnabled)

        assertFalse(canNavigateKlickMonth(KlickYearMonth(2026, 11), minDate, maxDate))
        assertTrue(canNavigateKlickMonth(KlickYearMonth(2026, 12), minDate, maxDate))
        assertFalse(canNavigateKlickMonth(KlickYearMonth(2027, 1), minDate, maxDate))
    }

    @Test
    fun dateRangeSelectionHandlesResetSwapNormalizationAndGridFlags() {
        val d10 = KlickDate(2026, 12, 10)
        val d15 = KlickDate(2026, 12, 15)
        val d05 = KlickDate(2026, 12, 5)
        val d20 = KlickDate(2026, 12, 20)

        val firstClick = resolveKlickDateRangeSelection(null, null, d10)
        assertEquals(KlickDateRange(d10, null), firstClick)

        val secondClickForward = resolveKlickDateRangeSelection(d10, null, d15)
        assertEquals(KlickDateRange(d10, d15), secondClickForward)

        val resetBefore = resolveKlickDateRangeSelection(d10, null, d05, swapIfBeforeStart = false)
        assertEquals(KlickDateRange(d05, null), resetBefore)

        val swapBefore = resolveKlickDateRangeSelection(d10, null, d05, swapIfBeforeStart = true)
        assertEquals(KlickDateRange(d05, d10), swapBefore)

        val thirdClickRestarts = resolveKlickDateRangeSelection(d10, d15, d20)
        assertEquals(KlickDateRange(d20, null), thirdClickRestarts)

        val sameDayRange = resolveKlickDateRangeSelection(d10, null, d10)
        assertEquals(KlickDateRange(d10, d10), sameDayRange)

        assertEquals(KlickDateRange(d10, d15), normalizeKlickDateRange(d15, d10))
        assertEquals(KlickDateRange(d10, null), normalizeKlickDateRange(null, d10))
        assertEquals(KlickDateRange(null, null), normalizeKlickDateRange(null, null))

        val grid = buildKlickCalendarMonthGrid(
            yearMonth = KlickYearMonth(2026, 12),
            today = KlickDate(2026, 12, 12),
            rangeStart = d15,
            rangeEnd = d10,
        )
        val startCell = grid.first { it.date == d10 }
        val midCell = grid.first { it.date == KlickDate(2026, 12, 12) }
        val endCell = grid.first { it.date == d15 }

        assertTrue(startCell.isRangeStart)
        assertTrue(startCell.isSelected)
        assertFalse(startCell.isInRange)
        assertTrue(midCell.isInRange)
        assertTrue(midCell.isToday)
        assertFalse(midCell.isSelected)
        assertTrue(endCell.isRangeEnd)
        assertTrue(endCell.isSelected)
        assertFalse(endCell.isInRange)
    }

    @Test
    fun time12HourAnd24HourConversionsHandleMidnightNoonAndEndOfDay() {
        val midnight = toKlick12HourParts(0)
        assertEquals(12, midnight.displayHour)
        assertEquals(KlickDayPeriod.Am, midnight.period)
        assertEquals(0, toKlick24Hour(12, KlickDayPeriod.Am))

        val noon = toKlick12HourParts(12)
        assertEquals(12, noon.displayHour)
        assertEquals(KlickDayPeriod.Pm, noon.period)
        assertEquals(12, toKlick24Hour(12, KlickDayPeriod.Pm))

        val endOfDay = toKlick12HourParts(23)
        assertEquals(11, endOfDay.displayHour)
        assertEquals(KlickDayPeriod.Pm, endOfDay.period)
        assertEquals(23, toKlick24Hour(11, KlickDayPeriod.Pm))

        for (hour24 in 0..23) {
            val parts = toKlick12HourParts(hour24)
            assertTrue(parts.displayHour in 1..12)
            assertEquals(hour24, toKlick24Hour(parts.displayHour, parts.period))
        }

        assertEquals("00:05", formatKlickTimeDisplay(0, 5, is24Hour = true))
        assertEquals("12:05 AM", formatKlickTimeDisplay(0, 5, is24Hour = false))
        assertEquals("12:00 PM", formatKlickTimeDisplay(12, 0, is24Hour = false))
        assertEquals("11:59 PM", formatKlickTimeDisplay(23, 59, is24Hour = false))
        assertEquals("23:59", KlickTime(23, 59).format24Hour())
    }

    @Test
    fun minuteStepSequenceAndAlignmentHandleValidAndBoundarySteps() {
        assertEquals(60, buildKlickMinuteOptions(1).size)
        assertEquals(listOf(0, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55), buildKlickMinuteOptions(5))
        assertEquals(listOf(0, 15, 30, 45), buildKlickMinuteOptions(15))
        assertEquals(1, resolveKlickMinuteStep(0))
        assertEquals(1, resolveKlickMinuteStep(-5))
        assertEquals(30, resolveKlickMinuteStep(60))
        assertEquals(listOf(0, 30), buildKlickMinuteOptions(60))

        assertEquals(0, alignKlickMinuteToStep(-10, 15))
        assertEquals(0, alignKlickMinuteToStep(7, 15))
        assertEquals(15, alignKlickMinuteToStep(8, 15))
        assertEquals(45, alignKlickMinuteToStep(59, 15))
        assertEquals(55, alignKlickMinuteToStep(70, 5))
    }
}
