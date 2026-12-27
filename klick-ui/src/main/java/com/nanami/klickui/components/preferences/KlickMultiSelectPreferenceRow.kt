package com.nanami.klickui.components.preferences

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickCheckbox
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.overlays.KlickAlertDialog
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

internal fun <T> formatKlickMultiSelectSummary(
    options: List<T>,
    selectedOptions: Set<T>,
    optionLabel: (T) -> String,
    emptySummary: String,
    separator: String = ", ",
    summaryFormatter: ((List<T>) -> String)? = null,
): String {
    val orderedSelected = options.filter { selectedOptions.contains(it) }
    if (orderedSelected.isEmpty()) return emptySummary
    if (summaryFormatter != null) return summaryFormatter(orderedSelected)
    return orderedSelected.joinToString(separator = separator) { optionLabel(it) }
}

internal fun <T> toggleKlickMultiSelectOption(
    currentSelection: Set<T>,
    option: T,
): Set<T> = if (currentSelection.contains(option)) {
    currentSelection - option
} else {
    currentSelection + option
}

internal fun <T> canConfirmKlickMultiSelect(
    selection: Set<T>,
    minSelectedCount: Int,
): Boolean = selection.size >= minSelectedCount.coerceAtLeast(0)

/**
 * 多选列表设置项组件。
 *
 * 复用 [KlickSettingRow] 展示标题、图标与已选项摘要（支持默认分隔符拼接或自定义格式化），点击后弹出
 * 包含 [KlickCheckbox] 列表的 [KlickAlertDialog]，并在弹窗内维护临时草稿集合，支持确认与取消回调。
 *
 * @param title 设置项标题。
 * @param icon 左侧图标，样式与 [KlickSettingRow] 保持一致。
 * @param options 可选列表。
 * @param selectedOptions 当前已选中的选项集合。
 * @param onConfirm 点击确认按钮后的回调，返回最新选中的选项集合。
 * @param modifier 作用于外层 [KlickSettingRow] 的修饰符。
 * @param onDismiss 点击取消或外部遮罩关闭弹窗时的回调。
 * @param optionLabel 选项显示文本映射函数。
 * @param optionSubtitle 可选的列表项副标题映射函数。
 * @param subtitle 设置项固定描述文案；为 `null` 时在副标题位展示已选项摘要，非空时将摘要置于右侧尾标。
 * @param summaryFormatter 自定义已选项摘要格式化函数，入参为按 [options] 顺序排列的已选列表。
 * @param summarySeparator 默认自动拼接摘要时使用的分隔符。
 * @param emptySummary 未选择任何选项时展示的摘要文案。
 * @param dialogTitle 弹窗标题，默认复用 [title]。
 * @param confirmText 弹窗确认按钮文案。
 * @param dismissText 弹窗取消按钮文案。
 * @param minSelectedCount 允许确认的最少选择数量。
 * @param accent 图标徽章、复选框与确认按钮的强调色。
 * @param enabled 是否启用交互与正常态视觉。
 * @param trailing 自定义右侧内容；为 `null` 时展示默认箭头或摘要尾标。
 */
@Composable
fun <T> KlickMultiSelectPreferenceRow(
    title: String,
    icon: ImageVector,
    options: List<T>,
    selectedOptions: Set<T>,
    onConfirm: (Set<T>) -> Unit,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
    optionLabel: (T) -> String = { it.toString() },
    optionSubtitle: ((T) -> String?)? = null,
    subtitle: String? = null,
    summaryFormatter: ((List<T>) -> String)? = null,
    summarySeparator: String? = null,
    emptySummary: String? = null,
    dialogTitle: String = title,
    confirmText: String? = null,
    dismissText: String? = null,
    minSelectedCount: Int = 0,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = KlickTheme.colors
    val isInteractive = enabled && options.isNotEmpty()
    var dialogVisible by remember { mutableStateOf(false) }
    var draftSelection by remember { mutableStateOf(selectedOptions) }

    LaunchedEffect(isInteractive) {
        if (!isInteractive) {
            dialogVisible = false
        }
    }

    val resolvedEmptySummary = emptySummary ?: stringResource(R.string.klick_none_selected)
    val resolvedSeparator = summarySeparator ?: stringResource(R.string.klick_list_separator)
    val selectedSummary = formatKlickMultiSelectSummary(
        options = options,
        selectedOptions = selectedOptions,
        optionLabel = optionLabel,
        emptySummary = resolvedEmptySummary,
        separator = resolvedSeparator,
        summaryFormatter = summaryFormatter,
    )
    val hasStaticSubtitle = !subtitle.isNullOrBlank()
    val rowSubtitle = if (hasStaticSubtitle) subtitle else selectedSummary

    fun dismissDialog() {
        dialogVisible = false
        onDismiss?.invoke()
    }

    KlickSettingRow(
        title = title,
        icon = icon,
        modifier = modifier,
        accent = accent,
        subtitle = rowSubtitle,
        onClick = if (isInteractive) {
            {
                draftSelection = options.filterTo(linkedSetOf()) { selectedOptions.contains(it) }
                dialogVisible = true
            }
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
        onDismissRequest = ::dismissDialog,
        title = dialogTitle,
        confirmText = confirmText ?: stringResource(R.string.klick_confirm),
        dismissText = dismissText ?: stringResource(R.string.klick_cancel),
        confirmEnabled = canConfirmKlickMultiSelect(draftSelection, minSelectedCount),
        onConfirm = {
            dialogVisible = false
            onConfirm(draftSelection)
        },
        icon = icon,
        iconAccent = accent,
        confirmVariant = KlickButtonVariant.Accent,
        confirmAccent = accent,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                KlickCheckbox(
                    checked = draftSelection.contains(option),
                    onCheckedChange = {
                        draftSelection = toggleKlickMultiSelectOption(draftSelection, option)
                    },
                    label = optionLabel(option),
                    subtitle = optionSubtitle?.invoke(option),
                    checkedAccent = accent,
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

@Preview(name = "KlickMultiSelectPreferenceRow Light", showBackground = true)
@Composable
private fun KlickMultiSelectPreferenceRowLightPreview() {
    KlickMultiSelectPreferenceRowPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickMultiSelectPreferenceRow Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickMultiSelectPreferenceRowDarkPreview() {
    KlickMultiSelectPreferenceRowPreviewContent(darkTheme = true)
}

@Composable
private fun KlickMultiSelectPreferenceRowPreviewContent(darkTheme: Boolean) {
    val channels = listOf("系统通知", "邮件摘要", "桌面弹窗", "声音提示")
    var selected by remember { mutableStateOf(setOf("系统通知", "桌面弹窗")) }

    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickMultiSelectPreferenceRow(
                title = "通知提醒通道",
                icon = KlickIcons.Tune,
                options = channels,
                selectedOptions = selected,
                onConfirm = { selected = it },
                accent = KlickAccent.Mint,
            )
            KlickMultiSelectPreferenceRow(
                title = "自动备份目录（禁用态）",
                icon = KlickIcons.Layers,
                options = listOf("主题", "快捷键"),
                selectedOptions = setOf("主题"),
                onConfirm = {},
                summaryFormatter = { list -> "已选 ${list.size} 项" },
                accent = KlickAccent.Blue,
                enabled = false,
            )
        }
    }
}
