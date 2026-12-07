package com.klickui

import androidx.compose.ui.unit.dp
import com.klickui.modifier.resolveKlickSurfaceMetrics
import com.klickui.theme.klickDarkElevation
import com.klickui.theme.klickLightElevation
import org.junit.Assert.assertEquals
import org.junit.Test

class KlickSurfaceMetricsTest {
    @Test
    fun lightModeRestMidpointAndPressedMetrics() {
        val elevation = klickLightElevation()

        val resting = resolveKlickSurfaceMetrics(
            pressProgress = 0f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(0.dp, resting.translation)
        assertEquals(2.dp, resting.shadowOffset)

        val midpoint = resolveKlickSurfaceMetrics(
            pressProgress = 0.5f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(1.dp, midpoint.translation)
        assertEquals(1.dp, midpoint.shadowOffset)

        val pressed = resolveKlickSurfaceMetrics(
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

        val resting = resolveKlickSurfaceMetrics(
            pressProgress = 0f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(0.dp, resting.translation)
        assertEquals(3.dp, resting.shadowOffset)

        val midpoint = resolveKlickSurfaceMetrics(
            pressProgress = 0.5f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(1.dp, midpoint.translation)
        assertEquals(1.5.dp, midpoint.shadowOffset)

        val pressed = resolveKlickSurfaceMetrics(
            pressProgress = 1f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(2.dp, pressed.translation)
        assertEquals(0.dp, pressed.shadowOffset)

        val underflow = resolveKlickSurfaceMetrics(
            pressProgress = -0.5f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(resting, underflow)

        val overflow = resolveKlickSurfaceMetrics(
            pressProgress = 2f,
            shadowOffset = elevation.shadowOffset,
            pressTranslation = elevation.pressTranslation,
        )
        assertEquals(pressed, overflow)
    }
}
