package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedVisibility
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.overlays.KlickDialogActions
import com.nanami.klickui.components.overlays.KlickModalDialog
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.bestContrastForeground
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

@Immutable
data class KlickHsvColor(
    val hue: Float,
    val saturation: Float,
    val value: Float,
    val alpha: Float = 1f,
) {
    fun clamped(): KlickHsvColor = clampKlickHsv(
        hue = hue,
        saturation = saturation,
        value = value,
        alpha = alpha,
    )

    fun toColor(): Color = hsvToColor(
        hue = hue,
        saturation = saturation,
        value = value,
        alpha = alpha,
    )
}

@Immutable
object KlickColorPickerDefaults {
    val DefaultColor = Color(0xFFFFE14D)

    val DefaultPresets: List<Color> = listOf(
        Color(0xFFFFE14D),
        Color(0xFFFF6B6B),
        Color(0xFF2EC4B6),
        Color(0xFF3A86FF),
        Color(0xFF9B5DE5),
        Color(0xFF7C3AED),
        Color(0xFFFF9F1C),
        Color(0xFF10B981),
        Color(0xFFEC4899),
        Color(0xFF141414),
        Color(0xFF6B7280),
        Color(0xFFFFFFFF),
    )
}

internal fun clampKlickHsv(
    hue: Float,
    saturation: Float,
    value: Float,
    alpha: Float = 1f,
): KlickHsvColor = KlickHsvColor(
    hue = (if (hue.isFinite()) hue else 0f).coerceIn(0f, 360f),
    saturation = (if (saturation.isFinite()) saturation else 0f).coerceIn(0f, 1f),
    value = (if (value.isFinite()) value else 0f).coerceIn(0f, 1f),
    alpha = (if (alpha.isFinite()) alpha else 1f).coerceIn(0f, 1f),
)

fun hsvToColor(
    hue: Float,
    saturation: Float,
    value: Float,
    alpha: Float = 1f,
): Color {
    val clamped = clampKlickHsv(hue = hue, saturation = saturation, value = value, alpha = alpha)
    val h = if (clamped.hue >= 360f) 0f else clamped.hue
    val s = clamped.saturation
    val v = clamped.value
    val c = v * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = v - c
    val (r1, g1, b1) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(
        red = (r1 + m).coerceIn(0f, 1f),
        green = (g1 + m).coerceIn(0f, 1f),
        blue = (b1 + m).coerceIn(0f, 1f),
        alpha = clamped.alpha,
    )
}

fun colorToHsv(color: Color): KlickHsvColor {
    val r = color.red.coerceIn(0f, 1f)
    val g = color.green.coerceIn(0f, 1f)
    val b = color.blue.coerceIn(0f, 1f)
    val a = color.alpha.coerceIn(0f, 1f)

    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min

    val rawHue = when {
        delta < 1e-6f -> 0f
        max == r -> 60f * (((g - b) / delta) % 6f)
        max == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }
    val hue = ((rawHue % 360f) + 360f) % 360f
    val saturation = if (max < 1e-6f) 0f else (delta / max).coerceIn(0f, 1f)
    return KlickHsvColor(
        hue = hue,
        saturation = saturation,
        value = max.coerceIn(0f, 1f),
        alpha = a,
    )
}

fun parseKlickHexColor(
    raw: String,
    allowAlpha: Boolean = true,
): Color? {
    val trimmed = raw.trim()
    val hex = if (trimmed.startsWith("#")) trimmed.substring(1) else trimmed
    if (hex.isEmpty()) return null
    for (ch in hex) {
        val isHexDigit = ch in '0'..'9' || ch in 'a'..'f' || ch in 'A'..'F'
        if (!isHexDigit) return null
    }
    return when (hex.length) {
        6 -> {
            val r = hex.substring(0, 2).toInt(16)
            val g = hex.substring(2, 4).toInt(16)
            val b = hex.substring(4, 6).toInt(16)
            Color(
                red = r / 255f,
                green = g / 255f,
                blue = b / 255f,
                alpha = 1f,
            )
        }
        8 -> {
            if (!allowAlpha) return null
            val a = hex.substring(0, 2).toInt(16)
            val r = hex.substring(2, 4).toInt(16)
            val g = hex.substring(4, 6).toInt(16)
            val b = hex.substring(6, 8).toInt(16)
            Color(
                red = r / 255f,
                green = g / 255f,
                blue = b / 255f,
                alpha = a / 255f,
            )
        }
        else -> null
    }
}

fun formatKlickHexColor(
    color: Color,
    includeAlpha: Boolean = false,
): String {
    val a = (color.alpha.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    val r = (color.red.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    val g = (color.green.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    val b = (color.blue.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    return if (includeAlpha) {
        "#${toHexByte(a)}${toHexByte(r)}${toHexByte(g)}${toHexByte(b)}"
    } else {
        "#${toHexByte(r)}${toHexByte(g)}${toHexByte(b)}"
    }
}

private fun toHexByte(value: Int): String =
    value.coerceIn(0, 255).toString(16).uppercase().padStart(2, '0')

internal fun resolveKlickColorWithAlpha(
    color: Color,
    showAlpha: Boolean,
): Color = Color(
    red = color.red.coerceIn(0f, 1f),
    green = color.green.coerceIn(0f, 1f),
    blue = color.blue.coerceIn(0f, 1f),
    alpha = if (showAlpha) color.alpha.coerceIn(0f, 1f) else 1f,
)

internal fun sanitizeKlickHexInput(
    input: String,
    allowAlpha: Boolean,
): String {
    val maxDigits = if (allowAlpha) 8 else 6
    val trimmed = input.trimStart()
    val hasPrefix = trimmed.startsWith("#")
    val digits = buildString(maxDigits) {
        for (ch in trimmed) {
            if (length >= maxDigits) break
            if (ch in '0'..'9' || ch in 'a'..'f' || ch in 'A'..'F') {
                append(ch.uppercaseChar())
            }
        }
    }
    return if (hasPrefix) "#$digits" else digits
}

internal fun compositeKlickColorOver(
    foreground: Color,
    background: Color,
): Color {
    val fgA = foreground.alpha.coerceIn(0f, 1f)
    val bgA = background.alpha.coerceIn(0f, 1f)
    val outA = fgA + bgA * (1f - fgA)
    if (outA <= 1e-6f) return Color.Transparent
    val r = (foreground.red.coerceIn(0f, 1f) * fgA + background.red.coerceIn(0f, 1f) * bgA * (1f - fgA)) / outA
    val g = (foreground.green.coerceIn(0f, 1f) * fgA + background.green.coerceIn(0f, 1f) * bgA * (1f - fgA)) / outA
    val b = (foreground.blue.coerceIn(0f, 1f) * fgA + background.blue.coerceIn(0f, 1f) * bgA * (1f - fgA)) / outA
    return Color(
        red = r.coerceIn(0f, 1f),
        green = g.coerceIn(0f, 1f),
        blue = b.coerceIn(0f, 1f),
        alpha = outA.coerceIn(0f, 1f),
    )
}

internal fun klickColorContrastForeground(
    color: Color,
    backdrop: Color,
    darkCandidate: Color,
    lightCandidate: Color,
): Color {
    val effective = compositeKlickColorOver(color, backdrop)
    return bestContrastForeground(
        background = effective,
        darkCandidate = darkCandidate,
        lightCandidate = lightCandidate,
    )
}

internal fun colorsMatchQuantized(
    first: Color,
    second: Color,
    includeAlpha: Boolean,
): Boolean {
    fun q(v: Float): Int = (v.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    val rgbMatches = q(first.red) == q(second.red) &&
        q(first.green) == q(second.green) &&
        q(first.blue) == q(second.blue)
    if (!rgbMatches) return false
    return !includeAlpha || q(first.alpha) == q(second.alpha)
}

internal fun syncKlickHsvFromColor(
    currentHsv: KlickHsvColor,
    incomingColor: Color,
    showAlpha: Boolean,
): KlickHsvColor {
    val resolved = resolveKlickColorWithAlpha(incomingColor, showAlpha)
    val converted = colorToHsv(resolved)
    val preserveHue = converted.saturation <= 0.001f || converted.value <= 0.001f
    return KlickHsvColor(
        hue = if (preserveHue) currentHsv.hue else converted.hue,
        saturation = converted.saturation,
        value = converted.value,
        alpha = resolved.alpha,
    ).clamped()
}

@Composable
fun KlickColorPicker(
    color: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    originalColor: Color? = null,
    showAlpha: Boolean = false,
    presets: List<Color> = KlickColorPickerDefaults.DefaultPresets,
    enabled: Boolean = true,
    shadowEnabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedColor = remember(color, showAlpha) {
        resolveKlickColorWithAlpha(color, showAlpha)
    }
    val resolvedOriginal = remember(originalColor, showAlpha) {
        originalColor?.let { resolveKlickColorWithAlpha(it, showAlpha) }
    }

    var hsvState by remember { mutableStateOf(colorToHsv(resolvedColor)) }
    var hexDraft by remember { mutableStateOf(formatKlickHexColor(resolvedColor, includeAlpha = showAlpha)) }
    var isHexFocused by remember { mutableStateOf(false) }
    var isHexError by remember { mutableStateOf(false) }

    LaunchedEffect(resolvedColor, showAlpha) {
        val hsvColor = resolveKlickColorWithAlpha(hsvState.toColor(), showAlpha)
        if (!colorsMatchQuantized(hsvColor, resolvedColor, includeAlpha = showAlpha)) {
            hsvState = syncKlickHsvFromColor(hsvState, resolvedColor, showAlpha)
        } else if (!showAlpha && hsvState.alpha < 1f) {
            hsvState = hsvState.copy(alpha = 1f)
        }
        val formatted = formatKlickHexColor(resolvedColor, includeAlpha = showAlpha)
        val parsedDraft = parseKlickHexColor(hexDraft, allowAlpha = showAlpha)
        val draftMatchesColor = parsedDraft != null && colorsMatchQuantized(parsedDraft, resolvedColor, includeAlpha = showAlpha)
        if (!isHexFocused || (!isHexError && !draftMatchesColor)) {
            hexDraft = formatted
            isHexError = false
        }
    }

    fun emitHsv(next: KlickHsvColor) {
        val clamped = next.clamped().let {
            if (showAlpha) it else it.copy(alpha = 1f)
        }
        hsvState = clamped
        val emitted = resolveKlickColorWithAlpha(clamped.toColor(), showAlpha)
        hexDraft = formatKlickHexColor(emitted, includeAlpha = showAlpha)
        isHexError = false
        onColorChange(emitted)
    }

    val darkCandidate = if (colors.isDark) colors.onInverseSurface else colors.onSurface
    val lightCandidate = if (colors.isDark) colors.onSurface else Color.White

    KlickSurface(
        modifier = modifier.fillMaxWidth(),
        shape = KlickTheme.shapes.medium,
        backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
        borderColor = if (enabled) colors.outline else colors.outlineDisabled,
        shadowEnabled = shadowEnabled && enabled,
        enabled = enabled,
        contentPadding = PaddingValues(spacing.gutterLg),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
        ) {
            KlickColorSvPanel(
                hsv = hsvState,
                onSvChange = { nextSaturation, nextValue ->
                    emitHsv(hsvState.copy(saturation = nextSaturation, value = nextValue))
                },
                enabled = enabled,
                shadowEnabled = shadowEnabled,
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                val hueLabel = stringResource(R.string.klick_color_hue)
                val hueState = stringResource(R.string.klick_color_hue_degrees, hsvState.hue.roundToInt())
                val hueStops = remember {
                    listOf(
                        Color(0xFFFF0000),
                        Color(0xFFFFFF00),
                        Color(0xFF00FF00),
                        Color(0xFF00FFFF),
                        Color(0xFF0000FF),
                        Color(0xFFFF00FF),
                        Color(0xFFFF0000),
                    )
                }
                KlickColorBarSlider(
                    value = hsvState.hue,
                    onValueChange = { nextHue ->
                        emitHsv(hsvState.copy(hue = nextHue))
                    },
                    valueRange = 0f..360f,
                    stepAmount = 6f,
                    bigStepAmount = 30f,
                    trackBrush = Brush.horizontalGradient(hueStops),
                    thumbColor = hsvToColor(hsvState.hue, 1f, 1f),
                    showCheckerboard = false,
                    enabled = enabled,
                    shadowEnabled = shadowEnabled,
                    contentDescriptionText = hueLabel,
                    stateDescriptionText = hueState,
                )

                KlickShadowSafeAnimatedVisibility(
                    visible = showAlpha,
                    enter = fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) +
                        expandVertically(animationSpec = KlickMotion.surfaceEnterSpec()),
                    exit = shrinkVertically(animationSpec = KlickMotion.surfaceExitSpec()) +
                        fadeOut(animationSpec = KlickMotion.surfaceExitSpec()),
                ) {
                    val alphaLabel = stringResource(R.string.klick_color_alpha)
                    val alphaState = stringResource(
                        R.string.klick_slider_percent,
                        (hsvState.alpha * 100f).roundToInt().coerceIn(0, 100),
                    )
                    val opaqueRgb = hsvToColor(hsvState.hue, hsvState.saturation, hsvState.value, 1f)
                    KlickColorBarSlider(
                        value = hsvState.alpha,
                        onValueChange = { nextAlpha ->
                            emitHsv(hsvState.copy(alpha = nextAlpha))
                        },
                        valueRange = 0f..1f,
                        stepAmount = 0.05f,
                        bigStepAmount = 0.15f,
                        trackBrush = Brush.horizontalGradient(
                            listOf(opaqueRgb.copy(alpha = 0f), opaqueRgb),
                        ),
                        thumbColor = compositeKlickColorOver(resolvedColor, colors.surface),
                        showCheckerboard = true,
                        enabled = enabled,
                        shadowEnabled = shadowEnabled,
                        contentDescriptionText = alphaLabel,
                        stateDescriptionText = alphaState,
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KlickColorPreviewSwatch(
                        currentColor = resolvedColor,
                        originalColor = resolvedOriginal,
                        showAlpha = showAlpha,
                        darkCandidate = darkCandidate,
                        lightCandidate = lightCandidate,
                        enabled = enabled,
                        shadowEnabled = shadowEnabled,
                        onResetToOriginal = {
                            if (resolvedOriginal != null) {
                                hsvState = syncKlickHsvFromColor(hsvState, resolvedOriginal, showAlpha)
                                hexDraft = formatKlickHexColor(resolvedOriginal, includeAlpha = showAlpha)
                                isHexError = false
                                onColorChange(resolvedOriginal)
                            }
                        },
                    )

                    val hexLabel = stringResource(R.string.klick_color_hex_label)
                    KlickTextField(
                        value = hexDraft,
                        onValueChange = { rawInput ->
                            val sanitized = sanitizeKlickHexInput(rawInput, allowAlpha = showAlpha)
                            hexDraft = sanitized
                            val parsed = parseKlickHexColor(sanitized, allowAlpha = showAlpha)
                            if (parsed != null) {
                                val normalized = resolveKlickColorWithAlpha(parsed, showAlpha)
                                isHexError = false
                                hsvState = syncKlickHsvFromColor(hsvState, normalized, showAlpha)
                                onColorChange(normalized)
                            } else {
                                isHexError = true
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { focusState ->
                                val focused = focusState.isFocused
                                if (isHexFocused && !focused && isHexError) {
                                    hexDraft = formatKlickHexColor(resolvedColor, includeAlpha = showAlpha)
                                    isHexError = false
                                }
                                isHexFocused = focused
                            }
                            .semantics { contentDescription = hexLabel },
                        placeholder = if (showAlpha) "#AARRGGBB" else "#RRGGBB",
                        isError = isHexError,
                        enabled = enabled,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Done,
                        ),
                    )
                }

                if (isHexError) {
                    KlickText(
                        text = stringResource(
                            if (showAlpha) R.string.klick_color_hex_alpha_invalid else R.string.klick_color_hex_invalid,
                        ),
                        style = KlickTextStyle.LabelSmall,
                        color = colors.error,
                    )
                }
            }

            if (presets.isNotEmpty()) {
                KlickColorPresetGrid(
                    presets = presets,
                    selectedColor = resolvedColor,
                    showAlpha = showAlpha,
                    darkCandidate = darkCandidate,
                    lightCandidate = lightCandidate,
                    enabled = enabled,
                    shadowEnabled = shadowEnabled,
                    onSelectPreset = { presetColor ->
                        val resolvedPreset = resolveKlickColorWithAlpha(presetColor, showAlpha)
                        hsvState = syncKlickHsvFromColor(hsvState, resolvedPreset, showAlpha)
                        hexDraft = formatKlickHexColor(resolvedPreset, includeAlpha = showAlpha)
                        isHexError = false
                        onColorChange(resolvedPreset)
                    },
                )
            }
        }
    }
}

@Composable
private fun KlickColorSvPanel(
    hsv: KlickHsvColor,
    onSvChange: (saturation: Float, value: Float) -> Unit,
    enabled: Boolean,
    shadowEnabled: Boolean,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    var isDragging by remember { mutableStateOf(false) }

    val reticleRadius by animateDpAsState(
        targetValue = if (isDragging) 11.dp else 9.dp,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickSvReticleRadius",
    )

    val panelDesc = stringResource(R.string.klick_color_sv_panel)
    val panelState = stringResource(
        R.string.klick_color_sv_state,
        (hsv.saturation * 100f).roundToInt().coerceIn(0, 100),
        (hsv.value * 100f).roundToInt().coerceIn(0, 100),
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .focusable(enabled = enabled, interactionSource = interactionSource)
            .onKeyEvent { event ->
                if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val delta = when (event.key) {
                    Key.DirectionLeft -> -0.05f to 0f
                    Key.DirectionRight -> 0.05f to 0f
                    Key.DirectionUp -> 0f to 0.05f
                    Key.DirectionDown -> 0f to -0.05f
                    Key.PageUp -> 0f to 0.15f
                    Key.PageDown -> 0f to -0.15f
                    Key.MoveHome -> -1f to 0f
                    Key.MoveEnd -> 1f to 0f
                    else -> null
                } ?: return@onKeyEvent false
                onSvChange(
                    (hsv.saturation + delta.first).coerceIn(0f, 1f),
                    (hsv.value + delta.second).coerceIn(0f, 1f),
                )
                true
            }
            .semantics {
                if (!enabled) disabled()
                contentDescription = panelDesc
                stateDescription = panelState
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val shadowPx = if (shadowEnabled) elevation.shadowOffset.toPx() else 0f
                    val panelWidth = (size.width - shadowPx).coerceAtLeast(1f)
                    val panelHeight = (size.height - shadowPx).coerceAtLeast(1f)
                    fun updateAt(change: PointerInputChange) {
                        val s = (change.position.x / panelWidth).coerceIn(0f, 1f)
                        val v = (1f - change.position.y / panelHeight).coerceIn(0f, 1f)
                        onSvChange(s, v)
                    }

                    isDragging = true
                    down.consume()
                    updateAt(down)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) break
                        change.consume()
                        updateAt(change)
                    }
                    isDragging = false
                }
            },
    ) {
        val borderPx = elevation.borderWidth.toPx()
        val shadowPx = if (enabled && shadowEnabled) elevation.shadowOffset.toPx() else 0f
        val panelWidth = (size.width - shadowPx).coerceAtLeast(1f)
        val panelHeight = (size.height - shadowPx).coerceAtLeast(1f)
        val cornerPx = 10.dp.toPx()

        if (shadowPx > 0.01f) {
            drawRoundRect(
                color = colors.shadow,
                topLeft = Offset(shadowPx, shadowPx),
                size = Size(panelWidth, panelHeight),
                cornerRadius = CornerRadius(cornerPx, cornerPx),
            )
        }

        val clipShape = Path().apply {
            addRoundRect(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = panelWidth,
                    bottom = panelHeight,
                    radiusX = cornerPx,
                    radiusY = cornerPx,
                ),
            )
        }
        val pureHue = hsvToColor(hsv.hue, 1f, 1f)
        clipPath(clipShape) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.White, pureHue),
                    startX = 0f,
                    endX = panelWidth,
                ),
                topLeft = Offset.Zero,
                size = Size(panelWidth, panelHeight),
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black),
                    startY = 0f,
                    endY = panelHeight,
                ),
                topLeft = Offset.Zero,
                size = Size(panelWidth, panelHeight),
            )
            if (!enabled) {
                drawRect(
                    color = colors.disabledContainer.copy(alpha = 0.45f),
                    topLeft = Offset.Zero,
                    size = Size(panelWidth, panelHeight),
                )
            }
        }

        val borderColor = when {
            !enabled -> colors.outlineDisabled
            isFocused -> colors.outlineFocus
            else -> colors.outline
        }
        drawRoundRect(
            color = borderColor,
            topLeft = Offset.Zero,
            size = Size(panelWidth, panelHeight),
            cornerRadius = CornerRadius(cornerPx, cornerPx),
            style = Stroke(width = if (enabled && isFocused) maxOf(borderPx, 2.5.dp.toPx()) else borderPx),
        )

        val cx = (hsv.saturation * panelWidth).coerceIn(0f, panelWidth)
        val cy = ((1f - hsv.value) * panelHeight).coerceIn(0f, panelHeight)
        val center = Offset(cx, cy)
        val radiusPx = reticleRadius.toPx()
        val armOffset = radiusPx + 3.dp.toPx()
        val armEnd = armOffset + 3.dp.toPx()
        val reticleFill = hsvToColor(hsv.hue, hsv.saturation, hsv.value)
        val outerRingColor = when {
            !enabled -> colors.outlineDisabled
            isFocused -> colors.outlineFocus
            else -> colors.outlineStrong
        }

        if (enabled && shadowPx > 0.01f) {
            drawCircle(
                color = colors.shadow,
                radius = radiusPx,
                center = Offset(cx + shadowPx * 0.7f, cy + shadowPx * 0.7f),
            )
        }
        drawCircle(
            color = reticleFill,
            radius = radiusPx,
            center = center,
        )
        drawCircle(
            color = Color.White,
            radius = (radiusPx - 2.dp.toPx()).coerceAtLeast(2.dp.toPx()),
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )
        drawCircle(
            color = outerRingColor,
            radius = radiusPx,
            center = center,
            style = Stroke(width = if (enabled && isFocused) 2.5.dp.toPx() else borderPx),
        )

        val tickStroke = 1.5.dp.toPx()
        drawLine(outerRingColor, Offset(cx - armEnd, cy), Offset(cx - armOffset, cy), strokeWidth = tickStroke)
        drawLine(outerRingColor, Offset(cx + armOffset, cy), Offset(cx + armEnd, cy), strokeWidth = tickStroke)
        drawLine(outerRingColor, Offset(cx, cy - armEnd), Offset(cx, cy - armOffset), strokeWidth = tickStroke)
        drawLine(outerRingColor, Offset(cx, cy + armOffset), Offset(cx, cy + armEnd), strokeWidth = tickStroke)
    }
}

@Composable
private fun KlickColorBarSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    stepAmount: Float,
    bigStepAmount: Float,
    trackBrush: Brush,
    thumbColor: Color,
    showCheckerboard: Boolean,
    enabled: Boolean,
    shadowEnabled: Boolean,
    contentDescriptionText: String,
    stateDescriptionText: String,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val clampedValue = value.coerceIn(valueRange.start, valueRange.endInclusive)
    val fraction = ((clampedValue - valueRange.start) / span).coerceIn(0f, 1f)

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    var isDragging by remember { mutableStateOf(false) }

    val thumbBorderColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.outlineDisabled
            isFocused -> colors.outlineFocus
            else -> colors.outline
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickColorBarThumbBorder",
    )

    val checkerLight = if (colors.isDark) Color(0xFF343842) else Color.White
    val checkerDark = if (colors.isDark) Color(0xFF23262E) else Color(0xFFDADCE2)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .focusable(enabled = enabled, interactionSource = interactionSource)
            .onKeyEvent { event ->
                if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val target = when (event.key) {
                    Key.DirectionLeft, Key.DirectionDown -> (clampedValue - stepAmount).coerceIn(valueRange.start, valueRange.endInclusive)
                    Key.DirectionRight, Key.DirectionUp -> (clampedValue + stepAmount).coerceIn(valueRange.start, valueRange.endInclusive)
                    Key.PageDown -> (clampedValue - bigStepAmount).coerceIn(valueRange.start, valueRange.endInclusive)
                    Key.PageUp -> (clampedValue + bigStepAmount).coerceIn(valueRange.start, valueRange.endInclusive)
                    Key.MoveHome -> valueRange.start
                    Key.MoveEnd -> valueRange.endInclusive
                    else -> null
                } ?: return@onKeyEvent false
                onValueChange(target)
                true
            }
            .semantics {
                if (!enabled) disabled()
                contentDescription = contentDescriptionText
                stateDescription = stateDescriptionText
                progressBarRangeInfo = ProgressBarRangeInfo(clampedValue, valueRange)
                if (enabled) {
                    setProgress { target ->
                        onValueChange(target.coerceIn(valueRange.start, valueRange.endInclusive))
                        true
                    }
                }
            }
            .pointerInput(enabled, valueRange) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val thumbHalf = 11.dp.toPx()
                    val usableWidth = (size.width - thumbHalf * 2f).coerceAtLeast(1f)
                    fun updateAt(change: PointerInputChange) {
                        val rawFraction = ((change.position.x - thumbHalf) / usableWidth).coerceIn(0f, 1f)
                        onValueChange((valueRange.start + rawFraction * span).coerceIn(valueRange.start, valueRange.endInclusive))
                    }

                    isDragging = true
                    down.consume()
                    updateAt(down)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) break
                        change.consume()
                        updateAt(change)
                    }
                    isDragging = false
                }
            },
    ) {
        val borderPx = elevation.borderWidth.toPx()
        val shadowPx = if (enabled && shadowEnabled) elevation.shadowOffset.toPx() else 0f
        val thumbSizePx = 22.dp.toPx()
        val thumbRadiusPx = 6.dp.toPx()
        val trackHeightPx = 14.dp.toPx()
        val trackRadiusPx = trackHeightPx / 2f
        val halfThumb = thumbSizePx / 2f
        val trackLeft = halfThumb
        val trackWidth = (size.width - thumbSizePx).coerceAtLeast(1f)
        val trackTop = (size.height - trackHeightPx) / 2f

        if (shadowPx > 0.01f) {
            drawRoundRect(
                color = colors.shadow,
                topLeft = Offset(trackLeft + shadowPx, trackTop + shadowPx),
                size = Size(trackWidth, trackHeightPx),
                cornerRadius = CornerRadius(trackRadiusPx, trackRadiusPx),
            )
        }

        val trackClip = Path().apply {
            addRoundRect(
                RoundRect(
                    left = trackLeft,
                    top = trackTop,
                    right = trackLeft + trackWidth,
                    bottom = trackTop + trackHeightPx,
                    radiusX = trackRadiusPx,
                    radiusY = trackRadiusPx,
                ),
            )
        }
        clipPath(trackClip) {
            if (showCheckerboard) {
                drawCheckerboard(
                    left = trackLeft,
                    top = trackTop,
                    width = trackWidth,
                    height = trackHeightPx,
                    cellSizePx = 5.dp.toPx(),
                    lightColor = checkerLight,
                    darkColor = checkerDark,
                )
            }
            drawRect(
                brush = trackBrush,
                topLeft = Offset(trackLeft, trackTop),
                size = Size(trackWidth, trackHeightPx),
            )
            if (!enabled) {
                drawRect(
                    color = colors.disabledContainer.copy(alpha = 0.5f),
                    topLeft = Offset(trackLeft, trackTop),
                    size = Size(trackWidth, trackHeightPx),
                )
            }
        }

        drawRoundRect(
            color = if (enabled) colors.outline else colors.outlineDisabled,
            topLeft = Offset(trackLeft, trackTop),
            size = Size(trackWidth, trackHeightPx),
            cornerRadius = CornerRadius(trackRadiusPx, trackRadiusPx),
            style = Stroke(width = borderPx),
        )

        val activeX = trackLeft + trackWidth * fraction
        val thumbShiftPx = if (enabled && isDragging) shadowPx else 0f
        val thumbShadowPx = if (enabled && shadowEnabled && !isDragging) shadowPx else 0f
        val thumbLeft = activeX - halfThumb + thumbShiftPx
        val thumbTop = (size.height - thumbSizePx) / 2f + thumbShiftPx

        if (thumbShadowPx > 0.01f) {
            drawRoundRect(
                color = colors.shadow,
                topLeft = Offset(thumbLeft + thumbShadowPx, thumbTop + thumbShadowPx),
                size = Size(thumbSizePx, thumbSizePx),
                cornerRadius = CornerRadius(thumbRadiusPx, thumbRadiusPx),
            )
        }

        drawRoundRect(
            color = if (enabled) thumbColor else colors.disabledContainer,
            topLeft = Offset(thumbLeft, thumbTop),
            size = Size(thumbSizePx, thumbSizePx),
            cornerRadius = CornerRadius(thumbRadiusPx, thumbRadiusPx),
        )

        drawRoundRect(
            color = thumbBorderColor,
            topLeft = Offset(thumbLeft, thumbTop),
            size = Size(thumbSizePx, thumbSizePx),
            cornerRadius = CornerRadius(thumbRadiusPx, thumbRadiusPx),
            style = Stroke(width = if (enabled && isFocused) maxOf(borderPx, 2.5.dp.toPx()) else borderPx),
        )
    }
}

@Composable
private fun KlickColorPreviewSwatch(
    currentColor: Color,
    originalColor: Color?,
    showAlpha: Boolean,
    darkCandidate: Color,
    lightCandidate: Color,
    enabled: Boolean,
    shadowEnabled: Boolean,
    onResetToOriginal: () -> Unit,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val shape = KlickTheme.shapes.medium
    val borderColor = if (enabled) colors.outline else colors.outlineDisabled
    val currentText = if (originalColor != null) {
        stringResource(R.string.klick_color_current)
    } else {
        stringResource(R.string.klick_color_preview_sample)
    }
    val originalText = stringResource(R.string.klick_color_original)
    val resetDesc = stringResource(R.string.klick_color_reset_to_original)
    val currentHex = formatKlickHexColor(currentColor, includeAlpha = showAlpha)
    val currentDesc = "${stringResource(R.string.klick_color_current)}: $currentHex"

    val checkerLight = if (colors.isDark) Color(0xFF343842) else Color.White
    val checkerDark = if (colors.isDark) Color(0xFF23262E) else Color(0xFFDADCE2)

    val currentFg = klickColorContrastForeground(
        color = currentColor,
        backdrop = colors.surface,
        darkCandidate = darkCandidate,
        lightCandidate = lightCandidate,
    )

    val swatchWidth = if (originalColor != null) 108.dp else 60.dp

    Box(
        modifier = Modifier
            .width(swatchWidth)
            .height(48.dp)
            .drawBehind {
                if (enabled && shadowEnabled) {
                    val shadowPx = elevation.shadowOffset.toPx()
                    if (shadowPx > 0.01f) {
                        val cornerPx = 14.dp.toPx()
                        drawRoundRect(
                            color = colors.shadow,
                            topLeft = Offset(shadowPx, shadowPx),
                            size = size,
                            cornerRadius = CornerRadius(cornerPx, cornerPx),
                        )
                    }
                }
            }
            .clip(shape)
            .drawBehind {
                drawCheckerboard(
                    left = 0f,
                    top = 0f,
                    width = size.width,
                    height = size.height,
                    cellSizePx = 6.dp.toPx(),
                    lightColor = checkerLight,
                    darkColor = checkerDark,
                )
            }
            .border(width = elevation.borderWidth, color = borderColor, shape = shape),
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            if (originalColor != null) {
                val originalFg = klickColorContrastForeground(
                    color = originalColor,
                    backdrop = colors.surface,
                    darkCandidate = darkCandidate,
                    lightCandidate = lightCandidate,
                )
                val canReset = enabled && !colorsMatchQuantized(originalColor, currentColor, includeAlpha = showAlpha)
                val resetInteraction = remember { MutableInteractionSource() }
                val resetFocused by resetInteraction.collectIsFocusedAsState()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(originalColor)
                        .then(
                            if (resetFocused && canReset) {
                                Modifier.border(2.dp, colors.outlineFocus)
                            } else {
                                Modifier
                            },
                        )
                        .clickable(
                            interactionSource = resetInteraction,
                            indication = null,
                            enabled = canReset,
                            role = Role.Button,
                            onClickLabel = resetDesc,
                            onClick = onResetToOriginal,
                        )
                        .semantics { contentDescription = resetDesc },
                    contentAlignment = Alignment.Center,
                ) {
                    KlickText(
                        text = originalText,
                        style = KlickTextStyle.LabelSmall,
                        color = originalFg,
                        maxLines = 1,
                    )
                }

                Box(
                    modifier = Modifier
                        .width(elevation.borderWidth)
                        .fillMaxHeight()
                        .background(borderColor),
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(currentColor)
                    .semantics { contentDescription = currentDesc },
                contentAlignment = Alignment.Center,
            ) {
                KlickText(
                    text = currentText,
                    style = if (originalColor != null) KlickTextStyle.LabelSmall else KlickTextStyle.TitleMedium,
                    color = currentFg,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun KlickColorPresetGrid(
    presets: List<Color>,
    selectedColor: Color,
    showAlpha: Boolean,
    darkCandidate: Color,
    lightCandidate: Color,
    enabled: Boolean,
    shadowEnabled: Boolean,
    onSelectPreset: (Color) -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val presetsLabel = stringResource(R.string.klick_color_presets)
    val rows = remember(presets) { presets.chunked(6) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = presetsLabel },
        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
    ) {
        rows.forEach { rowPresets ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                rowPresets.forEach { preset ->
                    val resolvedPreset = resolveKlickColorWithAlpha(preset, showAlpha)
                    val isSelected = colorsMatchQuantized(resolvedPreset, selectedColor, includeAlpha = showAlpha)
                    val checkColor = klickColorContrastForeground(
                        color = resolvedPreset,
                        backdrop = colors.surface,
                        darkCandidate = darkCandidate,
                        lightCandidate = lightCandidate,
                    )
                    val presetHex = formatKlickHexColor(resolvedPreset, includeAlpha = showAlpha)
                    val desc = stringResource(R.string.klick_color_preset_desc, presetHex)

                    KlickSurface(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .semantics {
                                contentDescription = desc
                                selected = isSelected
                            },
                        shape = KlickTheme.shapes.small,
                        backgroundColor = resolvedPreset,
                        contentColor = checkColor,
                        borderColor = if (isSelected) colors.outlineStrong else colors.borderColorFor(resolvedPreset),
                        borderWidth = if (isSelected) maxOf(elevation.borderWidth, 2.5.dp) else elevation.borderWidth,
                        shadowEnabled = shadowEnabled && enabled,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onSelectPreset(resolvedPreset) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected) {
                            KlickIcon(
                                imageVector = KlickIcons.Check,
                                contentDescription = null,
                                tint = checkColor,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
                repeat(6 - rowPresets.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private fun DrawScope.drawCheckerboard(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    cellSizePx: Float,
    lightColor: Color,
    darkColor: Color,
) {
    drawRect(
        color = lightColor,
        topLeft = Offset(left, top),
        size = Size(width, height),
    )
    if (cellSizePx <= 0.5f) return
    val cols = ceil(width / cellSizePx).toInt()
    val rows = ceil(height / cellSizePx).toInt()
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            if ((r + c) % 2 == 1) {
                val cellLeft = left + c * cellSizePx
                val cellTop = top + r * cellSizePx
                val cellW = (left + width - cellLeft).coerceAtMost(cellSizePx)
                val cellH = (top + height - cellTop).coerceAtMost(cellSizePx)
                if (cellW > 0f && cellH > 0f) {
                    drawRect(
                        color = darkColor,
                        topLeft = Offset(cellLeft, cellTop),
                        size = Size(cellW, cellH),
                    )
                }
            }
        }
    }
}

@Composable
fun KlickColorPickerDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: (Color) -> Unit,
    modifier: Modifier = Modifier,
    initialColor: Color = KlickColorPickerDefaults.DefaultColor,
    originalColor: Color? = initialColor,
    title: String? = null,
    showAlpha: Boolean = false,
    presets: List<Color> = KlickColorPickerDefaults.DefaultPresets,
    accent: KlickAccent = KlickAccent.Primary,
    confirmText: String? = null,
    dismissText: String? = null,
    dismissOnClickOutside: Boolean = true,
) {
    var draftColor by remember {
        mutableStateOf(resolveKlickColorWithAlpha(initialColor, showAlpha))
    }

    LaunchedEffect(visible, initialColor, showAlpha) {
        if (visible) {
            draftColor = resolveKlickColorWithAlpha(initialColor, showAlpha)
        }
    }

    val resolvedTitle = title ?: stringResource(R.string.klick_select_color)
    val resolvedConfirm = confirmText ?: stringResource(R.string.klick_confirm)
    val resolvedDismiss = dismissText ?: stringResource(R.string.klick_cancel)

    KlickModalDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = resolvedTitle,
        modifier = modifier,
        dismissOnClickOutside = dismissOnClickOutside,
        maxWidth = 380.dp,
        maxHeight = 640.dp,
        actions = KlickDialogActions(
            confirmText = resolvedConfirm,
            dismissText = resolvedDismiss,
            confirmAccent = accent,
            onConfirm = {
                onConfirm(resolveKlickColorWithAlpha(draftColor, showAlpha))
                onDismissRequest()
            },
        ),
    ) {
        KlickColorPicker(
            color = draftColor,
            onColorChange = { draftColor = it },
            originalColor = originalColor,
            showAlpha = showAlpha,
            presets = presets,
            shadowEnabled = false,
        )
    }
}

@Preview(name = "KlickColorPicker Light", showBackground = true)
@Composable
private fun KlickColorPickerLightPreview() {
    KlickColorPickerPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickColorPicker Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickColorPickerDarkPreview() {
    KlickColorPickerPreviewContent(darkTheme = true)
}

@Composable
private fun KlickColorPickerPreviewContent(darkTheme: Boolean) {
    var picked by remember { mutableStateOf(Color(0xFF3A86FF)) }
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickColorPicker(
                color = picked,
                onColorChange = { picked = it },
                originalColor = Color(0xFFFFE14D),
                showAlpha = true,
            )
        }
    }
}
