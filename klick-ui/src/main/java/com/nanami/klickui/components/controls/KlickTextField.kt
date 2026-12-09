package com.nanami.klickui.components.controls

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.LocalKlickContentColor

@Composable
fun KlickTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()

    val targetBorderColor = when {
        !enabled -> colors.outlineDisabled
        isError -> colors.error
        isFocused -> colors.outlineFocus
        else -> colors.outline
    }
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = KlickMotion.stateSwitchSpec(),
        label = "klickTextFieldBorder",
    )
    val containerColor = if (enabled) colors.surface else colors.disabledContainer
    val textColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
    ) {
        if (!label.isNullOrBlank()) {
            KlickText(
                text = label,
                style = KlickTextStyle.LabelMedium,
                color = if (isError) colors.error else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        KlickSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = KlickTheme.shapes.medium,
            backgroundColor = containerColor,
            contentColor = textColor,
            borderColor = borderColor,
            shadowEnabled = enabled,
            pressed = isFocused && enabled,
            pressTranslation = KlickTheme.elevation.searchFocusTranslation,
            enabled = enabled,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    CompositionLocalProvider(
                        LocalKlickContentColor provides if (isFocused && enabled) colors.onSurface else colors.onSurfaceMuted,
                    ) {
                        leadingIcon()
                    }
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = enabled,
                        readOnly = readOnly,
                        textStyle = KlickTheme.typography.bodyMedium.copy(color = textColor),
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        singleLine = singleLine,
                        maxLines = maxLines,
                        visualTransformation = visualTransformation,
                        interactionSource = resolvedInteraction,
                        cursorBrush = SolidColor(colors.outlineFocus),
                        decorationBox = { innerTextField ->
                            if (value.isEmpty() && !placeholder.isNullOrEmpty()) {
                                KlickText(
                                    text = placeholder,
                                    style = KlickTextStyle.BodyMedium,
                                    color = colors.onSurfaceMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            innerTextField()
                        },
                    )
                }

                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                    CompositionLocalProvider(LocalKlickContentColor provides colors.onSurfaceMuted) {
                        trailingIcon()
                    }
                }
            }
        }

        if (!supportingText.isNullOrBlank()) {
            KlickText(
                text = supportingText,
                style = KlickTextStyle.LabelSmall,
                color = if (isError) colors.error else colors.onSurfaceMuted,
            )
        }
    }
}

@Preview(name = "KlickTextField Light", showBackground = true)
@Composable
private fun KlickTextFieldLightPreview() {
    KlickTextFieldPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickTextField Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickTextFieldDarkPreview() {
    KlickTextFieldPreviewContent(darkTheme = true)
}

@Composable
private fun KlickTextFieldPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickTextField(
                value = "1920 × 1080",
                onValueChange = {},
                label = "目标分辨率",
                supportingText = "支持自定义宽高尺寸",
            )
            KlickTextField(
                value = "invalid",
                onValueChange = {},
                label = "输出质量",
                isError = true,
                supportingText = "请输入 1–100 的整数",
            )
            KlickTextField(
                value = "",
                onValueChange = {},
                placeholder = "已锁定当前预设",
                enabled = false,
            )
        }
    }
}
