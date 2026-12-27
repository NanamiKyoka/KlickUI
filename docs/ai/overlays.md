# KlickUI — Overlays (`com.nanami.klickui.components.overlays`)

## Disambiguation

### Sheets & Dialogs
| Component | Modal? | Presentation | Scrollable Content by Default? | Footer / Actions | Auto-dismiss on `onConfirm`? |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `KlickModalDialog` | Yes (`Dialog`) | Centered dialog (`maxWidth = 380.dp`) | **Yes** (`scrollableContent = true`) | `actions = KlickDialogActions()` (**non-null default!**); `footer: RowScope` overrides `actions` | **No** (caller sets `visible = false`) |
| `KlickFullScreenDialog` | Yes (`Dialog`) | Edge-to-edge full-screen dialog with top action bar (`systemBars` + `imePadding`) | **Yes** (`scrollableContent = true` via `klickShadowSafeVerticalScroll`) | Top bar `confirmText`/`onConfirm` + optional `topBarActions` + optional sticky `footer: RowScope` | **No** (caller validates & sets `visible = false`) |
| `KlickAlertDialog` | Yes (`Dialog`) | Destructive/confirm dialog (`Warning` + `Coral` icon, `Destructive` confirm) | **Always yes** (no toggle) | Built-in Delete/Keep (`confirmText`/`dismissText`); `footer: RowScope` overrides | **No** (caller sets `visible = false`) |
| `KlickBottomDrawer` | Yes (`Dialog`) | Bottom modal sheet, drag-to-dismiss (`96.dp`) | **No** (`LazyColumn` safe directly) | `footer: (() -> Unit)?` (**not** `RowScope`) | N/A |
| `KlickAdaptiveSheet` | Yes (`Dialog`) | `< 600.dp` → `BottomDrawer`; `>= 600.dp` → `ModalDialog` | **Yes** (`scrollableContent = true`) | `actions: KlickDialogActions? = null` (`footer: RowScope` overrides) | **No** |
| `KlickTabbedDialog` | Yes (`Dialog`) | `KlickAdaptiveSheet` + `KlickTabRow` + `HorizontalPager` | **Each page always scrolls** (`verticalScroll`) | `actions: KlickDialogActions? = null` (`footer: RowScope` overrides) | **No** |
| `KlickPersistentSheet` | **No** (overlay in `Box`) | Non-modal expandable bottom panel; background stays interactive | **No** (caller adds scroll) | `peekContent: RowScope` (always visible) + `footer: () -> Unit` | N/A |

### Anchored Popups & Feedback
| Need | Use | Placement Contract | Trigger / Control |
| :--- | :--- | :--- | :--- |
| Action menu anchored to button (with optional cascading submenus) | `KlickPopupMenu` | **Sibling** inside a `Box` wrapping the trigger | Controlled `expanded` + `onDismissRequest` (`entries` with `Item`/`Submenu`/`SectionHeader`/`Divider`, or `groups` overload) |
| Long-press / hover text or rich tooltip | `KlickTooltipBox` | **Wraps** trigger directly (`KlickTooltipBox(...) { Trigger() }`) | `rememberKlickTooltipState()` + auto long-press/hover (`enableUserInput = true`) |
| Rich interactive anchored card (chips/switches) | `KlickPopover` | **Sibling** inside a `Box` wrapping the trigger | Controlled `visible` + `onDismissRequest` |
| App/screen queued floating toast | `KlickToastHost` + `rememberKlickToastHostState()` | Mounted in `KlickScaffold(toastHostState = ...)` or root `Box` | `scope.launch { hostState.showToast(...) }` (`Replace` or `Queue`) |
| Stateless manual toast banner | `KlickToastBanner` | Placed manually in overlay `Box` | Controlled `visible: Boolean` (for custom orchestration; prefer `KlickToastHost`) |

---

## Minimal Compilable Usage

### 1. `KlickAdaptiveSheet` & `KlickAlertDialog`
```kotlin
import androidx.compose.runtime.*
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.overlays.*
import com.nanami.klickui.theme.KlickAccent

@Composable
fun DialogsSample(onDelete: () -> Unit) {
    var showSheet by remember { mutableStateOf(false) }
    var showAlert by remember { mutableStateOf(false) }

    KlickAdaptiveSheet(
        visible = showSheet,
        onDismissRequest = { showSheet = false },
        title = "Workspace Options",
        actions = KlickDialogActions(
            confirmText = "Save",
            confirmAccent = KlickAccent.Yellow,
            onConfirm = { showSheet = false }, // must dismiss manually
        ),
    ) { KlickText(text = "Drawer on phone, centered dialog on tablet.") }

    KlickAlertDialog(
        visible = showAlert,
        onDismissRequest = { showAlert = false },
        title = "Delete item?",
        confirmText = "Delete",
        dismissText = "Cancel",
        onConfirm = { showAlert = false; onDelete() }, // must dismiss manually
    ) { KlickText(text = "This action cannot be undone.", muted = true) }
}
```

### 2. `KlickTooltipBox`, `KlickPopover`, and `KlickPopupMenu`
```kotlin
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.overlays.*
import com.nanami.klickui.icons.KlickIcons

@Composable
fun AnchoredOverlaysSample(onEdit: () -> Unit, onDelete: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    var popoverOpen by remember { mutableStateOf(false) }

    KlickTooltipBox(text = "Copy link", tone = KlickTooltipTone.Inverse) {
        KlickIconButton(icon = KlickIcons.ContentCopy, contentDescription = "Copy", onClick = {})
    }

    Box { // PopupMenu & Popover MUST be siblings of their anchor inside a Box
        KlickIconButton(icon = KlickIcons.MoreVert, contentDescription = "More", onClick = { menuOpen = true })
        KlickPopupMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false },
            entries = listOf(
                KlickPopupMenuEntry.SectionHeader("Actions"),
                KlickPopupMenuEntry.Item("Edit", onEdit, KlickIcons.Edit),
                KlickPopupMenuEntry.Submenu(
                    label = "Export",
                    icon = KlickIcons.Share,
                    entries = listOf(
                        KlickPopupMenuEntry.Item("PNG", onClick = {}, selected = true),
                        KlickPopupMenuEntry.Item("WebP", onClick = {}, selected = false),
                    ),
                ),
                KlickPopupMenuEntry.Divider,
                KlickPopupMenuEntry.Item("Delete", onDelete, KlickIcons.Delete, destructive = true),
            ),
        )
    }

    Box {
        KlickIconButton(icon = KlickIcons.Edit, contentDescription = "Filter", onClick = { popoverOpen = true })
        KlickPopover(visible = popoverOpen, onDismissRequest = { popoverOpen = false }) {
            KlickText(text = "Interactive popover body")
        }
    }
}
```

### 3. `KlickToastHost` (Action Toast with Undo & Countdown)
```kotlin
import androidx.compose.runtime.*
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.overlays.*
import kotlinx.coroutines.launch

@Composable
fun ToastSample(hostState: KlickToastHostState, onUndo: () -> Unit) {
    val scope = rememberCoroutineScope()
    KlickButton(text = "Archive", onClick = {
        scope.launch {
            hostState.showToast(
                message = "Archived 3 items",
                tone = KlickToastTone.Default,
                actionLabel = "Undo",
                onAction = onUndo, // automatically sets 4000ms duration, dismissible=true, showCountdown=true
            )
        }
    })
}
```

### 4. `KlickPersistentSheet` (Non-modal Bottom Panel in a `Box`)
```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.overlays.KlickPersistentSheet

@Composable
fun PersistentSheetSample(mainContent: @Composable () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxSize()) {
        mainContent() // add bottom padding >= peekHeight (72.dp) on scrollable content
        KlickPersistentSheet(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            title = "Inspector",
            peekHeight = 72.dp,
            modifier = Modifier.align(Alignment.BottomCenter),
        ) { KlickText(text = "Expanded controls") }
    }
}
```

### 5. `KlickFullScreenDialog` (Complex Form with Validation & Nested Pickers)
```kotlin
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.nanami.klickui.components.controls.KlickTextField
import com.nanami.klickui.components.overlays.KlickFullScreenDialog
import com.nanami.klickui.theme.KlickAccent

@Composable
fun FullScreenFormSample(visible: Boolean, onDismiss: () -> Unit, onSaved: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var hasError by remember { mutableStateOf(false) }

    KlickFullScreenDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        title = "New Preset",
        confirmText = "Save",
        confirmAccent = KlickAccent.Mint,
        onConfirm = {
            if (name.isBlank()) {
                hasError = true // stays open on validation failure
            } else {
                hasError = false
                onSaved(name)
                onDismiss()
            }
        },
    ) {
        KlickTextField(
            value = name,
            onValueChange = { name = it; if (hasError) hasError = false },
            label = "Name",
            isError = hasError,
            supportingText = if (hasError) "Name is required" else null,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
```

---

## Do / Don't Pitfalls

- **`LazyColumn` crash inside scrollable overlays**: `KlickModalDialog` (`scrollableContent = true`), `KlickFullScreenDialog` (`scrollableContent = true`), `KlickAdaptiveSheet` (`scrollableContent = true`), `KlickAlertDialog` (always), `KlickTabbedDialog` (every page), and `KlickPopover` (always) wrap content in `verticalScroll`. Putting an unbounded `LazyColumn` inside throws an infinite-height constraint crash — pass `scrollableContent = false` (where supported) or bound the list with `Modifier.heightIn(max = ...)`. (`KlickBottomDrawer` and `KlickPersistentSheet` do NOT wrap in `verticalScroll`.)
- **Manual dismiss on `onConfirm`**: Unlike control picker dialogs, `KlickModalDialog`, `KlickFullScreenDialog`, `KlickAlertDialog`, `KlickAdaptiveSheet`, and `KlickTabbedDialog` do **NOT** call `onDismissRequest()` when `onConfirm` is provided — always validate and set `visible = false` inside `onConfirm`.
- **`KlickFullScreenDialog` insets & nested dialogs**: Handles `WindowInsets.systemBars` + `imePadding()` edge-to-edge (and shifts bottom inset cleanly to `footer` when provided). Because it hosts a full-screen Compose `Dialog`, secondary pickers such as `KlickDatePickerDialog`, `KlickTimePickerDialog`, `KlickColorPickerDialog`, and discard-confirmation `KlickAlertDialog` stack cleanly above it. Pass `onConfirm = null` (or blank `confirmText`) to hide the top-bar confirm button.
- **`KlickModalDialog` default footer**: `actions` defaults to `KlickDialogActions()` (shows Cancel + Confirm buttons). Pass `actions = null` to omit the footer (whereas `KlickAdaptiveSheet` and `KlickTabbedDialog` default `actions = null`).
- **`KlickAlertDialog` default labels**: `confirmText = null` renders localized "Delete", `dismissText = null` renders localized "Keep". Pass `dismissText = ""` to hide the dismiss button.
- **`KlickPopupMenu` & `KlickPopover` anchoring**: Both use Compose `Popup` positioned relative to their parent layout — placing them outside the anchor's `Box` mispositions them at the screen edge.
- **`KlickPopupMenuEntry.Item` `selected` vs `highlighted` & `trailingText`**:
  - `highlighted = true` is **visual emphasis only** (fills the entire row with accent or error color for a prominent action; does not set selection semantics).
  - `selected: Boolean?` expresses **checkable option state**: `null` = regular action item; `false` = selectable unselected option (`SemanticsProperties.Selected = false`, reserves trailing icon space for column alignment); `true` = selected option (`SemanticsProperties.Selected = true`, renders a trailing checkmark).
  - `trailingText: String?` displays lightweight trailing metadata (e.g. shortcuts like `"Ctrl+E"` or playback speed `"1.5x"`) while keeping `Item` `@Immutable`.
- **`KlickPopupMenuEntry.Submenu` cascading behavior, positioning & keyboard navigation**:
  - Pass `KlickPopupMenuEntry.Submenu(label, entries, ...)` inside the `entries` overload for multi-level cascading menus (capped at 4 nested levels; empty `entries` disables the row).
  - Child submenus open on the `End` edge (`Right` in LTR, `Left` in RTL), automatically flip to the opposite side or upward when colliding with viewport bounds, and clamp cleanly on narrow screens while preserving hard-shadow padding.
  - Supports keyboard navigation across levels (`Up`/`Down`/`Home`/`End` skip headers, dividers, and disabled items; `Right` in LTR / `Left` in RTL opens a focused submenu; opposite arrow or `Escape` closes the current submenu level and restores focus to the parent trigger; `Escape` at root dismisses the menu; clicking a leaf `Item(dismissOnClick = true)` dismisses the entire menu tree) with `stateDescription` and `paneTitle` accessibility announcements.
- **`KlickTooltipBox` focusable hover**: `focusable = true` (default) allows outside-click/back-press dismissal on Android, but a hover-opened tooltip steals focus and swallows the next outside click; pass `focusable = false` if hover tooltips must not block clicking adjacent controls.
- **`KlickToastHostState.showToast` coroutine & policy**: `showToast` is a `suspend fun` — always call it from `scope.launch { ... }`. Duration defaults to `1800L` ms (`4000L` ms when action is present) and clamps custom durations to `500L..10_000L`. Avoid mixing `KlickToastQueuePolicy.Replace` while `Queue` toasts are queued (prefer one policy consistently per host).
- **`KlickPersistentSheet` insets**: `content` is composed even while collapsed, and `peekContent` stays visible in both collapsed and expanded states. If passing `windowInsets = WindowInsets.navigationBars`, ensure `peekHeight` exceeds insets + header height.

<!-- AUTO-API:START -->
## Public API (`com.nanami.klickui.components.overlays`)

### `KlickAdaptiveSheet.kt`
```kotlin
enum class KlickWindowWidthSizeClass { Compact, Medium, Expanded }

enum class KlickAdaptiveSheetPresentation { BottomDrawer, ModalDialog }

@Composable
fun rememberKlickWindowWidthSizeClass(
    mediumBreakpoint: Dp = 600.dp,
    expandedBreakpoint: Dp = 840.dp,
): KlickWindowWidthSizeClass

@Composable
fun KlickAdaptiveSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    actions: KlickDialogActions? = null,
    showCloseButton: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    breakpoint: Dp = 600.dp,
    presentationOverride: KlickAdaptiveSheetPresentation? = null,
    scrollableContent: Boolean = true,
    dialogMaxWidth: Dp = 460.dp,
    dialogMaxHeight: Dp = 600.dp,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
)
```

### `KlickAlertDialog.kt`
```kotlin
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
)
```

### `KlickBottomDrawer.kt`
```kotlin
@Composable
fun KlickBottomDrawer(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    showCloseButton: Boolean = true,
    closeDescription: String? = null,
    dismissOnClickOutside: Boolean = true,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
)
```

### `KlickFullScreenDialog.kt`
```kotlin
@Composable
fun KlickFullScreenDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    confirmEnabled: Boolean = true,
    confirmLoading: Boolean = false,
    confirmAccent: KlickAccent = KlickAccent.Primary,
    confirmVariant: KlickButtonVariant = KlickButtonVariant.Primary,
    closeIcon: ImageVector = KlickIcons.Close,
    closeContentDescription: String? = null,
    closeEnabled: Boolean = true,
    dismissOnBackPress: Boolean = true,
    scrollableContent: Boolean = true,
    containerColor: Color = KlickTheme.colors.canvas,
    headerContainerColor: Color = KlickTheme.colors.surfaceElevated,
    windowInsets: WindowInsets = WindowInsets.systemBars,
    contentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.pageMargin),
    topBarActions: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
)
```

### `KlickModalDialog.kt`
```kotlin
@Immutable
data class KlickDialogActions(
    val confirmText: String? = null,
    val dismissText: String? = null,
    val showDismissButton: Boolean = true,
    val confirmEnabled: Boolean = true,
    val confirmAccent: KlickAccent = KlickAccent.Primary,
    val confirmVariant: KlickButtonVariant = KlickButtonVariant.Accent,
    val onConfirm: (() -> Unit)? = null,
)

@Composable
fun KlickModalDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: KlickDialogActions? = KlickDialogActions(),
    dismissOnClickOutside: Boolean = true,
    showCloseButton: Boolean = true,
    scrollableContent: Boolean = true,
    maxWidth: Dp = 380.dp,
    maxHeight: Dp = 560.dp,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
)
```

### `KlickPersistentSheet.kt`
```kotlin
@Composable
fun KlickPersistentSheet(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    peekHeight: Dp = 80.dp,
    expandedHeight: Dp = Dp.Unspecified,
    maxHeight: Dp = 420.dp,
    maxWidth: Dp = 520.dp,
    showHandle: Boolean = true,
    showToggleIcon: Boolean = true,
    windowInsets: WindowInsets = WindowInsets(0),
    peekContent: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
)
```

### `KlickPopupMenu.kt`
```kotlin
@Immutable
sealed interface KlickPopupMenuEntry {
    @Immutable
    data class Item(
        val label: String,
        val onClick: () -> Unit,
        val icon: ImageVector? = null,
        val supportingText: String? = null,
        val enabled: Boolean = true,
        val highlighted: Boolean = false,
        val destructive: Boolean = false,
        val dismissOnClick: Boolean = true,
        val selected: Boolean? = null,
        val trailingText: String? = null,
    ) : KlickPopupMenuEntry

    @Immutable
    data class Submenu(
        val label: String,
        val entries: List<KlickPopupMenuEntry>,
        val icon: ImageVector? = null,
        val supportingText: String? = null,
        val enabled: Boolean = true,
        val trailingText: String? = null,
    ) : KlickPopupMenuEntry

    @Immutable
    data class SectionHeader(val title: String) : KlickPopupMenuEntry

    data object Divider : KlickPopupMenuEntry
}

@Immutable
data class KlickPopupMenuGroup(
    val title: String? = null,
    val items: List<KlickPopupMenuEntry.Item>,
)

@Composable
fun KlickPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    groups: List<KlickPopupMenuGroup>,
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    offset: DpOffset = DpOffset.Zero,
    minWidth: Dp = 180.dp,
    maxWidth: Dp = 280.dp,
    maxHeight: Dp = 320.dp,
    accent: KlickAccent = KlickAccent.Primary,
)

@Composable
fun KlickPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    entries: List<KlickPopupMenuEntry>,
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    offset: DpOffset = DpOffset.Zero,
    minWidth: Dp = 180.dp,
    maxWidth: Dp = 280.dp,
    maxHeight: Dp = 320.dp,
    accent: KlickAccent = KlickAccent.Primary,
)

@Composable
fun KlickPopupMenuContent(
    entries: List<KlickPopupMenuEntry>,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = 180.dp,
    maxWidth: Dp = 280.dp,
    maxHeight: Dp = 320.dp,
    accent: KlickAccent = KlickAccent.Primary,
)
```

### `KlickTabbedDialog.kt`
```kotlin
@Composable
fun KlickTabbedDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    pagerHeight: Dp = 260.dp,
    userScrollEnabled: Boolean = true,
    showCloseButton: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    adaptiveBreakpoint: Dp = 600.dp,
    presentationOverride: KlickAdaptiveSheetPresentation? = null,
    actions: KlickDialogActions? = null,
    dialogMaxWidth: Dp = 480.dp,
    dialogMaxHeight: Dp = 620.dp,
    footer: (@Composable RowScope.() -> Unit)? = null,
    pageContent: @Composable (page: Int) -> Unit,
)
```

### `KlickToastBanner.kt`
```kotlin
enum class KlickToastTone { Default, Success, Warning, Error }

@Composable
fun KlickToastBanner(
    message: String,
    visible: Boolean,
    modifier: Modifier = Modifier,
    tone: KlickToastTone = KlickToastTone.Default,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    remainingProgress: Float? = null,
)
```

### `KlickToastHost.kt`
```kotlin
const val DEFAULT_KLICK_TOAST_DURATION_MILLIS = 1800L

const val DEFAULT_KLICK_ACTION_TOAST_DURATION_MILLIS = 4000L

@Immutable
data class KlickToastData(
    val id: Long,
    val message: String,
    val tone: KlickToastTone = KlickToastTone.Default,
    val icon: ImageVector? = null,
    val durationMillis: Long = DEFAULT_KLICK_TOAST_DURATION_MILLIS,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val dismissible: Boolean = false,
    val showCountdown: Boolean = false,
) {
    val hasAction: Boolean
}

enum class KlickToastQueuePolicy { Replace, Queue }

fun resolveKlickToastDurationMillis(durationMillis: Long): Long

@Stable
class KlickToastHostState {
    constructor()
    var currentToast: KlickToastData? // private set
    var isVisible: Boolean // private set

    suspend fun showToast(
        message: String,
        tone: KlickToastTone = KlickToastTone.Default,
        icon: ImageVector? = null,
        durationMillis: Long? = null,
        policy: KlickToastQueuePolicy = KlickToastQueuePolicy.Replace,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
        dismissible: Boolean = !actionLabel.isNullOrBlank() && onAction != null,
        showCountdown: Boolean = !actionLabel.isNullOrBlank() && onAction != null,
    )

    fun triggerAction()
    fun dismiss()
}

@Composable
fun rememberKlickToastHostState(): KlickToastHostState

@Composable
fun KlickToastHost(
    hostState: KlickToastHostState,
    modifier: Modifier = Modifier,
)
```

### `KlickTooltip.kt`
```kotlin
enum class KlickTooltipPlacement { Auto, Top, Bottom, Start, End }

enum class KlickTooltipTone { Surface, Inverse }

@Stable
class KlickTooltipState(
    initialIsVisible: Boolean = false,
) {
    var isVisible: Boolean // private set
    fun show()
    fun dismiss()
}

@Composable
fun rememberKlickTooltipState(
    initialIsVisible: Boolean = false,
): KlickTooltipState

@Composable
fun KlickTooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    state: KlickTooltipState = rememberKlickTooltipState(),
    placement: KlickTooltipPlacement = KlickTooltipPlacement.Auto,
    tone: KlickTooltipTone = KlickTooltipTone.Surface,
    enableUserInput: Boolean = true,
    focusable: Boolean = true,
    maxWidth: Dp = 240.dp,
    maxLines: Int = 3,
    offset: DpOffset = DpOffset.Zero,
    content: @Composable () -> Unit,
)

@Composable
fun KlickTooltipBox(
    tooltip: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    state: KlickTooltipState = rememberKlickTooltipState(),
    placement: KlickTooltipPlacement = KlickTooltipPlacement.Auto,
    tone: KlickTooltipTone = KlickTooltipTone.Surface,
    enableUserInput: Boolean = true,
    focusable: Boolean = true,
    maxWidth: Dp = 260.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
    offset: DpOffset = DpOffset.Zero,
    content: @Composable () -> Unit,
)

@Composable
fun KlickPopover(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    placement: KlickTooltipPlacement = KlickTooltipPlacement.Bottom,
    offset: DpOffset = DpOffset.Zero,
    minWidth: Dp = 180.dp,
    maxWidth: Dp = 320.dp,
    maxHeight: Dp = 360.dp,
    shape: Shape = KlickTheme.shapes.medium,
    backgroundColor: Color = KlickTheme.colors.surfaceElevated,
    borderColor: Color = KlickTheme.colors.outline,
    contentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.gutterMd),
    focusable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
)
```
<!-- AUTO-API:END -->
