package com.nanami.klickui.components.overlays

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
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
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

const val DEFAULT_KLICK_TOAST_DURATION_MILLIS = 1800L
const val DEFAULT_KLICK_ACTION_TOAST_DURATION_MILLIS = 4000L

@Immutable
data class KlickToastData(
    val id: Long,
    val message: String,
    val tone: KlickToastTone = KlickToastTone.Default,
    val icon: ImageVector? = null,
    val durationMillis: Long = DEFAULT_KLICK_TOAST_DURATION_MILLIS,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val dismissible: Boolean = false,
    val showCountdown: Boolean = false,
) {
    val hasAction: Boolean
        get() = !actionLabel.isNullOrBlank() && onAction != null
}

enum class KlickToastQueuePolicy {
    Replace,
    Queue,
}

fun resolveKlickToastDurationMillis(durationMillis: Long): Long =
    durationMillis.coerceIn(500L, 10_000L)

internal fun resolveDefaultKlickToastDurationMillis(
    durationMillis: Long?,
    hasAction: Boolean,
): Long = resolveKlickToastDurationMillis(
    durationMillis ?: if (hasAction) {
        DEFAULT_KLICK_ACTION_TOAST_DURATION_MILLIS
    } else {
        DEFAULT_KLICK_TOAST_DURATION_MILLIS
    },
)

@Stable
class KlickToastHostState internal constructor(
    private val delayProvider: suspend (Long) -> Unit = { delay(it) },
) {
    constructor() : this({ delay(it) })

    private val queueMutex = Mutex()
    private var nextId = 1L
    private var activeJob: Job? = null

    var currentToast by mutableStateOf<KlickToastData?>(null)
        private set

    var isVisible by mutableStateOf(false)
        private set

    suspend fun showToast(
        message: String,
        tone: KlickToastTone = KlickToastTone.Default,
        icon: ImageVector? = null,
        durationMillis: Long? = null,
        policy: KlickToastQueuePolicy = KlickToastQueuePolicy.Replace,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
        dismissible: Boolean = !actionLabel.isNullOrBlank() && onAction != null,
        showCountdown: Boolean = !actionLabel.isNullOrBlank() && onAction != null,
    ) {
        val hasAction = !actionLabel.isNullOrBlank() && onAction != null
        val toast = KlickToastData(
            id = nextId++,
            message = message,
            tone = tone,
            icon = icon,
            durationMillis = resolveDefaultKlickToastDurationMillis(
                durationMillis = durationMillis,
                hasAction = hasAction,
            ),
            actionLabel = actionLabel,
            onAction = onAction,
            dismissible = dismissible,
            showCountdown = showCountdown,
        )
        when (policy) {
            KlickToastQueuePolicy.Replace -> {
                activeJob?.cancel()
                displaySingle(toast)
            }
            KlickToastQueuePolicy.Queue -> {
                queueMutex.withLock {
                    displaySingle(toast)
                }
            }
        }
    }

    fun triggerAction() {
        val toast = currentToast ?: return
        val action = toast.onAction
        dismiss()
        action?.invoke()
    }

    fun dismiss() {
        activeJob?.cancel()
        activeJob = null
        isVisible = false
        currentToast = null
    }

    private suspend fun displaySingle(toast: KlickToastData) = coroutineScope {
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            val thisJob = coroutineContext[Job]
            activeJob = thisJob
            currentToast = toast
            isVisible = true
            try {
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
            } finally {
                if (activeJob === thisJob) {
                    activeJob = null
                }
            }
        }
        job.join()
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
    val visible = hostState.isVisible && toast != null
    val countdownProgress = remember(toast?.id) { Animatable(1f) }

    LaunchedEffect(toast?.id, toast?.showCountdown, hostState.isVisible) {
        if (toast != null && toast.showCountdown && hostState.isVisible) {
            countdownProgress.snapTo(1f)
            countdownProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = toast.durationMillis.toInt(),
                    easing = LinearEasing,
                ),
            )
        }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        KlickToastBanner(
            message = toast?.message.orEmpty(),
            visible = visible,
            tone = toast?.tone ?: KlickToastTone.Default,
            icon = toast?.icon,
            actionLabel = toast?.actionLabel,
            onAction = if (toast?.hasAction == true) {
                { hostState.triggerAction() }
            } else {
                null
            },
            onDismiss = if (toast?.dismissible == true) {
                { hostState.dismiss() }
            } else {
                null
            },
            remainingProgress = if (toast?.showCountdown == true) countdownProgress.value else null,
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickToastBanner(
                message = "KlickToastHost 队列托管提示",
                visible = true,
                tone = KlickToastTone.Success,
            )
            KlickToastBanner(
                message = "已归档 3 本漫画",
                visible = true,
                tone = KlickToastTone.Default,
                actionLabel = "撤销",
                onAction = {},
                onDismiss = {},
                remainingProgress = 0.7f,
            )
        }
    }
}
