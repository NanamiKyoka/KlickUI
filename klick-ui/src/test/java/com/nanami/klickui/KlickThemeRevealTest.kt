package com.nanami.klickui

import androidx.compose.ui.geometry.Offset
import com.nanami.klickui.theme.KlickRevealOriginAnchor
import com.nanami.klickui.theme.KlickThemeRevealCaptureState
import com.nanami.klickui.theme.KlickThemeRevealPhase
import com.nanami.klickui.theme.KlickThemeRevealTransitionEvent
import com.nanami.klickui.theme.hasKlickRevealReachedTop
import com.nanami.klickui.theme.reduceKlickThemeRevealState
import com.nanami.klickui.theme.resolveKlickRevealMaxRadius
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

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

    @Test
    fun revealReachedTopReflectsRadiusVsOriginY() {
        assertFalse(hasKlickRevealReachedTop(revealRadius = 0f, revealOriginY = 900f))
        assertFalse(hasKlickRevealReachedTop(revealRadius = 899.5f, revealOriginY = 900f))
        assertTrue(hasKlickRevealReachedTop(revealRadius = 900f, revealOriginY = 900f))
        assertTrue(hasKlickRevealReachedTop(revealRadius = 1100f, revealOriginY = 900f))

        assertFalse(hasKlickRevealReachedTop(revealRadius = 800f, revealOriginY = 900f, topEdgeY = 96f))
        assertTrue(hasKlickRevealReachedTop(revealRadius = 804f, revealOriginY = 900f, topEdgeY = 96f))
        assertTrue(hasKlickRevealReachedTop(revealRadius = 0f, revealOriginY = 0f))
        assertTrue(hasKlickRevealReachedTop(revealRadius = 0f, revealOriginY = -10f))

        assertFalse(hasKlickRevealReachedTop(revealRadius = -1f, revealOriginY = 0f))
        assertFalse(hasKlickRevealReachedTop(revealRadius = Float.NaN, revealOriginY = 100f))
        assertFalse(hasKlickRevealReachedTop(revealRadius = 100f, revealOriginY = Float.POSITIVE_INFINITY))
        assertFalse(hasKlickRevealReachedTop(revealRadius = 100f, revealOriginY = 100f, topEdgeY = Float.NaN))
    }

    @Test
    fun revealStateMachineEnablesOnDemandRecordingAndBlocksReentry() {
        val idle = KlickThemeRevealCaptureState()
        assertFalse(idle.shouldRecordSnapshot)
        assertFalse(idle.isCapturing)
        assertFalse(idle.isRevealing)

        val captureTransition = reduceKlickThemeRevealState(
            idle,
            KlickThemeRevealTransitionEvent.RequestToggle(hasValidHostBounds = true),
        )
        assertTrue(captureTransition.shouldStartCapture)
        assertFalse(captureTransition.shouldCommitImmediately)
        assertEquals(KlickThemeRevealPhase.Capturing, captureTransition.state.phase)
        assertTrue(captureTransition.state.shouldRecordSnapshot)
        assertFalse(captureTransition.state.hasSnapshot)

        val blockedDuringCapture = reduceKlickThemeRevealState(
            captureTransition.state,
            KlickThemeRevealTransitionEvent.RequestToggle(hasValidHostBounds = true),
        )
        assertFalse(blockedDuringCapture.shouldStartCapture)
        assertFalse(blockedDuringCapture.shouldCommitImmediately)
        assertEquals(captureTransition.state, blockedDuringCapture.state)

        val revealingTransition = reduceKlickThemeRevealState(
            captureTransition.state,
            KlickThemeRevealTransitionEvent.SnapshotCaptured(maxRadius = 1200f),
        )
        assertEquals(KlickThemeRevealPhase.Revealing, revealingTransition.state.phase)
        assertFalse(revealingTransition.state.shouldRecordSnapshot)
        assertTrue(revealingTransition.state.hasSnapshot)
        assertTrue(revealingTransition.state.isRevealing)

        val blockedDuringReveal = reduceKlickThemeRevealState(
            revealingTransition.state,
            KlickThemeRevealTransitionEvent.RequestToggle(hasValidHostBounds = true),
        )
        assertFalse(blockedDuringReveal.shouldStartCapture)
        assertFalse(blockedDuringReveal.shouldCommitImmediately)
        assertEquals(revealingTransition.state, blockedDuringReveal.state)

        val finishedTransition = reduceKlickThemeRevealState(
            revealingTransition.state,
            KlickThemeRevealTransitionEvent.RevealFinished,
        )
        assertEquals(KlickThemeRevealPhase.Idle, finishedTransition.state.phase)
        assertFalse(finishedTransition.state.shouldRecordSnapshot)
        assertFalse(finishedTransition.state.hasSnapshot)
        assertTrue(finishedTransition.shouldClearSnapshot)
    }

    @Test
    fun revealStateMachineCleansUpOnInvalidBoundsOrCaptureFailure() {
        val invalidBounds = reduceKlickThemeRevealState(
            KlickThemeRevealCaptureState(),
            KlickThemeRevealTransitionEvent.RequestToggle(hasValidHostBounds = false),
        )
        assertFalse(invalidBounds.shouldStartCapture)
        assertTrue(invalidBounds.shouldCommitImmediately)
        assertTrue(invalidBounds.shouldClearSnapshot)
        assertEquals(KlickThemeRevealPhase.Idle, invalidBounds.state.phase)

        val capturing = KlickThemeRevealCaptureState(
            phase = KlickThemeRevealPhase.Capturing,
            shouldRecordSnapshot = true,
            hasSnapshot = false,
        )
        val zeroRadius = reduceKlickThemeRevealState(
            capturing,
            KlickThemeRevealTransitionEvent.SnapshotCaptured(maxRadius = 0f),
        )
        assertTrue(zeroRadius.shouldCommitImmediately)
        assertTrue(zeroRadius.shouldClearSnapshot)
        assertFalse(zeroRadius.state.shouldRecordSnapshot)
        assertEquals(KlickThemeRevealPhase.Idle, zeroRadius.state.phase)

        val nanRadius = reduceKlickThemeRevealState(
            capturing,
            KlickThemeRevealTransitionEvent.SnapshotCaptured(maxRadius = Float.NaN),
        )
        assertTrue(nanRadius.shouldCommitImmediately)
        assertTrue(nanRadius.shouldClearSnapshot)
        assertFalse(nanRadius.state.shouldRecordSnapshot)

        val failed = reduceKlickThemeRevealState(
            capturing,
            KlickThemeRevealTransitionEvent.CaptureFailedOrCancelled,
        )
        assertTrue(failed.shouldClearSnapshot)
        assertFalse(failed.state.shouldRecordSnapshot)
        assertEquals(KlickThemeRevealPhase.Idle, failed.state.phase)
    }

    @Test
    fun revealOriginAnchorStoresLatestOffsetDirectly() {
        val anchor = KlickRevealOriginAnchor()
        assertNull(anchor.centerInRoot)

        anchor.centerInRoot = Offset(120f, 340f)
        assertEquals(Offset(120f, 340f), anchor.centerInRoot)
    }
}
