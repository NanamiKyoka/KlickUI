package com.nanami.klickui

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.nanami.klickui.components.overlays.KlickTooltipPlacement
import com.nanami.klickui.components.overlays.KlickTooltipState
import com.nanami.klickui.components.overlays.KlickTooltipTone
import com.nanami.klickui.components.overlays.calculateKlickTooltipPosition
import com.nanami.klickui.components.overlays.resolveKlickTooltipStyle
import com.nanami.klickui.theme.generateKlickColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickTooltipAndPopoverTest {
    private val window = IntSize(width = 1080, height = 1920)
    private val shadowPx = 8
    private val bodyWidth = 200
    private val bodyHeight = 80
    private val popupSize = IntSize(width = bodyWidth + shadowPx, height = bodyHeight + shadowPx)
    private val gapPx = 12
    private val edgeMarginPx = 16

    @Test
    fun calculatesExactCoordinatesForAllDirectionsInLtrAndRtl() {
        val anchor = IntRect(left = 440, top = 800, right = 560, bottom = 860)

        val auto = calculateKlickTooltipPosition(
            anchorBounds = anchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Auto,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.Top, auto.resolvedPlacement)
        assertEquals(IntOffset(x = 400, y = anchor.top - bodyHeight - gapPx), auto.offset)

        val bottom = calculateKlickTooltipPosition(
            anchorBounds = anchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Bottom,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.Bottom, bottom.resolvedPlacement)
        assertEquals(IntOffset(x = 400, y = anchor.bottom + gapPx), bottom.offset)

        val ltrStart = calculateKlickTooltipPosition(
            anchorBounds = anchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Start,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.Start, ltrStart.resolvedPlacement)
        assertEquals(IntOffset(x = anchor.left - bodyWidth - gapPx, y = 790), ltrStart.offset)

        val ltrEnd = calculateKlickTooltipPosition(
            anchorBounds = anchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.End,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.End, ltrEnd.resolvedPlacement)
        assertEquals(IntOffset(x = anchor.right + gapPx, y = 790), ltrEnd.offset)

        val rtlStart = calculateKlickTooltipPosition(
            anchorBounds = anchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Rtl,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Start,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.Start, rtlStart.resolvedPlacement)
        assertEquals(IntOffset(x = anchor.right + gapPx, y = 790), rtlStart.offset)

        val rtlEnd = calculateKlickTooltipPosition(
            anchorBounds = anchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Rtl,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.End,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.End, rtlEnd.resolvedPlacement)
        assertEquals(IntOffset(x = anchor.left - bodyWidth - gapPx, y = 790), rtlEnd.offset)
    }

    @Test
    fun flipsAutomaticallyWhenNearTopAndBottomEdges() {
        val topAnchor = IntRect(left = 440, top = 24, right = 560, bottom = 72)
        val flippedToBottom = calculateKlickTooltipPosition(
            anchorBounds = topAnchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Top,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.Bottom, flippedToBottom.resolvedPlacement)
        assertEquals(topAnchor.bottom + gapPx, flippedToBottom.offset.y)

        val autoNearTop = calculateKlickTooltipPosition(
            anchorBounds = topAnchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Auto,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.Bottom, autoNearTop.resolvedPlacement)
        assertEquals(topAnchor.bottom + gapPx, autoNearTop.offset.y)

        val bottomAnchor = IntRect(left = 440, top = 1840, right = 560, bottom = 1892)
        val flippedToTop = calculateKlickTooltipPosition(
            anchorBounds = bottomAnchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Bottom,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.Top, flippedToTop.resolvedPlacement)
        assertEquals(bottomAnchor.top - bodyHeight - gapPx, flippedToTop.offset.y)
    }

    @Test
    fun flipsAutomaticallyWhenNearLeftAndRightEdgesInLtrAndRtl() {
        val leftAnchor = IntRect(left = 20, top = 800, right = 100, bottom = 860)
        val ltrFlippedToEnd = calculateKlickTooltipPosition(
            anchorBounds = leftAnchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Start,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.End, ltrFlippedToEnd.resolvedPlacement)
        assertEquals(leftAnchor.right + gapPx, ltrFlippedToEnd.offset.x)

        val rightAnchor = IntRect(left = 980, top = 800, right = 1060, bottom = 860)
        val ltrFlippedToStart = calculateKlickTooltipPosition(
            anchorBounds = rightAnchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.End,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.Start, ltrFlippedToStart.resolvedPlacement)
        assertEquals(rightAnchor.left - bodyWidth - gapPx, ltrFlippedToStart.offset.x)

        val rtlFlippedToEnd = calculateKlickTooltipPosition(
            anchorBounds = rightAnchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Rtl,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Start,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.End, rtlFlippedToEnd.resolvedPlacement)
        assertEquals(rightAnchor.left - bodyWidth - gapPx, rtlFlippedToEnd.offset.x)

        val rtlFlippedToStart = calculateKlickTooltipPosition(
            anchorBounds = leftAnchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Rtl,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.End,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.Start, rtlFlippedToStart.resolvedPlacement)
        assertEquals(leftAnchor.right + gapPx, rtlFlippedToStart.offset.x)
    }

    @Test
    fun autoFallsBackToHorizontalWhenVerticalSpaceIsInsufficientAndClampsCrossAxis() {
        val shortWindow = IntSize(width = 1080, height = 160)
        val centerAnchor = IntRect(left = 440, top = 50, right = 540, bottom = 110)

        val result = calculateKlickTooltipPosition(
            anchorBounds = centerAnchor,
            windowSize = shortWindow,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Auto,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(KlickTooltipPlacement.End, result.resolvedPlacement)
        assertEquals(centerAnchor.right + gapPx, result.offset.x)
        assertTrue(result.offset.y >= edgeMarginPx)
        assertTrue(result.offset.y + popupSize.height <= shortWindow.height - edgeMarginPx)
    }

    @Test
    fun clampsWithinViewportMarginsIncludingShadowReserve() {
        val topLeftAnchor = IntRect(left = 4, top = 8, right = 44, bottom = 48)
        val topLeftResult = calculateKlickTooltipPosition(
            anchorBounds = topLeftAnchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Bottom,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(edgeMarginPx, topLeftResult.offset.x)

        val bottomRightAnchor = IntRect(left = 1030, top = 1860, right = 1076, bottom = 1910)
        val bottomRightResult = calculateKlickTooltipPosition(
            anchorBounds = bottomRightAnchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Top,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
            extraOffset = IntOffset(x = 24, y = 0),
        )
        assertEquals(window.width - popupSize.width - edgeMarginPx, bottomRightResult.offset.x)

        val tinyWindow = IntSize(width = 140, height = 60)
        val tinyResult = calculateKlickTooltipPosition(
            anchorBounds = IntRect(left = 40, top = 20, right = 80, bottom = 40),
            windowSize = tinyWindow,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            preferredPlacement = KlickTooltipPlacement.Auto,
            shadowOffsetPx = shadowPx,
            gapPx = gapPx,
            edgeMarginPx = edgeMarginPx,
        )
        assertEquals(IntOffset(x = 0, y = 0), tinyResult.offset)
    }

    @Test
    fun tooltipStateTransitionsBetweenVisibleAndDismissed() {
        val defaultState = KlickTooltipState()
        assertFalse(defaultState.isVisible)

        defaultState.show()
        assertTrue(defaultState.isVisible)
        defaultState.show()
        assertTrue(defaultState.isVisible)

        defaultState.dismiss()
        assertFalse(defaultState.isVisible)
        defaultState.dismiss()
        assertFalse(defaultState.isVisible)

        val initiallyVisible = KlickTooltipState(initialIsVisible = true)
        assertTrue(initiallyVisible.isVisible)
        initiallyVisible.dismiss()
        assertFalse(initiallyVisible.isVisible)
    }

    @Test
    fun tooltipToneResolvesSurfaceAndInversePalettes() {
        val lightColors = generateKlickColors(darkTheme = false)
        val darkColors = generateKlickColors(darkTheme = true)

        val lightSurface = resolveKlickTooltipStyle(KlickTooltipTone.Surface, lightColors)
        assertEquals(lightColors.surfaceElevated, lightSurface.backgroundColor)
        assertEquals(lightColors.onSurface, lightSurface.contentColor)
        assertEquals(lightColors.outline, lightSurface.borderColor)

        val lightInverse = resolveKlickTooltipStyle(KlickTooltipTone.Inverse, lightColors)
        assertEquals(lightColors.inverseSurface, lightInverse.backgroundColor)
        assertEquals(lightColors.onInverseSurface, lightInverse.contentColor)
        assertEquals(lightColors.borderColorFor(lightColors.inverseSurface), lightInverse.borderColor)

        val darkInverse = resolveKlickTooltipStyle(KlickTooltipTone.Inverse, darkColors)
        assertEquals(darkColors.inverseSurface, darkInverse.backgroundColor)
        assertEquals(darkColors.onInverseSurface, darkInverse.contentColor)
        assertEquals(darkColors.borderColorFor(darkColors.inverseSurface), darkInverse.borderColor)
    }
}
