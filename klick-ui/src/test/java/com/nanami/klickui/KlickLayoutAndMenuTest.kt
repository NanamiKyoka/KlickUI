package com.nanami.klickui

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.resolveKlickButtonStyleSpec
import com.nanami.klickui.components.lists.resolveKlickExpandArrowRotation
import com.nanami.klickui.components.lists.resolveKlickExpandableBadgeText
import com.nanami.klickui.components.navigation.resolveKlickScaffoldBarHorizontalMargin
import com.nanami.klickui.components.navigation.resolveKlickScaffoldFabX
import com.nanami.klickui.components.navigation.resolveKlickScaffoldMetrics
import com.nanami.klickui.components.overlays.KlickPopupMenuEntry
import com.nanami.klickui.components.overlays.KlickPopupMenuGroup
import com.nanami.klickui.components.overlays.calculateKlickPopupMenuPosition
import com.nanami.klickui.components.overlays.flattenKlickPopupMenuGroups
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickLayoutAndMenuTest {
    @Test
    fun flattenPopupMenuGroupsSkipsEmptyGroupsAndAddsDividersBetweenNonEmptyGroups() {
        val flattened = flattenKlickPopupMenuGroups(
            listOf(
                KlickPopupMenuGroup(title = "Empty", items = emptyList()),
                KlickPopupMenuGroup(
                    title = "Primary",
                    items = listOf(
                        KlickPopupMenuEntry.Item(label = "Edit", onClick = {}),
                        KlickPopupMenuEntry.Item(label = "Copy", onClick = {}),
                    ),
                ),
                KlickPopupMenuGroup(items = emptyList()),
                KlickPopupMenuGroup(
                    title = null,
                    items = listOf(
                        KlickPopupMenuEntry.Item(label = "Delete", destructive = true, onClick = {}),
                    ),
                ),
            ),
        )

        assertEquals(5, flattened.size)
        assertTrue(flattened[0] is KlickPopupMenuEntry.SectionHeader)
        assertEquals("Primary", (flattened[0] as KlickPopupMenuEntry.SectionHeader).title)
        assertEquals("Edit", (flattened[1] as KlickPopupMenuEntry.Item).label)
        assertEquals("Copy", (flattened[2] as KlickPopupMenuEntry.Item).label)
        assertEquals(KlickPopupMenuEntry.Divider, flattened[3])
        assertEquals("Delete", (flattened[4] as KlickPopupMenuEntry.Item).label)
    }

    @Test
    fun popupMenuPositionAlignsCardEdgesInLtrAndRtlWithShadowCompensation() {
        val anchor = IntRect(left = 300, top = 120, right = 380, bottom = 200)
        val window = IntSize(width = 1080, height = 1920)
        val shadowPx = 8
        val bodyWidth = 220
        val bodyHeight = 240
        val popupSize = IntSize(width = bodyWidth + shadowPx, height = bodyHeight + shadowPx)

        val ltrStart = calculateKlickPopupMenuPosition(
            anchorBounds = anchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            horizontalAlignment = Alignment.Start,
            shadowOffsetPx = shadowPx,
            verticalGapPx = 12,
            edgeMarginPx = 16,
        )
        assertFalse(ltrStart.openedAbove)
        assertEquals(300, ltrStart.offset.x)
        assertEquals(212, ltrStart.offset.y)

        val ltrEnd = calculateKlickPopupMenuPosition(
            anchorBounds = anchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            horizontalAlignment = Alignment.End,
            shadowOffsetPx = shadowPx,
            verticalGapPx = 12,
            edgeMarginPx = 16,
        )
        assertEquals(anchor.right, ltrEnd.offset.x + bodyWidth)

        val rtlStart = calculateKlickPopupMenuPosition(
            anchorBounds = anchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Rtl,
            popupContentSize = popupSize,
            horizontalAlignment = Alignment.Start,
            shadowOffsetPx = shadowPx,
            verticalGapPx = 12,
            edgeMarginPx = 16,
        )
        assertEquals(anchor.right, rtlStart.offset.x + bodyWidth)

        val rtlEnd = calculateKlickPopupMenuPosition(
            anchorBounds = anchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Rtl,
            popupContentSize = popupSize,
            horizontalAlignment = Alignment.End,
            shadowOffsetPx = shadowPx,
            verticalGapPx = 12,
            edgeMarginPx = 16,
        )
        assertEquals(anchor.left, rtlEnd.offset.x)
    }

    @Test
    fun popupMenuPositionFlipsAboveAndClampsToWindowEdges() {
        val bottomAnchor = IntRect(left = 900, top = 1720, right = 1040, bottom = 1800)
        val window = IntSize(width = 1080, height = 1920)
        val shadowPx = 8
        val bodyWidth = 240
        val bodyHeight = 200
        val popupSize = IntSize(width = bodyWidth + shadowPx, height = bodyHeight + shadowPx)

        val placement = calculateKlickPopupMenuPosition(
            anchorBounds = bottomAnchor,
            windowSize = window,
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popupSize,
            horizontalAlignment = Alignment.Start,
            shadowOffsetPx = shadowPx,
            verticalGapPx = 12,
            edgeMarginPx = 16,
            extraOffset = IntOffset(x = 20, y = 0),
        )

        assertTrue(placement.openedAbove)
        assertEquals(1080 - popupSize.width - 16, placement.offset.x)
        assertEquals(bottomAnchor.top - bodyHeight - 12, placement.offset.y)
    }

    @Test
    fun expandableCardHelpersResolveArrowRotationAndBadgeText() {
        assertEquals(0f, resolveKlickExpandArrowRotation(expanded = false), 0.001f)
        assertEquals(180f, resolveKlickExpandArrowRotation(expanded = true), 0.001f)

        assertEquals("NEW", resolveKlickExpandableBadgeText(badgeText = " NEW ", count = 12))
        assertEquals("12", resolveKlickExpandableBadgeText(badgeText = null, count = 12))
        assertEquals("99+", resolveKlickExpandableBadgeText(badgeText = " ", count = 150))
        assertNull(resolveKlickExpandableBadgeText(badgeText = null, count = -1))
        assertNull(resolveKlickExpandableBadgeText(badgeText = null, count = null))
    }

    @Test
    fun buttonStyleSpecDisablesShadowAndDefaultsBorderlessForGhostVariant() {
        val ghostDefault = resolveKlickButtonStyleSpec(
            variant = KlickButtonVariant.Ghost,
            interactive = true,
            defaultBorderWidth = 1.5.dp,
            defaultPressTranslation = 2.dp,
        )
        assertFalse(ghostDefault.shadowEnabled)
        assertEquals(0.dp, ghostDefault.borderWidth)
        assertEquals(1.dp, ghostDefault.pressTranslation)

        val ghostThinBorder = resolveKlickButtonStyleSpec(
            variant = KlickButtonVariant.Ghost,
            interactive = true,
            defaultBorderWidth = 1.5.dp,
            defaultPressTranslation = 2.dp,
            borderWidthOverride = 1.dp,
        )
        assertFalse(ghostThinBorder.shadowEnabled)
        assertEquals(1.dp, ghostThinBorder.borderWidth)

        val ghostDisabled = resolveKlickButtonStyleSpec(
            variant = KlickButtonVariant.Ghost,
            interactive = false,
            defaultBorderWidth = 1.5.dp,
            defaultPressTranslation = 2.dp,
            borderWidthOverride = (-2).dp,
        )
        assertFalse(ghostDisabled.shadowEnabled)
        assertEquals(0.dp, ghostDisabled.borderWidth)
        assertEquals(0.dp, ghostDisabled.pressTranslation)

        val primaryInteractive = resolveKlickButtonStyleSpec(
            variant = KlickButtonVariant.Primary,
            interactive = true,
            defaultBorderWidth = 1.5.dp,
            defaultPressTranslation = 3.dp,
        )
        assertTrue(primaryInteractive.shadowEnabled)
        assertEquals(1.5.dp, primaryInteractive.borderWidth)
        assertEquals(3.dp, primaryInteractive.pressTranslation)
    }

    @Test
    fun scaffoldMetricsAndFabPositionHandleBarsFabAndInsets() {
        val withBottomBarAndFab = resolveKlickScaffoldMetrics(
            topBarHeight = 72.dp,
            bottomBarHeight = 96.dp,
            fabHeight = 56.dp,
            topInset = 24.dp,
            bottomInset = 16.dp,
            gutterMd = 12.dp,
            gutterLg = 16.dp,
        )
        assertEquals(72.dp, withBottomBarAndFab.contentTopPadding)
        assertEquals(180.dp, withBottomBarAndFab.contentBottomPadding)
        assertEquals(108.dp, withBottomBarAndFab.fabBottomOffset)
        assertEquals(176.dp, withBottomBarAndFab.toastBottomOffset)

        val bottomBarOnly = resolveKlickScaffoldMetrics(
            topBarHeight = 72.dp,
            bottomBarHeight = 96.dp,
            fabHeight = 0.dp,
            topInset = 24.dp,
            bottomInset = 16.dp,
            gutterMd = 12.dp,
            gutterLg = 16.dp,
        )
        assertEquals(72.dp, bottomBarOnly.contentTopPadding)
        assertEquals(112.dp, bottomBarOnly.contentBottomPadding)
        assertEquals(108.dp, bottomBarOnly.fabBottomOffset)
        assertEquals(112.dp, bottomBarOnly.toastBottomOffset)

        assertEquals(16.dp, resolveKlickScaffoldBarHorizontalMargin(true, 16.dp))
        assertEquals(0.dp, resolveKlickScaffoldBarHorizontalMargin(false, 16.dp))
        assertEquals(0.dp, resolveKlickScaffoldBarHorizontalMargin(true, (-4).dp))

        val fabOnly = resolveKlickScaffoldMetrics(
            topBarHeight = 0.dp,
            bottomBarHeight = 0.dp,
            fabHeight = 56.dp,
            topInset = 24.dp,
            bottomInset = 16.dp,
            gutterMd = 12.dp,
            gutterLg = 16.dp,
        )
        assertEquals(24.dp, fabOnly.contentTopPadding)
        assertEquals(104.dp, fabOnly.contentBottomPadding)
        assertEquals(32.dp, fabOnly.fabBottomOffset)
        assertEquals(100.dp, fabOnly.toastBottomOffset)

        val bare = resolveKlickScaffoldMetrics(
            topBarHeight = 0.dp,
            bottomBarHeight = 0.dp,
            fabHeight = 0.dp,
            topInset = 20.dp,
            bottomInset = 12.dp,
            gutterMd = 12.dp,
            gutterLg = 16.dp,
        )
        assertEquals(20.dp, bare.contentTopPadding)
        assertEquals(12.dp, bare.contentBottomPadding)
        assertEquals(28.dp, bare.toastBottomOffset)

        assertEquals(
            1080 - 20 - 48 - 168,
            resolveKlickScaffoldFabX(
                layoutWidth = 1080,
                fabWidth = 168,
                leftInsetPx = 10,
                rightInsetPx = 20,
                horizontalMarginPx = 48,
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            10 + 48,
            resolveKlickScaffoldFabX(
                layoutWidth = 1080,
                fabWidth = 168,
                leftInsetPx = 10,
                rightInsetPx = 20,
                horizontalMarginPx = 48,
                layoutDirection = LayoutDirection.Rtl,
            ),
        )
    }
}
