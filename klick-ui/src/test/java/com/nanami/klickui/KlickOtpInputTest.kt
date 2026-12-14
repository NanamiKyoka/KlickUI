package com.nanami.klickui

import com.nanami.klickui.components.controls.KlickOtpInputMode
import com.nanami.klickui.components.controls.KlickOtpMaxLength
import com.nanami.klickui.components.controls.KlickOtpMinLength
import com.nanami.klickui.components.controls.isKlickOtpCharAllowed
import com.nanami.klickui.components.controls.resolveKlickOtpActiveIndex
import com.nanami.klickui.components.controls.resolveKlickOtpLength
import com.nanami.klickui.components.controls.sanitizeKlickOtpInput
import com.nanami.klickui.components.controls.shouldTriggerKlickOtpComplete
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickOtpInputTest {
    @Test
    fun resolveLengthClampsToSupportedRange() {
        assertEquals(KlickOtpMinLength, resolveKlickOtpLength(-5))
        assertEquals(KlickOtpMinLength, resolveKlickOtpLength(0))
        assertEquals(4, resolveKlickOtpLength(4))
        assertEquals(6, resolveKlickOtpLength(6))
        assertEquals(KlickOtpMaxLength, resolveKlickOtpLength(24))
    }

    @Test
    fun filtersDigitsOnlyAndAlphanumericAndCustomCharacters() {
        assertEquals(
            "123456",
            sanitizeKlickOtpInput(
                rawInput = "12a-3 4_5你6",
                length = 6,
                mode = KlickOtpInputMode.DigitsOnly,
            ),
        )
        assertFalse(isKlickOtpCharAllowed('５', KlickOtpInputMode.DigitsOnly))
        assertFalse(isKlickOtpCharAllowed('A', KlickOtpInputMode.DigitsOnly))
        assertTrue(isKlickOtpCharAllowed('7', KlickOtpInputMode.DigitsOnly))

        assertEquals(
            "A9b2Z0",
            sanitizeKlickOtpInput(
                rawInput = "A9-b2!Z0#",
                length = 6,
                mode = KlickOtpInputMode.Alphanumeric,
            ),
        )

        val hexFilter: (Char) -> Boolean = { it in '0'..'9' || it in 'A'..'F' }
        assertEquals(
            "1A9F",
            sanitizeKlickOtpInput(
                rawInput = "1aA9zF0",
                length = 4,
                mode = KlickOtpInputMode.Alphanumeric,
                characterFilter = hexFilter,
            ),
        )
    }

    @Test
    fun truncatesOverlongPastedInputAfterFiltering() {
        assertEquals(
            "123456",
            sanitizeKlickOtpInput(
                rawInput = "1234567890",
                length = 6,
                mode = KlickOtpInputMode.DigitsOnly,
            ),
        )
        assertEquals(
            "9081",
            sanitizeKlickOtpInput(
                rawInput = "ab-90 81#7766",
                length = 4,
                mode = KlickOtpInputMode.DigitsOnly,
            ),
        )
        assertEquals(
            "",
            sanitizeKlickOtpInput(
                rawInput = "你好世界",
                length = 6,
                mode = KlickOtpInputMode.Alphanumeric,
            ),
        )
    }

    @Test
    fun resolvesActiveCellIndexAcrossFocusEnabledAndLengthBounds() {
        assertEquals(-1, resolveKlickOtpActiveIndex(valueLength = 0, length = 6, isFocused = false))
        assertEquals(-1, resolveKlickOtpActiveIndex(valueLength = 3, length = 6, isFocused = false))
        assertEquals(-1, resolveKlickOtpActiveIndex(valueLength = 2, length = 6, isFocused = true, enabled = false))

        assertEquals(0, resolveKlickOtpActiveIndex(valueLength = -1, length = 6, isFocused = true))
        assertEquals(0, resolveKlickOtpActiveIndex(valueLength = 0, length = 6, isFocused = true))
        assertEquals(3, resolveKlickOtpActiveIndex(valueLength = 3, length = 6, isFocused = true))
        assertEquals(5, resolveKlickOtpActiveIndex(valueLength = 5, length = 6, isFocused = true))
        assertEquals(5, resolveKlickOtpActiveIndex(valueLength = 6, length = 6, isFocused = true))
        assertEquals(5, resolveKlickOtpActiveIndex(valueLength = 10, length = 6, isFocused = true))
        assertEquals(0, resolveKlickOtpActiveIndex(valueLength = 0, length = 0, isFocused = true))
    }

    @Test
    fun triggersCompletionOnlyOnTransitionToFilledCode() {
        assertFalse(shouldTriggerKlickOtpComplete(previousValue = "", nextValue = "12345", length = 6))
        assertTrue(shouldTriggerKlickOtpComplete(previousValue = "12345", nextValue = "123456", length = 6))
        assertTrue(shouldTriggerKlickOtpComplete(previousValue = "", nextValue = "123456", length = 6))
        assertFalse(shouldTriggerKlickOtpComplete(previousValue = "123456", nextValue = "123456", length = 6))
        assertFalse(shouldTriggerKlickOtpComplete(previousValue = "123456", nextValue = "12345", length = 6))
        assertTrue(shouldTriggerKlickOtpComplete(previousValue = "123456", nextValue = "654321", length = 6))
        assertTrue(shouldTriggerKlickOtpComplete(previousValue = "123", nextValue = "1234", length = 4))
    }
}
