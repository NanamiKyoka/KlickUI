package com.nanami.klickui.components.display

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanami.klickui.R
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme
import java.util.Locale

enum class KlickAvatarSize(val size: Dp) {
    ExtraSmall(24.dp),
    Small(32.dp),
    Medium(40.dp),
    Large(52.dp),
    ExtraLarge(64.dp),
}

enum class KlickAvatarShape {
    Circle,
    RoundedSquare,
}

@Immutable
data class KlickAvatarItem(
    val id: String,
    val name: String? = null,
    val accent: KlickAccent? = null,
    val fallbackIcon: ImageVector = KlickIcons.Person,
    val contentDescription: String? = null,
)

@Immutable
internal data class KlickAvatarGroupLayout(
    val visibleCount: Int,
    val overflowCount: Int,
)

private val KlickAvatarHashAccents: List<KlickAccent> = listOf(
    KlickAccent.Yellow,
    KlickAccent.Coral,
    KlickAccent.Mint,
    KlickAccent.Blue,
    KlickAccent.Purple,
    KlickAccent.ElectricPurple,
)

internal fun resolveKlickAvatarAccent(seed: String?): KlickAccent {
    val normalized = seed?.trim()?.lowercase(Locale.ROOT)
    if (normalized.isNullOrEmpty()) return KlickAccent.Primary
    var hash = 0x811C9DC5.toInt()
    for (i in normalized.indices) {
        hash = hash xor normalized[i].code
        hash *= 0x01000193
    }
    val index = (hash.toLong() and 0xFFFFFFFFL) % KlickAvatarHashAccents.size.toLong()
    return KlickAvatarHashAccents[index.toInt()]
}

private fun extractCodePoints(text: String, maxCount: Int): String {
    if (text.isEmpty() || maxCount <= 0) return ""
    val sb = StringBuilder()
    var index = 0
    var collected = 0
    while (index < text.length && collected < maxCount) {
        val cp = Character.codePointAt(text, index)
        sb.appendCodePoint(cp)
        index += Character.charCount(cp)
        collected++
    }
    return sb.toString()
}

private fun isAvatarDelimiter(ch: Char): Boolean =
    ch.isWhitespace() || ch == '-' || ch == '_' || ch == '.' || ch == '/' || ch == ','

internal fun resolveKlickAvatarInitials(
    name: String?,
    maxChars: Int = 2,
): String? {
    val trimmed = name?.trim() ?: return null
    if (trimmed.isEmpty()) return null
    val safeMax = maxChars.coerceAtLeast(1)

    val tokens = mutableListOf<String>()
    val current = StringBuilder()
    for (ch in trimmed) {
        if (isAvatarDelimiter(ch)) {
            if (current.isNotEmpty()) {
                tokens.add(current.toString())
                current.setLength(0)
            }
        } else {
            current.append(ch)
        }
    }
    if (current.isNotEmpty()) {
        tokens.add(current.toString())
    }
    if (tokens.isEmpty()) return null

    val raw = if (tokens.size >= 2 && safeMax >= 2) {
        extractCodePoints(tokens.first(), 1) + extractCodePoints(tokens.last(), 1)
    } else {
        extractCodePoints(tokens.first(), safeMax)
    }
    val result = raw.uppercase(Locale.ROOT).trim()
    return result.takeIf { it.isNotEmpty() }
}

internal fun resolveKlickAvatarGroupLayout(
    totalCount: Int,
    maxVisible: Int,
): KlickAvatarGroupLayout {
    val safeTotal = totalCount.coerceAtLeast(0)
    if (safeTotal == 0) return KlickAvatarGroupLayout(visibleCount = 0, overflowCount = 0)
    val safeMax = maxVisible.coerceAtLeast(0)
    if (safeMax == 0) return KlickAvatarGroupLayout(visibleCount = 0, overflowCount = safeTotal)
    return if (safeTotal <= safeMax) {
        KlickAvatarGroupLayout(visibleCount = safeTotal, overflowCount = 0)
    } else {
        KlickAvatarGroupLayout(visibleCount = safeMax, overflowCount = safeTotal - safeMax)
    }
}

internal fun resolveKlickAvatarGroupOverlapDp(
    overlap: Dp,
    avatarSize: Dp,
): Dp {
    val safeAvatar = avatarSize.coerceAtLeast(0.dp)
    val maxOverlap = safeAvatar * 0.6f
    return overlap.coerceIn(0.dp, maxOverlap)
}

@Composable
private fun resolveAvatarShape(
    avatarShape: KlickAvatarShape,
    size: KlickAvatarSize,
): Shape = when (avatarShape) {
    KlickAvatarShape.Circle -> CircleShape
    KlickAvatarShape.RoundedSquare -> when (size) {
        KlickAvatarSize.ExtraSmall -> RoundedCornerShape(6.dp)
        KlickAvatarSize.Small -> RoundedCornerShape(8.dp)
        KlickAvatarSize.Medium -> KlickTheme.shapes.small
        KlickAvatarSize.Large -> RoundedCornerShape(12.dp)
        KlickAvatarSize.ExtraLarge -> KlickTheme.shapes.medium
    }
}

private fun resolveAvatarIconSize(size: KlickAvatarSize): Dp = when (size) {
    KlickAvatarSize.ExtraSmall -> 14.dp
    KlickAvatarSize.Small -> 18.dp
    KlickAvatarSize.Medium -> 22.dp
    KlickAvatarSize.Large -> 28.dp
    KlickAvatarSize.ExtraLarge -> 34.dp
}

private fun resolveAvatarTextSizeSp(size: KlickAvatarSize, charCount: Int): Float {
    val base = when (size) {
        KlickAvatarSize.ExtraSmall -> 10f
        KlickAvatarSize.Small -> 12f
        KlickAvatarSize.Medium -> 14f
        KlickAvatarSize.Large -> 18f
        KlickAvatarSize.ExtraLarge -> 22f
    }
    return if (charCount >= 3) base * 0.78f else base
}

@Composable
fun KlickAvatar(
    modifier: Modifier = Modifier,
    name: String? = null,
    size: KlickAvatarSize = KlickAvatarSize.Medium,
    avatarShape: KlickAvatarShape = KlickAvatarShape.Circle,
    accent: KlickAccent? = null,
    backgroundColor: Color? = null,
    contentColor: Color? = null,
    borderColor: Color? = null,
    fallbackIcon: ImageVector = KlickIcons.Person,
    contentDescription: String? = null,
    shadowEnabled: Boolean = false,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    badge: (@Composable () -> Unit)? = null,
    badgeAlignment: Alignment = Alignment.BottomEnd,
    badgeOffset: DpOffset = DpOffset.Zero,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    val colors = KlickTheme.colors
    val elevation = KlickTheme.elevation
    val shape = resolveAvatarShape(avatarShape = avatarShape, size = size)
    val resolvedAccent = accent ?: resolveKlickAvatarAccent(name)
    val resolvedBg = if (enabled) {
        backgroundColor ?: resolvedAccent.resolve(colors)
    } else {
        colors.disabledContainer
    }
    val resolvedFg = if (enabled) {
        contentColor ?: colors.contentColorFor(resolvedBg)
    } else {
        colors.onSurfaceDisabled
    }
    val resolvedBorder = if (enabled) {
        borderColor ?: colors.borderColorFor(resolvedBg)
    } else {
        colors.outlineDisabled
    }
    val borderWidth = if (size == KlickAvatarSize.ExtraSmall) 1.dp else elevation.borderWidth
    val maxInitialChars = if (size == KlickAvatarSize.ExtraSmall) 1 else 2
    val initials = if (content == null) resolveKlickAvatarInitials(name, maxChars = maxInitialChars) else null
    val fallbackDesc = stringResource(R.string.klick_avatar_default_desc)
    val resolvedDescription = contentDescription ?: name?.trim()?.takeIf { it.isNotEmpty() } ?: fallbackDesc

    val avatarBody: @Composable (Modifier) -> Unit = { bodyModifier ->
        val innerContent: @Composable BoxScope.() -> Unit = {
            if (content != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                    contentAlignment = Alignment.Center,
                    content = content,
                )
            } else if (initials != null) {
                BasicText(
                    text = initials,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    style = TextStyle(
                        color = resolvedFg,
                        fontSize = resolveAvatarTextSizeSp(size, initials.length).sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
                )
            } else {
                KlickIcon(
                    imageVector = fallbackIcon,
                    contentDescription = null,
                    tint = resolvedFg,
                    modifier = Modifier.size(resolveAvatarIconSize(size)),
                )
            }
        }

        if (onClick != null || shadowEnabled) {
            KlickSurface(
                modifier = bodyModifier
                    .size(size.size)
                    .semantics(mergeDescendants = true) {
                        this.contentDescription = resolvedDescription
                        if (!enabled) disabled()
                    },
                shape = shape,
                backgroundColor = resolvedBg,
                contentColor = resolvedFg,
                borderColor = resolvedBorder,
                borderWidth = borderWidth,
                shadowEnabled = shadowEnabled && enabled,
                enabled = enabled,
                onClick = onClick,
                role = if (onClick != null) Role.Button else null,
                contentPadding = PaddingValues(0.dp),
                contentAlignment = Alignment.Center,
                content = innerContent,
            )
        } else {
            Box(
                modifier = bodyModifier
                    .size(size.size)
                    .background(color = resolvedBg, shape = shape)
                    .border(width = borderWidth, color = resolvedBorder, shape = shape)
                    .clip(shape)
                    .semantics(mergeDescendants = true) {
                        this.contentDescription = resolvedDescription
                        if (!enabled) disabled()
                    },
                contentAlignment = Alignment.Center,
                content = innerContent,
            )
        }
    }

    if (badge != null) {
        KlickBadgeBox(
            badge = badge,
            modifier = modifier,
            alignment = badgeAlignment,
            offset = badgeOffset,
        ) {
            avatarBody(Modifier)
        }
    } else {
        avatarBody(modifier)
    }
}

@Composable
fun KlickAvatarGroup(
    avatars: List<KlickAvatarItem>,
    modifier: Modifier = Modifier,
    maxVisible: Int = 4,
    size: KlickAvatarSize = KlickAvatarSize.Medium,
    avatarShape: KlickAvatarShape = KlickAvatarShape.Circle,
    overlap: Dp = 10.dp,
    ringColor: Color = KlickTheme.colors.surface,
    ringWidth: Dp = 2.dp,
    overflowAccent: KlickAccent = KlickAccent.Primary,
    onOverflowClick: (() -> Unit)? = null,
    avatarContent: (@Composable BoxScope.(KlickAvatarItem) -> Unit)? = null,
) {
    val layout = resolveKlickAvatarGroupLayout(totalCount = avatars.size, maxVisible = maxVisible)
    if (layout.visibleCount == 0 && layout.overflowCount == 0) return

    val colors = KlickTheme.colors
    val density = LocalDensity.current
    val safeRingWidth = ringWidth.coerceAtLeast(0.dp)
    val clampedOverlap = resolveKlickAvatarGroupOverlapDp(overlap = overlap, avatarSize = size.size)
    val ringShape = resolveAvatarShape(avatarShape = avatarShape, size = size)
    val avatarSizePx = with(density) { size.size.roundToPx() }
    val overlapPx = with(density) { clampedOverlap.roundToPx() }
    val stepPx = (avatarSizePx - overlapPx).coerceAtLeast(1)

    val visibleItems = avatars.take(layout.visibleCount)
    val overflowDesc = if (layout.overflowCount > 0) {
        stringResource(R.string.klick_avatar_more_desc, layout.overflowCount)
    } else {
        null
    }

    Layout(
        modifier = modifier,
        content = {
            visibleItems.forEach { item ->
                Box(
                    modifier = Modifier
                        .background(color = ringColor, shape = ringShape)
                        .padding(safeRingWidth),
                    contentAlignment = Alignment.Center,
                ) {
                    KlickAvatar(
                        name = item.name,
                        size = size,
                        avatarShape = avatarShape,
                        accent = item.accent,
                        fallbackIcon = item.fallbackIcon,
                        contentDescription = item.contentDescription,
                        content = avatarContent?.let { renderer -> { renderer(item) } },
                    )
                }
            }

            if (layout.overflowCount > 0) {
                val overflowText = "+${layout.overflowCount}"
                val overflowBg = overflowAccent.resolve(colors)
                val overflowFg = colors.contentColorFor(overflowBg)
                val overflowBorder = colors.borderColorFor(overflowBg)
                Box(
                    modifier = Modifier
                        .background(color = ringColor, shape = ringShape)
                        .padding(safeRingWidth),
                    contentAlignment = Alignment.Center,
                ) {
                    KlickAvatar(
                        size = size,
                        avatarShape = avatarShape,
                        backgroundColor = overflowBg,
                        contentColor = overflowFg,
                        borderColor = overflowBorder,
                        contentDescription = overflowDesc,
                        onClick = onOverflowClick,
                    ) {
                        BasicText(
                            text = overflowText,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            style = TextStyle(
                                color = overflowFg,
                                fontSize = resolveAvatarTextSizeSp(size, overflowText.length).sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            ),
                        )
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.map { it.measure(looseConstraints) }
        if (placeables.isEmpty()) {
            return@Layout layout(0, 0) {}
        }
        val itemWidth = placeables.first().width
        val itemHeight = placeables.maxOf { it.height }
        val totalWidth = (itemWidth + (placeables.size - 1) * stepPx).coerceAtLeast(itemWidth)

        layout(totalWidth, itemHeight) {
            placeables.forEachIndexed { index, placeable ->
                val x = if (layoutDirection == LayoutDirection.Rtl) {
                    totalWidth - placeable.width - index * stepPx
                } else {
                    index * stepPx
                }
                val y = ((itemHeight - placeable.height) / 2).coerceAtLeast(0)
                placeable.placeRelative(x = x, y = y, zIndex = index.toFloat())
            }
        }
    }
}

@Preview(name = "KlickAvatar Light", showBackground = true)
@Composable
private fun KlickAvatarLightPreview() {
    KlickAvatarPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickAvatar Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickAvatarDarkPreview() {
    KlickAvatarPreviewContent(darkTheme = true)
}

@Composable
private fun KlickAvatarPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        val sampleMembers = listOf(
            KlickAvatarItem("1", "Nanami Kyoka"),
            KlickAvatarItem("2", "七海"),
            KlickAvatarItem("3", "Alice Chen"),
            KlickAvatarItem("4", "Bob Lin"),
            KlickAvatarItem("5", "Carol Wu"),
            KlickAvatarItem("6", "David Park"),
        )
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KlickAvatar(name = "Nanami", size = KlickAvatarSize.ExtraSmall)
                KlickAvatar(name = "Alice Chen", size = KlickAvatarSize.Small)
                KlickAvatar(
                    name = "七海",
                    size = KlickAvatarSize.Medium,
                    badge = { KlickBadge(tone = KlickBadgeTone.Success) },
                )
                KlickAvatar(
                    name = "Bob Lin",
                    size = KlickAvatarSize.Large,
                    avatarShape = KlickAvatarShape.RoundedSquare,
                    shadowEnabled = true,
                    onClick = {},
                )
                KlickAvatar(size = KlickAvatarSize.ExtraLarge)
            }
            KlickAvatarGroup(
                avatars = sampleMembers,
                maxVisible = 4,
                size = KlickAvatarSize.Medium,
                ringColor = KlickTheme.colors.canvas,
            )
        }
    }
}
