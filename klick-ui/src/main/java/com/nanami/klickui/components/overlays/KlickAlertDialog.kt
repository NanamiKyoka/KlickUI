package com.nanami.klickui.components.overlays

import android.content.res.Configuration
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.controls.KlickButtonVariant
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.foundation.klickHardShadowOverflow
import com.nanami.klickui.components.foundation.klickShadowSafeVerticalScroll
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

@Composable
fun KlickAlertDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    confirmText: String? = null,
    dismissText: String? = null,
    confirmEnabled: Boolean = true,
    onConfirm: () -> Unit,
    dismissOnClickOutside: Boolean = true,
    icon: ImageVector? = KlickIcons.Warning,
    iconAccent: KlickAccent = KlickAccent.Coral,
    confirmVariant: KlickButtonVariant = KlickButtonVariant.Destructive,
    confirmAccent: KlickAccent = KlickAccent.Primary,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    KlickAnimatedModalHost(
        visible = visible,
        onDismissRequest = onDismissRequest,
        dismissOnClickOutside = dismissOnClickOutside,
        contentAlignment = Alignment.Center,
    ) { animatingVisible ->
        val elevation = KlickTheme.elevation
        val scale by animateFloatAsState(
            targetValue = if (animatingVisible) 1f else 0.96f,
            animationSpec = if (animatingVisible) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
            label = "klickAlertScale",
        )
        val alpha by animateFloatAsState(
            targetValue = if (animatingVisible) 1f else 0f,
            animationSpec = if (animatingVisible) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
            label = "klickAlertAlpha",
        )
        val offsetY by animateDpAsState(
            targetValue = if (animatingVisible) 0.dp else 12.dp,
            animationSpec = if (animatingVisible) KlickMotion.modalEnterSpec() else KlickMotion.modalExitSpec(),
            label = "klickAlertOffsetY",
        )

        Box(
            modifier = Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = KlickTheme.spacing.gutterLg, vertical = KlickTheme.spacing.gutterLg)
                .widthIn(max = 380.dp)
                .heightIn(max = 560.dp)
                .fillMaxWidth()
                .klickHardShadowOverflow(elevation.shadowOffset)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                    translationY = offsetY.toPx()
                }
                .absolutePadding(
                    right = elevation.shadowOffset,
                    bottom = elevation.shadowOffset,
                )
                .pointerInput(Unit) {
                    detectTapGestures { }
                },
        ) {
            KlickAlertDialogContent(
                title = title,
                onDismissRequest = onDismissRequest,
                confirmText = confirmText,
                dismissText = dismissText,
                confirmEnabled = confirmEnabled,
                onConfirm = onConfirm,
                icon = icon,
                iconAccent = iconAccent,
                confirmVariant = confirmVariant,
                confirmAccent = confirmAccent,
                footer = footer,
                modifier = modifier,
                content = content,
            )
        }
    }
}

@Composable
internal fun KlickAlertDialogContent(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String? = null,
    dismissText: String? = null,
    confirmEnabled: Boolean = true,
    onConfirm: () -> Unit = onDismissRequest,
    icon: ImageVector? = KlickIcons.Warning,
    iconAccent: KlickAccent = KlickAccent.Coral,
    confirmVariant: KlickButtonVariant = KlickButtonVariant.Destructive,
    confirmAccent: KlickAccent = KlickAccent.Primary,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation

    KlickSurface(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                isTraversalGroup = true
                if (title.isNotBlank()) {
                    paneTitle = title
                }
            },
        shape = KlickTheme.shapes.medium,
        backgroundColor = colors.surfaceElevated,
        borderColor = colors.outline,
        contentPadding = PaddingValues(spacing.gutterLg),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) {
                    KlickIconBadge(
                        icon = icon,
                        accent = iconAccent,
                        size = 34.dp,
                        iconSize = 18.dp,
                        bordered = true,
                    )
                    Spacer(modifier = Modifier.width(spacing.gutterSm))
                }
                KlickText(
                    text = title,
                    style = KlickTextStyle.HeadlineMedium,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )
            }

            Spacer(modifier = Modifier.height(spacing.gutterMd))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .klickShadowSafeVerticalScroll(
                        state = rememberScrollState(),
                        shadowOffset = elevation.shadowOffset,
                    ),
                content = content,
            )
            Spacer(modifier = Modifier.height(spacing.gutterLg))

            KlickDialogFooterRow(
                onDismissRequest = onDismissRequest,
                actions = KlickDialogActions(
                    confirmText = confirmText,
                    dismissText = dismissText,
                    confirmEnabled = confirmEnabled,
                    confirmAccent = confirmAccent,
                    confirmVariant = confirmVariant,
                    onConfirm = onConfirm,
                ),
                footer = footer,
                defaultConfirmText = stringResource(R.string.klick_delete),
                defaultDismissText = stringResource(R.string.klick_keep),
            )
        }
    }
}

@Preview(name = "KlickAlertDialog Light", showBackground = true)
@Composable
private fun KlickAlertDialogLightPreview() {
    KlickAlertDialogPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickAlertDialog Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickAlertDialogDarkPreview() {
    KlickAlertDialogPreviewContent(darkTheme = true)
}

@Composable
private fun KlickAlertDialogPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
        ) {
            KlickAlertDialogContent(
                title = "警示确认弹窗",
                onDismissRequest = {},
            ) {
                KlickText(
                    text = "高风险操作使用珊瑚红破坏性确认按钮，并隐藏右上角关闭键。",
                    style = KlickTextStyle.BodyMedium,
                    muted = true,
                )
            }
        }
    }
}
