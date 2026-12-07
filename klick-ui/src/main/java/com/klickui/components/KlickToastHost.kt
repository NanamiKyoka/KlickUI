package com.klickui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.klickui.theme.KlickMotion
import com.klickui.theme.KlickTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

const val DEFAULT_KLICK_TOAST_DURATION_MILLIS = 1800L

@Immutable
data class KlickToastData(
    val id: Long,
    val message: String,
    val tone: KlickToastTone = KlickToastTone.Default,
    val icon: ImageVector? = null,
    val durationMillis: Long = DEFAULT_KLICK_TOAST_DURATION_MILLIS,
)

enum class KlickToastQueuePolicy {
    Replace,
    Queue,
}

fun resolveKlickToastDurationMillis(durationMillis: Long): Long =
    durationMillis.coerceIn(500L, 10_000L)

@Stable
class KlickToastHostState internal constructor(
    private val delayProvider: suspend (Long) -> Unit = { delay(it) },
) {
    constructor() : this({ delay(it) })

    private val queueMutex = Mutex()
    private var nextId = 1L
    private var activeJob: Job? = null
    private var activeCompletion: CompletableDeferred<Unit>? = null

    var currentToast by mutableStateOf<KlickToastData?>(null)
        private set

    var isVisible by mutableStateOf(false)
        private set

    suspend fun showToast(
        message: String,
        tone: KlickToastTone = KlickToastTone.Default,
        icon: ImageVector? = null,
        durationMillis: Long = DEFAULT_KLICK_TOAST_DURATION_MILLIS,
        policy: KlickToastQueuePolicy = KlickToastQueuePolicy.Replace,
    ) {
        val toast = KlickToastData(
            id = nextId++,
            message = message,
            tone = tone,
            icon = icon,
            durationMillis = resolveKlickToastDurationMillis(durationMillis),
        )
        when (policy) {
            KlickToastQueuePolicy.Replace -> {
                activeJob?.cancel()
                activeCompletion?.complete(Unit)
                displaySingle(toast)
            }
            KlickToastQueuePolicy.Queue -> {
                queueMutex.withLock {
                    displaySingle(toast)
                }
            }
        }
    }

    fun dismiss() {
        activeJob?.cancel()
        activeJob = null
        activeCompletion?.complete(Unit)
        activeCompletion = null
        isVisible = false
        currentToast = null
    }

    private suspend fun displaySingle(toast: KlickToastData) = coroutineScope {
        val completion = CompletableDeferred<Unit>()
        activeCompletion = completion
        val job = launch {
            currentToast = toast
            isVisible = true
            try {
                delayProvider(toast.durationMillis)
            } finally {
                if (currentToast?.id == toast.id) {
                    isVisible = false
                }
            }
            if (currentToast?.id == toast.id) {
                delayProvider(KlickMotion.SurfaceExitDurationMillis.toLong())
                if (currentToast?.id == toast.id) {
                    currentToast = null
                }
            }
        }
        activeJob = job
        try {
            job.join()
        } catch (cancelled: CancellationException) {
            job.cancel()
            throw cancelled
        } finally {
            if (activeJob === job) {
                activeJob = null
            }
            if (activeCompletion === completion) {
                activeCompletion = null
            }
            completion.complete(Unit)
        }
    }
}

@Composable
fun rememberKlickToastHostState(): KlickToastHostState = remember { KlickToastHostState() }

@Composable
fun KlickToastHost(
    hostState: KlickToastHostState,
    modifier: Modifier = Modifier,
) {
    val toast = hostState.currentToast
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        KlickToastBanner(
            message = toast?.message.orEmpty(),
            visible = hostState.isVisible && toast != null,
            tone = toast?.tone ?: KlickToastTone.Default,
            icon = toast?.icon,
        )
    }
}

@Preview(name = "KlickToastHost Light", showBackground = true)
@Composable
private fun KlickToastHostLightPreview() {
    KlickToastHostPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickToastHost Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickToastHostDarkPreview() {
    KlickToastHostPreviewContent(darkTheme = true)
}

@Composable
private fun KlickToastHostPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            KlickToastBanner(
                message = "KlickToastHost 队列托管提示",
                visible = true,
                tone = KlickToastTone.Success,
            )
        }
    }
}
