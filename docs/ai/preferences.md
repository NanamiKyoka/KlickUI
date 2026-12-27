# KlickUI — Preferences (`com.nanami.klickui.components.preferences`)

## Disambiguation

| Need | Use | Behavior |
| :--- | :--- | :--- |
| Custom preference row (switch, navigation link, custom trailing control) | `KlickSettingRow` | `36.dp` `KlickIconBadge` + title + optional subtitle + `trailing` slot; supports `onClick` |
| Editable text setting with dialog + validation | `KlickEditTextPreferenceRow` | Opens `KlickAlertDialog` with `KlickTextField`, `validator`, `trimOnConfirm`, auto-dismisses on valid confirm |
| Single-choice setting from `List<T>` | `KlickListPreferenceRow` | Opens `KlickAlertDialog` with `KlickRadioButton` list; clicking any option **immediately** invokes `onOptionSelected` and dismisses |
| Multi-choice setting from `List<T>` / `Set<T>` | `KlickMultiSelectPreferenceRow` | Opens `KlickAlertDialog` with `KlickCheckbox` list + `minSelectedCount`; Confirm emits `Set<T>` and dismisses |
| Inline numeric / percentage slider setting | `KlickSliderPreferenceRow` | Inline `36.dp` `KlickIconBadge` + `KlickLabeledSlider` + optional `subtitle`; directly draggable without a dialog |
| Color setting with swatch preview + picker dialog | `KlickColorPreferenceRow` | Shows formatted Hex summary + bordered swatch (checkerboard for `showAlpha = true`); opens `KlickColorPickerDialog` and auto-dismisses on confirm |
| Theme palette preset carousel row | `KlickThemePaletteRow` | Header + horizontal `LazyRow` of live `KlickThemeSpec` swatch cards (spec-bound or ID-bound overload) |

**Standalone vs inside `KlickGroupedList`**: All 7 preference rows automatically detect `KlickGroupedList` (`LocalKlickGroupedRowContext`). Standalone rows render as shadowed `KlickSurface` cards; inside `KlickGroupedList` they automatically flatten (no inner border/shadow/corners) and reset context for nested children.

**Built-in `KlickThemePaletteDefaults.presets` (7 presets)**: `"klick_yellow"` (Electric Yellow / 电光黄, `Default`), `"cobalt_blue"` (Cobalt Blue / 宝蓝), `"neon_mint"` (Neon Mint / 薄荷绿), `"coral_pop"` (Coral Pop / 珊瑚红), `"electric_violet"` (Electric Violet / 电光紫), `"soft_sage"` (Soft Sage / 鼠尾草, `Soft`), `"ink_mono"` (Ink Mono / 极简墨, `Monochrome`) — localized via `labelRes` (`values/strings.xml` & `values-zh/strings.xml`), `KlickThemePalettePreset.resolvedLabel()`, and `KlickThemePaletteDefaults.localizedPresets()`.

---

## Minimal Compilable Usage

### 1. Grouped Preferences Screen (All 5 Row Types)
```kotlin
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickSwitch
import com.nanami.klickui.components.lists.KlickGroupedList
import com.nanami.klickui.components.preferences.*
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.*

@Composable
fun PreferencesSample(onSpecSelected: (KlickThemeSpec) -> Unit) {
    var darkTheme by remember { mutableStateOf(false) }
    var accentStyle by remember { mutableStateOf(KlickAccentStyle.Standard) }
    var flags by remember { mutableStateOf(setOf("EXIF", "Thumbnail")) }
    var prefix by remember { mutableStateOf("klick_export") }

    KlickGroupedList(title = "Preferences", dividerStartPadding = 64.dp) {
        item(key = "palette") {
            KlickThemePaletteRow(title = "Theme Palette", onSpecSelected = onSpecSelected)
        }
        item(key = "dark") {
            KlickSettingRow(title = "Dark Mode", subtitle = "3dp hard shadow", icon = KlickIcons.Palette) {
                KlickSwitch(checked = darkTheme, onCheckedChange = { darkTheme = it })
            }
        }
        item(key = "style") {
            KlickListPreferenceRow(
                title = "Accent Style",
                icon = KlickIcons.Tune,
                options = KlickAccentStyle.entries,
                selectedOption = accentStyle,
                onOptionSelected = { accentStyle = it },
                accent = KlickAccent.Mint,
            )
        }
        item(key = "flags") {
            KlickMultiSelectPreferenceRow(
                title = "Export Flags",
                icon = KlickIcons.SelectAll,
                options = listOf("EXIF", "Color Profile", "Thumbnail"),
                selectedOptions = flags,
                summarySeparator = ", ",
                minSelectedCount = 1,
                onConfirm = { flags = it },
            )
        }
        item(key = "prefix") {
            KlickEditTextPreferenceRow(
                title = "File Prefix",
                icon = KlickIcons.Description,
                value = prefix,
                trimOnConfirm = true,
                validator = { if (it.isBlank()) "Cannot be empty" else null },
                onConfirm = { prefix = it },
            )
        }
    }
}
```

---

## Do / Don't Pitfalls

- **`subtitle` moves the summary**: On `KlickEditTextPreferenceRow`, `KlickListPreferenceRow`, `KlickMultiSelectPreferenceRow`, `KlickColorPreferenceRow`, and `KlickThemePaletteRow`, omitting `subtitle` displays the current summary in the subtitle line; supplying a non-blank `subtitle` keeps your static subtitle and moves the current summary to the trailing slot.
- **`KlickColorPreferenceRow` alpha normalization**: When `showAlpha = false` (default), displayed color and confirmed color normalize alpha to `1f` (`#RRGGBB`); pass `showAlpha = true` to preserve alpha (`#AARRGGBB`) and render the checkerboard backdrop behind translucent swatches.
- **`KlickMultiSelectPreferenceRow` default separator & empty summary**:
  - `summarySeparator` defaults to `null`, resolving from localized `R.string.klick_list_separator` (`", "` in English, `"、"` in Simplified Chinese); pass an explicit string only when you need a custom separator.
  - When selection is empty, `summaryFormatter` is **not** called (`emptySummary` / default resource is used instead). Contrast with `KlickEditTextPreferenceRow`, which **always** calls `summaryFormatter(value)` even when `value` is empty.
  - Any elements in `selectedOptions` that are absent from `options` are silently dropped when opening the dialog.
- **`KlickEditTextPreferenceRow` `trimOnConfirm` + `validator`**: `trimOnConfirm = true` trims `draftValue` **before** calling `validator(candidate)` and passes the trimmed value to `onConfirm`. Returning a blank string from `validator` is treated as valid (same as `null`).
- **Empty `options` on `KlickListPreferenceRow` / `KlickMultiSelectPreferenceRow`**: When `options.isEmpty()` and `enabled = true`, the row becomes non-clickable (`onClick = null`) while still rendering enabled visuals; pass `enabled = options.isNotEmpty()` if you want disabled styling.
- **`KlickThemePaletteRow` unique IDs & overloads**:
  - Every `KlickThemePalettePreset.id` in `presets` **must be unique** — duplicate IDs crash the internal `LazyRow(key = { _, item -> item.id })`.
  - The ID-bound overload (`selectedPresetId`, `onPresetSelected`) requires passing `presets` explicitly (no default) and matches strictly by `id`; the spec-bound overload defaults to `KlickThemePaletteDefaults.presets` and `KlickTheme.spec` with brand/style fallback matching.
  - `KlickThemePaletteDefaults.presets` attaches `@StringRes labelRes` to every built-in preset (with English `label` fallback) so `KlickThemePaletteRow` renders localized names automatically; call `KlickThemePaletteDefaults.localizedPresets()` or `preset.resolvedLabel()` when reading preset display labels outside the row.

<!-- AUTO-API:START -->
## Public API (`com.nanami.klickui.components.preferences`)

### `KlickColorPreferenceRow.kt`
```kotlin
@Composable
fun KlickColorPreferenceRow(
    title: String,
    color: Color,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = KlickIcons.Palette,
    subtitle: String? = null,
    showAlpha: Boolean = false,
    presets: List<Color> = KlickColorPickerDefaults.DefaultPresets,
    summaryFormatter: ((Color) -> String)? = null,
    dialogTitle: String = title,
    confirmText: String? = null,
    dismissText: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
)
```

### `KlickEditTextPreferenceRow.kt`
```kotlin
@Composable
fun KlickEditTextPreferenceRow(
    title: String,
    icon: ImageVector,
    value: String,
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
    subtitle: String? = null,
    placeholder: String? = null,
    inputLabel: String? = null,
    supportingText: String? = null,
    emptySummary: String? = null,
    summaryFormatter: ((String) -> String)? = null,
    validator: ((String) -> String?)? = null,
    trimOnConfirm: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    dialogTitle: String = title,
    confirmText: String? = null,
    dismissText: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
)
```

### `KlickListPreferenceRow.kt`
```kotlin
@Composable
fun <T> KlickListPreferenceRow(
    title: String,
    icon: ImageVector,
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionLabel: (T) -> String = { it.toString() },
    optionSubtitle: ((T) -> String?)? = null,
    subtitle: String? = null,
    summaryFormatter: ((T) -> String)? = null,
    placeholder: String? = null,
    dialogTitle: String = title,
    dismissText: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
)
```

### `KlickMultiSelectPreferenceRow.kt`
```kotlin
@Composable
fun <T> KlickMultiSelectPreferenceRow(
    title: String,
    icon: ImageVector,
    options: List<T>,
    selectedOptions: Set<T>,
    onConfirm: (Set<T>) -> Unit,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
    optionLabel: (T) -> String = { it.toString() },
    optionSubtitle: ((T) -> String?)? = null,
    subtitle: String? = null,
    summaryFormatter: ((List<T>) -> String)? = null,
    summarySeparator: String? = null,
    emptySummary: String? = null,
    dialogTitle: String = title,
    confirmText: String? = null,
    dismissText: String? = null,
    minSelectedCount: Int = 0,
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
)
```

### `KlickSettingRow.kt`
```kotlin
@Composable
fun KlickSettingRow(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    trailing: @Composable () -> Unit = {},
)
```

### `KlickSliderPreferenceRow.kt`
```kotlin
@Composable
fun KlickSliderPreferenceRow(
    title: String,
    icon: ImageVector,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    valueFormatter: (Float) -> String = { "${(it * 100f).roundToInt()}%" },
    accent: KlickAccent = KlickAccent.Primary,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
)
```

### `KlickThemePaletteRow.kt`
```kotlin
@Immutable
data class KlickThemePalettePreset(
    val id: String,
    val label: String,
    val spec: KlickThemeSpec,
    @param:StringRes val labelRes: Int? = null,
) {
    constructor(
        id: String,
        label: String,
        brand: Color,
        canvasTint: Color? = null,
        accentStyle: KlickAccentStyle = KlickAccentStyle.Standard,
        @StringRes labelRes: Int? = null,
    )
}

@Composable
fun KlickThemePalettePreset.resolvedLabel(): String

@Immutable
object KlickThemePaletteDefaults {
    val presets: List<KlickThemePalettePreset>

    @Composable
    fun localizedPresets(): List<KlickThemePalettePreset>
}

@Composable
fun KlickThemePaletteRow(
    title: String,
    onSpecSelected: (KlickThemeSpec) -> Unit,
    modifier: Modifier = Modifier,
    presets: List<KlickThemePalettePreset> = KlickThemePaletteDefaults.presets,
    selectedSpec: KlickThemeSpec = KlickTheme.spec,
    icon: ImageVector = KlickIcons.Palette,
    subtitle: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    darkTheme: Boolean = KlickTheme.colors.isDark,
    amoled: Boolean = KlickTheme.colors.isAmoled,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
)

@Composable
fun KlickThemePaletteRow(
    title: String,
    presets: List<KlickThemePalettePreset>,
    selectedPresetId: String,
    onPresetSelected: (KlickThemePalettePreset) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = KlickIcons.Palette,
    subtitle: String? = null,
    accent: KlickAccent = KlickAccent.Primary,
    darkTheme: Boolean = KlickTheme.colors.isDark,
    amoled: Boolean = KlickTheme.colors.isAmoled,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
)
```
<!-- AUTO-API:END -->
