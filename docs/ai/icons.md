# KlickUI — Icons (`com.nanami.klickui.icons`)

## Rules & Usage

- `KlickIcons` (`com.nanami.klickui.icons.KlickIcons`) exposes **only** the 51 `ImageVector` properties listed in the `AUTO-API` table below.
- **Never invent icon names** (common hallucinated names that do **NOT** exist in `KlickIcons`: `DarkMode`, `LightMode`, `Calendar`, `Schedule`, `Clock`, `Copy`, `Sync`, `Back`, `Filter`, `Error`, `Notification`, `Mail`, `Lock`, `Key`).
- Need an icon not in the 51 built-ins? Provide your own `ImageVector` / `Painter` (e.g., Android drawable `painterResource(...)` or a project-defined icon set) and render it through `KlickIcon`.

### Closest Built-in Substitutions
| Common Concept | Use in `KlickIcons` |
| :--- | :--- |
| Copy | `KlickIcons.ContentCopy` (not `Copy`) |
| Back / Forward / External | `KlickIcons.ArrowBack`, `KlickIcons.ArrowForward`, `KlickIcons.ArrowOutward` |
| Expand / Next chevron | `KlickIcons.KeyboardArrowDown`, `KlickIcons.ChevronRight` |
| Overflow / More / Menu | `KlickIcons.MoreVert`, `KlickIcons.Menu` |
| Settings / Adjust / Filter / Sort | `KlickIcons.Settings`, `KlickIcons.Tune`, `KlickIcons.FilterList`, `KlickIcons.Sort` |
| File / Document / Folder / Image | `KlickIcons.Description`, `KlickIcons.UploadFile`, `KlickIcons.Folder`, `KlickIcons.Image` |
| Visibility / Show / Hide | `KlickIcons.Visibility`, `KlickIcons.VisibilityOff` |
| Time / Clock / History | `KlickIcons.Timer`, `KlickIcons.History` |
| Success / Confirm | `KlickIcons.Check` |
| Swap / Invert / Refresh | `KlickIcons.SwapHoriz`, `KlickIcons.Flip`, `KlickIcons.Refresh` |

---

## Minimal Compilable Usage

```kotlin
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickTheme

@Composable
fun IconSample() {
    KlickIcon(
        imageVector = KlickIcons.ContentCopy,
        contentDescription = "Copy",
        tint = KlickTheme.colors.onSurface,
        modifier = Modifier.size(20.dp),
    )
}
```

---

## Do / Don't Pitfalls

- **DO** always verify every `KlickIcons.<Name>` against the table below before emitting code.
- **DO** pass `contentDescription = null` on decorative icons inside buttons/rows that already carry a text label, and a meaningful string on standalone icon buttons.
- **DON'T** pass `tint` as default `LocalKlickContentColor.current` when rendering a multi-color `Painter` with `KlickIcon(painter = ...)` — pass `tint = Color.Unspecified` to preserve original colors.

<!-- AUTO-API:START -->
## Public API (`com.nanami.klickui.icons`)

`object KlickIcons` — `51` icons (`ImageVector`):

| Category | Icons |
| :--- | :--- |
| Navigation (12) | `Search`, `Close`, `ArrowOutward`, `ArrowForward`, `ArrowBack`, `ChevronRight`, `KeyboardArrowDown`, `MoreVert`, `DragHandle`, `History`, `Menu`, `Home` |
| Actions (16) | `Add`, `Remove`, `Edit`, `Delete`, `ContentCopy`, `Share`, `Download`, `UploadFile`, `SelectAll`, `Flip`, `SwapHoriz`, `Tune`, `Settings`, `Refresh`, `FilterList`, `Sort` |
| Status (12) | `Check`, `Warning`, `Info`, `Star`, `Bookmark`, `Bolt`, `Person`, `TouchApp`, `Inbox`, `Timer`, `Visibility`, `VisibilityOff` |
| Media (11) | `GridView`, `Layers`, `Widgets`, `Calculate`, `QrCodeScanner`, `Compress`, `Straighten`, `Description`, `Palette`, `Folder`, `Image` |
<!-- AUTO-API:END -->
