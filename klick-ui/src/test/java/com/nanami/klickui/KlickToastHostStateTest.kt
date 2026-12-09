package com.nanami.klickui

import com.nanami.klickui.components.overlays.DEFAULT_KLICK_ACTION_TOAST_DURATION_MILLIS
import com.nanami.klickui.components.overlays.DEFAULT_KLICK_TOAST_DURATION_MILLIS
import com.nanami.klickui.components.overlays.KlickToastHostState
import com.nanami.klickui.components.overlays.KlickToastQueuePolicy
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.components.overlays.resolveKlickToastDurationMillis
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickToastHostStateTest {
    @Test
    fun toastDurationClampsToSafeBounds() {
        assertEquals(500L, resolveKlickToastDurationMillis(100L))
        assertEquals(1800L, resolveKlickToastDurationMillis(1800L))
        assertEquals(10_000L, resolveKlickToastDurationMillis(25_000L))
    }

    @Test
    fun showToastDisplaysAndAutoDismisses() = runBlocking {
        val delays = mutableListOf<Long>()
        val gate = CompletableDeferred<Unit>()
        var firstDelay = true
        val state = KlickToastHostState { ms ->
            delays += ms
            if (firstDelay) {
                firstDelay = false
                gate.await()
            }
        }

        val job = launch {
            state.showToast(
                message = "Saved",
                tone = KlickToastTone.Success,
                durationMillis = 1200L,
            )
        }
        yield()

        assertTrue(state.isVisible)
        assertEquals("Saved", state.currentToast?.message)
        assertEquals(KlickToastTone.Success, state.currentToast?.tone)

        gate.complete(Unit)
        job.join()

        assertFalse(state.isVisible)
        assertNull(state.currentToast)
        assertEquals(listOf(1200L, 150L), delays)
    }

    @Test
    fun replacePolicyCancelsPreviousToastImmediately() = runBlocking {
        val firstGate = CompletableDeferred<Unit>()
        val secondGate = CompletableDeferred<Unit>()
        var calls = 0
        val state = KlickToastHostState {
            calls += 1
            when (calls) {
                1 -> firstGate.await()
                2 -> secondGate.await()
            }
        }

        val firstJob = launch {
            state.showToast("First", policy = KlickToastQueuePolicy.Replace)
        }
        yield()
        assertEquals("First", state.currentToast?.message)

        val secondJob = launch {
            state.showToast("Second", tone = KlickToastTone.Warning, policy = KlickToastQueuePolicy.Replace)
        }
        yield()

        assertTrue(state.isVisible)
        assertEquals("Second", state.currentToast?.message)
        assertEquals(KlickToastTone.Warning, state.currentToast?.tone)

        secondGate.complete(Unit)
        firstJob.join()
        secondJob.join()

        assertFalse(state.isVisible)
        assertNull(state.currentToast)
    }

    @Test
    fun queuePolicyProcessesToastsInFifoOrder() = runBlocking {
        val seen = mutableListOf<String>()
        val gate1 = CompletableDeferred<Unit>()
        val gate2 = CompletableDeferred<Unit>()
        var delayIndex = 0
        val state = KlickToastHostState {
            delayIndex += 1
            when (delayIndex) {
                1 -> gate1.await()
                3 -> gate2.await()
            }
        }

        val job1 = launch {
            state.showToast("First", policy = KlickToastQueuePolicy.Queue)
        }
        yield()
        seen += state.currentToast?.message.orEmpty()

        val job2 = launch {
            state.showToast("Second", policy = KlickToastQueuePolicy.Queue)
        }
        yield()
        assertEquals("First", state.currentToast?.message)

        gate1.complete(Unit)
        job1.join()
        yield()
        seen += state.currentToast?.message.orEmpty()

        gate2.complete(Unit)
        job2.join()

        assertEquals(listOf("First", "Second"), seen)
        assertFalse(state.isVisible)
        assertNull(state.currentToast)
    }

    @Test
    fun dismissClearsActiveToastImmediately() = runBlocking {
        val gate = CompletableDeferred<Unit>()
        val state = KlickToastHostState { gate.await() }

        val job = launch {
            state.showToast("Active")
        }
        yield()
        assertTrue(state.isVisible)

        state.dismiss()
        job.join()

        assertFalse(state.isVisible)
        assertNull(state.currentToast)
    }

    @Test
    fun actionToastUsesLongerDefaultDurationAndPopulatesFlags() = runBlocking {
        val delays = mutableListOf<Long>()
        val gate = CompletableDeferred<Unit>()
        var first = true
        val state = KlickToastHostState { ms ->
            delays += ms
            if (first) {
                first = false
                gate.await()
            }
        }

        val job = launch {
            state.showToast(
                message = "Removed item",
                actionLabel = "Undo",
                onAction = {},
            )
        }
        yield()

        val toast = state.currentToast
        assertTrue(state.isVisible)
        assertEquals("Undo", toast?.actionLabel)
        assertTrue(toast?.hasAction == true)
        assertTrue(toast?.dismissible == true)
        assertTrue(toast?.showCountdown == true)
        assertEquals(DEFAULT_KLICK_ACTION_TOAST_DURATION_MILLIS, toast?.durationMillis)

        gate.complete(Unit)
        job.join()

        assertEquals(listOf(DEFAULT_KLICK_ACTION_TOAST_DURATION_MILLIS, 150L), delays)
        assertEquals(1800L, DEFAULT_KLICK_TOAST_DURATION_MILLIS)
    }

    @Test
    fun triggerActionDismissesCurrentAndRunsCallbackSafely() = runBlocking {
        val gate = CompletableDeferred<Unit>()
        val state = KlickToastHostState { gate.await() }
        var actionInvoked = 0

        val job = launch {
            state.showToast(
                message = "Deleted",
                actionLabel = "Undo",
                onAction = { actionInvoked += 1 },
            )
        }
        yield()
        assertTrue(state.isVisible)

        state.triggerAction()
        job.join()

        assertEquals(1, actionInvoked)
        assertFalse(state.isVisible)
        assertNull(state.currentToast)
    }

    @Test
    fun dismissAdvancesQueuedToastToNextItem() = runBlocking {
        val gate1 = CompletableDeferred<Unit>()
        val gate2 = CompletableDeferred<Unit>()
        var calls = 0
        val state = KlickToastHostState {
            calls += 1
            when (calls) {
                1 -> gate1.await()
                2 -> gate2.await()
            }
        }

        val job1 = launch { state.showToast("First", policy = KlickToastQueuePolicy.Queue) }
        yield()
        val job2 = launch { state.showToast("Second", policy = KlickToastQueuePolicy.Queue) }
        yield()

        assertEquals("First", state.currentToast?.message)
        state.dismiss()
        job1.join()
        yield()

        assertTrue(state.isVisible)
        assertEquals("Second", state.currentToast?.message)

        gate2.complete(Unit)
        job2.join()
        assertFalse(state.isVisible)
    }
}
