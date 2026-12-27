package com.nanami.klickui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickButtonGroupItem
import com.nanami.klickui.components.controls.buildKlickButtonGroupOverflowEntries
import com.nanami.klickui.components.controls.calculateKlickButtonGroupVisibleCount
import com.nanami.klickui.components.controls.calculateKlickFabMenuExitDurationMillis
import com.nanami.klickui.components.controls.calculateKlickFabMenuItemDelayMillis
import com.nanami.klickui.components.controls.resolveKlickButtonGroupCellShape
import com.nanami.klickui.components.controls.resolveKlickButtonGroupItemDisplayLabel
import com.nanami.klickui.components.controls.resolveKlickButtonGroupToggleLeadingIcon
import com.nanami.klickui.components.controls.resolveKlickFabMenuEffectiveExpanded
import com.nanami.klickui.components.controls.resolveKlickFabMenuHorizontalAlignment
import com.nanami.klickui.components.controls.resolveKlickFabMenuIconRotation
import com.nanami.klickui.components.controls.resolveKlickFabMenuOpensUpward
import com.nanami.klickui.components.controls.resolveKlickFabMenuSafeContentPadding
import com.nanami.klickui.components.display.KlickCarouselIndicatorMode
import com.nanami.klickui.components.display.KlickCarouselStyle
import com.nanami.klickui.components.display.KlickCarouselVisibleItemMetrics
import com.nanami.klickui.components.display.calculateKlickCarouselFocalProgress
import com.nanami.klickui.components.display.resolveKlickCarouselActiveIndex
import com.nanami.klickui.components.display.resolveKlickCarouselIndicatorMode
import com.nanami.klickui.components.display.resolveKlickCarouselItemHeight
import com.nanami.klickui.components.display.resolveKlickCarouselItemWidth
import com.nanami.klickui.components.display.resolveKlickCarouselSafeContentPadding
import com.nanami.klickui.components.overlays.KlickPopupMenuEntry
import com.nanami.klickui.components.overlays.resolveKlickFullScreenDialogConfirmVisible
import com.nanami.klickui.components.overlays.resolveKlickFullScreenDialogContentInsetsSides
import com.nanami.klickui.components.overlays.resolveKlickFullScreenDialogSubtitle
import com.nanami.klickui.icons.KlickIcons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickM3ExpressiveBatchTwoTest {

    @Test
    fun fabMenuHelpersResolveExpansionAlignmentRotationAndStaggerDelays() {
        assertTrue(resolveKlickFabMenuEffectiveExpanded(expanded = true, enabled = true, itemCount = 3))
        assertFalse(resolveKlickFabMenuEffectiveExpanded(expanded = true, enabled = false, itemCount = 3))
        assertFalse(resolveKlickFabMenuEffectiveExpanded(expanded = true, enabled = true, itemCount = 0))
        assertFalse(resolveKlickFabMenuEffectiveExpanded(expanded = false, enabled = true, itemCount = 3))

        assertTrue(resolveKlickFabMenuOpensUpward(Alignment.BottomEnd))
        assertTrue(resolveKlickFabMenuOpensUpward(Alignment.BottomStart))
        assertFalse(resolveKlickFabMenuOpensUpward(Alignment.TopEnd))
        assertFalse(resolveKlickFabMenuOpensUpward(Alignment.TopStart))

        assertEquals(Alignment.Start, resolveKlickFabMenuHorizontalAlignment(Alignment.BottomStart))
        assertEquals(Alignment.CenterHorizontally, resolveKlickFabMenuHorizontalAlignment(Alignment.BottomCenter))
        assertEquals(Alignment.End, resolveKlickFabMenuHorizontalAlignment(Alignment.BottomEnd))

        assertEquals(45f, resolveKlickFabMenuIconRotation(expanded = true, hasDistinctCloseIcon = false), 0.001f)
        assertEquals(0f, resolveKlickFabMenuIconRotation(expanded = true, hasDistinctCloseIcon = true), 0.001f)
        assertEquals(0f, resolveKlickFabMenuIconRotation(expanded = false, hasDistinctCloseIcon = false), 0.001f)

        // Bottom-aligned menu expands closest item (index = 3) first and top item (index = 0) last
        assertEquals(0, calculateKlickFabMenuItemDelayMillis(index = 3, itemCount = 4, expanding = true, opensUpward = true))
        assertEquals(28, calculateKlickFabMenuItemDelayMillis(index = 2, itemCount = 4, expanding = true, opensUpward = true))
        assertEquals(56, calculateKlickFabMenuItemDelayMillis(index = 1, itemCount = 4, expanding = true, opensUpward = true))
        assertEquals(84, calculateKlickFabMenuItemDelayMillis(index = 0, itemCount = 4, expanding = true, opensUpward = true))

        // Collapsing reverses order: top item exits immediately
        assertEquals(0, calculateKlickFabMenuItemDelayMillis(index = 0, itemCount = 4, expanding = false, opensUpward = true))
        assertEquals(84, calculateKlickFabMenuItemDelayMillis(index = 3, itemCount = 4, expanding = false, opensUpward = true))

        // Top-aligned menu expands index 0 first
        assertEquals(0, calculateKlickFabMenuItemDelayMillis(index = 0, itemCount = 4, expanding = true, opensUpward = false))
        assertEquals(84, calculateKlickFabMenuItemDelayMillis(index = 3, itemCount = 4, expanding = true, opensUpward = false))

        // Long menu caps total stagger delay
        val longDelay = calculateKlickFabMenuItemDelayMillis(
            index = 0,
            itemCount = 12,
            expanding = true,
            opensUpward = true,
            staggerStepMillis = 28,
            maxTotalStaggerMillis = 140,
        )
        assertTrue(longDelay <= 140)
        assertEquals(150, calculateKlickFabMenuExitDurationMillis(itemCount = 1, baseExitDurationMillis = 150))
        assertEquals(192, calculateKlickFabMenuExitDurationMillis(itemCount = 4, baseExitDurationMillis = 150))

        // Safe padding enforces shadowOffset on end/bottom (and start in RTL)
        val ltrSafe = resolveKlickFabMenuSafeContentPadding(PaddingValues(0.dp), shadowOffset = 3.dp, LayoutDirection.Ltr)
        assertEquals(0.dp, ltrSafe.calculateStartPadding(LayoutDirection.Ltr))
        assertEquals(3.dp, ltrSafe.calculateEndPadding(LayoutDirection.Ltr))
        assertEquals(3.dp, ltrSafe.calculateBottomPadding())

        val rtlSafe = resolveKlickFabMenuSafeContentPadding(PaddingValues(0.dp), shadowOffset = 3.dp, LayoutDirection.Rtl)
        assertEquals(3.dp, rtlSafe.calculateStartPadding(LayoutDirection.Rtl))
        assertEquals(3.dp, rtlSafe.calculateEndPadding(LayoutDirection.Rtl))
        assertEquals(3.dp, rtlSafe.calculateBottomPadding())
    }

    @Test
    fun buttonGroupHelpersPartitionWidthsShapesIconsAndOverflowEntries() {
        val empty = calculateKlickButtonGroupVisibleCount(emptyList(), availableWidth = 300, overflowTriggerWidth = 42, gapWidth = 8)
        assertEquals(0, empty.visibleCount)
        assertFalse(empty.hasOverflow)

        // All 3 fit: 80 + 8 + 90 + 8 + 70 = 256 <= 260
        val allFit = calculateKlickButtonGroupVisibleCount(listOf(80, 90, 70), availableWidth = 260, overflowTriggerWidth = 42, gapWidth = 8)
        assertEquals(3, allFit.visibleCount)
        assertFalse(allFit.hasOverflow)

        // Too narrow for all 3 (256 > 240): 80 + 8 + 90 + 8 + 42 = 228 <= 240 -> 2 visible + overflow
        val twoFit = calculateKlickButtonGroupVisibleCount(listOf(80, 90, 70), availableWidth = 240, overflowTriggerWidth = 42, gapWidth = 8)
        assertEquals(2, twoFit.visibleCount)
        assertTrue(twoFit.hasOverflow)

        // Extremely narrow: 80 + 8 + 42 = 130 > 100 -> 0 visible + overflow only
        val noneFit = calculateKlickButtonGroupVisibleCount(listOf(80, 90), availableWidth = 100, overflowTriggerWidth = 42, gapWidth = 8)
        assertEquals(0, noneFit.visibleCount)
        assertTrue(noneFit.hasOverflow)

        // Unbounded respects maxVisibleItems
        val capped = calculateKlickButtonGroupVisibleCount(
            listOf(60, 60, 60, 60),
            availableWidth = Constraints.Infinity,
            overflowTriggerWidth = 42,
            gapWidth = 8,
            maxVisibleItems = 2,
        )
        assertEquals(2, capped.visibleCount)
        assertTrue(capped.hasOverflow)

        // Connected cell corner shapes
        val base = RoundedCornerShape(14.dp)
        assertEquals(base, resolveKlickButtonGroupCellShape(0, 1, base))
        val first = resolveKlickButtonGroupCellShape(0, 3, base)
        assertEquals(base.topStart, first.topStart)
        assertEquals(ZeroCornerSize, first.topEnd)
        assertEquals(ZeroCornerSize, first.bottomEnd)
        val middle = resolveKlickButtonGroupCellShape(1, 3, base)
        assertEquals(ZeroCornerSize, middle.topStart)
        assertEquals(ZeroCornerSize, middle.topEnd)
        val last = resolveKlickButtonGroupCellShape(2, 3, base)
        assertEquals(ZeroCornerSize, last.topStart)
        assertEquals(base.topEnd, last.topEnd)

        // Labels, toggle icons & overflow conversion
        val iconOnlyAction = KlickButtonGroupItem.Action(
            label = " ",
            icon = KlickIcons.Share,
            contentDescription = "分享",
            destructive = true,
            onClick = {},
        )
        assertEquals("分享", resolveKlickButtonGroupItemDisplayLabel(iconOnlyAction))

        var toggledValue: Boolean? = null
        val textToggleChecked = KlickButtonGroupItem.Toggle(
            label = "自动换行",
            checked = true,
            onCheckedChange = { toggledValue = it },
        )
        assertEquals(KlickIcons.Check, resolveKlickButtonGroupToggleLeadingIcon(textToggleChecked))

        val iconToggleChecked = KlickButtonGroupItem.Toggle(
            label = "预览",
            icon = KlickIcons.VisibilityOff,
            checkedIcon = KlickIcons.Visibility,
            checked = true,
            onCheckedChange = {},
        )
        assertEquals(KlickIcons.Visibility, resolveKlickButtonGroupToggleLeadingIcon(iconToggleChecked))

        val iconToggleUnchecked = iconToggleChecked.copy(checked = false)
        assertEquals(KlickIcons.VisibilityOff, resolveKlickButtonGroupToggleLeadingIcon(iconToggleUnchecked))

        val textToggleNoCheck = textToggleChecked.copy(showCheckIcon = false)
        assertNull(resolveKlickButtonGroupToggleLeadingIcon(textToggleNoCheck))

        val overflowEntries = buildKlickButtonGroupOverflowEntries(
            overflowItems = listOf(iconOnlyAction, textToggleChecked),
            groupEnabled = true,
            dismissOnToggle = false,
        )
        assertEquals(2, overflowEntries.size)
        val firstEntry = overflowEntries[0] as KlickPopupMenuEntry.Item
        assertEquals("分享", firstEntry.label)
        assertTrue(firstEntry.destructive)
        assertTrue(firstEntry.dismissOnClick)
        assertNull(firstEntry.selected)

        val secondEntry = overflowEntries[1] as KlickPopupMenuEntry.Item
        assertEquals("自动换行", secondEntry.label)
        assertEquals(true, secondEntry.selected)
        assertFalse(secondEntry.dismissOnClick)
        secondEntry.onClick()
        assertEquals(false, toggledValue)

        val disabledOverflow = buildKlickButtonGroupOverflowEntries(
            overflowItems = listOf(iconOnlyAction),
            groupEnabled = false,
        )
        assertFalse((disabledOverflow[0] as KlickPopupMenuEntry.Item).enabled)
    }

    @Test
    fun carouselHelpersEnforceSafePaddingSizingActiveIndexAndIndicatorModes() {
        // Safe hard-shadow padding
        val safeLtr = resolveKlickCarouselSafeContentPadding(
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
            shadowOffset = 3.dp,
            layoutDirection = LayoutDirection.Ltr,
        )
        assertEquals(0.dp, safeLtr.calculateStartPadding(LayoutDirection.Ltr))
        assertEquals(3.dp, safeLtr.calculateEndPadding(LayoutDirection.Ltr))
        assertEquals(3.dp, safeLtr.calculateBottomPadding())

        val preserved = resolveKlickCarouselSafeContentPadding(
            contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 8.dp),
            shadowOffset = 2.dp,
            layoutDirection = LayoutDirection.Ltr,
        )
        assertEquals(16.dp, preserved.calculateEndPadding(LayoutDirection.Ltr))
        assertEquals(8.dp, preserved.calculateBottomPadding())

        val safeRtl = resolveKlickCarouselSafeContentPadding(
            contentPadding = PaddingValues(0.dp),
            shadowOffset = 3.dp,
            layoutDirection = LayoutDirection.Rtl,
        )
        assertEquals(3.dp, safeRtl.calculateStartPadding(LayoutDirection.Rtl))
        assertEquals(3.dp, safeRtl.calculateEndPadding(LayoutDirection.Rtl))
        assertEquals(3.dp, safeRtl.calculateBottomPadding())

        // Single item takes full available width
        assertEquals(
            328.dp,
            resolveKlickCarouselItemWidth(
                viewportWidth = 360.dp,
                horizontalPadding = 32.dp,
                itemCount = 1,
                style = KlickCarouselStyle.Hero,
                preferredItemWidth = 240.dp,
                heroWidthFraction = 0.82f,
                multiBrowseWidthFraction = 0.62f,
            ),
        )

        // Hero on phone uses 82% of available width
        val heroWidth = resolveKlickCarouselItemWidth(
            viewportWidth = 360.dp,
            horizontalPadding = 32.dp,
            itemCount = 4,
            style = KlickCarouselStyle.Hero,
            preferredItemWidth = 240.dp,
            heroWidthFraction = 0.82f,
            multiBrowseWidthFraction = 0.62f,
        )
        assertEquals(328f * 0.82f, heroWidth.value, 0.01f)

        // MultiBrowse adapts between narrow phone and wide tablet
        val phoneBrowse = resolveKlickCarouselItemWidth(
            viewportWidth = 360.dp,
            horizontalPadding = 32.dp,
            itemCount = 4,
            style = KlickCarouselStyle.MultiBrowse,
            preferredItemWidth = 240.dp,
            heroWidthFraction = 0.82f,
            multiBrowseWidthFraction = 0.62f,
        )
        assertEquals(328f * 0.62f, phoneBrowse.value, 0.01f)

        val tabletBrowse = resolveKlickCarouselItemWidth(
            viewportWidth = 800.dp,
            horizontalPadding = 32.dp,
            itemCount = 4,
            style = KlickCarouselStyle.MultiBrowse,
            preferredItemWidth = 240.dp,
            heroWidthFraction = 0.82f,
            multiBrowseWidthFraction = 0.62f,
        )
        assertEquals(240.dp, tabletBrowse)

        // Aspect ratio and explicit height resolution
        assertEquals(150.dp, resolveKlickCarouselItemHeight(itemWidth = 300.dp, itemAspectRatio = 2f, itemHeight = 180.dp))
        assertEquals(180.dp, resolveKlickCarouselItemHeight(itemWidth = 300.dp, itemAspectRatio = null, itemHeight = 180.dp))
        assertEquals(180.dp, resolveKlickCarouselItemHeight(itemWidth = 300.dp, itemAspectRatio = Float.NaN, itemHeight = 180.dp))
        assertEquals(Dp.Unspecified, resolveKlickCarouselItemHeight(itemWidth = 300.dp, itemAspectRatio = null, itemHeight = Dp.Unspecified))

        // Active index at start, middle, and scrolled-to-end
        val visibleMid = listOf(
            KlickCarouselVisibleItemMetrics(index = 1, offset = -180, size = 240),
            KlickCarouselVisibleItemMetrics(index = 2, offset = 72, size = 240),
            KlickCarouselVisibleItemMetrics(index = 3, offset = 324, size = 240),
        )
        assertEquals(
            0,
            resolveKlickCarouselActiveIndex(visibleMid, 0, 360, totalItemCount = 5, canScrollBackward = false, canScrollForward = true),
        )
        assertEquals(
            4,
            resolveKlickCarouselActiveIndex(visibleMid, 0, 360, totalItemCount = 5, canScrollBackward = true, canScrollForward = false),
        )
        assertEquals(
            2,
            resolveKlickCarouselActiveIndex(visibleMid, 0, 360, totalItemCount = 5, canScrollBackward = true, canScrollForward = true),
        )

        // Focal progress & indicator modes
        assertEquals(1f, calculateKlickCarouselFocalProgress(itemOffset = 0, itemSize = 200, viewportStartOffset = 0), 0.001f)
        assertEquals(0.5f, calculateKlickCarouselFocalProgress(itemOffset = 100, itemSize = 200, viewportStartOffset = 0), 0.001f)
        assertEquals(0f, calculateKlickCarouselFocalProgress(itemOffset = 250, itemSize = 200, viewportStartOffset = 0), 0.001f)

        assertEquals(KlickCarouselIndicatorMode.Hidden, resolveKlickCarouselIndicatorMode(showIndicator = false, itemCount = 5, maxIndicatorDots = 7))
        assertEquals(KlickCarouselIndicatorMode.Hidden, resolveKlickCarouselIndicatorMode(showIndicator = true, itemCount = 1, maxIndicatorDots = 7))
        assertEquals(KlickCarouselIndicatorMode.Dots, resolveKlickCarouselIndicatorMode(showIndicator = true, itemCount = 5, maxIndicatorDots = 7))
        assertEquals(KlickCarouselIndicatorMode.Counter, resolveKlickCarouselIndicatorMode(showIndicator = true, itemCount = 10, maxIndicatorDots = 7))
    }

    @Test
    fun fullScreenDialogHelpersResolveConfirmVisibilitySubtitleAndInsetSides() {
        assertFalse(resolveKlickFullScreenDialogConfirmVisible(onConfirm = null, confirmText = "保存"))
        assertTrue(resolveKlickFullScreenDialogConfirmVisible(onConfirm = {}, confirmText = null))
        assertTrue(resolveKlickFullScreenDialogConfirmVisible(onConfirm = {}, confirmText = "保存"))
        assertFalse(resolveKlickFullScreenDialogConfirmVisible(onConfirm = {}, confirmText = "   "))

        assertNull(resolveKlickFullScreenDialogSubtitle(null))
        assertNull(resolveKlickFullScreenDialogSubtitle("   "))
        assertEquals("编辑配置", resolveKlickFullScreenDialogSubtitle("  编辑配置  "))

        assertEquals(
            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
            resolveKlickFullScreenDialogContentInsetsSides(hasFooter = false),
        )
        assertEquals(
            WindowInsetsSides.Horizontal,
            resolveKlickFullScreenDialogContentInsetsSides(hasFooter = true),
        )
    }
}
