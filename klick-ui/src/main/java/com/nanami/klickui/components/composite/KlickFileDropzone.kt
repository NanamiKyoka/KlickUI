package com.nanami.klickui.components.composite

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.KlickIconBadge
import com.nanami.klickui.components.KlickIconButton
import com.nanami.klickui.components.KlickStatusBadge
import com.nanami.klickui.components.KlickSurface
import com.nanami.klickui.components.KlickText
import com.nanami.klickui.components.KlickTextStyle
import com.nanami.klickui.components.klickHardShadowOverflow
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickMotion
import com.nanami.klickui.theme.KlickTheme

@Immutable
data class KlickSelectedFile(
    val name: String,
    val sizeLabel: String,
    val typeTag: String,
)

@Composable
fun KlickFileDropzone(
    selectedFile: KlickSelectedFile?,
    onPickFile: () -> Unit,
    onClearFile: () -> Unit,
    modifier: Modifier = Modifier,
    emptyTitle: String? = null,
    emptyAccent: KlickAccent = KlickAccent.Blue,
    selectedAccent: KlickAccent = KlickAccent.Mint,
    dashed: Boolean = true,
    enabled: Boolean = true,
) {
    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val elevation = KlickTheme.elevation
    val resolvedEmptyTitle = emptyTitle ?: stringResource(R.string.klick_import_file)
    val clearFileDescription = stringResource(R.string.klick_clear_file)

    AnimatedContent(
        targetState = selectedFile,
        modifier = modifier
            .fillMaxWidth()
            .klickHardShadowOverflow(elevation.shadowOffset),
        transitionSpec = {
            fadeIn(animationSpec = KlickMotion.surfaceEnterSpec()) togetherWith
                fadeOut(animationSpec = KlickMotion.surfaceExitSpec())
        },
        label = "klickFileDropzone",
    ) { file ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .absolutePadding(
                    right = elevation.shadowOffset,
                    bottom = elevation.shadowOffset,
                ),
        ) {
            if (file == null) {
                val dashedOutlineModifier = if (dashed) {
                    Modifier.drawBehind {
                        val strokePx = elevation.borderWidth.toPx()
                        val dashPx = 8.dp.toPx()
                        val gapPx = 6.dp.toPx()
                        val radiusPx = 14.dp.toPx()
                        drawRoundRect(
                            color = colors.outline,
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                            style = Stroke(
                                width = strokePx,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, gapPx), 0f),
                            ),
                        )
                    }
                } else {
                    Modifier
                }

                KlickSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 136.dp)
                        .then(dashedOutlineModifier),
                    shape = KlickTheme.shapes.medium,
                    backgroundColor = if (enabled) colors.surface else colors.disabledContainer,
                    contentColor = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                    borderColor = if (enabled) colors.outline else colors.outlineDisabled,
                    borderWidth = if (dashed) 0.dp else elevation.borderWidth,
                    shadowEnabled = enabled,
                    enabled = enabled,
                    onClick = onPickFile,
                    role = Role.Button,
                    contentPadding = PaddingValues(spacing.gutterLg),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        KlickIconBadge(
                            icon = KlickIcons.UploadFile,
                            accent = emptyAccent,
                            backgroundColor = if (enabled) emptyAccent.resolve(colors) else colors.surface,
                            iconTint = if (enabled) {
                                colors.badgeIconColorFor(emptyAccent.resolve(colors))
                            } else {
                                colors.onSurfaceDisabled
                            },
                            size = 44.dp,
                            iconSize = 22.dp,
                        )
                        Spacer(modifier = Modifier.height(spacing.gutterSm))
                        KlickText(
                            text = resolvedEmptyTitle,
                            style = KlickTextStyle.TitleMedium,
                            color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = KlickTheme.shapes.medium,
                    backgroundColor = colors.surface,
                    borderColor = colors.outline,
                    shadowEnabled = enabled,
                    enabled = enabled,
                    contentPadding = PaddingValues(spacing.gutterLg),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KlickIconBadge(
                            icon = KlickIcons.Description,
                            accent = selectedAccent,
                            size = 44.dp,
                            iconSize = 22.dp,
                        )
                        Spacer(modifier = Modifier.width(spacing.gutterMd))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(spacing.gutterXs),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                            ) {
                                KlickStatusBadge(
                                    text = file.typeTag,
                                    accent = selectedAccent,
                                )
                                KlickText(
                                    text = file.sizeLabel,
                                    style = KlickTextStyle.LabelSmall,
                                    muted = true,
                                    maxLines = 1,
                                )
                            }
                            KlickText(
                                text = file.name,
                                style = KlickTextStyle.TitleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(spacing.gutterSm))
                        KlickIconButton(
                            icon = KlickIcons.Close,
                            contentDescription = clearFileDescription,
                            size = 34.dp,
                            iconSize = 18.dp,
                            backgroundColor = colors.surfaceSubtle,
                            enabled = enabled,
                            onClick = onClearFile,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "KlickFileDropzone Light", showBackground = true)
@Composable
private fun KlickFileDropzoneLightPreview() {
    KlickFileDropzonePreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickFileDropzone Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickFileDropzoneDarkPreview() {
    KlickFileDropzonePreviewContent(darkTheme = true)
}

@Composable
private fun KlickFileDropzonePreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickFileDropzone(
                selectedFile = null,
                onPickFile = {},
                onClearFile = {},
            )
            KlickFileDropzone(
                selectedFile = KlickSelectedFile(
                    name = "design_tokens_v2.json",
                    sizeLabel = "128 KB",
                    typeTag = "JSON",
                ),
                onPickFile = {},
                onClearFile = {},
            )
        }
    }
}
