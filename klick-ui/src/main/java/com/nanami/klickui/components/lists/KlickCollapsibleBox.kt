package com.nanami.klickui.components.lists

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickChip
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedVisibility
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

internal fun resolveKlickCollapsibleArrowRotation(expanded: Boolean): Float =
    if (expanded) 180f else 0f

/**
 * 轻量级无卡片边框的可折叠内容区。
 *
 * 区别于带卡片描边与硬投影的 [com.nanami.klickui.components.composite.KlickExpandableCard]，
 * 本组件直接嵌入现有面板、弹窗或表单分组中使用，包含标题行、箭头旋转动画与垂直展开/收起过渡动画。
 *
 * @param title 分组标题。
 * @param expanded 当前是否处于展开状态。
 * @param onExpandedChange 点击标题行切换展开/收起状态时的回调。
 * @param modifier 作用于外层容器的修饰符。
 * @param subtitle 标题下方的辅助说明文案。
 * @param leading 标题左侧的可选图标或徽章插槽。
 * @param trailing 折叠箭头左侧的可选摘要或状态插槽。
 * @param enabled 是否允许交互。
 * @param showDivider 是否在标题行下方显示细分割线（仅在展开或作为分组间隔时展示）。
 * @param headerPadding 标题行的内边距。
 * @param contentPadding 展开内容区的内边距。
 * @param content 展开后显示的主体内容。
 */
@Composable
fun KlickCollapsibleBox(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    enabled: Boolean = true,
    showDivider: Boolean = false,
    headerPadding: PaddingValues = PaddingValues(vertical = KlickTheme.spacing.gutterSm),
    contentPadding: PaddingValues = PaddingValues(
        top = KlickTheme.spacing.gutterSm,
        bottom = KlickTheme.spacing.gutterMd,
    ),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val arrowRotation by animateFloatAsState(
        targetValue = resolveKlickCollapsibleArrowRotation(expanded),
        animationSpec = tween(
            durationMillis = KlickMotion.ModalExitDurationMillis,
            easing = KlickMotion.StandardEasing,
        ),
        label = "klickCollapsibleBoxArrow",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = { onExpandedChange(!expanded) },
                )
                .padding(headerPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                Box(contentAlignment = Alignment.Center) {
                    leading()
                }
                Spacer(modifier = Modifier.width(spacing.gutterSm))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                KlickText(
                    text = title,
                    style = KlickTextStyle.TitleMedium,
                    color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    KlickText(
                        text = subtitle,
                        style = KlickTextStyle.LabelSmall,
                        color = if (enabled) colors.onSurfaceMuted else colors.onSurfaceDisabled,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (trailing != null) {
                Spacer(modifier = Modifier.width(spacing.gutterSm))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                    content = trailing,
                )
            }

            Spacer(modifier = Modifier.width(spacing.gutterSm))
            KlickIcon(
                imageVector = KlickIcons.KeyboardArrowDown,
                contentDescription = stringResource(
                    if (expanded) R.string.klick_collapse else R.string.klick_expand,
                ),
                tint = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { rotationZ = arrowRotation },
            )
        }

        if (showDivider) {
            KlickDivider(
                thickness = 1.dp,
                color = colors.divider,
            )
        }

        KlickShadowSafeAnimatedVisibility(
            visible = expanded,
            modifier = Modifier.fillMaxWidth(),
            enter = expandVertically(
                animationSpec = KlickMotion.modalEnterSpec(),
                expandFrom = Alignment.Top,
            ) + fadeIn(animationSpec = KlickMotion.modalEnterSpec()),
            exit = shrinkVertically(
                animationSpec = KlickMotion.modalExitSpec(),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(animationSpec = KlickMotion.modalExitSpec()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                content = content,
            )
        }
    }
}

@Preview(name = "KlickCollapsibleBox Narrow Light", showBackground = true, widthDp = 380)
@Composable
private fun KlickCollapsibleBoxNarrowLightPreview() {
    KlickCollapsibleBoxPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickCollapsibleBox Narrow Dark",
    showBackground = true,
    widthDp = 380,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickCollapsibleBoxNarrowDarkPreview() {
    KlickCollapsibleBoxPreviewContent(darkTheme = true)
}

@Preview(name = "KlickCollapsibleBox Tablet Light", showBackground = true, widthDp = 840)
@Composable
private fun KlickCollapsibleBoxTabletLightPreview() {
    KlickCollapsibleBoxPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickCollapsibleBox Tablet Dark",
    showBackground = true,
    widthDp = 840,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickCollapsibleBoxTabletDarkPreview() {
    KlickCollapsibleBoxPreviewContent(darkTheme = true)
}

@Composable
private fun KlickCollapsibleBoxPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    KlickCollapsibleBox(
                        title = "高级过滤条件",
                        subtitle = "轻量级无边框分组容器",
                        expanded = true,
                        showDivider = true,
                        onExpandedChange = {},
                        trailing = {
                            KlickStatusBadge(text = "2 项", accent = KlickAccent.Mint)
                        },
                    ) {
                        KlickText(
                            text = "无独立外框与投影，可直接放进面板或页签弹窗内。",
                            style = KlickTextStyle.BodyMedium,
                            muted = true,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KlickChip(label = "连载中", selected = true, onClick = {})
                            KlickChip(label = "已完结", selected = false, onClick = {})
                        }
                    }
                    KlickCollapsibleBox(
                        title = "缓存与网络策略",
                        expanded = false,
                        onExpandedChange = {},
                        trailing = {
                            KlickText(text = "仅 Wi-Fi", style = KlickTextStyle.LabelSmall, muted = true)
                        },
                    ) {}
                }
            }
        }
    }
}
