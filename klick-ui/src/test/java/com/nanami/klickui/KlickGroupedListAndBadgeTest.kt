package com.nanami.klickui

import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.nanami.klickui.components.display.KlickBadgeTone
import com.nanami.klickui.components.display.calculateKlickBadgePosition
import com.nanami.klickui.components.display.formatKlickBadgeDisplayCount
import com.nanami.klickui.components.display.resolveKlickBadgeColors
import com.nanami.klickui.components.display.resolveKlickBadgeLabel
import com.nanami.klickui.components.lists.collectKlickGroupedListEntries
import com.nanami.klickui.components.lists.resolveKlickGroupedRowPressedColor
import com.nanami.klickui.theme.contrastRatio
import com.nanami.klickui.theme.generateKlickColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickGroupedListAndBadgeTest {
    @Test
    fun badgeCountFormattingHandlesNegativeZeroBoundariesAndCustomMaxCount() {
        assertEquals("0", formatKlickBadgeDisplayCount(-50))
        assertEquals("0", formatKlickBadgeDisplayCount(-1))
        assertEquals("0", formatKlickBadgeDisplayCount(Int.MIN_VALUE))
        assertEquals("0", formatKlickBadgeDisplayCount(0))
        assertEquals("1", formatKlickBadgeDisplayCount(1))
        assertEquals("99", formatKlickBadgeDisplayCount(99))
        assertEquals("99+", formatKlickBadgeDisplayCount(100))
        assertEquals("99+", formatKlickBadgeDisplayCount(1000))

        assertEquals("9", formatKlickBadgeDisplayCount(9, maxCount = 9))
        assertEquals("9+", formatKlickBadgeDisplayCount(10, maxCount = 9))
        assertEquals("999", formatKlickBadgeDisplayCount(999, maxCount = 999))
        assertEquals("999+", formatKlickBadgeDisplayCount(1000, maxCount = 999))

        assertEquals("0", formatKlickBadgeDisplayCount(0, maxCount = 0))
        assertEquals("1", formatKlickBadgeDisplayCount(1, maxCount = 0))
        assertEquals("1+", formatKlickBadgeDisplayCount(2, maxCount = -5))
    }

    @Test
    fun badgeLabelResolutionDistinguishesDotTextAndCount() {
        assertNull(resolveKlickBadgeLabel(count = null, text = null))
        assertNull(resolveKlickBadgeLabel(count = null, text = "   "))
        assertEquals("NEW", resolveKlickBadgeLabel(count = 5, text = " NEW "))
        assertEquals("99+", resolveKlickBadgeLabel(count = 100, text = "  "))
        assertEquals("0", resolveKlickBadgeLabel(count = 0, text = null))
    }

    @Test
    fun badgeToneColorsMapToThemeTokensWithReadableContrast() {
        val themes = listOf(
            generateKlickColors(darkTheme = false, amoled = false),
            generateKlickColors(darkTheme = true, amoled = false),
            generateKlickColors(darkTheme = true, amoled = true),
        )

        themes.forEach { colors ->
            val expectedContainers = mapOf(
                KlickBadgeTone.Error to colors.error,
                KlickBadgeTone.Primary to colors.primary,
                KlickBadgeTone.Success to colors.accents.mint,
                KlickBadgeTone.Warning to colors.accents.yellow,
                KlickBadgeTone.Info to colors.accents.blue,
                KlickBadgeTone.Neutral to colors.surfaceElevated,
            )

            KlickBadgeTone.entries.forEach { tone ->
                val resolved = resolveKlickBadgeColors(tone = tone, colors = colors)
                assertEquals(expectedContainers[tone], resolved.containerColor)
                val ratio = contrastRatio(resolved.containerColor, resolved.contentColor)
                assertTrue("Expected readable contrast for $tone, got $ratio", ratio >= 4.5f)
            }
        }
    }

    @Test
    fun badgePositionHandlesCornersOffsetsAndRtlMirroring() {
        val contentSize = IntSize(width = 40, height = 40)
        val badgeSize = IntSize(width = 16, height = 16)

        assertEquals(
            IntOffset(x = 32, y = -8),
            calculateKlickBadgePosition(
                contentSize = contentSize,
                badgeSize = badgeSize,
                alignment = Alignment.TopEnd,
                layoutDirection = LayoutDirection.Ltr,
                offsetPx = IntOffset.Zero,
            ),
        )
        assertEquals(
            IntOffset(x = 30, y = -6),
            calculateKlickBadgePosition(
                contentSize = contentSize,
                badgeSize = badgeSize,
                alignment = Alignment.TopEnd,
                layoutDirection = LayoutDirection.Ltr,
                offsetPx = IntOffset(x = -2, y = 2),
            ),
        )
        assertEquals(
            IntOffset(x = -8, y = -8),
            calculateKlickBadgePosition(
                contentSize = contentSize,
                badgeSize = badgeSize,
                alignment = Alignment.TopEnd,
                layoutDirection = LayoutDirection.Rtl,
                offsetPx = IntOffset.Zero,
            ),
        )
        assertEquals(
            IntOffset(x = -6, y = -6),
            calculateKlickBadgePosition(
                contentSize = contentSize,
                badgeSize = badgeSize,
                alignment = Alignment.TopEnd,
                layoutDirection = LayoutDirection.Rtl,
                offsetPx = IntOffset(x = -2, y = 2),
            ),
        )
        assertEquals(
            IntOffset(x = -8, y = 32),
            calculateKlickBadgePosition(
                contentSize = contentSize,
                badgeSize = badgeSize,
                alignment = Alignment.BottomStart,
                layoutDirection = LayoutDirection.Ltr,
                offsetPx = IntOffset.Zero,
            ),
        )
    }

    @Test
    fun groupedListScopeCollectsItemsInOrderWithKeys() {
        val emptyEntries = collectKlickGroupedListEntries {}
        assertTrue(emptyEntries.isEmpty())

        val singleKeyless = collectKlickGroupedListEntries {
            item {}
        }
        assertEquals(1, singleKeyless.size)
        assertNull(singleKeyless.first().key)

        val entries = collectKlickGroupedListEntries {
            item(key = "header") {}
            items(emptyList<String>()) {}
            items(listOf("alpha", "beta"), key = { "item-$it" }) {}
            itemsIndexed(listOf(10, 20), key = { index, value -> "idx-$index-$value" }) { _, _ -> }
            items(count = -3) {}
            items(count = 2, key = { index -> "count-$index" }) {}
        }

        assertEquals(
            listOf("header", "item-alpha", "item-beta", "idx-0-10", "idx-1-20", "count-0", "count-1"),
            entries.map { it.key },
        )
    }

    @Test
    fun groupedRowPressedColorRespondsToProgressAndSurfaceSubtle() {
        val colors = generateKlickColors(darkTheme = false)

        assertEquals(
            Color.Transparent,
            resolveKlickGroupedRowPressedColor(
                baseColor = Color.Transparent,
                groupContainerColor = colors.surface,
                colors = colors,
                pressProgress = 0f,
            ),
        )
        assertEquals(
            colors.surfaceSubtle,
            resolveKlickGroupedRowPressedColor(
                baseColor = Color.Transparent,
                groupContainerColor = colors.surface,
                colors = colors,
                pressProgress = 1f,
            ),
        )

        val subtlePressed = resolveKlickGroupedRowPressedColor(
            baseColor = Color.Transparent,
            groupContainerColor = colors.surfaceSubtle,
            colors = colors,
            pressProgress = 1f,
        )
        assertNotEquals(Color.Transparent, subtlePressed)
        assertTrue(subtlePressed.alpha > 0f)

        val accentPressed = resolveKlickGroupedRowPressedColor(
            baseColor = colors.accents.mint,
            groupContainerColor = colors.surface,
            colors = colors,
            pressProgress = 1f,
        )
        assertNotEquals(colors.accents.mint, accentPressed)
        assertEquals(1f, accentPressed.alpha, 1e-5f)
    }
}
