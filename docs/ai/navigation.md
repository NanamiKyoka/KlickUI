# KlickUI — Navigation (`com.nanami.klickui.components.navigation`)

## Disambiguation

| Need | Use | Instead of | Key Difference |
| :--- | :--- | :--- | :--- |
| Top bar with dynamic Title / Search / Multi-select switching | Multi-mode `KlickTopBar(mode = ...)` | Stacking 3 bars manually | Animates transitions between `KlickTopBarMode.{Title,Search,Action}` inside `KlickShadowSafeAnimatedContent` |
| Collapsible Medium / Large headline top bar linked to scrolling | `KlickMediumTopBar` / `KlickLargeTopBar` (or `KlickTopBar(size = ...)`) + `KlickTopBarScrollBehavior` | Manual `scrolled: Boolean` + static bar | Smoothly collapses height, title font size, and title position with mechanical snap via `rememberKlickPinnedTopBarScrollBehavior` / `EnterAlways` / `ExitUntilCollapsed` |
| Inline search input + suggestions list in page body | `KlickSearchBar` | `KlickSearchTopBar` / `KlickSearchView` | `KlickSearchBar` sits in body and supports inline `suggestions`; `KlickSearchTopBar` replaces the top bar with `autoFocus = true`; `KlickSearchView` opens a full-screen search overlay with `BackHandler`, IME focus, header filter slot, and underlying focus/TalkBack isolation |
| Full-screen / overlay search with history, filters & scrollable results | `KlickSearchView` + `KlickSearchSuggestionItem` | `KlickSearchBar` | Full-screen overlay with `rememberKlickSearchViewState`, `BackHandler`/`Escape`, IME keyboard control, `headerContent` filter/history slot, `anchorContent` focus/TalkBack isolation, and non-scrolling `content` slot (`LazyColumn` safe) |
| Primary app navigation (phone vs tablet/wide, compact or expandable) | `KlickFloatingBottomBar` / `KlickNavigationRail` | `KlickBottomActionMenu` / `KlickFloatingToolbar` | Bottom bar & rail switch top-level tabs (`selectedIndex`) and support typed `badge: KlickNavBadge` (`None` / `Dot` / `Count`); `KlickNavigationRail` supports mechanical compact ⇄ expanded width via `expanded` + `onExpandedChange`; `KlickBottomActionMenu` is a contextual multi-select batch action dock; `KlickFloatingToolbar` / `KlickDockedToolbar` orchestrate page-level frequent actions |
| Page-level frequent actions (floating capsule vs full-width bottom dock) | `KlickFloatingToolbar` / `KlickDockedToolbar` | `KlickBottomActionMenu` | `KlickFloatingToolbar` is a horizontal/vertical capsule with optional attached FAB and scroll-collapse (`rememberKlickToolbarScrollState`); `KlickDockedToolbar` is a full-width bottom dock with leading/center/trailing slots, overflow `KlickPopupMenu`, and `WindowInsets.navigationBars`; `KlickBottomActionMenu` is exclusively for multi-select batch actions |
| Modal side navigation / filter panel (Start & End) | `KlickNavigationDrawer` + `KlickNavigationDrawerItem` | `KlickPermanentNavigationDrawer` / `KlickBottomDrawer` | Slides horizontally over content with scrim, edge-swipe, BackHandler, focus trap, and `rememberSaveable` state; wrap `KlickScaffold` inside `KlickNavigationDrawer` |
| Wide-screen non-modal permanent side navigation or inspector panel | `KlickPermanentNavigationDrawer` + `KlickNavigationDrawerItem` | `KlickNavigationDrawer` | Docks side-by-side (`Start` or `End`) without scrim or focus trap so main content stays interactive; supports mechanical `visible` toggle and responsive width clamping (`minContentWidth`) |
| Fixed vs scrollable flat underline tabs | `KlickTabRow` / `KlickScrollableTabRow` | `KlickSegmentedControl` (`controls`) | `KlickTabRow` divides width equally (`List<String>`); `KlickScrollableTabRow` scrolls horizontally with auto-centering, optional `badgeCounts`, and generic custom `tabContent`; both use a flat 4.dp bottom indicator |

---

## Minimal Compilable Usage

### 1. `KlickScaffold` (TopBar + FloatingBottomBar + FAB + ToastHost)
```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.nanami.klickui.components.controls.KlickFloatingActionButton
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.components.navigation.*
import com.nanami.klickui.components.overlays.KlickToastTone
import com.nanami.klickui.components.overlays.rememberKlickToastHostState
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickTheme
import kotlinx.coroutines.launch

@Composable
fun ScaffoldPage() {
    val spacing = KlickTheme.spacing
    val toastState = rememberKlickToastHostState()
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) }

    KlickScaffold(
        topBar = { KlickTopBar(title = "Library", subtitle = "20 items", scrolled = false) },
        bottomBar = {
            KlickFloatingBottomBar(
                items = listOf(
                    KlickBottomBarItem("Catalog", KlickIcons.Widgets),
                    KlickBottomBarItem("Files", KlickIcons.GridView, badge = KlickNavBadge.Count(5)),
                    KlickBottomBarItem("Saved", KlickIcons.Bookmark, badge = KlickNavBadge.Dot()),
                ),
                selectedIndex = tab,
                onSelect = { tab = it },
            )
        },
        floatingActionButton = {
            KlickFloatingActionButton(icon = KlickIcons.Add, contentDescription = "Add", onClick = {
                scope.launch { toastState.showToast("Created item", KlickToastTone.Success) }
            })
        },
        toastHostState = toastState,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = spacing.pageMargin,
                top = innerPadding.calculateTopPadding() + spacing.gutterXs,
                end = spacing.pageMargin,
                bottom = innerPadding.calculateBottomPadding(),
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            items(20) { idx -> KlickListItem(headline = "Item #$idx", onClick = {}) }
        }
    }
}
```

### 2. Multi-mode `KlickTopBar` + `KlickBottomActionMenu`
```kotlin
import androidx.compose.runtime.*
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.navigation.*
import com.nanami.klickui.icons.KlickIcons

@Composable
fun MultiModeChrome(selectedCount: Int, onClearSelection: () -> Unit, onDelete: () -> Unit) {
    var mode by remember { mutableStateOf(KlickTopBarMode.Title) }
    var query by remember { mutableStateOf("") }

    KlickTopBar(
        title = "Chapters",
        mode = mode,
        searchQuery = query,
        onSearchQueryChange = { query = it },
        onCloseSearch = { query = ""; mode = KlickTopBarMode.Title },
        selectedCount = selectedCount,
        onCloseActionMode = { onClearSelection(); mode = KlickTopBarMode.Title },
        titleActions = {
            KlickIconButton(icon = KlickIcons.Search, contentDescription = "Search", onClick = { mode = KlickTopBarMode.Search })
        },
    )
    KlickBottomActionMenu(
        visible = mode == KlickTopBarMode.Action,
        items = listOf(
            KlickBottomActionItem("Share", KlickIcons.Share, onClick = {}),
            KlickBottomActionItem("Delete", KlickIcons.Delete, destructive = true, onClick = onDelete),
        ),
    )
}
```

### 3. `KlickFloatingToolbar` (Scroll-Collapse + Attached FAB) & `KlickDockedToolbar`
```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.nanami.klickui.components.controls.*
import com.nanami.klickui.components.navigation.*
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent

@Composable
fun ToolbarSample(onAdd: () -> Unit, onShare: () -> Unit) {
    val scrollState = rememberKlickToolbarScrollState()
    val nestedScroll = rememberKlickToolbarNestedScrollConnection(scrollState)
    val actions = listOf(
        KlickToolbarAction(KlickIcons.Edit, "Edit", onClick = {}),
        KlickToolbarAction(KlickIcons.Bookmark, "Bookmark", selected = true, onClick = {}),
        KlickToolbarAction(KlickIcons.Share, "Share", onClick = onShare),
    )
    Box(modifier = Modifier.fillMaxSize().nestedScroll(nestedScroll)) {
        LazyColumn(modifier = Modifier.fillMaxSize()) { items(20) { /* rows */ } }
        KlickFloatingToolbar(
            actions = actions,
            expanded = scrollState.expanded,
            modifier = Modifier.align(Alignment.BottomCenter),
            floatingActionButton = {
                KlickFloatingActionButton(icon = KlickIcons.Add, contentDescription = "Add", accent = KlickAccent.Yellow, onClick = onAdd)
            },
        )
    }
}
```

### 4. `KlickSearchView` (Full-screen Overlay with `anchorContent` Isolation & `LazyColumn`)
```kotlin
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.navigation.*
import com.nanami.klickui.icons.KlickIcons

@Composable
fun SearchViewSample(items: List<KlickSearchSuggestion>, onPick: (KlickSearchSuggestion) -> Unit) {
    val state = rememberKlickSearchViewState()
    val filtered = remember(items, state.query) {
        val q = state.query.trim()
        if (q.isEmpty()) items else items.filter { it.title.contains(q, ignoreCase = true) }
    }
    KlickSearchView(
        state = state,
        placeholder = "Search...",
        anchorContent = { KlickButton(text = "Search", leadingIcon = KlickIcons.Search, onClick = state::expand) },
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            itemsIndexed(filtered, key = { _, item -> item.title }) { idx, item ->
                KlickSearchSuggestionItem(
                    suggestion = item,
                    onClick = { onPick(item); state.collapse() },
                    showDivider = idx < filtered.lastIndex,
                )
            }
        }
    }
}
```

### 5. Collapsible `KlickLargeTopBar` (`KlickTopBarScrollBehavior`) & `KlickPermanentNavigationDrawer`
```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.nanami.klickui.components.lists.KlickListItem
import com.nanami.klickui.components.navigation.*
import com.nanami.klickui.icons.KlickIcons

@Composable
fun CollapsingWideScreenSample() {
    val scrollBehavior = rememberKlickExitUntilCollapsedTopBarScrollBehavior()
    var selected by remember { mutableIntStateOf(0) }

    KlickPermanentNavigationDrawer(
        drawerContent = {
            KlickNavigationDrawerItem("Overview", selected == 0, { selected = 0 }, icon = KlickIcons.Home)
            KlickNavigationDrawerItem("Files", selected == 1, { selected = 1 }, icon = KlickIcons.Folder)
        },
    ) {
        KlickScaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                KlickLargeTopBar(
                    title = "Workspace",
                    subtitle = "Scroll to collapse",
                    scrollBehavior = scrollBehavior,
                )
            },
        ) { innerPadding ->
            LazyColumn(contentPadding = innerPadding) {
                items(20) { idx -> KlickListItem(headline = "Row #$idx", onClick = {}) }
            }
        }
    }
}
```

---

## Do / Don't Pitfalls

- **`KlickScaffold` double-insets trap**: `contentWindowInsets` defaults to `WindowInsets.systemBars`. When nesting `KlickScaffold` inside a container that already consumed system-bar insets (or inside a preview box), pass `contentWindowInsets = WindowInsets(0)` (and pad bars manually only if needed) to avoid double padding.
- **`KlickScaffold` `innerPadding` vs `pageMargin`**: `KlickScaffold` automatically applies horizontal `pageMargin` to `topBar` and `bottomBar` by default (`applyTopBarHorizontalMargin = true`, `applyBottomBarHorizontalMargin = true`), **not** to `content`'s `innerPadding` (which carries horizontal window insets only). Pass `false` for full-width/immersive bars, and add `KlickTheme.spacing.pageMargin` to `start`/`end` of your scrollable body's `contentPadding`.
- **`KlickScaffold` `bottomBar` + `FAB` + `toastHostState` stacking**: When **both** `bottomBar` and `floatingActionButton` are present, `innerPadding.calculateBottomPadding()` (`fabBottomOffset + fabHeight + gutterLg`) and `toastHost` offset (`fabBottomOffset + fabHeight + gutterMd`) automatically stack above both bars and the FAB. For tablet navigation rails, compose `KlickNavigationRail` beside `KlickScaffold` in an outer `Row`.
- **`KlickNavBadge` visibility & stability**: Use `KlickNavBadge.{None, Dot, Count}` on `KlickBottomBarItem.badge` / `KlickNavRailItem.badge` (never place `@Composable` lambdas inside nav item data classes). `KlickNavBadge.Count` automatically hides when `count <= 0`, and icons reserve corner overflow clearance to avoid badge clipping.
- **`KlickScrollableTabRow` scroll & badges**: Uses `Row + horizontalScroll` (not `LazyRow`) so the flat 4.dp indicator slides with zero-recomposition `drawBehind` and auto-centers the selected tab in both LTR and RTL. In the `tabs: List<String>` overload, `badgeCounts` hides `null` and `<= 0` entries; use the `items: List<T>` + `tabContent` overload for icons or custom layouts.
- **`KlickTopBar` `subtitle`, `scrolled` & `titleContent`**: Both single-mode and multi-mode `KlickTopBar` support `subtitle: String?`, `scrolled: Boolean` (animates container surface and bottom divider via `KlickMotion` without changing bar height), and a dedicated `titleContent: @Composable () -> Unit` overload (kept separate from `title: String` to avoid ambiguity).
- **`KlickTopBar` collapsible Medium / Large & `KlickTopBarScrollBehavior`**: Attach `Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)` to the parent container (e.g. `KlickScaffold` or `Column` wrapping top bar + `LazyColumn`) and pass `scrollBehavior` to `KlickMediumTopBar`, `KlickLargeTopBar`, or `KlickTopBar(size = ...)`. `rememberKlickPinnedTopBarScrollBehavior` keeps bar height fixed while tracking `state.isScrolled`; `EnterAlways` collapses on upward scroll and re-expands immediately on downward scroll; `ExitUntilCollapsed` waits until the list reaches the top before expanding. Snapping uses mechanical `KlickMotion.tabSwitchSpec()` with zero overshoot.
- **`KlickNavigationRail` expandable mode & badges**: Pass `expanded` + `onExpandedChange` to enable the built-in mechanical toggle button (`expandedWidth` floors at `160.dp`). Compact mode renders `KlickNavBadgedIcon` with corner clearance; expanded mode transitions to a horizontal row with trailing `KlickBadge` so badges never clip or overlap labels while preserving `stateDescription` accessibility semantics.
- **`KlickPermanentNavigationDrawer` responsive clamping & insets**: Docks beside main content without scrim or focus trap (`side = KlickDrawerSide.Start` or `End`, toggleable via `visible`). Width automatically clamps to both `maxDrawerWidthFraction` and `containerWidth - minContentWidth` so main content stays usable; pass `drawerWindowInsets = WindowInsets(0)` when embedded inside a container that already consumed system bars.
- **`KlickFloatingBottomBar(visible = false)` keeps layout height**: Hiding slides the bar off-screen via `graphicsLayer` while remaining `64.dp` tall in layout. Inside `KlickScaffold(bottomBar = ...)`, conditionally omit the composable (or account for `64.dp`) if you want `innerPadding` / FAB / Toast to collapse down.
- **`KlickSearchBar` suggestions require BOTH flags**: Suggestions render **only** when `showSuggestions = true && suggestions.isNotEmpty()`. Suggestions expand **inline** inside the `Column` (pushing sibling content down, not a floating `Popup`), and clicking a suggestion invokes `onSuggestionClick` without mutating `query` or closing suggestions.
- **`KlickSearchTopBar` / multi-mode `KlickTopBar` `autoFocus`**: Both default `autoFocus` / `searchAutoFocus = true` (immediately pops IME keyboard upon entering Search mode). Pass `false` when entering Search programmatically without wanting the keyboard.
- **`KlickBottomActionMenu` overflow**: Items beyond `maxVisibleActions` (or available width `/ 64.dp`) automatically move into an anchored `KlickPopupMenu`; `KlickBottomActionItem.supportingText` is shown **only** when the item is in the overflow popup.
- **`KlickNavigationDrawer` missing-side & insets contract**: Opening/toggling or edge-dragging a side whose `startDrawerContent` / `endDrawerContent` is `null` safely no-ops. Wrap `KlickScaffold` inside `KlickNavigationDrawer` so the drawer covers system bars and top/bottom chrome; pass `drawerWindowInsets = WindowInsets(0)` when embedded inside a container that already consumed system-bar insets.
- **`KlickFloatingToolbar` scroll-collapse & FAB coexistence**: Connect `rememberKlickToolbarScrollState()` + `rememberKlickToolbarNestedScrollConnection(...)` via `Modifier.nestedScroll(...)` on the scrolling container. When `floatingActionButton != null`, `expanded = false` collapses only the action capsule inside `KlickShadowSafeAnimatedVisibility` while keeping the attached FAB visible; set `visible = false` to hide both. In `KlickToolbarOrientation.Vertical`, action labels are omitted automatically so the vertical capsule stays compact.
- **`KlickDockedToolbar` insets & overflow**: Defaults `windowInsets = WindowInsets.navigationBars` for standalone full-width bottom docking. Pass `windowInsets = WindowInsets(0)` when embedded inside a container or preview that already consumed navigation-bar insets; actions exceeding `maxVisibleActions` (or available width) automatically overflow into an anchored `KlickPopupMenu`.
- **`KlickSearchView` focus isolation & `LazyColumn` safety**: Pass the underlying page in `anchorContent` so expanding automatically isolates background focus (`focusProperties { canFocus = false }`) and TalkBack (`clearAndSetSemantics { hideFromAccessibility() }`). The results `content` slot is a plain `Box` (never wrapped in `verticalScroll`), so placing `LazyColumn` directly inside is crash-free; pass `windowInsets = WindowInsets(0)` in nested previews and `autoFocus = false` when entering search without wanting IME keyboard.

<!-- AUTO-API:START -->
## Public API (`com.nanami.klickui.components.navigation`)

### `KlickBottomActionMenu.kt`
```kotlin
@Immutable
data class KlickBottomActionItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val highlighted: Boolean = false,
    val destructive: Boolean = false,
    val contentDescription: String = label,
    val supportingText: String? = null,
)

@Composable
fun KlickBottomActionMenu(
    items: List<KlickBottomActionItem>,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    maxVisibleActions: Int = 4,
    accent: KlickAccent = KlickAccent.Primary,
    overflowLabel: String? = null,
    overflowIcon: ImageVector = KlickIcons.MoreVert,
)
```

### `KlickDockedToolbar.kt`
```kotlin
@Composable
fun KlickDockedToolbar(
    actions: List<KlickToolbarAction>,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    primaryAction: (@Composable () -> Unit)? = null,
    maxVisibleActions: Int = 4,
    accent: KlickAccent = KlickAccent.Primary,
    containerColor: Color = KlickTheme.colors.surfaceElevated,
    borderColor: Color = KlickTheme.colors.outlineStrong,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    overflowLabel: String? = null,
    overflowIcon: ImageVector = KlickIcons.MoreVert,
)

@Composable
fun KlickDockedToolbar(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    leadingActions: (@Composable RowScope.() -> Unit)? = null,
    centerAction: (@Composable BoxScope.() -> Unit)? = null,
    trailingActions: (@Composable RowScope.() -> Unit)? = null,
    overflowActions: List<KlickToolbarAction> = emptyList(),
    accent: KlickAccent = KlickAccent.Primary,
    containerColor: Color = KlickTheme.colors.surfaceElevated,
    borderColor: Color = KlickTheme.colors.outlineStrong,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    overflowLabel: String? = null,
    overflowIcon: ImageVector = KlickIcons.MoreVert,
)
```

### `KlickFloatingBottomBar.kt`
```kotlin
@Immutable
data class KlickBottomBarItem(
    val label: String,
    val icon: ImageVector,
    val contentDescription: String = label,
    val badge: KlickNavBadge = KlickNavBadge.None,
)

@Composable
fun KlickFloatingBottomBar(
    items: List<KlickBottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    activeIndicatorColor: Color? = null,
)
```

### `KlickFloatingToolbar.kt`
```kotlin
enum class KlickToolbarOrientation { Horizontal, Vertical }

@Immutable
data class KlickToolbarAction(
    val icon: ImageVector,
    val contentDescription: String,
    val onClick: () -> Unit,
    val label: String? = null,
    val enabled: Boolean = true,
    val selected: Boolean = false,
    val highlighted: Boolean = false,
    val destructive: Boolean = false,
    val supportingText: String? = null,
)

@Stable
class KlickToolbarScrollState(
    initialExpanded: Boolean = true,
) {
    var expanded: Boolean // private set
    fun expand()
    fun collapse()
    fun updateExpanded(expanded: Boolean)
    fun toggle()

    companion object {
        val Saver: Saver<KlickToolbarScrollState, Boolean>
    }
}

@Composable
fun rememberKlickToolbarScrollState(
    initialExpanded: Boolean = true,
): KlickToolbarScrollState

@Composable
fun rememberKlickToolbarNestedScrollConnection(
    state: KlickToolbarScrollState,
    collapseThreshold: Dp = 24.dp,
    expandThreshold: Dp = 16.dp,
): NestedScrollConnection

@Composable
fun KlickToolbarActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    selected: Boolean = false,
    highlighted: Boolean = false,
    destructive: Boolean = false,
    accent: KlickAccent = KlickAccent.Primary,
    onVibrantSurface: Boolean = false,
    interactionSource: MutableInteractionSource? = null,
)

@Composable
fun KlickFloatingToolbar(
    actions: List<KlickToolbarAction>,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    visible: Boolean = true,
    orientation: KlickToolbarOrientation = KlickToolbarOrientation.Horizontal,
    accent: KlickAccent = KlickAccent.Primary,
    vibrant: Boolean = false,
    maxVisibleActions: Int = 5,
    overflowLabel: String? = null,
    overflowIcon: ImageVector = KlickIcons.MoreVert,
    floatingActionButton: (@Composable () -> Unit)? = null,
)

@Composable
fun KlickFloatingToolbar(
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    visible: Boolean = true,
    orientation: KlickToolbarOrientation = KlickToolbarOrientation.Horizontal,
    accent: KlickAccent = KlickAccent.Primary,
    vibrant: Boolean = false,
    floatingActionButton: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
)
```

### `KlickNavBadge.kt`
```kotlin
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
```

### `KlickNavigationDrawer.kt`
```kotlin
enum class KlickDrawerSide { Start, End }

enum class KlickDrawerValue { Closed, StartOpen, EndOpen }

@Stable
class KlickNavigationDrawerState(
    initialValue: KlickDrawerValue = KlickDrawerValue.Closed,
) {
    var currentValue: KlickDrawerValue // private set
    var targetValue: KlickDrawerValue // private set
    var isDragging: Boolean // private set
    var activeSide: KlickDrawerSide? // private set
    val offsetPx: Float
    val openFraction: Float
    val isOpen: Boolean
    val isStartOpen: Boolean
    val isEndOpen: Boolean
    val isAnimationRunning: Boolean
    suspend fun open(side: KlickDrawerSide = KlickDrawerSide.Start)
    suspend fun openStart()
    suspend fun openEnd()
    suspend fun close()
    suspend fun toggle(side: KlickDrawerSide = KlickDrawerSide.Start)
    suspend fun snapTo(target: KlickDrawerValue)

    companion object {
        val Saver: Saver<KlickNavigationDrawerState, String>
    }
}

@Composable
fun rememberKlickNavigationDrawerState(
    initialValue: KlickDrawerValue = KlickDrawerValue.Closed,
): KlickNavigationDrawerState

@Composable
fun KlickNavigationDrawer(
    modifier: Modifier = Modifier,
    state: KlickNavigationDrawerState = rememberKlickNavigationDrawerState(),
    startDrawerContent: (@Composable ColumnScope.() -> Unit)? = null,
    endDrawerContent: (@Composable ColumnScope.() -> Unit)? = null,
    drawerWidth: Dp = 304.dp,
    maxDrawerWidthFraction: Float = 0.85f,
    edgeDragWidth: Dp = 28.dp,
    gesturesEnabled: Boolean = true,
    closeOnScrimClick: Boolean = true,
    closeOnBackPress: Boolean = true,
    scrimColor: Color = KlickTheme.colors.scrim,
    drawerContainerColor: Color = KlickTheme.colors.surfaceElevated,
    drawerBorderColor: Color = KlickTheme.colors.outline,
    shadowEnabled: Boolean = true,
    drawerWindowInsets: WindowInsets = WindowInsets.systemBars,
    drawerContentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.gutterLg),
    startDrawerPaneTitle: String? = null,
    endDrawerPaneTitle: String? = null,
    content: @Composable () -> Unit,
)

@Composable
fun KlickNavigationDrawerItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    supportingText: String? = null,
    badge: (@Composable () -> Unit)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
)
```

### `KlickNavigationRail.kt`
```kotlin
@Immutable
data class KlickNavRailItem(
    val label: String,
    val icon: ImageVector,
    val contentDescription: String = label,
    val badge: KlickNavBadge = KlickNavBadge.None,
)

@Composable
fun KlickNavigationRail(
    items: List<KlickNavRailItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
    activeIndicatorColor: Color? = null,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    expanded: Boolean = false,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    expandedWidth: Dp = 220.dp,
    expandButtonDescription: String? = null,
    collapseButtonDescription: String? = null,
)
```

### `KlickPermanentNavigationDrawer.kt`
```kotlin
@Composable
fun KlickPermanentNavigationDrawer(
    drawerContent: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    side: KlickDrawerSide = KlickDrawerSide.Start,
    visible: Boolean = true,
    drawerWidth: Dp = 280.dp,
    maxDrawerWidthFraction: Float = 0.45f,
    minContentWidth: Dp = 240.dp,
    drawerContainerColor: Color = KlickTheme.colors.surfaceElevated,
    drawerBorderColor: Color = KlickTheme.colors.outline,
    shadowEnabled: Boolean = false,
    drawerWindowInsets: WindowInsets = WindowInsets.systemBars,
    drawerContentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.gutterLg),
    drawerPaneTitle: String? = null,
    content: @Composable () -> Unit,
)
```

### `KlickScaffold.kt`
```kotlin
@Composable
fun KlickScaffold(
    modifier: Modifier = Modifier,
    containerColor: Color = KlickTheme.colors.canvas,
    contentWindowInsets: WindowInsets = WindowInsets.systemBars,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    floatingActionButton: (@Composable () -> Unit)? = null,
    toastHostState: KlickToastHostState? = null,
    toastHost: @Composable (KlickToastHostState) -> Unit = { KlickToastHost(hostState = it) },
    applyTopBarHorizontalMargin: Boolean = true,
    applyBottomBarHorizontalMargin: Boolean = true,
    content: @Composable (PaddingValues) -> Unit,
)
```

### `KlickScrollableTabRow.kt`
```kotlin
@Composable
fun KlickScrollableTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    badgeCounts: List<Int?> = emptyList(),
    maxBadgeCount: Int = 99,
    badgeTone: KlickBadgeTone = KlickBadgeTone.Primary,
    edgePadding: Dp = 8.dp,
    minTabWidth: Dp = 64.dp,
    scrollState: ScrollState = rememberScrollState(),
)

@Composable
fun <T> KlickScrollableTabRow(
    items: List<T>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    edgePadding: Dp = 8.dp,
    minTabWidth: Dp = 64.dp,
    scrollState: ScrollState = rememberScrollState(),
    tabContent: @Composable RowScope.(index: Int, item: T, selected: Boolean) -> Unit,
)
```

### `KlickSearchBar.kt`
```kotlin
@Immutable
data class KlickSearchSuggestion(
    val title: String,
    val tag: String? = null,
    val icon: ImageVector = KlickIcons.History,
)

@Composable
fun KlickSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    suggestions: List<KlickSearchSuggestion> = emptyList(),
    showSuggestions: Boolean = false,
    onSuggestionClick: (KlickSearchSuggestion) -> Unit = {},
    onSearch: (String) -> Unit = {},
    onClear: (() -> Unit)? = null,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
)
```

### `KlickSearchView.kt`
```kotlin
@Stable
class KlickSearchViewState(
    initialExpanded: Boolean = false,
    initialQuery: String = "",
) {
    var expanded: Boolean // private set
    var query: String // private set
    fun expand()
    fun collapse()
    fun updateExpanded(expanded: Boolean)
    fun updateQuery(query: String)
    fun clearQuery()

    companion object {
        val Saver: Saver<KlickSearchViewState, Any>
    }
}

@Composable
fun rememberKlickSearchViewState(
    initialExpanded: Boolean = false,
    initialQuery: String = "",
): KlickSearchViewState

@Composable
fun KlickSearchView(
    state: KlickSearchViewState,
    modifier: Modifier = Modifier,
    onSearch: (String) -> Unit = {},
    placeholder: String? = null,
    onClear: (() -> Unit)? = null,
    enabled: Boolean = true,
    autoFocus: Boolean = true,
    closeOnBackPress: Boolean = true,
    closeOnSearch: Boolean = false,
    closeDescription: String? = null,
    paneTitle: String? = null,
    containerColor: Color = KlickTheme.colors.canvas,
    headerContainerColor: Color = KlickTheme.colors.surfaceElevated,
    windowInsets: WindowInsets = WindowInsets.systemBars,
    trailingActions: (@Composable RowScope.() -> Unit)? = null,
    headerContent: (@Composable ColumnScope.() -> Unit)? = null,
    anchorContent: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
)

@Composable
fun KlickSearchView(
    query: String,
    onQueryChange: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onSearch: (String) -> Unit = {},
    placeholder: String? = null,
    onClear: (() -> Unit)? = null,
    enabled: Boolean = true,
    autoFocus: Boolean = true,
    closeOnBackPress: Boolean = true,
    closeOnSearch: Boolean = false,
    closeDescription: String? = null,
    paneTitle: String? = null,
    containerColor: Color = KlickTheme.colors.canvas,
    headerContainerColor: Color = KlickTheme.colors.surfaceElevated,
    windowInsets: WindowInsets = WindowInsets.systemBars,
    trailingActions: (@Composable RowScope.() -> Unit)? = null,
    headerContent: (@Composable ColumnScope.() -> Unit)? = null,
    anchorContent: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
)

@Composable
fun KlickSearchSuggestionItem(
    suggestion: KlickSearchSuggestion,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
    removeDescription: String? = null,
    showDivider: Boolean = true,
)
```

### `KlickTabRow.kt`
```kotlin
@Composable
fun KlickTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
)
```

### `KlickTopBar.kt`
```kotlin
enum class KlickTopBarMode { Title, Search, Action }

enum class KlickTopBarSize { Small, Medium, Large }

@Stable
class KlickTopBarState(
    initialHeightOffsetLimit: Float = 0f,
    initialHeightOffset: Float = 0f,
    initialContentOffset: Float = 0f,
) {
    var heightOffsetLimit: Float
    var heightOffset: Float
    var contentOffset: Float
    val collapsedFraction: Float
    val overlappedFraction: Float
    val isScrolled: Boolean

    companion object {
        val Saver: Saver<KlickTopBarState, *>
    }
}

@Composable
fun rememberKlickTopBarState(
    initialHeightOffsetLimit: Float = 0f,
    initialHeightOffset: Float = 0f,
    initialContentOffset: Float = 0f,
): KlickTopBarState

@Stable
interface KlickTopBarScrollBehavior {
    val state: KlickTopBarState
    val isPinned: Boolean
    val snapAnimationSpec: AnimationSpec<Float>? val flingAnimationSpec: DecayAnimationSpec<Float>? val nestedScrollConnection: NestedScrollConnection
}

@Composable
fun rememberKlickPinnedTopBarScrollBehavior(
    state: KlickTopBarState = rememberKlickTopBarState(),
    canScroll: () -> Boolean = { true },
): KlickTopBarScrollBehavior

@Composable
fun rememberKlickEnterAlwaysTopBarScrollBehavior(
    state: KlickTopBarState = rememberKlickTopBarState(),
    canScroll: () -> Boolean = { true },
    snapAnimationSpec: AnimationSpec<Float>? = KlickMotion.tabSwitchSpec(),
    flingAnimationSpec: DecayAnimationSpec<Float>? = rememberSplineBasedDecay(),
): KlickTopBarScrollBehavior

@Composable
fun rememberKlickExitUntilCollapsedTopBarScrollBehavior(
    state: KlickTopBarState = rememberKlickTopBarState(),
    canScroll: () -> Boolean = { true },
    snapAnimationSpec: AnimationSpec<Float>? = KlickMotion.tabSwitchSpec(),
    flingAnimationSpec: DecayAnimationSpec<Float>? = rememberSplineBasedDecay(),
): KlickTopBarScrollBehavior

@Composable
fun KlickTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    subtitle: String? = null,
    scrolled: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
)

@Composable
fun KlickTopBar(
    title: String,
    size: KlickTopBarSize,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    subtitle: String? = null,
    scrolled: Boolean = false,
    scrollBehavior: KlickTopBarScrollBehavior? = null,
    actions: @Composable RowScope.() -> Unit = {},
)

@Composable
fun KlickMediumTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    subtitle: String? = null,
    scrolled: Boolean = false,
    scrollBehavior: KlickTopBarScrollBehavior? = null,
    actions: @Composable RowScope.() -> Unit = {},
)

@Composable
fun KlickLargeTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    subtitle: String? = null,
    scrolled: Boolean = false,
    scrollBehavior: KlickTopBarScrollBehavior? = null,
    actions: @Composable RowScope.() -> Unit = {},
)

@Composable
fun KlickTopBar(
    titleContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    scrolled: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
)

@Composable
fun KlickSearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    onSearch: (String) -> Unit = {},
    onClear: (() -> Unit)? = null,
    closeDescription: String? = null,
    autoFocus: Boolean = true,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    actions: @Composable RowScope.() -> Unit = {},
)

@Composable
fun KlickActionTopBar(
    selectedCount: Int,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onSelectAll: (() -> Unit)? = null,
    onInvertSelection: (() -> Unit)? = null,
    selectedCountFormatter: ((Int) -> String)? = null,
    accent: KlickAccent = KlickAccent.Primary,
    closeDescription: String? = null,
    selectAllDescription: String? = null,
    invertSelectionDescription: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
)

@Composable
fun KlickTopBar(
    title: String,
    mode: KlickTopBarMode,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    selectedCount: Int,
    onCloseActionMode: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    subtitle: String? = null,
    scrolled: Boolean = false,
    titleActions: @Composable RowScope.() -> Unit = {},
    searchPlaceholder: String? = null,
    onSearch: (String) -> Unit = {},
    onClearSearch: (() -> Unit)? = null,
    searchAutoFocus: Boolean = true,
    searchActions: @Composable RowScope.() -> Unit = {},
    onSelectAll: (() -> Unit)? = null,
    onInvertSelection: (() -> Unit)? = null,
    selectedCountFormatter: ((Int) -> String)? = null,
    actionAccent: KlickAccent = KlickAccent.Primary,
    actionBarActions: @Composable RowScope.() -> Unit = {},
)

@Composable
fun KlickTopBar(
    titleContent: @Composable () -> Unit,
    mode: KlickTopBarMode,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    selectedCount: Int,
    onCloseActionMode: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationDescription: String? = null,
    scrolled: Boolean = false,
    titleActions: @Composable RowScope.() -> Unit = {},
    searchPlaceholder: String? = null,
    onSearch: (String) -> Unit = {},
    onClearSearch: (() -> Unit)? = null,
    searchAutoFocus: Boolean = true,
    searchActions: @Composable RowScope.() -> Unit = {},
    onSelectAll: (() -> Unit)? = null,
    onInvertSelection: (() -> Unit)? = null,
    selectedCountFormatter: ((Int) -> String)? = null,
    actionAccent: KlickAccent = KlickAccent.Primary,
    actionBarActions: @Composable RowScope.() -> Unit = {},
)
```
<!-- AUTO-API:END -->
