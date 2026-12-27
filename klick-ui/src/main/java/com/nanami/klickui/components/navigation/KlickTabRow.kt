package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.launch

internal data class TabIndicatorBounds(
    val x: Float,
    val width: Float,
)

@Composable
fun KlickTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
) {
    if (tabs.isEmpty()) return

    val colors = KlickTheme.colors
    val resolvedIndex = selectedIndex.coerceIn(0, tabs.lastIndex)
    val indicatorColor = if (enabled) accent.resolve(colors) else colors.onSurfaceDisabled

    val boundsMap = remember(tabs.size) { mutableStateMapOf<Int, TabIndicatorBounds>() }
    val indicatorX = remember { Animatable(0f) }
    val indicatorWidth = remember { Animatable(0f) }
    var initialized by remember { mutableStateOf(false) }

    val targetBounds = boundsMap[resolvedIndex]
    LaunchedEffect(resolvedIndex, targetBounds) {
        val bounds = targetBounds ?: return@LaunchedEffect
        if (!initialized) {
            indicatorX.snapTo(bounds.x)
            indicatorWidth.snapTo(bounds.width)
            initialized = true
        } else {
            launch {
                indicatorX.animateTo(bounds.x, animationSpec = KlickMotion.navPillSlideSpec())
            }
            launch {
                indicatorWidth.animateTo(bounds.width, animationSpec = KlickMotion.navPillSlideSpec())
            }
        }
    }

    KlickSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = KlickTheme.shapes.small,
        backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
        borderColor = if (enabled) colors.outline else colors.outlineDisabled,
        shadowEnabled = false,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            KlickDivider(
                modifier = Modifier.align(Alignment.BottomCenter),
                thickness = KlickTheme.elevation.borderWidth,
                color = colors.outline,
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .selectableGroup()
                    .drawBehind {
                        val width = indicatorWidth.value
                        if (initialized && width > 0f) {
                            val barHeight = 4.dp.toPx()
                            drawRect(
                                color = indicatorColor,
                                topLeft = Offset(indicatorX.value, size.height - barHeight),
                                size = Size(width, barHeight),
                            )
                        }
                    },
            ) {
                tabs.forEachIndexed { index, title ->
                    KlickTabRowItem(
                        title = title,
                        index = index,
                        isSelected = index == resolvedIndex,
                        enabled = enabled,
                        onBoundsChanged = { bounds ->
                            if (boundsMap[index] != bounds) {
                                boundsMap[index] = bounds
                            }
                        },
                        onClick = { onSelect(index) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun KlickTabRowItem(
    title: String,
    index: Int,
    isSelected: Boolean,
    enabled: Boolean,
    onBoundsChanged: (TabIndicatorBounds) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val interactionSource = remember(index) { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val textColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.onSurfaceDisabled
            isSelected -> colors.onSurface
            else -> colors.onSurfaceMuted
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickTabLabelColor",
    )

    Box(
        modifier = modifier
            .onGloballyPositioned { coordinates ->
                onBoundsChanged(
                    TabIndicatorBounds(
                        x = coordinates.positionInParent().x,
                        width = coordinates.size.width.toFloat(),
                    ),
                )
            }
            .then(
                if (enabled && isFocused) {
                    Modifier.border(
                        width = 2.dp,
                        color = colors.outlineFocus,
                        shape = KlickTheme.shapes.small,
                    )
                } else {
                    Modifier
                },
            )
            .selectable(
                selected = isSelected,
                enabled = enabled,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        KlickText(
            text = title,
            style = if (isSelected) KlickTextStyle.LabelLarge else KlickTextStyle.LabelMedium,
            color = textColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(name = "KlickTabRow Light", showBackground = true)
@Composable
private fun KlickTabRowLightPreview() {
    KlickTabRowPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickTabRow Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickTabRowDarkPreview() {
    KlickTabRowPreviewContent(darkTheme = true)
}

@Composable
private fun KlickTabRowPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickTabRow(
                tabs = listOf("压缩", "裁剪", "水印"),
                selectedIndex = 1,
                onSelect = {},
            )
            KlickTabRow(
                tabs = listOf("参数", "日志"),
                selectedIndex = 0,
                accent = KlickAccent.Mint,
                onSelect = {},
            )
        }
    }
}
