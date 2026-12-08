package com.nanami.klickui.components

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

internal fun Modifier.klickHardShadowOverflow(shadowOffset: Dp): Modifier = layout { measurable, constraints ->
    val shadowPx = shadowOffset.roundToPx().coerceAtLeast(0)
    if (shadowPx == 0) {
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) {
            placeable.place(0, 0)
        }
    } else {
        val expandedConstraints = constraints.copy(
            minWidth = if (constraints.minWidth > 0) constraints.minWidth + shadowPx else 0,
            maxWidth = if (constraints.hasBoundedWidth) {
                (constraints.maxWidth + shadowPx).coerceAtLeast(constraints.minWidth + shadowPx)
            } else {
                constraints.maxWidth
            },
            minHeight = if (constraints.minHeight > 0) constraints.minHeight + shadowPx else 0,
            maxHeight = if (constraints.hasBoundedHeight) {
                (constraints.maxHeight + shadowPx).coerceAtLeast(constraints.minHeight + shadowPx)
            } else {
                constraints.maxHeight
            },
        )
        val placeable = measurable.measure(expandedConstraints)
        val layoutWidth = (placeable.width - shadowPx).coerceIn(constraints.minWidth, constraints.maxWidth)
        val layoutHeight = (placeable.height - shadowPx).coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(layoutWidth, layoutHeight) {
            placeable.place(0, 0)
        }
    }
}

@Immutable
data class KlickPressMetrics(
    val translation: Dp,
    val shadowOffset: Dp,
)

fun resolveKlickPressMetrics(
    pressProgress: Float,
    shadowOffset: Dp,
    pressTranslation: Dp,
    enabled: Boolean = true,
    shadowEnabled: Boolean = true,
): KlickPressMetrics {
    if (!enabled) {
        return KlickPressMetrics(
            translation = 0.dp,
            shadowOffset = 0.dp,
        )
    }
    val clamped = pressProgress.coerceIn(0f, 1f)
    val resolvedShadow = if (shadowEnabled) shadowOffset * (1f - clamped) else 0.dp
    return KlickPressMetrics(
        translation = pressTranslation * clamped,
        shadowOffset = resolvedShadow,
    )
}

internal enum class KlickPressAnimationAction {
    None,
    PressDown,
    TapPulseThenRelease,
    Release,
    ResetImmediate,
}

internal data class KlickPressMachineState(
    val activePressCount: Int = 0,
    val externalPressed: Boolean = false,
    val enabled: Boolean = true,
) {
    val isHeldPressed: Boolean
        get() = enabled && (externalPressed || activePressCount > 0)
}

internal sealed interface KlickPressEvent {
    data object PressDown : KlickPressEvent
    data object PressRelease : KlickPressEvent
    data object PressCancel : KlickPressEvent
    data class SyncExternal(val enabled: Boolean, val pressed: Boolean) : KlickPressEvent
}

internal data class KlickPressTransition(
    val state: KlickPressMachineState,
    val action: KlickPressAnimationAction,
)

internal fun resolveKlickPressPulseDurationMillis(currentProgress: Float): Int {
    val clamped = currentProgress.coerceIn(0f, 1f)
    if (clamped >= 0.99f) return 0
    return ((1f - clamped) * KlickMotion.PressPulseDurationMillis).roundToInt().coerceAtLeast(32)
}

internal fun reduceKlickPressState(
    current: KlickPressMachineState,
    event: KlickPressEvent,
): KlickPressTransition = when (event) {
    is KlickPressEvent.SyncExternal -> {
        if (!event.enabled) {
            val next = KlickPressMachineState(
                activePressCount = 0,
                externalPressed = event.pressed,
                enabled = false,
            )
            val action = if (current.enabled || current.isHeldPressed) {
                KlickPressAnimationAction.ResetImmediate
            } else {
                KlickPressAnimationAction.None
            }
            KlickPressTransition(next, action)
        } else {
            val next = current.copy(enabled = true, externalPressed = event.pressed)
            val action = when {
                next.isHeldPressed && !current.isHeldPressed -> KlickPressAnimationAction.PressDown
                !next.isHeldPressed && current.isHeldPressed -> KlickPressAnimationAction.Release
                else -> KlickPressAnimationAction.None
            }
            KlickPressTransition(next, action)
        }
    }

    KlickPressEvent.PressDown -> {
        if (!current.enabled) {
            KlickPressTransition(current, KlickPressAnimationAction.None)
        } else {
            val next = current.copy(activePressCount = current.activePressCount + 1)
            KlickPressTransition(next, KlickPressAnimationAction.PressDown)
        }
    }

    KlickPressEvent.PressRelease -> {
        val next = current.copy(activePressCount = (current.activePressCount - 1).coerceAtLeast(0))
        val action = when {
            !next.enabled -> KlickPressAnimationAction.ResetImmediate
            next.isHeldPressed -> KlickPressAnimationAction.PressDown
            else -> KlickPressAnimationAction.TapPulseThenRelease
        }
        KlickPressTransition(next, action)
    }

    KlickPressEvent.PressCancel -> {
        val next = current.copy(activePressCount = (current.activePressCount - 1).coerceAtLeast(0))
        val action = when {
            !next.enabled -> KlickPressAnimationAction.ResetImmediate
            next.isHeldPressed -> KlickPressAnimationAction.None
            else -> KlickPressAnimationAction.Release
        }
        KlickPressTransition(next, action)
    }
}

private class KlickPressController(initialState: KlickPressMachineState) {
    var state: KlickPressMachineState = initialState
    var activeJob: Job? = null
}

@Composable
internal fun rememberKlickPressProgress(
    interactionSource: InteractionSource,
    pressed: Boolean = false,
    enabled: Boolean = true,
    pressDownSpec: AnimationSpec<Float> = KlickMotion.pressDownSpec(),
    pressReleaseSpec: AnimationSpec<Float> = KlickMotion.pressReleaseSpec(),
): State<Float> {
    val animatable = remember { androidx.compose.animation.core.Animatable(if (enabled && pressed) 1f else 0f) }
    val currentPressDownSpec by rememberUpdatedState(pressDownSpec)
    val currentPressReleaseSpec by rememberUpdatedState(pressReleaseSpec)
    val animationScope = rememberCoroutineScope()
    val controller = remember {
        KlickPressController(
            KlickPressMachineState(
                externalPressed = pressed,
                enabled = enabled,
            ),
        )
    }

    fun dispatch(scope: CoroutineScope, event: KlickPressEvent) {
        val transition = reduceKlickPressState(controller.state, event)
        controller.state = transition.state
        when (transition.action) {
            KlickPressAnimationAction.None -> Unit
            KlickPressAnimationAction.PressDown -> {
                controller.activeJob?.cancel()
                controller.activeJob = scope.launch {
                    animatable.animateTo(1f, animationSpec = currentPressDownSpec)
                }
            }

            KlickPressAnimationAction.TapPulseThenRelease -> {
                controller.activeJob?.cancel()
                controller.activeJob = scope.launch {
                    val pulseDuration = resolveKlickPressPulseDurationMillis(animatable.value)
                    if (pulseDuration > 0) {
                        animatable.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = pulseDuration,
                                easing = KlickMotion.StandardEasing,
                            ),
                        )
                    }
                    if (!controller.state.isHeldPressed) {
                        animatable.animateTo(0f, animationSpec = currentPressReleaseSpec)
                    }
                }
            }

            KlickPressAnimationAction.Release -> {
                controller.activeJob?.cancel()
                controller.activeJob = scope.launch {
                    animatable.animateTo(0f, animationSpec = currentPressReleaseSpec)
                }
            }

            KlickPressAnimationAction.ResetImmediate -> {
                controller.activeJob?.cancel()
                controller.activeJob = scope.launch {
                    animatable.snapTo(0f)
                }
            }
        }
    }

    LaunchedEffect(enabled, pressed) {
        dispatch(animationScope, KlickPressEvent.SyncExternal(enabled = enabled, pressed = pressed))
    }

    LaunchedEffect(interactionSource, enabled) {
        if (!enabled) return@LaunchedEffect
        val activePresses = mutableListOf<PressInteraction.Press>()
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    activePresses.add(interaction)
                    dispatch(animationScope, KlickPressEvent.PressDown)
                }

                is PressInteraction.Release -> {
                    activePresses.remove(interaction.press)
                    dispatch(animationScope, KlickPressEvent.PressRelease)
                }

                is PressInteraction.Cancel -> {
                    activePresses.remove(interaction.press)
                    dispatch(animationScope, KlickPressEvent.PressCancel)
                }
            }
        }
    }

    return animatable.asState()
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KlickSurface(
    modifier: Modifier = Modifier,
    shape: Shape = KlickTheme.shapes.medium,
    backgroundColor: Color = KlickTheme.colors.surface,
    contentColor: Color = KlickTheme.colors.contentColorFor(backgroundColor),
    borderColor: Color = KlickTheme.colors.borderColorFor(backgroundColor),
    borderWidth: Dp = KlickTheme.elevation.borderWidth,
    shadowEnabled: Boolean = true,
    shadowColor: Color = KlickTheme.colors.shadow,
    shadowOffset: Dp = KlickTheme.elevation.shadowOffset,
    pressTranslation: Dp = KlickTheme.elevation.pressTranslation,
    pressed: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    role: Role? = null,
    interactionSource: MutableInteractionSource? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val pressProgressState = rememberKlickPressProgress(
        interactionSource = resolvedInteraction,
        pressed = pressed,
        enabled = enabled,
    )

    val clickableModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = resolvedInteraction,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = onClick ?: {},
            onLongClick = onLongClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                clip = false
                val metrics = resolveKlickPressMetrics(
                    pressProgress = pressProgressState.value,
                    shadowOffset = shadowOffset,
                    pressTranslation = pressTranslation,
                    enabled = enabled,
                    shadowEnabled = shadowEnabled,
                )
                val translationPx = metrics.translation.toPx()
                translationX = translationPx
                translationY = translationPx
            }
            .drawBehind {
                val metrics = resolveKlickPressMetrics(
                    pressProgress = pressProgressState.value,
                    shadowOffset = shadowOffset,
                    pressTranslation = pressTranslation,
                    enabled = enabled,
                    shadowEnabled = shadowEnabled,
                )
                val shadowPx = metrics.shadowOffset.toPx()
                if (shadowPx > 0.01f && shadowColor.alpha > 0f) {
                    val outline = shape.createOutline(size, layoutDirection, this)
                    translate(left = shadowPx, top = shadowPx) {
                        drawOutline(outline = outline, color = shadowColor)
                    }
                }
            }
            .background(color = backgroundColor, shape = shape)
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.border(width = borderWidth, color = borderColor, shape = shape)
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .then(clickableModifier)
            .padding(contentPadding),
        contentAlignment = contentAlignment,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

@Preview(name = "KlickSurface Light", showBackground = true)
@Composable
private fun KlickSurfaceLightPreview() {
    KlickSurfacePreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSurface Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSurfaceDarkPreview() {
    KlickSurfacePreviewContent(darkTheme = true)
}

@Composable
private fun KlickSurfacePreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val colors = KlickTheme.colors
        Column(
            modifier = Modifier
                .background(colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
            ) {
                KlickText(text = "默认卡片容器 (14.dp)", style = KlickTextStyle.TitleMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KlickSurface(
                    shape = KlickTheme.shapes.small,
                    backgroundColor = colors.accents.yellow,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    KlickText(text = "10.dp 撞色", style = KlickTextStyle.LabelMedium)
                }
                KlickSurface(
                    shape = CircleShape,
                    backgroundColor = colors.accents.mint,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    KlickText(text = "CircleShape", style = KlickTextStyle.LabelMedium)
                }
            }
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = colors.disabledContainer,
                contentColor = colors.onSurfaceDisabled,
                shadowEnabled = false,
                enabled = false,
                contentPadding = PaddingValues(14.dp),
            ) {
                KlickText(text = "扁平无投影禁用容器", style = KlickTextStyle.BodyMedium)
            }
        }
    }
}
