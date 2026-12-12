package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

enum class KlickTriStateMark {
    Dash,
    Cross,
}

enum class KlickTriStateFilterState {
    Unselected,
    Include,
    Exclude,
    ;

    fun toToggleableState(): ToggleableState = when (this) {
        Unselected -> ToggleableState.Off
        Include -> ToggleableState.On
        Exclude -> ToggleableState.Indeterminate
    }

    fun next(): KlickTriStateFilterState = when (this) {
        Unselected -> Include
        Include -> Exclude
        Exclude -> Unselected
    }
}

fun ToggleableState.nextTriState(includeIndeterminate: Boolean = true): ToggleableState = when (this) {
    ToggleableState.Off -> ToggleableState.On
    ToggleableState.On -> if (includeIndeterminate) ToggleableState.Indeterminate else ToggleableState.Off
    ToggleableState.Indeterminate -> ToggleableState.Off
}

fun ToggleableState.toFilterState(): KlickTriStateFilterState = when (this) {
    ToggleableState.Off -> KlickTriStateFilterState.Unselected
    ToggleableState.On -> KlickTriStateFilterState.Include
    ToggleableState.Indeterminate -> KlickTriStateFilterState.Exclude
}

@Composable
fun KlickCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedAccent: KlickAccent = KlickAccent.Primary,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()
    val accentColor = checkedAccent.resolve(colors)

    KlickCheckboxBox(
        state = if (checked) ToggleableState.On else ToggleableState.Off,
        enabled = enabled,
        isFocused = isFocused,
        checkedColor = accentColor,
        indeterminateColor = accentColor,
        uncheckedColor = colors.surface,
        checkmarkColor = null,
        borderColor = null,
        indeterminateMark = KlickTriStateMark.Dash,
        modifier = modifier,
        interactionModifier = Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Checkbox,
            interactionSource = resolvedInteraction,
            indication = null,
            onValueChange = onCheckedChange,
        ),
    )
}

@Composable
fun KlickCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    checkedAccent: KlickAccent = KlickAccent.Primary,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()
    val accentColor = checkedAccent.resolve(colors)

    KlickLabeledCheckboxRow(
        label = label,
        subtitle = subtitle,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Checkbox,
            interactionSource = resolvedInteraction,
            indication = null,
            onValueChange = onCheckedChange,
        ),
    ) {
        KlickCheckboxBox(
            state = if (checked) ToggleableState.On else ToggleableState.Off,
            enabled = enabled,
            isFocused = isFocused,
            checkedColor = accentColor,
            indeterminateColor = accentColor,
            uncheckedColor = colors.surface,
            checkmarkColor = null,
            borderColor = null,
            indeterminateMark = KlickTriStateMark.Dash,
        )
    }
}

@Composable
fun KlickTriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedAccent: KlickAccent = KlickAccent.Primary,
    indeterminateAccent: KlickAccent = checkedAccent,
    indeterminateMark: KlickTriStateMark = KlickTriStateMark.Dash,
    checkedColor: Color = checkedAccent.resolve(KlickTheme.colors),
    indeterminateColor: Color = indeterminateAccent.resolve(KlickTheme.colors),
    uncheckedColor: Color = KlickTheme.colors.surface,
    checkmarkColor: Color? = null,
    borderColor: Color? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()
    val interactionModifier = if (onClick != null) {
        Modifier.triStateToggleable(
            state = state,
            enabled = enabled,
            role = Role.Checkbox,
            interactionSource = resolvedInteraction,
            indication = null,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    KlickCheckboxBox(
        state = state,
        enabled = enabled,
        isFocused = isFocused && onClick != null,
        checkedColor = checkedColor,
        indeterminateColor = indeterminateColor,
        uncheckedColor = uncheckedColor,
        checkmarkColor = checkmarkColor,
        borderColor = borderColor,
        indeterminateMark = indeterminateMark,
        modifier = modifier,
        interactionModifier = interactionModifier,
    )
}

@Composable
fun KlickTriStateCheckbox(
    state: ToggleableState,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    checkedAccent: KlickAccent = KlickAccent.Primary,
    indeterminateAccent: KlickAccent = checkedAccent,
    indeterminateMark: KlickTriStateMark = KlickTriStateMark.Dash,
    checkedColor: Color = checkedAccent.resolve(KlickTheme.colors),
    indeterminateColor: Color = indeterminateAccent.resolve(KlickTheme.colors),
    uncheckedColor: Color = KlickTheme.colors.surface,
    checkmarkColor: Color? = null,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(vertical = 4.dp),
    interactionSource: MutableInteractionSource? = null,
) {
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()

    KlickLabeledCheckboxRow(
        label = label,
        subtitle = subtitle,
        enabled = enabled,
        contentPadding = contentPadding,
        modifier = modifier.triStateToggleable(
            state = state,
            enabled = enabled,
            role = Role.Checkbox,
            interactionSource = resolvedInteraction,
            indication = null,
            onClick = onClick,
        ),
    ) {
        KlickCheckboxBox(
            state = state,
            enabled = enabled,
            isFocused = isFocused,
            checkedColor = checkedColor,
            indeterminateColor = indeterminateColor,
            uncheckedColor = uncheckedColor,
            checkmarkColor = checkmarkColor,
            borderColor = borderColor,
            indeterminateMark = indeterminateMark,
        )
    }
}

@Composable
private fun KlickLabeledCheckboxRow(
    label: String,
    subtitle: String?,
    enabled: Boolean,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    checkbox: @Composable () -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing

    Row(
        modifier = modifier.padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        checkbox()
        Spacer(modifier = Modifier.width(spacing.gutterMd))
        Column(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            KlickText(
                text = label,
                style = KlickTextStyle.BodyMedium,
                color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
            )
            if (!subtitle.isNullOrBlank()) {
                KlickText(
                    text = subtitle,
                    style = KlickTextStyle.LabelSmall,
                    color = if (enabled) colors.onSurfaceMuted else colors.onSurfaceDisabled,
                )
            }
        }
    }
}

@Composable
private fun KlickCheckboxBox(
    state: ToggleableState,
    enabled: Boolean,
    isFocused: Boolean,
    checkedColor: Color,
    indeterminateColor: Color,
    uncheckedColor: Color,
    checkmarkColor: Color?,
    borderColor: Color?,
    indeterminateMark: KlickTriStateMark,
    modifier: Modifier = Modifier,
    interactionModifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val boxShape = RoundedCornerShape(6.dp)

    val activeFillColor = when (state) {
        ToggleableState.On -> checkedColor
        ToggleableState.Indeterminate -> indeterminateColor
        ToggleableState.Off -> uncheckedColor
    }
    val fillColor by animateColorAsState(
        targetValue = if (enabled) activeFillColor else colors.disabledContainer,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickCheckboxFill",
    )
    val checkProgress by animateFloatAsState(
        targetValue = if (state == ToggleableState.On) 1f else 0f,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickCheckboxTick",
    )
    val indeterminateProgress by animateFloatAsState(
        targetValue = if (state == ToggleableState.Indeterminate) 1f else 0f,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickCheckboxIndeterminate",
    )
    val targetBorderColor = when {
        !enabled -> colors.outlineDisabled
        isFocused -> colors.outlineFocus
        borderColor != null -> borderColor
        state == ToggleableState.Off -> colors.outline
        else -> colors.borderColorFor(activeFillColor)
    }
    val resolvedBorderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickCheckboxBorder",
    )
    val resolvedBorderWidth = if (enabled && isFocused) maxOf(elevation.borderWidth, 2.dp) else elevation.borderWidth
    val glyphColor = when {
        !enabled -> colors.onSurfaceDisabled
        checkmarkColor != null -> checkmarkColor
        else -> colors.contentColorFor(activeFillColor)
    }
    val shadowOffset = if (enabled) elevation.shadowOffset else 0.dp
    val strokePath = remember { Path() }

    Box(
        modifier = modifier
            .size(22.dp)
            .drawBehind {
                val shadowPx = shadowOffset.toPx()
                if (shadowPx > 0.01f) {
                    val outline = boxShape.createOutline(size, layoutDirection, this)
                    translate(left = shadowPx, top = shadowPx) {
                        drawOutline(outline = outline, color = colors.shadow)
                    }
                }
            }
            .background(color = fillColor, shape = boxShape)
            .border(width = resolvedBorderWidth, color = resolvedBorderColor, shape = boxShape)
            .clip(boxShape)
            .then(interactionModifier),
        contentAlignment = Alignment.Center,
    ) {
        if (checkProgress > 0.01f || indeterminateProgress > 0.01f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val strokePx = 2.2.dp.toPx()

                if (checkProgress > 0.01f) {
                    val p1 = Offset(w * 0.25f, h * 0.52f)
                    val p2 = Offset(w * 0.44f, h * 0.70f)
                    val p3 = Offset(w * 0.76f, h * 0.32f)

                    val firstProgress = (checkProgress / 0.45f).coerceIn(0f, 1f)
                    val firstEnd = Offset(
                        x = p1.x + (p2.x - p1.x) * firstProgress,
                        y = p1.y + (p2.y - p1.y) * firstProgress,
                    )
                    strokePath.reset()
                    strokePath.moveTo(p1.x, p1.y)
                    strokePath.lineTo(firstEnd.x, firstEnd.y)
                    if (checkProgress > 0.45f) {
                        val secondProgress = ((checkProgress - 0.45f) / 0.55f).coerceIn(0f, 1f)
                        strokePath.lineTo(
                            p2.x + (p3.x - p2.x) * secondProgress,
                            p2.y + (p3.y - p2.y) * secondProgress,
                        )
                    }
                    drawPath(
                        path = strokePath,
                        color = glyphColor,
                        style = Stroke(
                            width = strokePx,
                            cap = StrokeCap.Square,
                            join = StrokeJoin.Miter,
                        ),
                    )
                }

                if (indeterminateProgress > 0.01f) {
                    when (indeterminateMark) {
                        KlickTriStateMark.Dash -> {
                            val halfSpan = w * 0.24f * indeterminateProgress
                            val centerY = h * 0.5f
                            drawLine(
                                color = glyphColor,
                                start = Offset(w * 0.5f - halfSpan, centerY),
                                end = Offset(w * 0.5f + halfSpan, centerY),
                                strokeWidth = strokePx,
                                cap = StrokeCap.Square,
                            )
                        }

                        KlickTriStateMark.Cross -> {
                            val tl = Offset(w * 0.29f, h * 0.29f)
                            val br = Offset(w * 0.71f, h * 0.71f)
                            val tr = Offset(w * 0.71f, h * 0.29f)
                            val bl = Offset(w * 0.29f, h * 0.71f)

                            val firstLeg = (indeterminateProgress / 0.5f).coerceIn(0f, 1f)
                            drawLine(
                                color = glyphColor,
                                start = tl,
                                end = Offset(
                                    x = tl.x + (br.x - tl.x) * firstLeg,
                                    y = tl.y + (br.y - tl.y) * firstLeg,
                                ),
                                strokeWidth = strokePx,
                                cap = StrokeCap.Square,
                            )
                            if (indeterminateProgress > 0.5f) {
                                val secondLeg = ((indeterminateProgress - 0.5f) / 0.5f).coerceIn(0f, 1f)
                                drawLine(
                                    color = glyphColor,
                                    start = tr,
                                    end = Offset(
                                        x = tr.x + (bl.x - tr.x) * secondLeg,
                                        y = tr.y + (bl.y - tr.y) * secondLeg,
                                    ),
                                    strokeWidth = strokePx,
                                    cap = StrokeCap.Square,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "KlickCheckbox Light", showBackground = true)
@Composable
private fun KlickCheckboxLightPreview() {
    KlickCheckboxPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickCheckbox Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickCheckboxDarkPreview() {
    KlickCheckboxPreviewContent(darkTheme = true)
}

@Composable
private fun KlickCheckboxPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                KlickCheckbox(checked = false, onCheckedChange = {})
                KlickCheckbox(checked = true, onCheckedChange = {})
                KlickCheckbox(checked = true, onCheckedChange = {}, checkedAccent = KlickAccent.Mint)
                KlickCheckbox(checked = true, onCheckedChange = {}, enabled = false)
            }
            KlickCheckbox(
                checked = true,
                onCheckedChange = {},
                label = "保留 EXIF 元数据",
                subtitle = "导出图片时写入拍摄参数",
            )
        }
    }
}

@Preview(name = "KlickTriStateCheckbox Light", showBackground = true)
@Composable
private fun KlickTriStateCheckboxLightPreview() {
    KlickTriStateCheckboxPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickTriStateCheckbox Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickTriStateCheckboxDarkPreview() {
    KlickTriStateCheckboxPreviewContent(darkTheme = true)
}

@Composable
private fun KlickTriStateCheckboxPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                KlickTriStateCheckbox(state = ToggleableState.Off, onClick = {})
                KlickTriStateCheckbox(state = ToggleableState.On, onClick = {})
                KlickTriStateCheckbox(state = ToggleableState.Indeterminate, onClick = {})
                KlickTriStateCheckbox(
                    state = ToggleableState.Indeterminate,
                    onClick = {},
                    indeterminateAccent = KlickAccent.Coral,
                    indeterminateMark = KlickTriStateMark.Cross,
                )
                KlickTriStateCheckbox(state = ToggleableState.Indeterminate, onClick = {}, enabled = false)
            }
            KlickTriStateCheckbox(
                state = ToggleableState.On,
                onClick = {},
                label = "包含标签：热血",
                subtitle = "三态：未选 -> 包含 -> 排除",
                checkedAccent = KlickAccent.Mint,
                indeterminateAccent = KlickAccent.Coral,
                indeterminateMark = KlickTriStateMark.Cross,
            )
            KlickTriStateCheckbox(
                state = ToggleableState.Indeterminate,
                onClick = {},
                label = "排除标签：机甲",
                checkedAccent = KlickAccent.Mint,
                indeterminateAccent = KlickAccent.Coral,
                indeterminateMark = KlickTriStateMark.Cross,
            )
        }
    }
}
