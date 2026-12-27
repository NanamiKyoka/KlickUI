package com.nanami.klickui

import com.nanami.klickui.components.lists.KlickReorderVisibleItem
import com.nanami.klickui.components.lists.calculateKlickReorderCompensatedOffsetPx
import com.nanami.klickui.components.lists.calculateKlickReorderEdgeAutoScrollPxPerSec
import com.nanami.klickui.components.lists.klickReordered
import com.nanami.klickui.components.lists.remapKlickReorderLogicalIndicesAfterMove
import com.nanami.klickui.components.lists.resolveKlickReorderAdjacentMove
import com.nanami.klickui.components.lists.resolveKlickReorderTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickReorderableListTest {

    @Test
    fun klickReorderedMovesItemsImmutablyAndSafelyIgnoresInvalidBounds() {
        val source = listOf("A", "B", "C", "D")
        assertEquals(listOf("B", "C", "A", "D"), source.klickReordered(0, 2))
        assertEquals(listOf("D", "A", "B", "C"), source.klickReordered(3, 0))
        assertEquals(source, source.klickReordered(1, 1))
        assertEquals(source, source.klickReordered(-1, 2))
        assertEquals(source, source.klickReordered(0, 9))
        assertEquals(listOf("A", "B", "C", "D"), source)
    }

    @Test
    fun resolveTargetPreventsOscillationAcrossHeterogeneousItemHeights() {
        // Short item A (48px) above Tall item B (120px) with 8px gap
        val beforeSwap = listOf(
            KlickReorderVisibleItem(key = "A", layoutIndex = 0, logicalIndex = 0, offset = 0, size = 48),
            KlickReorderVisibleItem(key = "B", layoutIndex = 1, logicalIndex = 1, offset = 56, size = 120),
        )
        // B.center = 56 + 60 = 116; A.dragBottom = 48 + dragOffset
        assertNull(resolveKlickReorderTarget("A", dragOffsetPx = 68f, visibleItems = beforeSwap, hysteresisPx = 4f))
        val targetDown = resolveKlickReorderTarget("A", dragOffsetPx = 73f, visibleItems = beforeSwap, hysteresisPx = 4f)
        assertEquals("B", targetDown?.key)
        assertEquals(1, targetDown?.logicalIndex)

        // Immediately after swap: B moves to [0..120] (center 60), A moves to [128..176].
        // Compensated dragOffset keeps A at visual top = 73px => offset = 73 - 128 = -55px.
        val compensated = calculateKlickReorderCompensatedOffsetPx(
            currentDragOffsetPx = 73f,
            oldItemOffsetPx = 0,
            newItemOffsetPx = 128,
        )
        assertEquals(-55f, compensated, 0.001f)

        val afterSwap = listOf(
            KlickReorderVisibleItem(key = "B", layoutIndex = 0, logicalIndex = 0, offset = 0, size = 120),
            KlickReorderVisibleItem(key = "A", layoutIndex = 1, logicalIndex = 1, offset = 128, size = 48),
        )
        // Must NOT bounce back immediately!
        assertNull(resolveKlickReorderTarget("A", dragOffsetPx = compensated, visibleItems = afterSwap, hysteresisPx = 4f))

        // Only swaps back up once user drags A's top past B.center - hysteresis (60 - 4 = 56)
        val targetUp = resolveKlickReorderTarget("A", dragOffsetPx = -73f, visibleItems = afterSwap, hysteresisPx = 4f)
        assertEquals("B", targetUp?.key)
        assertEquals(0, targetUp?.logicalIndex)
    }

    @Test
    fun resolveTargetRespectsHeaderLayoutOffsetAndCanDragOverRules() {
        // Simulates a LazyColumn with 2 non-reorderable header items (layoutIndex 0, 1)
        // followed by reorderable items with logical indices 0, 1, 2 (layoutIndex 2, 3, 4).
        val visible = listOf(
            KlickReorderVisibleItem(key = "pinned", layoutIndex = 2, logicalIndex = 0, offset = 120, size = 60),
            KlickReorderVisibleItem(key = "row1", layoutIndex = 3, logicalIndex = 1, offset = 188, size = 60),
            KlickReorderVisibleItem(key = "row2", layoutIndex = 4, logicalIndex = 2, offset = 256, size = 60),
        )

        // Dragging row1 upward over pinned logicalIndex=0 blocked by canDragOver
        val blocked = resolveKlickReorderTarget(
            draggedKey = "row1",
            dragOffsetPx = -70f,
            visibleItems = visible,
            canDragOver = { _, to -> to != 0 },
        )
        assertNull(blocked)

        // Dragging row2 upward over row1 succeeds with logicalIndex 1 (not layoutIndex 3)
        val allowed = resolveKlickReorderTarget(
            draggedKey = "row2",
            dragOffsetPx = -50f,
            visibleItems = visible,
            canDragOver = { _, to -> to != 0 },
        )
        assertEquals("row1", allowed?.key)
        assertEquals(1, allowed?.logicalIndex)
        assertEquals(3, allowed?.layoutIndex)
    }

    @Test
    fun edgeAutoScrollCurveIsZeroInSafeZoneAndMonotonicNearEdges() {
        // Middle safe zone -> 0
        assertEquals(
            0f,
            calculateKlickReorderEdgeAutoScrollPxPerSec(
                dragTopPx = 150f,
                dragBottomPx = 210f,
                viewportStartPx = 0f,
                viewportEndPx = 600f,
                edgeThresholdPx = 60f,
                maxSpeedPxPerSec = 800f,
            ),
            0.001f,
        )

        // Top edge scroll is negative and strictly increases in magnitude as item nears edge
        val topHalf = calculateKlickReorderEdgeAutoScrollPxPerSec(
            dragTopPx = 30f,
            dragBottomPx = 90f,
            viewportStartPx = 0f,
            viewportEndPx = 600f,
            edgeThresholdPx = 60f,
            maxSpeedPxPerSec = 800f,
        )
        val topFull = calculateKlickReorderEdgeAutoScrollPxPerSec(
            dragTopPx = -10f,
            dragBottomPx = 50f,
            viewportStartPx = 0f,
            viewportEndPx = 600f,
            edgeThresholdPx = 60f,
            maxSpeedPxPerSec = 800f,
        )
        assertEquals(-200f, topHalf, 0.01f) // (0.5^2) * -800
        assertEquals(-800f, topFull, 0.01f)
        assertTrue(topFull < topHalf)

        // Bottom edge scroll is positive and caps at maxSpeedPxPerSec
        val bottomHalf = calculateKlickReorderEdgeAutoScrollPxPerSec(
            dragTopPx = 510f,
            dragBottomPx = 570f,
            viewportStartPx = 0f,
            viewportEndPx = 600f,
            edgeThresholdPx = 60f,
            maxSpeedPxPerSec = 800f,
        )
        val bottomFull = calculateKlickReorderEdgeAutoScrollPxPerSec(
            dragTopPx = 560f,
            dragBottomPx = 640f,
            viewportStartPx = 0f,
            viewportEndPx = 600f,
            edgeThresholdPx = 60f,
            maxSpeedPxPerSec = 800f,
        )
        assertEquals(200f, bottomHalf, 0.01f)
        assertEquals(800f, bottomFull, 0.01f)

        // Degenerate bounds return 0
        assertEquals(0f, calculateKlickReorderEdgeAutoScrollPxPerSec(0f, 50f, 0f, 0f, 60f, 800f), 0.001f)
        assertEquals(0f, calculateKlickReorderEdgeAutoScrollPxPerSec(0f, 50f, 0f, 600f, 0f, 800f), 0.001f)
    }

    @Test
    fun adjacentMoveAndLogicalIndexRemapStayConsistent() {
        assertNull(resolveKlickReorderAdjacentMove(0, 4, delta = -1))
        assertEquals(1, resolveKlickReorderAdjacentMove(0, 4, delta = 1))
        assertNull(resolveKlickReorderAdjacentMove(3, 4, delta = 1))
        assertEquals(2, resolveKlickReorderAdjacentMove(3, 4, delta = -1))

        // Skips locked index 0 when moving up from index 1
        assertNull(resolveKlickReorderAdjacentMove(1, 4, delta = -1) { _, to -> to != 0 })
        // Jumps over locked middle index 1 when moving down from index 0
        assertEquals(2, resolveKlickReorderAdjacentMove(0, 4, delta = 1) { _, to -> to != 1 })

        val indexMap = mutableMapOf<Any, Int>("a" to 0, "b" to 1, "c" to 2, "d" to 3)
        remapKlickReorderLogicalIndicesAfterMove(indexMap, fromIndex = 0, toIndex = 2)
        assertEquals(mapOf<Any, Int>("b" to 0, "c" to 1, "a" to 2, "d" to 3), indexMap)

        remapKlickReorderLogicalIndicesAfterMove(indexMap, fromIndex = 3, toIndex = 1)
        assertEquals(mapOf<Any, Int>("b" to 0, "d" to 1, "c" to 2, "a" to 3), indexMap)
    }
}
