package com.nanami.klickui

import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickPressAnimationAction
import com.nanami.klickui.components.foundation.KlickPressEvent
import com.nanami.klickui.components.foundation.KlickPressMachineState
import com.nanami.klickui.components.foundation.reduceKlickPressState
import com.nanami.klickui.components.foundation.resolveKlickPressMetrics
import com.nanami.klickui.components.foundation.resolveKlickPressPulseDurationMillis
import com.nanami.klickui.theme.klickDarkElevation
import com.nanami.klickui.theme.klickLightElevation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    @Test
    fun pressStateMachineCompletesPulseOnReleaseAndCancelsImmediatelyOnCancel() {
        val initial = KlickPressMachineState()

        val afterDown = reduceKlickPressState(initial, KlickPressEvent.PressDown)
        assertEquals(KlickPressAnimationAction.PressDown, afterDown.action)
        assertEquals(1, afterDown.state.activePressCount)
        assertTrue(afterDown.state.isHeldPressed)

        val afterRelease = reduceKlickPressState(afterDown.state, KlickPressEvent.PressRelease)
        assertEquals(KlickPressAnimationAction.TapPulseThenRelease, afterRelease.action)
        assertEquals(0, afterRelease.state.activePressCount)
        assertFalse(afterRelease.state.isHeldPressed)

        val afterSecondDown = reduceKlickPressState(afterRelease.state, KlickPressEvent.PressDown)
        val afterCancel = reduceKlickPressState(afterSecondDown.state, KlickPressEvent.PressCancel)
        assertEquals(KlickPressAnimationAction.Release, afterCancel.action)
        assertEquals(0, afterCancel.state.activePressCount)
        assertFalse(afterCancel.state.isHeldPressed)
    }

    @Test
    fun pressStateMachineFusesExternalPressedAndDisabledState() {
        val focused = reduceKlickPressState(
            KlickPressMachineState(),
            KlickPressEvent.SyncExternal(enabled = true, pressed = true),
        )
        assertEquals(KlickPressAnimationAction.PressDown, focused.action)
        assertTrue(focused.state.isHeldPressed)

        val tapDownWhileFocused = reduceKlickPressState(focused.state, KlickPressEvent.PressDown)
        val tapReleaseWhileFocused = reduceKlickPressState(tapDownWhileFocused.state, KlickPressEvent.PressRelease)
        assertEquals(KlickPressAnimationAction.PressDown, tapReleaseWhileFocused.action)
        assertTrue(tapReleaseWhileFocused.state.isHeldPressed)

        val unfocused = reduceKlickPressState(
            tapReleaseWhileFocused.state,
            KlickPressEvent.SyncExternal(enabled = true, pressed = false),
        )
        assertEquals(KlickPressAnimationAction.Release, unfocused.action)
        assertFalse(unfocused.state.isHeldPressed)

        val disabled = reduceKlickPressState(
            focused.state,
            KlickPressEvent.SyncExternal(enabled = false, pressed = true),
        )
        assertEquals(KlickPressAnimationAction.ResetImmediate, disabled.action)
        assertFalse(disabled.state.isHeldPressed)

        val downWhileDisabled = reduceKlickPressState(disabled.state, KlickPressEvent.PressDown)
        assertEquals(KlickPressAnimationAction.None, downWhileDisabled.action)

        val reEnabledUnpressed = reduceKlickPressState(
            disabled.state,
            KlickPressEvent.SyncExternal(enabled = true, pressed = false),
        )
        assertEquals(KlickPressAnimationAction.None, reEnabledUnpressed.action)
    }

    @Test
    fun pressPulseDurationScalesWithRemainingProgress() {
        assertEquals(32, resolveKlickPressPulseDurationMillis(-0.5f))
        assertEquals(32, resolveKlickPressPulseDurationMillis(0f))
        assertEquals(16, resolveKlickPressPulseDurationMillis(0.5f))
        assertEquals(3, resolveKlickPressPulseDurationMillis(0.9f))
        assertEquals(0, resolveKlickPressPulseDurationMillis(0.99f))
        assertEquals(0, resolveKlickPressPulseDurationMillis(1f))
        assertEquals(0, resolveKlickPressPulseDurationMillis(1.5f))
    }
}
