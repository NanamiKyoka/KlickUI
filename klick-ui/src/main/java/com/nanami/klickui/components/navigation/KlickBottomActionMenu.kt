package com.nanami.klickui.components.navigation

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedVisibility
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.rememberKlickPressProgress
import com.nanami.klickui.components.overlays.KlickPopupMenu
import com.nanami.klickui.components.overlays.KlickPopupMenuEntry
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

/**
 * 底部批量操作栏中的单个操作项模型。
 *
 * @property label 展示在图标下方的短文本标签，以及溢出菜单中的条目标题。
 * @property icon 操作项图标。
 * @property onClick 点击操作项时触发的回调。
 * @property enabled 是否可点击。为 `false` 时呈现禁用态且不可交互。
 * @property highlighted 是否使用强调色底板高亮该操作项（如主要批量操作）。
 * @property destructive 是否为破坏性操作（如删除），高亮或普通态下会使用错误语义色提示。
 * @property contentDescription 无障碍语义描述，默认复用 [label]。
 * @property supportingText 当该操作被折叠进溢出菜单时展示的补充说明文本。
 */
@Immutable
data class KlickBottomActionItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val highlighted: Boolean = false,
    val destructive: Boolean = false,
    val contentDescription: String = label,
    val supportingText: String? = null,
)

@Immutable
internal data class KlickBottomActionPartition(
    val visibleItems: List<KlickBottomActionItem>,
    val overflowItems: List<KlickBottomActionItem>,
)

internal fun partitionKlickBottomActions(
    items: List<KlickBottomActionItem>,
    maxVisibleActions: Int,
): KlickBottomActionPartition {
    if (items.isEmpty()) return KlickBottomActionPartition(emptyList(), emptyList())
    val safeMax = maxVisibleActions.coerceAtLeast(1)
    if (items.size <= safeMax) {
        return KlickBottomActionPartition(visibleItems = items, overflowItems = emptyList())
    }
    val directCount = (safeMax - 1).coerceAtLeast(0)
    return KlickBottomActionPartition(
        visibleItems = items.take(directCount),
        overflowItems = items.drop(directCount),
    )
}

internal fun buildKlickBottomActionOverflowEntries(
    overflowItems: List<KlickBottomActionItem>,
): List<KlickPopupMenuEntry> = overflowItems.map { action ->
    KlickPopupMenuEntry.Item(
        label = action.label,
        onClick = action.onClick,
        icon = action.icon,
        supportingText = action.supportingText,
        enabled = action.enabled,
        highlighted = action.highlighted,
        destructive = action.destructive,
    )
}

/**
 * 专用于多选模式下的底部批量操作栏。
 *
 * 区别于用于全局页签切换的 [KlickFloatingBottomBar]，本组件聚焦多选上下文的批量动作触发，
 * 支持禁用与高亮状态、物理按压反馈；当操作项超出 [maxVisibleActions] 或可用宽度上限时，
 * 自动将多余操作折叠进由 [KlickPopupMenu] 承载的溢出菜单中。
 *
 * @param items 批量操作项列表。列表为空时自动隐藏。
 * @param modifier 作用于外层悬浮栏的修饰符。
 * @param visible 控制操作栏是否以滑入/淡出动效显示。
 * @param maxVisibleActions 操作栏最多同时展示的槽位数量（包含溢出菜单入口）。
 * @param accent 高亮操作项与溢出菜单的强调色。
 * @param overflowLabel 溢出菜单按钮的短标签，默认读取本地化“更多”文案。
 * @param overflowIcon 溢出菜单按钮图标，默认使用 [KlickIcons.MoreVert]。
 */
@Composable
fun KlickBottomActionMenu(
    items: List<KlickBottomActionItem>,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    maxVisibleActions: Int = 4,
    accent: KlickAccent = KlickAccent.Primary,
    overflowLabel: String? = null,
    overflowIcon: ImageVector = KlickIcons.MoreVert,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedOverflowLabel = overflowLabel ?: stringResource(R.string.klick_more)
    var overflowExpanded by remember { mutableStateOf(false) }

    KlickShadowSafeAnimatedVisibility(
        visible = visible && items.isNotEmpty(),
        modifier = modifier,
        enter = fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) +
            slideInVertically(animationSpec = KlickMotion.navDockSlideSpec()) { it / 2 },
        exit = fadeOut(animationSpec = KlickMotion.surfaceExitSpec()) +
            slideOutVertically(animationSpec = KlickMotion.navDockSlideSpec()) { it / 2 },
    ) {
        KlickSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = KlickTheme.shapes.large,
            backgroundColor = colors.surfaceElevated,
            contentColor = colors.onSurface,
            borderColor = colors.outlineStrong,
            shadowEnabled = true,
            contentPadding = PaddingValues(horizontal = spacing.gutterSm, vertical = spacing.gutterXs + 2.dp),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val availableSlots = ((maxWidth - spacing.gutterSm) / 64.dp).toInt().coerceAtLeast(1)
                val effectiveMax = minOf(maxVisibleActions.coerceAtLeast(1), availableSlots)
                val partition = remember(items, effectiveMax) {
                    partitionKlickBottomActions(items, effectiveMax)
                }
                val overflowEntries = remember(partition.overflowItems) {
                    buildKlickBottomActionOverflowEntries(partition.overflowItems)
                }

                LaunchedEffect(visible, partition.overflowItems.isEmpty()) {
                    if (!visible || partition.overflowItems.isEmpty()) {
                        overflowExpanded = false
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    partition.visibleItems.forEachIndexed { index, action ->
                        KlickBottomActionSlot(
                            label = action.label,
                            icon = action.icon,
                            contentDescription = action.contentDescription,
                            enabled = action.enabled,
                            highlighted = action.highlighted,
                            destructive = action.destructive,
                            accent = accent,
                            onClick = action.onClick,
                            modifier = Modifier.weight(1f),
                            interactionKey = "$index:${action.label}",
                        )
                    }

                    if (partition.overflowItems.isNotEmpty()) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            KlickBottomActionSlot(
                                label = resolvedOverflowLabel,
                                icon = overflowIcon,
                                contentDescription = resolvedOverflowLabel,
                                enabled = true,
                                highlighted = overflowExpanded,
                                destructive = false,
                                accent = accent,
                                onClick = { overflowExpanded = !overflowExpanded },
                                modifier = Modifier.fillMaxWidth(),
                                interactionKey = "overflow",
                            )
                            KlickPopupMenu(
                                expanded = overflowExpanded,
                                onDismissRequest = { overflowExpanded = false },
                                entries = overflowEntries,
                                horizontalAlignment = Alignment.End,
                                offset = DpOffset(0.dp, 6.dp),
                                accent = accent,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KlickBottomActionSlot(
    label: String,
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    highlighted: Boolean,
    destructive: Boolean,
    accent: KlickAccent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    interactionKey: String,
) {
    val colors = KlickTheme.colors
    val accentColor = accent.resolve(colors)
    val slotShape = KlickTheme.shapes.medium
    val interactionSource = remember(interactionKey) { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val pressProgress = rememberKlickPressProgress(
        interactionSource = interactionSource,
        enabled = enabled,
        pressDownSpec = KlickMotion.navItemPressSpec(),
        pressReleaseSpec = KlickMotion.pressReleaseSpec(),
    )

    val baseContainer = when {
        !enabled -> Color.Transparent
        highlighted && destructive -> colors.error
        highlighted -> accentColor
        else -> Color.Transparent
    }
    val pressedOverlay = when {
        highlighted -> baseContainer
        destructive -> colors.error.copy(alpha = 0.14f)
        else -> colors.surfaceSubtle
    }
    val containerColor by animateColorAsState(
        targetValue = lerp(baseContainer, pressedOverlay, pressProgress.value),
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickBottomActionBg",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.onSurfaceDisabled
            highlighted -> colors.contentColorFor(baseContainer)
            destructive -> colors.error
            else -> colors.onSurface
        },
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickBottomActionContent",
    )
    val borderModifier = when {
        enabled && isFocused -> Modifier.border(2.dp, colors.outlineFocus, slotShape)
        highlighted && enabled -> Modifier.border(1.dp, colors.borderColorFor(baseContainer), slotShape)
        else -> Modifier
    }

    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                val progress = pressProgress.value
                val scale = 1f - 0.04f * progress
                scaleX = scale
                scaleY = scale
                translationY = (1.5.dp * progress).toPx()
            }
            .clip(slotShape)
            .background(containerColor)
            .then(borderModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        KlickIcon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        KlickText(
            text = label,
            style = KlickTextStyle.LabelSmall,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(name = "KlickBottomActionMenu Light", showBackground = true)
@Composable
private fun KlickBottomActionMenuLightPreview() {
    KlickBottomActionMenuPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickBottomActionMenu Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickBottomActionMenuDarkPreview() {
    KlickBottomActionMenuPreviewContent(darkTheme = true)
}

@Composable
private fun KlickBottomActionMenuPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickBottomActionMenu(
                items = listOf(
                    KlickBottomActionItem(
                        label = "下载",
                        icon = KlickIcons.Download,
                        highlighted = true,
                        onClick = {},
                    ),
                    KlickBottomActionItem(
                        label = "收藏",
                        icon = KlickIcons.Bookmark,
                        onClick = {},
                    ),
                    KlickBottomActionItem(
                        label = "分享",
                        icon = KlickIcons.Share,
                        enabled = false,
                        onClick = {},
                    ),
                    KlickBottomActionItem(
                        label = "归档",
                        icon = KlickIcons.Inbox,
                        onClick = {},
                    ),
                    KlickBottomActionItem(
                        label = "删除",
                        icon = KlickIcons.Delete,
                        destructive = true,
                        supportingText = "从当前列表中永久移除",
                        onClick = {},
                    ),
                ),
            )
        }
    }
}
