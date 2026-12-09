package com.nanami.klickui

import com.nanami.klickui.components.lists.calculateKlickFastScrollDragFraction
import com.nanami.klickui.components.lists.calculateKlickFastScrollProgress
import com.nanami.klickui.components.lists.calculateKlickFastScrollTargetPosition
import com.nanami.klickui.components.lists.calculateKlickFastScrollThumbOffsetPx
import com.nanami.klickui.components.lists.calculateKlickPullOffset
import com.nanami.klickui.components.lists.resolveKlickPullProgress
import com.nanami.klickui.components.lists.shouldTriggerKlickPullRefresh
import com.nanami.klickui.components.navigation.KlickBottomActionItem
import com.nanami.klickui.components.navigation.buildKlickBottomActionOverflowEntries
import com.nanami.klickui.components.navigation.partitionKlickBottomActions
import com.nanami.klickui.components.overlays.KlickPopupMenuEntry
import com.nanami.klickui.icons.KlickIcons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickPhaseTwoListAndActionTest {
    @Test
    fun pullRefreshOffsetScalesLinearlyBelowThresholdAndCapsWithResistance() {
        val threshold = 100f
        val maxPull = 180f

        assertEquals(0f, calculateKlickPullOffset(-20f, threshold, maxPull), 0.001f)
        assertEquals(0f, calculateKlickPullOffset(0f, threshold, maxPull), 0.001f)

        val underThreshold = calculateKlickPullOffset(100f, threshold, maxPull)
        assertEquals(55f, underThreshold, 0.001f)
        assertEquals(0.55f, resolveKlickPullProgress(underThreshold, threshold), 0.001f)
        assertFalse(shouldTriggerKlickPullRefresh(underThreshold, threshold, enabled = true, isRefreshing = false))

        val hugePull = calculateKlickPullOffset(5000f, threshold, maxPull)
        assertTrue(hugePull > threshold)
        assertTrue(hugePull <= maxPull)
        assertEquals(1f, resolveKlickPullProgress(hugePull, threshold), 0.001f)
        assertTrue(shouldTriggerKlickPullRefresh(hugePull, threshold, enabled = true, isRefreshing = false))
        assertFalse(shouldTriggerKlickPullRefresh(hugePull, threshold, enabled = false, isRefreshing = false))
        assertFalse(shouldTriggerKlickPullRefresh(hugePull, threshold, enabled = true, isRefreshing = true))
    }

    @Test
    fun fastScrollerComputesContinuousProgressAndTargetPositionForListAndGrid() {
        val nonScrollable = calculateKlickFastScrollProgress(
            firstVisibleItemIndex = 0,
            firstItemOffsetPx = 0,
            canScrollBackward = false,
            canScrollForward = false,
            totalItemsCount = 5,
            firstRowItemCount = 1,
            itemStridePx = 100f,
            viewportHeightPx = 600f,
        )
        assertEquals(0f, nonScrollable.progress, 0.001f)

        val listMid = calculateKlickFastScrollProgress(
            firstVisibleItemIndex = 47,
            firstItemOffsetPx = -50,
            canScrollBackward = true,
            canScrollForward = true,
            totalItemsCount = 100,
            firstRowItemCount = 1,
            itemStridePx = 100f,
            viewportHeightPx = 500f,
        )
        assertEquals(95f, listMid.maxScrollableItems, 0.001f)
        assertEquals(0.5f, listMid.progress, 0.001f)

        val gridMid = calculateKlickFastScrollProgress(
            firstVisibleItemIndex = 44,
            firstItemOffsetPx = -50,
            canScrollBackward = true,
            canScrollForward = true,
            totalItemsCount = 100,
            firstRowItemCount = 2,
            itemStridePx = 100f,
            viewportHeightPx = 500f,
        )
        assertEquals(90f, gridMid.maxScrollableItems, 0.001f)
        assertEquals(0.5f, gridMid.progress, 0.001f)

        val targetGridMid = calculateKlickFastScrollTargetPosition(
            fraction = 0.5f,
            totalItemsCount = 100,
            maxScrollableItems = gridMid.maxScrollableItems,
            itemStridePx = 100f,
            lanes = 2,
        )
        assertEquals(44 to 50, targetGridMid)

        val targetBottom = calculateKlickFastScrollTargetPosition(
            fraction = 1f,
            totalItemsCount = 100,
            maxScrollableItems = gridMid.maxScrollableItems,
            itemStridePx = 100f,
            lanes = 2,
        )
        assertEquals(99, targetBottom.first)
        assertTrue(targetBottom.second >= 2000)

        assertEquals(0f, calculateKlickFastScrollThumbOffsetPx(0f, 500f, 50f), 0.001f)
        assertEquals(225f, calculateKlickFastScrollThumbOffsetPx(0.5f, 500f, 50f), 0.001f)
        assertEquals(450f, calculateKlickFastScrollThumbOffsetPx(1f, 500f, 50f), 0.001f)

        assertEquals(0f, calculateKlickFastScrollDragFraction(10f, 50f, 500f), 0.001f)
        assertEquals(0.5f, calculateKlickFastScrollDragFraction(250f, 50f, 500f), 0.001f)
        assertEquals(1f, calculateKlickFastScrollDragFraction(490f, 50f, 500f), 0.001f)
    }

    @Test
    fun bottomActionMenuPartitionsOverflowAndMapsPopupEntries() {
        var clicked = false
        val items = listOf(
            KlickBottomActionItem(label = "下载", icon = KlickIcons.Download, highlighted = true, onClick = {}),
            KlickBottomActionItem(label = "收藏", icon = KlickIcons.Bookmark, onClick = {}),
            KlickBottomActionItem(label = "分享", icon = KlickIcons.Share, enabled = false, onClick = {}),
            KlickBottomActionItem(label = "归档", icon = KlickIcons.Inbox, onClick = {}),
            KlickBottomActionItem(
                label = "删除",
                icon = KlickIcons.Delete,
                destructive = true,
                supportingText = "不可恢复",
                onClick = { clicked = true },
            ),
        )

        val fitsAll = partitionKlickBottomActions(items.take(4), maxVisibleActions = 4)
        assertEquals(4, fitsAll.visibleItems.size)
        assertTrue(fitsAll.overflowItems.isEmpty())

        val folded = partitionKlickBottomActions(items, maxVisibleActions = 4)
        assertEquals(listOf("下载", "收藏", "分享"), folded.visibleItems.map { it.label })
        assertEquals(listOf("归档", "删除"), folded.overflowItems.map { it.label })

        val singleSlot = partitionKlickBottomActions(items, maxVisibleActions = 1)
        assertTrue(singleSlot.visibleItems.isEmpty())
        assertEquals(5, singleSlot.overflowItems.size)

        val popupEntries = buildKlickBottomActionOverflowEntries(folded.overflowItems)
        assertEquals(2, popupEntries.size)
        val deleteEntry = popupEntries[1] as KlickPopupMenuEntry.Item
        assertEquals("删除", deleteEntry.label)
        assertEquals("不可恢复", deleteEntry.supportingText)
        assertTrue(deleteEntry.destructive)
        deleteEntry.onClick()
        assertTrue(clicked)
    }
}
