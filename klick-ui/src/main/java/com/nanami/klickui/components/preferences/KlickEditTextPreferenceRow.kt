package com.nanami.klickui.components.preferences

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.controls.KlickTextField
import com.nanami.klickui.components.overlays.KlickAlertDialog
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@Immutable
internal data class KlickEditTextValidationState(
    val errorMessage: String?,
    val isValid: Boolean,
)

internal fun resolveKlickEditTextValidation(
    input: String,
    validator: ((String) -> String?)?,
): KlickEditTextValidationState {
    val error = validator?.invoke(input)?.takeIf { it.isNotBlank() }
    return KlickEditTextValidationState(
        errorMessage = error,
        isValid = error == null,
    )
}

internal fun resolveKlickEditTextSummary(
    value: String,
    emptySummary: String,
    summaryFormatter: ((String) -> String)? = null,
): String {
    if (summaryFormatter != null) {
        return summaryFormatter(value).ifBlank { emptySummary }
    }
    return value.ifBlank { emptySummary }
}

internal fun resolveKlickEditTextSubmitValue(
    input: String,
    trimOnConfirm: Boolean,
): String = if (trimOnConfirm) input.trim() else input

/**
 * 文本输入设置项组件。
 *
 * 复用 [KlickSettingRow] 展示标题、图标与当前值摘要；点击后弹出内含 [KlickTextField] 的
 * [KlickAlertDialog]，支持初始值回填、占位提示、实时校验错误提示以及确认/取消回调。
 *
 * @param title 设置项标题。
 * @param icon 左侧图标，样式与 [KlickSettingRow] 保持一致。
 * @param value 当前已保存的文本值（亦作为打开弹窗时的初始输入值）。
 * @param onConfirm 校验通过并确认提交后的回调。
 * @param modifier 作用于外层 [KlickSettingRow] 的修饰符。
 * @param onDismiss 点击取消或外部遮罩关闭弹窗时的回调。
 * @param subtitle 设置项固定描述文案；为 `null` 时在副标题位展示当前文本摘要，非空时将摘要置于右侧尾标。
 * @param placeholder 输入框占位文本。
 * @param inputLabel 弹窗内输入框上方标签。
 * @param supportingText 未触发校验错误时展示的辅助说明文本。
 * @param emptySummary 当 [value] 为空时展示的摘要文案。
 * @param summaryFormatter 自定义当前值摘要格式化函数。
 * @param validator 输入校验函数；返回非空字符串表示校验失败并直接作为错误提示展示，返回 `null` 表示通过。
 * @param trimOnConfirm 确认提交时是否自动去除首尾空白字符。
 * @param singleLine 输入框是否限制为单行。
 * @param maxLines 输入框最大行数。
 * @param keyboardOptions 键盘配置参数。
 * @param visualTransformation 输入内容视觉转换（如密码掩码）。
 * @param dialogTitle 弹窗标题，默认复用 [title]。
 * @param confirmText 弹窗确认按钮文案。
 * @param dismissText 弹窗取消按钮文案。
 * @param accent 图标徽章与确认按钮的强调色。
 * @param enabled 是否启用交互与正常态视觉。
 * @param trailing 自定义右侧内容；为 `null` 时展示默认编辑图标与可选摘要尾标。
 */
@Composable
fun KlickEditTextPreferenceRow(
    title: String,
    icon: ImageVector,
    value: String,
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
    subtitle: String? = null,
    placeholder: String? = null,
    inputLabel: String? = null,
    supportingText: String? = null,
    emptySummary: String? = null,
    summaryFormatter: ((String) -> String)? = null,
    validator: ((String) -> String?)? = null,
    trimOnConfirm: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    dialogTitle: String = title,
    confirmText: String? = null,
    dismissText: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    var dialogVisible by remember { mutableStateOf(false) }
    var draftValue by remember { mutableStateOf(value) }

    LaunchedEffect(enabled) {
        if (!enabled) {
            dialogVisible = false
        }
    }

    val resolvedEmptySummary = emptySummary ?: placeholder ?: stringResource(R.string.klick_not_set)
    val resolvedSummary = resolveKlickEditTextSummary(
        value = value,
        emptySummary = resolvedEmptySummary,
        summaryFormatter = summaryFormatter,
    )
    val hasStaticSubtitle = !subtitle.isNullOrBlank()
    val rowSubtitle = if (hasStaticSubtitle) subtitle else resolvedSummary

    val candidateValue = resolveKlickEditTextSubmitValue(draftValue, trimOnConfirm)
    val validation = resolveKlickEditTextValidation(candidateValue, validator)

    fun dismissDialog() {
        dialogVisible = false
        onDismiss?.invoke()
    }

    fun submitDraft() {
        if (validation.isValid) {
            dialogVisible = false
            onConfirm(candidateValue)
        }
    }

    KlickSettingRow(
        title = title,
        icon = icon,
        modifier = modifier,
        accent = accent,
        subtitle = rowSubtitle,
        onClick = if (enabled) {
            {
                draftValue = value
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
                    summary = resolvedSummary,
                    showSummaryInTrailing = hasStaticSubtitle,
                    enabled = enabled,
                    trailingIcon = KlickIcons.Edit,
                )
            }
        },
    )

    KlickAlertDialog(
        visible = dialogVisible && enabled,
        onDismissRequest = ::dismissDialog,
        title = dialogTitle,
        confirmText = confirmText ?: stringResource(R.string.klick_confirm),
        dismissText = dismissText ?: stringResource(R.string.klick_cancel),
        confirmEnabled = validation.isValid,
        onConfirm = ::submitDraft,
        icon = icon,
        iconAccent = accent,
        confirmVariant = KlickButtonVariant.Accent,
        confirmAccent = accent,
    ) {
        KlickTextField(
            value = draftValue,
            onValueChange = { draftValue = it },
            modifier = Modifier.fillMaxWidth(),
            label = inputLabel,
            placeholder = placeholder,
            supportingText = validation.errorMessage ?: supportingText,
            isError = !validation.isValid,
            singleLine = singleLine,
            maxLines = maxLines,
            keyboardOptions = if (singleLine && keyboardOptions.imeAction == ImeAction.Unspecified) {
                keyboardOptions.copy(imeAction = ImeAction.Done)
            } else {
                keyboardOptions
            },
            keyboardActions = KeyboardActions(
                onDone = { submitDraft() },
            ),
            visualTransformation = visualTransformation,
        )
    }
}

@Preview(name = "KlickEditTextPreferenceRow Light", showBackground = true)
@Composable
private fun KlickEditTextPreferenceRowLightPreview() {
    KlickEditTextPreferenceRowPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickEditTextPreferenceRow Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickEditTextPreferenceRowDarkPreview() {
    KlickEditTextPreferenceRowPreviewContent(darkTheme = true)
}

@Composable
private fun KlickEditTextPreferenceRowPreviewContent(darkTheme: Boolean) {
    var prefix by remember { mutableStateOf("klick_export") }

    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickEditTextPreferenceRow(
                title = "导出文件名前缀",
                icon = KlickIcons.Description,
                value = prefix,
                placeholder = "请输入前缀，如 klick_export",
                supportingText = "仅支持字母、数字与下划线",
                validator = { text ->
                    when {
                        text.isBlank() -> "前缀不能为空"
                        !text.all { it.isLetterOrDigit() || it == '_' } -> "仅允许字母、数字和下划线"
                        else -> null
                    }
                },
                trimOnConfirm = true,
                onConfirm = { prefix = it },
                accent = KlickAccent.Blue,
            )
            KlickEditTextPreferenceRow(
                title = "服务端地址（禁用态）",
                icon = KlickIcons.Info,
                value = "https://api.klick.local",
                onConfirm = {},
                accent = KlickAccent.Purple,
                enabled = false,
            )
        }
    }
}
