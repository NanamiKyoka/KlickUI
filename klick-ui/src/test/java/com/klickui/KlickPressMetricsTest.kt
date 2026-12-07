package com.klickui

import androidx.compose.ui.unit.dp
import com.klickui.components.resolveKlickPressMetrics
import com.klickui.theme.klickDarkElevation
import com.klickui.theme.klickLightElevation
import org.junit.Assert.assertEquals
import org.junit.Test

class KlickPressMetricsTest {
    @Test
    fun lightModeRestMidpointAndPressedMetrics() {
        val elevation = klickLightElevation()

        val resting = resolveKlickPressMetrics(
            pressProgress = 0f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(0.dp, resting.translation)
        assertEquals(2.dp, resting.shadowOffset)

        val midpoint = resolveKlickPressMetrics(
            pressProgress = 0.5f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(1.dp, midpoint.translation)
        assertEquals(1.dp, midpoint.shadowOffset)

        val pressed = resolveKlickPressMetrics(
            pressProgress = 1f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(2.dp, pressed.translation)
        assertEquals(0.dp, pressed.shadowOffset)
    }

    @Test
    fun darkModeRestMidpointPressedAndClampingMetrics() {
        val elevation = klickDarkElevation()

        val resting = resolveKlickPressMetrics(
            pressProgress = 0f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(0.dp, resting.translation)
        assertEquals(3.dp, resting.shadowOffset)

        val midpoint = resolveKlickPressMetrics(
            pressProgress = 0.5f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(1.5.dp, midpoint.translation)
        assertEquals(1.5.dp, midpoint.shadowOffset)

        val pressed = resolveKlickPressMetrics(
            pressProgress = 1f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(3.dp, pressed.translation)
        assertEquals(0.dp, pressed.shadowOffset)

        val underflow = resolveKlickPressMetrics(
            pressProgress = -0.5f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(resting, underflow)

        val overflow = resolveKlickPressMetrics(
            pressProgress = 2f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(pressed, overflow)
    }

    @Test
    fun disabledAndShadowDisabledMetricsStayFlat() {
        val dark = klickDarkElevation()

        val disabled = resolveKlickPressMetrics(
            pressProgress = 1f,
            shadowOffset = dark.shadowOffset,
            pressTranslation = dark.pressTranslation,
            enabled = false,
            shadowEnabled = true,
        )
        assertEquals(0.dp, disabled.translation)
        assertEquals(0.dp, disabled.shadowOffset)

        val noShadowPressed = resolveKlickPressMetrics(
            pressProgress = 1f,
            shadowOffset = dark.shadowOffset,
            pressTranslation = dark.pressTranslation,
            enabled = true,
            shadowEnabled = false,
        )
        assertEquals(3.dp, noShadowPressed.translation)
        assertEquals(0.dp, noShadowPressed.shadowOffset)
    }
}
