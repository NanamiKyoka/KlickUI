package com.klickui.components

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.klickui.icons.KlickIcons
import com.klickui.modifier.klickSurface
import com.klickui.theme.KlickMotion
import com.klickui.theme.KlickTheme

@Immutable
data class KlickBottomBarItem(
    val label: String,
    val icon: ImageVector,
    val contentDescription: String? = null,
)

@Composable
fun KlickFloatingBottomBar(
    items: List<KlickBottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    activeIndicatorColor: Color = KlickTheme.colors.accentYellow,
    activeContentColor: Color = KlickTheme.colors.onAccent,
    inactiveContentColor: Color = KlickTheme.colors.onSurfaceMuted,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val pillShape = KlickTheme.shapes.pill

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .klickSurface(
                shape = pillShape,
                backgroundColor = colors.surface,
                borderColor = colors.outlineNav,
            )
            .padding(horizontal = spacing.gutterSm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val pressProgress by animateFloatAsState(
                targetValue = if (isPressed) 1f else 0f,
                animationSpec = KlickMotion.pressSpec(),
                label = "klickBottomTabPress",
            )
            val tabBackground by animateColorAsState(
                targetValue = if (isSelected) activeIndicatorColor else Color.Transparent,
                animationSpec = KlickMotion.pressSpec(),
                label = "klickBottomTabBg",
            )
            val tabContentColor by animateColorAsState(
                targetValue = if (isSelected) activeContentColor else inactiveContentColor,
                animationSpec = KlickMotion.pressSpec(),
                label = "klickBottomTabContent",
            )
            val pressTranslation = KlickTheme.elevation.pressTranslation

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .graphicsLayer {
                        val shift = pressTranslation.toPx() * pressProgress
                        translationX = shift
                        translationY = shift
                    }
                    .clip(pillShape)
                    .background(tabBackground)
                    .semantics { selected = isSelected }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelect(index) },
                    ),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.contentDescription,
                    tint = tabContentColor,
                    modifier = Modifier.size(20.dp),
                )
                KlickText(
                    text = item.label,
                    style = KlickTextStyle.LabelMedium,
                    color = tabContentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(name = "KlickFloatingBottomBar Light", showBackground = true)
@Composable
private fun KlickFloatingBottomBarLightPreview() {
    KlickFloatingBottomBarPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickFloatingBottomBar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickFloatingBottomBarDarkPreview() {
    KlickFloatingBottomBarPreviewContent(darkTheme = true)
}

@Composable
private fun KlickFloatingBottomBarPreviewContent(darkTheme: Boolean) {
    val items = listOf(
        KlickBottomBarItem("工具", KlickIcons.GridView),
        KlickBottomBarItem("收藏", KlickIcons.Bookmark),
        KlickBottomBarItem("最近", KlickIcons.History),
        KlickBottomBarItem("我的", KlickIcons.Person),
    )
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickFloatingBottomBar(
                items = items,
                selectedIndex = 0,
                onSelect = {},
            )
        }
    }
}
