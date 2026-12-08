package com.nanami.klickui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

fun resolveKlickRevealMaxRadius(
    origin: Offset,
    width: Float,
    height: Float,
): Float {
    if (width <= 0f || height <= 0f || !width.isFinite() || !height.isFinite()) {
        return 0f
    }
    val ox = if (origin.x.isFinite()) origin.x else width * 0.5f
    val oy = if (origin.y.isFinite()) origin.y else height * 0.5f
    val dx = maxOf(abs(ox), abs(width - ox))
    val dy = maxOf(abs(oy), abs(height - oy))
    return hypot(dx, dy)
}

fun hasKlickRevealReachedTop(
    revealRadius: Float,
    revealOriginY: Float,
    topEdgeY: Float = 0f,
): Boolean {
    if (!revealRadius.isFinite() || !revealOriginY.isFinite() || !topEdgeY.isFinite()) {
        return false
    }
    if (revealRadius < 0f) return false
    return revealOriginY - revealRadius <= topEdgeY
}

internal enum class KlickThemeRevealPhase {
    Idle,
    Capturing,
    Revealing,
}

internal data class KlickThemeRevealCaptureState(
    val phase: KlickThemeRevealPhase = KlickThemeRevealPhase.Idle,
    val shouldRecordSnapshot: Boolean = false,
    val hasSnapshot: Boolean = false,
) {
    val isCapturing: Boolean
        get() = phase == KlickThemeRevealPhase.Capturing

    val isRevealing: Boolean
        get() = phase == KlickThemeRevealPhase.Revealing && hasSnapshot
}

internal sealed interface KlickThemeRevealTransitionEvent {
    data class RequestToggle(val hasValidHostBounds: Boolean) : KlickThemeRevealTransitionEvent
    data class SnapshotCaptured(val maxRadius: Float) : KlickThemeRevealTransitionEvent
    data object CaptureFailedOrCancelled : KlickThemeRevealTransitionEvent
    data object RevealFinished : KlickThemeRevealTransitionEvent
}

internal data class KlickThemeRevealTransitionResult(
    val state: KlickThemeRevealCaptureState,
    val shouldStartCapture: Boolean = false,
    val shouldCommitImmediately: Boolean = false,
    val shouldClearSnapshot: Boolean = false,
)

internal fun reduceKlickThemeRevealState(
    current: KlickThemeRevealCaptureState,
    event: KlickThemeRevealTransitionEvent,
): KlickThemeRevealTransitionResult = when (event) {
    is KlickThemeRevealTransitionEvent.RequestToggle -> {
        if (current.isCapturing || current.isRevealing) {
            KlickThemeRevealTransitionResult(state = current)
        } else if (!event.hasValidHostBounds) {
            KlickThemeRevealTransitionResult(
                state = KlickThemeRevealCaptureState(),
                shouldCommitImmediately = true,
                shouldClearSnapshot = true,
            )
        } else {
            KlickThemeRevealTransitionResult(
                state = KlickThemeRevealCaptureState(
                    phase = KlickThemeRevealPhase.Capturing,
                    shouldRecordSnapshot = true,
                    hasSnapshot = false,
                ),
                shouldStartCapture = true,
            )
        }
    }

    is KlickThemeRevealTransitionEvent.SnapshotCaptured -> {
        if (current.phase != KlickThemeRevealPhase.Capturing || !event.maxRadius.isFinite() || event.maxRadius <= 0f) {
            KlickThemeRevealTransitionResult(
                state = KlickThemeRevealCaptureState(),
                shouldCommitImmediately = current.phase == KlickThemeRevealPhase.Capturing,
                shouldClearSnapshot = true,
            )
        } else {
            KlickThemeRevealTransitionResult(
                state = KlickThemeRevealCaptureState(
                    phase = KlickThemeRevealPhase.Revealing,
                    shouldRecordSnapshot = false,
                    hasSnapshot = true,
                ),
            )
        }
    }

    KlickThemeRevealTransitionEvent.CaptureFailedOrCancelled,
    KlickThemeRevealTransitionEvent.RevealFinished,
    -> KlickThemeRevealTransitionResult(
        state = KlickThemeRevealCaptureState(),
        shouldClearSnapshot = true,
    )
}

@Stable
class KlickRevealOriginAnchor {
    var centerInRoot: Offset? = null
        internal set
}

@Composable
fun rememberKlickRevealOriginAnchor(): KlickRevealOriginAnchor = remember {
    KlickRevealOriginAnchor()
}

fun Modifier.klickRevealOrigin(anchor: KlickRevealOriginAnchor): Modifier = onGloballyPositioned { coordinates ->
    if (coordinates.isAttached) {
        anchor.centerInRoot = coordinates.boundsInRoot().center
    }
}

fun Modifier.onKlickRevealOriginChanged(onOriginChanged: (Offset) -> Unit): Modifier =
    onGloballyPositioned { coordinates ->
        if (coordinates.isAttached) {
            onOriginChanged(coordinates.boundsInRoot().center)
        }
    }

@Stable
class KlickThemeRevealState internal constructor(
    private val scope: CoroutineScope,
    internal var animationSpec: AnimationSpec<Float>,
) {
    internal var hostGraphicsLayer: GraphicsLayer? = null
    internal var hostOriginInRoot: Offset = Offset.Zero
    internal var hostSize: IntSize = IntSize.Zero

    internal var snapshot by mutableStateOf<ImageBitmap?>(null)
    internal var shouldRecordSnapshot by mutableStateOf(false)
    internal var revealOriginLocal by mutableStateOf(Offset.Zero)
    internal var revealMaxRadius by mutableFloatStateOf(0f)
    internal val revealRadius = Animatable(0f)

    private var revealJob: Job? = null
    private var activeToken: Long = 0L
    private var captureState = KlickThemeRevealCaptureState()
    private var recordDeferred: CompletableDeferred<Boolean>? = null

    val isRevealing: Boolean
        get() = snapshot != null

    val hasRevealReachedTop: Boolean by derivedStateOf {
        isRevealing && hasKlickRevealReachedTop(
            revealRadius = revealRadius.value,
            revealOriginY = revealOriginLocal.y,
        )
    }

    internal fun attachHostGraphicsLayer(layer: GraphicsLayer) {
        hostGraphicsLayer = layer
    }

    internal fun detachHostGraphicsLayer(layer: GraphicsLayer) {
        if (hostGraphicsLayer === layer) {
            hostGraphicsLayer = null
            recordDeferred?.complete(false)
        }
    }

    internal fun onSnapshotFrameRecorded() {
        recordDeferred?.complete(true)
    }

    private fun applyTransition(event: KlickThemeRevealTransitionEvent): KlickThemeRevealTransitionResult {
        val result = reduceKlickThemeRevealState(captureState, event)
        captureState = result.state
        if (shouldRecordSnapshot != result.state.shouldRecordSnapshot) {
            shouldRecordSnapshot = result.state.shouldRecordSnapshot
        }
        if (result.shouldClearSnapshot) {
            snapshot = null
            revealMaxRadius = 0f
            recordDeferred = null
        }
        return result
    }

    fun toggleTheme(
        anchor: KlickRevealOriginAnchor,
        onCommitTheme: () -> Unit,
    ) {
        toggleTheme(
            originInRoot = anchor.centerInRoot,
            onCommitTheme = onCommitTheme,
        )
    }

    fun toggleTheme(
        originInRoot: Offset? = null,
        onCommitTheme: () -> Unit,
    ) {
        if (captureState.isCapturing || isRevealing) return
        val layer = hostGraphicsLayer
        val width = hostSize.width.toFloat()
        val height = hostSize.height.toFloat()
        val startResult = applyTransition(
            KlickThemeRevealTransitionEvent.RequestToggle(
                hasValidHostBounds = layer != null && width > 0f && height > 0f,
            ),
        )
        if (!startResult.shouldStartCapture) {
            if (startResult.shouldCommitImmediately) {
                onCommitTheme()
            }
            return
        }

        val token = ++activeToken
        revealJob?.cancel()
        val deferred = CompletableDeferred<Boolean>()
        recordDeferred = deferred
        revealJob = scope.launch {
            var committed = false
            try {
                val recorded = withTimeoutOrNull(250L) { deferred.await() } == true
                if (!recorded || layer == null || layer.size.width <= 0 || layer.size.height <= 0) {
                    applyTransition(KlickThemeRevealTransitionEvent.CaptureFailedOrCancelled)
                    committed = true
                    onCommitTheme()
                    return@launch
                }

                val captured = layer.toImageBitmap()
                val localOrigin = if (originInRoot != null && originInRoot.isSpecified) {
                    originInRoot - hostOriginInRoot
                } else {
                    Offset(width * 0.5f, height * 0.5f)
                }
                val maxRadius = resolveKlickRevealMaxRadius(
                    origin = localOrigin,
                    width = width,
                    height = height,
                )
                val capturedResult = applyTransition(
                    KlickThemeRevealTransitionEvent.SnapshotCaptured(maxRadius = maxRadius),
                )
                if (!capturedResult.state.isRevealing) {
                    committed = true
                    onCommitTheme()
                    return@launch
                }

                revealRadius.snapTo(0f)
                revealOriginLocal = localOrigin
                revealMaxRadius = maxRadius
                snapshot = captured

                committed = true
                onCommitTheme()

                withFrameNanos { }
                revealRadius.animateTo(
                    targetValue = maxRadius,
                    animationSpec = animationSpec,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                if (!committed) {
                    onCommitTheme()
                }
            } finally {
                if (activeToken == token) {
                    recordDeferred?.complete(false)
                    applyTransition(KlickThemeRevealTransitionEvent.RevealFinished)
                }
            }
        }
    }
}

val LocalKlickThemeRevealState = staticCompositionLocalOf<KlickThemeRevealState?> { null }

@Composable
fun rememberKlickThemeRevealState(
    animationSpec: AnimationSpec<Float> = KlickMotion.themeRevealSpec(),
): KlickThemeRevealState {
    val scope = rememberCoroutineScope()
    return remember(scope) {
        KlickThemeRevealState(
            scope = scope,
            animationSpec = animationSpec,
        )
    }.apply {
        this.animationSpec = animationSpec
    }
}

@Composable
fun KlickThemeRevealHost(
    modifier: Modifier = Modifier,
    state: KlickThemeRevealState = rememberKlickThemeRevealState(),
    showRevealRing: Boolean = true,
    revealRingColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val graphicsLayer = rememberGraphicsLayer()

    DisposableEffect(state, graphicsLayer) {
        state.attachHostGraphicsLayer(graphicsLayer)
        onDispose {
            state.detachHostGraphicsLayer(graphicsLayer)
        }
    }

    CompositionLocalProvider(LocalKlickThemeRevealState provides state) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .onGloballyPositioned { coordinates ->
                    if (coordinates.isAttached) {
                        state.hostOriginInRoot = coordinates.positionInRoot()
                        state.hostSize = coordinates.size
                    }
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        if (state.shouldRecordSnapshot) {
                            graphicsLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(graphicsLayer)
                            state.onSnapshotFrameRecorded()
                        } else {
                            drawContent()
                        }
                    },
            ) {
                content()
            }

            val activeSnapshot = state.snapshot
            if (activeSnapshot != null) {
                val ringColor = revealRingColor ?: KlickTheme.colors.outline
                val ringWidth = KlickTheme.elevation.borderWidth
                val circlePath = remember { Path() }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dstSize = IntSize(
                        width = size.width.roundToInt().coerceAtLeast(1),
                        height = size.height.roundToInt().coerceAtLeast(1),
                    )
                    val radius = state.revealRadius.value
                    val origin = state.revealOriginLocal

                    if (radius <= 0f) {
                        drawImage(
                            image = activeSnapshot,
                            dstSize = dstSize,
                        )
                    } else {
                        circlePath.reset()
                        circlePath.addOval(
                            Rect(
                                left = origin.x - radius,
                                top = origin.y - radius,
                                right = origin.x + radius,
                                bottom = origin.y + radius,
                            ),
                        )
                        clipPath(
                            path = circlePath,
                            clipOp = ClipOp.Difference,
                        ) {
                            drawImage(
                                image = activeSnapshot,
                                dstSize = dstSize,
                            )
                        }
                        if (showRevealRing && radius < state.revealMaxRadius) {
                            drawCircle(
                                color = ringColor,
                                radius = radius,
                                center = origin,
                                style = Stroke(width = ringWidth.toPx()),
                            )
                        }
                    }
                }
            }
        }
    }
}
