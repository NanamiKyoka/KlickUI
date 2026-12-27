# KlickUI — Display (`com.nanami.klickui.components.display`)

## Disambiguation

### Badges (`KlickBadge` vs `KlickStatusBadge` vs `KlickIconBadge`)
| Component | Role | Color API | Border / Shadow | Auto-hides `count <= 0`? |
| :--- | :--- | :--- | :--- | :--- |
| `KlickBadge` (+ `KlickBadgeBox`) | Corner notification dot / compact count or short tag anchored on an icon/button | `KlickBadgeTone` (`Error`, `Primary`, `Success`, `Warning`, `Info`, `Neutral`), animated | `showBorder = true`, no shadow | **No** (renders `"0"` — gate via `KlickBadgeBox(visible = count > 0)`) |
| `KlickStatusBadge` | Inline status chip (`text`) or count pill (`count`) inside cards/rows | Text: `backgroundColor` > `accent` > `surface`; Count: `KlickAccent` (def `Coral`) | Always bordered, `shadowEnabled = false` | **No** (renders `"0"`) |
| `KlickIconBadge` | Square/rounded icon-only badge container (`40.dp` default) | `backgroundColor` (def `accent.resolve`), `iconTint` | **`bordered = false`** by default, no shadow | N/A |
| `KlickAvatar` (+ `KlickAvatarGroup`) | User/entity avatar (5 sizes, Circle/RoundedSquare, custom `content` → name initials → `KlickIcons.Person`, optional `badge`) and overlapping stacked group with `+N` overflow | `accent` (defaults to stable FNV-1a hash of `name`), `colors.contentColorFor(bg)` | Always bordered (`1.5.dp`), `shadowEnabled = false` default | N/A |

### Banners & Cards
| Need | Use | Instead of | Key Difference |
| :--- | :--- | :--- | :--- |
| Persistent inline page alert | `KlickBanner` | `KlickToastBanner` (`overlays`) | `KlickBanner` is full-width inline (`surface` + 6.dp left tone stripe, optional `title`, `visible = true` default, 5 tones incl. `Info`/`Neutral`); `KlickToastBanner` is a compact floating overlay (`visible` required, solid tone bg, no `title`) |
| Neutral tool grid tile with centered icon | `KlickToolGridCard` | `KlickBentoCard` (`foundation`) | `KlickToolGridCard` has neutral `surface` card, centered `40.dp` icon badge, **required `accent`**, `onLongClick`, optional `badge` slot; `KlickBentoCard` is full-accent background |
| Horizontal snap carousel for Hero / Multi-browse cards | `KlickCarousel` | Raw `LazyRow` / `HorizontalPager` | Built on `LazyRow` + `rememberSnapFlingBehavior` with `Hero`/`MultiBrowse`/`Uncontained` width sizing, `itemAspectRatio`/`itemHeight`, `KlickCarouselItemInfo.focalProgress`, optional page indicator, and automatic `>= shadowOffset` `end`/`bottom` hard-shadow padding |
| Linear vs circular progress (determinate & indeterminate) | `KlickProgressBar` / `KlickLoadingIndicator` | Mixing overloads | `KlickProgressBar(progress = ...)` is determinate linear (supports `segments`) and `KlickProgressBar()` is indeterminate linear; `KlickLoadingIndicator(progress = ...)` is determinate circular (with optional center `content` slot) and `KlickLoadingIndicator()` is indeterminate circular |

---

## Minimal Compilable Usage

### 1. `KlickBadgeBox` + `KlickBadge` (Gating `count > 0`)
```kotlin
import androidx.compose.runtime.Composable
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.display.*
import com.nanami.klickui.icons.KlickIcons

@Composable
fun InboxBadgeButton(unreadCount: Int, onClick: () -> Unit) {
    KlickBadgeBox(
        visible = unreadCount > 0,
        badge = { KlickBadge(count = unreadCount, tone = KlickBadgeTone.Error) },
    ) {
        KlickIconButton(icon = KlickIcons.Inbox, contentDescription = "Inbox", onClick = onClick)
    }
}
```

### 2. `KlickBanner` (Inline Alert with Action & Dismiss)
```kotlin
import androidx.compose.runtime.Composable
import com.nanami.klickui.components.display.KlickBanner
import com.nanami.klickui.components.display.KlickBannerTone

@Composable
fun OfflineBanner(visible: Boolean, onRetry: () -> Unit, onDismiss: () -> Unit) {
    KlickBanner(
        title = "Offline Mode",
        message = "Cloud presets are unavailable until reconnected.",
        tone = KlickBannerTone.Warning,
        actionLabel = "Reconnect",
        onAction = onRetry,
        onDismiss = onDismiss,
        visible = visible,
    )
}
```

### 3. `KlickKeyValueTable` + `KlickFileDropzone`
```kotlin
import androidx.compose.runtime.Composable
import com.nanami.klickui.components.display.*

@Composable
fun FileSummary(file: KlickSelectedFile?, onPick: () -> Unit, onClear: () -> Unit, onCopy: (String) -> Unit) {
    KlickFileDropzone(selectedFile = file, onPickFile = onPick, onClearFile = onClear)
    if (file != null) {
        KlickKeyValueTable(
            title = "File Metadata",
            rows = listOf(
                KlickKeyValueRow(key = "Name", value = file.name, stacked = true, onCopy = { onCopy(file.name) }),
                KlickKeyValueRow(key = "Size", value = file.sizeLabel),
            ),
        )
    }
}
```

### 4. `KlickSkeletonCard` & `KlickEmptyState`
```kotlin
import androidx.compose.runtime.Composable
import com.nanami.klickui.components.display.KlickEmptyState
import com.nanami.klickui.components.display.KlickSkeletonCard
import com.nanami.klickui.theme.KlickAccent

@Composable
fun ContentFallback(loading: Boolean, onCreate: () -> Unit) {
    if (loading) {
        KlickSkeletonCard(showMedia = true, lines = 3)
    } else {
        KlickEmptyState(
            title = "No records yet",
            subtitle = "Create a task to get started.",
            accent = KlickAccent.Yellow,
            actionText = "Create",
            onAction = onCreate,
        )
    }
}
```

### 5. `KlickCarousel` (Hero / Multi-browse Snap Carousel with Hard-Shadow Safety)
```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.display.*
import com.nanami.klickui.components.foundation.*
import com.nanami.klickui.theme.KlickAccent

@Composable
fun CarouselSample(titles: List<String>, onSelect: (String) -> Unit) {
    val carouselState = rememberKlickCarouselState()
    KlickCarousel(
        items = titles,
        state = carouselState,
        style = KlickCarouselStyle.Hero,
        key = { index, item -> "$index-$item" },
        itemAspectRatio = 16f / 10f,
        indicatorAccent = KlickAccent.Yellow,
    ) { title, info ->
        KlickSurface(
            modifier = Modifier.fillMaxSize(),
            onClick = { onSelect(title) },
            contentPadding = PaddingValues(16.dp),
        ) {
            KlickText(text = "${info.index + 1}. $title", style = KlickTextStyle.TitleMedium)
        }
    }
}
```

---

## Do / Don't Pitfalls

- **`KlickBadge` / `KlickStatusBadge` count**: Neither hides when `count <= 0` (renders `"0"`). Always gate with `KlickBadgeBox(visible = count > 0)` or `if (count > 0)`. In `KlickBadge`, non-blank `text` silently overrides `count`.
- **`KlickBadgeBox` layout bounds**: Reports only the anchor's size; badges overflow the corner — leave outer padding if placed directly against a clipping parent edge.
- **`KlickIconBadge` border**: `bordered` defaults to `false`; pass `bordered = true` when a Neo-Brutalist border is needed.
- **`KlickBanner` action button**: Both non-blank `actionLabel` AND non-null `onAction` are required; passing only one renders nothing.
- **`KlickEmptyState` action precedence**: Passing custom `action = { ... }` completely discards `actionText`/`onAction` and `secondaryActionText`/`onSecondaryAction`. Passing `title = ""` renders blank (only `title = null` falls back to default string resource).
- **`KlickKeyValueTable`**: `onCopy` is a callback only (does not copy to clipboard automatically). In default inline mode (`stacked = false`), `key` is capped at `136.dp`; set `stacked = true` for long keys or multi-line values.
- **`KlickFileDropzone`**: Tap-only (no OS drag-and-drop handler); tapping the selected file state does not call `onPickFile` (user clears first via the close button).
- **`KlickSkeletonBox` & `KlickSkeletonText`**:
  - `KlickSkeletonBox` has **no default size** — omitting size in `modifier` collapses it to `0x0`.
  - `KlickSkeletonText(lines = 1)` renders at `60%` width by default (`lastLineWidthFraction = 0.6f`); pass `lastLineWidthFraction = 1f` for a full-width single line.
- **`KlickToolGridCard`**: `accent: KlickAccent` is **required** (no default) and card has no `minHeight` (size uniformly in rows/grids).
- **`KlickLoadingIndicator`**: Both indeterminate and determinate (`progress: Float`) overloads expose `ProgressBarRangeInfo` accessibility semantics, and the determinate overload clamps `progress` via `resolveKlickProgress` (`NaN` → `0f`, clamped to `0f..1f`) with an optional centered `content` slot. The indeterminate overload runs an infinite animation while composed — remove from composition when idle instead of hiding via `alpha(0f)`.
- **`KlickAvatar` / `KlickAvatarGroup`**:
  - Fallback order is `content` → `name` initials → `fallbackIcon` (`KlickIcons.Person`). When `accent = null`, `name` hashes deterministically (case-insensitive) across the 6 KlickUI palette accents and always resolves high-contrast foreground text via `colors.contentColorFor(bg)`.
  - In `KlickAvatarGroup`, set `ringColor` to match the underlying card/canvas color (defaults to `KlickTheme.colors.surface`) for crisp hard cutout separation; `overlap` is clamped to `0.dp..(size * 0.6f)` and `maxVisible <= 0` safely renders only the `+N` overflow badge.
- **`KlickCarousel` sizing, shadows & indicators**:
  - `end` and `bottom` `contentPadding` (plus `start` in RTL) are automatically clamped to at least `KlickTheme.elevation.shadowOffset` so shadowed `KlickSurface` cards never clip while scrolling or pressing; do not wrap `itemContent` in `Modifier.clip(...)`.
  - Valid positive `itemAspectRatio` (`width / height`) takes precedence over `itemHeight`. When `items.size == 1`, the card fills `100%` of available width and the page indicator hides automatically. When `items.size > maxIndicatorDots` (default `7`), dots automatically degrade to a compact `N / M` counter pill.

<!-- AUTO-API:START -->
## Public API (`com.nanami.klickui.components.display`)

### `KlickAvatar.kt`
```kotlin
enum class KlickAvatarSize(val size: Dp) {
    ExtraSmall(24.dp),
    Small(32.dp),
    Medium(40.dp),
    Large(52.dp),
    ExtraLarge(64.dp),
}

enum class KlickAvatarShape { Circle, RoundedSquare }

@Immutable
data class KlickAvatarItem(
    val id: String,
    val name: String? = null,
    val accent: KlickAccent? = null,
    val fallbackIcon: ImageVector = KlickIcons.Person,
    val contentDescription: String? = null,
)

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
)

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
)
```

### `KlickBadge.kt`
```kotlin
enum class KlickBadgeTone { Error, Primary, Success, Warning, Info, Neutral }

@Composable
fun KlickBadge(
    modifier: Modifier = Modifier,
    count: Int? = null,
    maxCount: Int = 99,
    text: String? = null,
    tone: KlickBadgeTone = KlickBadgeTone.Error,
    showBorder: Boolean = true,
)

@Composable
fun KlickBadgeBox(
    badge: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    alignment: Alignment = Alignment.TopEnd,
    offset: DpOffset = DpOffset((-2).dp, 2.dp),
    content: @Composable BoxScope.() -> Unit,
)
```

### `KlickBanner.kt`
```kotlin
enum class KlickBannerTone { Info, Success, Warning, Error, Neutral }

@Composable
fun KlickBanner(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    tone: KlickBannerTone = KlickBannerTone.Info,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    visible: Boolean = true,
)
```

### `KlickCarousel.kt`
```kotlin
enum class KlickCarouselStyle { Hero, MultiBrowse, Uncontained }

@Immutable
data class KlickCarouselItemInfo(
    val index: Int,
    val itemCount: Int,
    val isFocused: Boolean,
    val focalProgress: Float,
    val itemWidth: Dp,
)

@Stable
class KlickCarouselState(
    val listState: LazyListState,
) {
    val currentIndex: Int
    fun focalProgressFor(index: Int): Float
    suspend fun animateScrollToItem(index: Int)
    suspend fun scrollToItem(index: Int)
}

@Composable
fun rememberKlickCarouselState(
    initialIndex: Int = 0,
): KlickCarouselState

@Composable
fun <T> KlickCarousel(
    items: List<T>,
    modifier: Modifier = Modifier,
    state: KlickCarouselState = rememberKlickCarouselState(),
    style: KlickCarouselStyle = KlickCarouselStyle.Hero,
    key: ((index: Int, item: T) -> Any)? = null,
    itemAspectRatio: Float? = null,
    itemHeight: Dp = Dp.Unspecified,
    preferredItemWidth: Dp = 240.dp,
    heroWidthFraction: Float = 0.82f,
    multiBrowseWidthFraction: Float = 0.62f,
    itemSpacing: Dp = KlickTheme.spacing.gutterMd,
    contentPadding: PaddingValues = PaddingValues(horizontal = KlickTheme.spacing.pageMargin),
    snapEnabled: Boolean = true,
    userScrollEnabled: Boolean = true,
    showIndicator: Boolean = true,
    maxIndicatorDots: Int = 7,
    indicatorAccent: KlickAccent = KlickAccent.Primary,
    onCurrentItemChanged: ((Int) -> Unit)? = null,
    itemContent: @Composable BoxScope.(item: T, info: KlickCarouselItemInfo) -> Unit,
)
```

### `KlickEmptyState.kt`
```kotlin
@Composable
fun KlickEmptyState(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    icon: ImageVector = KlickIcons.Inbox,
    accent: KlickAccent = KlickAccent.Primary,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionVariant: KlickButtonVariant = KlickButtonVariant.Primary,
    actionAccent: KlickAccent = accent,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    bordered: Boolean = true,
    action: (@Composable () -> Unit)? = null,
)
```

### `KlickFileDropzone.kt`
```kotlin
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
)
```

### `KlickIconBadge.kt`
```kotlin
@Composable
fun KlickIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    backgroundColor: Color = accent.resolve(KlickTheme.colors),
    iconTint: Color = KlickTheme.colors.badgeIconColorFor(backgroundColor),
    contentDescription: String? = null,
    size: Dp = 40.dp,
    iconSize: Dp = 22.dp,
    shape: Shape = KlickTheme.shapes.small,
    bordered: Boolean = false,
)
```

### `KlickKeyValueTable.kt`
```kotlin
@Immutable
data class KlickKeyValueRow(
    val key: String,
    val value: String,
    val monospaceValue: Boolean = true,
    val onCopy: (() -> Unit)? = null,
    val stacked: Boolean = false,
    val valueMaxLines: Int = Int.MAX_VALUE,
)

@Composable
fun KlickKeyValueTable(
    rows: List<KlickKeyValueRow>,
    modifier: Modifier = Modifier,
    title: String? = null,
)
```

### `KlickLoadingIndicator.kt`
```kotlin
@Composable
fun KlickLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    strokeWidth: Dp = 3.dp,
    accent: KlickAccent = KlickAccent.Primary,
    color: Color = accent.resolve(KlickTheme.colors),
    trackColor: Color = KlickTheme.colors.surface,
    borderColor: Color = KlickTheme.colors.outline,
)

@Composable
fun KlickLoadingIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    strokeWidth: Dp = 4.dp,
    accent: KlickAccent = KlickAccent.Primary,
    color: Color = accent.resolve(KlickTheme.colors),
    trackColor: Color = KlickTheme.colors.surface,
    borderColor: Color = KlickTheme.colors.outline,
    content: (@Composable BoxScope.() -> Unit)? = null,
)
```

### `KlickProgressBar.kt`
```kotlin
fun resolveKlickProgress(progress: Float): Float

fun resolveKlickProgressSegments(segments: Int): Int

@Composable
fun KlickProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    segments: Int = 0,
    height: Dp = 14.dp,
    shadowEnabled: Boolean = true,
)

@Composable
fun KlickProgressBar(
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    height: Dp = 14.dp,
    shadowEnabled: Boolean = true,
)
```

### `KlickResultCard.kt`
```kotlin
@Composable
fun KlickResultCard(
    title: String,
    modifier: Modifier = Modifier,
    onCopy: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onExport: (() -> Unit)? = null,
    contentBackgroundColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
)
```

### `KlickSkeleton.kt`
```kotlin
@Composable
fun KlickSkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = KlickTheme.shapes.small,
    showBorder: Boolean = true,
    animated: Boolean = true,
    borderWidth: Dp = KlickTheme.elevation.borderWidth,
)

@Composable
fun KlickSkeletonText(
    lines: Int = 3,
    modifier: Modifier = Modifier,
    lastLineWidthFraction: Float = 0.6f,
    lineHeight: Dp = 14.dp,
    lineSpacing: Dp = 8.dp,
    showBorder: Boolean = true,
    animated: Boolean = true,
)

@Composable
fun KlickSkeletonCircle(
    size: Dp,
    modifier: Modifier = Modifier,
    showBorder: Boolean = true,
    animated: Boolean = true,
)

@Composable
fun KlickSkeletonCard(
    modifier: Modifier = Modifier,
    showMedia: Boolean = false,
    lines: Int = 3,
    animated: Boolean = true,
)
```

### `KlickStatCard.kt`
```kotlin
@Composable
fun KlickStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    subtitle: String? = null,
    trendLabel: String? = null,
    trendAccent: KlickAccent = KlickAccent.Mint,
    icon: ImageVector? = null,
    accent: KlickAccent = KlickAccent.Primary,
    onClick: (() -> Unit)? = null,
)
```

### `KlickStatusBadge.kt`
```kotlin
fun formatKlickBadgeCount(count: Int, maxCount: Int = 99): String

@Composable
fun KlickStatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    accent: KlickAccent? = null,
    backgroundColor: Color? = null,
    leadingIcon: ImageVector? = null,
    showDot: Boolean = false,
    shadowEnabled: Boolean = false,
)

@Composable
fun KlickStatusBadge(
    count: Int,
    modifier: Modifier = Modifier,
    maxCount: Int = 99,
    accent: KlickAccent = KlickAccent.Coral,
    shadowEnabled: Boolean = false,
)
```

### `KlickToolGridCard.kt`
```kotlin
@Composable
fun KlickToolGridCard(
    title: String,
    icon: ImageVector,
    accent: KlickAccent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    badge: (@Composable () -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
)
```
<!-- AUTO-API:END -->
