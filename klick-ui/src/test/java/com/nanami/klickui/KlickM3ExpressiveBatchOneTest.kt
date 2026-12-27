package com.nanami.klickui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.resolveKlickSplitButtonInteractiveState
import com.nanami.klickui.components.controls.resolveKlickSplitButtonLeadingMaxWidth
import com.nanami.klickui.components.controls.resolveKlickSplitButtonPlacement
import com.nanami.klickui.components.controls.resolveKlickSplitButtonSegmentZIndex
import com.nanami.klickui.components.controls.resolveKlickSplitLeadingShape
import com.nanami.klickui.components.controls.resolveKlickSplitTrailingShape
import com.nanami.klickui.components.navigation.KlickSearchSuggestion
import com.nanami.klickui.components.navigation.KlickSearchViewState
import com.nanami.klickui.components.navigation.KlickToolbarAction
import com.nanami.klickui.components.navigation.KlickToolbarScrollState
import com.nanami.klickui.components.navigation.buildKlickToolbarOverflowEntries
import com.nanami.klickui.components.navigation.calculateKlickDockedToolbarSlotCapacity
import com.nanami.klickui.components.navigation.filterKlickSearchSuggestions
import com.nanami.klickui.components.navigation.normalizeKlickSearchQuery
import com.nanami.klickui.components.navigation.partitionKlickToolbarActions
import com.nanami.klickui.components.navigation.reduceKlickToolbarScrollDelta
import com.nanami.klickui.components.navigation.removeKlickSearchHistoryEntry
import com.nanami.klickui.components.navigation.resolveKlickFloatingToolbarContainerVisible
import com.nanami.klickui.components.navigation.resolveKlickSearchOverlayEngaged
import com.nanami.klickui.components.navigation.splitKlickDockedToolbarSides
import com.nanami.klickui.components.navigation.updateKlickSearchHistory
import com.nanami.klickui.components.overlays.KlickPopupMenuEntry
import com.nanami.klickui.icons.KlickIcons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickM3ExpressiveBatchOneTest {

    private fun action(
        id: String,
        label: String? = null,
        selected: Boolean = false,
        destructive: Boolean = false,
        supportingText: String? = null,
    ) = KlickToolbarAction(
        icon = KlickIcons.Edit,
        contentDescription = id,
        onClick = {},
        label = label,
        selected = selected,
        destructive = destructive,
        supportingText = supportingText,
    )

    @Test
    fun toolbarActionPartitionHandlesEmptyFitOverflowAndMinSlots() {
        val empty = partitionKlickToolbarActions(emptyList(), maxVisibleActions = 4)
        assertTrue(empty.visibleItems.isEmpty())
        assertTrue(empty.overflowItems.isEmpty())

        val items = (1..5).map { action("A$it") }
        val fits = partitionKlickToolbarActions(items.take(4), maxVisibleActions = 4)
        assertEquals(4, fits.visibleItems.size)
        assertTrue(fits.overflowItems.isEmpty())

        val overflow = partitionKlickToolbarActions(items, maxVisibleActions = 4)
        assertEquals(listOf("A1", "A2", "A3"), overflow.visibleItems.map { it.contentDescription })
        assertEquals(listOf("A4", "A5"), overflow.overflowItems.map { it.contentDescription })

        val singleSlot = partitionKlickToolbarActions(items, maxVisibleActions = 0)
        assertTrue(singleSlot.visibleItems.isEmpty())
        assertEquals(5, singleSlot.overflowItems.size)
    }

    @Test
    fun toolbarOverflowEntriesResolveLabelsAndSelectionSemantics() {
        val entries = buildKlickToolbarOverflowEntries(
            listOf(
                action("Edit", label = "重命名", selected = true, supportingText = "修改标题"),
                action("Delete", label = "   ", destructive = true),
            ),
        )
        assertEquals(2, entries.size)
        val first = entries[0] as KlickPopupMenuEntry.Item
        assertEquals("重命名", first.label)
        assertEquals(true, first.selected)
        assertEquals("修改标题", first.supportingText)

        val second = entries[1] as KlickPopupMenuEntry.Item
        assertEquals("Delete", second.label)
        assertNull(second.selected)
        assertTrue(second.destructive)
    }

    @Test
    fun toolbarScrollReducerAppliesHysteresisAndDirectionReset() {
        var step = reduceKlickToolbarScrollDelta(
            currentExpanded = true,
            accumulatedDeltaPx = 0f,
            deltaY = -10f,
            collapseThresholdPx = 24f,
            expandThresholdPx = 16f,
        )
        assertTrue(step.expanded)
        assertEquals(-10f, step.accumulatedDeltaPx, 0.001f)

        // Reverse scroll resets downward accumulation while already expanded
        step = reduceKlickToolbarScrollDelta(
            currentExpanded = step.expanded,
            accumulatedDeltaPx = step.accumulatedDeltaPx,
            deltaY = 5f,
            collapseThresholdPx = 24f,
            expandThresholdPx = 16f,
        )
        assertTrue(step.expanded)
        assertEquals(0f, step.accumulatedDeltaPx, 0.001f)

        // Crossing collapse threshold collapses toolbar and clears accumulator
        step = reduceKlickToolbarScrollDelta(true, -15f, -12f, 24f, 16f)
        assertFalse(step.expanded)
        assertEquals(0f, step.accumulatedDeltaPx, 0.001f)

        // Small upward drag below expand threshold keeps collapsed
        step = reduceKlickToolbarScrollDelta(false, 0f, 10f, 24f, 16f)
        assertFalse(step.expanded)
        assertEquals(10f, step.accumulatedDeltaPx, 0.001f)

        // Crossing expand threshold re-expands
        step = reduceKlickToolbarScrollDelta(false, 10f, 8f, 24f, 16f)
        assertTrue(step.expanded)
        assertEquals(0f, step.accumulatedDeltaPx, 0.001f)

        // State helper operations
        val scrollState = KlickToolbarScrollState(initialExpanded = true)
        scrollState.collapse()
        assertFalse(scrollState.expanded)
        scrollState.toggle()
        assertTrue(scrollState.expanded)
        scrollState.onScrollDelta(deltaY = -30f, collapseThresholdPx = 24f, expandThresholdPx = 16f)
        assertFalse(scrollState.expanded)
    }

    @Test
    fun floatingToolbarVisibilityKeepsFabAliveWhenCapsuleCollapsed() {
        assertTrue(resolveKlickFloatingToolbarContainerVisible(visible = true, expanded = false, hasToolbarContent = true, hasFab = true))
        assertFalse(resolveKlickFloatingToolbarContainerVisible(visible = true, expanded = false, hasToolbarContent = true, hasFab = false))
        assertFalse(resolveKlickFloatingToolbarContainerVisible(visible = false, expanded = true, hasToolbarContent = true, hasFab = true))
        assertFalse(resolveKlickFloatingToolbarContainerVisible(visible = true, expanded = true, hasToolbarContent = false, hasFab = false))
    }

    @Test
    fun dockedToolbarSideSplitAndCapacityBalanceSymmetrically() {
        val a = (1..4).map { action("A$it") }

        val twoNoOverflow = splitKlickDockedToolbarSides(a.take(2), hasOverflow = false)
        assertEquals(listOf("A1"), twoNoOverflow.startItems.map { it.contentDescription })
        assertEquals(listOf("A2"), twoNoOverflow.endItems.map { it.contentDescription })

        val threeWithOverflow = splitKlickDockedToolbarSides(a.take(3), hasOverflow = true)
        assertEquals(listOf("A1", "A2"), threeWithOverflow.startItems.map { it.contentDescription })
        assertEquals(listOf("A3"), threeWithOverflow.endItems.map { it.contentDescription })

        val oneWithOverflow = splitKlickDockedToolbarSides(a.take(1), hasOverflow = true)
        assertEquals(listOf("A1"), oneWithOverflow.startItems.map { it.contentDescription })
        assertTrue(oneWithOverflow.endItems.isEmpty())

        assertEquals(6, calculateKlickDockedToolbarSlotCapacity(320f, hasPrimaryAction = false, minSlotWidthDp = 48f))
        assertEquals(4, calculateKlickDockedToolbarSlotCapacity(320f, hasPrimaryAction = true, primaryReservedWidthDp = 104f, minSlotWidthDp = 48f))
        assertEquals(1, calculateKlickDockedToolbarSlotCapacity(80f, hasPrimaryAction = true, primaryReservedWidthDp = 104f, minSlotWidthDp = 48f))
    }

    @Test
    fun searchViewHelpersHandleQueryHistoryFilteringAndState() {
        assertEquals("KlickUI", normalizeKlickSearchQuery("  KlickUI \n"))
        assertTrue(resolveKlickSearchOverlayEngaged(expanded = false, overlayComposed = true))
        assertFalse(resolveKlickSearchOverlayEngaged(expanded = false, overlayComposed = false))

        val initialHistory = listOf("Toolbar", "SplitButton", "Drawer")
        val updated = updateKlickSearchHistory(initialHistory, "  splitbutton ", maxEntries = 3)
        assertEquals(listOf("splitbutton", "Toolbar", "Drawer"), updated)

        val capped = updateKlickSearchHistory(updated, "SearchView", maxEntries = 3)
        assertEquals(listOf("SearchView", "splitbutton", "Toolbar"), capped)

        val blankIgnored = updateKlickSearchHistory(capped, "   ", maxEntries = 3)
        assertEquals(capped, blankIgnored)

        val removed = removeKlickSearchHistoryEntry(capped, "TOOLBAR")
        assertEquals(listOf("SearchView", "splitbutton"), removed)

        val suggestions = listOf(
            KlickSearchSuggestion("KlickSearchView", "Navigation", KlickIcons.Search),
            KlickSearchSuggestion("KlickSplitButton", "Controls", KlickIcons.Bolt),
        )
        assertEquals(2, filterKlickSearchSuggestions(suggestions, "   ").size)
        assertEquals(
            listOf("KlickSearchView"),
            filterKlickSearchSuggestions(suggestions, "nav").map { it.title },
        )
        assertEquals(
            listOf("KlickSplitButton"),
            filterKlickSearchSuggestions(suggestions, "split").map { it.title },
        )

        val state = KlickSearchViewState(initialExpanded = false, initialQuery = "")
        state.expand()
        state.updateQuery("toolbar")
        assertTrue(state.expanded)
        assertEquals("toolbar", state.query)
        state.clearQuery()
        assertEquals("", state.query)
        state.collapse()
        assertFalse(state.expanded)
    }

    @Test
    fun splitButtonHelpersValidateInteractiveStateShapesZIndexAndLtrRtlPlacement() {
        val allOn = resolveKlickSplitButtonInteractiveState(
            enabled = true,
            primaryEnabled = true,
            menuEnabled = true,
            loading = false,
            hasMenuEntries = true,
        )
        assertTrue(allOn.primaryInteractive)
        assertTrue(allOn.menuInteractive)

        val loadingState = resolveKlickSplitButtonInteractiveState(
            enabled = true,
            primaryEnabled = true,
            menuEnabled = true,
            loading = true,
            hasMenuEntries = true,
        )
        assertFalse(loadingState.primaryInteractive)
        assertFalse(loadingState.menuInteractive)

        val emptyMenuState = resolveKlickSplitButtonInteractiveState(
            enabled = true,
            primaryEnabled = true,
            menuEnabled = true,
            loading = false,
            hasMenuEntries = false,
        )
        assertTrue(emptyMenuState.primaryInteractive)
        assertFalse(emptyMenuState.menuInteractive)

        val primaryDisabledOnly = resolveKlickSplitButtonInteractiveState(
            enabled = true,
            primaryEnabled = false,
            menuEnabled = true,
            loading = false,
            hasMenuEntries = true,
        )
        assertFalse(primaryDisabledOnly.primaryInteractive)
        assertTrue(primaryDisabledOnly.menuInteractive)

        val baseShape = RoundedCornerShape(14.dp)
        val leadingShape = resolveKlickSplitLeadingShape(baseShape)
        val trailingShape = resolveKlickSplitTrailingShape(baseShape)
        assertEquals(ZeroCornerSize, leadingShape.topEnd)
        assertEquals(ZeroCornerSize, leadingShape.bottomEnd)
        assertEquals(baseShape.topStart, leadingShape.topStart)
        assertEquals(ZeroCornerSize, trailingShape.topStart)
        assertEquals(ZeroCornerSize, trailingShape.bottomStart)
        assertEquals(baseShape.topEnd, trailingShape.topEnd)

        assertTrue(
            resolveKlickSplitButtonSegmentZIndex(isFocused = true, isPressed = true, isEnabled = true) >
                resolveKlickSplitButtonSegmentZIndex(isFocused = false, isPressed = false, isEnabled = true),
        )
        assertTrue(
            resolveKlickSplitButtonSegmentZIndex(isFocused = false, isPressed = false, isEnabled = true) >
                resolveKlickSplitButtonSegmentZIndex(isFocused = false, isPressed = true, isEnabled = true),
        )

        assertEquals(
            Constraints.Infinity,
            resolveKlickSplitButtonLeadingMaxWidth(Constraints.Infinity, 42, seamOverlapPx = 2, dividerWidthPx = 0),
        )
        assertEquals(
            160,
            resolveKlickSplitButtonLeadingMaxWidth(200, 42, seamOverlapPx = 2, dividerWidthPx = 0),
        )

        // Solid border overlap placement (LTR & RTL)
        val ltrSolid = resolveKlickSplitButtonPlacement(
            leadingWidth = 120,
            trailingWidth = 42,
            height = 44,
            seamOverlapPx = 2,
            dividerWidthPx = 0,
            layoutDirection = LayoutDirection.Ltr,
        )
        assertEquals(160, ltrSolid.totalWidth)
        assertEquals(0, ltrSolid.leadingX)
        assertEquals(118, ltrSolid.trailingX)
        assertEquals(-1, ltrSolid.dividerX)

        val rtlSolid = resolveKlickSplitButtonPlacement(
            leadingWidth = 120,
            trailingWidth = 42,
            height = 44,
            seamOverlapPx = 2,
            dividerWidthPx = 0,
            layoutDirection = LayoutDirection.Rtl,
        )
        assertEquals(160, rtlSolid.totalWidth)
        assertEquals(40, rtlSolid.leadingX)
        assertEquals(0, rtlSolid.trailingX)
        assertEquals(-1, rtlSolid.dividerX)

        // Ghost borderless standalone divider placement (LTR & RTL)
        val ltrGhost = resolveKlickSplitButtonPlacement(
            leadingWidth = 120,
            trailingWidth = 42,
            height = 44,
            seamOverlapPx = 0,
            dividerWidthPx = 2,
            layoutDirection = LayoutDirection.Ltr,
        )
        assertEquals(164, ltrGhost.totalWidth)
        assertEquals(0, ltrGhost.leadingX)
        assertEquals(120, ltrGhost.dividerX)
        assertEquals(122, ltrGhost.trailingX)

        val rtlGhost = resolveKlickSplitButtonPlacement(
            leadingWidth = 120,
            trailingWidth = 42,
            height = 44,
            seamOverlapPx = 0,
            dividerWidthPx = 2,
            layoutDirection = LayoutDirection.Rtl,
        )
        assertEquals(164, rtlGhost.totalWidth)
        assertEquals(44, rtlGhost.leadingX)
        assertEquals(42, rtlGhost.dividerX)
        assertEquals(0, rtlGhost.trailingX)
    }
}
