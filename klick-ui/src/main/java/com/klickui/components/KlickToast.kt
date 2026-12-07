package com.klickui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.klickui.modifier.klickSurface
import com.klickui.theme.KlickMotion
import com.klickui.theme.KlickTheme

@Composable
fun KlickToast(
    message: String?,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = KlickTheme.colors
    val backgroundColor = if (colors.isDark) colors.accentYellow else colors.primary
    val contentColor = if (colors.isDark) colors.onAccent else colors.onPrimary
    val borderColor = if (colors.isDark) colors.outlineAccent else colors.outline

    AnimatedVisibility(
        visible = visible && !message.isNullOrEmpty(),
        modifier = modifier,
        enter = fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) +
            slideInVertically(animationSpec = KlickMotion.surfaceEnterSpec()) { it / 2 },
        exit = fadeOut(animationSpec = KlickMotion.pressSpec()) +
            slideOutVertically(animationSpec = KlickMotion.pressSpec()) { it / 2 },
    ) {
        Box(
            modifier = Modifier
                .klickSurface(
                    shape = KlickTheme.shapes.pill,
                    backgroundColor = backgroundColor,
                    borderColor = borderColor,
                )
                .padding(horizontal = KlickTheme.spacing.gutterLg, vertical = KlickTheme.spacing.gutterSm),
        ) {
            KlickText(
                text = message.orEmpty(),
                style = KlickTextStyle.LabelMedium,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Preview(name = "KlickToast Light", showBackground = true)
@Composable
private fun KlickToastLightPreview() {
    KlickTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickToast(message = "已打开：计算器", visible = true)
        }
    }
}

@Preview(
    name = "KlickToast Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickToastDarkPreview() {
    KlickTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickToast(message = "已打开：计算器", visible = true)
        }
    }
}
