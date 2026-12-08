package com.klickui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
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

@Stable
class KlickRevealOriginAnchor {
    var centerInRoot: Offset? by mutableStateOf(null)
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
    internal var revealOriginLocal by mutableStateOf(Offset.Zero)
    internal var revealMaxRadius by mutableFloatStateOf(0f)
    internal val revealRadius = Animatable(0f)

    private var revealJob: Job? = null
    private var activeToken: Long = 0L
    private var isCapturing: Boolean = false

    val isRevealing: Boolean
        get() = snapshot != null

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
        if (isCapturing) return
        val layer = hostGraphicsLayer
        val width = hostSize.width.toFloat()
        val height = hostSize.height.toFloat()
        if (layer == null || width <= 0f || height <= 0f || layer.size.width <= 0 || layer.size.height <= 0) {
            onCommitTheme()
            return
        }

        val token = ++activeToken
        revealJob?.cancel()
        revealJob = scope.launch {
            var committed = false
            try {
                isCapturing = true
                val captured = layer.toImageBitmap()
                isCapturing = false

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
                if (maxRadius <= 0f) {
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
                    isCapturing = false
                    snapshot = null
                    revealMaxRadius = 0f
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
        state.hostGraphicsLayer = graphicsLayer
        onDispose {
            if (state.hostGraphicsLayer === graphicsLayer) {
                state.hostGraphicsLayer = null
            }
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
                        graphicsLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(graphicsLayer)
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
