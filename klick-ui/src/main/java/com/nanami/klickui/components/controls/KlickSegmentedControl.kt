package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.rememberKlickPressProgress
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.launch

private data class SegmentBounds(
    val x: Float,
    val width: Float,
)

@Composable
fun <T> KlickSegmentedControl(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionLabel: (T) -> String = { it.toString() },
    accent: KlickAccent = KlickAccent.Primary,
    shape: Shape = CircleShape,
    enabled: Boolean = true,
) {
    if (options.isEmpty()) return

    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedIndex = options.indexOf(selectedOption).let { if (it >= 0) it else 0 }

    val pillColor = if (enabled) accent.resolve(colors) else colors.surface
    val activeContentColor = if (enabled) colors.contentColorFor(pillColor) else colors.onSurfaceDisabled

    val boundsMap = remember(options.size) { mutableStateMapOf<Int, SegmentBounds>() }
    val pillX = remember { Animatable(0f) }
    val pillWidth = remember { Animatable(0f) }
    var initialized by remember { mutableStateOf(false) }

    val targetBounds = boundsMap[resolvedIndex]
    LaunchedEffect(resolvedIndex, targetBounds) {
        val bounds = targetBounds ?: return@LaunchedEffect
        if (!initialized) {
            pillX.snapTo(bounds.x)
            pillWidth.snapTo(bounds.width)
            initialized = true
        } else {
            launch {
                pillX.animateTo(bounds.x, animationSpec = KlickMotion.navPillSlideSpec())
            }
            launch {
                pillWidth.animateTo(bounds.width, animationSpec = KlickMotion.navPillSlideSpec())
            }
        }
    }

    KlickSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = shape,
        backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
        borderColor = if (enabled) colors.outline else colors.outlineDisabled,
        shadowEnabled = enabled,
        enabled = enabled,
        contentPadding = PaddingValues(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val width = pillWidth.value
                    if (initialized && width > 0f && size.height > 0f) {
                        val outline = shape.createOutline(
                            size = Size(width, size.height),
                            layoutDirection = layoutDirection,
                            density = this,
                        )
                        translate(left = pillX.value, top = 0f) {
                            drawOutline(outline = outline, color = pillColor)
                        }
                    }
                },
        ) {

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
            ) {
                options.forEachIndexed { index, option ->
                    val isSelected = index == resolvedIndex
                    val interactionSource = remember(index) { MutableInteractionSource() }
                    val pressProgress = rememberKlickPressProgress(
                        interactionSource = interactionSource,
                        enabled = enabled,
                        pressDownSpec = KlickMotion.navItemPressSpec(),
                        pressReleaseSpec = KlickMotion.pressReleaseSpec(),
                    )
                    val labelColor by animateColorAsState(
                        targetValue = when {
                            !enabled -> colors.onSurfaceMuted
                            isSelected -> activeContentColor
                            else -> colors.onSurfaceMuted
                        },
                        animationSpec = KlickMotion.stateSwitchSpec(),
                        label = "klickSegmentColor",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .onGloballyPositioned { coordinates ->
                                val bounds = SegmentBounds(
                                    x = coordinates.positionInParent().x,
                                    width = coordinates.size.width.toFloat(),
                                )
                                if (boundsMap[index] != bounds) {
                                    boundsMap[index] = bounds
                                }
                            }
                            .graphicsLayer {
                                val pressScale = if (enabled) 1f - 0.04f * pressProgress.value else 1f
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .clip(shape)
                            .semantics { selected = isSelected }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                enabled = enabled,
                                role = Role.Tab,
                                onClick = { onOptionSelected(option) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        KlickText(
                            text = optionLabel(option),
                            style = KlickTextStyle.LabelMedium,
                            color = labelColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "KlickSegmentedControl Light", showBackground = true)
@Composable
private fun KlickSegmentedControlLightPreview() {
    KlickSegmentedControlPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickSegmentedControl Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickSegmentedControlDarkPreview() {
    KlickSegmentedControlPreviewContent(darkTheme = true)
}

@Composable
private fun KlickSegmentedControlPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickSegmentedControl(
                options = listOf("浅色", "跟随系统", "深色"),
                selectedOption = "跟随系统",
                onOptionSelected = {},
            )
            KlickSegmentedControl(
                options = listOf("紧凑", "标准", "宽松", "极简"),
                selectedOption = "紧凑",
                onOptionSelected = {},
                accent = KlickAccent.Mint,
                shape = KlickTheme.shapes.medium,
            )
            KlickSegmentedControl(
                options = listOf("选项一", "选项二"),
                selectedOption = "选项一",
                onOptionSelected = {},
                enabled = false,
            )
        }
    }
}
