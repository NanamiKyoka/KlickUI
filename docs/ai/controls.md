# KlickUI — Controls (`com.nanami.klickui.components.controls`)

## Disambiguation

| Need | Use | Instead of | Key Difference |
| :--- | :--- | :--- | :--- |
| Primary / Secondary / Danger / Text action | `KlickButton` | `KlickSurface` + `KlickText` | 5 variants (`Primary`, `Accent`, `Surface`, `Destructive`, `Ghost`), `loading` spinner (auto-disables click), leading/trailing icons |
| Primary action paired with secondary dropdown options | `KlickSplitButton` | `KlickButton` + `KlickIconButton` | Neo-Brutalist split shell with vertical seam divider, independent mechanical press & disable state per half, and built-in sibling `Box` anchoring for `KlickPopupMenu` (or custom `onMenuClick` overload) |
| Grouped actions and mixed toggle buttons with overflow | `KlickButtonGroup` | `KlickSegmentedControl` / `KlickMultiSegmentedControl` | Natural-width mixed `Action` + `Toggle` buttons in `Standard` (spaced + checked pill morph) or `Connected` (shared border, vertical dividers, outer-only corners) mode with width-aware `KlickPopupMenu` overflow; segmented controls are equal-width state switchers |
| Speed-dial FAB expanding a vertical stack of labeled actions | `KlickFabMenu` | `KlickFloatingActionButton` + `KlickPopupMenu` | Full-container overlay with dimmed scrim, mechanical staggered item reveal, rotating/swapping primary FAB (`closeIcon` or 45° rotation), `BackHandler` + Escape dismissal, and expanded/collapsed accessibility announcements |
| Equal-width single-choice vs multi-choice segmented bar | `KlickSegmentedControl` / `KlickMultiSegmentedControl` | `KlickTabRow` (`navigation`) | `KlickSegmentedControl` is a shadowed sliding single-choice capsule (`T`); `KlickMultiSegmentedControl` supports multi-choice (`Set<T>`, independent highlights + optional checkmark, `Role.Checkbox`); `KlickTabRow` is a flat underline bar for page tabs |
| Multi-option / compact form selector vs searchable autocomplete | `KlickDropdown` / `KlickAutoCompleteDropdown` | `KlickPopupMenu` (`overlays`) | `KlickDropdown` provides a trigger field + selection state (`compact = true` for inline unit pickers); `KlickAutoCompleteDropdown` adds live query filtering, empty placeholder, and keyboard Up/Down/Enter/Escape selection; `KlickPopupMenu` is for action menus |
| Binary toggle vs tri-state vs filter | `KlickSwitch` / `KlickCheckbox` / `KlickTriStateCheckbox` | Mixing state types | `KlickTriStateCheckbox` takes `ToggleableState` (use `KlickTriStateFilterState.toToggleableState()` + `KlickTriStateMark.Cross` for Include/Exclude filters) |
| Horizontal, vertical, labeled, or range slider | `KlickSlider` / `KlickVerticalSlider` / `KlickLabeledSlider` / `KlickRangeSlider` | Same color param | **`KlickSlider`, `KlickVerticalSlider` & `KlickRangeSlider` take `activeTrackColor: Color`**, while **`KlickLabeledSlider` takes `accent: KlickAccent`** |
| Number stepper vs numeric + unit | `KlickStepperInput` vs `KlickUnitInputRow` | `KlickTextField` | `KlickStepperInput` manages `Int` with `-`/`+` buttons; `KlickUnitInputRow` pairs `String` decimal input with embedded compact `KlickDropdown` |
| OTP / PIN segmented code input | `KlickOtpInput` | `KlickTextField` | 1–12 cells, paste/backspace handling, `masked` PIN dots, `onComplete` callback |
| Date / Time / Color inline vs dialog | `KlickDatePicker` / `KlickTimePicker` / `KlickColorPicker` vs `*Dialog` | `java.time.*` / `KlickModalDialog` | Inline panels vs ready-made dialogs that **auto-dismiss on confirm**; `KlickDatePicker` & `KlickTimePicker` support `Picker` ⇄ `Input` keyboard toggle with pure-Kotlin `KlickCalendarModel` validation (no `java.time.*`) |

---

## Minimal Compilable Usage

### 1. `KlickOtpInput` (Verification Code / Masked PIN)
```kotlin
import androidx.compose.runtime.*
import com.nanami.klickui.components.controls.KlickOtpInput

@Composable
fun OtpSample(onVerify: (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    KlickOtpInput(
        value = code,
        onValueChange = { code = it; if (isError && it.length < 6) isError = false },
        length = 6,
        isError = isError,
        errorText = "Invalid verification code",
        helperText = "Enter 6-digit code",
        onComplete = { filled -> onVerify(filled) },
    )
}
```

### 2. `KlickDatePicker` / `KlickDateRangePickerDialog` (Pure-Kotlin `KlickDate`)
```kotlin
import androidx.compose.runtime.*
import com.nanami.klickui.components.controls.*
import com.nanami.klickui.theme.KlickAccent

@Composable
fun DatePickerSample() {
    var date by remember { mutableStateOf<KlickDate?>(KlickDate.today()) }
    var showDialog by remember { mutableStateOf(false) }

    KlickButton(text = date?.formatIso() ?: "Pick date", onClick = { showDialog = true })
    KlickDatePickerDialog(
        visible = showDialog,
        onDismissRequest = { showDialog = false },
        initialSelectedDate = date,
        minDate = KlickDate(2025, 1, 1),
        accent = KlickAccent.Yellow,
        onConfirm = { chosen -> date = chosen }, // auto-dismisses
    )
}
```

### 3. `KlickTimePicker` / `KlickTimePickerDialog`
```kotlin
import androidx.compose.runtime.*
import com.nanami.klickui.components.controls.KlickTimePicker
import com.nanami.klickui.theme.KlickAccent

@Composable
fun TimePickerSample() {
    var hour by remember { mutableIntStateOf(14) }
    var minute by remember { mutableIntStateOf(30) }

    KlickTimePicker(
        hour = hour,
        minute = minute,
        onTimeChange = { h, m -> hour = h; minute = m }, // always 24h (0..23)
        is24Hour = false,
        minuteStep = 5,
        accent = KlickAccent.Blue,
    )
}
```

### 4. `KlickColorPicker` & `KlickColorPickerDialog`
```kotlin
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import com.nanami.klickui.components.controls.*

@Composable
fun ColorPickerSample() {
    var color by remember { mutableStateOf(Color(0xFF3A86FF)) }
    var showDialog by remember { mutableStateOf(false) }

    KlickButton(text = formatKlickHexColor(color), onClick = { showDialog = true })
    KlickColorPickerDialog(
        visible = showDialog,
        onDismissRequest = { showDialog = false },
        initialColor = color,
        showAlpha = false, // forces alpha = 1f; hex accepts #RRGGBB only
        onConfirm = { chosen -> color = chosen }, // auto-dismisses
    )
}
```

### 5. `KlickTriStateCheckbox` (Filter Mode) & `KlickDropdown`
```kotlin
import androidx.compose.runtime.*
import com.nanami.klickui.components.controls.*
import com.nanami.klickui.theme.KlickAccent

@Composable
fun FilterControlsSample() {
    var filter by remember { mutableStateOf(KlickTriStateFilterState.Include) }
    var format by remember { mutableStateOf("WebP") }

    KlickTriStateCheckbox(
        state = filter.toToggleableState(),
        onClick = { filter = filter.next() },
        label = "Tag filter (${filter.name})",
        checkedAccent = KlickAccent.Mint,
        indeterminateAccent = KlickAccent.Coral,
        indeterminateMark = KlickTriStateMark.Cross,
    )
    KlickDropdown(
        options = listOf("PNG", "WebP", "JPEG"),
        selectedOption = format,
        onOptionSelected = { format = it },
        label = "Export format",
    )
    KlickAutoCompleteDropdown(
        options = listOf("PNG", "WebP", "JPEG", "AVIF"),
        selectedOption = format,
        onOptionSelected = { format = it },
        label = "Searchable format",
    )
}
```

### 6. `KlickWheelPicker` (List & IntRange Overloads)
```kotlin
import androidx.compose.runtime.*
import com.nanami.klickui.components.controls.KlickWheelPicker
import com.nanami.klickui.theme.KlickAccent

@Composable
fun WheelSample() {
    var minutes by remember { mutableIntStateOf(20) }
    KlickWheelPicker(
        valueRange = 5..60,
        step = 5,
        selectedValue = minutes,
        onValueChange = { minutes = it },
        valueLabel = { "$it min" },
        accent = KlickAccent.Mint,
    )
}
```

### 7. `KlickSplitButton` (Primary Action + Anchored `KlickPopupMenu`)
```kotlin
import androidx.compose.runtime.*
import com.nanami.klickui.components.controls.*
import com.nanami.klickui.components.overlays.KlickPopupMenuEntry
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent

@Composable
fun SplitButtonSample(onPublishNow: () -> Unit, onSaveDraft: () -> Unit) {
    KlickSplitButton(
        text = "Publish",
        leadingIcon = KlickIcons.Bolt,
        variant = KlickButtonVariant.Accent,
        accent = KlickAccent.Yellow,
        onPrimaryClick = onPublishNow,
        menuEntries = listOf(
            KlickPopupMenuEntry.Item("Save as draft", onSaveDraft, KlickIcons.Edit),
            KlickPopupMenuEntry.Divider,
            KlickPopupMenuEntry.Item("Discard", {}, KlickIcons.Delete, destructive = true),
        ),
    )
}
```

### 8. `KlickButtonGroup` (`Standard` / `Connected` Mixed Actions + Toggles with Overflow)
```kotlin
import androidx.compose.runtime.*
import com.nanami.klickui.components.controls.*
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent

@Composable
fun ButtonGroupSample(onExport: () -> Unit) {
    var showGrid by remember { mutableStateOf(true) }
    var showRuler by remember { mutableStateOf(false) }

    KlickButtonGroup(
        items = listOf(
            KlickButtonGroupItem.Toggle("Grid", showGrid, { showGrid = it }, icon = KlickIcons.GridView),
            KlickButtonGroupItem.Toggle("Ruler", showRuler, { showRuler = it }),
            KlickButtonGroupItem.Action("Export", onExport, icon = KlickIcons.Download, highlighted = true),
        ),
        style = KlickButtonGroupStyle.Connected,
        accent = KlickAccent.Mint,
    )
}
```

### 9. `KlickFabMenu` (Speed Dial Overlay Mounted in a Bounded `Box`)
```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.nanami.klickui.components.controls.*
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent

@Composable
fun FabMenuSample(content: @Composable () -> Unit, onUpload: () -> Unit, onScan: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxSize()) {
        content()
        KlickFabMenu(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            fabAccent = KlickAccent.Yellow,
            items = listOf(
                KlickFabMenuItem("Upload", KlickIcons.UploadFile, onUpload, accent = KlickAccent.Blue),
                KlickFabMenuItem("Scan QR", KlickIcons.QrCodeScanner, onScan, accent = KlickAccent.Mint),
            ),
        )
    }
}
```

---

## Do / Don't Pitfalls

- **`KlickButton.accent`**: Ignored unless `variant = KlickButtonVariant.Accent`. Setting `loading = true` automatically disables clicks and replaces `leadingIcon` with a spinner (and hides `trailingIcon`).
- **`KlickSplitButton` menu anchoring & independent halves**: The `menuEntries: List<KlickPopupMenuEntry>` overload manages expansion state internally and anchors `KlickPopupMenu` as a sibling inside its own `Box` (auto-disables the menu half when `menuEntries` is empty); use the `onMenuClick` + `menuExpanded` overload for custom sheets/popovers. `primaryEnabled` and `menuEnabled` disable each half independently, while `enabled = false` or `loading = true` disables both halves.
- **`KlickButtonGroup` modes & overflow**: Mix `KlickButtonGroupItem.Action` (`Role.Button`) and `KlickButtonGroupItem.Toggle` (`Role.Checkbox`) freely in one `items` list; when horizontal width is insufficient (or `items.size > maxVisibleItems`), trailing items automatically move into an anchored `KlickPopupMenu` (toggle items preserve check state via `selected = item.checked` and stay open by default unless `dismissOverflowOnToggle = true`). In `Connected` mode, fixed-width modifiers (`fillMaxWidth()`) distribute width proportionally by each visible item's natural width so labels are not unexpectedly truncated.
- **`KlickFabMenu` placement & icon behavior**: Mount `KlickFabMenu` as a top overlay sibling inside a bounded `Box` (e.g. root `Box(Modifier.fillMaxSize())` above `KlickScaffold`), NOT inside `KlickScaffold`'s small `floatingActionButton` slot (which would restrict the scrim bounds). Pass `windowInsets = WindowInsets.navigationBars` (or `WindowInsets.systemBars`) at screen root. Leave `closeIcon = null` to rotate `fabIcon` (such as `KlickIcons.Add`) by 45° on expand, or pass a distinct `closeIcon` (such as `KlickIcons.Close`) for a clean mechanical crossfade. Hard-shadow padding on `end`/`bottom` is enforced automatically.
- **Slider color & formatter traps**:
  - `KlickSlider`, `KlickVerticalSlider` & `KlickRangeSlider` take `activeTrackColor: Color`, whereas `KlickLabeledSlider` takes `accent: KlickAccent`.
  - `KlickSlider` calls `value.coerceIn(valueRange.start, valueRange.endInclusive)` directly — passing an inverted `valueRange` throws `IllegalArgumentException`. `KlickVerticalSlider` maps bottom-to-top (`0f` at bottom, `1f` at top), normalizes range bounds, and consumes vertical pointer movement to avoid parent vertical scroll conflicts.
  - `KlickLabeledSlider`'s default `valueFormatter` multiplies by `100` (`"${(it * 100f).roundToInt()}%"`); ALWAYS pass a custom `valueFormatter` when `valueRange` is not `0f..1f`.
- **`KlickChip` trailing icon (InputChip vs FilterChip)**: When `onTrailingIconClick != null`, `trailingIcon` renders as an independent `Role.Button` hit target so removing/closing a chip does not trigger the chip's `onClick`. When `onTrailingIconClick == null`, `trailingIcon` is decorative only.
- **`KlickFloatingActionButton` extended collapse**: `expanded: Boolean = true` applies only to the `text + icon` overload and transitions mechanically between pill and `52.dp` icon-only circle without clipping the outer hard shadow (and preserves `text` as the icon's `contentDescription` when collapsed). For full show/hide, wrap the FAB in `KlickShadowSafeAnimatedVisibility`.
- **`KlickMultiSegmentedControl`**: Filters `selectedOptions` against `options`, renders vertical Neo-Brutalist dividers between segments with `Role.Checkbox` semantics, and shows a check icon on selected segments by default (`showCheckIcon = true`).
- **`KlickDropdown` & `KlickAutoCompleteDropdown` controlled state**: Pass **both** `expanded` and `onExpandedChange`, or **neither** (uncontrolled). Passing only one freezes open/close state. In `KlickAutoCompleteDropdown`, the popup uses `PopupProperties(focusable = false)` so typing keeps IME focus while hardware keyboard `DirectionDown`/`DirectionUp`/`Enter`/`Escape` navigate and select options; uncontrolled `query` shows all options on initial open until the user edits text and restores the selected label on dismiss, and empty filter matches render a localized placeholder row instead of hiding the popup.
- **`KlickOtpInput`**:
  - `length` is clamped to `1..12`; `onComplete` only fires on user input transitioning into a different full-length value (never on initial composition or programmatic `value` changes).
  - Passing a non-null `characterFilter` overrides `inputMode` AND switches the keyboard away from numeric even if `inputMode = KlickOtpInputMode.DigitsOnly`.
- **Date / Time models & pickers**:
  - `KlickDate(y, m, d)`, `KlickYearMonth(y, m)`, and `KlickTime(h, m)` throw `IllegalArgumentException` on out-of-range fields; `KlickTimePicker` takes raw `hour: Int, minute: Int` and always emits 24-hour `0..23` even when `is24Hour = false`.
  - Both `KlickDatePicker` (incl. `KlickDateRangePicker` & dialogs) and `KlickTimePicker` (incl. dialog) provide a built-in `Picker` ⇄ `Input` view toggle (`showModeToggle = true`, `displayMode` / `initialDisplayMode`). Keyboard input parses and validates all fields in pure Kotlin before constructing `KlickDate` / `KlickTime`, shows instant inline error feedback for invalid formats, leap-day/month bounds, `minDate..maxDate` violations, or `minuteStep` mismatches, and automatically disables dialog confirmation until the typed input is valid.
  - All 4 picker dialogs (`KlickDatePickerDialog`, `KlickDateRangePickerDialog`, `KlickTimePickerDialog`, `KlickColorPickerDialog`) **auto-dismiss** by calling `onDismissRequest()` right after `onConfirm(...)`, and reset their draft whenever `initial*` / `minDate` / `maxDate` / `today` / `showAlpha` changes while `visible = true`.
- **`KlickColorPicker` Hex & Alpha**:
  - 8-digit hex follows Android **`#AARRGGBB`** (alpha first, NOT `#RRGGBBAA`) and is accepted only when `allowAlpha = true` / `showAlpha = true`. When `showAlpha = false`, alpha is clamped to `1f` everywhere.
  - `KlickColorPickerDialog` defaults `originalColor = initialColor` (split comparison swatch); pass `originalColor = null` to hide comparison.
- **`KlickTextField` & `KlickUnitInputRow`**:
  - `KlickTextField`'s `leadingIcon` and `trailingIcon` are `@Composable () -> Unit` slots (not `ImageVector`).
  - `KlickUnitInputRow(readOnly = true)` locks text input only — the embedded unit dropdown stays clickable unless `enabled = false`.
- **`KlickWheelPicker`**: `visibleItemCount` is coerced `>= 3` and forced odd (`4 -> 5`); total height is `itemHeight * resolvedVisibleCount`. If replacing `items` with a different list of the same size, wrap in `key(...)` to reset scroll state.

<!-- AUTO-API:START -->
## Public API (`com.nanami.klickui.components.controls`)

### `KlickButton.kt`
```kotlin
enum class KlickButtonVariant { Primary, Accent, Surface, Destructive, Ghost }

@Composable
fun KlickButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: KlickButtonVariant = KlickButtonVariant.Primary,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    shape: Shape = KlickTheme.shapes.medium,
    borderWidth: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    interactionSource: MutableInteractionSource? = null,
)
```

### `KlickButtonGroup.kt`
```kotlin
enum class KlickButtonGroupStyle { Standard, Connected }

@Immutable
sealed interface KlickButtonGroupItem {
    val label: String
    val icon: ImageVector? val contentDescription: String? val enabled: Boolean
    val accent: KlickAccent? val supportingText: String? @Immutable

    data class Action(
        override val label: String,
        val onClick: () -> Unit,
        override val icon: ImageVector? = null,
        override val contentDescription: String? = null,
        override val enabled: Boolean = true,
        override val accent: KlickAccent? = null,
        val highlighted: Boolean = false,
        val destructive: Boolean = false,
        override val supportingText: String? = null,
    ) : KlickButtonGroupItem

    @Immutable
    data class Toggle(
        override val label: String,
        val checked: Boolean,
        val onCheckedChange: (Boolean) -> Unit,
        override val icon: ImageVector? = null,
        val checkedIcon: ImageVector? = null,
        override val contentDescription: String? = null,
        override val enabled: Boolean = true,
        override val accent: KlickAccent? = null,
        val showCheckIcon: Boolean = true,
        override val supportingText: String? = null,
    ) : KlickButtonGroupItem
}

@Composable
fun KlickButtonGroup(
    items: List<KlickButtonGroupItem>,
    modifier: Modifier = Modifier,
    style: KlickButtonGroupStyle = KlickButtonGroupStyle.Standard,
    accent: KlickAccent = KlickAccent.Primary,
    shape: CornerBasedShape = KlickTheme.shapes.medium,
    checkedShape: Shape = CircleShape,
    itemSpacing: Dp = KlickTheme.spacing.gutterSm,
    minHeight: Dp = 42.dp,
    maxVisibleItems: Int = Int.MAX_VALUE,
    overflowIcon: ImageVector = KlickIcons.MoreVert,
    overflowContentDescription: String? = null,
    dismissOverflowOnToggle: Boolean = false,
    enabled: Boolean = true,
)
```

### `KlickCalendarModel.kt`
```kotlin
enum class KlickDayOfWeek(val isoValue: Int) {
    Monday(1),
    Tuesday(2),
    Wednesday(3),
    Thursday(4),
    Friday(5),
    Saturday(6),
    Sunday(7);

    companion object {
        fun orderedFrom(firstDayOfWeek: KlickDayOfWeek): List<KlickDayOfWeek>
    }
}

fun isKlickLeapYear(year: Int): Boolean

fun klickDaysInMonth(year: Int, month: Int): Int

@Immutable
data class KlickYearMonth(
    val year: Int,
    val month: Int,
) : Comparable<KlickYearMonth> {
    fun daysInMonth(): Int
    fun atDay(dayOfMonth: Int): KlickDate
    fun plusMonths(months: Int): KlickYearMonth
    fun minusMonths(months: Int): KlickYearMonth
    override fun compareTo(other: KlickYearMonth): Int

    companion object {
        fun current(): KlickYearMonth
    }
}

@Immutable
data class KlickDate(
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
) : Comparable<KlickDate> {
    val yearMonth: KlickYearMonth
    val dayOfWeek: KlickDayOfWeek
    fun formatIso(): String
    override fun compareTo(other: KlickDate): Int

    companion object {
        fun today(): KlickDate
    }
}

@Immutable
data class KlickDateRange(
    val start: KlickDate? = null,
    val end: KlickDate? = null,
)

@Immutable
data class KlickTime(
    val hour: Int,
    val minute: Int,
) : Comparable<KlickTime> {
    fun format24Hour(): String
    override fun compareTo(other: KlickTime): Int

    companion object {
        fun now(): KlickTime
    }
}

enum class KlickDayPeriod { Am, Pm }
```

### `KlickCheckbox.kt`
```kotlin
enum class KlickTriStateMark { Dash, Cross }

enum class KlickTriStateFilterState {
    Unselected,
    Include,
    Exclude;

    fun toToggleableState(): ToggleableState

    fun next(): KlickTriStateFilterState
}

fun ToggleableState.nextTriState(includeIndeterminate: Boolean = true): ToggleableState

fun ToggleableState.toFilterState(): KlickTriStateFilterState

@Composable
fun KlickCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedAccent: KlickAccent = KlickAccent.Primary,
    interactionSource: MutableInteractionSource? = null,
)

@Composable
fun KlickCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    checkedAccent: KlickAccent = KlickAccent.Primary,
    interactionSource: MutableInteractionSource? = null,
)

@Composable
fun KlickTriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedAccent: KlickAccent = KlickAccent.Primary,
    indeterminateAccent: KlickAccent = checkedAccent,
    indeterminateMark: KlickTriStateMark = KlickTriStateMark.Dash,
    checkedColor: Color = checkedAccent.resolve(KlickTheme.colors),
    indeterminateColor: Color = indeterminateAccent.resolve(KlickTheme.colors),
    uncheckedColor: Color = KlickTheme.colors.surface,
    checkmarkColor: Color? = null,
    borderColor: Color? = null,
    interactionSource: MutableInteractionSource? = null,
)

@Composable
fun KlickTriStateCheckbox(
    state: ToggleableState,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    checkedAccent: KlickAccent = KlickAccent.Primary,
    indeterminateAccent: KlickAccent = checkedAccent,
    indeterminateMark: KlickTriStateMark = KlickTriStateMark.Dash,
    checkedColor: Color = checkedAccent.resolve(KlickTheme.colors),
    indeterminateColor: Color = indeterminateAccent.resolve(KlickTheme.colors),
    uncheckedColor: Color = KlickTheme.colors.surface,
    checkmarkColor: Color? = null,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(vertical = 4.dp),
    interactionSource: MutableInteractionSource? = null,
)
```

### `KlickChip.kt`
```kotlin
@Composable
fun KlickChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    selectedAccent: KlickAccent = KlickAccent.Primary,
    trailingIcon: ImageVector? = null,
    trailingIconContentDescription: String? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
)
```

### `KlickColorPicker.kt`
```kotlin
@Immutable
data class KlickHsvColor(
    val hue: Float,
    val saturation: Float,
    val value: Float,
    val alpha: Float = 1f,
) {
    fun clamped(): KlickHsvColor
    fun toColor(): Color
}

@Immutable
object KlickColorPickerDefaults {
    val DefaultColor = Color(0xFFFFE14D)
    val DefaultPresets: List<Color>
}

fun hsvToColor(
    hue: Float,
    saturation: Float,
    value: Float,
    alpha: Float = 1f,
): Color

fun colorToHsv(color: Color): KlickHsvColor

fun parseKlickHexColor(
    raw: String,
    allowAlpha: Boolean = true,
): Color?

fun formatKlickHexColor(
    color: Color,
    includeAlpha: Boolean = false,
): String

@Composable
fun KlickColorPicker(
    color: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    originalColor: Color? = null,
    showAlpha: Boolean = false,
    presets: List<Color> = KlickColorPickerDefaults.DefaultPresets,
    enabled: Boolean = true,
    shadowEnabled: Boolean = true,
)

@Composable
fun KlickColorPickerDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: (Color) -> Unit,
    modifier: Modifier = Modifier,
    initialColor: Color = KlickColorPickerDefaults.DefaultColor,
    originalColor: Color? = initialColor,
    title: String? = null,
    showAlpha: Boolean = false,
    presets: List<Color> = KlickColorPickerDefaults.DefaultPresets,
    accent: KlickAccent = KlickAccent.Primary,
    confirmText: String? = null,
    dismissText: String? = null,
    dismissOnClickOutside: Boolean = true,
)
```

### `KlickDatePicker.kt`
```kotlin
enum class KlickDatePickerDisplayMode { Picker, Input }

@Composable
fun KlickDatePicker(
    selectedDate: KlickDate?,
    onDateSelected: (KlickDate) -> Unit,
    modifier: Modifier = Modifier,
    initialYearMonth: KlickYearMonth = selectedDate?.yearMonth ?: KlickYearMonth.current(),
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
    firstDayOfWeek: KlickDayOfWeek = KlickDayOfWeek.Monday,
    accent: KlickAccent = KlickAccent.Primary,
    today: KlickDate = KlickDate.today(),
    shadowEnabled: Boolean = true,
    displayMode: KlickDatePickerDisplayMode? = null,
    onDisplayModeChange: ((KlickDatePickerDisplayMode) -> Unit)? = null,
    showModeToggle: Boolean = true,
)

@Composable
fun KlickDateRangePicker(
    startDate: KlickDate?,
    endDate: KlickDate?,
    onRangeSelected: (start: KlickDate?, end: KlickDate?) -> Unit,
    modifier: Modifier = Modifier,
    initialYearMonth: KlickYearMonth = startDate?.yearMonth ?: KlickYearMonth.current(),
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
    firstDayOfWeek: KlickDayOfWeek = KlickDayOfWeek.Monday,
    swapIfBeforeStart: Boolean = false,
    accent: KlickAccent = KlickAccent.Primary,
    today: KlickDate = KlickDate.today(),
    shadowEnabled: Boolean = true,
    displayMode: KlickDatePickerDisplayMode? = null,
    onDisplayModeChange: ((KlickDatePickerDisplayMode) -> Unit)? = null,
    showModeToggle: Boolean = true,
)

@Composable
fun KlickDatePickerDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: (KlickDate) -> Unit,
    modifier: Modifier = Modifier,
    initialSelectedDate: KlickDate? = null,
    title: String? = null,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
    firstDayOfWeek: KlickDayOfWeek = KlickDayOfWeek.Monday,
    accent: KlickAccent = KlickAccent.Primary,
    today: KlickDate = KlickDate.today(),
    confirmText: String? = null,
    dismissText: String? = null,
    showTodayButton: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    initialDisplayMode: KlickDatePickerDisplayMode = KlickDatePickerDisplayMode.Picker,
    showModeToggle: Boolean = true,
)

@Composable
fun KlickDateRangePickerDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: (start: KlickDate, end: KlickDate) -> Unit,
    modifier: Modifier = Modifier,
    initialStartDate: KlickDate? = null,
    initialEndDate: KlickDate? = null,
    title: String? = null,
    minDate: KlickDate? = null,
    maxDate: KlickDate? = null,
    firstDayOfWeek: KlickDayOfWeek = KlickDayOfWeek.Monday,
    swapIfBeforeStart: Boolean = false,
    accent: KlickAccent = KlickAccent.Primary,
    today: KlickDate = KlickDate.today(),
    confirmText: String? = null,
    dismissText: String? = null,
    dismissOnClickOutside: Boolean = true,
    initialDisplayMode: KlickDatePickerDisplayMode = KlickDatePickerDisplayMode.Picker,
    showModeToggle: Boolean = true,
)
```

### `KlickDropdown.kt`
```kotlin
@Composable
fun <T> KlickDropdown(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionLabel: (T) -> String = { it.toString() },
    label: String? = null,
    placeholder: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    compact: Boolean = false,
    enabled: Boolean = true,
    expanded: Boolean? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null,
)

@Composable
fun <T> KlickAutoCompleteDropdown(
    options: List<T>,
    selectedOption: T?,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    query: String? = null,
    onQueryChange: ((String) -> Unit)? = null,
    optionLabel: (T) -> String = { it.toString() },
    optionSupportingText: ((T) -> String?)? = null,
    filterPredicate: (option: T, query: String) -> Boolean = { option, q -> matchesKlickDropdownQuery(optionLabel(option), q) },
    label: String? = null,
    placeholder: String? = null,
    emptyText: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    clearable: Boolean = true,
    expanded: Boolean? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    maxPopupHeight: Dp = 280.dp,
)
```

### `KlickFabMenu.kt`
```kotlin
@Immutable
data class KlickFabMenuItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val contentDescription: String? = null,
    val accent: KlickAccent? = null,
    val enabled: Boolean = true,
    val dismissOnClick: Boolean = true,
)

@Composable
fun KlickFabMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    items: List<KlickFabMenuItem>,
    modifier: Modifier = Modifier,
    fabIcon: ImageVector = KlickIcons.Add,
    closeIcon: ImageVector? = null,
    fabText: String? = null,
    fabContentDescription: String? = null,
    closeContentDescription: String? = null,
    fabAccent: KlickAccent = KlickAccent.Primary,
    expandedFabAccent: KlickAccent? = null,
    itemAccent: KlickAccent? = null,
    fabSize: Dp = 56.dp,
    fabShape: Shape = KlickTheme.shapes.large,
    itemShape: Shape = CircleShape,
    fabAlignment: Alignment = Alignment.BottomEnd,
    contentPadding: PaddingValues = PaddingValues(KlickTheme.spacing.pageMargin),
    windowInsets: WindowInsets = WindowInsets(0),
    scrimEnabled: Boolean = true,
    dismissOnScrimClick: Boolean = true,
    dismissOnBackPress: Boolean = true,
    enabled: Boolean = true,
)
```

### `KlickFloatingActionButton.kt`
```kotlin
@Composable
fun KlickFloatingActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    size: Dp = 56.dp,
    shape: Shape = KlickTheme.shapes.large,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
)

@Composable
fun KlickFloatingActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    shape: Shape = CircleShape,
    enabled: Boolean = true,
    expanded: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
)
```

### `KlickIconButton.kt`
```kotlin
@Composable
fun KlickIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    shape: Shape = KlickTheme.shapes.small,
    backgroundColor: Color = KlickTheme.colors.surface,
    iconTint: Color = KlickTheme.colors.contentColorFor(backgroundColor),
    interactionSource: MutableInteractionSource? = null,
)
```

### `KlickLabeledSlider.kt`
```kotlin
@Composable
fun KlickLabeledSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    valueFormatter: (Float) -> String = { "${(it * 100f).roundToInt()}%" },
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
)
```

### `KlickOtpInput.kt`
```kotlin
enum class KlickOtpInputMode { DigitsOnly, Alphanumeric }

@Composable
fun KlickOtpInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    enabled: Boolean = true,
    isError: Boolean = false,
    masked: Boolean = false,
    inputMode: KlickOtpInputMode = KlickOtpInputMode.DigitsOnly,
    characterFilter: ((Char) -> Boolean)? = null,
    errorText: String? = null,
    helperText: String? = null,
    onComplete: ((String) -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
)
```

### `KlickRadioButton.kt`
```kotlin
@Composable
fun KlickRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectedAccent: KlickAccent = KlickAccent.Primary,
    interactionSource: MutableInteractionSource? = null,
)

@Composable
fun KlickRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    selectedAccent: KlickAccent = KlickAccent.Primary,
    interactionSource: MutableInteractionSource? = null,
)
```

### `KlickRangeSlider.kt`
```kotlin
fun resolveKlickRangeValues(
    range: ClosedFloatingPointRange<Float>,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
): ClosedFloatingPointRange<Float>

fun selectKlickRangeThumb(
    touchFraction: Float,
    startFraction: Float,
    endFraction: Float,
): Boolean

fun snapKlickRangeThumb(
    rawFraction: Float,
    currentRange: ClosedFloatingPointRange<Float>,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    dragStartThumb: Boolean,
): ClosedFloatingPointRange<Float>

@Composable
fun KlickRangeSlider(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    activeTrackColor: Color = KlickTheme.colors.primary,
    onValueChangeFinished: (() -> Unit)? = null,
)
```

### `KlickSegmentedControl.kt`
```kotlin
@Composable
fun <T> KlickSegmentedControl(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionLabel: (T) -> String = { it.toString() },
    accent: KlickAccent = KlickAccent.Primary,
    shape: Shape = CircleShape,
    enabled: Boolean = true,
)

@Composable
fun <T> KlickMultiSegmentedControl(
    options: List<T>,
    selectedOptions: Set<T>,
    onToggleOption: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionLabel: (T) -> String = { it.toString() },
    accent: KlickAccent = KlickAccent.Primary,
    shape: Shape = CircleShape,
    showCheckIcon: Boolean = true,
    enabled: Boolean = true,
)
```

### `KlickSlider.kt`
```kotlin
@Composable
fun KlickSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    activeTrackColor: Color = KlickTheme.colors.primary,
    onValueChangeFinished: (() -> Unit)? = null,
)
```

### `KlickSplitButton.kt`
```kotlin
@Composable
fun KlickSplitButton(
    text: String,
    onPrimaryClick: () -> Unit,
    menuEntries: List<KlickPopupMenuEntry>,
    modifier: Modifier = Modifier,
    variant: KlickButtonVariant = KlickButtonVariant.Primary,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    primaryEnabled: Boolean = true,
    menuEnabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    menuIcon: ImageVector = KlickIcons.KeyboardArrowDown,
    menuContentDescription: String? = null,
    shape: CornerBasedShape = KlickTheme.shapes.medium,
    borderWidth: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    menuHorizontalAlignment: Alignment.Horizontal = Alignment.End,
    menuOffset: DpOffset = DpOffset.Zero,
    menuMinWidth: Dp = 180.dp,
    menuMaxWidth: Dp = 280.dp,
    menuMaxHeight: Dp = 320.dp,
    primaryInteractionSource: MutableInteractionSource? = null,
    menuInteractionSource: MutableInteractionSource? = null,
)

@Composable
fun KlickSplitButton(
    text: String,
    onPrimaryClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    menuExpanded: Boolean = false,
    variant: KlickButtonVariant = KlickButtonVariant.Primary,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    primaryEnabled: Boolean = true,
    menuEnabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    menuIcon: ImageVector = KlickIcons.KeyboardArrowDown,
    menuContentDescription: String? = null,
    shape: CornerBasedShape = KlickTheme.shapes.medium,
    borderWidth: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    primaryInteractionSource: MutableInteractionSource? = null,
    menuInteractionSource: MutableInteractionSource? = null,
)
```

### `KlickStepperInput.kt`
```kotlin
fun resolveStepperValue(
    value: Int,
    delta: Int,
    range: IntRange,
): Int

@Composable
fun KlickStepperInput(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: IntRange = 0..100,
    step: Int = 1,
    unit: String? = null,
    label: String? = null,
    enabled: Boolean = true,
)
```

### `KlickSwitch.kt`
```kotlin
@Composable
fun KlickSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedAccent: KlickAccent = KlickAccent.Primary,
    interactionSource: MutableInteractionSource? = null,
)
```

### `KlickTextField.kt`
```kotlin
@Composable
fun KlickTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    interactionSource: MutableInteractionSource? = null,
)
```

### `KlickTimePicker.kt`
```kotlin
enum class KlickTimePickerDisplayMode { Picker, Input }

@Composable
fun KlickTimePicker(
    hour: Int,
    minute: Int,
    onTimeChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    is24Hour: Boolean = true,
    minuteStep: Int = 1,
    accent: KlickAccent = KlickAccent.Primary,
    visibleItemCount: Int = 5,
    enabled: Boolean = true,
    shadowEnabled: Boolean = true,
    displayMode: KlickTimePickerDisplayMode? = null,
    onDisplayModeChange: ((KlickTimePickerDisplayMode) -> Unit)? = null,
    showModeToggle: Boolean = true,
)

@Composable
fun KlickTimePickerDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier,
    initialHour: Int = 9,
    initialMinute: Int = 0,
    title: String? = null,
    is24Hour: Boolean = true,
    minuteStep: Int = 1,
    accent: KlickAccent = KlickAccent.Primary,
    confirmText: String? = null,
    dismissText: String? = null,
    dismissOnClickOutside: Boolean = true,
    initialDisplayMode: KlickTimePickerDisplayMode = KlickTimePickerDisplayMode.Picker,
    showModeToggle: Boolean = true,
)
```

### `KlickUnitInputRow.kt`
```kotlin
@Composable
fun <T> KlickUnitInputRow(
    value: String,
    onValueChange: (String) -> Unit,
    units: List<T>,
    selectedUnit: T,
    onUnitSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    unitLabel: (T) -> String = { it.toString() },
    label: String? = null,
    placeholder: String = "0",
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    readOnly: Boolean = false,
)

@Composable
fun KlickSwapButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    icon: ImageVector = KlickIcons.SwapHoriz,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
)
```

### `KlickVerticalSlider.kt`
```kotlin
@Composable
fun KlickVerticalSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    activeTrackColor: Color = KlickTheme.colors.primary,
    onValueChangeFinished: (() -> Unit)? = null,
)
```

### `KlickWheelPicker.kt`
```kotlin
@Composable
fun <T> KlickWheelPicker(
    items: List<T>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    itemLabel: (T) -> String = { it.toString() },
    visibleItemCount: Int = 5,
    itemHeight: Dp = 44.dp,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
)

@Composable
fun KlickWheelPicker(
    valueRange: IntRange,
    selectedValue: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    step: Int = 1,
    valueLabel: (Int) -> String = { it.toString() },
    visibleItemCount: Int = 5,
    itemHeight: Dp = 44.dp,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
)
```
<!-- AUTO-API:END -->
