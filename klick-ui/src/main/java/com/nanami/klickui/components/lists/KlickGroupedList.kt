package com.nanami.klickui.components.lists

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.display.KlickIconBadge
import com.nanami.klickui.components.display.KlickStatusBadge
import com.nanami.klickui.components.foundation.KlickDivider
import com.nanami.klickui.components.foundation.KlickSectionHeader
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.preferences.KlickListPreferenceRow
import com.nanami.klickui.components.preferences.KlickSettingRow
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickColors
import com.nanami.klickui.theme.KlickTheme

@DslMarker
annotation class KlickGroupedListDsl

@KlickGroupedListDsl
interface KlickGroupedListScope {
    fun item(
        key: Any? = null,
        content: @Composable () -> Unit,
    )

    fun <T> items(
        items: List<T>,
        key: ((item: T) -> Any)? = null,
        itemContent: @Composable (item: T) -> Unit,
    )

    fun <T> itemsIndexed(
        items: List<T>,
        key: ((index: Int, item: T) -> Any)? = null,
        itemContent: @Composable (index: Int, item: T) -> Unit,
    )

    fun items(
        count: Int,
        key: ((index: Int) -> Any)? = null,
        itemContent: @Composable (index: Int) -> Unit,
    )
}

@Immutable
internal data class KlickGroupedListEntry(
    val key: Any?,
    val content: @Composable () -> Unit,
)

private data class KlickGroupedListPositionalKey(val index: Int)

internal class KlickGroupedListScopeImpl : KlickGroupedListScope {
    private val entries = mutableListOf<KlickGroupedListEntry>()

    override fun item(
        key: Any?,
        content: @Composable () -> Unit,
    ) {
        entries.add(KlickGroupedListEntry(key = key, content = content))
    }

    override fun <T> items(
        items: List<T>,
        key: ((item: T) -> Any)?,
        itemContent: @Composable (item: T) -> Unit,
    ) {
        items.forEach { item ->
            entries.add(
                KlickGroupedListEntry(
                    key = key?.invoke(item),
                    content = { itemContent(item) },
                ),
            )
        }
    }

    override fun <T> itemsIndexed(
        items: List<T>,
        key: ((index: Int, item: T) -> Any)?,
        itemContent: @Composable (index: Int, item: T) -> Unit,
    ) {
        items.forEachIndexed { index, item ->
            entries.add(
                KlickGroupedListEntry(
                    key = key?.invoke(index, item),
                    content = { itemContent(index, item) },
                ),
            )
        }
    }

    override fun items(
        count: Int,
        key: ((index: Int) -> Any)?,
        itemContent: @Composable (index: Int) -> Unit,
    ) {
        val safeCount = count.coerceAtLeast(0)
        for (index in 0 until safeCount) {
            entries.add(
                KlickGroupedListEntry(
                    key = key?.invoke(index),
                    content = { itemContent(index) },
                ),
            )
        }
    }

    fun build(): List<KlickGroupedListEntry> = entries.toList()
}

internal fun collectKlickGroupedListEntries(
    content: KlickGroupedListScope.() -> Unit,
): List<KlickGroupedListEntry> = KlickGroupedListScopeImpl().apply(content).build()

@Immutable
internal data class KlickGroupedRowContext(
    val containerColor: Color,
)

internal val LocalKlickGroupedRowContext = compositionLocalOf<KlickGroupedRowContext?> { null }

internal fun resolveKlickGroupedRowPressedColor(
    baseColor: Color,
    groupContainerColor: Color,
    colors: KlickColors,
    pressProgress: Float,
): Color {
    val clamped = pressProgress.coerceIn(0f, 1f)
    if (clamped <= 0f) return baseColor
    return if (baseColor == Color.Transparent) {
        val pressedTarget = if (groupContainerColor == colors.surfaceSubtle) {
            colors.onSurface.copy(alpha = if (colors.isDark) 0.08f else 0.06f)
        } else {
            colors.surfaceSubtle
        }
        lerp(Color.Transparent, pressedTarget, clamped)
    } else {
        val overlay = colors.contentColorFor(baseColor).copy(
            alpha = if (colors.isDark) 0.10f else 0.08f,
        )
        lerp(baseColor, overlay.compositeOver(baseColor), clamped)
    }
}

@Composable
fun KlickGroupedList(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    containerColor: Color = KlickTheme.colors.surface,
    showShadow: Boolean = true,
    shape: Shape = KlickTheme.shapes.medium,
    borderColor: Color = KlickTheme.colors.borderColorFor(containerColor),
    dividerStartPadding: Dp = 0.dp,
    dividerEndPadding: Dp = 0.dp,
    dividerThickness: Dp = 1.dp,
    dividerColor: Color = KlickTheme.colors.divider,
    titleTrailingContent: (@Composable () -> Unit)? = null,
    content: KlickGroupedListScope.() -> Unit,
) {
    val entries = collectKlickGroupedListEntries(content)
    if (entries.isEmpty() && title.isNullOrBlank() && footer.isNullOrBlank()) return

    val colors = KlickTheme.colors
    val spacing = KlickTheme.spacing
    val startPad = dividerStartPadding.coerceAtLeast(0.dp)
    val endPad = dividerEndPadding.coerceAtLeast(0.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
    ) {
        if (!title.isNullOrBlank()) {
            KlickSectionHeader(
                title = title,
                trailingContent = titleTrailingContent,
            )
        }

        if (entries.isNotEmpty()) {
            KlickSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = shape,
                backgroundColor = containerColor,
                contentColor = colors.contentColorFor(containerColor),
                borderColor = borderColor,
                shadowEnabled = showShadow,
                contentPadding = PaddingValues(0.dp),
            ) {
                CompositionLocalProvider(
                    LocalKlickGroupedRowContext provides KlickGroupedRowContext(containerColor = containerColor),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        entries.forEachIndexed { index, entry ->
                            key(entry.key ?: KlickGroupedListPositionalKey(index)) {
                                entry.content()
                            }
                            if (index < entries.lastIndex) {
                                KlickDivider(
                                    thickness = dividerThickness,
                                    color = dividerColor,
                                    modifier = Modifier.padding(start = startPad, end = endPad),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!footer.isNullOrBlank()) {
            KlickText(
                text = footer,
                style = KlickTextStyle.LabelSmall,
                color = colors.onSurfaceMuted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
            )
        }
    }
}

@Preview(name = "KlickGroupedList Light", showBackground = true)
@Composable
private fun KlickGroupedListLightPreview() {
    KlickGroupedListPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickGroupedList Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickGroupedListDarkPreview() {
    KlickGroupedListPreviewContent(darkTheme = true)
}

@Composable
private fun KlickGroupedListPreviewContent(darkTheme: Boolean) {
    var autoCache by remember { mutableStateOf(true) }
    var format by remember { mutableStateOf("WebP 高效") }

    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KlickGroupedList(
                title = "导出与缓存设置",
                footer = "分隔线默认对齐图标右侧，混合开关行、偏好行与普通列表行。",
                dividerStartPadding = 64.dp,
            ) {
                item(key = "auto_cache") {
                    KlickSettingRow(
                        title = "自动离线缓存",
                        subtitle = "仅在 Wi-Fi 下预加载下一话",
                        icon = KlickIcons.Download,
                        accent = KlickAccent.Mint,
                    ) {
                        KlickSwitch(
                            checked = autoCache,
                            onCheckedChange = { autoCache = it },
                            checkedAccent = KlickAccent.Mint,
                        )
                    }
                }
                item(key = "export_format") {
                    KlickListPreferenceRow(
                        title = "默认导出格式",
                        icon = KlickIcons.Layers,
                        options = listOf("PNG 无损", "WebP 高效", "JPEG 标准"),
                        selectedOption = format,
                        onOptionSelected = { format = it },
                        accent = KlickAccent.Yellow,
                    )
                }
                item(key = "clear_cache") {
                    KlickListItem(
                        headline = "清理本地缓存",
                        supportingText = "当前占用 128 MB",
                        leading = {
                            KlickIconBadge(
                                icon = KlickIcons.Delete,
                                accent = KlickAccent.Coral,
                                size = 36.dp,
                                iconSize = 20.dp,
                            )
                        },
                        trailing = {
                            KlickStatusBadge(text = "可清理", accent = KlickAccent.Coral)
                        },
                        onClick = {},
                    )
                }
            }
        }
    }
}
