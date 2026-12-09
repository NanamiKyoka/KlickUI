package com.nanami.klickui

import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.buildKlickWheelIntValues
import com.nanami.klickui.components.controls.resolveKlickWheelCenteredIndex
import com.nanami.klickui.components.controls.resolveKlickWheelItemVisuals
import com.nanami.klickui.components.controls.resolveKlickWheelNearestIndex
import com.nanami.klickui.components.controls.resolveKlickWheelVisibleCount
import com.nanami.klickui.components.foundation.KlickTwoPanelLayoutMode
import com.nanami.klickui.components.foundation.resolveKlickTwoPanelLayoutMode
import com.nanami.klickui.components.foundation.resolveKlickTwoPanelWeights
import com.nanami.klickui.components.lists.resolveKlickCollapsibleArrowRotation
import com.nanami.klickui.components.overlays.KlickAdaptiveSheetPresentation
import com.nanami.klickui.components.overlays.KlickWindowWidthSizeClass
import com.nanami.klickui.components.overlays.calculateKlickPersistentSheetFraction
import com.nanami.klickui.components.overlays.clampKlickPersistentSheetHeightPx
import com.nanami.klickui.components.overlays.resolveKlickAdaptiveSheetPresentation
import com.nanami.klickui.components.overlays.resolveKlickPersistentSheetTargetExpanded
import com.nanami.klickui.components.overlays.resolveKlickTabbedDialogPageIndex
import com.nanami.klickui.components.overlays.resolveKlickWindowWidthSizeClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickPhaseThreeLayoutAndSheetTest {
    @Test
    fun adaptiveSheetResolvesWindowSizeClassesAndPresentations() {
        assertEquals(KlickWindowWidthSizeClass.Compact, resolveKlickWindowWidthSizeClass(360.dp))
        assertEquals(KlickWindowWidthSizeClass.Compact, resolveKlickWindowWidthSizeClass(599.dp))
        assertEquals(KlickWindowWidthSizeClass.Medium, resolveKlickWindowWidthSizeClass(600.dp))
        assertEquals(KlickWindowWidthSizeClass.Medium, resolveKlickWindowWidthSizeClass(839.dp))
        assertEquals(KlickWindowWidthSizeClass.Expanded, resolveKlickWindowWidthSizeClass(840.dp))

        assertEquals(
            KlickAdaptiveSheetPresentation.BottomDrawer,
            resolveKlickAdaptiveSheetPresentation(412.dp),
        )
        assertEquals(
            KlickAdaptiveSheetPresentation.ModalDialog,
            resolveKlickAdaptiveSheetPresentation(600.dp),
        )
        assertEquals(
            KlickAdaptiveSheetPresentation.ModalDialog,
            resolveKlickAdaptiveSheetPresentation(960.dp),
        )
        assertEquals(
            KlickAdaptiveSheetPresentation.BottomDrawer,
            resolveKlickAdaptiveSheetPresentation(640.dp, breakpoint = 720.dp),
        )
    }

    @Test
    fun persistentSheetHelpersClampHeightComputeFractionAndResolveSettleTarget() {
        assertEquals(160f, clampKlickPersistentSheetHeightPx(80f, peekHeightPx = 160f, expandedHeightPx = 640f), 0.001f)
        assertEquals(640f, clampKlickPersistentSheetHeightPx(900f, peekHeightPx = 160f, expandedHeightPx = 640f), 0.001f)
        assertEquals(400f, clampKlickPersistentSheetHeightPx(400f, peekHeightPx = 160f, expandedHeightPx = 640f), 0.001f)

        assertEquals(0f, calculateKlickPersistentSheetFraction(160f, 160f, 640f), 0.001f)
        assertEquals(0.5f, calculateKlickPersistentSheetFraction(400f, 160f, 640f), 0.001f)
        assertEquals(1f, calculateKlickPersistentSheetFraction(640f, 160f, 640f), 0.001f)
        assertEquals(1f, calculateKlickPersistentSheetFraction(200f, 200f, 200f), 0.001f)

        assertTrue(
            resolveKlickPersistentSheetTargetExpanded(
                currentExpanded = false,
                fraction = 0.4f,
                velocityY = 0f,
            ),
        )
        assertFalse(
            resolveKlickPersistentSheetTargetExpanded(
                currentExpanded = false,
                fraction = 0.25f,
                velocityY = 0f,
            ),
        )
        assertTrue(
            resolveKlickPersistentSheetTargetExpanded(
                currentExpanded = true,
                fraction = 0.7f,
                velocityY = 0f,
            ),
        )
        assertFalse(
            resolveKlickPersistentSheetTargetExpanded(
                currentExpanded = true,
                fraction = 0.55f,
                velocityY = 0f,
            ),
        )
        assertTrue(
            resolveKlickPersistentSheetTargetExpanded(
                currentExpanded = false,
                fraction = 0.1f,
                velocityY = -900f,
            ),
        )
        assertFalse(
            resolveKlickPersistentSheetTargetExpanded(
                currentExpanded = true,
                fraction = 0.9f,
                velocityY = 900f,
            ),
        )
    }

    @Test
    fun tabbedDialogPageIndexClampsWithinBounds() {
        assertEquals(0, resolveKlickTabbedDialogPageIndex(selectedIndex = 2, tabCount = 0))
        assertEquals(0, resolveKlickTabbedDialogPageIndex(selectedIndex = -3, tabCount = 4))
        assertEquals(2, resolveKlickTabbedDialogPageIndex(selectedIndex = 2, tabCount = 4))
        assertEquals(3, resolveKlickTabbedDialogPageIndex(selectedIndex = 9, tabCount = 4))
    }

    @Test
    fun wheelPickerHelpersNormalizeCountsRangesCenterAndVisuals() {
        assertEquals(3, resolveKlickWheelVisibleCount(1))
        assertEquals(5, resolveKlickWheelVisibleCount(4))
        assertEquals(5, resolveKlickWheelVisibleCount(5))
        assertEquals(7, resolveKlickWheelVisibleCount(6))

        assertEquals(listOf(10, 20, 30, 40), buildKlickWheelIntValues(10..45, step = 10))
        assertEquals(listOf(1, 2, 3), buildKlickWheelIntValues(1..3, step = 0))
        assertTrue(buildKlickWheelIntValues(10..5).isEmpty())

        assertEquals(2, resolveKlickWheelNearestIndex(listOf(10, 20, 30, 40), targetValue = 28))
        assertEquals(0, resolveKlickWheelNearestIndex(emptyList(), targetValue = 5))

        assertNull(resolveKlickWheelCenteredIndex(emptyList(), viewportCenterPx = 200))
        assertEquals(
            3,
            resolveKlickWheelCenteredIndex(
                itemCenters = listOf(1 to 50, 2 to 140, 3 to 205, 4 to 300),
                viewportCenterPx = 200,
            ),
        )

        val centerVisual = resolveKlickWheelItemVisuals(distanceFromCenterItems = 0f, halfVisibleCount = 2)
        val edgeVisual = resolveKlickWheelItemVisuals(distanceFromCenterItems = 2f, halfVisibleCount = 2)
        assertEquals(1f, centerVisual.alpha, 0.001f)
        assertEquals(1f, centerVisual.scale, 0.001f)
        assertTrue(edgeVisual.alpha < centerVisual.alpha)
        assertTrue(edgeVisual.scale < centerVisual.scale)
    }

    @Test
    fun twoPanelBoxAndCollapsibleBoxHelpersResolveLayoutWeightsAndArrow() {
        assertEquals(KlickTwoPanelLayoutMode.SingleColumn, resolveKlickTwoPanelLayoutMode(480.dp))
        assertEquals(KlickTwoPanelLayoutMode.TwoColumn, resolveKlickTwoPanelLayoutMode(600.dp))
        assertEquals(KlickTwoPanelLayoutMode.TwoColumn, resolveKlickTwoPanelLayoutMode(840.dp))

        val clampedLow = resolveKlickTwoPanelWeights(0.02f)
        assertEquals(0.15f, clampedLow.first, 0.001f)
        assertEquals(0.85f, clampedLow.second, 0.001f)

        val normal = resolveKlickTwoPanelWeights(0.4f)
        assertEquals(0.4f, normal.first, 0.001f)
        assertEquals(0.6f, normal.second, 0.001f)

        assertEquals(0f, resolveKlickCollapsibleArrowRotation(expanded = false), 0.001f)
        assertEquals(180f, resolveKlickCollapsibleArrowRotation(expanded = true), 0.001f)
    }
}
