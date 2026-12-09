package com.nanami.klickui.components.preferences

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickRadioButton
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.overlays.KlickAlertDialog
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

internal fun <T> resolveKlickListPreferenceSummary(
    options: List<T>,
    selectedOption: T,
    optionLabel: (T) -> String,
    summaryFormatter: ((T) -> String)? = null,
    placeholder: String? = null,
): String? {
    if (!options.contains(selectedOption)) {
        return placeholder?.takeIf { it.isNotBlank() }
    }
    return (summaryFormatter?.invoke(selectedOption) ?: optionLabel(selectedOption))
        .takeIf { it.isNotBlank() }
}

/**
 * 单选列表设置项组件。
 *
 * 左侧与主体复用 [KlickSettingRow] 展示标题、图标与当前选中项摘要；点击后弹出包含 [KlickRadioButton]
 * 列表的 [KlickAlertDialog]，选中任意选项后立即触发回调并关闭弹窗。
 *
 * @param title 设置项标题。
 * @param icon 左侧图标，样式与 [KlickSettingRow] 保持一致。
 * @param options 可选列表。
 * @param selectedOption 当前选中的选项。
 * @param onOptionSelected 用户选择新选项后的回调。
 * @param modifier 作用于外层 [KlickSettingRow] 的修饰符。
 * @param optionLabel 选项显示文本映射函数。
 * @param optionSubtitle 可选的列表项副标题映射函数。
 * @param subtitle 设置项固定描述文案；为 `null` 时直接在副标题位展示当前选中项摘要，非空时将当前摘要置于右侧尾标。
 * @param summaryFormatter 自定义当前选中项摘要格式化函数。
 * @param placeholder 当选中项不在 [options] 中时的占位文案。
 * @param dialogTitle 弹窗标题，默认复用 [title]。
 * @param dismissText 弹窗关闭按钮文案，默认读取系统取消文案。
 * @param accent 图标徽章与单选框高亮强调色。
 * @param enabled 是否启用交互与正常态视觉。
 * @param trailing 自定义右侧内容；为 `null` 时展示默认箭头或摘要尾标。
 */
@Composable
fun <T> KlickListPreferenceRow(
    title: String,
    icon: ImageVector,
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionLabel: (T) -> String = { it.toString() },
    optionSubtitle: ((T) -> String?)? = null,
    subtitle: String? = null,
    summaryFormatter: ((T) -> String)? = null,
    placeholder: String? = null,
    dialogTitle: String = title,
    dismissText: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = KlickTheme.colors
    val isInteractive = enabled && options.isNotEmpty()
    var dialogVisible by remember { mutableStateOf(false) }

    LaunchedEffect(isInteractive) {
        if (!isInteractive) {
            dialogVisible = false
        }
    }

    val resolvedPlaceholder = placeholder ?: stringResource(R.string.klick_select_placeholder)
    val selectedSummary = resolveKlickListPreferenceSummary(
        options = options,
        selectedOption = selectedOption,
        optionLabel = optionLabel,
        summaryFormatter = summaryFormatter,
        placeholder = resolvedPlaceholder,
    )
    val hasStaticSubtitle = !subtitle.isNullOrBlank()
    val rowSubtitle = if (hasStaticSubtitle) subtitle else selectedSummary

    KlickSettingRow(
        title = title,
        icon = icon,
        modifier = modifier,
        accent = accent,
        subtitle = rowSubtitle,
        onClick = if (isInteractive) {
            { dialogVisible = true }
        } else {
            null
        },
        enabled = enabled,
        trailing = {
            if (trailing != null) {
                trailing()
            } else {
                KlickPreferenceRowTrailing(
                    summary = selectedSummary,
                    showSummaryInTrailing = hasStaticSubtitle,
                    enabled = enabled,
                )
            }
        },
    )

    KlickAlertDialog(
        visible = dialogVisible && isInteractive,
        onDismissRequest = { dialogVisible = false },
        title = dialogTitle,
        icon = icon,
        iconAccent = accent,
        onConfirm = { dialogVisible = false },
        footer = {
            KlickButton(
                text = dismissText ?: stringResource(R.string.klick_cancel),
                variant = KlickButtonVariant.Surface,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                onClick = { dialogVisible = false },
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
        ) {
            options.forEachIndexed { index, option ->
                KlickRadioButton(
                    selected = option == selectedOption,
                    onClick = {
                        onOptionSelected(option)
                        dialogVisible = false
                    },
                    label = optionLabel(option),
                    subtitle = optionSubtitle?.invoke(option),
                    selectedAccent = accent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                )
                if (index < options.lastIndex) {
                    KlickDivider(
                        thickness = 1.dp,
                        color = colors.divider,
                    )
                }
            }
        }
    }
}

@Preview(name = "KlickListPreferenceRow Light", showBackground = true)
@Composable
private fun KlickListPreferenceRowLightPreview() {
    KlickListPreferenceRowPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickListPreferenceRow Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickListPreferenceRowDarkPreview() {
    KlickListPreferenceRowPreviewContent(darkTheme = true)
}

@Composable
private fun KlickListPreferenceRowPreviewContent(darkTheme: Boolean) {
    val formats = listOf("PNG 无损", "WebP 高效", "JPEG 标准")
    var selected by remember { mutableStateOf(formats[1]) }

    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickListPreferenceRow(
                title = "默认导出格式",
                icon = KlickIcons.Layers,
                options = formats,
                selectedOption = selected,
                onOptionSelected = { selected = it },
                accent = KlickAccent.Yellow,
            )
            KlickListPreferenceRow(
                title = "压缩质量（禁用态）",
                subtitle = "由系统预设锁定",
                icon = KlickIcons.Compress,
                options = listOf("标准", "高清"),
                selectedOption = "高清",
                onOptionSelected = {},
                accent = KlickAccent.Mint,
                enabled = false,
            )
        }
    }
}
