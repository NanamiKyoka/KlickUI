package com.klickui

import androidx.compose.ui.geometry.Offset
import com.klickui.theme.resolveKlickRevealMaxRadius
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.hypot

class KlickThemeRevealTest {
    @Test
    fun revealMaxRadiusFromCenterCoversCorners() {
        val radius = resolveKlickRevealMaxRadius(
            origin = Offset(150f, 200f),
            width = 300f,
            height = 400f,
        )
        assertEquals(250f, radius, 1e-3f)
    }

    @Test
    fun revealMaxRadiusFromEachCornerCoversDiagonal() {
        val width = 300f
        val height = 400f
        val expected = 500f

        assertEquals(expected, resolveKlickRevealMaxRadius(Offset(0f, 0f), width, height), 1e-3f)
        assertEquals(expected, resolveKlickRevealMaxRadius(Offset(width, 0f), width, height), 1e-3f)
        assertEquals(expected, resolveKlickRevealMaxRadius(Offset(0f, height), width, height), 1e-3f)
        assertEquals(expected, resolveKlickRevealMaxRadius(Offset(width, height), width, height), 1e-3f)
    }

    @Test
    fun revealMaxRadiusFromAsymmetricInteriorPicksFarthestCorner() {
        val radius = resolveKlickRevealMaxRadius(
            origin = Offset(270f, 30f),
            width = 300f,
            height = 400f,
        )
        assertEquals(hypot(270f, 370f), radius, 1e-3f)
    }

    @Test
    fun revealMaxRadiusHandlesOutOfBoundsOrigins() {
        assertEquals(
            hypot(400f, 450f),
            resolveKlickRevealMaxRadius(Offset(-100f, -50f), 300f, 400f),
            1e-3f,
        )
        assertEquals(
            hypot(500f, 600f),
            resolveKlickRevealMaxRadius(Offset(500f, 600f), 300f, 400f),
            1e-3f,
        )
    }

    @Test
    fun revealMaxRadiusReturnsZeroForEmptyOrInvalidBounds() {
        assertEquals(0f, resolveKlickRevealMaxRadius(Offset(10f, 10f), 0f, 400f), 1e-3f)
        assertEquals(0f, resolveKlickRevealMaxRadius(Offset(10f, 10f), 300f, 0f), 1e-3f)
        assertEquals(0f, resolveKlickRevealMaxRadius(Offset(10f, 10f), -10f, 100f), 1e-3f)
        assertEquals(0f, resolveKlickRevealMaxRadius(Offset(10f, 10f), Float.NaN, 100f), 1e-3f)
    }

    @Test
    fun revealMaxRadiusFallsBackToCenterWhenOriginUnspecified() {
        val radius = resolveKlickRevealMaxRadius(
            origin = Offset.Unspecified,
            width = 300f,
            height = 400f,
        )
        assertEquals(250f, radius, 1e-3f)
    }
}
