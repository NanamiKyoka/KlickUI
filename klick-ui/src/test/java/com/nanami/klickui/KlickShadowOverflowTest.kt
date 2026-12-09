package com.nanami.klickui

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import com.nanami.klickui.components.foundation.resolveKlickHardShadowExpandedConstraints
import com.nanami.klickui.components.foundation.resolveKlickHardShadowLayoutSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickShadowOverflowTest {
    @Test
    fun expandedConstraintsPreserveZeroMinAndUnboundedAxesWhileExpandingBoundedBounds() {
        val base = Constraints(
            minWidth = 0,
            maxWidth = 300,
            minHeight = 0,
            maxHeight = Constraints.Infinity,
        )
        val expanded = resolveKlickHardShadowExpandedConstraints(constraints = base, shadowPx = 6)

        assertEquals(0, expanded.minWidth)
        assertEquals(306, expanded.maxWidth)
        assertEquals(0, expanded.minHeight)
        assertFalse(expanded.hasBoundedHeight)

        val fixed = Constraints(
            minWidth = 240,
            maxWidth = 240,
            minHeight = 120,
            maxHeight = 400,
        )
        val expandedFixed = resolveKlickHardShadowExpandedConstraints(constraints = fixed, shadowPx = 8)

        assertEquals(248, expandedFixed.minWidth)
        assertEquals(248, expandedFixed.maxWidth)
        assertEquals(128, expandedFixed.minHeight)
        assertEquals(408, expandedFixed.maxHeight)
        assertTrue(expandedFixed.hasBoundedWidth)
        assertTrue(expandedFixed.hasBoundedHeight)

        assertEquals(base, resolveKlickHardShadowExpandedConstraints(constraints = base, shadowPx = 0))
        assertEquals(base, resolveKlickHardShadowExpandedConstraints(constraints = base, shadowPx = -4))
    }

    @Test
    fun layoutSizeSubtractsShadowAndClampsWithinOriginalConstraints() {
        val scrollConstraints = Constraints(
            minWidth = 300,
            maxWidth = 300,
            minHeight = 0,
            maxHeight = 500,
        )

        assertEquals(
            IntSize(width = 300, height = 180),
            resolveKlickHardShadowLayoutSize(
                constraints = scrollConstraints,
                measuredWidth = 306,
                measuredHeight = 186,
                shadowPx = 6,
            ),
        )

        assertEquals(
            IntSize(width = 300, height = 500),
            resolveKlickHardShadowLayoutSize(
                constraints = scrollConstraints,
                measuredWidth = 306,
                measuredHeight = 506,
                shadowPx = 6,
            ),
        )

        assertEquals(
            IntSize(width = 300, height = 0),
            resolveKlickHardShadowLayoutSize(
                constraints = scrollConstraints,
                measuredWidth = 306,
                measuredHeight = 6,
                shadowPx = 6,
            ),
        )

        assertEquals(
            IntSize(width = 300, height = 220),
            resolveKlickHardShadowLayoutSize(
                constraints = scrollConstraints,
                measuredWidth = 300,
                measuredHeight = 220,
                shadowPx = 0,
            ),
        )
    }
}
