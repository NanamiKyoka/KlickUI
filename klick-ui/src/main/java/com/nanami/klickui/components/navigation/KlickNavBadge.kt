package com.nanami.klickui.components.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.nanami.klickui.R
import com.nanami.klickui.components.display.KlickBadge
import com.nanami.klickui.components.display.KlickBadgeBox
import com.nanami.klickui.components.display.KlickBadgeTone
import com.nanami.klickui.components.display.formatKlickBadgeCount
import com.nanami.klickui.components.foundation.KlickIcon

@Immutable
sealed interface KlickNavBadge {
    @Immutable
    data object None : KlickNavBadge

    @Immutable
    data class Dot(
        val tone: KlickBadgeTone = KlickBadgeTone.Error,
    ) : KlickNavBadge

    @Immutable
    data class Count(
        val count: Int,
        val maxCount: Int = 99,
        val tone: KlickBadgeTone = KlickBadgeTone.Error,
    ) : KlickNavBadge
}

@Immutable
internal data class KlickNavBadgeSpec(
    val visible: Boolean,
    val count: Int? = null,
    val maxCount: Int = 99,
    val tone: KlickBadgeTone = KlickBadgeTone.Error,
)

internal fun resolveKlickNavBadgeSpec(badge: KlickNavBadge): KlickNavBadgeSpec = when (badge) {
    KlickNavBadge.None -> KlickNavBadgeSpec(visible = false)
    is KlickNavBadge.Dot -> KlickNavBadgeSpec(
        visible = true,
        count = null,
        tone = badge.tone,
    )
    is KlickNavBadge.Count -> KlickNavBadgeSpec(
        visible = badge.count > 0,
        count = if (badge.count > 0) badge.count else null,
        maxCount = badge.maxCount.coerceAtLeast(1),
        tone = badge.tone,
    )
}

internal fun resolveKlickNavBadgeEndReserve(spec: KlickNavBadgeSpec): Dp {
    if (!spec.visible) return 0.dp
    val count = spec.count ?: return 4.dp
    val formattedLength = formatKlickBadgeCount(count = count, maxCount = spec.maxCount).length
    return when {
        formattedLength <= 1 -> 10.dp
        formattedLength == 2 -> 13.dp
        else -> 17.dp
    }
}

@Composable
internal fun resolveKlickNavBadgeStateDescription(badge: KlickNavBadge): String? {
    val spec = resolveKlickNavBadgeSpec(badge)
    if (!spec.visible) return null
    val count = spec.count
    return if (count == null) {
        stringResource(R.string.klick_badge_dot_desc)
    } else {
        stringResource(
            R.string.klick_badge_count_desc,
            formatKlickBadgeCount(count = count, maxCount = spec.maxCount),
        )
    }
}

@Composable
internal fun KlickNavBadgedIcon(
    icon: ImageVector,
    contentDescription: String?,
    tint: Color,
    badge: KlickNavBadge,
    reserveHorizontalOverflow: Boolean,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp,
) {
    val badgeSpec = resolveKlickNavBadgeSpec(badge)
    var lastVisibleSpec by remember { mutableStateOf<KlickNavBadgeSpec?>(null) }
    if (badgeSpec.visible) {
        lastVisibleSpec = badgeSpec
    }
    val displaySpec = if (badgeSpec.visible) badgeSpec else lastVisibleSpec
    val endReserve = if (reserveHorizontalOverflow) resolveKlickNavBadgeEndReserve(badgeSpec) else 0.dp
    val isCountBadge = displaySpec?.count != null
    val badgeOffset = if (isCountBadge) DpOffset(3.dp, (-1).dp) else DpOffset(1.dp, 0.dp)

    Box(
        modifier = modifier.padding(end = endReserve),
        contentAlignment = Alignment.Center,
    ) {
        KlickBadgeBox(
            visible = badgeSpec.visible,
            alignment = Alignment.TopEnd,
            offset = badgeOffset,
            badge = {
                val activeSpec = displaySpec
                if (activeSpec != null) {
                    KlickBadge(
                        count = activeSpec.count,
                        maxCount = activeSpec.maxCount,
                        tone = activeSpec.tone,
                        showBorder = true,
                    )
                }
            },
        ) {
            KlickIcon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}
