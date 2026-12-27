package com.nanami.klickui

import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.display.KlickAvatarGroupLayout
import com.nanami.klickui.components.display.resolveKlickAvatarAccent
import com.nanami.klickui.components.display.resolveKlickAvatarGroupLayout
import com.nanami.klickui.components.display.resolveKlickAvatarGroupOverlapDp
import com.nanami.klickui.components.display.resolveKlickAvatarInitials
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickThemeSpec
import com.nanami.klickui.theme.contrastRatio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickAvatarTest {

    @Test
    fun initialsExtractCleanlyForLatinCjkDelimitersAndEmptyInputs() {
        assertNull(resolveKlickAvatarInitials(null))
        assertNull(resolveKlickAvatarInitials(""))
        assertNull(resolveKlickAvatarInitials("   "))
        assertNull(resolveKlickAvatarInitials("---___"))

        assertEquals("A", resolveKlickAvatarInitials("a"))
        assertEquals("AL", resolveKlickAvatarInitials("alice"))
        assertEquals("A", resolveKlickAvatarInitials("alice", maxChars = 1))
        assertEquals("AB", resolveKlickAvatarInitials("Alice Bob"))
        assertEquals("AC", resolveKlickAvatarInitials("Alice Marie Chen"))
        assertEquals("JD", resolveKlickAvatarInitials("john-doe"))
        assertEquals("NK", resolveKlickAvatarInitials("nanami_kyoka"))
        assertEquals("七海", resolveKlickAvatarInitials("七海"))
        assertEquals("七", resolveKlickAvatarInitials("七海", maxChars = 1))
        assertEquals("七响", resolveKlickAvatarInitials("七海 响"))
    }

    @Test
    fun accentHashingIsDeterministicCaseInsensitiveAndContrastSafe() {
        assertEquals(KlickAccent.Primary, resolveKlickAvatarAccent(null))
        assertEquals(KlickAccent.Primary, resolveKlickAvatarAccent("   "))

        val a1 = resolveKlickAvatarAccent("Nanami Kyoka")
        val a2 = resolveKlickAvatarAccent("  nanami kyoka ")
        assertEquals(a1, a2)
        assertNotEquals(KlickAccent.Primary, a1)

        val seeds = listOf("Alice", "Bob", "Carol", "David", "Eve", "Frank", "Grace", "七海", "响", "KlickUI")
        val distinctAccents = seeds.map { resolveKlickAvatarAccent(it) }.toSet()
        assertTrue("Expected hash distribution across multiple accents", distinctAccents.size >= 3)

        // Verify high contrast foreground for every hashed accent across light and dark modes
        val light = KlickThemeSpec.Default.resolveColors(darkTheme = false)
        val dark = KlickThemeSpec.Default.resolveColors(darkTheme = true)
        for (colors in listOf(light, dark)) {
            for (accent in distinctAccents) {
                val bg = accent.resolve(colors)
                val fg = colors.contentColorFor(bg)
                assertTrue(
                    "Contrast ratio failed for $accent in dark=${colors.isDark}",
                    contrastRatio(fg, bg) >= 4.5f,
                )
            }
        }
    }

    @Test
    fun avatarGroupLayoutAndOverlapClampSafelyOnBoundaryValues() {
        assertEquals(KlickAvatarGroupLayout(0, 0), resolveKlickAvatarGroupLayout(totalCount = 0, maxVisible = 4))
        assertEquals(KlickAvatarGroupLayout(0, 0), resolveKlickAvatarGroupLayout(totalCount = -3, maxVisible = 4))
        assertEquals(KlickAvatarGroupLayout(3, 0), resolveKlickAvatarGroupLayout(totalCount = 3, maxVisible = 4))
        assertEquals(KlickAvatarGroupLayout(4, 0), resolveKlickAvatarGroupLayout(totalCount = 4, maxVisible = 4))
        assertEquals(KlickAvatarGroupLayout(4, 3), resolveKlickAvatarGroupLayout(totalCount = 7, maxVisible = 4))

        // maxVisible <= 0 safely degrades to 0 visible + full overflow without negative counts
        assertEquals(KlickAvatarGroupLayout(0, 5), resolveKlickAvatarGroupLayout(totalCount = 5, maxVisible = 0))
        assertEquals(KlickAvatarGroupLayout(0, 5), resolveKlickAvatarGroupLayout(totalCount = 5, maxVisible = -2))

        // Overlap clamps strictly within [0.dp, avatarSize * 0.6f]
        assertEquals(0.dp, resolveKlickAvatarGroupOverlapDp((-8).dp, 40.dp))
        assertEquals(10.dp, resolveKlickAvatarGroupOverlapDp(10.dp, 40.dp))
        assertEquals(24.dp, resolveKlickAvatarGroupOverlapDp(80.dp, 40.dp))
        assertEquals(0.dp, resolveKlickAvatarGroupOverlapDp(10.dp, 0.dp))
    }
}
