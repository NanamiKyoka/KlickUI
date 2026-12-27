package com.nanami.klickui

import com.nanami.klickui.components.navigation.KlickDrawerSide
import com.nanami.klickui.components.navigation.KlickDrawerValue
import com.nanami.klickui.components.navigation.calculateKlickDrawerOpenFraction
import com.nanami.klickui.components.navigation.clampKlickDrawerOffsetPx
import com.nanami.klickui.components.navigation.resolveKlickDrawerAvailableValue
import com.nanami.klickui.components.navigation.resolveKlickDrawerEdgeDragSide
import com.nanami.klickui.components.navigation.resolveKlickDrawerInwardSign
import com.nanami.klickui.components.navigation.resolveKlickDrawerPanelTranslationX
import com.nanami.klickui.components.navigation.resolveKlickDrawerTargetOpen
import com.nanami.klickui.components.navigation.resolveKlickDrawerToggleTarget
import com.nanami.klickui.components.navigation.resolveKlickDrawerWidthPx
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickNavigationDrawerTest {

    @Test
    fun drawerWidthRespectsDesiredWidthAndContainerFractionCap() {
        assertEquals(304f, resolveKlickDrawerWidthPx(1080f, 304f, 0.85f), 0.001f)
        assertEquals(255f, resolveKlickDrawerWidthPx(300f, 304f, 0.85f), 0.001f)
        assertEquals(304f, resolveKlickDrawerWidthPx(0f, 304f, 0.85f), 0.001f)
        assertEquals(0f, resolveKlickDrawerWidthPx(400f, -10f, 0.85f), 0.001f)
    }

    @Test
    fun unavailableDrawerSidesDegradeSafelyToClosedOrNoOp() {
        assertEquals(
            KlickDrawerValue.Closed,
            resolveKlickDrawerAvailableValue(KlickDrawerValue.StartOpen, hasStartDrawer = false, hasEndDrawer = true),
        )
        assertEquals(
            KlickDrawerValue.Closed,
            resolveKlickDrawerAvailableValue(KlickDrawerValue.EndOpen, hasStartDrawer = true, hasEndDrawer = false),
        )
        assertEquals(
            KlickDrawerValue.StartOpen,
            resolveKlickDrawerAvailableValue(KlickDrawerValue.StartOpen, hasStartDrawer = true, hasEndDrawer = false),
        )

        assertNull(
            resolveKlickDrawerToggleTarget(
                currentValue = KlickDrawerValue.Closed,
                side = KlickDrawerSide.Start,
                hasStartDrawer = false,
                hasEndDrawer = true,
            ),
        )
        assertNull(
            resolveKlickDrawerToggleTarget(
                currentValue = KlickDrawerValue.StartOpen,
                side = KlickDrawerSide.End,
                hasStartDrawer = true,
                hasEndDrawer = false,
            ),
        )
        assertEquals(
            KlickDrawerValue.EndOpen,
            resolveKlickDrawerToggleTarget(
                currentValue = KlickDrawerValue.StartOpen,
                side = KlickDrawerSide.End,
                hasStartDrawer = true,
                hasEndDrawer = true,
            ),
        )
        assertEquals(
            KlickDrawerValue.Closed,
            resolveKlickDrawerToggleTarget(
                currentValue = KlickDrawerValue.EndOpen,
                side = KlickDrawerSide.End,
                hasStartDrawer = true,
                hasEndDrawer = true,
            ),
        )
    }

    @Test
    fun edgeDragSideHandlesLtrRtlMissingSidesAndNarrowContainers() {
        assertEquals(
            KlickDrawerSide.Start,
            resolveKlickDrawerEdgeDragSide(12f, 400f, 28f, hasStartDrawer = true, hasEndDrawer = true, isRtl = false),
        )
        assertEquals(
            KlickDrawerSide.End,
            resolveKlickDrawerEdgeDragSide(390f, 400f, 28f, hasStartDrawer = true, hasEndDrawer = true, isRtl = false),
        )
        assertNull(
            resolveKlickDrawerEdgeDragSide(200f, 400f, 28f, hasStartDrawer = true, hasEndDrawer = true, isRtl = false),
        )

        // RTL mirrors Start to right edge and End to left edge
        assertEquals(
            KlickDrawerSide.Start,
            resolveKlickDrawerEdgeDragSide(390f, 400f, 28f, hasStartDrawer = true, hasEndDrawer = true, isRtl = true),
        )
        assertEquals(
            KlickDrawerSide.End,
            resolveKlickDrawerEdgeDragSide(10f, 400f, 28f, hasStartDrawer = true, hasEndDrawer = true, isRtl = true),
        )

        // Missing side returns null even inside its edge strip
        assertNull(
            resolveKlickDrawerEdgeDragSide(10f, 400f, 28f, hasStartDrawer = false, hasEndDrawer = true, isRtl = false),
        )
        assertNull(
            resolveKlickDrawerEdgeDragSide(390f, 400f, 28f, hasStartDrawer = true, hasEndDrawer = false, isRtl = false),
        )

        // Narrow container clamps overlapping edge zones cleanly at midpoint
        assertEquals(
            KlickDrawerSide.Start,
            resolveKlickDrawerEdgeDragSide(15f, 40f, 30f, hasStartDrawer = true, hasEndDrawer = true, isRtl = false),
        )
        assertEquals(
            KlickDrawerSide.End,
            resolveKlickDrawerEdgeDragSide(25f, 40f, 30f, hasStartDrawer = true, hasEndDrawer = true, isRtl = false),
        )
    }

    @Test
    fun offsetClampingAndOpenFractionStayBounded() {
        assertEquals(0f, clampKlickDrawerOffsetPx(-20f, 300f), 0.001f)
        assertEquals(150f, clampKlickDrawerOffsetPx(150f, 300f), 0.001f)
        assertEquals(300f, clampKlickDrawerOffsetPx(420f, 300f), 0.001f)
        assertEquals(0f, clampKlickDrawerOffsetPx(50f, 0f), 0.001f)

        assertEquals(0f, calculateKlickDrawerOpenFraction(0f, 300f), 0.001f)
        assertEquals(0.5f, calculateKlickDrawerOpenFraction(150f, 300f), 0.001f)
        assertEquals(1f, calculateKlickDrawerOpenFraction(400f, 300f), 0.001f)
        assertEquals(0f, calculateKlickDrawerOpenFraction(50f, 0f), 0.001f)
    }

    @Test
    fun targetSettlementAppliesVelocityPriorityAndPositionalHysteresis() {
        // High inward fling always opens, high outward fling always closes
        assertTrue(resolveKlickDrawerTargetOpen(currentOpen = false, openFraction = 0.1f, velocityTowardOpenPxPerSec = 1000f))
        assertFalse(resolveKlickDrawerTargetOpen(currentOpen = true, openFraction = 0.9f, velocityTowardOpenPxPerSec = -1000f))

        // Closed -> requires >= 0.4 to open
        assertFalse(resolveKlickDrawerTargetOpen(currentOpen = false, openFraction = 0.39f, velocityTowardOpenPxPerSec = 0f))
        assertTrue(resolveKlickDrawerTargetOpen(currentOpen = false, openFraction = 0.41f, velocityTowardOpenPxPerSec = 0f))

        // Open -> stays open if >= 0.6, closes below 0.6
        assertTrue(resolveKlickDrawerTargetOpen(currentOpen = true, openFraction = 0.61f, velocityTowardOpenPxPerSec = 0f))
        assertFalse(resolveKlickDrawerTargetOpen(currentOpen = true, openFraction = 0.59f, velocityTowardOpenPxPerSec = 0f))
    }

    @Test
    fun panelTranslationAndInwardSignMirrorAcrossLtrAndRtl() {
        assertEquals(1f, resolveKlickDrawerInwardSign(KlickDrawerSide.Start, isRtl = false), 0.001f)
        assertEquals(-1f, resolveKlickDrawerInwardSign(KlickDrawerSide.End, isRtl = false), 0.001f)
        assertEquals(-1f, resolveKlickDrawerInwardSign(KlickDrawerSide.Start, isRtl = true), 0.001f)
        assertEquals(1f, resolveKlickDrawerInwardSign(KlickDrawerSide.End, isRtl = true), 0.001f)

        // Closed panels sit fully offscreen on their aligned edge
        assertEquals(-300f, resolveKlickDrawerPanelTranslationX(KlickDrawerSide.Start, 0f, 300f, isRtl = false), 0.001f)
        assertEquals(300f, resolveKlickDrawerPanelTranslationX(KlickDrawerSide.End, 0f, 300f, isRtl = false), 0.001f)
        assertEquals(300f, resolveKlickDrawerPanelTranslationX(KlickDrawerSide.Start, 0f, 300f, isRtl = true), 0.001f)
        assertEquals(-300f, resolveKlickDrawerPanelTranslationX(KlickDrawerSide.End, 0f, 300f, isRtl = true), 0.001f)

        // Fully open panels sit at 0 translation
        assertEquals(0f, resolveKlickDrawerPanelTranslationX(KlickDrawerSide.Start, 1f, 300f, isRtl = false), 0.001f)
        assertEquals(0f, resolveKlickDrawerPanelTranslationX(KlickDrawerSide.End, 1f, 300f, isRtl = true), 0.001f)
    }
}
