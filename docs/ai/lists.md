# KlickUI — Lists (`com.nanami.klickui.components.lists`)

## Disambiguation

| Need | Use | Instead of | Key Difference |
| :--- | :--- | :--- | :--- |
| Standalone card row vs grouped section | `KlickListItem` vs `KlickGroupedList` | Manual `KlickSurface` + `KlickDivider` | `KlickGroupedList` provides an internal `LocalKlickGroupedRowContext` that **automatically flattens** child `KlickListItem`, `KlickSettingRow`, preference rows, and `KlickSwipeActionItem` (strips inner borders/shadows/corners and adds unified dividers) |
| List row vs setting row | `KlickListItem` vs `KlickSettingRow` (`preferences`) | Duplicating layouts | `KlickListItem` supports `overlineText`, `selected` accent highlight, `onLongClick`, flexible `leading`/`trailing: RowScope`; `KlickSettingRow` is specialized for settings with a fixed `36.dp` `KlickIconBadge` |
| Expandable card vs borderless section | `KlickExpandableCard` vs `KlickCollapsibleBox` | Nesting cards | `KlickExpandableCard` is a standalone bordered/shadowed `KlickSurface` with optional `badgeText`/`count` and animated divider; `KlickCollapsibleBox` is borderless/shadowless for embedding inside an existing `KlickSurface`, sheet, or dialog |
| Fast scroller wrapper vs overlay | `KlickVerticalFastScroller(state) { LazyColumn }` vs `KlickVerticalFastScroller(state, Modifier.matchParentSize())` | Mixing overloads | Container overload wraps list + track in a `Box`; overlay overload sits directly inside caller's `Box` and requires `Modifier.matchParentSize()` |
| Drag-to-reorder `LazyColumn` vs custom mixed list | `KlickReorderableList` vs `LazyColumn` + `KlickReorderableItem` | Manual pointer offset math | `KlickReorderableList` wraps `LazyColumn` with safe hard-shadow padding and wires `canDragOver`; use `KlickReorderableItem` inside custom `LazyColumn`s with non-reorderable headers/footers (items map by `itemKey` -> logical `index`) |

---

## Minimal Compilable Usage

### 1. `KlickGroupedList` (DSL + Auto-Flattened Rows)
```kotlin
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.lists.KlickGroupedList
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.components.preferences.KlickSettingRow
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent

@Composable
fun SettingsGroup(autoCache: Boolean, onToggle: (Boolean) -> Unit, onClear: () -> Unit) {
    KlickGroupedList(title = "Storage", footer = "Applies on Wi-Fi only.", dividerStartPadding = 64.dp) {
        item(key = "cache") {
            KlickSettingRow(title = "Auto cache", icon = KlickIcons.Download, accent = KlickAccent.Mint) {
                KlickSwitch(checked = autoCache, onCheckedChange = onToggle, checkedAccent = KlickAccent.Mint)
            }
        }
        item(key = "clear") {
            KlickListItem(headline = "Clear local cache", supportingText = "128 MB", onClick = onClear)
        }
    }
}
```

### 2. `KlickSwipeActionItem` (with Mutual Exclusion in `LazyColumn`)
```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.nanami.klickui.components.lists.*
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickTheme

@Composable
fun SwipeListSample(items: List<Pair<Int, String>>, onDelete: (Int) -> Unit) {
    val colors = KlickTheme.colors
    val states = remember { mutableStateMapOf<Int, KlickSwipeActionState>() }
    var openId by remember { mutableStateOf<Int?>(null) }

    LazyColumn(contentPadding = PaddingValues(KlickTheme.spacing.pageMargin), verticalArrangement = Arrangement.spacedBy(KlickTheme.spacing.gutterSm)) {
        items(items, key = { it.first }) { (id, title) ->
            val state = rememberKlickSwipeActionState()
            DisposableEffect(id, state) {
                states[id] = state
                onDispose { if (states[id] === state) states.remove(id) }
            }
            LaunchedEffect(state.isOpen) {
                if (state.isOpen) { val prev = openId; openId = id; if (prev != null && prev != id) states[prev]?.close() }
                else if (openId == id) openId = null
            }
            KlickSwipeActionItem(
                state = state,
                endActions = listOf(
                    KlickSwipeAction("Delete", KlickIcons.Delete, colors.error, colors.onError) { onDelete(id) },
                ),
            ) { KlickListItem(headline = title, onClick = {}) }
        }
    }
}
```

### 3. `KlickPullRefresh` + `KlickVerticalFastScroller`
```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.lists.*
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickTheme

@Composable
fun RefreshableFastList(rows: List<String>, refreshing: Boolean, onRefresh: () -> Unit) {
    val listState = rememberLazyListState()
    val spacing = KlickTheme.spacing
    KlickPullRefresh(isRefreshing = refreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
        KlickVerticalFastScroller(
            listState = listState,
            bubbleLabel = { idx -> rows.getOrNull(idx)?.take(1) },
            accent = KlickAccent.Yellow,
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = spacing.pageMargin, end = spacing.pageMargin + 10.dp, top = spacing.gutterMd, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
            ) {
                items(rows) { title -> KlickListItem(headline = title, onClick = {}) }
            }
        }
    }
}
```

---

## Do / Don't Pitfalls

- **`KlickGroupedList` is NOT lazy**: Renders entries in a standard `Column`; use for bounded sections (settings/detail groups), never for large unbounded lists. Inside `KlickGroupedList`, `KlickListItem`'s `shape`, `borderColor`, and `shadowEnabled` are ignored because rows flatten automatically.
- **`KlickPullRefresh` requires a nested-scrollable child**: It relies exclusively on `Modifier.nestedScroll` (no standalone pointer drag). Wrapping a static empty view (`KlickEmptyState` without `verticalScroll`) disables pull-to-refresh completely. Also note its outer `Box` uses `clipToBounds()`, so give inner lists `contentPadding` for hard shadows.
- **`KlickSwipeActionItem`**:
  - **No built-in sibling mutual exclusion**: Hoist/track open `KlickSwipeActionState` instances (as above) if opening one row should close others.
  - `rememberKlickSwipeActionState()` uses `remember` (not `rememberSaveable`), so scrolling an item off-screen in `LazyColumn` resets its state unless hoisted.
  - When `closeOnForegroundClick = true` (default), tapping an open row closes the swipe actions and **does not** trigger the foreground `KlickListItem`'s `onClick`.
  - When placed inside `KlickGroupedList`, `shadowEnabled`, `actionSpacing`, `contentGap`, and `actionShape` automatically flatten (`false` / `0.dp` / `RectangleShape`).
- **`KlickVerticalFastScroller`**:
  - When `alwaysShowThumb = false` (default) and the thumb has faded out, touching the right edge strip is ignored until the list scrolls first.
  - Overlay-only overloads (no `content` lambda) must receive `Modifier.matchParentSize()` (or bounded height) inside a `Box`.
  - Add extra `end` `contentPadding` on the inner `LazyColumn` (e.g. `pageMargin + 10.dp`) so the thumb does not cover trailing badges.
- **`KlickCollapsibleBox.showDivider`**: When `showDivider = true`, the divider renders unconditionally below the header in **both** collapsed and expanded states (unlike `KlickExpandableCard`, whose divider animates with the body).
- **`KlickReorderableList` / `KlickReorderableItem`**:
  - Always pass a **stable unique `key`** per item (`key = { it.id }`); positional indices break drag tracking and `animateItem` placement.
  - When mixing non-reorderable header/footer `item { ... }` blocks inside a custom `LazyColumn`, wrap only reorderable entries in `KlickReorderableItem(state, itemKey, index = logicalIndex, itemCount = data.size)`; non-reorderable items are automatically ignored during hit-testing so `onMove(fromIndex, toIndex)` always receives exact logical indices.
  - Inside `KlickReorderableList`, `end` and `bottom` `contentPadding` automatically expand to at least `elevation.shadowOffset + 4.dp` when `showDragElevation = true` to prevent hard-shadow clipping while lifting cards.

<!-- AUTO-API:START -->
## Public API (`com.nanami.klickui.components.lists`)

### `KlickCollapsibleBox.kt`
```kotlin
@Composable
fun KlickCollapsibleBox(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    enabled: Boolean = true,
    showDivider: Boolean = false,
    headerPadding: PaddingValues = PaddingValues(vertical = KlickTheme.spacing.gutterSm),
    contentPadding: PaddingValues = PaddingValues(top = KlickTheme.spacing.gutterSm, bottom = KlickTheme.spacing.gutterMd),
    content: @Composable ColumnScope.() -> Unit,
)
```

### `KlickExpandableCard.kt`
```kotlin
@Composable
fun KlickExpandableCard(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeText: String? = null,
    count: Int? = null,
    badgeAccent: KlickAccent = KlickAccent.Primary,
    leading: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    shape: Shape = KlickTheme.shapes.medium,
    contentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.gutterLg),
    content: @Composable ColumnScope.() -> Unit,
)
```

### `KlickGroupedList.kt`
```kotlin
@DslMarker
annotation class KlickGroupedListDsl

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
)
```

### `KlickListItem.kt`
```kotlin
@Composable
fun KlickListItem(
    headline: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    overlineText: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    selected: Boolean = false,
    accent: KlickAccent = KlickAccent.Primary,
    shape: Shape = KlickTheme.shapes.medium,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    shadowEnabled: Boolean = true,
    headlineMaxLines: Int = 1,
    supportingMaxLines: Int = 2,
    contentPadding: PaddingValues = PaddingValues(horizontal = KlickTheme.spacing.gutterLg, vertical = KlickTheme.spacing.gutterMd),
    interactionSource: MutableInteractionSource? = null,
)
```

### `KlickPullRefresh.kt`
```kotlin
@Composable
fun KlickPullRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: KlickAccent = KlickAccent.Primary,
    refreshThreshold: Dp = 76.dp,
    maxPullDistance: Dp = 128.dp,
    indicatorOffset: Dp = 12.dp,
    content: @Composable () -> Unit,
)
```

### `KlickReorderableList.kt`
```kotlin
enum class KlickReorderDragMode { HandleAndLongPress, HandleOnly, LongPressItem }

fun <T> List<T>.klickReordered(
    fromIndex: Int,
    toIndex: Int,
): List<T>

@Stable
class KlickReorderableListState {
    var draggedItemKey: Any? // private set
    var draggedItemIndex: Int? // private set
    var draggedItemOffsetPx: Float // private set
    var settlingItemKey: Any? // private set
    val settlingItemOffsetPx: Float
    val isDragging: Boolean
}

@Composable
fun rememberKlickReorderableListState(
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    lazyListState: LazyListState = rememberLazyListState(),
    canDragOver: ((fromIndex: Int, toIndex: Int) -> Boolean)? = null,
    onDragStart: ((index: Int, key: Any) -> Unit)? = null,
    onDragEnd: ((fromIndex: Int, toIndex: Int) -> Unit)? = null,
    edgeAutoScrollThreshold: Dp = 56.dp,
    maxAutoScrollSpeed: Dp = 720.dp,
): KlickReorderableListState

@Stable
interface KlickReorderableItemScope {
    val isDragging: Boolean
    val isSettling: Boolean
    val index: Int
    val itemCount: Int
    val canMoveUp: Boolean
    val canMoveDown: Boolean
    fun Modifier.reorderDragHandle(enabled: Boolean = true): Modifier
    fun Modifier.reorderLongPressHandle(enabled: Boolean = true): Modifier
    fun moveUp(): Boolean
    fun moveDown(): Boolean
}

@Composable
fun KlickReorderableItemScope.KlickReorderDragHandle(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
)

@Composable
fun LazyItemScope.KlickReorderableItem(
    state: KlickReorderableListState,
    itemKey: Any,
    index: Int,
    itemCount: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    dragMode: KlickReorderDragMode = KlickReorderDragMode.HandleAndLongPress,
    itemShape: Shape = KlickTheme.shapes.medium,
    dragAccent: KlickAccent = KlickAccent.Primary,
    showDragElevation: Boolean = true,
    content: @Composable KlickReorderableItemScope.() -> Unit,
)

@Composable
fun <T> KlickReorderableList(
    items: List<T>,
    key: (item: T) -> Any,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
    canDragOver: ((fromIndex: Int, toIndex: Int) -> Boolean)? = null,
    state: KlickReorderableListState = rememberKlickReorderableListState(onMove = onMove, canDragOver = canDragOver),
    dragMode: KlickReorderDragMode = KlickReorderDragMode.HandleAndLongPress,
    enabled: Boolean = true,
    itemEnabled: (index: Int, item: T) -> Boolean = { _, _ -> true },
    contentPadding: PaddingValues = PaddingValues(horizontal = KlickTheme.spacing.pageMargin, vertical = KlickTheme.spacing.gutterSm),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(KlickTheme.spacing.gutterSm),
    itemShape: Shape = KlickTheme.shapes.medium,
    dragAccent: KlickAccent = KlickAccent.Primary,
    showDragElevation: Boolean = true,
    itemContent: @Composable KlickReorderableItemScope.(index: Int, item: T) -> Unit,
)
```

### `KlickSwipeActionItem.kt`
```kotlin
@Immutable
data class KlickSwipeAction(
    val label: String,
    val icon: ImageVector? = null,
    val containerColor: Color,
    val contentColor: Color,
    val onClick: () -> Unit,
)

enum class KlickSwipeActionValue { Closed, StartOpen, EndOpen }

@Stable
class KlickSwipeActionState(
    initialValue: KlickSwipeActionValue = KlickSwipeActionValue.Closed,
) {
    var currentValue: KlickSwipeActionValue // private set
    var targetValue: KlickSwipeActionValue // private set
    var isDragging: Boolean // private set
    val offsetPx: Float
    val isOpen: Boolean
    val isAnimationRunning: Boolean
    suspend fun close()
    suspend fun openStart()
    suspend fun openEnd()
    suspend fun animateTo(target: KlickSwipeActionValue)
}

@Composable
fun rememberKlickSwipeActionState(
    initialValue: KlickSwipeActionValue = KlickSwipeActionValue.Closed,
): KlickSwipeActionState

@Composable
fun KlickSwipeActionItem(
    modifier: Modifier = Modifier,
    state: KlickSwipeActionState = rememberKlickSwipeActionState(),
    startActions: List<KlickSwipeAction> = emptyList(),
    endActions: List<KlickSwipeAction> = emptyList(),
    enabled: Boolean = true,
    closeOnForegroundClick: Boolean = true,
    closeOnActionClick: Boolean = true,
    actionWidth: Dp = 72.dp,
    actionSpacing: Dp = 6.dp,
    contentGap: Dp = KlickTheme.spacing.gutterSm,
    actionShape: Shape = KlickTheme.shapes.medium,
    foregroundShape: Shape = KlickTheme.shapes.medium,
    shadowEnabled: Boolean = true,
    content: @Composable () -> Unit,
)
```

### `KlickVerticalFastScroller.kt`
```kotlin
@Composable
fun KlickVerticalFastScroller(
    listState: LazyListState,
    modifier: Modifier = Modifier,
    bubbleLabel: ((firstVisibleItemIndex: Int) -> String?)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    alwaysShowThumb: Boolean = false,
    hideDelayMillis: Long = 1200L,
    contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
    content: @Composable () -> Unit,
)

@Composable
fun KlickVerticalFastScroller(
    listState: LazyListState,
    modifier: Modifier = Modifier,
    bubbleLabel: ((firstVisibleItemIndex: Int) -> String?)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    alwaysShowThumb: Boolean = false,
    hideDelayMillis: Long = 1200L,
    contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
)

@Composable
fun KlickVerticalFastScroller(
    gridState: LazyGridState,
    modifier: Modifier = Modifier,
    bubbleLabel: ((firstVisibleItemIndex: Int) -> String?)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    alwaysShowThumb: Boolean = false,
    hideDelayMillis: Long = 1200L,
    contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
    content: @Composable () -> Unit,
)

@Composable
fun KlickVerticalFastScroller(
    gridState: LazyGridState,
    modifier: Modifier = Modifier,
    bubbleLabel: ((firstVisibleItemIndex: Int) -> String?)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    alwaysShowThumb: Boolean = false,
    hideDelayMillis: Long = 1200L,
    contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
)
```
<!-- AUTO-API:END -->
