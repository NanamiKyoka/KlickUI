package com.nanami.klickui

import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.isKlickChipTrailingActionInteractive
import com.nanami.klickui.components.controls.resolveKlickChipEndPadding
import com.nanami.klickui.components.controls.resolveKlickExtendedFabHorizontalPadding
import com.nanami.klickui.components.navigation.resolveKlickTopBarSubtitle
import com.nanami.klickui.components.overlays.resolveKlickPopupMenuTrailingText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickBatchTwoTopBarAndControlsTest {
    @Test
    fun topBarSubtitleTrimsBlankValues() {
        assertNull(resolveKlickTopBarSubtitle(null))
        assertNull(resolveKlickTopBarSubtitle(""))
        assertNull(resolveKlickTopBarSubtitle("   "))
        assertEquals("12 items", resolveKlickTopBarSubtitle("  12 items  "))
    }

    @Test
    fun chipTrailingActionAndPaddingResolveInteractiveAndDecorativeStates() {
        assertFalse(
            isKlickChipTrailingActionInteractive(
                enabled = true,
                hasTrailingIcon = false,
                hasTrailingClick = true,
            ),
        )
        assertFalse(
            isKlickChipTrailingActionInteractive(
                enabled = true,
                hasTrailingIcon = true,
                hasTrailingClick = false,
            ),
        )
        assertFalse(
            isKlickChipTrailingActionInteractive(
                enabled = false,
                hasTrailingIcon = true,
                hasTrailingClick = true,
            ),
        )
        assertTrue(
            isKlickChipTrailingActionInteractive(
                enabled = true,
                hasTrailingIcon = true,
                hasTrailingClick = true,
            ),
        )

        assertEquals(14.dp, resolveKlickChipEndPadding(hasTrailingIcon = false, hasTrailingClick = false))
        assertEquals(12.dp, resolveKlickChipEndPadding(hasTrailingIcon = true, hasTrailingClick = false))
        assertEquals(8.dp, resolveKlickChipEndPadding(hasTrailingIcon = true, hasTrailingClick = true))
    }

    @Test
    fun popupMenuTrailingTextTrimsAndDropsBlankStrings() {
        assertNull(resolveKlickPopupMenuTrailingText(null))
        assertNull(resolveKlickPopupMenuTrailingText(""))
        assertNull(resolveKlickPopupMenuTrailingText("  "))
        assertEquals("1.5x", resolveKlickPopupMenuTrailingText(" 1.5x "))
    }

    @Test
    fun extendedFabHorizontalPaddingMatchesExpandedAndCollapsedStates() {
        assertEquals(18.dp, resolveKlickExtendedFabHorizontalPadding(expanded = true))
        assertEquals(16.dp, resolveKlickExtendedFabHorizontalPadding(expanded = false))
    }
}
