package com.nanami.klickui

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickDate
import com.nanami.klickui.components.controls.KlickDateParseError
import com.nanami.klickui.components.controls.KlickDayPeriod
import com.nanami.klickui.components.controls.KlickTimeParseError
import com.nanami.klickui.components.controls.filterKlickDropdownOptions
import com.nanami.klickui.components.controls.matchesKlickDropdownQuery
import com.nanami.klickui.components.controls.parseKlickDateInput
import com.nanami.klickui.components.controls.parseKlickDateRangeInput
import com.nanami.klickui.components.controls.parseKlickTimeFields
import com.nanami.klickui.components.controls.resolveKlickDropdownInitialHighlightIndex
import com.nanami.klickui.components.controls.sanitizeKlickDateTextInput
import com.nanami.klickui.components.controls.sanitizeKlickTimeFieldInput
import com.nanami.klickui.components.controls.stepKlickDropdownHighlightIndex
import com.nanami.klickui.components.navigation.KlickDrawerSide
import com.nanami.klickui.components.navigation.KlickTopBarScrollMode
import com.nanami.klickui.components.navigation.KlickTopBarSize
import com.nanami.klickui.components.navigation.KlickTopBarState
import com.nanami.klickui.components.navigation.calculateKlickTopBarCollapsedFraction
import com.nanami.klickui.components.navigation.calculateKlickTopBarMorphMetrics
import com.nanami.klickui.components.navigation.calculateKlickTopBarOverlappedFraction
import com.nanami.klickui.components.navigation.reduceKlickTopBarPostScroll
import com.nanami.klickui.components.navigation.reduceKlickTopBarPreScroll
import com.nanami.klickui.components.navigation.resolveKlickNavRailExpandedLabelAlpha
import com.nanami.klickui.components.navigation.resolveKlickNavRailTargetWidth
import com.nanami.klickui.components.navigation.resolveKlickNavRailToggleIconRotation
import com.nanami.klickui.components.navigation.resolveKlickPermanentDrawerInnerEdgeOnRight
import com.nanami.klickui.components.navigation.resolveKlickPermanentDrawerSlideOffsetPx
import com.nanami.klickui.components.navigation.resolveKlickPermanentDrawerWidthDp
import com.nanami.klickui.components.navigation.resolveKlickTopBarExpandedExtraHeight
import com.nanami.klickui.components.navigation.resolveKlickTopBarSnapTarget
import com.nanami.klickui.components.overlays.KlickPopupMenuEntry
import com.nanami.klickui.components.overlays.KlickPopupMenuKeyAction
import com.nanami.klickui.components.overlays.calculateKlickSubmenuPosition
import com.nanami.klickui.components.overlays.isKlickPopupMenuEntryFocusable
import com.nanami.klickui.components.overlays.resolveKlickPopupMenuBoundaryFocusIndex
import com.nanami.klickui.components.overlays.resolveKlickPopupMenuKeyAction
import com.nanami.klickui.components.overlays.resolveKlickPopupMenuNextFocusIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickM3ExpressiveBatchThreeTest {

    @Test
    fun topBarScrollBehaviorsSnapAndMorphMetrics() {
        assertEquals(0f, calculateKlickTopBarCollapsedFraction(0f, 0f), 0.001f)
        assertEquals(0f, calculateKlickTopBarCollapsedFraction(0f, -100f), 0.001f)
        assertEquals(0.5f, calculateKlickTopBarCollapsedFraction(-50f, -100f), 0.001f)
        assertEquals(1f, calculateKlickTopBarCollapsedFraction(-140f, -100f), 0.001f)

        assertEquals(0f, calculateKlickTopBarOverlappedFraction(0f, 0f), 0.001f)
        assertEquals(1f, calculateKlickTopBarOverlappedFraction(0f, -12f), 0.001f)
        assertEquals(0.5f, calculateKlickTopBarOverlappedFraction(-100f, -50f), 0.001f)
        assertEquals(1f, calculateKlickTopBarOverlappedFraction(-100f, -240f), 0.001f)

        val state = KlickTopBarState(initialHeightOffsetLimit = -120f, initialHeightOffset = -60f)
        assertEquals(0.5f, state.collapsedFraction, 0.001f)
        assertTrue(state.isScrolled)
        state.heightOffsetLimit = -40f
        assertEquals(-40f, state.heightOffset, 0.001f)
        assertEquals(1f, state.collapsedFraction, 0.001f)

        // Pinned never changes heightOffset, tracks contentOffset and resets on top overscroll
        val pinnedPre = reduceKlickTopBarPreScroll(
            mode = KlickTopBarScrollMode.Pinned,
            heightOffset = 0f,
            heightOffsetLimit = -100f,
            availableY = -40f,
        )
        assertEquals(0f, pinnedPre.nextHeightOffset, 0.001f)
        assertEquals(0f, pinnedPre.consumedY, 0.001f)
        val pinnedPost = reduceKlickTopBarPostScroll(
            mode = KlickTopBarScrollMode.Pinned,
            heightOffset = 0f,
            heightOffsetLimit = 0f,
            contentOffset = 0f,
            consumedY = -30f,
            availableY = 0f,
        )
        assertEquals(-30f, pinnedPost.nextContentOffset, 0.001f)
        val pinnedReset = reduceKlickTopBarPostScroll(
            mode = KlickTopBarScrollMode.Pinned,
            heightOffset = 0f,
            heightOffsetLimit = 0f,
            contentOffset = -30f,
            consumedY = 0f,
            availableY = 12f,
        )
        assertEquals(0f, pinnedReset.nextContentOffset, 0.001f)

        // EnterAlways collapses on upward drag and immediately expands on downward drag
        val enterCollapse = reduceKlickTopBarPreScroll(
            mode = KlickTopBarScrollMode.EnterAlways,
            heightOffset = -70f,
            heightOffsetLimit = -100f,
            availableY = -50f,
        )
        assertEquals(-100f, enterCollapse.nextHeightOffset, 0.001f)
        assertEquals(-30f, enterCollapse.consumedY, 0.001f)
        val enterExpand = reduceKlickTopBarPreScroll(
            mode = KlickTopBarScrollMode.EnterAlways,
            heightOffset = -100f,
            heightOffsetLimit = -100f,
            availableY = 35f,
        )
        assertEquals(-65f, enterExpand.nextHeightOffset, 0.001f)
        assertEquals(35f, enterExpand.consumedY, 0.001f)

        // ExitUntilCollapsed only collapses in preScroll and expands in postScroll when reaching top
        val exitIgnoreDownInPre = reduceKlickTopBarPreScroll(
            mode = KlickTopBarScrollMode.ExitUntilCollapsed,
            heightOffset = -100f,
            heightOffsetLimit = -100f,
            availableY = 40f,
        )
        assertEquals(-100f, exitIgnoreDownInPre.nextHeightOffset, 0.001f)
        assertEquals(0f, exitIgnoreDownInPre.consumedY, 0.001f)
        val exitExpandAtTop = reduceKlickTopBarPostScroll(
            mode = KlickTopBarScrollMode.ExitUntilCollapsed,
            heightOffset = -100f,
            heightOffsetLimit = -100f,
            contentOffset = -20f,
            consumedY = 0f,
            availableY = 40f,
        )
        assertEquals(-60f, exitExpandAtTop.nextHeightOffset, 0.001f)
        assertEquals(40f, exitExpandAtTop.consumedY, 0.001f)
        assertEquals(0f, exitExpandAtTop.nextContentOffset, 0.001f)

        // Snap targets
        assertNull(resolveKlickTopBarSnapTarget(0f, -100f))
        assertNull(resolveKlickTopBarSnapTarget(-100f, -100f))
        assertEquals(0f, resolveKlickTopBarSnapTarget(-40f, -100f)!!, 0.001f)
        assertEquals(-100f, resolveKlickTopBarSnapTarget(-60f, -100f)!!, 0.001f)

        // Extra heights and morph layout metrics
        assertEquals(0.dp, resolveKlickTopBarExpandedExtraHeight(KlickTopBarSize.Small, false))
        assertEquals(52.dp, resolveKlickTopBarExpandedExtraHeight(KlickTopBarSize.Medium, false))
        assertEquals(64.dp, resolveKlickTopBarExpandedExtraHeight(KlickTopBarSize.Medium, true))
        assertEquals(76.dp, resolveKlickTopBarExpandedExtraHeight(KlickTopBarSize.Large, false))
        assertEquals(88.dp, resolveKlickTopBarExpandedExtraHeight(KlickTopBarSize.Large, true))

        val expanded = calculateKlickTopBarMorphMetrics(
            progress = 0f,
            totalWidthPx = 400,
            pinnedHeightPx = 56,
            expandedExtraHeightPx = 80,
            navReservedStartPx = 48,
            actionsReservedEndPx = 52,
            titleHeightPx = 32,
            bottomPaddingPx = 4,
        )
        val collapsed = calculateKlickTopBarMorphMetrics(
            progress = 1f,
            totalWidthPx = 400,
            pinnedHeightPx = 56,
            expandedExtraHeightPx = 80,
            navReservedStartPx = 48,
            actionsReservedEndPx = 52,
            titleHeightPx = 24,
            bottomPaddingPx = 4,
        )
        assertEquals(136, expanded.totalHeightPx)
        assertEquals(0, expanded.titleStartXPx)
        assertEquals(400, expanded.titleMaxWidthPx)
        assertEquals(56, collapsed.totalHeightPx)
        assertEquals(48, collapsed.titleStartXPx)
        assertEquals(300, collapsed.titleMaxWidthPx)
        assertTrue(collapsed.titleYPx < expanded.titleYPx)
    }

    @Test
    fun permanentDrawerAndExpandableRailHelpers() {
        assertEquals(
            280.dp,
            resolveKlickPermanentDrawerWidthDp(
                containerWidthDp = 900.dp,
                desiredWidth = 280.dp,
                maxWidthFraction = 0.45f,
                minContentWidth = 240.dp,
            ),
        )
        // Fraction cap: 600 * 0.4 = 240
        assertEquals(
            240.dp,
            resolveKlickPermanentDrawerWidthDp(
                containerWidthDp = 600.dp,
                desiredWidth = 300.dp,
                maxWidthFraction = 0.4f,
                minContentWidth = 240.dp,
            ),
        )
        // Min content reserve cap: 400 - 240 = 160
        assertEquals(
            160.dp,
            resolveKlickPermanentDrawerWidthDp(
                containerWidthDp = 400.dp,
                desiredWidth = 280.dp,
                maxWidthFraction = 0.5f,
                minContentWidth = 240.dp,
            ),
        )

        assertTrue(resolveKlickPermanentDrawerInnerEdgeOnRight(KlickDrawerSide.Start, LayoutDirection.Ltr))
        assertFalse(resolveKlickPermanentDrawerInnerEdgeOnRight(KlickDrawerSide.End, LayoutDirection.Ltr))
        assertFalse(resolveKlickPermanentDrawerInnerEdgeOnRight(KlickDrawerSide.Start, LayoutDirection.Rtl))
        assertTrue(resolveKlickPermanentDrawerInnerEdgeOnRight(KlickDrawerSide.End, LayoutDirection.Rtl))

        assertEquals(
            -80f,
            resolveKlickPermanentDrawerSlideOffsetPx(
                currentWidthPx = 200f,
                targetWidthPx = 280f,
                side = KlickDrawerSide.Start,
                layoutDirection = LayoutDirection.Ltr,
            ),
            0.001f,
        )
        assertEquals(
            80f,
            resolveKlickPermanentDrawerSlideOffsetPx(
                currentWidthPx = 200f,
                targetWidthPx = 280f,
                side = KlickDrawerSide.End,
                layoutDirection = LayoutDirection.Ltr,
            ),
            0.001f,
        )

        // NavigationRail width, toggle rotation & label alpha
        assertEquals(88.dp, resolveKlickNavRailTargetWidth(expanded = false, showLabels = true, expandedWidth = 220.dp))
        assertEquals(68.dp, resolveKlickNavRailTargetWidth(expanded = false, showLabels = false, expandedWidth = 220.dp))
        assertEquals(220.dp, resolveKlickNavRailTargetWidth(expanded = true, showLabels = false, expandedWidth = 220.dp))
        assertEquals(160.dp, resolveKlickNavRailTargetWidth(expanded = true, showLabels = true, expandedWidth = 100.dp))

        assertEquals(0f, resolveKlickNavRailToggleIconRotation(expanded = false, isRtl = false), 0.001f)
        assertEquals(180f, resolveKlickNavRailToggleIconRotation(expanded = true, isRtl = false), 0.001f)
        assertEquals(180f, resolveKlickNavRailToggleIconRotation(expanded = false, isRtl = true), 0.001f)
        assertEquals(0f, resolveKlickNavRailToggleIconRotation(expanded = true, isRtl = true), 0.001f)

        assertEquals(0f, resolveKlickNavRailExpandedLabelAlpha(0.1f), 0.001f)
        assertEquals(1f, resolveKlickNavRailExpandedLabelAlpha(1f), 0.001f)
    }

    @Test
    fun submenuPositioningKeyboardNavigationAndDropdownFilter() {
        val window = IntSize(1000, 800)
        val popup = IntSize(204, 164)

        // LTR opens on right when room exists
        val ltrRight = calculateKlickSubmenuPosition(
            anchorBounds = IntRect(100, 120, 300, 160),
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popup,
            shadowOffsetPx = 4,
            horizontalGapPx = 4,
            edgeMarginPx = 8,
        )
        assertTrue(ltrRight.openedOnEndSide)
        assertFalse(ltrRight.openedAbove)
        assertEquals(IntOffset(304, 120), ltrRight.offset)

        // LTR flips to left when near right edge, and flips up when near bottom edge
        val ltrFlip = calculateKlickSubmenuPosition(
            anchorBounds = IntRect(760, 700, 960, 740),
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popup,
            shadowOffsetPx = 4,
            horizontalGapPx = 4,
            edgeMarginPx = 8,
        )
        assertFalse(ltrFlip.openedOnEndSide)
        assertTrue(ltrFlip.openedAbove)
        assertEquals(556, ltrFlip.offset.x)
        assertEquals(580, ltrFlip.offset.y)

        // RTL prefers left (End side) and flips to right when near left edge
        val rtlEnd = calculateKlickSubmenuPosition(
            anchorBounds = IntRect(600, 100, 800, 140),
            windowSize = window,
            layoutDirection = LayoutDirection.Rtl,
            popupContentSize = popup,
            shadowOffsetPx = 4,
            horizontalGapPx = 4,
            edgeMarginPx = 8,
        )
        assertTrue(rtlEnd.openedOnEndSide)
        assertEquals(396, rtlEnd.offset.x)

        // Narrow screen clamps safely inside edge margins
        val narrow = calculateKlickSubmenuPosition(
            anchorBounds = IntRect(40, 100, 320, 140),
            windowSize = IntSize(360, 640),
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = IntSize(220, 160),
            shadowOffsetPx = 4,
            horizontalGapPx = 4,
            edgeMarginPx = 8,
        )
        assertTrue(narrow.offset.x >= 8)
        assertTrue(narrow.offset.x + 220 <= 360 - 8)

        // Focus navigation skips headers, dividers, disabled items, and empty submenus
        val entries = listOf(
            KlickPopupMenuEntry.SectionHeader("Actions"),
            KlickPopupMenuEntry.Item("Disabled", onClick = {}, enabled = false),
            KlickPopupMenuEntry.Item("Edit", onClick = {}),
            KlickPopupMenuEntry.Divider,
            KlickPopupMenuEntry.Submenu("Empty", entries = emptyList()),
            KlickPopupMenuEntry.Submenu(
                label = "Export",
                entries = listOf(KlickPopupMenuEntry.Item("PNG", onClick = {})),
            ),
        )
        assertFalse(isKlickPopupMenuEntryFocusable(entries[0]))
        assertFalse(isKlickPopupMenuEntryFocusable(entries[1]))
        assertTrue(isKlickPopupMenuEntryFocusable(entries[2]))
        assertFalse(isKlickPopupMenuEntryFocusable(entries[4]))
        assertTrue(isKlickPopupMenuEntryFocusable(entries[5]))

        assertEquals(2, resolveKlickPopupMenuBoundaryFocusIndex(entries, first = true))
        assertEquals(5, resolveKlickPopupMenuBoundaryFocusIndex(entries, first = false))
        assertEquals(2, resolveKlickPopupMenuNextFocusIndex(entries, currentIndex = -1, delta = +1))
        assertEquals(5, resolveKlickPopupMenuNextFocusIndex(entries, currentIndex = 2, delta = +1))
        assertEquals(2, resolveKlickPopupMenuNextFocusIndex(entries, currentIndex = 5, delta = +1))
        assertEquals(5, resolveKlickPopupMenuNextFocusIndex(entries, currentIndex = 2, delta = -1))

        // Key action resolution
        assertEquals(
            KlickPopupMenuKeyAction.OpenSubmenu,
            resolveKlickPopupMenuKeyAction(Key.DirectionRight, isRtl = false, depth = 0, isCurrentSubmenu = true),
        )
        assertEquals(
            KlickPopupMenuKeyAction.CloseLevel,
            resolveKlickPopupMenuKeyAction(Key.DirectionLeft, isRtl = false, depth = 1, isCurrentSubmenu = false),
        )
        assertEquals(
            KlickPopupMenuKeyAction.OpenSubmenu,
            resolveKlickPopupMenuKeyAction(Key.DirectionLeft, isRtl = true, depth = 0, isCurrentSubmenu = true),
        )
        assertEquals(
            KlickPopupMenuKeyAction.CloseLevel,
            resolveKlickPopupMenuKeyAction(Key.Escape, isRtl = false, depth = 1, isCurrentSubmenu = false),
        )
        assertEquals(
            KlickPopupMenuKeyAction.Dismiss,
            resolveKlickPopupMenuKeyAction(Key.Escape, isRtl = false, depth = 0, isCurrentSubmenu = false),
        )

        // Searchable dropdown filter & keyboard highlight
        val options = listOf("PNG Lossless", "WebP Balanced", "JPEG Standard", "AVIF Compact")
        assertTrue(matchesKlickDropdownQuery("WebP Balanced", "  webp "))
        assertFalse(matchesKlickDropdownQuery("PNG Lossless", "avif"))
        assertEquals(options, filterKlickDropdownOptions(options, "   ") { opt, q -> matchesKlickDropdownQuery(opt, q) })
        val filtered = filterKlickDropdownOptions(options, "standard") { opt, q -> matchesKlickDropdownQuery(opt, q) }
        assertEquals(listOf("JPEG Standard"), filtered)
        assertTrue(filterKlickDropdownOptions(options, "xyz") { opt, q -> matchesKlickDropdownQuery(opt, q) }.isEmpty())

        assertEquals(1, resolveKlickDropdownInitialHighlightIndex(options, "WebP Balanced"))
        assertEquals(0, resolveKlickDropdownInitialHighlightIndex(options, "Missing"))
        assertEquals(-1, resolveKlickDropdownInitialHighlightIndex(emptyList<String>(), null))
        assertEquals(0, stepKlickDropdownHighlightIndex(currentIndex = 3, itemCount = 4, delta = +1))
        assertEquals(3, stepKlickDropdownHighlightIndex(currentIndex = 0, itemCount = 4, delta = -1))
        assertEquals(-1, stepKlickDropdownHighlightIndex(currentIndex = 0, itemCount = 0, delta = +1))
    }

    @Test
    fun dateAndTimeTextParsingValidatesSafelyWithoutCrashing() {
        assertEquals("2026-12-28", sanitizeKlickDateTextInput("2026-12-28abc!"))
        assertEquals("14", sanitizeKlickTimeFieldInput("1a4b9"))

        // Valid date formats
        val iso = parseKlickDateInput("2026-12-28")
        assertTrue(iso.isValid)
        assertEquals(KlickDate(2026, 12, 28), iso.date)

        val slashSingle = parseKlickDateInput("2026/3/5")
        assertTrue(slashSingle.isValid)
        assertEquals(KlickDate(2026, 3, 5), slashSingle.date)

        val compactLeap = parseKlickDateInput("20240229")
        assertTrue(compactLeap.isValid)
        assertEquals(KlickDate(2024, 2, 29), compactLeap.date)

        // Invalid dates must never throw IllegalArgumentException
        assertEquals(KlickDateParseError.Empty, parseKlickDateInput("   ").error)
        assertEquals(KlickDateParseError.InvalidFormat, parseKlickDateInput("2026-12").error)
        assertEquals(KlickDateParseError.InvalidFormat, parseKlickDateInput("2026-ab-01").error)
        assertEquals(KlickDateParseError.InvalidYear, parseKlickDateInput("0000-01-01").error)
        assertEquals(KlickDateParseError.InvalidMonth, parseKlickDateInput("2026-00-15").error)
        assertEquals(KlickDateParseError.InvalidMonth, parseKlickDateInput("2026-13-15").error)
        assertEquals(KlickDateParseError.InvalidDay, parseKlickDateInput("2026-02-29").error)
        assertEquals(KlickDateParseError.InvalidDay, parseKlickDateInput("2026-04-31").error)
        assertEquals(KlickDateParseError.InvalidDay, parseKlickDateInput("2026-01-00").error)

        // Min / Max bounds
        val minDate = KlickDate(2026, 1, 10)
        val maxDate = KlickDate(2026, 12, 20)
        assertEquals(KlickDateParseError.OutOfRange, parseKlickDateInput("2026-01-09", minDate, maxDate).error)
        assertEquals(KlickDateParseError.OutOfRange, parseKlickDateInput("2026-12-21", minDate, maxDate).error)
        assertTrue(parseKlickDateInput("2026-01-10", minDate, maxDate).isValid)
        assertTrue(parseKlickDateInput("2026-12-20", minDate, maxDate).isValid)

        // Date range validation
        val validRange = parseKlickDateRangeInput("2026-06-01", "2026-06-15")
        assertTrue(validRange.isValid)
        assertFalse(validRange.orderError)
        val reversedRange = parseKlickDateRangeInput("2026-06-20", "2026-06-10")
        assertFalse(reversedRange.isValid)
        assertTrue(reversedRange.orderError)

        // Time validation (24h, 12h, step, and invalid bounds without crashing)
        val t24 = parseKlickTimeFields("23", "59", is24Hour = true)
        assertTrue(t24.isValid)
        val t24Val = t24.time!!
        assertEquals(23, t24Val.hour)
        assertEquals(59, t24Val.minute)

        val t12AmMidnight = parseKlickTimeFields("12", "05", is24Hour = false, period = KlickDayPeriod.Am)
        assertTrue(t12AmMidnight.isValid)
        val t12AmVal = t12AmMidnight.time!!
        assertEquals(0, t12AmVal.hour)
        assertEquals(5, t12AmVal.minute)

        val t12Pm = parseKlickTimeFields("02", "30", is24Hour = false, period = KlickDayPeriod.Pm)
        assertTrue(t12Pm.isValid)
        val t12PmVal = t12Pm.time!!
        assertEquals(14, t12PmVal.hour)
        assertEquals(30, t12PmVal.minute)

        assertEquals(KlickTimeParseError.Empty, parseKlickTimeFields("", "15", is24Hour = true).error)
        assertEquals(KlickTimeParseError.InvalidHour, parseKlickTimeFields("24", "00", is24Hour = true).error)
        assertEquals(KlickTimeParseError.InvalidHour, parseKlickTimeFields("00", "00", is24Hour = false).error)
        assertEquals(KlickTimeParseError.InvalidHour, parseKlickTimeFields("13", "00", is24Hour = false).error)
        assertEquals(KlickTimeParseError.InvalidMinute, parseKlickTimeFields("10", "60", is24Hour = true).error)
        assertEquals(KlickTimeParseError.InvalidMinute, parseKlickTimeFields("10", "99", is24Hour = true).error)

        val stepMismatch = parseKlickTimeFields("10", "07", is24Hour = true, minuteStep = 15)
        assertEquals(KlickTimeParseError.StepMismatch, stepMismatch.error)
        val stepValid = parseKlickTimeFields("10", "45", is24Hour = true, minuteStep = 15)
        assertTrue(stepValid.isValid)
        assertNotNull(stepValid.time)
    }
}
