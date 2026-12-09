package com.nanami.klickui

import androidx.compose.ui.state.ToggleableState
import com.nanami.klickui.components.KlickTriStateFilterState
import com.nanami.klickui.components.nextTriState
import com.nanami.klickui.components.resolveKlickActionBarSelectedCount
import com.nanami.klickui.components.toFilterState
import org.junit.Assert.assertEquals
import org.junit.Test

class KlickTriStateAndTopBarTest {
    @Test
    fun triStateCyclesThroughAllThreeStatesOrSkipsIndeterminate() {
        assertEquals(ToggleableState.On, ToggleableState.Off.nextTriState())
        assertEquals(ToggleableState.Indeterminate, ToggleableState.On.nextTriState())
        assertEquals(ToggleableState.Off, ToggleableState.Indeterminate.nextTriState())

        assertEquals(ToggleableState.On, ToggleableState.Off.nextTriState(includeIndeterminate = false))
        assertEquals(ToggleableState.Off, ToggleableState.On.nextTriState(includeIndeterminate = false))
        assertEquals(ToggleableState.Off, ToggleableState.Indeterminate.nextTriState(includeIndeterminate = false))
    }

    @Test
    fun filterStateMapsCleanlyToAndFromToggleableState() {
        assertEquals(ToggleableState.Off, KlickTriStateFilterState.Unselected.toToggleableState())
        assertEquals(ToggleableState.On, KlickTriStateFilterState.Include.toToggleableState())
        assertEquals(ToggleableState.Indeterminate, KlickTriStateFilterState.Exclude.toToggleableState())

        assertEquals(KlickTriStateFilterState.Unselected, ToggleableState.Off.toFilterState())
        assertEquals(KlickTriStateFilterState.Include, ToggleableState.On.toFilterState())
        assertEquals(KlickTriStateFilterState.Exclude, ToggleableState.Indeterminate.toFilterState())

        assertEquals(KlickTriStateFilterState.Include, KlickTriStateFilterState.Unselected.next())
        assertEquals(KlickTriStateFilterState.Exclude, KlickTriStateFilterState.Include.next())
        assertEquals(KlickTriStateFilterState.Unselected, KlickTriStateFilterState.Exclude.next())
    }

    @Test
    fun actionTopBarClampsNegativeSelectedCountToZero() {
        assertEquals(0, resolveKlickActionBarSelectedCount(-4))
        assertEquals(0, resolveKlickActionBarSelectedCount(0))
        assertEquals(7, resolveKlickActionBarSelectedCount(7))
    }
}
