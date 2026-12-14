package com.nanami.klickui

import com.nanami.klickui.components.lists.KlickSwipeActionValue
import com.nanami.klickui.components.lists.applyKlickSwipeDragDelta
import com.nanami.klickui.components.lists.calculateKlickSwipeOffset
import com.nanami.klickui.components.lists.resolveKlickSwipeTargetOffsetPx
import com.nanami.klickui.components.lists.resolveKlickSwipeTargetValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickSwipeActionItemTest {
    @Test
    fun clampsDisplacementWhenStartOrEndActionsAreMissing() {
        assertEquals(
            0f,
            calculateKlickSwipeOffset(
                rawOffsetPx = 120f,
                startWidthPx = 0f,
                endWidthPx = 160f,
                maxOvertravelPx = 40f,
            ),
            0.001f,
        )
        assertEquals(
            -80f,
            calculateKlickSwipeOffset(
                rawOffsetPx = -80f,
                startWidthPx = 0f,
                endWidthPx = 160f,
                maxOvertravelPx = 40f,
            ),
            0.001f,
        )

        assertEquals(
            0f,
            calculateKlickSwipeOffset(
                rawOffsetPx = -120f,
                startWidthPx = 160f,
                endWidthPx = 0f,
                maxOvertravelPx = 40f,
            ),
            0.001f,
        )
        assertEquals(
            90f,
            calculateKlickSwipeOffset(
                rawOffsetPx = 90f,
                startWidthPx = 160f,
                endWidthPx = 0f,
                maxOvertravelPx = 40f,
            ),
            0.001f,
        )

        assertEquals(
            0f,
            applyKlickSwipeDragDelta(
                currentOffsetPx = 0f,
                deltaPx = 45f,
                startWidthPx = 0f,
                endWidthPx = 160f,
                maxOvertravelPx = 40f,
            ),
            0.001f,
        )
        assertEquals(
            0f,
            applyKlickSwipeDragDelta(
                currentOffsetPx = 0f,
                deltaPx = -45f,
                startWidthPx = 160f,
                endWidthPx = 0f,
                maxOvertravelPx = 40f,
            ),
            0.001f,
        )
    }

    @Test
    fun appliesAsymptoticOvertravelDampingAndImmediateLinearReturn() {
        val startWidth = 160f
        val endWidth = 140f
        val maxOvertravel = 40f

        assertEquals(
            startWidth,
            calculateKlickSwipeOffset(startWidth, startWidth, endWidth, maxOvertravel),
            0.001f,
        )
        assertEquals(
            -endWidth,
            calculateKlickSwipeOffset(-endWidth, startWidth, endWidth, maxOvertravel),
            0.001f,
        )

        val slightOverStart = calculateKlickSwipeOffset(200f, startWidth, endWidth, maxOvertravel)
        val hugeOverStart = calculateKlickSwipeOffset(10_000f, startWidth, endWidth, maxOvertravel)
        assertTrue(slightOverStart > startWidth)
        assertTrue(slightOverStart < 200f)
        assertTrue(hugeOverStart > slightOverStart)
        assertTrue(hugeOverStart < startWidth + maxOvertravel)

        val slightOverEnd = calculateKlickSwipeOffset(-180f, startWidth, endWidth, maxOvertravel)
        val hugeOverEnd = calculateKlickSwipeOffset(-10_000f, startWidth, endWidth, maxOvertravel)
        assertTrue(slightOverEnd < -endWidth)
        assertTrue(slightOverEnd > -180f)
        assertTrue(hugeOverEnd < slightOverEnd)
        assertTrue(hugeOverEnd > -(endWidth + maxOvertravel))

        assertEquals(
            startWidth,
            calculateKlickSwipeOffset(260f, startWidth, endWidth, maxOvertravelPx = 0f),
            0.001f,
        )

        val pushed = applyKlickSwipeDragDelta(
            currentOffsetPx = startWidth,
            deltaPx = 50f,
            startWidthPx = startWidth,
            endWidthPx = endWidth,
            maxOvertravelPx = maxOvertravel,
        )
        assertTrue(pushed > startWidth && pushed < startWidth + 50f)

        val pulledBack = applyKlickSwipeDragDelta(
            currentOffsetPx = pushed,
            deltaPx = -5f,
            startWidthPx = startWidth,
            endWidthPx = endWidth,
            maxOvertravelPx = maxOvertravel,
        )
        assertEquals(pushed - 5f, pulledBack, 0.001f)
    }

    @Test
    fun resolvesTargetValueAtPositionalAndVelocityThresholds() {
        val startWidth = 200f
        val endWidth = 160f
        val threshold = 0.45f
        val velocityThreshold = 900f

        assertEquals(
            KlickSwipeActionValue.Closed,
            resolveKlickSwipeTargetValue(
                offsetPx = startWidth * threshold - 0.1f,
                velocityPxPerSec = 0f,
                startWidthPx = startWidth,
                endWidthPx = endWidth,
                positionalThresholdFraction = threshold,
                velocityThresholdPxPerSec = velocityThreshold,
            ),
        )
        assertEquals(
            KlickSwipeActionValue.StartOpen,
            resolveKlickSwipeTargetValue(
                offsetPx = startWidth * threshold,
                velocityPxPerSec = 0f,
                startWidthPx = startWidth,
                endWidthPx = endWidth,
                positionalThresholdFraction = threshold,
                velocityThresholdPxPerSec = velocityThreshold,
            ),
        )

        assertEquals(
            KlickSwipeActionValue.Closed,
            resolveKlickSwipeTargetValue(
                offsetPx = -(endWidth * threshold - 0.1f),
                velocityPxPerSec = 0f,
                startWidthPx = startWidth,
                endWidthPx = endWidth,
                positionalThresholdFraction = threshold,
                velocityThresholdPxPerSec = velocityThreshold,
            ),
        )
        assertEquals(
            KlickSwipeActionValue.EndOpen,
            resolveKlickSwipeTargetValue(
                offsetPx = -(endWidth * threshold),
                velocityPxPerSec = 0f,
                startWidthPx = startWidth,
                endWidthPx = endWidth,
                positionalThresholdFraction = threshold,
                velocityThresholdPxPerSec = velocityThreshold,
            ),
        )

        assertEquals(
            KlickSwipeActionValue.StartOpen,
            resolveKlickSwipeTargetValue(
                offsetPx = 10f,
                velocityPxPerSec = velocityThreshold,
                startWidthPx = startWidth,
                endWidthPx = endWidth,
                positionalThresholdFraction = threshold,
                velocityThresholdPxPerSec = velocityThreshold,
            ),
        )
        assertEquals(
            KlickSwipeActionValue.Closed,
            resolveKlickSwipeTargetValue(
                offsetPx = 10f,
                velocityPxPerSec = velocityThreshold - 1f,
                startWidthPx = startWidth,
                endWidthPx = endWidth,
                positionalThresholdFraction = threshold,
                velocityThresholdPxPerSec = velocityThreshold,
            ),
        )
        assertEquals(
            KlickSwipeActionValue.Closed,
            resolveKlickSwipeTargetValue(
                offsetPx = 180f,
                velocityPxPerSec = -velocityThreshold,
                startWidthPx = startWidth,
                endWidthPx = endWidth,
                positionalThresholdFraction = threshold,
                velocityThresholdPxPerSec = velocityThreshold,
            ),
        )

        assertEquals(
            KlickSwipeActionValue.EndOpen,
            resolveKlickSwipeTargetValue(
                offsetPx = -10f,
                velocityPxPerSec = -velocityThreshold,
                startWidthPx = startWidth,
                endWidthPx = endWidth,
                positionalThresholdFraction = threshold,
                velocityThresholdPxPerSec = velocityThreshold,
            ),
        )
        assertEquals(
            KlickSwipeActionValue.Closed,
            resolveKlickSwipeTargetValue(
                offsetPx = -140f,
                velocityPxPerSec = velocityThreshold,
                startWidthPx = startWidth,
                endWidthPx = endWidth,
                positionalThresholdFraction = threshold,
                velocityThresholdPxPerSec = velocityThreshold,
            ),
        )

        assertEquals(
            KlickSwipeActionValue.Closed,
            resolveKlickSwipeTargetValue(
                offsetPx = 0f,
                velocityPxPerSec = velocityThreshold + 500f,
                startWidthPx = 0f,
                endWidthPx = endWidth,
                positionalThresholdFraction = threshold,
                velocityThresholdPxPerSec = velocityThreshold,
            ),
        )
        assertEquals(
            KlickSwipeActionValue.EndOpen,
            resolveKlickSwipeTargetValue(
                offsetPx = 0f,
                velocityPxPerSec = -velocityThreshold,
                startWidthPx = 0f,
                endWidthPx = endWidth,
                positionalThresholdFraction = threshold,
                velocityThresholdPxPerSec = velocityThreshold,
            ),
        )

        assertEquals(0f, resolveKlickSwipeTargetOffsetPx(KlickSwipeActionValue.Closed, startWidth, endWidth), 0.001f)
        assertEquals(startWidth, resolveKlickSwipeTargetOffsetPx(KlickSwipeActionValue.StartOpen, startWidth, endWidth), 0.001f)
        assertEquals(-endWidth, resolveKlickSwipeTargetOffsetPx(KlickSwipeActionValue.EndOpen, startWidth, endWidth), 0.001f)
    }
}
